package ru.lanit.at.utils.allure;


import com.codeborne.selenide.WebDriverRunner;
import io.qameta.allure.Allure;
import io.qameta.allure.AllureLifecycle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static io.qameta.allure.Allure.getLifecycle;
import static ru.lanit.at.web.driver.WebDriverActions.takeScreenshot;

public class AllureHelper {
    private static final Logger LOGGER = LoggerFactory.getLogger(AllureHelper.class);

    public static void attachScreenShot(String name, byte[] bytes) {
        LOGGER.info("Добавление скриншота страницы");
        get().addAttachment(name, "image/jpg", "jpg", bytes);
    }

    public static void attachText(String name, String text) {
        get().addAttachment(name, "text/plain", "txt", text.getBytes(StandardCharsets.UTF_8));
    }

    public static void setStepDescription(String description) {
        get().updateStep(stepResult -> stepResult.setDescription(description));
    }

    public static void setStepStatusBroken(AssertionError ex) {
        attachText("Текст ошибки", ex.getLocalizedMessage());
        if (WebDriverRunner.hasWebDriverStarted()) {
            attachScreenShot("Скриншот страницы", takeScreenshot());
        }
        setStepDescription("SoftAssert:" + ex.getMessage());
    }

    public static void attachSelenoidVideo(String name, InputStream is) {
        Allure.getLifecycle().addAttachment(name, "video/mp4", "mp4", is);
    }

    private static AllureLifecycle get() {
        return getLifecycle();
    }
}