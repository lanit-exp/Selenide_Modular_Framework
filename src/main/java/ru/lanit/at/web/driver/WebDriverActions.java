package ru.lanit.at.web.driver;

import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebDriverRunner;
import io.qameta.allure.Param;
import io.qameta.allure.Step;
import org.openqa.selenium.*;
import org.openqa.selenium.logging.LogEntries;
import org.openqa.selenium.logging.LogEntry;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import ru.lanit.at.utils.SleepHelper;
import ru.lanit.at.utils.allure.AllureHelper;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import static com.codeborne.selenide.Selenide.executeJavaScript;
import static io.qameta.allure.model.Parameter.Mode.HIDDEN;

public class WebDriverActions {

    private static final Logger LOGGER = LoggerFactory.getLogger(WebDriverActions.class);

    public static WebDriver currentDriver() {
        return WebDriverRunner.getWebDriver();
    }

    @Step("Перейти по ссылке: {url}")
    public static void open(@Param(mode = HIDDEN) String url) {
        int attempts = 3;
        for (int i = 0; i < attempts; i++) {
            try {
                Selenide.open(url);
                break;
            } catch (Throwable e) {
                LOGGER.error(e.getMessage());
                SleepHelper.pauseSec(5);
            }
        }
    }

    @Step("Перейти на следующую вкладку")
    public static void switchNextTab() {
        switchNextTab(null);
        waitLoadPage();
    }

    /**
     * Переключение на следующую вкладку, не ожидая ее загрузку.
     * Добавлен из-за ошибки ожидания при смене вкладки в некоторых кейсах.
     * Лучше не использовать, если работает без него.
     */

    @Step("Перейти на следующую вкладку")
    public static void switchNextTabWithoutWait() {
        switchNextTab(null);
    }

    @Step("Проверить что количество открытых вкладок равно '{count}'")
    public static void checkCountOpenedTabs(@Param(mode = HIDDEN) Integer count) {
        Assert.assertEquals(getListWindowHandles().size(), count,
                "Количество открытых вкладок ожидалось '%d'".formatted(count));
    }

    /**
     * Переключение на iframe
     *
     * @param iframeElement - элемент iframe
     */
    public static void switchToIframe(SelenideElement iframeElement) {
        Selenide.switchTo().frame(iframeElement);
    }

    /**
     * Переключается на DefaultContent
     */
    public static void switchToDefaultContent() {
        Selenide.switchTo().defaultContent();
    }

    /**
     * @return Список дескрипторов (идентификаторов) открытых вкладок.
     * Индекс дескриптора новой открытой вкладки равен size() - 1,
     * независимо от положения вкладки в браузере.
     */
    private static List<String> getListWindowHandles() {
        return currentDriver().getWindowHandles().stream().toList();
    }

    /**
     * Переключается на указанную вкладку в браузере.
     *
     * @param tabNumber номер вкладки для переключения (начиная с 1). Если null,
     *                  переключается на последнюю вкладку. Индекс должен быть больше
     *                  или равен 1 и меньше или равен общему количеству открытых
     *                  вкладок в браузере.
     * @throws IllegalArgumentException если указанный номер вкладки больше, чем количество
     *                                  открытых вкладок.
     * @throws IllegalStateException    если открыта только одна вкладка или уже на последней вкладке.
     */
    public static void switchNextTab(Integer tabNumber) {
        Set<String> handles = currentDriver().getWindowHandles();
        int totalTabs = handles.size();

        if (totalTabs == 0) {
            throw new IllegalStateException("Нет открытых вкладок для переключения.");
        }

        List<String> tabList = new ArrayList<>(handles);

        if (tabNumber != null) {
            if (tabNumber < 1 || tabNumber > totalTabs) {
                throw new IllegalArgumentException("Номер вкладки [%d] должен быть в диапазоне от 1 до %d".formatted(tabNumber, totalTabs));
            }
            tabNumber--; // Преобразуем в 0-based индекс
        } else {
            if (totalTabs == 1) {
                throw new IllegalStateException("Невозможно переключиться на следующую вкладку, открыта только одна вкладка.");
            }
            tabNumber = totalTabs - 1; // Если null, переключаемся на последнюю вкладку

            String currentTab = currentDriver().getWindowHandle();
            int currentIndex = tabList.indexOf(currentTab);

            if (currentIndex == tabNumber) {
                throw new IllegalStateException("Невозможно переключиться на следующую вкладку, уже на последней вкладке.");
            }
        }

        currentDriver().switchTo().window(tabList.get(tabNumber));
    }


