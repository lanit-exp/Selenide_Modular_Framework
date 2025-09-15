package ru.lanit.at.web.app;

import com.codeborne.selenide.WebDriverRunner;
import com.google.common.base.Preconditions;
import ru.lanit.at.config.Configs;
import io.qameta.allure.Allure;
import org.testng.Assert;
import ru.lanit.at.web.app.pages.example.CreateTicketPage;
import ru.lanit.at.web.app.pages.example.MainPage;
import ru.lanit.at.web.app.pages.example.TicketPage;
import ru.lanit.at.web.driver.WebDriverActions;

import java.util.Map;

import static ru.lanit.at.utils.UrlHelper.buildQueryFromMap;
import static ru.lanit.at.utils.WebLinkHelper.concatenate;

public class App {

    public final MainPage mainPage;
    public final TicketPage ticketPage;
    public final CreateTicketPage createTicketPage;

    public App() {
        mainPage = new MainPage("/");
        ticketPage = new TicketPage("/");
        createTicketPage = new CreateTicketPage("/tickets/submit/");
    }

    // No @Step
    public void open(String urn) {
        open(urn, null);
    }

    public void open(String urn, Map<String, ?> query) {
        Preconditions.checkArgument(urn != null, "Аргумент 'urn' не должен быть null. Необходимо передать 'urn' при создании экземпляра страницы.");
        String uri = concatenate(Configs.web.webBaseUrl(), urn) + (query != null ? buildQueryFromMap(query) : "");
        WebDriverActions.open(uri);
        WebDriverActions.checkPageIsFound();
    }

    public void shouldBeOpened(String urn) {
        String webBaseUrl = Configs.web.webBaseUrl();
        String uri = concatenate(webBaseUrl, urn);
        Allure.step("Открыта страница c URI " + uri, () ->
                Assert.assertEquals(WebDriverRunner.getWebDriver().getCurrentUrl(), uri, "URI не совпадают"));
    }
}
