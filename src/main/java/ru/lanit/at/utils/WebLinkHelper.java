package ru.lanit.at.utils;

import java.util.Map;

/**
 * Утилитарный класс для работы с веб-ссылками.
 */
public class WebLinkHelper {

    /**
     * Объединяет URL и URN, удаляя лишние слэши.
     *
     * @param url базовый URL
     * @param urn URN для добавления
     * @return объединенный URL
     */
    public static String concatenate(String url, String urn) {
        return TrimHelper.rtrim(url, "/") + "/" + TrimHelper.ltrim(urn, "/");
    }

    public static String concatenate(String url, int urn) {
        return concatenate(url, String.valueOf(urn));
    }

    /**
     * Формирует конечную точку, заменяя параметры пути на их значения.
     *
     * @param endpoint   Шаблон конечной точки с параметрами (например, "/tours/portal/v1/tours/{tourCmsId}").
     * @param pathParams Имена параметров пути и их значения в формате Map (например, {"tourCmsId", "123"}).
     * @return Формированная конечная точка с подставленными значениями.
     */
    public static String getEndpointWithPathParams(String endpoint, Map<String, ?> pathParams) {
        if (pathParams != null) {
            for (Map.Entry<String, ?> entry : pathParams.entrySet()) {
                String placeholder = String.format("{%s}", entry.getKey());
                String value = String.valueOf(entry.getValue()); // Получаем значение из Map
                endpoint = endpoint.replace(placeholder, value);
            }
        }
        return endpoint;
    }
}
