package ru.lanit.at.web.app.pages.elements.tables;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Param;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

import java.util.List;

import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static ru.lanit.at.conditions.CustomWebElementsCondition.shouldNotBeEmpty;
import static io.qameta.allure.model.Parameter.Mode.HIDDEN;
import static ru.lanit.at.utils.DataGenerator.getRandomObjectFromList;

public interface IRowTable extends ICellTable {

    String ROWS = ".//div[@class='row']";
    String ROWS_ANCESTOR = ROWS.replaceFirst(".//", "ancestor::");

    /**
     * Находит все строки таблицы.
     *
     * @return коллекция элементов строк таблицы
     */
    default ElementsCollection getRows() {
        return getBaseSelenideElement().$$x(ROWS);
    }

    /**
     * Получение ячеек по индексу столбца
     *
     * @param columnIndex индекс столбца
     * @return все ячейки столбца
     */
    default ElementsCollection getCellsByColumnIndex(int columnIndex) {
        return getBaseSelenideElement().$$x(ROWS + CELLS.replaceFirst(".", "") + "[" + columnIndex + "]");
    }

    /**
     * Получение ячеек по названию столбца
     *
     * @param headerName название столбца
     * @return все ячейки столбца
     */
    default ElementsCollection getCellsByHeaderName(String headerName) {
        return getCellsByColumnIndex(getColumnIndexByNameHeader(headerName));
    }


    /**
     * Шаги с Selenide элементами Rows
     */

    @Step("Строка с текстом {text} в столбце {headerName} присутствует")
    default SelenideElement checkRowWihTextInColumnIsDisplay(@Param(mode = HIDDEN) String text,
                                                             @Param(mode = HIDDEN) String headerName) {
        return getCellsByHeaderName(headerName)
                .filter(visible)
                .should(shouldNotBeEmpty().because("Ячейки в столбце '%s' не найдены.".formatted(text)))
                .filter(text(text))
                .should(shouldNotBeEmpty().because("Строка с текстом '%s' в столбце '%s' не найдена.".formatted(text, headerName)))
                .first()
                .$(By.xpath(ROWS_ANCESTOR))
                .shouldBe(visible);
    }

    @Step("Строка с текстом '{text}' присутствует")
    default SelenideElement checkRowWihTextIsDisplay(@Param(mode = HIDDEN) String text) {
        return getRows()
                .filter(visible)
                .filter(text(text).because("Строка с текстом '%s' не найдена."))
                .should(shouldNotBeEmpty().because("Строка с текстом '%s' не найдена.".formatted(text)))
                .first();
    }

    @Step("Получить список строк")
    default List<SelenideElement> getVisibleRowsList() {
        return getRows()
                .filter(visible)
                .shouldBe(sizeGreaterThan(0).because("Не найдены строки в таблицы."))
                .asFixedIterable().stream().toList();
    }

    @Step("Перейти к произвольной строке")
    default SelenideElement getRandomRow() {
        return getRandomObjectFromList(getVisibleRowsList());
    }
}