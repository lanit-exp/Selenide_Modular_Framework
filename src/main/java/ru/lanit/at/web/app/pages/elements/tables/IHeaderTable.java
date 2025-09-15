package ru.lanit.at.web.app.pages.elements.tables;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Param;
import io.qameta.allure.Step;
import ru.lanit.at.web.app.pages.elements.IInput;
import ru.lanit.at.web.app.pages.elements.base.IControl;

import java.util.Arrays;
import java.util.List;

import static com.codeborne.selenide.Condition.visible;
import static ru.lanit.at.conditions.CustomWebElementsCondition.shouldNotBeEmpty;
import static io.qameta.allure.model.Parameter.Mode.HIDDEN;

public interface IHeaderTable extends IControl, IInput {

    String HEADERS = ".//div[@class='header__title']";
    String HEADERS_WITH_NAME = HEADERS + "[normalize-space(.)='%1$s']";
    String SUB_HEADER = HEADERS_WITH_NAME + "/parent::div//div[@class='header__children']//div[@class='header__title'][normalize-space(.)='%2$s']";

    String INPUT_FOR_FILTER = "./parent::div[@class='header']//div[@class='header__filter']//input";

    /**
     * Находит все заголовки в таблице (включая вложенные).
     *
     * @return коллекция элементов заголовков
     */
    default ElementsCollection getHeaders() {
        return getBaseSelenideElement().$$x(HEADERS);
    }

    /**
     * Находит все заголовки в таблице с заданным именем.
     *
     * @param headerName имя заголовка для поиска
     * @return коллекция элементов заголовки с заданным именем
     */
    default ElementsCollection getHeaders(String headerName) {
        return getBaseSelenideElement().$$x(HEADERS_WITH_NAME.formatted(headerName));
    }

    @Override
    default ElementsCollection getInputs(SelenideElement rootElement, String inputName) {
        return switch (inputName) {
            case "Поле для фильтрации" -> rootElement.$$x(INPUT_FOR_FILTER);
            default -> IInput.super.getInputs(rootElement, inputName);
        };
    }

    /**
     * Находит все подзаголовки в таблице с заданным именем по названию родительского заголовка.
     *
     * @param parentHeaderName имя родительского заголовка для поиска
     * @param subHeaderName    имя подзаголовка для поиска
     * @return коллекция элементов подзаголовки с заданным именем
     */
    default ElementsCollection getSubHeaders(String parentHeaderName, String subHeaderName) {
        return getBaseSelenideElement().$$x(SUB_HEADER.formatted(parentHeaderName, subHeaderName));
    }

    @Step("Заголовок '{headerName}' в таблице присутствует")
    default SelenideElement getHeaderIsDisplay(@Param(mode = HIDDEN) String headerName) {
        return getHeaders(headerName)
                .filter(visible)
                .should(shouldNotBeEmpty().because("Заголовок '%s' в таблице отсутствует".formatted(headerName)))
                .first();
    }

    default IHeaderTable checkHeaderIsDisplay(String headerName) {
        getHeaderIsDisplay(headerName);
        return this;
    }

    @Step("У заголовка '{headerName}' присутствует поле '{inputName}'")
    default IHeaderTable checkHeaderInputIsDisplay(String headerName, String inputName) {
        checkInputIsDisplay(getHeaderIsDisplay(headerName), inputName);
        return this;
    }

    @Step("Подзаголовок '{parentHeader}' -> '{subHeader}' в таблице присутствует")
    default IHeaderTable checkSubHeaderIsDisplay(@Param(mode = HIDDEN) String parentHeader,
                                                 @Param(mode = HIDDEN) String subHeader) {
        getSubHeaders(parentHeader, subHeader)
                .filter(visible)
                .should(shouldNotBeEmpty().because("Подзаголовок '%s' -> '%s' в таблице отсутствует".formatted(parentHeader, subHeader)));
        return this;
    }

    default IHeaderTable checkHeaderIsDisplay(String... headerNames) {
        Arrays.stream(headerNames).forEach(this::checkHeaderIsDisplay);
        return this;
    }

    @Step("Получить список заголовков таблицы")
    default List<SelenideElement> getHeadersList() {
        return getHeaders()
                .filter(visible)
                .shouldBe(CollectionCondition.sizeGreaterThan(0).because("В таблице отсутствуют заголовки."))
                .asFixedIterable().stream().toList();
    }
}
