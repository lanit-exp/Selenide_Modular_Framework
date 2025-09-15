package example.web;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.AllureId;
import org.testng.annotations.Test;
import ru.lanit.at.utils.AssertsHelper;
import ru.lanit.at.utils.allure.annotations.*;
import ru.lanit.at.web.WebBaseTest;
import ru.lanit.at.web.app.pages.elements.blocks.SideBarBlock;
import ru.lanit.at.web.app.pages.elements.blocks.base.BaseBlock;
import ru.lanit.at.web.app.pages.example.CreateTicketPage;
import ru.lanit.at.web.app.pages.example.MainPage;
import ru.lanit.at.web.app.pages.example.TicketPage;
import ru.lanit.at.web.driver.WebDriverActions;

import static ru.lanit.at.utils.ColorDefinition.BLUE;
import static ru.lanit.at.utils.ColorDefinition.WHITE;
import static ru.lanit.at.utils.DataGenerator.getRandomEmail;
import static ru.lanit.at.utils.StyleHelper.checkElementBackgroundColor;
import static ru.lanit.at.utils.StyleHelper.checkElementColorHex;
import static ru.lanit.at.utils.allure.AllureLogger.step;

@Author("Фамилия И.О.")
@Layer(LayerType.UI)
public class TC_2222_Test extends WebBaseTest {

    private static final String QUEUE_VALUE = "Django Helpdesk";
    private static final String PRIORITY_VALUE = "2. High";
    private static final String PROBLEM_SUMMARY = "проблема";
    private static final String PROBLEM_DESCRIPTION = "описание проблемы";
    private static final String DUE_DATE = "2027-09-14 00:00:00";
    private static final String EXPECTED_PAGE_TITLE = "Helpdesk :: Powered by django-helpdesk";

    @Test(description = "UI. Создание тикета",
            priority = 1,
            groups = {"smoke", "2222"})
    @AllureId("2222")
    public void tc_2222() {

        String userEmail = getRandomEmail(2222);

        MainPage mainPage = app.mainPage;
        CreateTicketPage createTicketPage = app.createTicketPage;
        TicketPage ticketPage = app.ticketPage;

        mainPage.open();

        step("Пример с sidebarBlock", () -> {
            SideBarBlock sideBarBlock = mainPage.getSideBarBlock();

            step("Проверить, что кнопка 'New Ticket' содержит иконку 'Плюс в круге'", () -> {
                SelenideElement newTicketButton = sideBarBlock.getButtonIsDisplay("New Ticket");
                sideBarBlock.checkElementIsDisplay(newTicketButton, "Иконка 'Плюс в круге'");

            });
            sideBarBlock.clickButton("New Ticket");
            AssertsHelper.assertPageUrlContains(createTicketPage.getPageUrl());
            WebDriverActions.navigateBack();
        });

        step("Переход на страницу создания тикета", createTicketPage::open);

        step("Заполнение формы создания тикета", () -> {
            BaseBlock submitTicketBlock = createTicketPage.getBaseBlock("Submit a Ticket");

            submitTicketBlock
                    .selectValueDropDown("Queue", QUEUE_VALUE)
                    .checkSelectedValueDropDown("Queue", QUEUE_VALUE)
                    .selectValueDropDown("Priority", PRIORITY_VALUE)
                    .checkSelectedValueDropDown("Priority", PRIORITY_VALUE);

            submitTicketBlock
                    .fillInput("Summary of the problem", PROBLEM_SUMMARY)
                    .checkInputValue("Summary of the problem", PROBLEM_SUMMARY)
                    .fillInput("Description of your issue", PROBLEM_DESCRIPTION)
                    .checkInputValue("Description of your issue", PROBLEM_DESCRIPTION)
                    .fillInput("Due on", DUE_DATE)
                    .checkInputValue("Due on", DUE_DATE)
                    .fillInput("Your E-Mail Address", userEmail)
                    .checkInputValue("Your E-Mail Address", userEmail);
        });

        step("Проверка цвета кнопки 'Submit a Ticket'", () -> {
            SelenideElement submitButton = createTicketPage
                    .getBaseBlock("Submit a Ticket")
                    .getButtonIsDisplay("Submit Ticket");
            checkElementColorHex(submitButton, "color", WHITE);
            checkElementBackgroundColor(submitButton, BLUE);
        });

        step("Отправка формы и создание тикета", () -> {

            createTicketPage.getBaseBlock("Submit a Ticket").clickButton("Submit Ticket");

            AssertsHelper.assertPageTitle(EXPECTED_PAGE_TITLE);
        });

        step("Валидация созданного тикета", () -> {
            ticketPage
                    .checkTextIsDisplay(PROBLEM_DESCRIPTION)
                    .checkTextIsDisplay(userEmail)
                    .checkTextIsDisplay(PRIORITY_VALUE);
        });

        end();
    }
}