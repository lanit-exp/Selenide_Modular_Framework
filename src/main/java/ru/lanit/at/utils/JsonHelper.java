package ru.lanit.at.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;

public abstract class JsonHelper {

    /**
     * Метод возвращает из документа типа JsonNode лист значений по ключам на глубину, в зависимости от
     * длины списка (количества ключей)
     *
     * @param jsonNode - объект для поиска значений
     * @param keys     - ключи до нужного значения, например "body", "data", "person_email"
     * @return список строк со значениями
     */
    public static List<String> getListFromJsonNode(JsonNode jsonNode, List<String> keys) {
        List<String> list = new ArrayList<>();
        if (keys.isEmpty()) {
            throw new AssertionError("Не указано ни одного значения 'keys'!");
        }
        List<JsonNode> currentNodes = new ArrayList<>();
        currentNodes.add(jsonNode);
        for (String key : keys) {
            List<JsonNode> nextNodes = new ArrayList<>();
            for (JsonNode currentNode : currentNodes) {
                if (currentNode == null) {
                    continue;
                }
                if (currentNode.isArray()) {
                    currentNode.forEach(nextNodes::add);
                } else {
                    JsonNode nextNode = currentNode.get(key);
                    if (nextNode != null) {
                        if (nextNode.isArray()) {
                            nextNode.forEach(nextNodes::add);
                        } else {
                            nextNodes.add(nextNode);
                        }
                    }
                }
            }
            currentNodes = nextNodes;
        }
        for (JsonNode node : currentNodes) {
            if (node != null) {
                list.add(node.asText());
            }
        }
        return list;
    }

    /**
     * Метод возвращает значение параметра из строки типа Json
     *
     * @param baseString - строка типа "{\"startDateTime\":\"2025-05-02T18:22:00\",\"endDateTime\":\"2025-05-02T19:22:00\",\"partnerKind\":\"RUSSPASS\"}"
     * @param toFound - строка с именем объекта лога который нужно преобразовать
     * @return String
     */
    public static String extractValueFromJson(String baseString, String toFound) {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            JsonNode jsonNode = objectMapper.readTree(baseString);
            return jsonNode.get(toFound).toString().replace("\"", "");
        } catch (Exception e) {
            throw new AssertionError("Ошибка при извлечении %s из %s".formatted(toFound, baseString), e);
        }
    }

    /**
     * @param keys Можно передавать id элемента массива, например "route","0","active","0".
     * @return JsonNode от целевого поля
     */
    public static JsonNode getJsonNodeByKeys(JsonNode json, List<String> keys) {
        return JacksonHelper.readTree(String.valueOf(getValueByKeys(json, keys)));
    }

    /**
     * @param keys Можно передавать id элемента массива, например "route","0","active","0".
     * @return значение поля Json.
     */
    public static Object getValueByKeys(JsonNode json, List<String> keys) {
        JsonNode currentNode = json;
        String previousNode = keys.get(0);

        for (String key : keys) {
            if (currentNode == null || currentNode.isMissingNode() || currentNode.isNull()) {
                throw new AssertionError("Невозможно получить '%s' т.к. предыдущий узел '%s' отсутствует".formatted(key, previousNode));
            }
            if (key.matches("\\d+")) {
                currentNode = currentNode.get(Integer.parseInt(key));
            } else {
                currentNode = currentNode.get(key);
            }
            previousNode = key;
        }

        if (currentNode == null || currentNode.isMissingNode() || currentNode.isNull()) {
            return null;
        } else {
            return getValueFromJsonNode(currentNode);
        }
    }

    private static Object getValueFromJsonNode(JsonNode node) {
        if (node.isTextual()) {
            return node.asText();
        } else if (node.isInt()) {
            return node.asInt();
        } else if (node.isLong()) {
            return node.asLong();
        } else if (node.isDouble()) {
            return node.asDouble();
        } else if (node.isBoolean()) {
            return node.asBoolean();
        } else if (node.isNull()) {
            return null;
        } else if (node.isArray()) {
            List<JsonNode> result = new ArrayList<>();
            node.forEach(result::add);
            return result;
        } else if (node.isObject()) {
            // Можно расширить для объектов, если нужно
            return node.toString();
        } else {
            return node.toString();  // строковое представление узла по умолчанию
        }
    }

    /**
     * Метод возвращает список элементов {@link JsonNode} из массива по ключу.
     * Используется для извлечения массива (например "objects") из ответа JSON
     *
     * @param root JsonNode (например responseBody из ответа DevToolsResult)
     * @param arrayKey значение ключа (например массива "objects")
     * @return список объектов {@link JsonNode}
     */
    public static List<JsonNode> extractJsonArray(JsonNode root, String arrayKey) {
        ValidationHelper.validateNotNull(root, "Корневой узел JSON");
        ValidationHelper.validateNotEmpty(arrayKey, "Имя ключа массива: %s".formatted(arrayKey));

        JsonNode arrayNode = root.get(arrayKey);
        ValidationHelper.validateNotNull(arrayNode, arrayKey);

        if (!arrayNode.isArray()) {
            throw new AssertionError("Поле '%s' не является массивом.".formatted(arrayKey));
        }

        List<JsonNode> result = new ArrayList<>();
        arrayNode.forEach(result::add);
        return result;
    }
}
