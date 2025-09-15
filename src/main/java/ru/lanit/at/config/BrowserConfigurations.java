package ru.lanit.at.config;

import org.aeonbits.owner.Config;

@Config.LoadPolicy(Config.LoadType.MERGE)
@Config.Sources({
        "classpath:config/web/browser/${browserName}.properties",
        "system:properties",
        "system:env"
})
public interface BrowserConfigurations extends Config {

    @Key("webdriver.browser.pageLoadStrategy")
    @DefaultValue("eager")
    String webDriverBrowserPageLoadStrategy();

    @Key("webdriver.browser.browserSize")
    @DefaultValue("1920x1080")
    String webDriverBrowserBrowserSize();

    @Key("webdriver.browser.holdBrowserOpen")
    @DefaultValue("false")
    boolean webDriverBrowserHoldBrowserOpen();

    @Key("webdriver.browser.screenshots")
    @DefaultValue("false")
    boolean webDriverBrowserScreenshots();

    @Key("webdriver.browser.headless")
    @DefaultValue("false")
    boolean webDriverBrowserHeadless();

    @Key("webdriver.browser.name")
    @DefaultValue("chrome")
    String webDriverBrowserName();

    @Key("webdriver.browser.version")
    @DefaultValue("")
    String webDriverBrowserVersion();

    @Key("webdriver.browser.timeout")
    @DefaultValue("15000")
    long webDriverBrowserTimeout();

    @Key("ignore-ssl-errors")
    @DefaultValue("false")
    boolean ignoreSslErrors();

    @Key("webdriver.browser.savePageSource")
    @DefaultValue("false")
    boolean webDriverBrowserSavePageSource();
}
