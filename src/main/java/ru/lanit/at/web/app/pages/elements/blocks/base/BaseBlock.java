package ru.lanit.at.web.app.pages.elements.blocks.base;

import org.openqa.selenium.By;
import ru.lanit.at.web.app.pages.elements.*;
import ru.lanit.at.web.app.pages.elements.base.Control;

public class BaseBlock<T extends BaseBlock<T>> extends Control implements IButton, IDropDown, IInput, IText, IElement {

    private static final String BLOCK_WITH_TEXT = "//div[contains(@class,'container')][./div/div='%s']";

    public BaseBlock(String name) {
        super(By.xpath(BLOCK_WITH_TEXT.formatted(name)));
    }

    public BaseBlock(By locator) {
        super(locator);
    }
}