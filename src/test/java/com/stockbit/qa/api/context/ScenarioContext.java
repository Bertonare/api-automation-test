package com.stockbit.qa.api.context;

import io.restassured.response.Response;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Per-scenario mutable state shared across Cucumber step classes via PicoContainer DI.
 */
public class ScenarioContext {

    private final Map<String, String> queryParams = new LinkedHashMap<>();
    private String lastEndpoint;
    private Response currentResponse;
    private Response comparisonResponse;

    public void putQueryParam(String key, String value) {
        queryParams.put(key, value);
    }

    public Map<String, String> getQueryParams() {
        return queryParams;
    }

    public void clearQueryParams() {
        queryParams.clear();
    }

    public String getLastEndpoint() {
        return lastEndpoint;
    }

    public void setLastEndpoint(String lastEndpoint) {
        this.lastEndpoint = lastEndpoint;
    }

    public Response getCurrentResponse() {
        return currentResponse;
    }

    public void setCurrentResponse(Response currentResponse) {
        this.currentResponse = currentResponse;
    }

    public Response getComparisonResponse() {
        return comparisonResponse;
    }

    public void setComparisonResponse(Response comparisonResponse) {
        this.comparisonResponse = comparisonResponse;
    }
}
