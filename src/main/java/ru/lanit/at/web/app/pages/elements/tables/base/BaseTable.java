package ru.lanit.at.web.app.pages.elements.tables.base;

import org.openqa.selenium.By;
import ru.lanit.at.web.app.pages.elements.IButton;
import ru.lanit.at.web.app.pages.elements.base.Control;
import ru.lanit.at.web.app.pages.elements.tables.IRowTable;

public class BaseTable extends Control implements IRowTable, IButton {

    private static final String TABLE = ".//table";
    private static final String TABLE_WITH_NAME = ".//div[./label[.='%s']]//table";

    public BaseTable() {
        super(By.xpath(TABLE));
    }

    public BaseTable(String name) {
        super(By.xpath(TABLE_WITH_NAME.formatted(name)));
    }

    public BaseTable(Control parent) {
        super(parent, By.xpath(TABLE));
    }

    public BaseTable(Control parent, String name) {
        super(parent, By.xpath(TABLE_WITH_NAME.formatted(name)));
    }
}