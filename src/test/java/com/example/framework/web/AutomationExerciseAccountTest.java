package com.example.framework.web;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

import static org.testng.Assert.assertTrue;

@Epic("Web")
@Feature("Account management")
public class AutomationExerciseAccountTest extends AutomationExerciseTestBase {
    @Test(groups = {"web", "web-account"})
    public void testCase01RegisterUser() {
        String email = uniqueEmail();
        try {
            page.register("WebTestUser", email, PASSWORD);
            page.waitForText("Logged in as");
        } finally {
            page.deleteAccountIfLoggedIn();
        }
    }

    @Test(groups = {"web", "web-account"})
    public void testCase02LoginWithCorrectCredentials() {
        String email = registerUser();
        try {
            page.logout();
            page.openLogin();
            page.login(email, PASSWORD);
            page.waitForText("Logged in as");
        } finally {
            page.deleteAccountIfLoggedIn();
        }
    }

    @Test(groups = {"web", "web-account"})
    public void testCase03LoginWithIncorrectCredentials() {
        page.openLogin();
        page.login(uniqueEmail(), "incorrect-password");
        assertTrue(page.loginError().contains("Your email or password is incorrect!"));
    }

    @Test(groups = {"web", "web-account"})
    public void testCase04LogoutUser() {
        String email = registerUser();
        try {
            page.logout();
            assertTrue(driver.getCurrentUrl().contains("/login"));
        } finally {
            page.openLogin();
            page.login(email, PASSWORD);
            page.deleteAccountIfLoggedIn();
        }
    }

    @Test(groups = {"web", "web-account"})
    public void testCase05RegisterWithExistingEmail() {
        String email = registerUser();
        page.logout();
        try {
            page.openLogin();
            page.submitSignup("DuplicateUser", email);
            page.waitForText("Email Address already exist!");
            assertTrue(page.signupError().contains("Email Address already exist!"));
        } finally {
            page.openLogin();
            page.login(email, PASSWORD);
            page.deleteAccountIfLoggedIn();
        }
    }
}
