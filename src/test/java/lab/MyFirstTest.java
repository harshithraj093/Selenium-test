package lab;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

class MyFirstTest {

    static final String LOGIN_PAGE = "https://practicetestautomation.com/practice-test-login/";

    @Test
    void successfulLogin() {
        WebDriver driver = new ChromeDriver();
        driver.manage().window().maximize();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        try {
            // FIND + ACT: open the page
            driver.get(LOGIN_PAGE);

            // FIND + ACT: type the username
            // TODO: driver.findElement( ??? ).sendKeys( ??? );

            // FIND + ACT: type the password
            // TODO: driver.findElement( ??? ).sendKeys( ??? );

            // FIND + ACT: click Submit
            // TODO: driver.findElement( ??? ).click();

            // CHECK: wait for the success page, then assert we got there
            wait.until(ExpectedConditions.urlContains("logged-in-successfully"));
            assertTrue(driver.getCurrentUrl().contains("logged-in-successfully"));
        } finally {
            driver.quit();
        }
    }
}
