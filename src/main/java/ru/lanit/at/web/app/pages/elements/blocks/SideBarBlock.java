package ru.lanit.at.web.app.pages.elements.blocks;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import org.openqa.selenium.By;
import ru.lanit.at.web.app.pages.elements.blocks.base.BaseBlock;

public class SideBarBlock extends BaseBlock {

    private static final String SIDE_BAR_BLOCK = "//ul[contains(@class,'sidebar')]";

    private static final String HOME_ICON_ELEMENT = ".//i[contains(@class,'home')]";
    private static final String PLUS_CIRCLE_ICON_ELEMENT = ".//i[contains(@class,'plus-circle')]";

    public SideBarBlock() {
        super(By.xpath(SIDE_BAR_BLOCK));
    }

    @Override
    public ElementsCollection getElements(SelenideElement rootElement, String elementName) {
        return switch (elementName) {
            case "Иконка 'Плюс в круге'" -> rootElement.$$x(PLUS_CIRCLE_ICON_ELEMENT);
            case "Иконка 'Дом'" -> rootElement.$$x(HOME_ICON_ELEMENT);
            default -> super.getElements(rootElement, elementName);
        };
    }
}
