package ru.lanit.at.api;

import ru.lanit.at.config.Configs;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.specification.RequestSpecification;
import ru.lanit.at.utils.RestAssuredCustomLoggerHelper;
import ru.lanit.at.utils.allure.AllureRestAssured;

import java.util.UUID;

/**
 * Класс ApiSpec содержит спецификации для различных API-запросов.
 * <p>
 * Спецификации формируются с использованием библиотеки RestAssured и включают
 * общие настройки, такие как фильтры логирования и заголовки.
 * </p>
 */
public class ApiSpec {

    /**
     * Базовая спецификация, содержащая общие фильтры логирования.
     */
    public static final RequestSpecification BASE_SPEC = new RequestSpecBuilder()
            .addFilter(RestAssuredCustomLoggerHelper.LOG_FILTER)
            .addFilter(AllureRestAssured.LOG_FILTER)
            .build();


    /**
     * Спецификация для API-приложения с добавлением rqid.
     */
    public static final RequestSpecification API_APP_SPEC = createSpec(Configs.api.apiBaseUri(), true);

    /**
     * Спецификация для API-приложения без rqid.
     */
    public static final RequestSpecification API_APP_SPEC_WITHOUT_RQID = createSpec(Configs.api.apiBaseUri(), false);


    /**
     * Создает спецификацию на основе заданного базового URI и флага для добавления rqid.
     *
     * @param baseUri базовый URI для спецификации.
     * @param addRqid флаг, указывающий, нужно ли добавлять заголовок rqid.
     * @return спецификация, настроенная на основе заданных параметров.
     */
    private static RequestSpecification createSpec(String baseUri, boolean addRqid) {
        return createApiAppSpec(baseUri, "application/json", addRqid);
    }

    /**
     * Создает спецификацию для API-приложения с учетом типа контента и rqid.
     *
     * @param baseUri   базовый URI для спецификации.
     * @param contentType тип контента (например, "application/json" или "multipart/form-data").
     * @param addRqid   флаг, указывающий, нужно ли добавлять заголовок rqid.
     * @return спецификация, настроенная на основе заданных параметров.
     */
    private static RequestSpecification createApiAppSpec(String baseUri, String contentType, boolean addRqid) {
        RequestSpecBuilder builder = new RequestSpecBuilder()
                .addRequestSpecification(BASE_SPEC)
                .setBaseUri(baseUri)
                .addHeader("Content-Type", contentType);

        if (addRqid) {
            builder.addHeader("rqid", UUID.randomUUID().toString());
        }

        return builder.build();
    }
}
