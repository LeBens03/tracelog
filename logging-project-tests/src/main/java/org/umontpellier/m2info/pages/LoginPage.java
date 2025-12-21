package org.umontpellier.m2info.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private final By userIdInput = By.cssSelector("input[placeholder='Enter your user ID']");
    private final By loginButton = By.xpath("//button[text()='Login']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void enterUserId(String userId) {
        driver.findElement(userIdInput).clear();
        driver.findElement(userIdInput).sendKeys(userId);
    }

    public void clickLogin() {
        driver.findElement(loginButton).click();
    }

    public void loginAs(String userId) {
        enterUserId(userId);
        clickLogin();
        waitForPresence(By.cssSelector("[data-testid='btn-filter']"));
    }
}

