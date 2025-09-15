package ru.lanit.at.api.app;

import io.restassured.specification.RequestSpecification;

public interface IApp {

    String getBaseUri();

    /**
     * Получает спецификацию запроса в зависимости от необходимости использования rqid.
     *
     * @param useRqid флаг, указывающий, нужно ли использовать rqid.
     * @return спецификация запроса.
     * @throws IllegalStateException если спецификация без rqid недоступна и useRqid равно false.
     */
    RequestSpecification getRequestSpecification(boolean useRqid);
}
