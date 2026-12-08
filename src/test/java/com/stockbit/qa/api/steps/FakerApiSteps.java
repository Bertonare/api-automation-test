package com.stockbit.qa.api.steps;

import com.stockbit.qa.api.client.FakerApiClient;
import com.stockbit.qa.api.config.ConfigReader;
import com.stockbit.qa.api.context.ScenarioContext;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.http.ContentType;
import io.restassured.path.json.config.JsonPathConfig;
import io.restassured.response.Response;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

/**
 * Cucumber step definitions for FakerAPI v2 contract, boundary, domain, and negative tests.
 */
public class FakerApiSteps {

    private final FakerApiClient apiClient;
    private final ScenarioContext context;

    public FakerApiSteps(FakerApiClient apiClient, ScenarioContext context) {
        this.apiClient = apiClient;
        this.context = context;
    }

    @Given("the FakerAPI query parameters are reset")
    public void resetQueryParameters() {
        context.clearQueryParams();
    }

    @Given("query parameter {string} is set to {string}")
    public void setQueryParameter(String key, String value) {
        context.putQueryParam(key, value);
    }

    @Given("the following query parameters are set:")
    public void setQueryParametersTable(DataTable dataTable) {
        Map<String, String> params = dataTable.asMap(String.class, String.class);
        params.forEach(context::putQueryParam);
    }

    @When("a GET request is sent to the {string} resource")
    public void sendGetRequest(String resource) {
        context.setLastEndpoint(resource);
        Response response = apiClient.get(resource, context.getQueryParams());
        context.setCurrentResponse(response);
    }

    @When("a second GET request is sent to the {string} resource for comparison")
    public void sendComparisonGetRequest(String resource) {
        context.setLastEndpoint(resource);
        Response response = apiClient.get(resource, context.getQueryParams());
        context.setComparisonResponse(response);
    }

    @When("a {string} request is sent to the {string} resource")
    public void sendHttpMethodRequest(String method, String resource) {
        context.setLastEndpoint(resource);
        Response response = apiClient.sendMethod(method, resource, context.getQueryParams());
        context.setCurrentResponse(response);
    }

    @Then("the response HTTP status code should be {int}")
    public void verifyHttpStatus(int expectedStatus) {
        assertThat(context.getCurrentResponse().getStatusCode())
                .as("HTTP status code for %s", context.getLastEndpoint())
                .isEqualTo(expectedStatus);
    }

    @And("the response content type should be JSON")
    public void verifyJsonContentType() {
        assertThat(context.getCurrentResponse().getContentType())
                .containsIgnoringCase(ContentType.JSON.toString());
    }

    @And("the response time should be under the configured SLA")
    public void verifyResponseTimeSla() {
        long maxMs = ConfigReader.getLong("max.response.time.ms");
        long actualMs = context.getCurrentResponse().timeIn(TimeUnit.MILLISECONDS);
        assertThat(actualMs)
                .as("Response time (ms) for %s", context.getLastEndpoint())
                .isLessThanOrEqualTo(maxMs);
    }

    @And("the response envelope should indicate status {string}, code {int}, and {int} items")
    public void verifyEnvelope(String expectedStatus, int expectedCode, int expectedTotal) {
        Response response = context.getCurrentResponse();
        assertThat(response.jsonPath().getString("status")).isEqualTo(expectedStatus);
        assertThat(response.jsonPath().getInt("code")).isEqualTo(expectedCode);
        assertThat(response.jsonPath().getInt("total")).isEqualTo(expectedTotal);
        assertThat(response.jsonPath().getList("data")).hasSize(expectedTotal);
    }

    @And("the response locale should be {string}")
    public void verifyResponseLocale(String expectedLocale) {
        assertThat(context.getCurrentResponse().jsonPath().getString("locale"))
                .isEqualTo(expectedLocale);
    }

    @And("the response should match the {string} JSON schema")
    public void verifyJsonSchema(String schemaName) {
        String schemaPath = "schemas/" + schemaName + "-schema.json";
        context.getCurrentResponse().then().assertThat()
                .body(matchesJsonSchemaInClasspath(schemaPath));
    }

