package ru.lanit.at.utils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Класс для работы с файлами и строками
 */
public class TextHelper {

    /**
     * Прочитать шаблон и заменить все вхождения ${variable}
     *
     * @param source   файл в директории resources/template
     * @param replaces значения для замены
     */
    public static String readTemplate(String source, Map<String, String> replaces) {
        String text = readFile(source);
        return replaceVariables(text, replaces);
    }

    /**
     * Заменить в строке все переменные ${variable} на значения из Map
     *
     * @param text     текст
     * @param replaces значения для замены
     */
    public static String replaceVariables(String text, Map<String, String> replaces) {
        if (replaces != null) {
            Pattern pattern = Pattern.compile("\\$\\{([a-zA-Z0-9_-]+)}");
            Matcher matcher = pattern.matcher(text);
            StringBuilder result = new StringBuilder();

            while (matcher.find()) {
                String paramName = matcher.group(1);
                if (!replaces.containsKey(paramName)) {
                    throw new RuntimeException(String.format("Неизвестный параметр '%s'", paramName));
                }
                String replacement = replaces.get(paramName);
                matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
            }

            matcher.appendTail(result);
            return result.toString();
        }
        return text;

    }

    /**
     * Прочитать файл в директории templates
     *
     * @param source имя файла
     * @return содержимое файла
     */
    public static String readFile(String source) {
        String path = "templates/" + TrimHelper.ltrim(source, "/");
        InputStream input = TextHelper.class.getClassLoader().getResourceAsStream(path);
        if (input == null) {
            throw new RuntimeException("Не найден файл:" + path);
        }
        String text;
        try {
            text = new String(input.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException(e.getMessage());
        }
        return text;
    }
}
