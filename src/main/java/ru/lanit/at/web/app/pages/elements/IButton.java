package ru.lanit.at.web.app.pages.elements;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Param;
import io.qameta.allure.Step;
import ru.lanit.at.web.app.pages.elements.base.IControl;

import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

import static com.codeborne.selenide.Condition.*;
import static ru.lanit.at.conditions.CustomWebElementsCondition.shouldBeEmpty;
import static ru.lanit.at.conditions.CustomWebElementsCondition.shouldNotBeEmpty;
import static io.qameta.allure.model.Parameter.Mode.HIDDEN;

public interface IButton extends IControl {

    String BUTTON = ".//button[normalize-space(.) = '%1$s' or normalize-space(text()) = '%1$s' or @title='%1$s'] | " +
            ".//button[.//*[normalize-space(.) ='%1$s'] or @name = '%1$s'] | " +
            ".//a[normalize-space(.) = '%1$s'] | " +
            ".//a[@title = '%1$s'] | " +
            ".//div[./*/*[@href] and normalize-space(.)='%1$s'] | " +
            ".//*[self::div or self::a or self::span][(contains(@class, 'Button') or contains(@class, 'button') or contains(@class,'plex-tab-bar-item')) and not(*) and (.='%1$s' or text() = '%1$s')]";

    /**
     * Находит все кнопки с заданным именем в указанном корневом элементе.
     *
     * @param rootElement корневой элемент, в котором будет производиться поиск
     * @param buttonName  имя кнопки для поиска
     * @return коллекция элементов кнопок с заданным именем
     */
    default ElementsCollection getButtons(SelenideElement rootElement, String buttonName) {
        return rootElement.$$x(BUTTON.formatted(buttonName));
    }

    /**
     * Шаги с Selenide элементами Button
     */

    default IButton getButtonIsDisplay(String... buttonNames) {
        Arrays.stream(buttonNames).forEach(this::getButtonIsDisplay);
        return this;
    }

    default SelenideElement getButtonIsDisplay(String buttonName) {
        return getButtonIsDisplay(getBaseSelenideElement(), buttonName);
    }

    @Step("Кнопка '{buttonName}' присутствует")
    default SelenideElement getButtonIsDisplay(@Param(mode = HIDDEN) SelenideElement rootElement,
                                               @Param(mode = HIDDEN) String buttonName) {
        return getButtons(rootElement, buttonName)
                .filter(visible)
                .should(shouldNotBeEmpty().withButtonName(buttonName))
                .first();
    }

    default IButton checkButtonIsDisplay(SelenideElement rootElement, String buttonName) {
        getButtonIsDisplay(rootElement, buttonName);
        return this;
    }

    default IButton checkButtonIsDisplay(String buttonName) {
        return checkButtonIsDisplay(getBaseSelenideElement(), buttonName);
    }

    @Step("Кнопка '{buttonName}' отсутствует")
    default IButton checkButtonIsNotDisplay(@Param(mode = HIDDEN) SelenideElement rootElement,
                                            @Param(mode = HIDDEN) String buttonName) {
        getButtons(rootElement, buttonName)
                .filter(visible)
                .should(shouldBeEmpty().withButtonName(buttonName));
        return this;
    }

    default IButton checkButtonIsNotDisplay(String buttonName) {
        return checkButtonIsNotDisplay(getBaseSelenideElement(), buttonName);
    }

    default IButton clickButton(String buttonName) {
        clickButton(getBaseSelenideElement(), buttonName);
        return this;
    }

    @Step("Нажать на кнопку '{buttonName}'")
    default IButton clickButton(@Param(mode = HIDDEN) SelenideElement rootElement,
                                @Param(mode = HIDDEN) String buttonName) {
        getButtonIsDisplay(rootElement, buttonName).click();
        return this;
    }

    @Step("Нажать на кнопку '{buttonName}' '{repeatCount} раз(а)'")
    default IButton clickButton(@Param(mode = HIDDEN) SelenideElement rootElement,
                                @Param(mode = HIDDEN) String buttonName,
                                @Param(mode = HIDDEN) int repeatCount) {
        IntStream.range(0, repeatCount).forEach(i -> getButtonIsDisplay(rootElement, buttonName).click());
        return this;
    }

