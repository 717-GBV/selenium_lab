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

public class MailRuTest {

    private WebDriver driver;

    @Before
    public void setUp() {
        ChromeDriverService service = new ChromeDriverService.Builder()
                .usingDriverExecutable(new File("bin/chromedriver.exe"))
                .build();
        driver = new ChromeDriver(service);
        driver.manage().timeouts().implicitlyWait(10, TimeUnit.SECONDS);
    }

    @Test
    public void testMailRuLogin() throws InterruptedException {
        driver.get("https://mail.ru/");
        Thread.sleep(2000);

        WebElement enterButton = driver
                .findElement(By.cssSelector("#mailbox > div.logged-out-one-click.kdffblb__hokvkl > a"));
        enterButton.click();
        Thread.sleep(2000);

        WebElement iframe = driver.findElement(By.cssSelector(
                "body > div.ag_js-popup-frame.ag-popup__frame.ag-popup__frame_show.ag-popup__frame_onoverlay > div > iframe"));
        driver.switchTo().frame(iframe);
        Thread.sleep(1000);

        WebElement emailField = driver.findElement(By.cssSelector("#email"));
        emailField.clear();
        Thread.sleep(500);
        emailField.sendKeys("professionaltester");
        Thread.sleep(1000);

        WebElement loginButtonInIframe = driver.findElement(By.cssSelector(
                "#root > div > div > div > div > div > div > div > div > div > div > div > div.vkuiFlex__host.vkuiFlex__wrap.vkuiFlex__directionColumn.vkuiFlex__alignCenter.vkuiFlex__justifyCenter.vkuiRootComponent__host > form > div.vkuiButtonGroup__host.vkuiButtonGroup__modeVertical.vkuiButtonGroup__gapM.vkuiButtonGroup__stretched.vkuiButtonGroup__alignLeft.vkuiRootComponent__host > div > button > span > span > span"));
        loginButtonInIframe.click();
        Thread.sleep(2000);

        driver.switchTo().defaultContent();
        Thread.sleep(3000);

        WebElement otherWayButton = null;
        int attempts = 10;
        int attempt = 0;
        while (attempt < attempts) {
            try {
                otherWayButton = driver
                        .findElement(By.xpath("//button[.//text()[contains(., 'Войти другим способом')]]"));
                break;
            } catch (Exception e) {
                attempt++;
                Thread.sleep(2000);
            }
        }
        if (otherWayButton != null) {
            otherWayButton.click();
            Thread.sleep(2000);
        } else {
            throw new RuntimeException(
                    "Не удалось найти кнопку 'Войти другим способом' после " + attempts + " попыток");
        }

        WebElement skipButton = null;
        attempt = 0;
        while (attempt < attempts) {
            try {
                skipButton = driver.findElement(By.xpath("//button[.//text()[contains(., 'Пропустить')]]"));
                break;
            } catch (Exception e) {
                attempt++;
                Thread.sleep(2000);
            }
        }
        if (skipButton != null) {
            skipButton.click();
            Thread.sleep(3000);
        } else {
            throw new RuntimeException("Не удалось найти кнопку 'Пропустить' после " + attempts + " попыток");
        }

        driver.switchTo().defaultContent();
        Thread.sleep(3000);

        WebElement passwordField = null;
        attempt = 0;
        while (attempt < attempts) {
            try {
                passwordField = driver.findElement(By.cssSelector("#pass"));
                if (passwordField.isDisplayed() && passwordField.isEnabled()) {
                    break;
                }
            } catch (Exception e) {
            }
            attempt++;
            Thread.sleep(2000);
        }
        if (passwordField == null) {
            throw new RuntimeException("Не удалось найти поле пароля после " + attempts + " попыток");
        }

        attempt = 0;
        boolean cleared = false;
        while (attempt < attempts && !cleared) {
            try {
                passwordField.clear();
                cleared = true;
            } catch (Exception e) {
                try {
                    JavascriptExecutor js = (JavascriptExecutor) driver;
                    js.executeScript("arguments[0].value = '';", passwordField);
                    cleared = true;
                } catch (Exception e2) {
                    attempt++;
                    Thread.sleep(1000);
                    passwordField = driver.findElement(By.cssSelector("#password"));
                }
            }
        }
        Thread.sleep(500);

        passwordField.sendKeys("toptester123");
        Thread.sleep(1000);

        WebElement finalLoginButton = null;
        attempt = 0;
        while (attempt < attempts) {
            try {
                finalLoginButton = driver.findElement(By.xpath("//button[.//text()[contains(., 'Войти')]]"));
                break;
            } catch (Exception e) {
                attempt++;
                Thread.sleep(2000);
            }
        }
        if (finalLoginButton != null) {
            finalLoginButton.click();
            Thread.sleep(3000);
        } else {
            throw new RuntimeException("Не удалось найти кнопку 'Войти' после " + attempts + " попыток");
        }

        // Проверка на сообщение об ошибке - неверный пароль
        attempt = 0;
        while (attempt < 5) {
            try {
                WebElement errorMessage = driver.findElement(By.cssSelector("span[data-test-id='error-message']"));
                if (errorMessage.isDisplayed()) {
                    String errorText = errorMessage.getText();
                    if (errorText != null && (errorText.toLowerCase().contains("неверный пароль")
                            || errorText.toLowerCase().contains("неверный")
                            || errorText.toLowerCase().contains("неправильный"))) {
                        Assert.fail("Учетные данные не верны: " + errorText);
                    }
                }
            } catch (Exception e) {
            }
            attempt++;
            Thread.sleep(1000);
        }

        // Проверка на страницу восстановления доступа (аккаунт заблокирован)
        String currentUrl = driver.getCurrentUrl();
        if (currentUrl != null && currentUrl.contains("recovery")) {
            Assert.fail("Аккаунт заблокирован");
        }

        attempt = 0;
        while (attempt < 3) {
            try {
                WebElement startEnterButton = driver
                        .findElement(By.cssSelector("#mailbox > div.logged-out-one-click.kdffblb__hokvkl > a"));
                if (startEnterButton.isDisplayed()) {
                    Assert.fail("Не удачный вход");
                }
            } catch (Exception e) {
                // Кнопка не найдена, значит не на стартовой странице
                break;
            }
            attempt++;
            Thread.sleep(1000);
        }

        driver.get("https://mail.ru/");
        Thread.sleep(2000);

        WebElement emailLink = driver.findElement(By.className("ph-project__user-name"));
        emailLink.click();
        Thread.sleep(2000);

        WebElement userName = driver.findElement(By.className("ph-name"));
        String actualName = userName.getText();
        String expectedName = "Тестовый Тестич";
        Assert.assertEquals("Имя владельца почты не совпадает", expectedName, actualName);
        Thread.sleep(1000);

        WebElement logoutButton = driver.findElement(By.xpath("//a[contains(text(), 'Выйти')]"));
        logoutButton.click();
        Thread.sleep(3000);

        // Проверка наличия кнопки "Создать почту" после выхода
        WebElement createMailButton = driver
                .findElement(By.xpath("//a[contains(@class, 'resplash-btn') and contains(text(), 'Создать почту')]"));
        boolean isDisplayed = createMailButton.isDisplayed();
        Assert.assertTrue("Кнопка 'Создать почту' не отображается", isDisplayed);
        Thread.sleep(2000);
    }

    @After
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
