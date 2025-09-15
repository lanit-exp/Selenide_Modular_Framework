package ru.lanit.at.utils.asserts;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.asserts.IAssert;
import org.testng.asserts.SoftAssert;
import org.testng.collections.Maps;

import java.util.Map;

import static ru.lanit.at.utils.allure.AllureHelper.setStepStatusBroken;

public class SoftAssertManager extends SoftAssert {
    private static final Logger LOGGER = LoggerFactory.getLogger(SoftAssertManager.class);
    private final Map<AssertionError, IAssert<?>> errors = Maps.newLinkedHashMap();

    @Override
    protected void doAssert(IAssert<?> a) {
        onBeforeAssert(a);
        try {
            a.doAssert();
            onAssertSuccess(a);
            LOGGER.debug("Успешно проверено: [{}]", a.getActual());
        } catch (AssertionError ex) {
            LOGGER.error(ex.getMessage());
            onAssertFailure(a, ex);
            errors.put(ex, a);
            setStepStatusBroken(ex);
        } finally {
            onAfterAssert(a);
        }
    }

    @Override
    public void assertAll() {
        if (!errors.isEmpty()) {
            StringBuilder sb = new StringBuilder("The following asserts failed:");
            boolean first = true;
            for (Map.Entry<AssertionError, IAssert<?>> ae : errors.entrySet()) {
                if (first) {
                    first = false;
                } else {
                    sb.append(",");
                }
                sb.append("\n\t");
                sb.append(ae.getKey().getMessage());
                ae.getKey().printStackTrace();
            }
            flush();
            throw new AssertionError(sb.toString());
        }
    }

    public void flush() {
        errors.clear();
    }

    public boolean hasErrors() {
        return !errors.isEmpty();
    }
}