    public static void refresh() {
        Selenide.refresh();
    }

    public static Object executeJs(String script, Object... args) {
        JavascriptExecutor js = (JavascriptExecutor) currentDriver();
        if (args == null) {
            return js.executeScript(script);
        } else {
            return js.executeScript(script, args);
        }
    }

    @Step("Прокрутка до элемента [с помощью js скрипта]")
    public static void scrollIntoView(SelenideElement element) {
        JavascriptExecutor js = (JavascriptExecutor) currentDriver();
        try {
            js.executeScript("arguments[0].scrollIntoView(true);", element);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void waitForUrlContains(String urlChunk) {
        waitForUrlContains(urlChunk, 15);
    }

    public static void waitForUrlContains(String urlChunk, Integer durationOfSecond) {
        WebDriverWait wait = new WebDriverWait(currentDriver(), Duration.ofSeconds(durationOfSecond));
        try {
            wait.until(ExpectedConditions.urlContains(urlChunk));
        } catch (TimeoutException e) {
            throw new AssertionError("URL не содержит ожидаемое значение: " + urlChunk);
        }
    }


    public static String getURL() {
        return currentDriver().getCurrentUrl();
    }

    public static void maximize() {
        currentDriver().manage().window().maximize();
    }

    public static void changeWindowSize(int width, int height) {
        currentDriver().manage().window().setSize(new Dimension(width, height));
    }

    public static String getPageTitle() {
        return currentDriver().getTitle();
    }

    public static void clearCookies() {
        if (WebDriverRunner.hasWebDriverStarted()) {
            Selenide.clearBrowserCookies();
            Selenide.clearBrowserLocalStorage();
        }
    }

    public static void close() {
        WebDriverRunner.closeWebDriver();
    }

    public static byte[] takeScreenshot() {
        byte[] bytes = ((TakesScreenshot) currentDriver()).getScreenshotAs(OutputType.BYTES);

        try (ByteArrayInputStream input = new ByteArrayInputStream(bytes);
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            BufferedImage image = ImageIO.read(input);
            ImageIO.write(image, "jpg", out);

            return out.toByteArray();

        } catch (IOException e) {
            throw new AssertionError("Ошибка при конвертации скриншота в JPG", e);
        }
    }

    public static List<LogEntry> getBrowserLogs() {
        LogEntries log = currentDriver().manage().logs().get("browser");
        List<LogEntry> logList = log.getAll();
        return logList;
    }

    /**
     * Ожидает полную загрузку страницы
     *
     * @param duration Период времени в течение которого вебдрайвер
     *                 будет проверять состояние загрузки страницы
     * @throws TimeoutException Если время вышло, а страница загрузилась не полностью.
     */
    public static void waitLoadPage(Duration duration) {
        WebDriverWait wait = new WebDriverWait(WebDriverActions.currentDriver(), duration);
        try {
            wait.until(webDriver -> {
                String readyState = executeJavaScript("return document.readyState;");
                return (readyState != null && readyState.equals("complete"));
            });
        } catch (TimeoutException ignored) {
            String readyState = executeJavaScript("return document.readyState;");
            AllureHelper.attachText("Debug information: \nСтраница не прогрузилась до конца, readyState: " + readyState, "");
        }
    }

    /**
     * Ожидает полную загрузку страницы 20 сек.
     *
     * @throws TimeoutException Если время вышло, а страница загрузилась не полностью.
     */
    public static void waitLoadPage() {
        waitLoadPage(Duration.ofSeconds(20));
    }

    /**
     * Получить высоту окна
     */
    public static Long getWindowHeight() {
        return (Long) Objects.requireNonNull(executeJs("return window.innerHeight"));
    }

    /**
     * Проверить, что страница найдена
     */
    public static void checkPageIsFound() {
        if (WebDriverActions.getPageTitle().contains("Страница не найдена")) {
            Assert.fail("Ошибка загрузки страницы: заголовок содержит 'Страница не найдена'.");
        }
    }

    @Step("Перейти назад в браузере")
    public static void navigateBack() {
        currentDriver().navigate().back();
    }

    public static boolean isElementNotScrolling(SelenideElement element) {
        Rectangle before = element.getRect();
        Selenide.sleep(500);
        Rectangle after = element.getRect();
        return before.x == after.x && before.y == after.y;
    }
}