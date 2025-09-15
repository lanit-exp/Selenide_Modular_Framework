package ru.lanit.at.web.app.pages.elements.modals.base;

public interface WithBaseModal {

    default BaseModal getBaseModal() {
        return BaseModal.getInstance();
    }
}
