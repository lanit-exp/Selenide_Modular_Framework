package ru.lanit.at.utils;

import io.qameta.allure.Param;
import io.qameta.allure.Step;
import io.qameta.allure.model.Parameter;
import org.testng.Assert;
import ru.lanit.at.utils.asserts.AssertsManager;

import java.util.Collection;

public class ValidationHelper {

    public static void validateNotNull(Object obj, String name) {
        Assert.assertNotNull(obj, String.format("'%s' не может быть null.", name));
    }

    public static void validateNotEmpty(String value, String name) {
        Assert.assertFalse(value.isEmpty(), String.format("'%s' не может быть пустым.", name));
    }

    public static <T> void validateNotEmpty(Collection<T> collection, String name) {
        validateNotNull(collection, name);
        Assert.assertFalse(collection.isEmpty(), String.format("'%s' не может быть пустым.", name));
    }

    public static void validateNotNullAndNotEmpty(String value, String name) {
        validateNotNull(value, name);
        validateNotEmpty(value, name);
    }

    public static <T> void validateNotNullAndNotEmpty(Collection<T> collection, String name) {
        validateNotNull(collection, name);
        validateNotEmpty(collection, name);
    }

    @Step("Поле '{fieldName}' содержит '{expected}'")
    public static void fieldEqualsSoft(@Param(mode = Parameter.Mode.HIDDEN) String fieldName,
                                       @Param(mode = Parameter.Mode.HIDDEN) Object actual,
                                       @Param(mode = Parameter.Mode.HIDDEN) Object expected) {
        AssertsManager.getAssertsManager()
                .softAssert()
                .assertEquals(actual, expected, "Поле '%s' не совпадает!".formatted(fieldName));
    }
}
