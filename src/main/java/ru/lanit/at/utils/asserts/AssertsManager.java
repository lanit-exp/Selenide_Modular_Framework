package ru.lanit.at.utils.asserts;

public class AssertsManager {
    private static final ThreadLocal<AssertsManager> assertsManagerThreadLocal = new ThreadLocal<>();

    private SoftAssertManager asserts;

    public SoftAssertManager softAssert() {
        return asserts;
    }

    public static synchronized AssertsManager getAssertsManager() {
        AssertsManager localInstance = assertsManagerThreadLocal.get();
        if (localInstance == null) {
            synchronized (AssertsManager.class) {
                localInstance = assertsManagerThreadLocal.get();
                if (localInstance == null) {
                    AssertsManager assertsManager = new AssertsManager();
                    assertsManager.setAsserts(new SoftAssertManager());
                    assertsManagerThreadLocal.set(assertsManager);
                    localInstance = assertsManagerThreadLocal.get();
                }
            }
        }
        return localInstance;

    }

    private void setAsserts(SoftAssertManager asserts) {
        this.asserts = asserts;
    }
}
