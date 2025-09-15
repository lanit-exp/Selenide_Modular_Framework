package ru.lanit.at.web.app.pages.elements.base;

import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import org.openqa.selenium.By;

public abstract class Control implements IControl {

    private final By LOCATOR;
    private final Control PARENT;

    private final ThreadLocal<SelenideElement> selenideElement = ThreadLocal.withInitial(() -> null);

    public Control(By locator) {
        this.LOCATOR = locator;
        this.PARENT = null;
    }

    public Control(Control parent, By locator) {
        this.LOCATOR = locator;
        this.PARENT = parent;
    }

    @Override
    public final SelenideElement getBaseSelenideElement() {
        SelenideElement element = selenideElement.get();
        if (element == null) {
            element = PARENT == null ?
                    Selenide.$(LOCATOR) :
                    PARENT.getBaseSelenideElement().find(LOCATOR);
            selenideElement.set(element);
        }
        return element;
    }
}
