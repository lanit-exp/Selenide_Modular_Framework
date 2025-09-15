package ru.lanit.at.annotations;

import ru.lanit.at.annotations.SkipTest.List;
import lombok.Getter;

import java.lang.annotation.Documented;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;


@Documented
@Repeatable(List.class)
@Retention(RUNTIME)
@Target(TYPE)
public @interface SkipTest {

    Cause cause();
    String detailedDescription() default "";

    enum Cause {
        NOT_ACTUAL("Тест не актуален.");

        @Getter final String description;

        Cause(String description) {
            this.description = description;
        }
    }

    @Documented
    @Target(TYPE)
    @Retention(RUNTIME)
    @interface List {
        SkipTest[] value();
    }
}
