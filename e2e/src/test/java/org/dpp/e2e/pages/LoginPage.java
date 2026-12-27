package org.dpp.e2e.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class LoginPage {
    private final WebDriver driver;

    public LoginPage(WebDriver driver) {
        this.driver = driver;
    }

    public void open() {
        driver.get("http://localhost:5173/login");
    }

    public void enterCredentials(String username, String password) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("input[autocomplete='username']")))
                .sendKeys(username);
        driver.findElement(By.cssSelector("input[autocomplete='current-password']")).sendKeys(password);
    }

    public void login(String username, String password) {
        enterCredentials(username, password);
        driver.findElement(By.cssSelector("button[type='submit']")).click();
    }

    public String getErrorMessage() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("h1 + p"))).getText();
    }

    public String getPasswordFieldType() {
        return driver.findElement(By.cssSelector("input[autocomplete='current-password']")).getAttribute("type");
    }

}
