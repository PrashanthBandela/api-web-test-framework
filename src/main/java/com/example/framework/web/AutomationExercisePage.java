package com.example.framework.web;

import com.example.framework.config.Config;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.logging.Logger;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

public class AutomationExercisePage {
    private static final Logger LOGGER = Logger.getLogger(AutomationExercisePage.class.getName());
    private static final By HOME_LINK = By.cssSelector("a[href='/']");
    private static final By PRODUCTS_LINK = By.cssSelector("a[href='/products']");
    private static final By CART_LINK = By.cssSelector("a[href='/view_cart']");
    private static final By LOGIN_LINK = By.cssSelector("a[href='/login']");
    private static final By DELETE_ACCOUNT_LINK = By.cssSelector("a[href='/delete_account']");
    private static final By PRODUCT_ROWS = By.cssSelector("#cart_info_table tbody tr");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public AutomationExercisePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Config.waitSeconds()));
    }

    public void openHome() {
        for (int attempt = 0; attempt < 2; attempt++) {
            try {
                driver.get(Config.get("web.baseUrl"));
                wait.until(ExpectedConditions.visibilityOfElementLocated(PRODUCTS_LINK));
                dismissConsentIfPresent();
                return;
            } catch (TimeoutException failure) {
                if (attempt > 0) {
                    throw failure;
                }
                LOGGER.warning("Home page did not load; retrying once: " + failure.getMessage());
                pauseBeforeRetry();
            }
        }
    }

    public void openProducts() {
        click(PRODUCTS_LINK);
        waitForText("ALL PRODUCTS");
    }

    public void openCart() {
        click(CART_LINK);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("body")));
    }

    public void openLogin() {
        click(LOGIN_LINK);
        waitForText("Login to your account");
    }

    public void openContactUs() {
        click(By.cssSelector("a[href='/contact_us']"));
        waitForText("GET IN TOUCH");
    }

    public void openTestCases() {
        click(By.cssSelector("a[href='/test_cases']"));
        waitForText("Test Cases");
    }

    public void openCategory(String category, String path) {
        click(By.cssSelector("#accordian a[href='#" + category + "']"));
        click(By.cssSelector("#accordian a[href='" + path + "']"));
    }

    public void openProductDetails(int id) {
        click(By.cssSelector("a[href='/product_details/" + id + "']"));
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".product-information")));
        } catch (TimeoutException failure) {
            if (!isTemporarilyUnavailable()) {
                throw failure;
            }
            driver.navigate().refresh();
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".product-information")));
        }
    }

    public void login(String email, String password) {
        type(By.cssSelector("form[action='/login'] input[name='email']"), email);
        type(By.cssSelector("form[action='/login'] input[name='password']"), password);
        click(By.cssSelector("form[action='/login'] button[type='submit']"));
    }

    public String loginError() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("form[action='/login'] p"))).getText();
    }

    public void signup(String name, String email) {
        submitSignup(name, email);
        waitForText("ENTER ACCOUNT INFORMATION");
    }

    public void submitSignup(String name, String email) {
        type(By.cssSelector("form[action='/signup'] input[name='name']"), name);
        type(By.cssSelector("form[action='/signup'] input[name='email']"), email);
        click(By.cssSelector("form[action='/signup'] button[type='submit']"));
    }

    public String signupError() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("form[action='/signup'] p"))).getText();
    }

    public void completeAccount(String name, String password) {
        click(By.id("id_gender1"));
        type(By.id("password"), password);
        select(By.id("days"), "10");
        select(By.id("months"), "5");
        select(By.id("years"), "1990");
        clickIfUnchecked(By.id("newsletter"));
        clickIfUnchecked(By.id("optin"));
        type(By.id("first_name"), name);
        type(By.id("last_name"), "Automation");
        type(By.id("company"), "Test Company");
        type(By.id("address1"), "100 Test Street");
        type(By.id("address2"), "Suite 2");
        select(By.id("country"), "Canada");
        type(By.id("state"), "Ontario");
        type(By.id("city"), "Toronto");
        type(By.id("zipcode"), "M5V 2T6");
        type(By.id("mobile_number"), "4165550100");
        click(By.cssSelector("button[data-qa='create-account']"));
        waitForText("ACCOUNT CREATED!");
        click(By.cssSelector("a[data-qa='continue-button']"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(DELETE_ACCOUNT_LINK));
    }

    public void register(String name, String email, String password) {
        openLogin();
        signup(name, email);
        completeAccount(name, password);
    }

    public void logout() {
        click(By.cssSelector("a[href='/logout']"));
        try {
            waitForText("Login to your account");
        } catch (TimeoutException failure) {
            if (!isTemporarilyUnavailable()) {
                throw failure;
            }
            driver.navigate().refresh();
            waitForText("Login to your account");
        }
    }

    public void deleteAccountIfLoggedIn() {
        List<WebElement> links = driver.findElements(DELETE_ACCOUNT_LINK);
        if (!links.isEmpty() && links.get(0).isDisplayed()) {
            click(links.get(0));
            try {
                waitForText("ACCOUNT DELETED!");
            } catch (TimeoutException clickDidNotNavigate) {
                if (driver.findElements(DELETE_ACCOUNT_LINK).isEmpty()) {
                    throw clickDidNotNavigate;
                }
                driver.get(Config.get("web.baseUrl") + "/delete_account");
                waitForText("ACCOUNT DELETED!");
            }
            click(By.cssSelector("a[data-qa='continue-button']"));
        }
    }

    public void addProductToCart(int id) {
        By addButton = By.cssSelector("a.add-to-cart[data-product-id='" + id + "']");
        click(addButton);
        waitForText("Your product has been added to cart.");
    }

    public void continueShopping() {
        click(By.xpath("//button[normalize-space()='Continue Shopping']"));
    }

    public void viewCartFromModal() {
        click(By.xpath("//a[normalize-space()='View Cart']"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("#cart_info_table")));
    }

    public int cartProductCount() {
        return driver.findElements(PRODUCT_ROWS).size();
    }

    public String cartText() {
        return driver.findElement(By.cssSelector("#cart_info_table")).getText();
    }

    public void removeFirstCartProduct() {
        click(By.cssSelector("#cart_info_table a.cart_quantity_delete"));
        wait.until(ExpectedConditions.numberOfElementsToBeLessThan(PRODUCT_ROWS, 1));
    }

    public void subscribe(String email) {
        type(By.id("susbscribe_email"), email);
        click(By.id("subscribe"));
        waitForText("You have been successfully subscribed!");
    }

    public void searchProducts(String term) {
        type(By.id("search_product"), term);
        click(By.id("submit_search"));
        waitForText("SEARCHED PRODUCTS");
    }

    public int visibleProductCount() {
        return driver.findElements(By.cssSelector(".product-image-wrapper")).size();
    }

    public String productDetailsText() {
        return driver.findElement(By.cssSelector(".product-information")).getText();
    }

    public void fillContactForm(String name, String email, String filePath) {
        type(By.name("name"), name);
        type(By.name("email"), email);
        type(By.name("subject"), "Automation test feedback");
        type(By.name("message"), "Test submission from the web automation suite.");
        driver.findElement(By.name("upload_file")).sendKeys(filePath);
        click(By.cssSelector("form[action='/contact_us'] input[name='submit']"));
    }

    public void acceptAlert() {
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        alert.accept();
    }

    public void setProductQuantity(int quantity) {
        type(By.id("quantity"), Integer.toString(quantity));
        click(By.cssSelector("button.cart"));
        waitForText("Your product has been added to cart.");
    }

    public void proceedToCheckout() {
        click(By.xpath("//a[normalize-space()='Proceed To Checkout']"));
        wait.until(d -> {
            String body = d.findElement(By.tagName("body")).getText();
            return body.contains("Address Details") || body.contains("Register / Login");
        });
    }

    public void registerFromCheckout(String name, String email, String password) {
        click(By.xpath("//a[normalize-space()='Register / Login']"));
        signup(name, email);
        completeAccount(name, password);
    }

    public void fillOrderComment(String comment) {
        type(By.name("message"), comment);
        click(By.xpath("//a[normalize-space()='Place Order']"));
        waitForText("Payment");
    }

    public void payForOrder() {
        type(By.name("name_on_card"), "Automation User");
        type(By.name("card_number"), "4111111111111111");
        type(By.name("cvc"), "123");
        type(By.name("expiry_month"), "12");
        type(By.name("expiry_year"), "2030");
        click(By.cssSelector("button[data-qa='pay-button']"));
        waitForText("ORDER PLACED!");
    }

    public void downloadInvoice() {
        click(By.xpath("//a[normalize-space()='Download Invoice']"));
    }

    public void addReview(String name, String email) {
        type(By.id("name"), name);
        type(By.id("email"), email);
        type(By.id("review"), "A useful product for an automation exercise.");
        click(By.id("button-review"));
        waitForText("Thank you for your review.");
    }

    public void addRecommendedProduct() {
        WebElement recommended = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".recommended_items")));
        scrollIntoView(recommended);
        wait.until(d -> d.findElements(By.cssSelector(".recommended_items a.add-to-cart"))
                .stream().anyMatch(WebElement::isDisplayed));
        WebElement addButton = driver.findElements(By.cssSelector(".recommended_items a.add-to-cart"))
                .stream().filter(WebElement::isDisplayed).findFirst()
                .orElseThrow(() -> new NoSuchElementException("No recommended product is visible"));
        click(addButton);
        waitForText("Your product has been added to cart.");
    }

    public void scrollToBottom() {
        ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, document.body.scrollHeight)");
        waitForText("SUBSCRIPTION");
    }

    public void scrollToTopWithArrow() {
        click(By.id("scrollUp"));
        wait.until(d -> ((Number) ((JavascriptExecutor) d)
                .executeScript("return window.pageYOffset")).longValue() == 0L);
    }

    public void scrollToTopWithoutArrow() {
        ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, 0)");
        wait.until(d -> ((Number) ((JavascriptExecutor) d)
                .executeScript("return window.pageYOffset")).longValue() == 0L);
    }

    public void waitForText(String text) {
        try {
            wait.until(d -> Boolean.TRUE.equals(((JavascriptExecutor) d).executeScript(
                    "return !!document.body && document.body.innerText.includes(arguments[0]);", text)));
        } catch (TimeoutException timeout) {
            String bodyText = String.valueOf(((JavascriptExecutor) driver)
                    .executeScript("return document.body ? document.body.innerText : '';"));
            String excerpt = bodyText.substring(0, Math.min(bodyText.length(), 1000));
            throw new TimeoutException("Timed out waiting for '" + text + "' at " + driver.getCurrentUrl()
                    + ". Current page text: " + excerpt, timeout);
        }
    }

    public void waitForFile(Path directory) {
        wait.until(d -> {
            try (var files = java.nio.file.Files.list(directory)) {
                return files.anyMatch(path -> !path.getFileName().toString().endsWith(".crdownload"));
            } catch (java.io.IOException e) {
                throw new IllegalStateException("Could not inspect the invoice download directory", e);
            }
        });
    }

    private void click(By locator) {
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
        click(element);
    }

    private void click(WebElement element) {
        scrollIntoView(element);
        try {
            element.click();
        } catch (ElementClickInterceptedException adOverlay) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }
    }

    private void type(By locator, String value) {
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        element.clear();
        element.sendKeys(value);
    }

    private void select(By locator, String value) {
        new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(locator))).selectByValue(value);
    }

    private void clickIfUnchecked(By locator) {
        WebElement checkbox = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        if (!checkbox.isSelected()) {
            checkbox.click();
        }
    }

    private void dismissConsentIfPresent() {
        for (WebElement button : driver.findElements(
                By.xpath("//button[normalize-space()='Accept all' or normalize-space()='Consent']"))) {
            if (button.isDisplayed()) {
                button.click();
                return;
            }
        }
    }

    private boolean isTemporarilyUnavailable() {
        String text = String.valueOf(((JavascriptExecutor) driver)
                .executeScript("return document.body ? document.body.innerText : '';"));
        return text.contains("queue full") || text.contains("Error code 520");
    }

    private void pauseBeforeRetry() {
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while retrying the practice website", e);
        }
    }

    private void scrollIntoView(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", element);
    }
}