    @Step("Кнопка '{buttonName}' не кликабельна")
    default IButton checkButtonIsNotClickable(@Param(mode = HIDDEN) SelenideElement rootElement,
                                              @Param(mode = HIDDEN) String buttonName) {
        getButtonIsDisplay(rootElement, buttonName)
                .shouldNotBe(clickable.because("Кнопка '%s' кликабельна".formatted(buttonName)));
        return this;
    }

    default IButton checkButtonIsNotClickable(String buttonName) {
        return checkButtonIsNotClickable(getBaseSelenideElement(), buttonName);
    }

    @Step("Кнопка '{buttonName}' кликабельна")
    default IButton checkButtonIsClickable(@Param(mode = HIDDEN) String buttonName) {
        getButtonIsDisplay(buttonName)
                .shouldBe(clickable.because("Кнопка '%s' не кликабельна".formatted(buttonName)));
        return this;
    }


    @Step("Кнопка '{buttonName}' не активна")
    default IButton checkButtonIsDisabled(@Param(mode = HIDDEN) SelenideElement rootElement,
                                          @Param(mode = HIDDEN) String buttonName) {

        SelenideElement button = getButtonIsDisplay(rootElement, buttonName);
        button.shouldHave(
                attributeMatching("class", ".*[Dd]isabled.*")
                        .or(attribute("disabled").because("Кнопка '%s' активна".formatted(buttonName)))
        );
        return this;
    }

    default IButton checkButtonIsDisabled(String buttonName) {
        return checkButtonIsDisabled(getBaseSelenideElement(), buttonName);
    }

    default IButton checkButtonIsActive(String buttonName) {
        return checkButtonIsActive(getBaseSelenideElement(), buttonName);
    }

    @Step("Кнопка '{buttonName}' активна")
    default IButton checkButtonIsActive(@Param(mode = HIDDEN) SelenideElement rootElement,
                                        @Param(mode = HIDDEN) String buttonName) {
        SelenideElement button = getButtonIsDisplay(rootElement, buttonName);
        button.shouldHave(
                attributeMatching("class", ".*active.*")
                        .because("Кнопка '%s' неактивна".formatted(buttonName))
        );
        return this;
    }

    @Step("Кнопка '{buttonName}' доступна")
    default IButton checkButtonIsEnabled(@Param(mode = HIDDEN) SelenideElement rootElement,
                                         @Param(mode = HIDDEN) String buttonName) {

        SelenideElement button = getButtonIsDisplay(rootElement, buttonName);
        button.shouldNotHave(
                attributeMatching("class", ".*disabled.*")
                        .or(attribute("disabled").because("Кнопка '%s' активна".formatted(buttonName)))
        );
        return this;
    }

    default IButton checkButtonIsEnabled(String buttonName) {
        return checkButtonIsEnabled(getBaseSelenideElement(), buttonName);
    }

    @Step("Получить список кнопок '{buttonName}'")
    default List<SelenideElement> getButtonsList(@Param(mode = HIDDEN) SelenideElement rootElement,
                                                 @Param(mode = HIDDEN) String buttonName) {
        return getButtons(rootElement, buttonName)
                .filter(visible)
                .should(shouldNotBeEmpty().withButtonName(buttonName))
                .asFixedIterable().stream().toList();
    }

    @Step("Кнопка '{buttonName}' выбрана")
    default IButton checkButtonIsSelected(@Param(mode = HIDDEN) SelenideElement rootElement,
                                          @Param(mode = HIDDEN) String buttonName) {
        getButtonIsDisplay(rootElement, buttonName)
                .shouldBe(attributeMatching("class", ".*selected.*").because("Кнопка '%s' не выбрана."));
        return this;
    }

    default IButton checkButtonIsSelected(String buttonName) {
        return checkButtonIsSelected(getBaseSelenideElement(), buttonName);
    }

    default List<SelenideElement> getButtonsList(String buttonName) {
        return getButtonsList(getBaseSelenideElement(), buttonName);
    }
}