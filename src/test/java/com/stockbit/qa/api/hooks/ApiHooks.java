package com.stockbit.qa.api.hooks;

import com.stockbit.qa.api.context.ScenarioContext;
import io.cucumber.java.After;
import io.cucumber.java.Scenario;
import io.restassured.response.Response;

import java.nio.charset.StandardCharsets;

/**
 * Attaches HTTP response payloads to Cucumber reports whenever a scenario fails.
 */
public class ApiHooks {

    private final ScenarioContext context;

    public ApiHooks(ScenarioContext context) {
        this.context = context;
    }

    @After
    public void attachFailureEvidence(Scenario scenario) {
        Response response = context.getCurrentResponse();
        if (scenario.isFailed() && response != null) {
            String details = String.format(
                    "Endpoint: %s%nQuery Params: %s%nStatus: %d%nBody:%n%s",
                    context.getLastEndpoint(),
                    context.getQueryParams(),
                    response.getStatusCode(),
                    response.asPrettyString()
            );
            scenario.attach(details.getBytes(StandardCharsets.UTF_8), "text/plain", "API Failure Evidence");
        }
    }
}
