package ru.lanit.at.web.app.pages.elements.tables;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import org.testng.Assert;

import java.util.Iterator;

public interface ICellTable extends IHeaderTable {

    String CELLS = ".//div[@class='cell']";

    /**
     * Находит все ячейки таблицы.
     *
     * @return коллекция элементов ячеек таблицы
     */
    default ElementsCollection getCells(SelenideElement rootElement) {
        return rootElement.$$x(CELLS);
    }

    /**
     * Получение индекса столбца по его названию (первый столбец имеет index = 1)
     *
     * @param headerName название столбца
     * @return индекс столбца
     */
    default int getColumnIndexByNameHeader(String headerName) {
        Iterator<SelenideElement> iterator = getHeaders().asFixedIterable().iterator();
        for (int loop = 1; iterator.hasNext(); loop++)
            if (iterator.next().getText().equalsIgnoreCase(headerName))
                return loop;
        Assert.fail("Не найден столбец с именем '" + headerName + "'.\n" +
                "Может быть дефектом или ошибкой автотеста, проверьте правильность названия данного столбца.");
        return -1;
    }
}
