package ru.lanit.at.utils.allure;

import io.qameta.allure.attachment.DefaultAttachmentProcessor;
import io.qameta.allure.attachment.FreemarkerAttachmentRenderer;
import io.qameta.allure.attachment.http.HttpRequestAttachment;
import io.qameta.allure.attachment.http.HttpRequestAttachment.Builder;
import io.qameta.allure.attachment.http.HttpResponseAttachment;
import io.restassured.filter.FilterContext;
import io.restassured.filter.OrderedFilter;
import io.restassured.filter.log.UrlDecoder;
import io.restassured.internal.NameAndValue;
import io.restassured.internal.support.Prettifier;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

import static io.qameta.allure.Allure.step;

public class AllureRestAssured implements OrderedFilter {
    private final String requestTemplatePath = "request.ftl";
    private final String responseTemplatePath = "response.ftl";
    private final int responseBodyLimit = 50_000;
    private static final Prettifier prettifier = new Prettifier();
    public static final AllureRestAssured LOG_FILTER = new AllureRestAssured();

    @Override
    public Response filter(FilterableRequestSpecification requestSpec, FilterableResponseSpecification responseSpec, FilterContext filterContext) {

        String url = getUri(requestSpec);

        Builder requestAttachmentBuilder = Builder.create("Request", url)
                .setMethod(requestSpec.getMethod())
                .setHeaders(toMapConverter(requestSpec.getHeaders()))
                .setCookies(toMapConverter(requestSpec.getCookies()));

        if (Objects.nonNull(requestSpec.getBody())) {
            requestAttachmentBuilder.setBody(prettifier.getPrettifiedBodyIfPossible(requestSpec));
        }

        HttpRequestAttachment requestAttachment = requestAttachmentBuilder.build();

        AtomicReference<Response> response = new AtomicReference<>();

        step("Выполнение запроса %s %s".formatted(requestAttachment.getMethod(), getUri(requestSpec)), () -> {
            new DefaultAttachmentProcessor().addAttachment(requestAttachment, new FreemarkerAttachmentRenderer(this.requestTemplatePath));

            response.set(filterContext.next(requestSpec, responseSpec));

            String responseBody = prettifier.getPrettifiedBodyIfPossible(response.get(), response.get().getBody());

            if (responseBody.length() > responseBodyLimit) {
                responseBody = responseBody.substring(0, responseBodyLimit) + "\n~~~~~~~~~~~~~~~~~~~~~~~~~\n Body size: " + responseBody.length();
            }

            HttpResponseAttachment responseAttachment = HttpResponseAttachment.Builder.create("Response")
                    .setResponseCode(response.get().getStatusCode())
                    .setHeaders(toMapConverter(response.get().getHeaders()))
                    .setBody(responseBody.replaceAll("<", "&lt").replaceAll(">", "&gt"))
                    .build();

            new DefaultAttachmentProcessor().addAttachment(responseAttachment, new FreemarkerAttachmentRenderer(this.responseTemplatePath));
        });

        return response.get();
    }

    private static Map<String, String> toMapConverter(Iterable<? extends NameAndValue> items) {
        Map<String, String> result = new HashMap<>();
        items.forEach((h) -> {
            result.put(h.getName(), h.getValue());
        });
        return result;
    }

    @Override
    public int getOrder() {
        return LOWEST_PRECEDENCE;
    }

    private String getUri(FilterableRequestSpecification requestSpec) {
        Charset charset = Charset.forName(requestSpec.getConfig().getEncoderConfig().defaultQueryParameterCharset());
        return UrlDecoder.urlDecode(requestSpec.getURI(), charset, true);
    }
}
