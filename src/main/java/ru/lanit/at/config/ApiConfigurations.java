package ru.lanit.at.config;

import org.aeonbits.owner.Config;


@Config.LoadPolicy(Config.LoadType.MERGE)
@Config.Sources({
        "system:properties",
        "system:env",
        "classpath:config/api/api-config-${stand}.properties"
})
public interface ApiConfigurations extends Config {

    @Key("api.uri")
    @ConverterClass(NonNullConverter.class)
    String apiBaseUri();
}
