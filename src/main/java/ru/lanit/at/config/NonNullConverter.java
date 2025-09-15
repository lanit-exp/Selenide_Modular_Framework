package ru.lanit.at.config;

import org.aeonbits.owner.Config;
import org.aeonbits.owner.Converter;

import java.lang.reflect.Method;

public class NonNullConverter implements Converter<Object> {
    @Override
    public Object convert(Method method, String input) {
        if (input == null || input.trim().isEmpty()) {
            throw new IllegalArgumentException("В файле конфигурации отсутствует значение " + method.getAnnotation(Config.Key.class).value());
        }
        return input;
    }
}
