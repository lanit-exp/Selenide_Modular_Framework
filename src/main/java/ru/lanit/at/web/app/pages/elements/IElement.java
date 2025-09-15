package ru.lanit.at.web.app.pages.elements;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Param;
import io.qameta.allure.Step;
import org.testng.Assert;
import ru.lanit.at.web.app.pages.elements.base.IControl;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.*;
import static ru.lanit.at.conditions.CustomWebElementsCondition.shouldBeEmpty;
import static ru.lanit.at.conditions.CustomWebElementsCondition.shouldNotBeEmpty;
import static io.qameta.allure.model.Parameter.Mode.HIDDEN;
import static org.testng.Assert.assertTrue;
import static ru.lanit.at.utils.DataGenerator.getRandomObjectFromList;

public interface IElement extends IControl {

    int ELEMENT_TIMEOUT = 30;

    /**
     * Находит элемент внутри заданного корневого элемента.
     *
     * @param rootElement корневой элемент, внутри которого будет производиться поиск
     * @return коллекция Selenide элементов
     */
    default ElementsCollection getElements(SelenideElement rootElement, String elementName) {
        throw new UnsupportedOperationException("Необходимо добавить элемент '%s' в свою страницу или вынести общие элементы IElement".formatted(elementName));
    }

    /**
     * Шаги с Selenide элементами
     */

    @Step("Элемент '{elementName}' присутствует")
    default SelenideElement getElementIsDisplay(@Param(mode = HIDDEN) SelenideElement rootElement,
                                                @Param(mode = HIDDEN) String elementName,
                                                @Param(mode = HIDDEN) long duration) {
        return getElements(rootElement, elementName)
                .filter(visible)
                .should(shouldNotBeEmpty().withElementName(elementName), Duration.ofSeconds(duration))
                .first();
    }

    default SelenideElement getElementIsDisplay(SelenideElement rootElement, String elementName) {
        return getElementIsDisplay(rootElement, elementName, ELEMENT_TIMEOUT);
    }

    default SelenideElement getElementIsDisplay(String elementName) {
        return getElementIsDisplay(getBaseSelenideElement(), elementName);
    }

    default IElement checkElementIsDisplay(String elementName) {
        getElementIsDisplay(getBaseSelenideElement(), elementName);
        return this;
    }

    default IElement checkElementIsDisplay(String elementName, long duration) {
        getElementIsDisplay(getBaseSelenideElement(), elementName, duration);
        return this;
    }

    default IElement checkElementIsDisplay(SelenideElement rootElement, String elementName) {
        getElementIsDisplay(rootElement, elementName, ELEMENT_TIMEOUT);
        return this;
    }

    @Step("Элемент '{elementName}' отсутствует")
    default IElement checkElementIsNotDisplay(@Param(mode = HIDDEN) SelenideElement rootElement,
                                              @Param(mode = HIDDEN) String elementName,
                                              @Param(mode = HIDDEN) Integer durationOfSeconds) {
        getElements(rootElement, elementName)
                .filter(visible)
                .should(shouldBeEmpty().withElementName(elementName), Duration.ofSeconds(durationOfSeconds));
        return this;
    }

    default IElement checkElementIsNotDisplay(String elementName) {
        return checkElementIsNotDisplay(getBaseSelenideElement(), elementName);
    }

    default IElement checkElementIsNotDisplay(String elementName, Integer durationOfSeconds) {
        return checkElementIsNotDisplay(getBaseSelenideElement(), elementName, durationOfSeconds);
    }

    default IElement checkElementIsNotDisplay(SelenideElement rootElement, String elementName) {
        return checkElementIsNotDisplay(rootElement, elementName, ELEMENT_TIMEOUT);
    }

    default IElement checkElementIsNotDisplay(String elementName, String innerText) {
        return checkElementIsNotDisplay(getBaseSelenideElement(), elementName, innerText);
    }

    @Step("Нажать на элемент")
    default IElement clickElement(@Param(mode = HIDDEN) SelenideElement targetElement) {
        targetElement.shouldBe(visible.because("Элемент отсутствует.")).click();
        return this;
    }

    @Step("Нажать на элемент '{elementName}'")
    default IElement clickElement(@Param(mode = HIDDEN) String elementName) {
        return clickElement(getBaseSelenideElement(), elementName);
    }

