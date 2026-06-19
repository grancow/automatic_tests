package com.gitlab.rmarzec.task;

import com.gitlab.rmarzec.framework.utils.DriverFactory;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import org.testng.annotations.Test;
import java.time.Duration;
import java.util.List;

public class Task2Test {

    private static final Logger logger =
            LoggerFactory.getLogger(Task2Test.class);

    @Test
    public void Task2Test() {
        DriverFactory driverFactory = new DriverFactory();
        WebDriver driver = driverFactory.initDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        try {
            logger.info("Start testu Task2Test - wikipedia");
            logger.info("1. Otwarcie pl.wikipedia.org/wiki/Wiki");
            driver.get("https://pl.wikipedia.org/wiki/Wiki");

            logger.info("2. Kliknięcie przycisku wyboru języka");
            WebElement languageToggle = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("p-lang-btn-checkbox")));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", languageToggle);

            logger.info("3. Pobranie listy wszystkich dostępnych językówa");
            List<WebElement> languages = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(
                    By.cssSelector(".interlanguage-link-target")));

            logger.info("4. Wypisanie nazw języków. Dla języka \"English\" dodatkowo wyświetlamy URL");
            boolean englishFound = false;
            for (WebElement language : languages) {
                String langName = language.getAttribute("textContent").trim();

                if ("English".equals(langName)) {
                    englishFound = true;
                    String langUrl = language.getAttribute("href");

                    Assert.assertTrue(
                            langUrl.contains("en.wikipedia.org"),
                            "Niepoprawny URL dla English"
                    );
                    logger.info("Language: {} URL: {}", langName, langUrl);
                } else {
                    logger.info("Language: {}", langName);
                }
            }

            Assert.assertTrue(englishFound, "Nie znaleziono języka English");

        } finally {
            driverFactory.quitDriver();
        }
    }
}
