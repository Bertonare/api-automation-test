package com.stockbit.qa.api.client;

import com.stockbit.qa.api.config.ConfigReader;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/**
 * Builds reusable REST Assured {@link RequestSpecification} instances.
 */
public final class RequestSpecFactory {

    private RequestSpecFactory() {
    }

    public static RequestSpecification createBaseSpec() {
        RequestSpecBuilder builder = new RequestSpecBuilder()
                .setBaseUri(ConfigReader.get("base.url"))
                .setAccept(ContentType.JSON)
                .setContentType(ContentType.JSON);

        if (ConfigReader.getBoolean("log.requests")) {
            builder.log(LogDetail.URI);
        }
        return builder.build();
    }
}
