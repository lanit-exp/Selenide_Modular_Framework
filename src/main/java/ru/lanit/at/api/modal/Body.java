package ru.lanit.at.api.modal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.Getter;
import lombok.SneakyThrows;
import ru.lanit.at.utils.JacksonHelper;
import ru.lanit.at.utils.TextHelper;

import java.util.LinkedHashMap;
import java.util.Map;

public class Body {
    private static final ObjectMapper mapper = new ObjectMapper();


    @Getter
    private JsonNode body;

    private Body(JsonNode body) {
        this.body = body;
    }


    @SneakyThrows
    public static Body fromString(String body) {
        return new Body(mapper.readTree(body));
    }

    public static Body fromMap(Map<String, ?> body) {
        return new Body(mapper.convertValue(body, JsonNode.class));
    }

    @SneakyThrows
    public static Body fromPairs(Object... values) {
        if (values.length < 2) throw new RuntimeException("Должно быть как минимум 2 переданных значения");
        if (values.length % 2 != 0) throw new RuntimeException("Должно быть чётное значение передаваемых элементов");

        Map<String, Object> map = new LinkedHashMap<>();

        for (int i = 0; i < values.length; i += 2) {
            if (values[i] instanceof String s) {
                map.put(s, values[i + 1]);
            } else {
                throw new RuntimeException("Ключ должен быть String");
            }
        }

        return new Body(mapper.convertValue(map, JsonNode.class));
    }

    @SneakyThrows
    public static Body fromFormattedText(String formattedText, Object... formattingValues) {
        return new Body(mapper.readTree(formattedText.formatted(formattingValues)));
    }

    @SneakyThrows
    public static <T> T fromFileToPojo(String file, Class<T> cls) {
        return JacksonHelper.deserializeJson(TextHelper.readFile(file), cls);
    }

    @SneakyThrows
    public static <T> T fromFileToPojo(String file, Map<String, String> replace, Class<T> cls) {
        return JacksonHelper.deserializeJson(TextHelper.readTemplate(file, replace), cls);
    }

    @Override
    public String toString() {
        return body.toPrettyString();
    }

    public Body fieldUpdater(Object fieldObject, String... propertyNames) {
        if (propertyNames.length == 0) {
            throw new RuntimeException("Не указано ни одного значения 'propertyNames'!");
        } else if (propertyNames.length == 1) {
            ((ObjectNode) body).putPOJO(propertyNames[0], mapper.valueToTree(fieldObject));
            return this;
        } else {
            ObjectNode objectNode = null;
            for (int i = 0; i < propertyNames.length - 1; i++) {
                objectNode = (ObjectNode) body.get(propertyNames[i]);
                if (objectNode == null) {
                    throw new RuntimeException("Указано неверное значение имени пути: '%s'".formatted(propertyNames[i]));
                }
            }
            objectNode.putPOJO(propertyNames[propertyNames.length - 1], mapper.valueToTree(fieldObject));
            return this;
        }
    }
}
