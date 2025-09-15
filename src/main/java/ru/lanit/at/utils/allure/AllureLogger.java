package ru.lanit.at.utils.allure;

import com.codeborne.selenide.WebDriverRunner;
import ru.lanit.at.config.Configs;
import io.qameta.allure.Allure;
import io.qameta.allure.listener.StepLifecycleListener;
import io.qameta.allure.listener.TestLifecycleListener;
import io.qameta.allure.model.Status;
import io.qameta.allure.model.StepResult;
import io.qameta.allure.model.TestResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.lanit.at.utils.asserts.AssertsManager;

import static io.qameta.allure.model.Status.*;
import static ru.lanit.at.web.driver.WebDriverActions.takeScreenshot;


public class AllureLogger implements StepLifecycleListener, TestLifecycleListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(AllureLogger.class);
    private static final ThreadLocal<Integer> indent = ThreadLocal.withInitial(() -> 0);
    private static final ThreadLocal<Boolean> isLogged = ThreadLocal.withInitial(() -> false);

    public static void step(final String stepName) {
        Allure.step(stepName, PASSED);
    }

    public static void step(final String stepName, final Allure.ThrowableRunnableVoid runnable) {
        logMessage(stepName);
        isLogged.set(true);
        Allure.step(stepName, runnable);
    }

    public static <T> T step(final String stepName, final Allure.ThrowableRunnable<T> runnable) {
        logMessage(stepName);
        isLogged.set(true);
        return Allure.step(stepName, runnable);
    }

    @Override
    public void beforeTestStart(TestResult result) {
        LOGGER.info("TEST START: " + result.getFullName());
    }

    @Override
    public void beforeStepStart(StepResult result) {
        String stepName = result.getName();
        if ("step".equals(stepName) && isLogged.get()) {
            isLogged.set(false);
            return;
        }
        logMessage(stepName);
        isLogged.set(false);
    }

    /**
     * Прикрепление приложения перед остановкой шага в случае если шаг пропущен или провален
     *
     * @param result статус шага
     */
    @Override
    public void beforeStepStop(StepResult result) {
        if (result.getStatus().equals(BROKEN)
                || result.getStatus().equals(FAILED)
                || (result.getStatus().equals(PASSED) && Configs.web.screenAfterStep())) {
            if (isLastFailedStep(result)) {
                if (WebDriverRunner.hasWebDriverStarted()) {
                    AllureHelper.attachScreenShot("Screenshot", takeScreenshot());
                }
            }
        }
    }

    private boolean isLastFailedStep(StepResult result) {
        return result.getSteps().stream().noneMatch(s -> s.getStatus() == FAILED || s.getStatus() == BROKEN);
    }

    @Override
    public void afterStepStop(StepResult result) {
        indent.set(indent.get() - 1);

        if (result.getStatus().equals(FAILED) && result.getSteps().size() == 0) {
            LOGGER.info("Шаг завершен с ошибкой: {}", result.getStatusDetails().getMessage());
        }

        if (!result.getStatus().equals(Status.SKIPPED)) {
            if (isHasInnerBrokenStep(result)) {
                LOGGER.info("Устанавливаем для шага: '" + result.getName() + "', статус=BROKEN");
                result.setStatus(Status.BROKEN);
            }
        }

        if (result.getDescription() != null && (result.getDescription().contains("SoftAssert"))) {
            LOGGER.info("Устанавливаем для шага: '{}', статус=BROKEN", result.getName());
            result.setStatus(BROKEN);
        }
    }

    @Override
    public void beforeTestStop(TestResult result) {
        Status status = result.getStatus();
        if (status != null && (result.getStatus().equals(FAILED) || result.getStatus().equals(BROKEN))) {
            AssertsManager.getAssertsManager().softAssert().flush();
        }
        indent.remove();
        isLogged.remove();
    }

    private boolean isHasInnerBrokenStep(StepResult result) {
        for (StepResult r : result.getSteps()) {
            if (r.getStatus().equals(Status.BROKEN)) {
                return true;
            }
        }
        return false;
    }

    private static void logMessage(String stepName) {
        int localIndent = indent.get();
        String prefix = localIndent > 0 ? ">".repeat(localIndent) + " " : "";
        LOGGER.info("{}{}", prefix, stepName);
        indent.set(localIndent + 1);
    }
}