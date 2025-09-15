package ru.lanit.at.web.app.pages.elements.blocks;

public interface WithSideBarBlock {

    default SideBarBlock getSideBarBlock() {
        return new SideBarBlock();
    }
}