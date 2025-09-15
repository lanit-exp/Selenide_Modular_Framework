package ru.lanit.at.web.app.pages.elements;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Param;
import io.qameta.allure.Step;
import org.testng.Assert;
import ru.lanit.at.web.app.pages.elements.base.IControl;

import static com.codeborne.selenide.Condition.*;
import static ru.lanit.at.conditions.CustomWebElementsCondition.shouldBeEmpty;
import static ru.lanit.at.conditions.CustomWebElementsCondition.shouldNotBeEmpty;
import static io.qameta.allure.model.Parameter.Mode.HIDDEN;

public interface ICheckBox extends IControl {

    String INPUT = ".//input";
    String ALL_CHECKBOX = ".//div[./input[@type='checkbox']]";
    String CHECKBOX = ALL_CHECKBOX + "[.='%1$s']";

    /**
     * Извлекает коллекцию чекбоксов, соответствующих указанному тексту.
     *
     * @param rootElement  корневой элемент, в котором будет производиться поиск
     * @param checkBoxName название чекбокса
     * @return коллекция {@link ElementsCollection}, содержащая чекбоксы, соответствующие указанному тексту
     */
    default ElementsCollection getCheckboxes(SelenideElement rootElement, String checkBoxName) {
        return rootElement.$$x(CHECKBOX.formatted(checkBoxName));
    }

    /**
     * Извлекает коллекцию всех чекбоксов дочерних для rootElement.
     *
     * @param rootElement корневой элемент, в котором будет производиться поиск
     * @return коллекция {@link ElementsCollection}, содержащая чекбоксы дочерних для rootElement
     */
    default ElementsCollection getAllCheckboxes(SelenideElement rootElement) {
        return rootElement.$$x(ALL_CHECKBOX);
    }

    /**
     * Проверяет, активирован ли чекбокс
     *
     * @param checkBox SelenideElement чекбокс
     * @return true - активирован, false - деактивирован
     */
    private boolean isCheckBoxSelected(SelenideElement checkBox) {
        return (checkBox.isSelected() || (checkBox.$x(INPUT).exists()) && checkBox.$x(INPUT).isSelected());
    }

    /**
     * Шаги с Selenide элементами CheckBox
     */

    @Step("Чекбокс '{checkBoxName}' присутствует")
    default SelenideElement getCheckboxIsDisplay(@Param(mode = HIDDEN) SelenideElement rootElement,
                                                 @Param(mode = HIDDEN) String checkBoxName) {
        SelenideElement checkBox = getCheckboxes(rootElement, checkBoxName)
                .filter(visible)
                .should(shouldNotBeEmpty().withCheckboxName(checkBoxName))
                .first();
        return checkBox.$x(INPUT).is(clickable) ? checkBox.$x(INPUT) : checkBox;
    }

    default ICheckBox checkCheckboxIsDisplay(SelenideElement rootElement, String checkBoxName) {
        getCheckboxIsDisplay(rootElement, checkBoxName);
        return this;
    }

    @Step("Чекбокс '{checkBoxName}' отсутствует")
    default ICheckBox checkCheckboxIsNotDisplay(@Param(mode = HIDDEN) String checkBoxName) {
        getCheckboxes(getBaseSelenideElement(), checkBoxName)
                .filter(visible)
                .should(shouldBeEmpty().withCheckboxName(checkBoxName));
        return this;
    }

    default ICheckBox checkCheckboxIsDisplay(String checkBoxName) {
        return checkCheckboxIsDisplay(getBaseSelenideElement(), checkBoxName);
    }

    @Step("Установить чекбокс '{checkBoxName} в состояние 'выбран'")
    default ICheckBox setCheckboxIsSelect(@Param(mode = HIDDEN) SelenideElement rootElement,
                                          @Param(mode = HIDDEN) String checkBoxName) {
        SelenideElement checkbox = getCheckboxIsDisplay(rootElement, checkBoxName);
        if (!isCheckBoxSelected(checkbox)) {
            checkbox.click();
        }
        return this;
    }

    default ICheckBox setCheckboxIsSelect(String checkBoxName) {
        setCheckboxIsSelect(getBaseSelenideElement(), checkBoxName);
        return this;
    }

    @Step("Деактивировать чекбокс '{checkBoxName}'")
    default ICheckBox setCheckboxIsNotSelect(@Param(mode = HIDDEN) SelenideElement rootElement,
                                             @Param(mode = HIDDEN) String checkBoxName) {
        SelenideElement checkbox = getCheckboxIsDisplay(rootElement, checkBoxName);
        if (isCheckBoxSelected(checkbox)) {
            checkbox.click();
        }
        return this;
    }

    default ICheckBox setCheckboxIsNotSelect(String checkBoxName) {
        setCheckboxIsNotSelect(getBaseSelenideElement(), checkBoxName);
        return this;
    }

    default ICheckBox checkCheckboxIsSelected(String checkBoxName) {
        return checkCheckboxIsSelected(getBaseSelenideElement(), checkBoxName);
    }

    @Step("Чекбокс '{checkBoxName}' активирован")
    default ICheckBox checkCheckboxIsSelected(@Param(mode = HIDDEN) SelenideElement rootElement,
                                              @Param(mode = HIDDEN) String checkBoxName) {
        Assert.assertTrue(isCheckBoxSelected(getCheckboxIsDisplay(rootElement, checkBoxName)), "Чекбокс '%s' деактивирован".formatted(checkBoxName));
        return this;
    }

    @Step("Чекбокс '{checkBoxName}' деактивирован")
    default ICheckBox checkCheckboxIsNotSelected(@Param(mode = HIDDEN) SelenideElement rootElement,
                                                 @Param(mode = HIDDEN) String checkBoxName) {
        Assert.assertFalse(isCheckBoxSelected(getCheckboxIsDisplay(rootElement, checkBoxName)), "Чекбокс '%s' активирован".formatted(checkBoxName));
        return this;
    }

    default ICheckBox checkCheckboxIsNotSelected(String checkBoxName) {
        return checkCheckboxIsNotSelected(getBaseSelenideElement(), checkBoxName);
    }

    @Step("Чекбокс '{checkBoxName}' недоступен")
    default ICheckBox checkCheckBoxIsDisabled(@Param(mode = HIDDEN) String checkBoxName) {
        SelenideElement checkBox = getCheckboxIsDisplay(getBaseSelenideElement(), checkBoxName);
        checkBox.shouldBe(disabled.because("Чекбокс '%s' доступен".formatted(checkBoxName)));
        return this;
    }
}