    @Step("Нажать на элемент '{elementName}'")
    default IElement clickElement(@Param(mode = HIDDEN) SelenideElement rootElement,
                                  @Param(mode = HIDDEN) String elementName) {
        getElementIsDisplay(rootElement, elementName).click();
        return this;
    }

    default IElement clickElement(@Param(mode = HIDDEN) String elementName,
                                  @Param(mode = HIDDEN) String exactText) {
        return clickElement(getBaseSelenideElement(), elementName, exactText);
    }

    @Step("Нажать на элемент '{elementName}' с текстом '{exactText}'")
    default IElement clickElement(@Param(mode = HIDDEN) SelenideElement rootElement,
                                  @Param(mode = HIDDEN) String elementName,
                                  @Param(mode = HIDDEN) String exactText) {
        return verifyElementText(rootElement, elementName, exactText);
    }

    @Step("Количество элементов '{elementName}' на странице равно '{amount}'")
    default ElementsCollection checkElementIsDisplay(@Param(mode = HIDDEN) int amount,
                                                     @Param(mode = HIDDEN) String elementName) {
        ElementsCollection elements = getElements(getBaseSelenideElement(), elementName)
                .filter(visible)
                .should(shouldNotBeEmpty().withElementName(elementName), Duration.ofSeconds(ELEMENT_TIMEOUT))
                .should(size(amount).because("Количество элементов '%s' не равно '%s'.".formatted(elementName, amount)), Duration.ofSeconds(30));

        elements.first()
                .scrollIntoView("{block: 'center'}");
        return elements;
    }

    @Step("Элемент {elementName} с текстом {innerText} не отображается")
    default IElement checkElementIsNotDisplay(@Param(mode = HIDDEN) SelenideElement rootElement,
                                              @Param(mode = HIDDEN) String elementName,
                                              @Param(mode = HIDDEN) String innerText) {
        getElements(rootElement, elementName)
                .filter(visible)
                .filterBy(text(innerText))
                .should(shouldBeEmpty().because("Найден элемент '%s' содержащий текст \"%s\". Ожидалось его отсутствие.".formatted(elementName, innerText)));
        return this;
    }

    @Step("Получить значение элемента '{elementName}'")
    default String getElementText(@Param(mode = HIDDEN) SelenideElement rootElement,
                                  @Param(mode = HIDDEN) String elementName) {
        return getElementIsDisplay(rootElement, elementName).getText();
    }

    default String getElementText(String elementName) {
        return getElementText(getBaseSelenideElement(), elementName);
    }

    @Step("Перейти к элементу '{elementName}'")
    default IElement goToElement(@Param(mode = HIDDEN) String elementName) {
        return checkElementIsDisplay(elementName);
    }

    default SelenideElement goToRandomElement(String elementName) {
        return goToRandomElement(getBaseSelenideElement(), elementName);
    }

    @Step("Перейти к произвольному элементу '{elementName}'")
    default SelenideElement goToRandomElement(@Param(mode = HIDDEN) SelenideElement rootElement,
                                              @Param(mode = HIDDEN) String elementName) {
        return getRandomObjectFromList(
                getElements(rootElement, elementName)
                        .filter(visible)
                        .should(shouldNotBeEmpty().withElementName(elementName))
                        .asFixedIterable().stream().toList());
    }

    @Step("Перейти к произвольному элементу '{elementName}' с текстом '{innerText}'")
    default SelenideElement goToRandomElement(@Param(mode = HIDDEN) String elementName,
                                              @Param(mode = HIDDEN) String innerText) {
        return getRandomObjectFromList(
                getElements(getBaseSelenideElement(), elementName)
                        .filter(visible)
                        .should(shouldNotBeEmpty().withElementName(elementName))
                        .filter(text(innerText))
                        .should(shouldNotBeEmpty().because("Не найден элемент '%s' с текстом \"%s\"".formatted(elementName, innerText)))
                        .asFixedIterable()
                        .stream()
                        .toList()
        );
    }

    @Step("Количество элементов '{elementsName}' на странице равно {expectedCount}")
    default IElement checkCountOfElements(@Param(mode = HIDDEN) String elementsName,
                                          @Param(mode = HIDDEN) int expectedCount) {
        int actualCount = getElements(getBaseSelenideElement(), elementsName)
                .filter(visible)
                .should(shouldNotBeEmpty().withElementName(elementsName))
                .size();
        Assert.assertEquals(actualCount, expectedCount, "Количество элементов типа '%s' не соответствует ожидаемому".formatted(elementsName));
        return this;
    }

