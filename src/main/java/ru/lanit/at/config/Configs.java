package ru.lanit.at.config;

import org.aeonbits.owner.ConfigFactory;

public class Configs {

    private Configs() {
        throw new RuntimeException("Utility class should not be instantiated.");
    }

    public static final ApiConfigurations api = ConfigFactory.create(ApiConfigurations.class);
    public static final BrowserConfigurations browser = ConfigFactory.create(BrowserConfigurations.class);
    public static final WebConfigurations web = ConfigFactory.create(WebConfigurations.class);
}
