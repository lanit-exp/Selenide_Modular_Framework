package ru.lanit.at.errors;

import ru.lanit.at.conditions.CustomWebElementsCondition;

public class WebElementFoundError extends AssertionError {

    private final String name;
    private final CustomWebElementsCondition.WebElementType type;
    private final String explanation;

    public WebElementFoundError(CustomWebElementsCondition.WebElementType type, String name, String explanation, Exception cause) {
        super(cause);
        this.name = name;
        this.type = type;
        this.explanation = explanation;
    }

    @Override
    public String getMessage() {
        return toString();
    }

    @Override
    public String toString() {
        if (explanation != null) {
            return explanation;
        } else {
            String msg = switch (type) {
                case ELEMENT      -> "Найден элемент '%s'. Ожидалось его отсутствие.";
                case BUTTON       -> "Найдена кнопка '%s'. Ожидалось её отсутствие.";
                case TABLE        -> "Найдена таблица '%s'. Ожидалось её отсутствие.";
                case INPUT        -> "Найдено поле ввода '%s'. Ожидалось его отсутствие.";
                case CHECKBOX     -> "Найден чекбокс '%s'. Ожидалось его отсутствие.";
                case DROPDOWN     -> "Найден выпадающий список '%s'. Ожидалось его отсутствие.";
                case RADIOBUTTON  -> "Найдена радиокнопка '%s'. Ожидалось её отсутствие.";
                case TITLE        -> "Найден заголовок '%s'. Ожидалось его отсутствие.";
                case MODAL_WINDOW -> "Найдено модальное окно '%s'. Ожидалось его отсутствие.";
            };
            return msg.formatted(name);
        }
    }
}

