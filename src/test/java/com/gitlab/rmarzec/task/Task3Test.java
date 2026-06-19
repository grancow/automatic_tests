package com.gitlab.rmarzec.task;

import com.gitlab.rmarzec.framework.utils.DriverFactory;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import org.testng.annotations.Test;
import java.time.Duration;
import java.util.Set;

public class Task3Test {

    private static final Logger logger =
            LoggerFactory.getLogger(Task3Test.class);

    @Test
    public void Task3Test() {
        DriverFactory driverFactory = new DriverFactory();
        WebDriver driver = driverFactory.initDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        JavascriptExecutor js = (JavascriptExecutor) driver;

        try {
            logger.info("Start testu Task4Test - YouTube Shorts + Live search");
            logger.info("1. Otwarcie google.com");
            driver.get("https://www.google.com/");

            logger.info("2. Akceptacja ciasteczek");
            try {
                WebElement acceptAll = wait.until(ExpectedConditions.elementToBeClickable(By.id("L2AGLb")));
                acceptAll.click();
            } catch (Exception e) {}

            logger.info("3. Wpisanie w polu wyszukiwania HTML select tag - W3Schools");
            WebElement searchBox = driver.findElement(By.name("q"));
            searchBox.sendKeys("HTML select tag - W3Schools");

            logger.info("4. Kliknięcie „Szczęśliwy traf”");
            WebElement luckyButton = wait.until(ExpectedConditions.presenceOfElementLocated(By.name("btnI")));
            js.executeScript("arguments[0].click();", luckyButton);

            logger.info("5. Zweryfikowanie czy trafiliśmy na stronę https://www.w3schools.com/tags/tag_select.asp");
            String expectedUrl = "https://www.w3schools.com/tags/tag_select.asp";
            wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("google.com")));
            
            String currentUrl = driver.getCurrentUrl();
            Assert.assertTrue(
                    currentUrl.contains("tag_select.asp"),
                    "Nie otwarto strony W3Schools"
            );

            logger.info("6. Akceptacja ciasteczek na W3Schools");
            try {
                WebElement w3Accept = wait.until(ExpectedConditions.elementToBeClickable(By.id("accept-choices")));
                w3Accept.click();
            } catch (Exception e) {}

            logger.info("7. Uruchomienie pierwszego przykładu przyciskiem Try it Yourself");
            WebElement tryItButton = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//a[contains(@class, 'w3-btn') and contains(text(), 'Try it Yourself')]")));
            js.executeScript("arguments[0].scrollIntoView(true);", tryItButton);
            String mainWindow = driver.getWindowHandle();
            js.executeScript("arguments[0].click();", tryItButton);

            wait.until(ExpectedConditions.numberOfWindowsToBe(2));
            Set<String> allWindows = driver.getWindowHandles();
            for (String window : allWindows) {
                if (!window.equals(mainWindow)) {
                    driver.switchTo().window(window);
                    break;
                }
            }

            logger.info("8. Pobranie WebElement zawierającego treść nagłówka (The select element)");
            wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(By.id("iframeResult")));
            WebElement header = wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("h1")));

            logger.info("9.Wypisanie nagłówków w konsoli");
            logger.info("Nagłówek: {}", header.getAttribute("textContent").trim());

            logger.info("10. Wybranie z rozwijanej listy „Opel”");
            WebElement selectElement = driver.findElement(By.id("cars"));
            js.executeScript("arguments[0].value = 'opel'; arguments[0].dispatchEvent(new Event('change'));", selectElement);

            logger.info("11. Pobranie wybranego elementu do WebElement i wypisanie tekstu oraz wartość „value”");
            Select select = new Select(selectElement);
            WebElement selectedOption = select.getFirstSelectedOption();
            logger.info("Wybrany tekst: {}", selectedOption.getAttribute("textContent").trim());
            logger.info("Wybrana wartość: {}", selectedOption.getAttribute("value"));

        } finally {
            driverFactory.quitDriver();
        }
    }
}
