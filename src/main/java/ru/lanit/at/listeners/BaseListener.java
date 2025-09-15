package ru.lanit.at.listeners;

import ru.lanit.at.annotations.SkipTest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.*;
import ru.lanit.at.web.driver.WebDriverActions;
import ru.lanit.at.web.driver.WebDriverBuilder;

import java.util.*;

public class BaseListener implements ITestListener, IInvokedMethodListener, IMethodInterceptor, IClassListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(BaseListener.class);

    @Override
    public void onTestStart(ITestResult result) {
        checkSkipTestAnnotations(result);
        WebDriverBuilder.initDriver();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        LOGGER.info(result.getThrowable().getMessage());
    }

    private void checkSkipTestAnnotations(ITestResult result) {
        SkipTest[] annotations = result.getTestClass().getRealClass().getAnnotationsByType(SkipTest.class);

        for (SkipTest annotation : annotations) {
            SkipTest.Cause cause = annotation.cause();

            String detailedDescription = annotation.detailedDescription();
            String msg = detailedDescription.isEmpty()
                    ? cause.getDescription()
                    : "%s\n%s".formatted(cause.getDescription(), detailedDescription);

            switch (cause) {
                case NOT_ACTUAL -> throw new SkipException(msg);
                default ->
                        throw new AssertionError("Пропуск по причине '%s' не обрабатывается в WebBaseListener".formatted(cause));
            }
        }
    }


    @Override
    public List<IMethodInstance> intercept(List<IMethodInstance> list, ITestContext iTestContext) {
        return list;
    }

    @Override
    public void onTestSuccess(ITestResult result) {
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
