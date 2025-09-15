package ru.lanit.at.api.app;

import ru.lanit.at.utils.ApiRequestExecutor;
import ru.lanit.at.config.Configs;
import io.restassured.specification.RequestSpecification;

import static ru.lanit.at.api.ApiSpec.API_APP_SPEC;
import static ru.lanit.at.api.ApiSpec.API_APP_SPEC_WITHOUT_RQID;

public enum ApiApp implements IApp {

    INSTANCE;

    public final ApiRequestExecutor apiRequestExecutor;

    ApiApp() {
        apiRequestExecutor = new ApiRequestExecutor(this);
    }

    @Override
    public String getBaseUri() {
        return Configs.api.apiBaseUri();
    }

    @Override
    public RequestSpecification getRequestSpecification(boolean useRqid) {
        return useRqid ? API_APP_SPEC : API_APP_SPEC_WITHOUT_RQID;
    }
}
