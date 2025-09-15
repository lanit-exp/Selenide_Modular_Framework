package ru.lanit.at.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.qameta.allure.Param;
import io.qameta.allure.Step;
import io.restassured.http.Headers;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.RequestSpecification;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import ru.lanit.at.utils.JacksonHelper;
import ru.lanit.at.utils.UrlHelper;
import ru.lanit.at.utils.validation.DtoValidator;

import javax.annotation.Nullable;
import java.util.List;

import static io.qameta.allure.model.Parameter.Mode.HIDDEN;
import static ru.lanit.at.utils.JacksonHelper.deserializeJson;
import static ru.lanit.at.utils.JacksonHelper.deserializeRootArrayJson;
import static ru.lanit.at.utils.JsonHelper.getValueByKeys;

/**
 * Класс ResponseCustom представляет собой обертку для объекта {@link Response} из библиотеки RestAssured.
 * <p>
 * Этот класс предоставляет методы для проверки статуса ответа и извлечения объектов из тела ответа,
 * а также валидации структуры полученных данных.
 * </p>
 *
 * @param response объект типа {@link Response}, который содержит ответ от API.
 */
public record ResponseCustom(Response response, RequestSpecification requestSpecification) {

    /**
     * Проверяет, что статус-код ответа совпадает с ожидаемым значением.
     *
     * @param expectedCode ожидаемый статус-код ответа.
     * @throws AssertionError если статус-код ответа не совпадает с ожидаемым.
     */
    @Step("Проверить статус-код ответа. Ожидаемое значение: {expectedCode}")
    public ResponseCustom statusCode(@Param(mode = HIDDEN) int expectedCode) {
        int actualCode = response.statusCode();
        if (actualCode != expectedCode) {
            FilterableRequestSpecification spec = (FilterableRequestSpecification) requestSpecification;
            String path = normalizePath(UrlHelper.getPathFromUrl(spec.getURI()));
            throw new AssertionError("Статус-код ответа метода %s %s не соответствует ожидаемому:\nexpected [%d] but found [%d]"
                    .formatted(spec.getMethod(), path, expectedCode, actualCode));
        }
        return this;
    }

    /**
     * Извлекает объект из тела ответа и проверяет его соответствие ожидаемой структуре.
     *
     * @param cls  класс, в который будет преобразован объект.
     * @param <T>  тип объекта.
     * @param path json-путь для поиска узлов/объектов в теле ответа.
     * @return объект типа T, извлеченный из тела ответа.
     */

    @Step("Проверить, что тело ответа соответствует ожидаемой структуре")
    public <T> T getObject(@Param(mode = HIDDEN) String path, @Param(mode = HIDDEN) Class<T> cls) {
        String json = JacksonHelper.writeValueAsString(response.jsonPath().get(path));
        T object = deserializeJson(json, cls);
        return DtoValidator.validate(object);
    }

    public <T> T getObjectWithoutValidation(@Param(mode = HIDDEN) String path, @Param(mode = HIDDEN) Class<T> cls) {
        String json = JacksonHelper.writeValueAsString(response.jsonPath().get(path));
        return deserializeJson(json, cls);
    }

    public <T> T getObject(@Param(mode = HIDDEN) Class<T> cls) {
        return getObject("", cls);
    }

    public <T> T getObjectWithoutValidation(@Param(mode = HIDDEN) Class<T> cls) {
        return getObjectWithoutValidation("", cls);
    }

    /**
     * Извлекает список объектов из тела ответа и проверяет их соответствие ожидаемой структуре.
     *
     * @param cls  класс, в который будут преобразованы объекты.
     * @param <T>  тип объектов.
     * @param path json-путь для поиска узлов/объектов в теле ответа.
     * @return список объектов типа T, извлеченных из тела ответа.
     */
    @Step("Проверить, что тело ответа соответствует ожидаемой структуре")
    public <T> List<T> getListObjects(@Param(mode = HIDDEN) String path, @Param(mode = HIDDEN) Class<T> cls) {
        String json = JacksonHelper.writeValueAsString(response.jsonPath().get(path));
        List<T> objects = deserializeRootArrayJson(json, cls);
        return (List<T>) DtoValidator.validateCollection(objects);
    }

    public <T> List<T> getListObjects(@Param(mode = HIDDEN) Class<T> cls) {
        return getListObjects("", cls);
    }

    /**
     * Метод возвращает значение по ключам
     *
     * @param keys ключи до нужного значения, например "body", "data", "person_email"
     * @return {@code @Nullable} значение
     */
    public @Nullable Object getValueFromResponseBody(List<String> keys) {
        JsonNode responseBodyJsonNode;
        try {
            responseBodyJsonNode = new ObjectMapper().readTree(response().getBody().asString());
        } catch (JsonProcessingException e) {
            throw new AssertionError("Ошибка парсинга JSON: некорректный формат тела ответа");
        }
        return getValueByKeys(responseBodyJsonNode, keys);
    }

    /**
     * Метод возвращает заголовки ответа.
     */
    public Headers getHeaders() {
        return response.getHeaders();
    }

    private String normalizePath(String path) {
        for (var type : PathMaskType.values()) {
            path = path.replaceAll(type.getPattern(), type.getMask());
        }
        return path;
    }

    @AllArgsConstructor
    @Getter(AccessLevel.PRIVATE)
    private enum PathMaskType {
        UUID("(?<=/)([0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12})(?=/|$)", "{uuid}");

        private final String pattern;
        private final String mask;
    }
}
