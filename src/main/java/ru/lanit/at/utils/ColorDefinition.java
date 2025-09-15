package ru.lanit.at.utils;

import lombok.Getter;

@Getter
public enum ColorDefinition {
    BLUE("#0069d9", "0,105,217", "синий"),
    WHITE("#ffffff", "255, 255, 255", "белый");

    private final String hex;
    private final String rgb;
    private final String name;

    ColorDefinition(String hex, String rgb, String name) {
        this.hex = hex;
        this.rgb = rgb;
        this.name = name;
    }

    @Override
    public String toString() {
        return name;
    }
}