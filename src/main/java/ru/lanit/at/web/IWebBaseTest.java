package ru.lanit.at.web;

import ru.lanit.at.listeners.WebBaseListener;
import org.testng.annotations.Listeners;
import ru.lanit.at.web.app.App;

@Listeners(WebBaseListener.class)
public interface IWebBaseTest {

    App app = new App();
}