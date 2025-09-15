package ru.lanit.at.web.app.pages.example;

import ru.lanit.at.web.app.pages.base.BasePage;
import ru.lanit.at.web.app.pages.elements.*;
import ru.lanit.at.web.app.pages.elements.blocks.base.WithBaseBlock;

public class CreateTicketPage extends BasePage implements IDropDown, IInput, IButton, IText, WithBaseBlock {
    public CreateTicketPage(String pageUrl) {
        super(pageUrl);
    }
}
