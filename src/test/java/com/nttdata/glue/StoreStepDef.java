package com.nttdata.glue;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.cucumber.java.es.*;
import io.restassured.RestAssured;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StoreStepDef {

    private static String baseUrl;
    private static Long orderId;
    private static Map<String, Object> requestBody;
    private static Response response;

    @Given("defino la URL base {string}")
    public void definoUrlBase(String url) {
        baseUrl = url;
    }

    @And("genero un id aleatorio para la orden")
    public void generarId() {
        orderId = System.currentTimeMillis();
    }

    @And("preparo el body con cantidad {int}, estado {string} y complete {word}")
    public void prepararBody(int quantity, String status, String completeStr) {
        boolean complete = Boolean.parseBoolean(completeStr);
        requestBody = new HashMap<>();
        requestBody.put("id", orderId);
        requestBody.put("petId", 1);
        requestBody.put("quantity", quantity);
        requestBody.put("status", status);
        requestBody.put("complete", complete);
    }

    @When("envío la petición POST a {string}")
    public void envioPost(String path) {
        response = RestAssured.given()
                .contentType("application/json")
                .body(requestBody)
                .post(baseUrl + path);
    }

    @Then("valido que el código de respuesta sea {int}")
    public void validoCodigo(int status) {
        assertThat(response.getStatusCode(), is(status));
    }

    @And("valido que el body de respuesta contenga la orden creada")
    public void validarBodyCreado() {
        assertThat(response.jsonPath().getLong("id"), is(orderId));
        assertThat(response.jsonPath().getInt("quantity"), is((Integer) requestBody.get("quantity")));
        assertThat(response.jsonPath().getString("status"), is(requestBody.get("status")));
    }

    @And("guardo el id de la orden creada")
    public void guardarId() {
        orderId = response.jsonPath().getLong("id");
    }

    @Given("tengo el id de la orden creada")
    public void tengoId() {
        assertThat(orderId, notNullValue());
    }

    @When("envío la petición GET a {string}")
    public void envioGet(String path) throws InterruptedException {
        Thread.sleep(2000); // espera 2 segundos
        response = RestAssured.get(baseUrl + path.replace("{id}", String.valueOf(orderId)));
    }

    @And("valido que el body de respuesta coincida con la orden creada")
    public void validarBodyConsultado() {
        assertThat(response.jsonPath().getLong("id"), is(orderId));
        assertThat(response.jsonPath().getInt("quantity"), is((Integer) requestBody.get("quantity")));
        assertThat(response.jsonPath().getString("status"), is(requestBody.get("status")));
    }
}