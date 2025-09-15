package ru.lanit.at.conditions;

import com.codeborne.selenide.CheckResult;
import com.codeborne.selenide.Driver;
import com.codeborne.selenide.WebElementsCondition;
import com.codeborne.selenide.impl.CollectionSource;
import com.codeborne.selenide.impl.DurationFormat;
import ru.lanit.at.errors.WebElementFoundError;
import ru.lanit.at.errors.WebElementNotFoundError;
import org.openqa.selenium.WebElement;
import ru.lanit.at.utils.allure.AllureHelper;
import ru.lanit.at.web.driver.WebDriverActions;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.List;
import java.util.function.Function;

import static ru.lanit.at.conditions.CustomWebElementsCondition.WebElementType.*;

@ParametersAreNonnullByDefault
public class CustomWebElementsCondition extends WebElementsCondition {

    private final DurationFormat df;
    private String name;
    private WebElementType type;
    private final Function<Integer, Boolean> checkSucceeded;
    private boolean expectedToBeEmpty;

    private CustomWebElementsCondition(Function<Integer, Boolean> checkSucceeded) {
        this.df = new DurationFormat();
        this.checkSucceeded = checkSucceeded;
    }

    public CustomWebElementsCondition withElementName(String name) {
        this.name = name;
        this.type = ELEMENT;
        return this;
    }

    public CustomWebElementsCondition withButtonName(String name) {
        this.name = name;
        this.type = BUTTON;
        return this;
    }

    public CustomWebElementsCondition withTableName(String name) {
        this.name = name;
        this.type = TABLE;
        return this;
    }

    public CustomWebElementsCondition withInputName(String name) {
        this.name = name;
        this.type = INPUT;
        return this;
    }

    public CustomWebElementsCondition withCheckboxName(String name) {
        this.name = name;
        this.type = CHECKBOX;
        return this;
    }

    public CustomWebElementsCondition withDropdownName(String name) {
        this.name = name;
        this.type = DROPDOWN;
        return this;
    }

    public CustomWebElementsCondition withRadioButtonName(String name) {
        this.name = name;
        this.type = RADIOBUTTON;
        return this;
    }

    public CustomWebElementsCondition withTitleName(String name) {
        this.name = name;
        this.type = TITLE;
        return this;
    }

    public CustomWebElementsCondition withModalWindowName(String name) {
        this.name = name;
        this.type = MODAL_WINDOW;
        return this;
    }

    public static CustomWebElementsCondition shouldNotBeEmpty() {
        CustomWebElementsCondition condition = new CustomWebElementsCondition(size -> size > 0);
        condition.expectedToBeEmpty = false;
        return condition;
    }

    public static CustomWebElementsCondition shouldBeEmpty() {
        CustomWebElementsCondition condition = new CustomWebElementsCondition(size -> size == 0);
        condition.expectedToBeEmpty = true;
        return condition;
    }

    @Override
    @Nonnull
    @CheckReturnValue
    public CheckResult check(Driver driver, List<WebElement> elements) {
        int size = elements.size();
        return new CheckResult(checkSucceeded.apply(size), size);
    }

    @Override
    public void fail(CollectionSource collection, CheckResult lastCheckResult, @Nullable Exception cause, long timeoutMs) {
        attachDebugInfo(collection, timeoutMs);
        throw expectedToBeEmpty
            ? new WebElementFoundError(type, name, explanation, cause)
            : new WebElementNotFoundError(type, name, explanation, cause);
    }

    @Override
    public boolean missingElementsSatisfyCondition() {
        return expectedToBeEmpty;
    }

    @Override
    public String toString() {
        return "";
    }

    private void attachDebugInfo(CollectionSource collection, long timeoutMs) {
        String info = "XPath: %s\n\nURL: %s\n\nTimeout: %s".formatted(
            collection.getSearchCriteria(),
            WebDriverActions.getURL(),
            df.format(timeoutMs)
        );

        String title = "Debug information";
        AllureHelper.attachText((type == null || name == null)
            ? title
            : "%s for %s '%s'".formatted(title, type.name().toLowerCase(), name), info);
    }

    public enum WebElementType {
        ELEMENT, BUTTON, TABLE,  INPUT, CHECKBOX, DROPDOWN, RADIOBUTTON, TITLE, MODAL_WINDOW
    }
}
