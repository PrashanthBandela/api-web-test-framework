package com.example.framework.web;

import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

@Epic("Web")
@Feature("Cart")
public class AutomationExerciseCartTest extends AutomationExerciseTestBase {
    @Test(groups = {"web", "web-cart"})
    public void testCase10SubscribeOnHomePage() {
        page.subscribe(uniqueEmail());
    }

    @Test(groups = {"web", "web-cart"})
    public void testCase11SubscribeOnCartPage() {
        page.openCart();
        page.subscribe(uniqueEmail());
    }

    @Test(groups = {"web", "web-cart"})
    public void testCase12AddProductsToCart() {
        page.openProducts();
        page.addProductToCart(1);
        page.continueShopping();
        page.addProductToCart(2);
        page.viewCartFromModal();
        assertEquals(page.cartProductCount(), 2);
        assertTrue(page.cartText().contains("Blue Top"));
        assertTrue(page.cartText().contains("Men Tshirt"));
        for (WebElement row : driver.findElements(By.cssSelector("#cart_info_table tbody tr"))) {
            String price = row.findElement(By.cssSelector(".cart_price")).getText().trim();
            String quantity = row.findElement(By.cssSelector(".cart_quantity button")).getText().trim();
            String total = row.findElement(By.cssSelector(".cart_total")).getText().trim();
            assertEquals(quantity, "1");
            assertTrue(price.startsWith("Rs."));
            assertEquals(total, price);
        }
    }

    @Test(groups = {"web", "web-cart"})
    public void testCase13VerifyProductQuantityInCart() {
        page.openProductDetails(1);
        page.setProductQuantity(4);
        page.viewCartFromModal();
        assertEquals(page.cartProductCount(), 1);
        assertEquals(driver.findElement(By.cssSelector("#cart_info_table .cart_quantity button"))
                .getText().trim(), "4");
    }

    @Test(groups = {"web", "web-cart"})
    public void testCase17RemoveProductFromCart() {
        page.openProducts();
        page.addProductToCart(1);
        page.viewCartFromModal();
        assertEquals(page.cartProductCount(), 1);
        page.removeFirstCartProduct();
        assertEquals(page.cartProductCount(), 0);
    }

    @Test(groups = {"web", "web-cart"})
    public void testCase20SearchProductsAndVerifyCartAfterLogin() {
        String email = registerUser();
        page.logout();
        try {
            page.openProducts();
            page.searchProducts("top");
            List<WebElement> buttons = driver.findElements(
                    By.cssSelector(".productinfo a.add-to-cart[data-product-id]"));
            assertTrue(buttons.size() >= 2, "Search should return multiple products");
            for (int i = 0; i < 2; i++) {
                String productId = buttons.get(i).getAttribute("data-product-id");
                page.addProductToCart(Integer.parseInt(productId));
                if (i == 0) {
                    page.continueShopping();
                }
            }
            page.viewCartFromModal();
            assertEquals(page.cartProductCount(), 2);
            page.openLogin();
            page.login(email, PASSWORD);
            page.waitForText("Logged in as");
            page.openCart();
            assertEquals(page.cartProductCount(), 2);
        } finally {
            page.deleteAccountIfLoggedIn();
        }
    }

    @Test(groups = {"web", "web-cart"})
    public void testCase22AddRecommendedItemToCart() {
        page.addRecommendedProduct();
        page.viewCartFromModal();
        assertTrue(page.cartProductCount() > 0);
    }
}
