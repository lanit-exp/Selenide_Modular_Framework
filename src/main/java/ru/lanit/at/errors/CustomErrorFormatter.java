package ru.lanit.at.errors;

import com.codeborne.selenide.Driver;
import com.codeborne.selenide.ex.SelenideErrorFormatter;
import com.codeborne.selenide.impl.Screenshot;

import javax.annotation.CheckReturnValue;
import javax.annotation.Nonnull;
import java.util.Set;

public class CustomErrorFormatter extends SelenideErrorFormatter {

    @Nonnull
    @CheckReturnValue
    @Override
    public String generateErrorDetails(AssertionError error, Driver driver, Screenshot screenshot, long timeoutMs) {

        Throwable cause = error.getCause();

        if (cause != null) {
            Set<String> errors = Set.of("WebElementFoundError", "WebElementNotFoundError");
            if (errors.contains(cause.getClass().getSimpleName())) {
                return screenshot.summary();
            }
        }
        return super.generateErrorDetails(error, driver, screenshot, timeoutMs);
    }
}
