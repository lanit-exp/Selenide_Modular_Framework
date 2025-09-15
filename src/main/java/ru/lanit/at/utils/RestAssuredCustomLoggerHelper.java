package ru.lanit.at.utils;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.filter.log.UrlDecoder;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.Charset;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Пользовательский логгер для логирования HTTP-запросов и ответов с использованием RestAssured.
 * Этот фильтр логирует подробную информацию о запросах и ответах, включая заголовки,
 * параметры запроса, куки и содержимое тела.
 */
public class RestAssuredCustomLoggerHelper implements Filter {

    public static final RestAssuredCustomLoggerHelper LOG_FILTER = new RestAssuredCustomLoggerHelper();
    private static final Logger LOGGER = LoggerFactory.getLogger(RestAssuredCustomLoggerHelper.class);
    private static final String LOCAL_DB_CONFIG = "local";
    private static final int MAX_BODY_LENGTH = 500_000;

    /**
     * Фильтрует запрос и ответ, логируя детали, если конфигурация базы данных локальная.
     *
     * @param requestSpec  спецификация запроса для фильтрации
     * @param responseSpec спецификация ответа для фильтрации
     * @param context      контекст фильтра
     * @return ответ после обработки
     */
    @Override
    public Response filter(FilterableRequestSpecification requestSpec,
                           FilterableResponseSpecification responseSpec,
                           FilterContext context) {

        Response response = context.next(requestSpec, responseSpec);

        if (isLocalConfig()) {
            LOGGER.info("{}", createLogMessage(requestSpec, response));
        }

        return response;
    }

    /**
     * Проверяет, установлена ли текущая конфигурация базы данных как локальная.
     *
     * @return true, если конфигурация базы данных локальная, иначе false
     */
    private boolean isLocalConfig() {
        return LOCAL_DB_CONFIG.equals(System.getProperty("db.config"));
    }

    /**
     * Декодирует URI спецификации запроса.
     *
     * @param requestSpec спецификация запроса
     * @return декодированный URI в виде строки
     */
    private String getUri(FilterableRequestSpecification requestSpec) {
        Charset charset = Charset.forName(requestSpec.getConfig().getEncoderConfig().defaultQueryParameterCharset());
        return UrlDecoder.urlDecode(requestSpec.getURI(), charset, true);
    }

    /**
     * Создает сообщение для логирования, содержащее детали запроса и ответа.
     *
     * @param requestSpec спецификация запроса
     * @param response    ответ для логирования
     * @return отформатированная строка, содержащая детали запроса и ответа
     */
    private String createLogMessage(FilterableRequestSpecification requestSpec, Response response) {
        StringBuilder logMessage = new StringBuilder();
        appendRequestDetails(logMessage, requestSpec);
        appendResponseDetails(logMessage, response);
        return logMessage.toString();
    }

    /**
     * Добавляет детали запроса в сообщение логирования.
     *
     * @param logMessage  StringBuilder для добавления
     * @param requestSpec спецификация запроса
     */
    private void appendRequestDetails(StringBuilder logMessage, FilterableRequestSpecification requestSpec) {
        logMessage.append("\n------------- REQUEST -------------\n")
                .append("URL: ").append(getUri(requestSpec)).append("\n")
                .append("Method: ").append(requestSpec.getMethod()).append("\n");

        requestSpec.getHeaders().asList().forEach(header ->
                logMessage.append("Header: ").append(header.getName()).append("=").append(header.getValue()).append("\n")
        );

        getQueryParams(requestSpec).forEach((k, v) ->
                logMessage.append("Query: ").append(k).append("=").append(v).append("\n")
        );

        requestSpec.getCookies().asList().forEach(cookie ->
                logMessage.append("Cookie: ").append(cookie.getName()).append("=").append(cookie.getValue()).append("\n")
        );

        if (requestSpec.getBody() != null) {
            logMessage.append("Request Body: \n").append(requestSpec.getBody().toString()).append("\n");
        }
    }

    /**
     * Добавляет детали ответа в сообщение логирования.
     *
     * @param logMessage StringBuilder для добавления
     * @param response   ответ для логирования
     */
    private void appendResponseDetails(StringBuilder logMessage, Response response) {
        logMessage.append("------------- RESPONSE -------------\n")
                .append("Status code: ").append(response.statusCode()).append("\n");

        String body = response.getBody().asPrettyString();
        logMessage.append("Response Body: \n")
                .append(body.length() > MAX_BODY_LENGTH ? "Body size: " + body.length() : body);
    }

    /**
     * Получает параметры запроса из спецификации запроса.
     *
     * @param requestSpec спецификация запроса
     * @return карта параметров запроса
     */
    private static Map<String, Object> getQueryParams(FilterableRequestSpecification requestSpec) {
        return requestSpec.getQueryParams().entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }
}
