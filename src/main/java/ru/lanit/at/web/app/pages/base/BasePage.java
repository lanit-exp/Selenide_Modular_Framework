package ru.lanit.at.web.app.pages.base;

import com.codeborne.selenide.SelenideElement;
import lombok.Getter;
import ru.lanit.at.web.app.pages.elements.IElement;
import ru.lanit.at.web.app.pages.elements.blocks.WithSideBarBlock;

import static com.codeborne.selenide.Selenide.$x;
import static ru.lanit.at.web.IWebBaseTest.app;

/**
 * Базовые методы взаимодействия со страницами
 */
public abstract class BasePage implements IElement, WithSideBarBlock {

    @Getter
    protected String pageUrl;

    public BasePage(String pageUrl) {
        this.pageUrl = pageUrl;
    }

    public void open() {
        app.open(pageUrl);
    }

    @Override
    public SelenideElement getBaseSelenideElement() {
        return $x("/*");
    }
}