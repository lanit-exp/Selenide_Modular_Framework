package ru.lanit.at.utils.allure.annotations;

import io.qameta.allure.LabelAnnotation;

import java.lang.annotation.*;

/**
 * Аннотация для указания слоя тестирования, к которому относится тестовый класс.
 */
@Documented
@Inherited
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@LabelAnnotation(name = "layer")
public @interface Layer {

    LayerType value();
}