package ru.lanit.at.web.app.pages.elements;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Param;
import io.qameta.allure.Step;
import org.openqa.selenium.Keys;
import org.testng.Assert;
import ru.lanit.at.web.app.pages.elements.base.IControl;

import java.io.File;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.executeJavaScript;
import static ru.lanit.at.conditions.CustomWebElementsCondition.shouldBeEmpty;
import static ru.lanit.at.conditions.CustomWebElementsCondition.shouldNotBeEmpty;
import static io.qameta.allure.Allure.step;
import static io.qameta.allure.model.Parameter.Mode.HIDDEN;

public interface IInput extends IControl {

    String INPUT = ".//div[label[normalize-space()='%1$s']]//*[self::textarea or self::input or self::div[@class='fake-input__field']] | " +
            ".//input[@placeholder='%1$s' or @title = '%1$s'] | " +
            ".//textarea[@placeholder='%1$s'] | " +
            ".//input[@id='%1$s'] | " +
            ".//input[@aria-label='%1$s'] | " +
            ".//input[@name='%1$s'] | " +
            ".//div[span[normalize-space()='%1$s']]/input| " +
            ".//input[ancestor::div[normalize-space()='%1$s']]";

    /**
     * Получает коллекцию элементов ввода (input field) по тексту label или тексту placeholder.
     *
     * @param inputName текст label или placeholder, по которому будет произведен поиск полей ввода.
     * @return Selenide элемент ввода, соответствующий заданному тексту.
     */
    default ElementsCollection getInputs(SelenideElement rootElement, String inputName) {
        return rootElement.$$x(INPUT.formatted(inputName));
    }


    /**
     * Шаги с Selenide элементами Input
     */

    default IInput checkInputIsDisplay(String inputName) {
        checkInputIsDisplay(getBaseSelenideElement(), inputName);
        return this;
    }

    default IInput checkInputIsEdited(String inputName) {
        return checkInputIsEdited(getBaseSelenideElement(), inputName);
    }

    @Step("Поле '{inputName}' присутствует")
    default SelenideElement getInputIsDisplay(@Param(mode = HIDDEN) SelenideElement rootElement,
                                              @Param(mode = HIDDEN) String inputName) {
        return getInputs(rootElement, inputName)
                .filter(visible)
                .should(shouldNotBeEmpty().withInputName(inputName))
                .first();
    }

    default IInput checkInputIsDisplay(SelenideElement rootElement, String inputName) {
        getInputIsDisplay(rootElement, inputName);
        return this;
    }

    @Step("Поле '{inputName}' отсутствует.")
    default IInput checkInputIsNotDisplayed(@Param(mode = HIDDEN) SelenideElement rootElement,
                                            @Param(mode = HIDDEN) String inputName) {
        getInputs(rootElement, inputName).should(shouldBeEmpty().withInputName(inputName));
        return this;
    }

    default IInput checkInputIsNotDisplayed(String inputName) {
        return checkInputIsNotDisplayed(getBaseSelenideElement(), inputName);
    }

    @Step("Поле '{inputName}' доступно для редактирования")
    default IInput checkInputIsEdited(@Param(mode = HIDDEN) SelenideElement rootElement,
                                      @Param(mode = HIDDEN) String inputName) {
        getInputIsDisplay(rootElement, inputName)
                .shouldBe(editable.because("Поле '%s' недоступно.".formatted(inputName)));
        return this;
    }

    @Step("Поле '{inputName}' недоступно для редактирования")
    default IInput checkInputNotEditable(@Param(mode = HIDDEN) String inputName) {
        getInputIsDisplay(getBaseSelenideElement(), inputName)
                .shouldNotBe(editable.because("Поле '%s' доступно для редактирования".formatted(inputName)));
        return this;
    }

    @Step("Снять фокус с поля ввода '{inputName}'")
    default IInput blurInput(@Param(mode = HIDDEN) String inputName) {
        executeJavaScript("arguments[0].blur();", checkInputIsDisplay(inputName));
        return this;
    }

    @Step("Нажать на поле '{inputName}'")
    default IInput clickInput(@Param(mode = HIDDEN) String inputName) {
        getInputIsDisplay(getBaseSelenideElement(), inputName).click();
        return this;
    }

    @Step("В поле '{inputName}' ввести '{inputText}'")
    default IInput fillInputWithLabel(@Param(mode = HIDDEN) String inputName,
                                      @Param(mode = HIDDEN) String inputText) {
        getInputIsDisplay(getBaseSelenideElement(), inputName).sendKeys(inputText);
        return this;
    }

