package tests;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

public class PerformanceUserTest {

    @Test
    public void performanceUserPurchaseTest() {

        WebDriverManager.chromedriver().setup();
        WebDriver driver = new ChromeDriver();
        driver.manage().window().maximize();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        driver.get("https://www.saucedemo.com/");

        // ---------- LOGIN ----------
        driver.findElement(By.id("user-name"))
                .sendKeys("performance_glitch_user");
        driver.findElement(By.id("password"))
                .sendKeys("secret_sauce");
        driver.findElement(By.id("login-button")).click();

        // ---------- RESET APP STATE ----------
        driver.findElement(By.id("react-burger-menu-btn")).click();
        wait.until(ExpectedConditions.elementToBeClickable(By.id("reset_sidebar_link"))).click();
        driver.findElement(By.id("react-burger-cross-btn")).click();

        // ---------- FILTER Z TO A ----------
        Select filter = new Select(driver.findElement(By.className("product_sort_container")));
        filter.selectByValue("za");

        // ---------- ADD FIRST PRODUCT ----------
        WebElement firstAddButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector(".inventory_item:first-child button"))
        );
        firstAddButton.click();

        // ---------- GO TO CART ----------
        driver.findElement(By.className("shopping_cart_link")).click();

        // ---------- VERIFY PRODUCT NAME ----------
        WebElement productName = driver.findElement(By.className("inventory_item_name"));
        Assert.assertTrue(productName.isDisplayed(), "Product name not visible");

        // ---------- CHECKOUT ----------
        driver.findElement(By.id("checkout")).click();

        driver.findElement(By.id("first-name")).sendKeys("Test");
        driver.findElement(By.id("last-name")).sendKeys("User");
        driver.findElement(By.id("postal-code")).sendKeys("12345");
        driver.findElement(By.id("continue")).click();

        // ---------- VERIFY PRODUCT ON OVERVIEW ----------
        WebElement overviewProduct = driver.findElement(By.className("inventory_item_name"));
        Assert.assertEquals(
                overviewProduct.getText(),
                productName.getText(),
                "Product name mismatch at overview page"
        );

        // ---------- VERIFY TOTAL ----------
        String totalText = driver.findElement(By.className("summary_total_label")).getText();
        Assert.assertTrue(totalText.contains("Total"), "Total price not displayed");

        // ---------- FINISH ----------
        driver.findElement(By.id("finish")).click();

        // ---------- VERIFY SUCCESS ----------
        String successMessage =
                driver.findElement(By.className("complete-header")).getText();

        Assert.assertEquals(
                successMessage,
                "Thank you for your order!"
        );

        // ---------- RESET AGAIN + LOGOUT ----------
        driver.findElement(By.id("react-burger-menu-btn")).click();
        wait.until(ExpectedConditions.elementToBeClickable(By.id("reset_sidebar_link"))).click();
        wait.until(ExpectedConditions.elementToBeClickable(By.id("logout_sidebar_link"))).click();

        driver.quit();
    }
}
