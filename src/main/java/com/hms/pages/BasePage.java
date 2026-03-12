package com.hms.pages;

import com.hms.config.Config;
import com.hms.utils.DriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

/**
 * BasePage – parent of all Page Object classes.
 * Encapsulates WebDriver access, explicit waits, and common UI helpers.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;
    protected final WebDriverWait shortWait;
    protected final Logger log = LoggerFactory.getLogger(getClass());

    protected BasePage() {
        this.driver    = DriverManager.getDriver();
        this.wait      = new WebDriverWait(driver, Duration.ofSeconds(Config.EXPLICIT_WAIT));
        this.shortWait = new WebDriverWait(driver, Duration.ofSeconds(5));
        PageFactory.initElements(driver, this);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(Config.IMPLICIT_WAIT));
    }

    // ── Navigation ─────────────────────────────────────────────────
    public void navigateTo(String path) {
        driver.get(Config.BASE_URL + path);
        log.info("Navigated to: {}{}", Config.BASE_URL, path);
    }

    // ── Wait helpers ───────────────────────────────────────────────
    protected WebElement waitVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected boolean waitForText(By locator, String text) {
        return wait.until(ExpectedConditions.textToBePresentInElementLocated(locator, text));
    }

    protected boolean waitInvisible(By locator) {
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    // ── Interaction ────────────────────────────────────────────────
    protected void click(By locator) {
        waitClickable(locator).click();
        log.debug("Clicked: {}", locator);
    }

    protected void type(By locator, String text) {
        WebElement el = waitClickable(locator);
        el.clear();
        el.sendKeys(text);
        log.debug("Typed '{}' into: {}", text, locator);
    }

    protected void selectByValue(By locator, String value) {
        new Select(waitVisible(locator)).selectByValue(value);
    }

    protected void selectByVisibleText(By locator, String text) {
        new Select(waitVisible(locator)).selectByVisibleText(text);
    }

    protected void selectByIndex(By locator, int index) {
        new Select(waitVisible(locator)).selectByIndex(index);
    }

    // ── Read ───────────────────────────────────────────────────────
    protected String getText(By locator) {
        return waitVisible(locator).getText().trim();
    }

    protected String getValue(By locator) {
        return waitVisible(locator).getAttribute("value");
    }

    protected boolean isVisible(By locator) {
        try {
            return driver.findElement(locator).isDisplayed();
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    protected boolean isEnabled(By locator) {
        try {
            return driver.findElement(locator).isEnabled();
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    protected int countElements(By locator) {
        return driver.findElements(locator).size();
    }

    // ── JavaScript helpers ─────────────────────────────────────────
    protected void jsClick(By locator) {
        WebElement el = driver.findElement(locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
    }

    protected void jsSetValue(By locator, String value) {
        WebElement el = driver.findElement(locator);
        ((JavascriptExecutor) driver).executeScript(
            "arguments[0].value = arguments[1]; " +
            "arguments[0].dispatchEvent(new Event('change', {bubbles:true}));",
            el, value
        );
    }

    protected Object executeJs(String script, Object... args) {
        return ((JavascriptExecutor) driver).executeScript(script, args);
    }

    // ── Toast / Alert ─────────────────────────────────────────────
    public String getToastText() {
        By toast = By.cssSelector("#toast-container .toast");
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(toast)).getText().trim();
        } catch (TimeoutException e) {
            return "";
        }
    }

    public boolean isToastSuccess() {
        try {
            shortWait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("#toast-container .toast-success")));
            return true;
        } catch (TimeoutException e) { return false; }
    }

    public boolean isToastError() {
        try {
            shortWait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("#toast-container .toast-error")));
            return true;
        } catch (TimeoutException e) { return false; }
    }

    // ── Dialog (native browser alert) ─────────────────────────────
    protected void acceptAlert() {
        try {
            wait.until(ExpectedConditions.alertIsPresent()).accept();
        } catch (TimeoutException ignored) {}
    }

    protected void dismissAlert() {
        try {
            wait.until(ExpectedConditions.alertIsPresent()).dismiss();
        } catch (TimeoutException ignored) {}
    }

    // ── Modal ─────────────────────────────────────────────────────
    protected void waitModalOpen(String modalId) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.cssSelector("#" + modalId + ".open")));
    }

    protected void waitModalClosed(String modalId) {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(
            By.cssSelector("#" + modalId + ".open")));
    }

    // ── Pause (use sparingly) ─────────────────────────────────────
    protected void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
