package lab;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Segment 1 demo: "Can you beat a robot?"
 * The robot tries 10 logins (including the 3 the students tried by hand)
 * and checks that each one gives the expected result.
 *
 * Run it with:  mvn test -Dtest=RaceTheRobotTest
 */
class RaceTheRobotTest {

    static final String LOGIN_PAGE = "https://practicetestautomation.com/practice-test-login/";
    static final String SUCCESS = "Logged in";
    static final String BAD_PASSWORD = "Your password is invalid!";
    static final String BAD_USERNAME = "Your username is invalid!";

    // username, password, what we expect to happen
    static final String[][] LOGINS = {
        {"student", "Password123", SUCCESS},       // student try #1
        {"student", "password123", BAD_PASSWORD},  // student try #2
        {"admin",   "Password123", BAD_USERNAME},  // student try #3
        {"student", "Password12",  BAD_PASSWORD},
        {"teacher", "Password123", BAD_USERNAME},
        {"student", "PASSWORD123", BAD_PASSWORD},
        {"guest",   "guest",       BAD_USERNAME},
        {"student", "123456",      BAD_PASSWORD},
        {"student", "Password123", SUCCESS},
        {"student", "Password123", SUCCESS},
    };

    @Test
    void robotTriesTenLogins() {
        ChromeOptions options = new ChromeOptions();
        if ("true".equals(System.getenv("HEADLESS"))) {
            options.addArguments("--headless", "--no-sandbox", "--disable-dev-shm-usage");
        }
        WebDriver driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        int asExpected = 0;
        long start = System.currentTimeMillis();
        try {
            for (int i = 0; i < LOGINS.length; i++) {
                String user = LOGINS[i][0];
                String pass = LOGINS[i][1];
                String expected = LOGINS[i][2];

                String actual = tryLogin(driver, wait, user, pass);
                boolean ok = actual.equals(expected);
                if (ok) {
                    asExpected++;
                }
                System.out.printf("Login %2d: %-8s / %-12s -> %-26s %s%n",
                        i + 1, user, pass, actual, ok ? "PASS" : "FAIL (expected: " + expected + ")");
            }
        } finally {
            driver.quit();
        }

        double seconds = (System.currentTimeMillis() - start) / 1000.0;
        System.out.println("------------------------------------------------------------------");
        System.out.printf("ROBOT: %d logins checked in %.1f seconds. %d of %d as expected.%n",
                LOGINS.length, seconds, asExpected, LOGINS.length);
        System.out.println("------------------------------------------------------------------");

        assertEquals(LOGINS.length, asExpected, "Some logins did not behave as expected");
    }

    /** One login attempt: FIND the fields, ACT on them, CHECK what happened. */
    private String tryLogin(WebDriver driver, WebDriverWait wait, String user, String pass) {
        driver.get(LOGIN_PAGE);

        driver.findElement(By.id("username")).sendKeys(user);   // Find + Act
        driver.findElement(By.id("password")).sendKeys(pass);   // Find + Act
        driver.findElement(By.id("submit")).click();            // Find + Act

        // Check: wait until we either reach the success page or see an error message
        wait.until(ExpectedConditions.or(
                ExpectedConditions.urlContains("logged-in-successfully"),
                ExpectedConditions.visibilityOfElementLocated(By.id("error"))));

        if (driver.getCurrentUrl().contains("logged-in-successfully")) {
            return SUCCESS;
        }
        return driver.findElement(By.id("error")).getText();
    }
}
