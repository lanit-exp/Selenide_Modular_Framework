package ru.lanit.at.web.driver;

import com.codeborne.selenide.Configuration;
import ru.lanit.at.config.Configs;
import org.slf4j.bridge.SLF4JBridgeHandler;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.LogManager;

public class WebDriverBuilder {

    public static void initDriver() {
        prepareConfig();
        createBridgeToSLF4J();
        if (Configs.web.useSelenoid()) {
            setSelenoidOptions();
        }
    }

    private static void prepareConfig() {
        Configuration.pageLoadStrategy = Configs.browser.webDriverBrowserPageLoadStrategy();
        Configuration.browserSize = Configs.browser.webDriverBrowserBrowserSize();
        Configuration.holdBrowserOpen = Configs.browser.webDriverBrowserHoldBrowserOpen();
        Configuration.screenshots = Configs.browser.webDriverBrowserScreenshots();
        Configuration.headless = Configs.browser.webDriverBrowserHeadless();
        Configuration.timeout = Configs.browser.webDriverBrowserTimeout();
        Configuration.savePageSource = Configs.browser.webDriverBrowserSavePageSource();
    }
    
    private static void setSelenoidOptions() {
        Map<String, Object> selenoidOptions = new HashMap<>();
        selenoidOptions.put("enableVNC", Configs.web.enableVnc());
        selenoidOptions.put("sessionTimeout", Configs.web.selenoidSessionTimeout());
        selenoidOptions.put("name", Configs.web.selenoidTestName());
        selenoidOptions.put("ignore-ssl-errors", Configs.browser.ignoreSslErrors());

        Configuration.remote = Configs.web.selenoidUrl();
        Configuration.browser = Configs.browser.webDriverBrowserName();
        Configuration.browserCapabilities.setCapability("selenoid:options", selenoidOptions);
        Configuration.browserCapabilities.setCapability("browserVersion", Configs.browser.webDriverBrowserVersion());

    }

    private static void createBridgeToSLF4J() {
        LogManager.getLogManager().reset();
        SLF4JBridgeHandler.removeHandlersForRootLogger();
        SLF4JBridgeHandler.install();
        java.util.logging.Logger.getLogger("org.openqa.selenium").setLevel(Level.ALL);
    }
}