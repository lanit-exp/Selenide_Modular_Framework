package ru.lanit.at.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SleepHelper {

    private static final Logger LOG = LoggerFactory.getLogger(SleepHelper.class);

    public static void pauseSec(int sec) {
        LOG.info("Ожидание {} секунд", sec);
        try {
            Thread.sleep(sec * 1000L);
        } catch (InterruptedException e) {
            LOG.error(e.getMessage());
        }
    }

}
