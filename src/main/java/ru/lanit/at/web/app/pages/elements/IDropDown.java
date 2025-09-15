package ru.lanit.at.web.app.pages.elements;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Param;
import io.qameta.allure.Step;
import org.testng.Assert;
import ru.lanit.at.web.app.pages.elements.base.IControl;

import java.time.Duration;
import java.util.List;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.$$x;
import static ru.lanit.at.conditions.CustomWebElementsCondition.shouldBeEmpty;
import static ru.lanit.at.conditions.CustomWebElementsCondition.shouldNotBeEmpty;
import static io.qameta.allure.model.Parameter.Mode.HIDDEN;
import static ru.lanit.at.utils.DataGenerator.getRandomObjectFromList;

public interface IDropDown extends IControl {

    String DROP_DOWN = ".//div[./label[.='%s']]//select";
    String DROP_DOWN_ALL_OPTIONS_XPATH = ".//option";
    String DROP_DOWN_OPTIONS_XPATH = DROP_DOWN_ALL_OPTIONS_XPATH + "[normalize-space(.)='%s']";

    /**
     * Метод для получения коллекции выпадающих списков по тексту.
     *
     * @param rootElement  корневой элемент, в котором будет производиться поиск
     * @param dropDownName текст выпадающего списка
     * @return коллекция {@link ElementsCollection}, содержащая выпадающие списки, соответствующие указанному тексту
     * @throws UnsupportedOperationException если метод не переопределен
     */
    default ElementsCollection getDropDowns(SelenideElement rootElement, String dropDownName) {
        return rootElement.$$x(DROP_DOWN.formatted(dropDownName));
    }

    /**
     * Метод для получения опций выпадающего списка.
     *
     * @param optionDropDown текст опции
     * @return коллекция {@link ElementsCollection}, содержащая опции выпадающего списка, соответствующие указанному тексту
     */
    default ElementsCollection getOptionsDropDown(String optionDropDown) {
        return $$x(DROP_DOWN_OPTIONS_XPATH.formatted(optionDropDown));
    }

    /**
     * Метод для получения опций выпадающего списка.
     *
     * @return коллекция {@link ElementsCollection}, содержащая все опции выпадающего списка
     */
    default ElementsCollection getAllOptionsDropDown() {
        return $$x(DROP_DOWN_ALL_OPTIONS_XPATH);
    }

    /**
     * Проверяет, раскрыт ли выпадающий список
     *
     * @param dropDownName название выпадающего списка
     * @return true - раскрыт, false - закрыт
     */
    private boolean isOpenedDropDown(String dropDownName) {
        SelenideElement dropDown = getDropDownIsDisplay(dropDownName);
        return dropDown.$x(DROP_DOWN_ALL_OPTIONS_XPATH).is(visible, Duration.ofSeconds(5));

    }

    /**
     * Проверяет, закрыт ли выпадающий список
     *
     * @param dropDownName название выпадающего списка
     * @return true - закрыт, false - раскрыт
     */
    private boolean isClosedDropDown(String dropDownName) {
        SelenideElement dropDown = getDropDownIsDisplay(dropDownName);
        return dropDown.$x(DROP_DOWN_ALL_OPTIONS_XPATH).is(not(visible), Duration.ofSeconds(5));

    }

    @Step("Выпадающий список '{dropDownName}' присутствует")
    default SelenideElement getDropDownIsDisplay(@Param(mode = HIDDEN) SelenideElement rootElement,
                                                 @Param(mode = HIDDEN) String dropDownName) {
        return getDropDowns(rootElement, dropDownName)
                .filter(visible)
                .should(shouldNotBeEmpty().withDropdownName(dropDownName))
                .first();
    }

    @Step("Выпадающий список '{dropDownName}' присутствует")
    default SelenideElement getDropDownIsDisplay(@Param(mode = HIDDEN) String dropDownName) {
        return getDropDownIsDisplay(getBaseSelenideElement(), dropDownName);
    }

    default IDropDown checkDropDownIsDisplay(SelenideElement rootElement, String dropDownName) {
        getDropDownIsDisplay(rootElement, dropDownName);
        return this;
    }

    default IDropDown checkDropDownIsDisplay(String dropDownName) {
        return checkDropDownIsDisplay(getBaseSelenideElement(), dropDownName);
    }

