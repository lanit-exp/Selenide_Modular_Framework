package ru.lanit.at.utils.validation;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import org.testng.Assert;

import java.util.Collection;
import java.util.Set;


public class DtoValidator {

    public static <T> T validate(T object) {

        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {

            Set<ConstraintViolation<Object>> constraintViolations = factory.getValidator().validate(object);

            if (!constraintViolations.isEmpty()) {
                StringBuilder sb = new StringBuilder();

                constraintViolations.forEach(violation -> {

                    sb.append("Ошибка сопоставления полей:%n outer class: [%s],%n property: [%s],%n value: [%s],%n message: [%s]".formatted(
                        object.getClass().getName(),
                        violation.getPropertyPath(),
                        violation.getInvalidValue(),
                        violation.getMessage()
                    ));

                    sb.append("\n\n");
                });

                Assert.fail(sb.toString());
            }
            return object;
        }
    }

    public static <T> Collection<T> validateCollection(Collection<T> objects) {
        for (T object : objects) {
            DtoValidator.validate(object);
        }
        return objects;
    }
}