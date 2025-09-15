package ru.lanit.at.utils;

import ru.lanit.at.config.Configs;
import io.qameta.allure.Param;
import io.qameta.allure.Step;
import io.qameta.allure.model.Parameter;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import java.time.Duration;
import java.util.function.Function;

import static ru.lanit.at.web.driver.WebDriverActions.*;

public class AssertsHelper {

    @Step("Название страницы: '{expectedTitle}'")
    public static void assertPageTitle(@Param(mode = Parameter.Mode.HIDDEN) String expectedTitle) {
        try {
            new WebDriverWait(currentDriver(), Duration.ofSeconds(20)).until(ExpectedConditions.titleContains(expectedTitle));
        } catch (TimeoutException e) {
            String actualTitle = currentDriver().getTitle();
            throw new AssertionError(String.format("Заголовок текущей страницы не содержит ожидаемое значение.\nActual title: %s\nExpected contains: %s", actualTitle, expectedTitle));
        }
    }

    @Step("В url страницы содержится: '{expectedURL}'")
    public static void assertPageUrlContains(@Param(mode = Parameter.Mode.HIDDEN) String expectedURL) {
        waitForUrlContains(expectedURL);
        Assert.assertTrue(getURL().contains(expectedURL), "Адрес страницы не соответствует ожидаемому");
    }

    @Step("Url страницы равно: '{expectedURL}'")
    public static void assertPageUrlEquals(@Param(mode = Parameter.Mode.HIDDEN) String expectedURL) {
        waitForUrlContains(expectedURL);
        Assert.assertEquals(getURL(), expectedURL, "Адрес страницы не соответствует ожидаемому");
    }

    public static <V> void waitUntil(Function<Object, V> function, String message) {
        try {
            new FluentWait<>(new Object())
                    .withMessage(message)
                    .withTimeout(Duration.ofMillis(Configs.browser.webDriverBrowserTimeout()))
                    .pollingEvery(Duration.ofMillis(500))
                    .until(function);
        } catch (TimeoutException e) {
            throw new AssertionError(e.getMessage());
        }

    }
}
