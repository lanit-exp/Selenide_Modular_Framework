package ru.lanit.at.utils;

import io.qameta.allure.Param;
import io.qameta.allure.Step;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;

import static io.qameta.allure.model.Parameter.Mode.HIDDEN;

public class FileHelper {

    private static final Logger LOGGER = LoggerFactory.getLogger(FileHelper.class);

    public static final double ONE_KB = 0.000977;

    /**
     * Генератор файла по заданному размеру и расширению
     *
     * @param fileSizeInMB размер файла в МБ
     * @param extension    расширение
     * @return сгенерированный файл
     */
    @Step("Сгенерировать файл {name}.{extension} размером {fileSizeInMB} Mb")
    public static File generate(@Param(mode = HIDDEN) String name,
                                @Param(mode = HIDDEN) double fileSizeInMB,
                                @Param(mode = HIDDEN) String extension) {
        File file = null;
        try {
            if (name.isEmpty())
                name = "fileGen_";
            file = File.createTempFile(name, extension.startsWith(".") ? extension : "." + extension);
            byte[] data = generateData(fileSizeInMB * 1_048_576, extension);
            BufferedOutputStream bos = new BufferedOutputStream(Files.newOutputStream(file.toPath()));
            bos.write(data);
            bos.close();
            LOGGER.info("Файл '{}' успешно сохранён на диск", file.getName());
        } catch (IOException error) {
            error.printStackTrace();
        }

        return file;
    }

    private static byte[] generateData(double i, String extension) {
        byte[] generatedData = new byte[(int) i];
        Arrays.fill(generatedData, (byte) 0);
        LOGGER.info("Сгенерирован массив данных '{}' байт", generatedData.length);
        addExtensionSign(generatedData, getExtensionSign(extension));
        return generatedData;
    }

    private static void addExtensionSign(byte[] generatedData, byte[] extensionSign) {
        System.arraycopy(extensionSign, 0, generatedData, 0, Math.min(extensionSign.length, generatedData.length));
    }

    private static byte[] getExtensionSign(String extension) {
        String ext = extension.toUpperCase().replace(".", "");
        switch (ext) {
            case "RAR":
                return "Rar!".getBytes();
            case "BMP":
                return "BM".getBytes();
            case "PNG":
                return "‰PNG".getBytes();
            case "JPEG":
            case "JPE":
            case "JPG":
                return "яШя".getBytes();
            case "PDF":
                return "%PDF-1.5".getBytes();
            case "XLS":
            case "DOC":
                return "РП\u0011аЎ±\u001Aб ".getBytes();
            case "XLSX":
            case "DOCX": // это не ошибка, он действительно как зип-файл
            case "ZIP":
                return "PK".getBytes();
            default:
                return "Generated test file".getBytes();
        }
    }
}