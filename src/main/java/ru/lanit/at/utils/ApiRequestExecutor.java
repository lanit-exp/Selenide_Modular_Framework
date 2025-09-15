package ru.lanit.at.utils;

import com.fasterxml.jackson.databind.JsonNode;
import io.restassured.http.Headers;
import io.restassured.http.Method;
import io.restassured.specification.RequestSpecification;
import ru.lanit.at.api.ResponseCustom;
import ru.lanit.at.api.app.IApp;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;

/**
 * Утилитный класс для выполнения HTTP-запросов с использованием библиотеки RestAssured.
 * Предоставляет методы для выполнения запросов различных типов (GET, POST, DELETE, PUT, PATCH)
 * с заданными заголовками, телом запроса и конечными точками.
 */
public class ApiRequestExecutor {

    private final IApp app;

    public ApiRequestExecutor(IApp app) {
        this.app = app;
    }

    /**
     * Выполняет HTTP-запрос с указанным методом, заголовками и телом запроса.
     *
     * @param method   Метод HTTP-запроса (например, "GET", "POST").
     * @param headers  Заголовки запроса.
     * @param body     Тело запроса, может быть null.
     * @param endpoint Конечная точка API для запроса.
     * @return {@link ResponseCustom} объект, содержащий ответ от API.
     */
    private ResponseCustom executeRequest(Method method, Headers headers, Object body, String endpoint, Map<String, ?> multipart, Map<String, ?> params, boolean useRqid) {
        RequestSpecification requestSpec = getRequestSpec(headers, body, multipart, params, useRqid);
        return new ResponseCustom(requestSpec.request(method, endpoint), requestSpec);
    }

    private RequestSpecification getRequestSpec(Headers headers, Object body, Map<String, ?> multipart, Map<String, ?> params, boolean useRqid) {
        RequestSpecification apiSpec = app.getRequestSpecification(useRqid);
        RequestSpecification requestSpec = given().when().spec(apiSpec);

        if (body != null) {
            requestSpec.body(body);
        }

        if (headers != null) {
            requestSpec.headers(headers);
        }

        if (useRqid) {
            requestSpec.header("rqid", UUID.randomUUID().toString());
        }

        if (multipart != null) {
            for (Map.Entry<String, ?> entry : multipart.entrySet()) {
                var value = entry.getValue();
                if (value instanceof List) {
                    ((List<?>) value).forEach(o -> requestSpec.multiPart(entry.getKey(), o));
                } else {
                    requestSpec.multiPart(entry.getKey(), entry.getValue());
                }
            }
        }

        if (params != null) {
            for (Map.Entry<String, ?> entry : params.entrySet()) {
                String key = entry.getKey();
                Object value = entry.getValue();

                if (value instanceof List<?> values) {
                    values.forEach(v -> requestSpec.queryParam(key, v));
                } else {
                    requestSpec.queryParam(key, value);
                }
            }
        }
        return requestSpec;
    }

    /**
     * GET
     */
    public ResponseCustom executeGetRequest(String endpoint, boolean useRqid) {
        return executeGetRequest(endpoint, null, useRqid);
    }

    public ResponseCustom executeGetRequest(Headers headers, String endpoint, boolean useRqid) {
        return executeGetRequest(headers, endpoint, null, useRqid);
    }

    public ResponseCustom executeGetRequest(String endpoint, Map<String, ?> params, boolean useRqid) {
        return executeGetRequest(null, endpoint, params, useRqid);
    }

    public ResponseCustom executeGetRequest(Headers headers, String endpoint, Map<String, ?> params, boolean useRqid) {
        return executeRequest(Method.GET, headers, null, endpoint, null, params, useRqid);
    }

    /**
     * POST
     */
    public ResponseCustom executePostRequest(String endpoint, boolean useRqid) {
        return executePostRequest(null, endpoint, useRqid);
    }

    public ResponseCustom executePostRequest(String endpoint, JsonNode body, boolean useRqid) {
        return executePostRequest(null, body,  endpoint, useRqid);
    }

    public ResponseCustom executePostRequest(Object body, String endpoint, boolean useRqid) {
        return executePostRequest(null, body, endpoint, useRqid);
    }

    public ResponseCustom executePostRequest(Headers headers, String endpoint, boolean useRqid) {
        return executePostRequest(headers, null, endpoint, null, useRqid);
    }

    public ResponseCustom executePostRequest(String endpoint, Map<String, ?> params, boolean useRqid) {
        return executePostRequest(null, null, endpoint, params, useRqid);
    }

    public ResponseCustom executePostRequest(Headers headers, String endpoint, Map<String, ?> params, boolean useRqid) {
        return executePostRequest(headers, null, endpoint, params, useRqid);
    }

    public ResponseCustom executePostRequest(Headers headers, Map<String, ?> multipart, String endpoint, boolean useRqid) {
        return executeRequest(Method.POST, headers, null, endpoint, multipart, null, useRqid);
    }

    public ResponseCustom executePostRequest(Headers headers, Object body, String endpoint, boolean useRqid) {
        return executePostRequest(headers, body, endpoint, null, useRqid);
    }

    public ResponseCustom executePostRequest(Headers headers, Object body, String endpoint, Map<String, ?> params, boolean useRqid) {
        return executeRequest(Method.POST, headers, body, endpoint, null, params, useRqid);
    }

    /**
     * PUT
     */
    public ResponseCustom executePutRequest(Headers headers, Object body, String endpoint, boolean useRqid) {
        return executeRequest(Method.PUT, headers, body, endpoint, null, null, useRqid);
    }

    /**
     * DELETE
     */
    public ResponseCustom executeDeleteRequest(Headers headers, String endpoint, boolean useRqid) {
        return executeRequest(Method.DELETE, headers, null, endpoint, null, null, useRqid);
    }

    public ResponseCustom executeDeleteRequest(Headers headers, String endpoint, Map<String, ?> params, boolean useRqid) {
        return executeRequest(Method.DELETE, headers, null, endpoint, null, params, useRqid);
    }

    /**
     * PATCH
     */
    public ResponseCustom executePatchRequest(Object body, String endpoint, boolean useRqid) {
        return executeRequest(Method.PATCH, null, body, endpoint, null, null, useRqid);
    }

    public ResponseCustom executePatchRequest(Headers headers, Object body, String endpoint, boolean useRqid) {
        return executeRequest(Method.PATCH, headers, body, endpoint, null, null, useRqid);
    }

}
