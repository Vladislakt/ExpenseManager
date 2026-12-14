package com.example.app.service;

import com.example.app.model.Category;
import com.example.app.model.Record;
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
    public void importFromXml(File file, java.util.function.Function<UnknownCategory, Category> onUnknownCategory) {
        try {
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            DocumentBuilder db = dbf.newDocumentBuilder();
            Document doc = db.parse(file);
            doc.getDocumentElement().normalize();

            NodeList nodes = doc.getElementsByTagName("record");

            repository.deleteAll();

            for (int i = 0; i < nodes.getLength(); i++) {
                Element rec = (Element) nodes.item(i);

                Record.Type type = Record.Type.valueOf(text(rec, "type"));
                BigDecimal amount = new BigDecimal(text(rec, "amount"));
                LocalDate date = LocalDate.parse(text(rec, "date"));
                String catId = text(rec, "category");
                String note = text(rec, "note");

                Category category = categoryService.findById(catId);
                if (category == null) {
                    UnknownCategory unknown = new UnknownCategory(catId, type);
                    Category created = onUnknownCategory.apply(unknown);
                    category = created != null ? created : categoryService.fallback(type);
                }

                Record r = new Record(type, amount, date, category, note);
                repository.save(r);
            }

            recordService.load();

        } catch (Exception e) {
            throw new IllegalStateException("Ошибка импорта из XML: " + e.getMessage(), e);
        }
    }

    public record UnknownCategory(String originalId, Record.Type type) {}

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