    @Step("Текст элемента '{elementName}' соответствует '{expectedText}'")
    default IElement verifyElementText(@Param(mode = HIDDEN) SelenideElement rootElement,
                                       @Param(mode = HIDDEN) String elementName,
                                       @Param(mode = HIDDEN) String expectedText) {
        getElements(rootElement, elementName)
                .filter(visible)
                .should(shouldNotBeEmpty().withElementName(elementName), Duration.ofSeconds(ELEMENT_TIMEOUT))
                .filter(exactText(expectedText))
                .should(shouldNotBeEmpty().because("Не найден элемент '%s' с текстом \"%s\"".formatted(elementName, expectedText)), Duration.ofSeconds(30))
                .first()
                .scrollIntoView("{block: 'center'}");
        return this;
    }

    default IElement verifyElementText(String elementName, String expectedText) {
        return verifyElementText(getBaseSelenideElement(), elementName, expectedText);
    }

    @Step("Текст элемента соответствует '{expectedText}'")
    default IElement verifyElementText(@Param(mode = HIDDEN) SelenideElement targetElement,
                                       @Param(mode = HIDDEN) String expectedText) {
        String actualText = targetElement.getText();
        Assert.assertEquals(actualText, expectedText, "Текст элемента не соответствует ожидаемому:");
        return this;
    }

    @Step("Текст элемента '{elementName}' соответствует регулярному выражению '{regex}'")
    default IElement checkElementTextMatchesRegex(@Param(mode = HIDDEN) String elementName,
                                                  @Param(mode = HIDDEN) String regex) {
        String actualText = getElementIsDisplay(elementName).getText();
        boolean matches = actualText.matches(regex);
        assertTrue(matches, "Текст элемента '%s' не соответствует регулярному выражению '%s'.".formatted(actualText, regex));
        return this;
    }

    @Step("Перейти к элементу '{elementName}' с текстом {innerTexts}")
    default SelenideElement goToElement(@Param(mode = HIDDEN) SelenideElement rootElement,
                                        @Param(mode = HIDDEN) String elementName,
                                        @Param(mode = HIDDEN) String... innerTexts) {
        ElementsCollection elements = getElements(rootElement, elementName)
                .filter(visible)
                .should(shouldNotBeEmpty().withElementName(elementName), Duration.ofSeconds(ELEMENT_TIMEOUT));
        return elements.asFixedIterable().stream()
                .filter(el -> Arrays.stream(innerTexts).allMatch(text -> el.getText().contains(text)))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Не найдено ни одного элемента '%s' с текстами: %s"
                        .formatted(elementName, Arrays.toString(innerTexts))))
                .shouldBe(visible);
    }

    default SelenideElement goToElement(String elementName, String... innerTexts) {
        return goToElement(getBaseSelenideElement(), elementName, innerTexts);
    }

    @Step("Перейти к {number} элементу '{elementName}'.")
    default SelenideElement goToElement(@Param(mode = HIDDEN) SelenideElement rootElement,
                                        @Param(mode = HIDDEN) String elementName,
                                        @Param(mode = HIDDEN) int number) {
        if (number <= 0)
            throw new AssertionError("Номер элемента '%d' должен быть больше ноля.".formatted(number));
        var elements = getElements(rootElement, elementName)
                .filter(visible)
                .should(shouldNotBeEmpty().withElementName(elementName));
        if (number > elements.size()) {
            throw new AssertionError("Отсутствует '%d' элемент. Всего элементов - '%d'.".formatted(number, elements.size()));
        }
        return elements.get(number - 1);
    }

    default SelenideElement goToElement(@Param(mode = HIDDEN) String elementName,
                                        @Param(mode = HIDDEN) int number) {
        return goToElement(getBaseSelenideElement(), elementName, number);
    }

    default List<SelenideElement> getElementsList(@Param(mode = HIDDEN) String elementName) {
        return getElementsList(getBaseSelenideElement(), elementName);
    }

    @Step("Получить список элементов '{elementName}'")
    default List<SelenideElement> getElementsList(@Param(mode = HIDDEN) SelenideElement rootElement,
                                                  @Param(mode = HIDDEN) String elementName) {
        return getElements(rootElement, elementName)
                .filter(visible)
                .should(shouldNotBeEmpty().withElementName(elementName), Duration.ofSeconds(ELEMENT_TIMEOUT))
                .asFixedIterable().stream().toList();
    }
}

