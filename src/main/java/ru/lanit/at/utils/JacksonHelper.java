package ru.lanit.at.utils;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.deser.DeserializationProblemHandler;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.testng.Assert;
import ru.lanit.at.utils.validation.DtoValidator;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Утилитарный класс для работы с JSON с использованием библиотеки Jackson.
 *
 * <p>Класс предоставляет методы для сериализации объектов в JSON,
 * десериализации JSON в объекты, а также для удобного форматирования JSON.</p>
 *
 * <p>Методы выбрасывают {@link RuntimeException} в случае ошибок обработки JSON.</p>
 */
public class JacksonHelper {
    private static final ThreadLocal<Map<String, String>> errors = ThreadLocal.withInitial(HashMap::new);
    private static final ObjectMapper mapper = new ObjectMapper()
            .registerModules(
                    new JavaTimeModule(),
                    new SimpleModule().addDeserializer(Double.class, new DoubleDeserializer()))
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .configure(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS, true)
            .addHandler(new UnknownPropertyHandler());

    /**
     * Сериализует указанный объект в строку JSON.
     *
     * @param value объект, который нужно сериализовать
     * @return строка JSON, представляющая указанный объект
     * @throws RuntimeException если возникает ошибка при сериализации
     */
    public static String writeValueAsString(Object value) {
        String json;
        try {
            json = mapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        return json;
    }

    public static <T> T deserializeJson(String json, Class<T> cls) {
        JavaType type = mapper.getTypeFactory().constructType(cls);
        return deserialize(json, type);
    }

    public static <T> List<T> deserializeRootArrayJson(String json, Class<T> cls) {
        JavaType type = mapper.getTypeFactory().constructCollectionType(List.class, cls);
        return deserialize(json, type);
    }

    public static <T> T validateJson(String json, Class<T> cls) {
        T object = deserializeJson(json, cls);
        return DtoValidator.validate(object);
    }

    private static <T> T deserialize(String json, JavaType type) {
        try {
            T object = mapper.readValue(json, type);
            if (!errors.get().isEmpty()) {
                StringBuilder msg = new StringBuilder();
                errors.get().forEach((p, cn) -> msg.append("%nНеизвестное поле в теле ответа:%n property: [ %s ],%n class: [ %s ]%n".formatted(p, cn)));
                Assert.fail(msg.toString());
            }
            return object;
        } catch (Exception e) {
            throw new AssertionError("Непредвиденная ошибка при десериализации JSON: " + e.getMessage());
        } finally {
            errors.remove();
        }
    }

    /**
     * Десериализует строку JSON в {@link JsonNode}.
     *
     * @param tree строка JSON, которую нужно десериализовать
     * @return {@link JsonNode}, представляющий десериализованный JSON
     * @throws RuntimeException если возникает ошибка при десериализации
     */
    public static JsonNode readTree(String tree) {
        JsonNode jsonNode;
        try {
            jsonNode = mapper.readTree(tree);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        return jsonNode;
    }

    /**
     * Преобразует источник в объект указанного класса и выполняет валидацию.
     *
     * @param source объект, который нужно преобразовать
     * @param cls    класс, в который нужно преобразовать объект
     * @param <T>    тип результирующего объекта
     * @return объект указанного класса, представляющий преобразованный источник
     * @throws RuntimeException если возникает ошибка при преобразовании
     */
    public static <T> T convertValueAndValid(Object source, Class<T> cls) {
        T result = mapper.convertValue(source, cls);
        DtoValidator.validate(result);
        return result;
    }

    private static class DoubleDeserializer extends JsonDeserializer<Double> {
        @Override
        public Double deserialize(JsonParser parser, DeserializationContext context) throws IOException {
            String value = parser.getValueAsString();

            if (value == null || value.isBlank()) {
                return null;
            }

            try {
                return Double.parseDouble(value);
            } catch (NumberFormatException e) {
                throw JsonMappingException.from(parser, "Ошибка при десериализации Double: %s'".formatted(value));
            }
        }
    }

    private static class UnknownPropertyHandler extends DeserializationProblemHandler {
        @Override
        public boolean handleUnknownProperty(DeserializationContext ctxt, JsonParser p, JsonDeserializer<?> d, Object cls, String property) {
            errors.get().put(property, cls.getClass().getName());
            return true;
        }
    }
}
