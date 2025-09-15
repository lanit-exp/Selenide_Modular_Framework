package ru.lanit.at.web.app.pages.elements;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Param;
import io.qameta.allure.Step;
import ru.lanit.at.web.app.pages.elements.base.IControl;

import java.time.Duration;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$x;
import static ru.lanit.at.conditions.CustomWebElementsCondition.shouldNotBeEmpty;
import static io.qameta.allure.model.Parameter.Mode.HIDDEN;

public interface IText extends IControl {

    String TEXT = ".//*[normalize-space(string(.))=%1$s or normalize-space(translate(., ' ', ' '))=%1$s]";
    String TITLE = ".//*[(contains(@class, 'title') and normalize-space(.)=%1$s) or @title=%1$s] | " +
            ".//h1[normalize-space(translate(., ' ', ' '))=%1$s]";

    /**
     * Находит заголовки, содержащие указанный текст.
     *
     * @param titleName текст, который должен содержаться в заголовке
     * @return коллекцию Selenide, содержащую указанный текст
     */
    default ElementsCollection getTitles(SelenideElement rootElement, String titleName) {
        return rootElement.$$x(TITLE.formatted(escapeXPathText(titleName)));
    }

    /**
     * Находит коллекцию элементов с точным совпадением текста.
     *
     * @param rootElement корневой элемент, в котором будет производиться поиск
     * @param text        текст, который должен точно совпадать с текстом элемента
     * @return элемент Selenide, который содержит указанный текст
     */
    default ElementsCollection getTexts(SelenideElement rootElement, String text) {
        return rootElement.$$x(TEXT.formatted(escapeXPathText(text)));
    }

    @Step("Текст '{text}' присутствует")
    default SelenideElement getTextIsDisplay(@Param(mode = HIDDEN) SelenideElement rootElement,
                                             @Param(mode = HIDDEN) String text) {
        return getTexts(rootElement, text)
                .filter(visible)
                .shouldBe(shouldNotBeEmpty().because("Элемент с текстом '%s' не найден.".formatted(text)))
                .first();
    }

    default IText checkTextIsDisplay(@Param(mode = HIDDEN) String text) {
        getTextIsDisplay(getBaseSelenideElement(), text);
        return this;
    }

    @Step("На странице присутствует заголовок: '{text}'")
    default IText checkTitleExist(@Param(mode = HIDDEN) String text) {
        $x(TITLE.formatted(escapeXPathText(text)))
                .shouldBe(visible.because("На странице отсутствует заголовок '%s'".formatted(text)),
                        Duration.ofSeconds(20));
        return this;
    }

    @Step("Заголовок '{titleName}' присутствует")
    default IText checkTitleIsDisplay(@Param(mode = HIDDEN) SelenideElement rootElement,
                                      @Param(mode = HIDDEN) String titleName) {
        getTitles(rootElement, titleName)
                .filter(visible)
                .shouldBe(shouldNotBeEmpty().withTitleName(titleName))
                .first();
        return this;
    }

    default IText checkTitleIsDisplay(String titleName) {
        return checkTitleIsDisplay(getBaseSelenideElement(), titleName);
    }

    /**
     * Экранирует строку для безопасного использования в XPath выражениях,
     * содержащих символы одинарных и двойных кавычек.
     */
    private static String escapeXPathText(String text) {
        if (text.contains("'")) {
            if (text.contains("\"")) {
                StringBuilder result = new StringBuilder("concat(");
                for (int i = 0; i < text.length(); i++) {
                    char c = text.charAt(i);
                    if (c == '\'') {
                        result.append("\"'\"");
                    } else if (c == '"') {
                        result.append("'\"'");
                    } else {
                        result.append("'").append(c).append("'");
                    }
                    if (i < text.length() - 1) {
                        result.append(", ");
                    }
                }
                result.append(")");
                return result.toString();
            } else {
                return "\"" + text + "\"";
            }
        } else {
            return "'" + text + "'";
        }
    }
}