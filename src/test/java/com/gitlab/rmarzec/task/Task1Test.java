package com.gitlab.rmarzec.task;

import com.gitlab.rmarzec.framework.utils.DriverFactory;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.Test;

import java.util.List;


public class Task1Test {

    private static final Logger logger =
            LoggerFactory.getLogger(Task1Test.class);


    @Test
    public void Task1Test(){
        DriverFactory driverFactory = new DriverFactory();
        WebDriver webDriver = driverFactory.initDriver();
        try {
            logger.info("Start testu Task1Test");
            logger.info("1. Otwarcie onet.pl");
            webDriver.get("https://www.onet.pl/");
        } finally {
            driverFactory.quitDriver();
        }
    }
}
