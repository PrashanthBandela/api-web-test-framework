package com.example.framework.api;

import com.example.framework.config.Config;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import java.io.File;
import java.nio.file.Files;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import org.testng.SkipException;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.isEmptyOrNullString;
import static org.testng.Assert.assertTrue;

@Epic("API")
@Feature("Fruit Shop")
public class FruitShopApiTest {
    private static final int MISSING_ID = 999999;
    private final FruitShopClient api = new FruitShopClient();

    @Test(groups = {"api", "api-docs"})
    public void overviewReturnsApiLinks() {
        api.getOverview().then().statusCode(200)
                .body("links.products_link", equalTo("/shop/v2/products"));
    }

    @Test(groups = {"api", "api-docs"})
    public void openApiDocumentIsAvailable() {
        api.getOpenApiDocument().then().statusCode(200)
                .body(containsString("Fruit Shop API"));
    }

    @Test(groups = {"api", "api-docs"})
    public void swaggerUiIsAvailable() {
        api.getSwaggerUi().then().statusCode(200)
                .contentType(containsString("text/html"));
    }

    @Test(groups = {"api", "api-products"})
    public void productsCollectionSupportsValidAndInvalidQueries() {
        api.getProducts(Map.of("start", 1, "limit", 3, "sort", "name", "order", "asc"))
                .then().statusCode(200).body("products", not(empty()));
        api.getProducts(Map.of("sort", "not-a-field")).then().statusCode(400);
        api.getProducts(Map.of("start", 0)).then().statusCode(400);
    }

    @Test(groups = {"api", "api-products"})
    public void createProductAcceptsValidProductAndRejectsMissingFields() {
        Map<String, Object> product = newProduct();
        Response created = api.createProduct(product);
        created.then().statusCode(201).body("name", equalTo(product.get("name")));
        created.then().body("price", equalTo(3.25f));
        int id = created.jsonPath().getInt("id");
        try {
            api.getProduct(id).then().statusCode(200).body("price", equalTo(3.25f));
        } finally {
            api.deleteProduct(id).then().statusCode(200);
        }
        assertNonSuccess(api.createProduct(Map.of("name", "Missing price")));
    }

    @Test(groups = {"api", "api-products"})
    public void getProductReturnsExistingAndMissingResults() {
        int productId = firstId(api.getProducts(Map.of()), "products");
        api.getProduct(productId).then().statusCode(200)
                .body("id", equalTo(productId))
                .body("name", not(isEmptyOrNullString()));
        api.getProduct(MISSING_ID).then().statusCode(404);
    }

    @Test(groups = {"api", "api-products"})
    public void updateProductUpdatesExistingAndRejectsMissingProduct() {
        Map<String, Object> product = newProduct();
        int id = createProduct(product);
        try {
            Map<String, Object> updated = Map.of("name", product.get("name"), "price", 8.25);
            api.updateProduct(id, updated).then().statusCode(200).body("price", equalTo(8.25f));
            assertNonSuccess(api.updateProduct(MISSING_ID, updated));
        } finally {
            api.deleteProduct(id).then().statusCode(200);
        }
    }

    @Test(groups = {"api", "api-products"})
    public void deleteProductDeletesExistingAndRejectsMissingProduct() {
        int id = createProduct(newProduct());
        api.deleteProduct(id).then().statusCode(200);
        api.getProduct(id).then().statusCode(404);
        api.deleteProduct(MISSING_ID).then().statusCode(404);
    }

    @Test(groups = {"api", "api-products"})
    public void patchProductPatchesExistingAndRejectsMissingProduct() {
        Map<String, Object> product = newProduct();
        int id = createProduct(product);
        try {
            api.patchProduct(id, Map.of("price", 6.75)).then()
                    .statusCode(200).body("price", equalTo(6.75f));
            assertNonSuccess(api.patchProduct(MISSING_ID, Map.of("price", 6.75)));
        } finally {
            api.deleteProduct(id).then().statusCode(200);
        }
    }

    @Test(groups = {"api", "api-products"})
    public void getProductImageReturnsImageOrNotFound() {
        api.getProductImage(1).then().statusCode(200).contentType(containsString("image/"));
        assertNonSuccess(api.getProductImage(MISSING_ID));
    }

