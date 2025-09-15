package ru.lanit.at.web.app.pages.elements.blocks.base;

public interface WithBaseBlock {

    default BaseBlock getBaseBlock(String name) {
        return new BaseBlock(name);
    }
}
