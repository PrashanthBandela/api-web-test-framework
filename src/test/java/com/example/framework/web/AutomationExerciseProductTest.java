package com.example.framework.web;

import java.util.List;
import org.openqa.selenium.By;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

@Epic("Web")
@Feature("Product discovery")
public class AutomationExerciseProductTest extends AutomationExerciseTestBase {
    @Test(groups = {"web", "web-products"})
    public void testCase08VerifyProductsAndProductDetails() {
        page.openProducts();
        assertTrue(page.visibleProductCount() > 0);
        page.openProductDetails(1);
        String details = page.productDetailsText();
        assertTrue(details.contains("Blue Top"));
        assertTrue(details.contains("Category"));
        assertTrue(details.contains("Rs."));
        assertTrue(details.contains("Availability"));
        assertTrue(details.contains("Condition"));
        assertTrue(details.contains("Brand"));
    }

    @Test(groups = {"web", "web-products"})
    public void testCase09SearchProduct() {
        page.openProducts();
        page.searchProducts("top");
        assertTrue(page.visibleProductCount() > 0);
        assertEquals(driver.findElement(By.id("search_product")).getAttribute("value"), "top");
        assertTrue(driver.findElements(By.cssSelector(".productinfo p")).stream()
                .anyMatch(productName -> productName.getText().toLowerCase().contains("top")),
                "The search results should include products matching the search term");
    }

    @Test(groups = {"web", "web-products"})
    public void testCase18ViewCategoryProducts() {
        page.openCategory("Women", "/category_products/1");
        page.waitForText("WOMEN - DRESS PRODUCTS");
        page.openCategory("Men", "/category_products/3");
        page.waitForText("MEN - TSHIRTS PRODUCTS");
    }

    @Test(groups = {"web", "web-products"})
    public void testCase19ViewBrandProducts() {
        page.openProducts();
        driver.findElement(By.cssSelector("a[href='/brand_products/Polo']")).click();
        page.waitForText("BRAND - POLO PRODUCTS");
        assertTrue(page.visibleProductCount() > 0);
        driver.findElement(By.cssSelector("a[href='/brand_products/Biba']")).click();
        page.waitForText("BRAND - BIBA PRODUCTS");
    }

    @Test(groups = {"web", "web-products"})
    public void testCase21AddReviewOnProduct() {
        page.openProducts();
        page.openProductDetails(1);
        page.waitForText("WRITE YOUR REVIEW");
        page.addReview("Automation Reviewer", uniqueEmail());
    }
}
