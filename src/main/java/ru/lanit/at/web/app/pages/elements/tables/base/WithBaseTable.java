package ru.lanit.at.web.app.pages.elements.tables.base;

import ru.lanit.at.web.app.pages.elements.base.Control;

public interface WithBaseTable {

    default BaseTable getBaseTable() {
        if (this instanceof Control control) {
            return new BaseTable(control);
        }
        return new BaseTable();
    }

    default BaseTable getBaseTable(String name) {
        if (this instanceof Control control) {
            return new BaseTable(control, name);
        }
        return new BaseTable(name);
    }
}