    @Test(groups = {"api", "api-products"})
    public void uploadProductImageRejectsMissingCredentials() {
        File image = createPng();
        int id = createProduct(newProduct());
        try {
            Response response = api.uploadProductImageWithoutCredentials(id, image);
            assertTrue(response.statusCode() == 400 || response.statusCode() == 401
                            || response.statusCode() == 403,
                    "Unauthenticated image upload should be rejected, but returned "
                            + response.statusCode() + ": " + response.asString());
        } finally {
            api.deleteProduct(id).then().statusCode(200);
            image.delete();
        }
    }

    @Test(groups = {"api", "api-products"})
    public void uploadProductImageWithCredentials() {
        String username = System.getProperty("api.upload.username");
        String password = System.getProperty("api.upload.password");
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new SkipException("Set api.upload.username and api.upload.password to run the authenticated upload case");
        }
        File image = createPng();
        int id = createProduct(newProduct());
        try {
            api.uploadProductImage(id, username, password, image).then().statusCode(200);
            api.getProductImage(id).then().statusCode(200).contentType(containsString("image/"));
        } finally {
            api.deleteProduct(id).then().statusCode(200);
            image.delete();
        }
    }

    @Test(groups = {"api", "api-vendors"})
    public void vendorsCollectionSupportsValidAndInvalidQueries() {
        api.getVendors(Map.of("start", 1, "limit", 2)).then()
                .statusCode(200).body("vendors", not(empty()));
        api.getVendors(Map.of("limit", 0)).then().statusCode(400);
    }

    @Test(groups = {"api", "api-vendors"})
    public void createVendorAcceptsValidVendorAndRejectsMissingName() {
        Map<String, Object> vendor = Map.of("name", uniqueName("Vendor"));
        api.createVendor(vendor).then().statusCode(201).body("name", equalTo(vendor.get("name")));
        assertNonSuccess(api.createVendor(Map.of()));
    }

    @Test(groups = {"api", "api-vendors"})
    public void getVendorReturnsExistingAndMissingResults() {
        int vendorId = firstId(api.getVendors(Map.of()), "vendors");
        api.getVendor(vendorId).then().statusCode(200).body("id", equalTo(vendorId));
        api.getVendor(MISSING_ID).then().statusCode(404);
    }

    @Test(groups = {"api", "api-vendors"})
    public void updateVendorUpdatesExistingAndRejectsMissingVendor() {
        Map<String, Object> vendor = Map.of("name", uniqueName("Vendor"));
        int id = api.createVendor(vendor).then().statusCode(201).extract().path("id");
        Map<String, Object> updated = Map.of("name", uniqueName("UpdatedVendor"));
        api.updateVendor(id, updated).then().statusCode(200).body("name", equalTo(updated.get("name")));
        api.updateVendor(MISSING_ID, updated).then().statusCode(404);
    }

    @Test(groups = {"api", "api-vendors"})
    public void getVendorProductsReturnsProductsAndRejectsMissingVendor() {
        int vendorId = firstId(api.getVendors(Map.of()), "vendors");
        api.getVendorProducts(vendorId, Map.of("start", 1, "limit", 2)).then().statusCode(200);
        api.getVendorProducts(MISSING_ID, Map.of()).then().statusCode(404);
    }

    @Test(groups = {"api", "api-vendors"})
    public void addProductToVendorAcceptsExistingResourcesAndRejectsMissingOnes() {
        Map<String, Object> vendor = Map.of("name", uniqueName("Vendor"));
        int vendorId = api.createVendor(vendor).then().statusCode(201).extract().path("id");
        int productId = firstId(api.getProducts(Map.of()), "products");
        api.addProductToVendor(vendorId, productId).then().statusCode(200);
        api.addProductToVendor(MISSING_ID, productId).then().statusCode(404);
    }

    @Test(groups = {"api", "api-orders"})
    public void ordersCollectionSupportsValidAndInvalidStateFilters() {
        api.getOrders(Map.of("start", 1, "limit", 2, "state", "CREATED"))
                .then().statusCode(200).body("orders", not(empty()));
        api.getOrders(Map.of("state", "NOT_A_STATE")).then().statusCode(400);
    }

    @Test(groups = {"api", "api-orders"})
    public void getOrderReturnsExistingAndMissingResults() {
        int orderId = firstId(api.getOrders(Map.of()), "orders");
        api.getOrder(orderId).then().statusCode(200).body("id", equalTo(orderId));
        api.getOrder(MISSING_ID).then().statusCode(404);
    }

    @Test(groups = {"api", "api-orders"})
    public void getOrderItemsReturnsExistingAndMissingResults() {
        int orderId = firstId(api.getOrders(Map.of()), "orders");
        api.getOrderItems(orderId).then().statusCode(200).body("items", not(empty()));
        api.getOrderItems(MISSING_ID).then().statusCode(404);
    }

    @Test(groups = {"api", "api-orders"})
    public void purchaseOrderAcceptsCreatedOrderAndRejectsMissingOrder() {
        int orderId = createOrder();
        api.purchaseOrder(orderId).then().statusCode(200).body("state", equalTo("ORDERED"));
        api.purchaseOrder(MISSING_ID).then().statusCode(404);
    }

    @Test(groups = {"api", "api-orders"})
    public void cancelOrderAcceptsCreatedOrderAndRejectsMissingOrder() {
        int orderId = createOrder();
        api.cancelOrder(orderId).then().statusCode(200).body("state", equalTo("CANCELED"));
        api.cancelOrder(MISSING_ID).then().statusCode(404);
    }

    @Test(groups = {"api", "api-customers"})
    public void customersCollectionSupportsValidAndInvalidPagination() {
        api.getCustomers(Map.of("start", 1, "limit", 2)).then()
                .statusCode(200).body("customers", not(empty()));
        api.getCustomers(Map.of("start", 0)).then().statusCode(400);
    }

    @Test(groups = {"api", "api-customers"})
    public void getCustomerReturnsExistingAndMissingResults() {
        int customerId = firstId(api.getCustomers(Map.of()), "customers");
        api.getCustomer(customerId).then().statusCode(200)
                .body("firstname", not(isEmptyOrNullString()))
                .body("lastname", not(isEmptyOrNullString()));
        api.getCustomer(MISSING_ID).then().statusCode(404);
    }

    @Test(groups = {"api", "api-customers"})
    public void getCustomerOrdersReturnsExistingAndMissingResults() {
        int customerId = firstId(api.getCustomers(Map.of()), "customers");
        api.getCustomerOrders(customerId, Map.of("start", 1, "limit", 2)).then().statusCode(200);
        api.getCustomerOrders(customerId, Map.of("start", 0)).then().statusCode(400);
    }

    @Test(groups = {"api", "api-customers"})
    public void createCustomerOrderAcceptsValidOrderAndRejectsMissingCustomer() {
        int customerId = firstId(api.getCustomers(Map.of()), "customers");
        int productId = firstId(api.getProducts(Map.of()), "products");
        Map<String, Object> order = Map.of("items", List.of(Map.of("product", productId, "quantity", 1)));
        Response created = api.createCustomerOrder(customerId, order);
        created.then().statusCode(201).body("state", equalTo("CREATED"));
        int orderId = created.jsonPath().getInt("id");
        api.cancelOrder(orderId).then().statusCode(200);

        assertNonSuccess(api.createCustomerOrder(MISSING_ID, order));
    }

    private int createProduct(Map<String, Object> product) {
        return api.createProduct(product).then().statusCode(201).extract().path("id");
    }

    private int createOrder() {
        int customerId = firstId(api.getCustomers(Map.of()), "customers");
        int productId = firstId(api.getProducts(Map.of()), "products");
        Map<String, Object> order = Map.of("items", List.of(Map.of("product", productId, "quantity", 1)));
        return api.createCustomerOrder(customerId, order).then().statusCode(201).extract().path("id");
    }

    private static int firstId(Response response, String collection) {
        response.then().statusCode(200);
        int id = response.jsonPath().getInt(collection + "[0].id");
        assertTrue(id > 0, "The API must return at least one " + collection);
        return id;
    }

    private static Map<String, Object> newProduct() {
        return Map.of("name", uniqueName("Product"), "price", 3.25);
    }

    private static String uniqueName(String prefix) {
        return prefix + Long.toString(System.nanoTime(), 36);
    }

    private static void assertNonSuccess(Response response) {
        assertTrue(response.statusCode() >= 400 && response.statusCode() < 600,
                "Expected a 4xx or 5xx response but received " + response.statusCode());
    }

    private static File createPng() {
        try {
            byte[] png = Base64.getDecoder().decode(
                    "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+/9x8AAAAASUVORK5CYII=");
            File image = Files.createTempFile("fruit-shop-test-", ".png").toFile();
            Files.write(image.toPath(), png);
            image.deleteOnExit();
            return image;
        } catch (Exception e) {
            throw new IllegalStateException("Could not create the image-upload test fixture", e);
        }
    }
}
