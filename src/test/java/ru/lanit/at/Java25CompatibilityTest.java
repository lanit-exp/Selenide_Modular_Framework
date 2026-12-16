package ru.lanit.at;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseBuilder;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.testng.Assert;
import org.testng.annotations.Test;
import ru.lanit.at.api.ResponseCustom;
import ru.lanit.at.utils.JacksonHelper;

import java.time.LocalDate;

public class Java25CompatibilityTest {
    @Data
    public static class Sample {
        @NotBlank
        private String name;
        private LocalDate date;
    }

    @Test
    public void preservesFieldsAndDates() {
        Sample sample = new Sample();
        sample.setName("Тест");
        sample.setDate(LocalDate.of(2026, 1, 15));

        var response = new ResponseBuilder()
                .setContentType("application/json")
                .setBody(JacksonHelper.writeValueAsString(sample))
                .build();
        var result = new ResponseCustom(response, new RequestSpecBuilder().build());
        Assert.assertEquals(result.getObject(Sample.class), sample);
    }

    @Test
    public void rejectsMissingName() {
        AssertionError failure = Assert.expectThrows(AssertionError.class,
                () -> JacksonHelper.validateJson("{}", Sample.class));
        Assert.assertTrue(failure.getMessage().contains("property: [name]"));
    }
}
