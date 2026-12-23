package com.example.framework.api;

import com.example.framework.config.Config;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import java.io.File;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class FruitShopClient {
    private static final String JSON = ContentType.JSON.toString();

    public Response getOverview() {
        return request().get("/");
    }

    public Response getOpenApiDocument() {
        return given().get(Config.get("api.docsUrl"));
    }

    public Response getSwaggerUi() {
        return given().get(Config.get("api.swaggerUiUrl"));
    }
    public Response getProducts(Map<String, ?> query) {
        return request().queryParams(query).get("/products");
    }

    public Response createProduct(Map<String, ?> product) {
        return request().contentType(JSON).body(product).post("/products");
    }

    public Response getProduct(int id) {
        return request().pathParam("id", id).get("/products/{id}");
    }

    public Response updateProduct(int id, Map<String, ?> product) {
        return request().contentType(JSON).pathParam("id", id).body(product).put("/products/{id}");
    }

    public Response deleteProduct(int id) {
        return request().pathParam("id", id).delete("/products/{id}");
    }

    public Response patchProduct(int id, Map<String, ?> patch) {
        return request().contentType(JSON).pathParam("id", id).body(patch).patch("/products/{id}");
    }

    public Response getProductImage(int id) {
        return request().accept("image/*").pathParam("id", id).get("/products/{id}/image");
    }

    public Response uploadProductImage(int id, String username, String password, File image) {
        return request().auth().preemptive().basic(username, password)
                .pathParam("id", id)
                .multiPart("file", image, "image/png")
                .put("/products/{id}/image");
    }

    public Response uploadProductImageWithoutCredentials(int id, File image) {
        return request().pathParam("id", id)
                .multiPart("file", image, "image/png")
                .put("/products/{id}/image");
    }

    public Response getVendors(Map<String, ?> query) {
        return request().queryParams(query).get("/vendors");
    }

    public Response createVendor(Map<String, ?> vendor) {
        return request().contentType(JSON).body(vendor).post("/vendors");
    }

    public Response getVendor(int id) {
        return request().pathParam("id", id).get("/vendors/{id}");
    }

    public Response updateVendor(int id, Map<String, ?> vendor) {
        return request().contentType(JSON).pathParam("id", id).body(vendor).put("/vendors/{id}");
    }

    public Response getVendorProducts(int id, Map<String, ?> query) {
        return request().queryParams(query).pathParam("id", id).get("/vendors/{id}/products");
    }

    public Response addProductToVendor(int vendorId, int productId) {
        return request().pathParam("id", vendorId).pathParam("pid", productId)
                .put("/vendors/{id}/products/{pid}");
    }

    public Response getOrders(Map<String, ?> query) {
        return request().queryParams(query).get("/orders");
    }

    public Response getOrder(int id) {
        return request().pathParam("id", id).get("/orders/{id}");
    }

    public Response getOrderItems(int id) {
        return request().pathParam("id", id).get("/orders/{id}/items");
    }

    public Response purchaseOrder(int id) {
        return request().pathParam("id", id).put("/orders/{id}/actions/purchase");
    }

    public Response cancelOrder(int id) {
        return request().pathParam("id", id).put("/orders/{id}/actions/cancel");
    }

    public Response getCustomers(Map<String, ?> query) {
        return request().queryParams(query).get("/customers");
    }

    public Response getCustomer(int id) {
        return request().pathParam("id", id).get("/customers/{id}");
    }

    public Response getCustomerOrders(int id, Map<String, ?> query) {
        return request().queryParams(query).pathParam("id", id).get("/customers/{id}/orders");
    }

    public Response createCustomerOrder(int customerId, Map<String, ?> order) {
        return request().contentType(JSON).pathParam("id", customerId)
                .body(order).post("/customers/{id}/orders");
    }

    private io.restassured.specification.RequestSpecification request() {
        return given().baseUri(Config.get("api.baseUrl")).accept(ContentType.JSON);
    }
}
