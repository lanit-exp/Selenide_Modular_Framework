package ru.lanit.at.web.app.pages.elements;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Param;
import io.qameta.allure.Step;
import org.testng.Assert;
import ru.lanit.at.web.app.pages.elements.base.IControl;

import static com.codeborne.selenide.Condition.clickable;
import static com.codeborne.selenide.Condition.visible;
import static ru.lanit.at.conditions.CustomWebElementsCondition.shouldNotBeEmpty;
import static io.qameta.allure.model.Parameter.Mode.HIDDEN;

public interface IRadioButton extends IControl {

    String INPUT = ".//input";
    String ALL_RADIO_BUTTON = ".//div[./input[@type='radio']]";
    String RADIO_BUTTON = ALL_RADIO_BUTTON + "[.='%1$s']";

    /**
     * Извлекает коллекцию радиокнопок, соответствующих указанному тексту.
     *
     * @param rootElement     корневой элемент, в котором будет производиться поиск
     * @param radioButtonName название радиокнопки
     * @return коллекция {@link ElementsCollection}, содержащая радиокнопки, соответствующие указанному тексту
     */
    default ElementsCollection getRadioButtons(SelenideElement rootElement, String radioButtonName) {
        return rootElement.$$x(RADIO_BUTTON.formatted(radioButtonName));
    }

    /**
     * Проверяет, активирована ли радиокнопка
     *
     * @param radioButton SelenideElement радиокнопка
     * @return true - активирован, false - деактивирован
     */
    default boolean isRadioButtonSelected(SelenideElement radioButton) {
        return radioButton.isSelected();
    }

    /**
     * Шаги с Selenide элементами RadioButtons
     */

    @Step("Радиокнопка '{radioButtonName}' присутствует")
    default SelenideElement checkRadioButtonIsDisplayed(@Param(mode = HIDDEN) SelenideElement rootElement,
                                                        @Param(mode = HIDDEN) String radioButtonName) {
        SelenideElement radioButton = getRadioButtons(rootElement, radioButtonName)
                .filter(visible)
                .should(shouldNotBeEmpty().withRadioButtonName(radioButtonName))
                .first();
        return radioButton.$x(INPUT).is(clickable) ? radioButton.$x(INPUT) : radioButton;
    }

    default SelenideElement checkRadioButtonIsDisplayed(String radioButtonName) {
        return checkRadioButtonIsDisplayed(getBaseSelenideElement(), radioButtonName);
    }

    @Step("Установить радиокнопку '{radioButtonName}' в состояние 'выбран'")
    default void setRadioButtonIsSelect(@Param(mode = HIDDEN) String radioButtonName) {
        SelenideElement radioButton = checkRadioButtonIsDisplayed(radioButtonName);
        if (!isRadioButtonSelected(radioButton)) {
            radioButton.click();
        }
    }

    @Step("Радиокнопка '{radioButtonName}' активирована")
    default SelenideElement checkRadioButtonIsSelected(@Param(mode = HIDDEN) String radioButtonName) {
        SelenideElement radioButton = checkRadioButtonIsDisplayed(radioButtonName);
        Assert.assertTrue(isRadioButtonSelected(radioButton), "Радиокнопка '%s' не активирована");
        return radioButton;
    }
}