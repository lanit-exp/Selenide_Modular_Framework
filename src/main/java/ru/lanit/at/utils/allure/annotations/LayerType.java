package ru.lanit.at.utils.allure.annotations;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Представляет слой тестирования, к которому относится автоматизированный тест.
 */
@AllArgsConstructor
@Getter
public enum LayerType {

    UI("ui"),
    API("api");

    final String label;
}
