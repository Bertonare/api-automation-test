package com.stockbit.qa.api.client;

import io.restassured.RestAssured;
import io.restassured.response.Response;

import java.util.Map;

/**
 * Service client encapsulating HTTP operations against FakerAPI v2 endpoints.
 */
public class FakerApiClient {

    public Response get(String resourcePath, Map<String, String> queryParams) {
        var request = RestAssured.given().spec(RequestSpecFactory.createBaseSpec());
        if (queryParams != null && !queryParams.isEmpty()) {
            request.queryParams(queryParams);
        }
        return request.when().get(normalizePath(resourcePath));
    }

    public Response sendMethod(String method, String resourcePath, Map<String, String> queryParams) {
        var request = RestAssured.given().spec(RequestSpecFactory.createBaseSpec());
        if (queryParams != null && !queryParams.isEmpty()) {
            request.queryParams(queryParams);
        }
        return switch (method.toUpperCase()) {
            case "GET" -> request.when().get(normalizePath(resourcePath));
            case "POST" -> request.when().post(normalizePath(resourcePath));
            case "PUT" -> request.when().put(normalizePath(resourcePath));
            case "PATCH" -> request.when().patch(normalizePath(resourcePath));
            case "DELETE" -> request.when().delete(normalizePath(resourcePath));
            default -> throw new IllegalArgumentException("Unsupported HTTP method: " + method);
        };
    }

    private String normalizePath(String resourcePath) {
        return resourcePath.startsWith("/") ? resourcePath : "/" + resourcePath;
    }
}
