package com.example.app.service;

import com.example.app.model.Category;
import com.example.app.model.CategoryDecision;
import com.example.app.model.Record;
import com.example.app.model.UnknownCategory;
import com.example.app.repository.RecordRepository;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public class XmlBackupService {

    private final RecordRepository repository;
    private final RecordService recordService;
    private final CategoryService categoryService;

    public XmlBackupService(RecordRepository repository, RecordService recordService, CategoryService categoryService) {
        this.repository = repository;
        this.recordService = recordService;
        this.categoryService = categoryService;
    }

    /** Экспорт всех записей из БД в XML. */
    public void exportToXml(File file) {
        try {
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            DocumentBuilder db = dbf.newDocumentBuilder();
            Document doc = db.newDocument();

            Element root = doc.createElement("backup");
            doc.appendChild(root);

            Element categoriesEl = doc.createElement("categories");
            root.appendChild(categoriesEl);
            for (Category c : Category.all()) {
                if (c.isBuiltin()) continue;
                Element catEl = doc.createElement("category");
                addChild(doc, catEl, "id", c.getId());
                addChild(doc, catEl, "name", c.getName());
                addChild(doc, catEl, "type", c.getType().name());
                addChild(doc, catEl, "builtin", String.valueOf(c.isBuiltin()));
                categoriesEl.appendChild(catEl);
            }

            Element recordsEl = doc.createElement("records");
            root.appendChild(recordsEl);

            for (Record r : repository.findAll()) {
                Element rec = doc.createElement("record");
                addChild(doc, rec, "type", r.getType().name());
                addChild(doc, rec, "amount", r.getAmount().toPlainString());
                addChild(doc, rec, "date", r.getDate().toString());
                addChild(doc, rec, "category", r.getCategory().getId());
                addChild(doc, rec, "note", r.getNote());
                recordsEl.appendChild(rec);
            }

            TransformerFactory tf = TransformerFactory.newInstance();
            Transformer t = tf.newTransformer();
            t.setOutputProperty(OutputKeys.INDENT, "yes");
            t.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
            t.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");
            t.transform(new DOMSource(doc), new StreamResult(file));

        } catch (Exception e) {
            throw new IllegalStateException("Ошибка экспорта в XML: " + e.getMessage(), e);
        }
    }

    /** Импорт: удалить все записи в БД и загрузить из XML. */
    public void importFromXml(File file,
                              Function<UnknownCategory, CategoryDecision> onUnknownCategory) {
        try {
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            DocumentBuilder db = dbf.newDocumentBuilder();
            Document doc = db.parse(file);
            doc.getDocumentElement().normalize();

            Element root = doc.getDocumentElement();

            // ★ Карта: старый id → категория
            Map<String, Category> idMap = new HashMap<>();

            // ★ Этап 1: категории
            if ("backup".equals(root.getTagName())) {
                importCategories(root, idMap, onUnknownCategory);
            }
            // старый формат <records> — секции нет, idMap пуст

            // ★ Этап 2: записи
            importRecords(root, idMap, onUnknownCategory);

            // ★ Перезагрузить кэш в памяти
            recordService.load();

        } catch (Exception e) {
            throw new IllegalStateException("Ошибка импорта из XML: " + e.getMessage(), e);
        }
    }

    private void importCategories(Element root,
                                  Map<String, Category> idMap,
                                  Function<UnknownCategory, CategoryDecision> onUnknownCategory) {
        NodeList categoriesEl = root.getElementsByTagName("categories");
        if (categoriesEl.getLength() == 0) return;

        Element categories = (Element) categoriesEl.item(0);
        NodeList catNodes = categories.getElementsByTagName("category");

        for (int i = 0; i < catNodes.getLength(); i++) {
            Element catEl = (Element) catNodes.item(i);
            String oldId = text(catEl, "id");
            String name  = text(catEl, "name");
            Record.Type type;
            try {
                type = Record.Type.valueOf(text(catEl, "type"));
            } catch (IllegalArgumentException e) {
                continue;   // битая запись
            }

            // (a) id уже есть — используем
            Category existing = categoryService.findById(oldId);
            if (existing != null) {
                idMap.put(oldId, existing);
                continue;
            }

            // (b) id нет — спрашиваем
            CategoryDecision decision = onUnknownCategory.apply(
                    new UnknownCategory(oldId, name, type, UnknownCategory.Source.CATEGORY));

            idMap.put(oldId, resolveDecision(decision, type));
        }
    }

    private void importRecords(Element root,
                               Map<String, Category> idMap,
                               Function<UnknownCategory, CategoryDecision> onUnknownCategory) {
        // Найти <records> (новый формат — внутри <backup>; старый — корень)
        Element recordsEl;
        if ("backup".equals(root.getTagName())) {
            NodeList list = root.getElementsByTagName("records");
            if (list.getLength() == 0) return;
            recordsEl = (Element) list.item(0);
        } else if ("records".equals(root.getTagName())) {
            recordsEl = root;
        } else {
            throw new IllegalStateException("Неизвестный формат XML: <" + root.getTagName() + ">");
        }

        NodeList records = recordsEl.getElementsByTagName("record");

        repository.deleteAll();

        for (int i = 0; i < records.getLength(); i++) {
            Element rec = (Element) records.item(i);
            Record.Type type = Record.Type.valueOf(text(rec, "type"));
            BigDecimal amount = new BigDecimal(text(rec, "amount"));
            LocalDate date = LocalDate.parse(text(rec, "date"));
            String catId = text(rec, "category");
            String note = text(rec, "note");

            Category category = idMap.get(catId);
            if (category == null) {
                category = categoryService.findById(catId);
            }
            if (category == null) {
                // старый бэкап или id, которого нет в <categories>
                UnknownCategory unknown = new UnknownCategory(catId, null, type,
                        UnknownCategory.Source.RECORD);
                CategoryDecision decision = onUnknownCategory.apply(unknown);
                category = resolveDecision(decision, type);
                idMap.put(catId, category);   // ★ кэшируем, чтобы не спрашивать повторно
            }

            Record r = new Record(type, amount, date, category, note);
            repository.save(r);
        }
    }

    private Category resolveDecision(CategoryDecision decision, Record.Type type) {
        return switch (decision) {
            case CategoryDecision.UseExisting u -> u.category();
            case CategoryDecision.CreateNew c   -> categoryService.create(c.name(), c.type());
            case CategoryDecision.Skip s        -> categoryService.fallback(type);
        };
    }

    private void addChild(Document doc, Element parent, String name, String value) {
        Element el = doc.createElement(name);
        el.setTextContent(value == null ? "" : value);
        parent.appendChild(el);
    }

    private String text(Element parent, String tag) {
        NodeList list = parent.getElementsByTagName(tag);
        return list.getLength() > 0 ? list.item(0).getTextContent() : "";
    }
}