package com.gitlab.rmarzec.task;

import com.gitlab.rmarzec.framework.utils.DriverFactory;
import com.gitlab.rmarzec.model.YTTile;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class Task4Test {

    private static final Logger logger =
            LoggerFactory.getLogger(Task4Test.class);

    @Test
    public void Task4Test() {
        DriverFactory driverFactory = new DriverFactory();
        WebDriver driver = driverFactory.initDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        JavascriptExecutor js = (JavascriptExecutor) driver;

        try {
            logger.info("Start testu Task4Test - YouTube Shorts + Live search");
            logger.info("1. Otwarcie YouTube");
            driver.get("https://www.youtube.com/");

            try {
                logger.info("2. Akceptacja ciasteczka");
                WebElement acceptButton = wait.until(ExpectedConditions.presenceOfElementLocated(
                        By.xpath("//span[contains(text(), 'Zaakceptuj') or contains(text(), 'Accept')]/ancestor::button | //button[@aria-label[contains(., 'Accept') or contains(., 'Zaakceptuj')]]")));
                js.executeScript("arguments[0].click();", acceptButton);
            } catch (Exception e) {}

            logger.info("3. Przejście do Shorts");
            WebElement shortsLink = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//a[contains(@href, '/shorts')]")));
            js.executeScript("arguments[0].click();", shortsLink);

            WebElement channelNameShorts = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.cssSelector("ytd-reel-video-renderer ytd-channel-name a, ytd-reel-video-renderer #channel-name a, ytd-reel-video-renderer a[href*='/@']")));

            logger.info("4. Nazwa kanału w Shorts: {}", channelNameShorts.getAttribute("textContent").trim());

            logger.info("5. Powrót na stronę główną");
            WebElement logo = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("logo-icon")));
            js.executeScript("arguments[0].click();", logo);

            logger.info("6. Wyszukiwanie: Live");
            WebElement searchBox = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("search_query")));
            searchBox.clear();
            searchBox.sendKeys("Live");
            searchBox.sendKeys(Keys.ENTER);

            List<YTTile> ytTileList = new ArrayList<>();
            wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("ytd-video-renderer")));

            while (driver.findElements(By.cssSelector("ytd-video-renderer")).size() < 12) {
                js.executeScript("window.scrollBy(0, 1500)");

                wait.until(ExpectedConditions.presenceOfElementLocated(
                        By.cssSelector("ytd-video-renderer")
                ));
            }

            List<WebElement> videoElements = driver.findElements(By.cssSelector("ytd-video-renderer"));

            logger.info("Zbieranie pierwszych 12 filmów (bez Shorts)");
            int count = 0;
            for (WebElement video : videoElements) {
                if (count >= 12) break;
                try {
                    if (!video.findElements(By.xpath("./ancestor::ytd-reel-shelf-renderer")).isEmpty()) {
                        continue;
                    }
                    if (video.getAttribute("outerHTML").contains("/shorts/")) {
                        continue;
                    }
                    YTTile tile = new YTTile();
                    WebElement titleElement = video.findElement(By.id("video-title"));
                    String title = titleElement.getText().trim();
                    if (title.isEmpty()) title = titleElement.getAttribute("title");
                    tile.setTitle(title);

                    String channelName = "UNKNOWN";

                    List<WebElement> channels = video.findElements(
                            By.cssSelector("#channel-info a, ytd-channel-name a")
                    );

                    if (!channels.isEmpty()) {
                        WebElement channel = channels.get(0);
                        channelName = channel.getAttribute("textContent").trim();
                    }

                    tile.setChannel(channelName);

                    String length = "live";
                    boolean isLive = !video.findElements(
                            By.cssSelector("badge-shape[aria-label='LIVE']")
                    ).isEmpty();

                    if (!isLive) {
                        try {
                            length = video.findElement(
                                    By.cssSelector(".ytBadgeShapeText")
                            ).getAttribute("textContent").trim();
                        } catch (Exception e) {
                            length = "brak znacznika czasu";
                        }
                    }

                    tile.setLength(length);
                    ytTileList.add(tile);
                    count++;

                } catch (Exception ignored) {}
            }

            logger.info("8. Filmy niebędące transmisjami na żywo (z listy {} elementów)", ytTileList.size());
            for (YTTile tile : ytTileList) {
                String len = tile.getLength().toLowerCase();
                if (!"live".equalsIgnoreCase(tile.getLength())) {
                    logger.info("Tytuł: {} | Czas trwania: {}",
                            tile.getTitle(),
                            tile.getLength());
                }
            }

        } finally {
            driverFactory.quitDriver();
        }
    }
}
