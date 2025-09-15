package ru.lanit.at.utils;

import com.codeborne.selenide.SelenideElement;
import lombok.Getter;
import org.testng.Assert;
import ru.lanit.at.web.driver.WebDriverActions;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static java.util.Objects.requireNonNull;

/**
 * Класс описывает минимальный прямоугольник в котором содержится вебэлемент и его координаты в окне.
 * <p>
 * top - координата верхней границы прямоугольника от верхней границы окна;
 * bottom - координата нижней границы прямоугольника от верхней границы окна;
 * left - координата левой границы прямоугольника от левой границы окна;
 * right - координата правой границы прямоугольника от левой границы окна;
 * width - ширина прямоугольника;
 * height - высота прямоугольника.
 */
@Getter
public class RectangleOfWebElementHelper {
    private final Long top;
    private final Long bottom;
    private final Long left;
    private final Long right;
    private final Long width;
    private final Long height;

    private RectangleOfWebElementHelper(Map<String, Long> coordinates) {
        top = coordinates.get("top");
        height = coordinates.get("height");
        bottom = top + height;
        left = coordinates.get("left");
        width = coordinates.get("width");
        right = left + width;
    }

    /**
     * Создает прямоугольник вебэлемента с координатами.
     */
    public static RectangleOfWebElementHelper getRectangle(SelenideElement element) {
        Map<String, Long> coordinates = new HashMap<>();
        Object o = requireNonNull(WebDriverActions.executeJs(
                        "var rect = arguments[0].getBoundingClientRect();" +
                                "return { top: rect.top, left: rect.left, width: rect.width, height: rect.height};", element),
                "На странице отсутствует элемент '%s'".formatted(element.getSearchCriteria()));
        Arrays.stream(o.toString().replaceAll("^.|.$", "").split(", "))
                .forEach(e -> {
                    String[] pair = e.split("=");
                    coordinates.put(pair[0], Double.valueOf(pair[1]).longValue());
                });
        return new RectangleOfWebElementHelper(coordinates);
    }

    /**
     * Проверить нахождение прямоугольника в верхней части экрана
     */
    public boolean isRectangleOnTop() {
        return this.bottom <= WebDriverActions.getWindowHeight() / 2;
    }

    /**
     * Проверить нахождение прямоугольника на экране
     * Возвращает true, если элемент полностью виден на экране
     */
    public boolean isRectangleOnScreen() {
        return this.bottom <= WebDriverActions.getWindowHeight() && this.bottom > 0
                && this.top < WebDriverActions.getWindowHeight() && this.top >= 0;
    }

    /**
     * Проверить нахождение прямоугольника на экране
     * Возвращает true, если элемент виден более чем на 50% на экране
     */
    public boolean isTopHalfOfRectangleVisible() {
        long halfBottom = this.top + (this.bottom - this.top) / 2;
        return halfBottom <= WebDriverActions.getWindowHeight()
                && this.top < WebDriverActions.getWindowHeight() && this.top >= 0;
    }

    /**
     * Проверить положение проверяемого элемента относительно другого элемента.
     *
     * @param type            - Тип проверяемого положения
     * @param checkingElement - проверяемый элемент
     * @param relativeElement - элемент относительно которого проверяем
     */
    public static void checkElementsPosition(SelenideElement checkingElement,
                                             SelenideElement relativeElement,
                                             PositionType type) {
        requireNonNull(checkingElement, "Проверяемый элемент не должен быть null.");
        requireNonNull(relativeElement, "Элемент относительно которого проверяем положение не должен быть null.");
        var checkingRect = getRectangle(checkingElement);
        var relativeRect = getRectangle(relativeElement);

        boolean state = switch (type) {
            case TO_RIGHT -> checkingRect.left >= relativeRect.right;
            case TO_LEFT -> checkingRect.right <= relativeRect.left;
            case BELOW -> checkingRect.top >= relativeRect.bottom;
            case ABOVE -> checkingRect.bottom <= relativeRect.top;
            case INSIDE -> checkingRect.top >= relativeRect.top &&
                    checkingRect.bottom <= relativeRect.bottom &&
                    checkingRect.left >= relativeRect.left &&
                    checkingRect.right <= relativeRect.right;

        };
        Assert.assertTrue(state, "Положение элемента '%s' не удовлетворяет условию '%s' относительно элемента '%s'"
                .formatted(checkingElement.getSearchCriteria(), type.position, relativeElement.getSearchCriteria())
        );
    }

    public enum PositionType {
        TO_RIGHT("справа"), TO_LEFT("слева"), BELOW("ниже"), ABOVE("выше"), INSIDE("внутри");
        private final String position;

        PositionType(String position) {
            this.position = position;
        }
    }

    /**
     * Проверить нахождение прямоугольника вне экрана
     * Возвращает true, если элемент полностью скрыт от видимости
     */
    public boolean isRectangleOffScreen() {
        return this.bottom <= 0 || this.top >= WebDriverActions.getWindowHeight();
    }
}
