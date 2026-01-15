package tests;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

public class StandardUserTest {

    @Test
    public void standardUserPurchaseTest() throws InterruptedException {

        WebDriverManager.chromedriver().setup();
        WebDriver driver = new ChromeDriver();
        driver.manage().window().maximize();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        driver.get("https://www.saucedemo.com/");

        // Login
        driver.findElement(By.id("user-name")).sendKeys("standard_user");
        driver.findElement(By.id("password")).sendKeys("secret_sauce");
        driver.findElement(By.id("login-button")).click();

        // Ensure inventory page
        wait.until(ExpectedConditions.urlContains("inventory.html"));

        // RESET APP STATE (CRITICAL)
        driver.findElement(By.id("react-burger-menu-btn")).click();
        Thread.sleep(500);
        driver.findElement(By.id("reset_sidebar_link")).click();
        driver.findElement(By.id("react-burger-cross-btn")).click();

        // Add any 3 items
        List<WebElement> addButtons =
                wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(
                        By.xpath("//button[contains(text(),'Add to cart')]"), 2));

        addButtons.get(0).click();
        addButtons.get(1).click();
        addButtons.get(2).click();

        // Verify cart count
        String cartCount = driver.findElement(By.className("shopping_cart_badge")).getText();
        Assert.assertEquals(cartCount, "3");

        // Go to cart
        driver.findElement(By.className("shopping_cart_link")).click();

        // Verify 3 items in cart
        List<WebElement> cartItems =
                driver.findElements(By.className("cart_item"));
        Assert.assertEquals(cartItems.size(), 3);

        // Checkout
        driver.findElement(By.id("checkout")).click();

        driver.findElement(By.id("first-name")).sendKeys("Test");
        driver.findElement(By.id("last-name")).sendKeys("User");
        driver.findElement(By.id("postal-code")).sendKeys("1234");
        driver.findElement(By.id("continue")).click();

        // Finish
        driver.findElement(By.id("finish")).click();

        // Verify success message
        String success =
                driver.findElement(By.className("complete-header")).getText();
        Assert.assertEquals(success, "Thank you for your order!");

        // Reset & logout
        driver.findElement(By.id("react-burger-menu-btn")).click();
        Thread.sleep(500);
        driver.findElement(By.id("reset_sidebar_link")).click();
        driver.findElement(By.id("logout_sidebar_link")).click();

        driver.quit();
    }
}