    @Step("Выпадающий список '{dropDownName}' отсутствует")
    default IDropDown checkDropDownIsNotDisplay(@Param(mode = HIDDEN) SelenideElement rootElement,
                                                @Param(mode = HIDDEN) String dropDownName) {
        getDropDowns(rootElement, dropDownName)
                .filter(visible)
                .should(shouldBeEmpty().withDropdownName(dropDownName));
        return this;
    }

    default IDropDown checkDropDownIsNotDisplay(String dropDownName) {
        return checkDropDownIsNotDisplay(getBaseSelenideElement(), dropDownName);
    }

    @Step("Раскрыть выпадающий список '{dropDownName}'")
    default IDropDown clickDropDown(@Param(mode = HIDDEN) String dropDownName) {
        getDropDownIsDisplay(dropDownName).click();
        return this;
    }

    @Step("Выпадающий список '{dropDownName}' раскрыт")
    default IDropDown checkDropDownOpened(@Param(mode = HIDDEN) String dropDownName) {
        Assert.assertTrue(isOpenedDropDown(dropDownName), "Выпадающий список '%s' закрыт".formatted(dropDownName));
        return this;
    }

    @Step("Выпадающий список '{dropDownName}' закрыт")
    default IDropDown checkDropDownClosed(@Param(mode = HIDDEN) String dropDownName) {
        Assert.assertFalse(isClosedDropDown(dropDownName), "Выпадающий список '%s' раскрыт".formatted(dropDownName));
        return this;
    }

    @Step("В выпадающем списке '{dropDownName}' выбрать значение '{value}'")
    default IDropDown selectValueDropDown(@Param(mode = HIDDEN) String dropDownName,
                                          @Param(mode = HIDDEN) String value) {
        clickDropDown(dropDownName);
        checkDropDownOpened(dropDownName);
        getOptionsDropDown(value)
                .filter(visible)
                .should(shouldNotBeEmpty().because("В выпадающем списке '%1$s' не найдено значение '%2$s'.".formatted(dropDownName, value)))
                .first()
                .click();

        return this;
    }

    @Step("В выпадающем списке '{dropDownName}' присутствует пункт '{value}'")
    default IDropDown checkDropDownValue(@Param(mode = HIDDEN) String dropDownName,
                                         @Param(mode = HIDDEN) String value) {
        checkDropDownOpened(dropDownName);
        getOptionsDropDown(value)
                .filter(visible)
                .should(shouldNotBeEmpty().because("В выпадающем списке '%1$s' не найдено значение '%2$s'.".formatted(dropDownName, value)));
        return this;
    }

    @Step("В выпадающем списке '{dropDownName}' выбрано значение '{value}'")
    default IDropDown checkSelectedValueDropDown(@Param(mode = HIDDEN) SelenideElement rootElement,
                                                 @Param(mode = HIDDEN) String dropDownName,
                                                 @Param(mode = HIDDEN) String value) {
        getDropDownIsDisplay(rootElement, dropDownName)
                .shouldHave(value(value).or(text(value)).because("Значение выпадающего списка '%1$s' не соответствует ожидаемому: '%2$s'".formatted(dropDownName, value)));
        return this;
    }

    default IDropDown checkSelectedValueDropDown(String dropDownName, String value) {
        return checkSelectedValueDropDown(getBaseSelenideElement(), dropDownName, value);
    }

    @Step("В выпадающем списке '{dropDownName}' выбрать случайное значение")
    default String selectRandomValueDropDown(@Param(mode = HIDDEN) String dropDownName) {
        clickDropDown(dropDownName);
        checkDropDownOpened(dropDownName);

        SelenideElement randomObjectFromList = getRandomObjectFromList(
                getAllOptionsDropDown()
                        .filter(visible)
                        .should(shouldNotBeEmpty().because("В выпадающем списке '%s' не найдено значений.".formatted(dropDownName)))
                        .asFixedIterable()
                        .stream()
                        .toList());
        String targetText = randomObjectFromList.getText();
        randomObjectFromList.click();

        return targetText;
    }

    @Step("Получить список опций в выпадающем списке '{dropDownName}'")
    default List<SelenideElement> getDropDownOptionsList(@Param(mode = HIDDEN) String dropDownName) {
        clickDropDown(dropDownName);
        return getAllOptionsDropDown()
                .filter(visible)
                .should(shouldNotBeEmpty().because("В выпадающем списке '%s' не найдено значений.".formatted(dropDownName)))
                .asFixedIterable().stream().toList();
    }
}