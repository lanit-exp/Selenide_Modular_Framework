package ru.lanit.at.api;

import org.testng.annotations.Listeners;
import ru.lanit.at.listeners.BaseListener;
import ru.lanit.at.api.app.ApiApp;

@Listeners(BaseListener.class)
public interface IApiBaseTest {

    default ApiApp apiApp() {
        return ApiApp.INSTANCE;
    }
}
