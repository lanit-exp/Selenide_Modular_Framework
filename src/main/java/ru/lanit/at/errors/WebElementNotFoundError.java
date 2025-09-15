package ru.lanit.at.errors;

import ru.lanit.at.conditions.CustomWebElementsCondition;

public class WebElementNotFoundError extends AssertionError {

    private final String name;
    private final CustomWebElementsCondition.WebElementType type;
    private final String explanation;


    public WebElementNotFoundError(CustomWebElementsCondition.WebElementType type, String name, String explanation, Exception cause) {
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
                case ELEMENT      -> "Не найден элемент '%s'.";
                case BUTTON       -> "Не найдена кнопка '%s'.";
                case TABLE        -> "Не найдена таблица '%s'.";
                case INPUT        -> "Не найдено поле '%s'.";
                case CHECKBOX     -> "Не найден чекбокс '%s'.";
                case DROPDOWN     -> "Не найден выпадающий список '%s'.";
                case RADIOBUTTON  -> "Не найдена радио кнопка '%s'.";
                case TITLE        -> "Не найден заголовок '%s'.";
                case MODAL_WINDOW -> "Не найдено модальное окно '%s'.";
            };
            return msg.formatted(name);
        }
    }
}
