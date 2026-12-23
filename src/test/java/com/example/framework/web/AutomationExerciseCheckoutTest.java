package com.example.framework.web;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import java.io.IOException;
import java.nio.file.Files;
import java.util.stream.Stream;
import org.openqa.selenium.By;
import org.testng.annotations.Test;

import static org.testng.Assert.assertTrue;

@Epic("Web")
@Feature("Checkout")
public class AutomationExerciseCheckoutTest extends AutomationExerciseTestBase {
    @Test(groups = {"web", "web-checkout"})
    public void testCase14PlaceOrderRegisterDuringCheckout() {
        String email = uniqueEmail();
        page.openProducts();
        page.addProductToCart(1);
        page.viewCartFromModal();
        page.proceedToCheckout();
        page.registerFromCheckout("Checkout User", email, PASSWORD);
        try {
            page.openCart();
            page.proceedToCheckout();
            page.fillOrderComment("Register during checkout test");
            page.payForOrder();
        } finally {
            page.deleteAccountIfLoggedIn();
        }
    }

    @Test(groups = {"web", "web-checkout"})
    public void testCase15PlaceOrderRegisterBeforeCheckout() {
        registerUser();
        try {
            addProductOne();
            page.openCart();
            page.proceedToCheckout();
            page.fillOrderComment("Register before checkout test");
            page.payForOrder();
        } finally {
            page.deleteAccountIfLoggedIn();
        }
    }

    @Test(groups = {"web", "web-checkout"})
    public void testCase16PlaceOrderLoginBeforeCheckout() {
        String email = registerUser();
        page.logout();
        try {
            page.openLogin();
            page.login(email, PASSWORD);
            page.waitForText("Logged in as");
            addProductOne();
            page.openCart();
            page.proceedToCheckout();
            page.fillOrderComment("Login before checkout test");
            page.payForOrder();
        } finally {
            page.deleteAccountIfLoggedIn();
        }
    }

    @Test(groups = {"web", "web-checkout"})
    public void testCase23VerifyAddressDetailsAtCheckout() {
        registerUser();
        try {
            addProductOne();
            page.openCart();
            page.proceedToCheckout();
            String delivery = driver.findElement(By.id("address_delivery")).getText();
            String billing = driver.findElement(By.id("address_invoice")).getText();
            assertTrue(delivery.contains("100 Test Street"));
            assertTrue(billing.contains("100 Test Street"));
        } finally {
            page.deleteAccountIfLoggedIn();
        }
    }

    @Test(groups = {"web", "web-checkout"})
    public void testCase24DownloadInvoiceAfterPurchase() throws IOException {
        String email = uniqueEmail();
        page.openProducts();
        page.addProductToCart(1);
        page.viewCartFromModal();
        page.proceedToCheckout();
        page.registerFromCheckout("Invoice User", email, PASSWORD);
        try {
            page.openCart();
            page.proceedToCheckout();
            page.fillOrderComment("Invoice download test");
            page.payForOrder();
            page.downloadInvoice();
            page.waitForFile(downloadDirectory);
            try (Stream<java.nio.file.Path> files = Files.list(downloadDirectory)) {
                assertTrue(files.findAny().isPresent(), "The invoice should be downloaded");
            }
        } finally {
            page.deleteAccountIfLoggedIn();
        }
    }
}