    default IInput fillInput(String inputName, String inputText) {
        return fillInput(getBaseSelenideElement(), inputName, inputText);
    }

    @Step("Поле '{inputName}' заполнить значением '{inputText}'")
    default IInput fillInput(@Param(mode = HIDDEN) SelenideElement rootElement,
                             @Param(mode = HIDDEN) String inputName,
                             @Param(mode = HIDDEN) String inputText) {
        getInputIsDisplay(rootElement, inputName).setValue(inputText);
        return this;
    }

    default IInput checkInputValue(String inputName, Object expected) {
        return checkInputValue(getBaseSelenideElement(), inputName, expected);
    }

    @Step("Проверить, что в поле '{inputName}' введён текст '{expected}'")
    default IInput checkInputValue(@Param(mode = HIDDEN) SelenideElement rootElement,
                                   @Param(mode = HIDDEN) String inputName,
                                   @Param(mode = HIDDEN) Object expected) {
        SelenideElement input = getInputIsDisplay(rootElement, inputName);
        input.shouldNotBe(empty.because("Поле %s пустое".formatted(inputName)));
        Assert.assertEquals(input.getValue(), expected, "Значение поля '%s' не совпадает с текстом '%s'".formatted(inputName, expected));
        return this;
    }

    default IInput checkInputIsEmpty(String inputName) {
        return checkInputIsEmpty(getBaseSelenideElement(), inputName);
    }

    @Step("Проверить, что поле '{inputName}' не заполнено")
    default IInput checkInputIsEmpty(@Param(mode = HIDDEN) SelenideElement rootElement,
                                     @Param(mode = HIDDEN) String inputName) {
        Assert.assertTrue(getInputIsDisplay(rootElement, inputName).is(empty), "Поле %s не пустое.".formatted(inputName));
        return this;
    }

    default IInput checkInputIsFocused(String inputName) {
        return checkInputIsFocused(getBaseSelenideElement(), inputName);
    }

    @Step("Поле '{inputName}' в фокусе")
    default IInput checkInputIsFocused(@Param(mode = HIDDEN) SelenideElement rootElement,
                                       @Param(mode = HIDDEN) String inputName) {
        Assert.assertTrue(getInputIsDisplay(rootElement, inputName).is(focused), "Поле %s не в фокусе.".formatted(inputName));
        return this;
    }

    @Step("Очистить поле {inputName}")
    default IInput cleanInput(@Param(mode = HIDDEN) String inputName) {
        getInputIsDisplay(getBaseSelenideElement(), inputName).clear();
        return this;
    }

    default IInput cleanInputByBackspace(String inputName) {
        return cleanInputByBackspace(getBaseSelenideElement(), inputName);
    }

    @Step("Очистить поле '{inputName}' с помощью кнопки 'Backspace'")
    default IInput cleanInputByBackspace(@Param(mode = HIDDEN) SelenideElement rootElement,
                                         @Param(mode = HIDDEN) String inputName) {
        SelenideElement input = getInputIsDisplay(rootElement, inputName);
        if (input.getValue() != null) {
            input.sendKeys(Keys.CONTROL + "A", Keys.BACK_SPACE);
        }
        return this;
    }

    /**
     * @param inputName Имя поля
     * @return значение атрибута 'value'.
     * Если 'value' null - вернет текст.
     * Если текста нет - вернет пустую строку ("").
     */
    default String getValueFromInput(String inputName) {
        return getValueFromInput(getBaseSelenideElement(), inputName);
    }

    default String getValueFromInput(@Param(mode = HIDDEN) SelenideElement rootElement,
                                     @Param(mode = HIDDEN) String inputName) {
        SelenideElement input = getInputIsDisplay(rootElement, inputName);
        String value = input.getValue();
        if (value == null) {
            value = input.getText();
        }
        step("В поле '%s' отображается '%s'.".formatted(inputName, value));
        return value;
    }

    @Step("Прикрепить файл(ы) к полю {inputName}")
    default IInput uploadFiles(@Param(mode = HIDDEN) String inputName,
                               @Param(mode = HIDDEN) File... files) {

        getInputs(getBaseSelenideElement(), inputName)
                .filter(enabled)
                .should(shouldNotBeEmpty().withInputName(inputName))
                .first()
                .uploadFile(files);
        return this;
    }
}