package ru.lanit.at.config;

import org.aeonbits.owner.Config;


@Config.LoadPolicy(Config.LoadType.MERGE)
@Config.Sources({
        "system:properties",
        "system:env",
        "classpath:config/web/web-config-${stand}.properties"
})
public interface WebConfigurations extends Config {

    @Key("screen_after_step")
    @DefaultValue("false")
    boolean screenAfterStep();

    @Key("web.base.uri")
    @ConverterClass(NonNullConverter.class)
    @DefaultValue("")
    String webBaseUrl();

    @Key("selenoid.usage")
    @DefaultValue("false")
    boolean useSelenoid();

    @Key("selenoid.url")
    String selenoidUrl();

    @Key("selenoid.sessionTimeout")
    String selenoidSessionTimeout();

    @Key("selenoid.enableVNC")
    @DefaultValue("false")
    boolean enableVnc();

    @Key("selenoid.testName")
    String selenoidTestName();

}
