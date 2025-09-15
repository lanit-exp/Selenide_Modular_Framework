package ru.lanit.at.utils;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Param;
import io.qameta.allure.Step;
import org.openqa.selenium.support.Color;
import org.testng.Assert;
import ru.lanit.at.utils.asserts.AssertsManager;

import static io.qameta.allure.model.Parameter.Mode.HIDDEN;
import static ru.lanit.at.utils.AssertsHelper.waitUntil;

public class StyleHelper {

    /**
     * Возвращает цвет текста элемента в формате 'hex'
     */
    public static String getElementColor(SelenideElement element) {
        return Color.fromString(element.getCssValue("color")).asHex();
    }

    /**
     * Проверка на соответствие цвета текста элемента ожидаемому
     */
    public static void checkElementColor(SelenideElement element, ColorDefinition color) {
        AssertsManager.getAssertsManager().softAssert().assertEquals(
                getElementColor(element), color.getHex(), "Цвет элемента не совпадает с ожидаемым");
    }

    /**
     * Возвращает цвет фона элемента в формате 'hex'
     */
    public static String getElementBackgroundColor(SelenideElement element) {
        return Color.fromString(element.getCssValue("background-color")).asHex();
    }

    @Step("Проверить, что цвет соответствует заявленному: '{color.name}'")
    public static void checkElementBackgroundColor(@Param(mode = HIDDEN) SelenideElement element,
                                                   @Param(mode = HIDDEN) ColorDefinition color) {
        waitUntil(driver -> {
            String currentColor = Color.fromString(element.getCssValue("background-color")).asHex();
            return color.getHex().equals(currentColor);
        }, "Атрибут 'background-color' не равен " + color);
    }

    @Step("Проверить, что цвет элемента соответствует {color.name}")
    public static void checkElementColorHex(@Param(mode = HIDDEN) SelenideElement element,
                                            @Param(mode = HIDDEN) String cssPropertyName,
                                            @Param(mode = HIDDEN) ColorDefinition color) {
        Assert.assertEquals(Color.fromString(element.getCssValue(cssPropertyName)).asHex(), color.getHex(),
                "Цвет не соответствует " + color);
    }

    @Step("Проверить, что цвет элемента соответствует '{color.name}'")
    public static void checkElementColorRGB(@Param(mode = HIDDEN) SelenideElement element,
                                            @Param(mode = HIDDEN) String cssPropertyName,
                                            @Param(mode = HIDDEN) ColorDefinition color) {
        waitUntil(driver -> {
            String cssColorValue = element.getCssValue(cssPropertyName);
            return cssColorValue.contains(color.getRgb());
        }, "Цвет элемента '%s' отличается от искомого %s".formatted(cssPropertyName, color));
    }

    @Step("Проверить, что цвет соответствует заявленному: '{color.name}'")
    public static void checkElementBackgroundColor(@Param(mode = HIDDEN) String actualColor,
                                                   @Param(mode = HIDDEN) ColorDefinition color) {
        String expectedColor = actualColor.contains("rgb")
                ? color.getRgb()
                : color.getHex();
        AssertsManager.getAssertsManager().softAssert().assertEquals(
                actualColor, expectedColor, "Цвет элемента не совпадает с ожидаемым");
    }
}