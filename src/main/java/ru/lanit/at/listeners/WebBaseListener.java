package ru.lanit.at.listeners;

import org.testng.*;
import ru.lanit.at.web.driver.WebDriverActions;
import ru.lanit.at.web.driver.WebDriverBuilder;

public class WebBaseListener extends BaseListener {

    @Override
    public void onTestStart(ITestResult result) {
        super.onTestStart(result);
        WebDriverBuilder.initDriver();
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        onTestFinish();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        onTestFinish();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        onTestFinish();
    }

    @Override
    public void afterInvocation(IInvokedMethod method, ITestResult testResult) {
        if (method.isConfigurationMethod() && !testResult.isSuccess()) {
            onTestFinish();
        }
    }

    private void onTestFinish() {
        WebDriverActions.close();
    }
}