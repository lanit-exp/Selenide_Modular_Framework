package example.api;

import io.qameta.allure.AllureId;
import org.testng.annotations.Test;
import ru.lanit.at.annotations.SkipTest;
import ru.lanit.at.api.ApiBaseTest;
import ru.lanit.at.utils.allure.annotations.Author;
import ru.lanit.at.utils.allure.annotations.Layer;
import ru.lanit.at.utils.allure.annotations.LayerType;

import static ru.lanit.at.annotations.SkipTest.Cause.NOT_ACTUAL;

@Author("Фамилия И.О.")
@Layer(LayerType.API)
@SkipTest(cause = NOT_ACTUAL, detailedDescription = "Не актуален до 07.07.2077 по причине ...")
public class TC_3333_Test extends ApiBaseTest {

    @Test(description = "API. Пример скипа теста",
            priority = 1,
            groups = {"regress", "3333"})
    @AllureId("3333")
    public void tc_3333() {
        // Тест пропускается автоматически благодаря аннотации @SkipTest
    }
}