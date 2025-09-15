package ru.lanit.at.utils;

import com.google.common.base.Splitter;
import lombok.SneakyThrows;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.net.URLDecoder;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static ru.lanit.at.web.driver.WebDriverActions.getURL;

/**
 * Класс для работы с URL
 */
public class UrlHelper {
    /**
     * Получить объект URL
     */
    @SneakyThrows
    public static URL newUrl(String urlAddress) {
        try {
            return new URL(urlAddress);
        } catch (MalformedURLException e) {
            throw new AssertionError("Передан неверный URL адрес: " + e.getMessage());
        }
    }

    /**
     * Получить объект Map<String, String> c Query-параметрами из URL
     */
    @SneakyThrows
    public static Map<String, String> getQueryFromUrl(String urlAddress) {
        return Splitter.on("&").withKeyValueSeparator("=").split(newUrl(urlAddress).getQuery());
    }

    @SneakyThrows
    public static Map<String, List<String>> getQueryFromUrlWithParams(URI uri) {
        String query = uri.getQuery();
        Map<String, List<String>> queryParams = new HashMap<>();

        if (query != null) {
            String[] pairs = query.split("&");
            for (String pair : pairs) {
                String[] keyValue = pair.split("=", 2);
                String key = keyValue[0];
                String value = keyValue.length > 1 ? keyValue[1] : null;

                queryParams.computeIfAbsent(key, k -> new ArrayList<>()).add(value);
            }
        }

        return queryParams;
    }

    /**
     * Получить строку String c протоколом из URL
     */
    @SneakyThrows
    public static String getProtocolFromUrl(String urlAddress) {
        return newUrl(urlAddress).getProtocol();
    }

    /**
     * Получить строку String c хостом из URL
     */
    @SneakyThrows
    public static String getHostFromUrl(String urlAddress) {
        return newUrl(urlAddress).getHost();
    }

    /**
     * Получить строку String cодержащую путь из URL
     */
    @SneakyThrows
    public static String getPathFromUrl(String urlAddress) {
        return newUrl(urlAddress).getPath();
    }

    /**
     * @return декодированный URL
     */
    @SneakyThrows
    public static String decodeUrl(String notDecodedUrl, Charset charset) {
        return URLDecoder.decode(notDecodedUrl, charset);
    }

    /**
     * @return Последний сегмент пути URL
     */
    public static String getLastSegmentFromUrlPath(String url) {
        String[] segments = newUrl(url).getPath().split("/");
        return segments[segments.length - 1];
    }

    public static String getLastSegmentFromUrlPath() {
        return getLastSegmentFromUrlPath(getURL());
    }

    /**
     * @param query параметры для формирования url query
     * @return query для подстановки в url
     */
    public static String buildQueryFromMap(Map<String, ?> query) {
        return "?" + query.entrySet().stream()
                .map(e -> e.getKey() + "=" + e.getValue())
                .collect(Collectors.joining("&"));
    }

    /**
     * @param preKey Часть URL, после которой надо извлечь сегмент
     * @return Следующий сегмент пути URL после preKey
     */
    public static String getNextSegmentFromUrlPath(String url, String preKey) {
        String[] segments = newUrl(url).getPath().split("/");
        for (int i = 0; i < segments.length; i++) {
            if (segments[i].equals(preKey)) {
                if (i + 1 > segments.length) {
                    throw new AssertionError("В URL отсутствует сегмент после '" + preKey + "'");
                }
                return segments[i + 1];
            }
        }
        throw new AssertionError("В URL '" + url + "' не найден сегмент '" + preKey + "'");
    }
}