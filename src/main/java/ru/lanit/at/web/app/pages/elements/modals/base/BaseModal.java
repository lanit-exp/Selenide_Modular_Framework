package ru.lanit.at.web.app.pages.elements.modals.base;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Param;
import io.qameta.allure.Step;
import io.qameta.allure.model.Parameter;
import lombok.Getter;
import org.openqa.selenium.By;
import ru.lanit.at.web.app.pages.elements.IButton;
import ru.lanit.at.web.app.pages.elements.base.Control;

import static com.codeborne.selenide.Condition.visible;
import static ru.lanit.at.conditions.CustomWebElementsCondition.shouldBeEmpty;
import static ru.lanit.at.conditions.CustomWebElementsCondition.shouldNotBeEmpty;

public class BaseModal extends Control implements IButton {

    @Getter
    private static final BaseModal instance = new BaseModal();

    private static final String MODAL = "//div[contains(@class,'modal') and contains(@class,'opened')]";
    private static final String MODAL_CLOSE_BUTTON = ".//*[./*[contains(@href,'cancel')]]";
    private static final String TITLE = ".//div[contains(@class,'header')][.='%1$s']";

    public BaseModal() {
        super(By.xpath(MODAL));
    }

    public BaseModal(By xpath) {
        super(xpath);
    }

    @Override
    public ElementsCollection getButtons(SelenideElement rootElement, String buttonName) {
        return switch (buttonName) {
            case "X" -> rootElement.$$x(MODAL_CLOSE_BUTTON);
            default -> IButton.super.getButtons(rootElement, buttonName);
        };
    }

    @Step("Модальное окно '{modalName}' присутствует")
    public BaseModal checkModalIsDisplay(@Param(mode = Parameter.Mode.HIDDEN) String modalName) {
        getBaseSelenideElement()
                .$$x(TITLE.formatted(modalName))
                .filter(visible)
                .should(shouldNotBeEmpty().withModalWindowName(modalName));
        return this;
    }

    @Step("Модальное окно '{modalName}' присутствует")
    public BaseModal checkModalIsDisplay(@Param(mode = Parameter.Mode.HIDDEN) String modalName,
                                         @Param(mode = Parameter.Mode.HIDDEN) Boolean ignoreName) {
        SelenideElement modal = ignoreName ?
                getBaseSelenideElement() :
                getBaseSelenideElement().$x(TITLE.formatted(modalName));
        modal.shouldBe(visible.because("Модальное окно '%s' отсутствует.".formatted(modalName)));
        return this;
    }

    @Step("Модальное окно '{modalName}' отсутствует")
    public void checkModalIsNotDisplay(@Param(mode = Parameter.Mode.HIDDEN) String modalName) {
        getBaseSelenideElement()
                .$$x(TITLE.formatted(modalName))
                .filter(visible)
                .should(shouldBeEmpty().withModalWindowName(modalName));
    }

    @Step("Модальное окно '{modalName}' отсутствует")
    public void checkModalIsNotDisplay(@Param(mode = Parameter.Mode.HIDDEN) String modalName,
                                       @Param(mode = Parameter.Mode.HIDDEN) Boolean ignoreName) {
        SelenideElement modal = ignoreName ?
                getBaseSelenideElement() :
                getBaseSelenideElement().$x(TITLE.formatted(modalName));
        modal.shouldNotBe(visible.because("Модальное окно '%s' присутствует.".formatted(modalName)));
    }

}