    @And("both responses should have identical data payloads")
    public void verifyIdenticalPayloads() {
        List<Map<String, Object>> firstData = context.getCurrentResponse().jsonPath().getList("data");
        List<Map<String, Object>> secondData = context.getComparisonResponse().jsonPath().getList("data");
        assertThat(secondData).isEqualTo(firstData);
    }

    @And("the two responses should have different data payloads")
    public void verifyDifferentPayloads() {
        List<Map<String, Object>> firstData = context.getCurrentResponse().jsonPath().getList("data");
        List<Map<String, Object>> secondData = context.getComparisonResponse().jsonPath().getList("data");
        assertThat(secondData).isNotEqualTo(firstData);
    }

    @And("every product should have net_price between {double} and {double}, taxes {int}, and an accurate gross price")
    public void verifyProductPricingMath(double minPrice, double maxPrice, int expectedTaxes) {
        List<Map<String, Object>> products = context.getCurrentResponse().jsonPath()
                .using(JsonPathConfig.jsonPathConfig().numberReturnType(JsonPathConfig.NumberReturnType.BIG_DECIMAL))
                .getList("data");
        assertThat(products).isNotEmpty();

        BigDecimal min = BigDecimal.valueOf(minPrice);
        BigDecimal max = BigDecimal.valueOf(maxPrice);
        BigDecimal expectedTaxRate = BigDecimal.valueOf(expectedTaxes);

        for (Map<String, Object> product : products) {
            BigDecimal netPrice = new BigDecimal(product.get("net_price").toString());
            BigDecimal taxes = new BigDecimal(product.get("taxes").toString());
            BigDecimal actualGross = new BigDecimal(product.get("price").toString());

            assertThat(netPrice).isBetween(min, max);
            assertThat(taxes).isEqualByComparingTo(expectedTaxRate);

            BigDecimal multiplier = BigDecimal.ONE.add(
                    taxes.divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP)
            );
            BigDecimal expectedGross = netPrice.multiply(multiplier).setScale(2, RoundingMode.HALF_UP);
            assertThat(actualGross).isCloseTo(expectedGross, within(new BigDecimal("0.01")));
        }
    }

    @And("every person should have gender {string}")
    public void verifyPersonGender(String expectedGender) {
        List<String> genders = context.getCurrentResponse().jsonPath().getList("data.gender");
        assertThat(genders).isNotEmpty().allMatch(g -> expectedGender.equalsIgnoreCase(g));
    }

    @And("every person birthday should be between {string} and {string}")
    public void verifyPersonBirthdayRange(String startDateStr, String endDateStr) {
        LocalDate start = LocalDate.parse(startDateStr);
        LocalDate end = LocalDate.parse(endDateStr);
        List<String> birthdays = context.getCurrentResponse().jsonPath().getList("data.birthday");
        assertThat(birthdays).isNotEmpty();

        for (String bday : birthdays) {
            LocalDate parsed = LocalDate.parse(bday);
            assertThat(parsed).isBetween(start, end);
        }
    }

    @And("every image URL should contain {string} and {string}")
    public void verifyImageUrlParts(String partOne, String partTwo) {
        List<String> urls = context.getCurrentResponse().jsonPath().getList("data.url");
        assertThat(urls).isNotEmpty().allSatisfy(url -> {
            assertThat(url).contains(partOne);
            assertThat(url).contains(partTwo);
        });
    }

    @And("each custom item should contain non-null fields:")
    public void verifyCustomSchemaFields(DataTable fieldsTable) {
        List<String> expectedFields = fieldsTable.asList();
        List<Map<String, Object>> items = context.getCurrentResponse().jsonPath().getList("data");
        assertThat(items).isNotEmpty();

        for (Map<String, Object> item : items) {
            assertThat(item).containsKeys(expectedFields.toArray(new String[0]));
            for (String field : expectedFields) {
                assertThat(item.get(field)).as("Field %s", field).isNotNull();
            }
        }
    }

    @And("the error message should be {string}")
    public void verifyErrorMessage(String expectedMessage) {
        assertThat(context.getCurrentResponse().jsonPath().getString("message"))
                .isEqualTo(expectedMessage);
    }
}
