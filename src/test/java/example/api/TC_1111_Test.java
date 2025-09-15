package example.api;

import io.qameta.allure.AllureId;
import org.testng.annotations.Test;
import ru.lanit.at.api.ApiBaseTest;
import ru.lanit.at.api.ResponseCustom;
import ru.lanit.at.api.modal.Body;
import ru.lanit.at.api.modal.example.PostsResponce201;
import ru.lanit.at.utils.ValidationHelper;
import ru.lanit.at.utils.allure.annotations.*;

import static ru.lanit.at.api.ApiEndpoints.POSTS;
import static ru.lanit.at.utils.allure.AllureLogger.step;

@Author("Фамилия И.О.")
@Method("/posts (POST)")
@Layer(LayerType.API)
public class TC_1111_Test extends ApiBaseTest {

    private static final String EXPECTED_TITLE = "foo";
    private static final String EXPECTED_BODY = "bar";
    private static final int EXPECTED_USER_ID = 1;

    @Test(description = "API. Создание нового поста с валидными данными",
            priority = 1,
            groups = {"smoke", "1111"})
    @AllureId("1111")
    public void tc_1111() {

        Body requestBody = step("Подготовка тестовых данных для создания поста", () -> Body.fromPairs(
                "title", EXPECTED_TITLE,
                "body", EXPECTED_BODY,
                "userId", EXPECTED_USER_ID));

        step("Отправка POST запроса для создания нового поста", () -> {
            ResponseCustom response = apiApp().apiRequestExecutor.executePostRequest(
                    requestBody.toString(),
                    POSTS,
                    true
            );

            step("Проверка статус кода ответа", () -> response.statusCode(201));

            step("Валидация структуры и данных ответа", () -> {
                PostsResponce201 createdPost = response.getObject(PostsResponce201.class);

                step("Проверка наличия ID созданного поста", () ->
                        ValidationHelper.validateNotNull(createdPost.getId(), "id"));

                ValidationHelper.fieldEqualsSoft("title", createdPost.getTitle(), EXPECTED_TITLE);

                ValidationHelper.fieldEqualsSoft("body", createdPost.getBody(), EXPECTED_BODY);

                ValidationHelper.fieldEqualsSoft("userId", createdPost.getUserId(), EXPECTED_USER_ID);
            });
        });

        end();
    }
}