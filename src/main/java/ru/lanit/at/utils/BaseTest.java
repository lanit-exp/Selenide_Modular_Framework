package ru.lanit.at.utils;

import com.github.javafaker.Faker;
import io.qameta.allure.Allure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.lanit.at.utils.asserts.AssertsManager;
import ru.lanit.at.utils.asserts.SoftAssertManager;

import java.util.Locale;

public abstract class BaseTest {

    protected static final Logger logger = LoggerFactory.getLogger("BaseLog");
    @Deprecated
    protected static final Faker FAKER = new Faker(new Locale("ru-RU"));

    protected void end() {
        SoftAssertManager assertManager = AssertsManager.getAssertsManager().softAssert();

        if (assertManager.hasErrors()) {
            Allure.step("Проверка сохраненных ошибок (soft-asserts)", () -> {
                assertManager.assertAll();
            });
        }

    }
}