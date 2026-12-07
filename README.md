# ExpenseManager [v1.2.0](https://github.com/Vladislakt/ExpenseManager/releases)

## Автор

**Владислав** · [@Vladislakt](https://github.com/Vladislakt) · [vlad1.999vlad@mail.ru](mailto:vlad1.999vlad@mail.ru)

## Тестировщик/заказчик/пользователь/лапочка

**Анна** · [annaant04@mail.ru](mailto:annaant04@mail.ru)

Десктопное приложение для учёта личных доходов и расходов на JavaFX.

![Java](https://img.shields.io/badge/Java-21-orange)
![JavaFX](https://img.shields.io/badge/JavaFX-23-blue)
![Maven](https://img.shields.io/badge/Maven-3.9+-red)
![SQLite](https://img.shields.io/badge/SQLite-3-green)
![License](https://img.shields.io/badge/License-MIT-lightgrey)

## Возможности

- **Календарь** — обзор записей по дням, суммы дохода/расхода в ячейках, динамическая сетка (4–6 недель в зависимости от месяца)
- **Список** — таблица всех записей с фильтрами по типу, периоду и сумме
- **Карточка записи** — просмотр, редактирование и удаление
- **Диалоги добавления** — быстрый ввод доходов и расходов
- **5 тем оформления** — светлая, тёмная, «Оттенки голубого», «Оттенки розового», «Градиент»
- **SQLite** — надёжное хранение данных
- **XML-бэкап** — экспорт и импорт всех записей
- **Настройки** — сохраняются в `app.properties`

## Технологии

| Слой | Технология |
|---|---|
| UI | JavaFX 23 (`controls`, `fxml`) |
| Стили | CSS с looked-up colors |
| Хранение | SQLite (JDBC) + кэш в памяти (`ObservableList`) |
| Бэкап | XML (DOM) |
| Настройки | `java.util.Properties` |
| Сборка | Maven |

## Требования

- **JDK 21** или выше ([скачать](https://adoptium.net/))
- **Maven 3.9+**
- Windows, macOS или Linux

## Запуск

```bash
# Клонировать репозиторий
git clone https://github.com/your-username/ExpenseManager.git
cd ExpenseManager

# Запустить
mvn clean javafx:run
