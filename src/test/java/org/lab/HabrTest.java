package org.lab;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;

import java.io.File;
import java.util.concurrent.TimeUnit;

public class HabrTest {

    private WebDriver driver;

    @Before
    public void setUp() {
        ChromeDriverService service = new ChromeDriverService.Builder()
                .usingDriverExecutable(new File("bin/chromedriver.exe"))
                .build();
        driver = new ChromeDriver(service);
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(10, TimeUnit.SECONDS);
    }

    @Test
    public void testHabrSearch() throws InterruptedException {
        JavascriptExecutor js = (JavascriptExecutor) driver;

        driver.get("https://habr.com/ru/all/");
        Thread.sleep(2000);

        WebElement searchIcon = driver.findElement(By.cssSelector(
                ".tm-svg-img.tm-header-user-menu__icon.tm-header-user-menu__icon_search"));
        searchIcon.click();
        Thread.sleep(2000);

        WebElement searchInput = null;
        int searchAttempts = 10;
        int searchAttempt = 0;
        while (searchAttempt < searchAttempts) {
            try {
                searchInput = driver.findElement(By.cssSelector(
                        "input[type='search'], input[name='q'], input[placeholder*='Поиск'], input.tm-search__input"));
                if (searchInput.isDisplayed()) {
                    break;
                }
            } catch (Exception e) {
            }
            searchAttempt++;
            Thread.sleep(1000);
        }

        if (searchInput == null) {
            throw new RuntimeException("Не удалось найти поле поиска после " + searchAttempts + " попыток");
        }

        searchInput.clear();
        Thread.sleep(500);
        searchInput.sendKeys("Selenium WebDriver");
        Thread.sleep(1000);

        try {
            WebElement searchButton = driver
                    .findElement(By.cssSelector("button[type='submit'], button[aria-label*='Поиск']"));
            searchButton.click();
        } catch (Exception e) {
            searchInput.submit();
        }
        Thread.sleep(3000);

        // Поиск статьи
        WebElement articleLink = null;
        int attempts = 10;
        int attempt = 0;

        while (attempt < attempts) {
            try {
                js.executeScript("window.scrollTo(0, document.body.scrollHeight);");
                Thread.sleep(1000);

                articleLink = driver.findElement(By.linkText("Что такое Selenium?"));
                if (articleLink.isDisplayed()) {
                    js.executeScript("arguments[0].scrollIntoView(true);", articleLink);
                    Thread.sleep(1000);
                    break;
                }
            } catch (Exception e) {
                js.executeScript("window.scrollBy(0, 500);");
                Thread.sleep(1000);
            }
            attempt++;
        }

        if (articleLink == null) {
            throw new RuntimeException("Не удалось найти статью 'Что такое Selenium?' после " + attempts + " попыток");
        }

        // Клик по статье
        articleLink.click();
        Thread.sleep(3000);

        // Проверка даты создания
        WebElement dateElement = null;
        attempt = 0;
        while (attempt < attempts) {
            try {
                dateElement = driver.findElement(By.xpath(
                        "//time[contains(@datetime, '2012-09-28')] | " +
                                "//span[contains(text(), '28 сен 2012')] | " +
                                "//*[contains(text(), '28 сен 2012 в 17:14')]"));
                if (dateElement.isDisplayed()) {
                    String dateText = dateElement.getText();
                    if (dateText.contains("28 сен 2012") && dateText.contains("17:14")) {
                        break;
                    }
                }
            } catch (Exception e) {
            }
            attempt++;
            Thread.sleep(1000);
        }

        if (dateElement == null) {
            throw new RuntimeException("Не удалось найти дату создания статьи '28 сен 2012 в 17:14'");
        }

        String actualDate = dateElement.getText();
        Assert.assertTrue("Дата создания не совпадает. Ожидалось: '28 сен 2012 в 17:14', получено: " + actualDate,
                actualDate.contains("28 сен 2012") && actualDate.contains("17:14"));

        WebElement publicationsSection = null;
        int sectionAttempts = 10;
        int sectionAttempt = 0;
        while (sectionAttempt < sectionAttempts) {
            try {
                publicationsSection = driver.findElement(By.cssSelector(
                        "h2.tm-block__title.tm-block__title_variant-large"));
                if (publicationsSection.isDisplayed()) {

                    js.executeScript("arguments[0].scrollIntoView(true);", publicationsSection);
                    Thread.sleep(2000);
                    break;
                }
            } catch (Exception e) {
                js.executeScript("window.scrollBy(0, 500);");
                Thread.sleep(1000);
            }
            sectionAttempt++;
        }

        if (publicationsSection == null) {
            throw new RuntimeException(
                    "Не удалось найти раздел с классом tm-block__title после " + sectionAttempts + " попыток");
        }

        String sectionText = publicationsSection.getText();
        Assert.assertTrue("Слово 'Публикации' не найдено в разделе. Текст раздела: " + sectionText,
                sectionText.contains("Публикации"));
    }

    @After
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
