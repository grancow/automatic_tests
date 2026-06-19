package com.gitlab.rmarzec.framework.utils;

import org.openqa.selenium.WebDriver;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.GeckoDriverService;

public class DriverFactory {

   private static WebDriver driver;

   public WebDriver initDriver() {
        WebDriverManager.firefoxdriver().setup();
        GeckoDriverService service = new GeckoDriverService.Builder()
                .withAllowHosts("localhost 127.0.0.1")
                .build();

        driver = new FirefoxDriver(service);
        return driver;
   }

   public WebDriver getDriver() {
       return driver;
   }

   public void quitDriver() {
       if (driver != null) {
           driver.quit();
           driver = null;
       }
   }
}
