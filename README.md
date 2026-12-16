# 🚀 Selenide Modular Framework (SMF)

**SMF** — современный фреймворк для автоматизации UI и API тестирования, объединяющий их в мощную и гибкую экосистему. Простота, производительность и переиспользуемость — в одном решении!

> ⚡ **Производительность** | ♻️ **Модульность** | 📊 **Стабильность** | 🎯 **Читаемость**

---

## 📋 Оглавление

- [✨ Введение и философия](#-введение-и-философия)
- [🎯 Преимущества](#-преимущества)
- [📏 Соответствие стандартам](#-соответствие-стандартам)
- [🔍 Умные локаторы](#-умные-локаторы)
- [🛠️ Технологии](#-технологии)
- [🏗️ Архитектура](#-архитектура)
- [⚡ Быстрый старт](#-быстрый-старт)
- [⚙️ Конфигурация](#-конфигурация)
- [🚀 Запуск тестов](#-запуск-тестов)
- [📁 Структура проекта](#-структура-проекта)
- [🌐 API-тестирование](#api-тестирование)
- [🎨 Кастомные элементы](#-кастомные-элементы)
- [💡 Паттерны и практики](#-паттерны-и-практики)
- [📝 Примеры тестов](#-примеры-тестов)
- [📊 Отчеты Allure](#-отчеты-allure)
- [❓ FAQ](#-faq)

---

## ✨ Введение и философия

**SMF** — это не просто инструмент, а целая экосистема для автоматизации тестирования, устраняющая барьеры между UI и API. Мы отказались от сложных BDD-слоев (Cucumber/Gherkin) в пользу чистого Java-кода, чтобы обеспечить:

- **Простоту отладки**: минимум абстракций, максимум прозрачности.
- **Читаемый код**: понятен даже новичкам.
- **Высокую производительность**: без лишних преобразований.

### 🧠 Принципы
- 🌐 **Универсальность**: единый подход для UI и API.
- 🧩 **Модульность**: переиспользуемые компоненты.
- 📖 **Читаемость**: код, не требующий лишней документации.
- 🔗 **Интеграция**: комбинирование UI и API в одном тесте.
- ⚡ **Производительность**: ThreadLocal, ленивая инициализация, умные ожидания.

---

## 🎯 Преимущества

### 🖥️ UI-тестирование
- **Модульность**: собирайте тесты как конструктор LEGO.
- **Умные локаторы**: универсальные XPath для любых элементов.
- **Ленивая инициализация**: ThreadLocal для скорости.
- **Единые интерфейсы**: `IButton`, `IInput`, `IDropDown` для стандартизации.

### 🌐 API-тестирование
- **Гибкий клиент**: поддержка всех HTTP-методов, multipart, кастомные заголовки.
- **Мощная валидация**: интеграция с RestAssured.
- **Автоматический rqid**: уникальные идентификаторы запросов.
- **Готовые модели**: Jackson для работы с JSON.

### 🚀 Общие
- **Универсальность**: один фреймворк для всех видов тестов.
- **Читаемость**: код как документация.
- **Масштабируемость**: от стартапов до enterprise.
- **Интеграция**: API для подготовки данных, UI для проверки.

---

## 📏 Соответствие стандартам

SMF строго следует внутренним стандартам компании, обеспечивая:

- **DRY**: никаких дублирований, вся логика в интерфейсах.
- **Читаемость**: методы вроде `clickButton`, `setInputValue` говорят сами за себя.
- **Стабильность**: явные ожидания Selenide + изоляция через ThreadLocal.
- **Разделение ответственности**: четкие границы между тестами, страницами и утилитами.

### Локаторы
SMF использует **универсальные XPath**:
- Локаторы вынесены в константы интерфейсов.
- Относительные пути вместо абсолютных, без числовых индексов.

```java
String INPUT = ".//div[label[normalize-space()='%1$s']]//*[self::textarea or self::input or self::div[@contenteditable]] | " +
               ".//input[@placeholder='%1$s' or @title='%1$s'] | " +
               ".//textarea[@placeholder='%1$s'] | " +
               ".//input[@id='%1$s' or @aria-label='%1$s' or @name='%1$s'] | " +
               ".//div[span[normalize-space()='%1$s']]/input | " +
               ".//input[ancestor::div[normalize-space()='%1$s']]";
```

### Архитектура POM
- **Иерархия**: `BasePage` → `ConcretePage` с наследованием.
- **Element Wrappers**: интерфейсы (`IButton`, `IInput`) с default-методами.
- **RootElement**: реализован через `getBaseSelenideElement()` в `Control`.

```java
@Override
public final SelenideElement getBaseSelenideElement() {
    if (selenideElement.get() == null) {
        selenideElement.set($(LOCATOR));
    }
    return selenideElement.get();
}
```

### Ожидания и проверки
- **Явные ожидания**: `shouldBe()`, `shouldHave()` из Selenide.
- **Проверки состояния**: элементы проверяются перед взаимодействием.
- **Информативность**: `.because()` для понятных ошибок.

### Именование
- **Методы**: `camelCase` (например, `clickButton`).
- **Классы**: `PascalCase` (например, `LoginPage`).
- **Константы**: `UPPER_SNAKE_CASE` (например, `BUTTON`).
- **Суффиксы**: `Page` для страниц, `Block` для компонентов.

---

## 🔍 Умные локаторы

SMF предлагает **готовые XPath-шаблоны**, покрывающие ~90% элементов интерфейса. Это результат многолетнего опыта и тысяч тестов.

### Примеры
**IButton**:
```java
String BUTTON = ".//button[normalize-space(.)='%1$s' or @title='%1$s'] | " +
               ".//a[normalize-space(.)='%1$s' or @title='%1$s'] | " +
               ".//*[self::div or self::a or self::span][contains(@class, 'Button') and normalize-space(.)='%1$s']";
```

**IInput**:
```java
String INPUT = ".//div[label[normalize-space()='%1$s']]//*[self::textarea or self::input or self::div[@contenteditable]] | " +
               ".//input[@placeholder='%1$s' or @title='%1$s'] | " +
               ".//textarea[@placeholder='%1$s'] | " +
               ".//input[@id='%1$s' or @aria-label='%1$s' or @name='%1$s'] | " +
               ".//div[span[normalize-space()='%1$s']]/input | " +
               ".//input[ancestor::div[normalize-space()='%1$s']]";
```

### Использование
Шаблоны применяются через default-методы интерфейсов:
```java
default ElementsCollection getButtons(SelenideElement rootElement, String buttonName) {
    return rootElement.$$x(BUTTON.formatted(buttonName));
}

@Step("Нажать на кнопку '{buttonName}'")
default void clickButton(String buttonName) {
    getButtons(getBaseSelenideElement(), buttonName)
        .filter(visible)
        .first()
        .click();
}
```

### Примечание
Данные xpath-шаблоны являются стартовым набором. Для оптимальной производительности:
1. Анализируйте HTML-разметку приложения.
2. Адаптируйте шаблоны под специфические атрибуты.

---

## 🛠️ Технологии

SMF использует современный стек технологий, обеспечивающий надежность и гибкость:

### UI-тестирование
- **Selenide 7.19.1**: удобный фреймворк для автоматизации браузера.
- **Selenium 4.53.0**: базовый драйвер для работы с браузерами.

### API-тестирование
- **RestAssured 5.5.7**: мощная библиотека для REST API.
- **Jackson 2.23.0**: сериализация/десериализация JSON.

### Общие
- **Язык**: Java 25 (`maven.compiler.release=25`).
- **Тестирование**: TestNG 7.12.0.
- **Сборка**: Maven.
- **Отчеты**: Allure Java 2.35.6.
- **Логирование**: Log4j + SLF4J.
- **Утилиты**:
    - **Lombok 1.18.42**: минимизация boilerplate-кода.
    - **Owner 1.0.12**: управление конфигурацией.
    - **JavaFaker 1.0.2**: генерация тестовых данных.
    - **AssertJ 3.24.2**: улучшенные assertions.
- **Конфигурация**: Owner + `.properties` файлы.
- **Параллельность**: TestNG + Maven Surefire Plugin.

---

## 🏗️ Архитектура

### App — агрегатор страниц
Единая точка доступа ко всем страницам:

```java
public class App {
  public final MainPage mainPage;
  public final TicketPage ticketPage;
  public final CreateTicketPage createTicketPage;

  public App() {
    mainPage = new MainPage("/");
    ticketPage = new TicketPage("/");
    createTicketPage = new CreateTicketPage("/tickets/submit/");
  }
}
```

### Базовые классы
- **BasePage**: основа для всех страниц с общими методами.
```java
public abstract class BasePage implements IElement, WithSideBarBlock {
    @Getter
    protected String pageUrl;

    public BasePage(String pageUrl) {
        this.pageUrl = pageUrl;
    }

    public void open() {
        app.open(pageUrl);
    }
}
```

- **BaseBlock**: основа для компонентов.
```java
public class BaseBlock<T extends BaseBlock<T>> extends Control 
    implements IButton, IDropDown, IInput, ICheckBox {
    // Общие методы для блоков
}
```

- **Control**: ленивая инициализация через ThreadLocal.
```java
public abstract class Control implements IControl {
    private final ThreadLocal<SelenideElement> selenideElement = ThreadLocal.withInitial(() -> null);
    
    @Override
    public final SelenideElement getBaseSelenideElement() {
        if (selenideElement.get() == null) {
            selenideElement.set($(LOCATOR));
        }
        return selenideElement.get();
    }
}
```

### Утилиты
- **WebDriverActions**: управление WebDriver (открытие страниц, скриншоты).
- **AllureHelper**: интеграция с Allure (вложения, шаги).
- **TextHelper**: обработка текстовых шаблонов.
- **JacksonHelper**: работа с JSON.
- **ValidationHelper**: валидация данных.
- **DataGeneratorHelper**: генерация тестовых данных.
- **StyleHelper**: проверка стилей элементов.
- **AssertsHelper**: дополнительные проверки (URL, заголовки).
- **ApiRequestExecutor**: выполнение HTTP-запросов.

### Кастомные ошибки
- **WebElementNotFoundError**: элемент не найден.
- **WebElementFoundError**: элемент найден, но не должен быть.
- **CustomErrorFormatter**: улучшенная читаемость ошибок.

---

## ⚡ Быстрый старт

### Требования

Установите JDK 25 и Maven 3.9.x. Настройте `JAVA_HOME` и выберите JDK 25 для проекта и Maven в IDE.
Для UI-тестов нужен браузер или доступ к Selenoid. Для просмотра отчётов локально установите Allure Commandline.

### Проверка сборки без внешнего стенда

После клонирования откройте каталог с `pom.xml` и выполните команды.

```bash
mvn -v
mvn clean test -Dtest=Java25CompatibilityTest
```

В выводе `mvn -v` проверьте, что Maven использует Java 25. Два теста проверяют обработку JSON, дат и ограничений DTO на локальных данных. Результаты Allure появятся в `target/allure-results`.

### GitLab CI

В переменной проекта `JAVA25_CI_IMAGE` укажите образ с JDK 25, Maven 3.9.x, ChromeDriver, jq и стандартными утилитами shell. Для существующих заданий TestOps обеспечьте доступ к Selenoid, файлам `./allurectl/allurectl` и `settings.xml` в рабочем каталоге. Учетные данные передавайте через защищённые переменные CI.

### Настройка
1. Скопируйте `src/test/resources/config/web/web-config-test.properties`.
2. Переименуйте для вашего окружения.
3. Настройте параметры.

---

## ⚙️ Конфигурация

Конфигурация через `.properties` файлы в `src/test/resources/config/` с использованием Owner.

### Браузеры
Файлы в `src/test/resources/config/web/browser/` (например, `edge.properties`):
```properties
webdriver.browser.pageLoadStrategy=eager
webdriver.browser.browserSize=1920x1080
webdriver.browser.holdBrowserOpen=false
webdriver.browser.screenshots=false
webdriver.browser.headless=false
webdriver.browser.name=edge
webdriver.browser.timeout=10000
```

### Web-конфигурация
Файл `web-config-<stand>.properties` (например, `web-config-test.properties`):
```properties
web.base.uri=https://at-sandbox.workbench.lanit.ru
screen_after_step=false
selenoid.usage=false
selenoid.url=http://selenoid:4444/wd/hub
selenoid.enableVNC=true
selenoid.sessionTimeout=5m
selenoid.testName=default_test_name
```

### Переопределение
Через системные свойства или переменные окружения:
```bash
mvn test -Dstand=prod -DbrowserName=chrome -Dwebdriver.browser.headless=true
```

### Selenoid
```bash
mvn test -Dselenoid.usage=true -Dselenoid.url=http://localhost:4444/wd/hub
```

---

## 🚀 Запуск тестов

### Все тесты
```bash
mvn clean test
```

### По стенду
```bash
mvn clean test -Dstand=test
```

### По браузеру
```bash
mvn clean test -DbrowserName=chrome
```

### Headless-режим
```bash
mvn clean test -DbrowserName=chrome -Dwebdriver.browser.headless=true
```

### Selenoid
```bash
mvn clean test -Dselenoid.usage=true -Dselenoid.url=http://your-selenoid-host:4444/wd/hub
```

---

## 📁 Структура проекта

```
src/
├── main/java/ru/lanit/at/
│   ├── api/                    # API-клиенты и модели
│   ├── conditions/             # Кастомные условия
│   ├── config/                 # Конфигурации
│   ├── errors/                 # Кастомные ошибки
│   ├── utils/                  # Утилиты
│   ├── web/
│   │   ├── app/                # App-агрегатор
│   │   ├── pages/              # Page Objects
│   │   └── driver/             # WebDriver утилиты
├── test/java/                  # Тесты
└── test/resources/
    ├── config/                 # Конфигурации
    └── templates/              # Текстовые шаблоны
```

---

## 🌐 API-тестирование

### ApiRequestExecutor
Центральный компонент для HTTP-запросов с RestAssured.

**Возможности**:
- Поддержка методов: GET, POST, PUT, DELETE, PATCH.
- Автоматический `rqid` для трейсинга.
- Работа с multipart, query-параметрами, заголовками.
- Интеграция с `IApp` для конфигурации.
- Поддержка JSON, XML, form-data.

---

## 🎨 Кастомные элементы

### Переопределение методов
Для кастомных элементов переопределяйте методы в блоках/страницах, используя `rootElement`.

**Пример: SideBarBlock**
```java
public class SideBarBlock extends BaseBlock {
    private static final String SIDE_BAR_BLOCK = "//ul[contains(@class,'sidebar')]";
    
    private static final String HOME_ICON_ELEMENT = ".//i[contains(@class,'home')]";
    private static final String PLUS_CIRCLE_ICON_ELEMENT = ".//i[contains(@class,'plus-circle')]";

    public SideBarBlock() {
        super(By.xpath(SIDE_BAR_BLOCK));
    }

    @Override
    public ElementsCollection getElements(SelenideElement rootElement, String elementName) {
        return switch (elementName) {
            case "Иконка 'Плюс в круге'" -> rootElement.$$x(PLUS_CIRCLE_ICON_ELEMENT);
            case "Иконка 'Дом'" -> rootElement.$$x(HOME_ICON_ELEMENT);
            default -> super.getElements(rootElement, elementName);
        };
    }
}
```

### RootElement
Все методы поиска используют `rootElement` для:
- Производительности.
- Избежания ошибочных совпадений.
- Соблюдения модульности.

**Правильно**:
```java
@Override
public ElementsCollection getInputs(SelenideElement rootElement, String inputName) {
    return rootElement.$$x(INPUT.formatted(inputName));
}
```

**Неправильно**:
```java
@Override
public ElementsCollection getInputs(SelenideElement rootElement, String inputName) {
    return $$x(INPUT.formatted(inputName)); // Ошибка: без rootElement
}
```

---

## 💡 Паттерны и практики

- **Новая страница**: наследуйтесь от `BasePage`, реализуйте нужные интерфейсы.
- **Элементы**: используйте `IButton`, `IInput` с текстовыми локаторами.
- **Компоненты**: применяйте `getBaseBlock()`, `getBaseTable()`, `getBaseModal()`.

---

## 📝 Примеры тестов

### API-тест: TC_1111_Test.java
```java
@Test(description = "API. Создание поста", priority = 1, groups = {"smoke", "1111"})
@AllureId("1111")
public void tc_1111() {
    Body requestBody = step("Подготовка данных", () -> Body.fromPairs(
            "title", EXPECTED_TITLE,
            "body", EXPECTED_BODY,
            "userId", EXPECTED_USER_ID));

    step("POST запрос", () -> {
        ResponseCustom response = apiApp().apiRequestExecutor.executePostRequest(
                requestBody.toString(), POSTS, true);

        step("Проверка кода 201", () -> response.statusCode(201));
        step("Валидация ответа", () -> {
            PostsResponce201 post = response.getObject(PostsResponce201.class);
            ValidationHelper.validateNotNull(post.getId(), "id");
            ValidationHelper.fieldEqualsSoft("title", post.getTitle(), EXPECTED_TITLE);
            ValidationHelper.fieldEqualsSoft("body", post.getBody(), EXPECTED_BODY);
            ValidationHelper.fieldEqualsSoft("userId", post.getUserId(), EXPECTED_USER_ID);
        });
    });
}
```

### UI-тест: TC_2222_Test.java
```java
@Test(description = "UI. Создание тикета", priority = 1, groups = {"smoke", "2222"})
@AllureId("2222")
public void tc_2222() {
    String userEmail = getRandomEmail(2222);
    MainPage mainPage = app.mainPage;
    CreateTicketPage createTicketPage = app.createTicketPage;
    TicketPage ticketPage = app.ticketPage;

    mainPage.open();
    step("Проверка sidebar", () -> {
        SideBarBlock sideBar = mainPage.getSideBarBlock();
        SelenideElement newTicketButton = sideBar.getButtonIsDisplay("New Ticket");
        sideBar.checkElementIsDisplay(newTicketButton, "Иконка 'Плюс в круге'");
        sideBar.clickButton("New Ticket");
        AssertsHelper.assertPageUrlContains(createTicketPage.getPageUrl());
        WebDriverActions.navigateBack();
    });

    step("Открытие формы", createTicketPage::open);
    step("Заполнение формы", () -> {
        BaseBlock form = createTicketPage.getBaseBlock("Submit a Ticket");
        form.selectValueDropDown("Queue", QUEUE_VALUE)
            .checkSelectedValueDropDown("Queue", QUEUE_VALUE)
            .selectValueDropDown("Priority", PRIORITY_VALUE)
            .checkSelectedValueDropDown("Priority", PRIORITY_VALUE)
            .fillInput("Summary of the problem", PROBLEM_SUMMARY)
            .checkInputValue("Summary of the problem", PROBLEM_SUMMARY)
            .fillInput("Description of your issue", PROBLEM_DESCRIPTION)
            .checkInputValue("Description of your issue", PROBLEM_DESCRIPTION)
            .fillInput("Due on", DUE_DATE)
            .checkInputValue("Due on", DUE_DATE)
            .fillInput("Your E-Mail Address", userEmail)
            .checkInputValue("Your E-Mail Address", userEmail);
    });

    step("Проверка кнопки", () -> {
        SelenideElement submitButton = createTicketPage.getBaseBlock("Submit a Ticket")
                .getButtonIsDisplay("Submit Ticket");
        checkElementColorHex(submitButton, "color", WHITE);
        checkElementBackgroundColor(submitButton, BLUE);
    });

    step("Отправка формы", () -> {
        createTicketPage.getBaseBlock("Submit a Ticket").clickButton("Submit Ticket");
        AssertsHelper.assertPageTitle(EXPECTED_PAGE_TITLE);
    });

    step("Валидация тикета", () -> {
        ticketPage.checkTextIsDisplay(PROBLEM_DESCRIPTION)
                 .checkTextIsDisplay(userEmail)
                 .checkTextIsDisplay(PRIORITY_VALUE);
    });
}
```

### Пропуск теста: TC_3333_Test.java
```java
@Author("Фамилия И.О.")
@Layer(LayerType.API)
@SkipTest(cause = NOT_ACTUAL, detailedDescription = "Не актуален до 07.07.2077")
@Test(description = "API. Пример скипа", priority = 1, groups = {"regress", "3333"})
@AllureId("3333")
public void tc_3333() {
    // Пропускается автоматически через @SkipTest
}
```

**Особенности**:
- **Шаги**: `step()` для Allure.
- **Аннотации**: `@AllureId`, `@Author`, `@Layer`.
- **Группы**: `smoke`, `regress` для выборочного запуска.
- **Валидация**: `ValidationHelper`.
- **Данные**: `DataGeneratorHelper`.

---

## 📊 Отчеты Allure

### Генерация
```bash
mvn allure:serve
```

### Запуск групп
```bash
mvn clean test -Dgroups=smoke
mvn clean test -Dgroups=1111,2222
mvn clean test -DexcludedGroups=regress
```

### Параллельность
```bash
mvn clean test -DthreadCount=3
```

---

## ❓ FAQ

### Элемент не находится по тексту?
Проверьте XPath и текстовые значения. Адаптируйте xpath-шаблон под приложение.