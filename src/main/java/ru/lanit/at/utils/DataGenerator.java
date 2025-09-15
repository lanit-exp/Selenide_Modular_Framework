package ru.lanit.at.utils;

import com.github.javafaker.Faker;
import io.qameta.allure.Param;
import io.qameta.allure.Step;
import lombok.SneakyThrows;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import static io.qameta.allure.model.Parameter.Mode.HIDDEN;
import static org.apache.commons.lang3.RandomStringUtils.randomAlphabetic;
import static org.apache.commons.lang3.RandomStringUtils.randomNumeric;
import static ru.lanit.at.utils.allure.AllureLogger.step;

public class DataGenerator {

    private static final Faker fakerRu = new Faker(new Locale("ru-RU"));
    private static final Faker fakerEn = new Faker();

    private DataGenerator() {
    }

    /**
     * Генерирует набор русских, английских букв и цифр по маске
     * <p>
     * R - Русская буква
     * D - Цифра
     * E - Английская буква
     *
     * @return - рандомная строка
     */
    public static String generateValueByMask(String mask) {
        StringBuilder result = new StringBuilder();
        char[] chars = mask.toCharArray();
        for (char aChar : chars) {
            switch (String.valueOf(aChar)) {
                case "R":
                    result.append(getRussianLetter());
                    break;
                case "D":
                    result.append(randomNumeric(1));
                    break;
                case "E":
                    result.append(randomAlphabetic(1));
                    break;
                default:
                    result.append(aChar);
                    break;
            }
        }
        result.trimToSize();
        return result.toString();
    }

    /**
     * рандомная русская буква
     *
     * @return рандомная русская буква
     */
    private static String getRussianLetter() {
        int leftLimit = 1040;
        int rightLimit = 1103;
        String res = "";
        int a = ThreadLocalRandom.current().nextInt(leftLimit, rightLimit + 1);
        char symbol = (char) a;
        res += symbol;
        return res;
    }

    /**
     * Генерирует случайный е-майл с номером ТК и датой
     *
     * @return - строка из номера ТК и рандомных символов
     */
    public static String getRandomEmail(Integer numberTC) {
        return generateValueByMask("lanittestEEE%sTC%d@lanit.ru".formatted(LocalDate.now()
                .format(DateTimeFormatter.ofPattern("ddMM")), numberTC));
    }

    /**
     * Генерирует случайный НЕвалидный е-майл
     *
     * @return - строка из номера ТК и рандомных символов
     */
    public static String getRandomNotValidEmail() {
        return generateValueByMask("EEEEEDDDRRR@test");
    }

    /**
     * Генерирует случайный номер телефона с неиспользуемым кодом оператора (998)
     *
     * @return - строка рандомных цифр, формирующая номер телефона
     */
    public static String getRandomPhoneNumber() {
        return "7" + getRandomPhoneNumberWithout7();
    }

    public static String getRandomPhoneNumberWithout7() {
        return generateValueByMask("998DDDDDDD");
    }

    /**
     * Генерирует случайный IP-адресс
     *
     * @return - строка рандомных цифр, формирующая IP-адресс
     */
    public static String getRandomIpAdress() {
        return generateValueByMask("1DD.DD.DD.1DD");
    }

    @SneakyThrows
    @Step("Сгенерировать MD5 Hash значение для строки {data}")
    public static String getGeneratedMD5Hash(@Param(mode = HIDDEN) String data) {
        MessageDigest md = MessageDigest.getInstance("MD5");
        String hash = String.format("%032X", new BigInteger(1, md.digest(data.getBytes(StandardCharsets.UTF_8))));
        step("Получено значение '%s'".formatted(hash));
        return hash;
    }

    /**
     * Генерирует случайное число в диапазоне от min до max включительно
     *
     * @return - случайное число типа int
     */
    public static int randomIntInclusiveMax(int min, int max) {
        max -= min;
        return (int) (Math.random() * ++max) + min;
    }

    /**
     * Генерирует случайное число в диапазоне от min до max (исключая max)
     *
     * @return - случайное число типа int
     */
    public static int randomIntExcludingMax(int min, int max) {
        max -= min;
        return (int) (Math.random() * max) + min;
    }

    public static <T> T getRandomObjectFromList(List<T> list) {
        ValidationHelper.validateNotEmpty(list, "переданный список");
        return list.get(ThreadLocalRandom.current().nextInt(list.size()));
    }

    /**
     * Формирует набор символов ASCII
     *
     * @return List символов ASCII
     */
    public static List<String> getSymbolsList() {
        return List.of("!", "\"", "#", "$", "%", "&", "'", "(", ")", "*", "+", ",", "-", ".", "/", ":",
                ";", "<", "=", ">", "?", "@", "[", "\\", "^", "_", "`", "{", "|", "}", "~");
    }

    /**
     * Генерирует дату в формате dd.MM.yyyy
     *
     * @param daysCount плюс дней к текущей дате
     * @return String data
     */
    public static String generateFormattedDateFromToday(@Param(mode = HIDDEN) int daysCount) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        LocalDate generatedDate = LocalDate.now().plusDays(daysCount);
        return generatedDate.format(formatter);
    }

    /**
     * Возвращает правильную форму слова в зависимости от числа.
     * <p>
     * Метод определяет форму существительного на основе числового значения,
     * например, для значений 1, 2, и 5: "1 ночь", "2 ночи", "5 ночей".
     * </p>
     *
     * @param number        Число, на основе которого определяется форма слова.
     * @param formForCount1 Форма слова для числа, оканчивающегося на 1 (кроме 11), например, "ночь".
     * @param formForCount2 Форма слова для чисел, оканчивающихся на 2, 3, или 4 (кроме 12-14), например, "ночи".
     * @param formForCount5 Форма слова для всех остальных чисел, например, "ночей".
     * @return Правильная форма слова в зависимости от числа.
     */
    public static String getPluralForm(int number, String formForCount1, String formForCount2, String formForCount5) {
        if (number % 10 == 1 && number % 100 != 11) {
            return formForCount1;
        } else if (number % 10 >= 2 && number % 10 <= 4 && (number % 100 < 10 || number % 100 >= 20)) {
            return formForCount2;
        } else {
            return formForCount5;
        }
    }

    public static <K, V> Map.Entry<K, V> getRandomEntryFromMap(Map<K, V> map) {
        List<Map.Entry<K, V>> entries = new ArrayList<>(map.entrySet());
        return getRandomObjectFromList(entries);
    }

    /**
     * Генерирует число заданной длинны в 16-ой форме
     *
     * @param length количество символов (24 для cmsID)
     * @return String число нужной длины
     */
    public static String generateRandomHexNumber(int length) {
        String hexCharacters = "0123456789abcdef";
        SecureRandom random = new SecureRandom();
        StringBuilder hexNumber = new StringBuilder(length);

        for (int i = 0; i < length; i++) {
            int randomIndex = random.nextInt(hexCharacters.length());
            hexNumber.append(hexCharacters.charAt(randomIndex));
        }

        return hexNumber.toString();
    }

    public static double generateRandomRating() {
        double rand = (Math.random() * 10.0) + 0.1;
        return (int) (rand * 10) / 10.0;
    }
}