package com.hms.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * LoginPage POM
 * Covers: TC_AUTH_001 ~ TC_AUTH_005
 */
public class LoginPage extends BasePage {

    // ── Locators ──────────────────────────────────────────────────
    private static final By USERNAME_INPUT  = By.cssSelector("[data-testid='username-input']");
    private static final By PASSWORD_INPUT  = By.cssSelector("[data-testid='password-input']");
    private static final By LOGIN_BTN       = By.cssSelector("[data-testid='login-btn']");
    private static final By ERR_LOGIN       = By.id("err-login");
    private static final By ERR_USERNAME    = By.id("err-username");
    private static final By ERR_PASSWORD    = By.id("err-password");
    private static final By NAV_USERNAME    = By.id("nav-username");
    private static final By AVATAR_BTN      = By.id("avatar-btn");
    private static final By PAGE_LOGIN      = By.cssSelector("#page-login.active");
    private static final By PAGE_DASHBOARD = By.cssSelector("#page-dashboard.active");
    private static final By ADMIN_ONLY_BTN  = By.cssSelector(".nav-btn.admin-only");

    // ── Navigation ────────────────────────────────────────────────
    public LoginPage open() {
        navigateTo("/http://localhost:3000/");
        wait.until(ExpectedConditions.visibilityOfElementLocated(USERNAME_INPUT));
        log.info("LoginPage opened");
        return this;
    }

    // ── Actions ───────────────────────────────────────────────────
    public LoginPage enterUsername(String username) {
        type(USERNAME_INPUT, username);
        return this;
    }

    public LoginPage enterPassword(String password) {
        type(PASSWORD_INPUT, password);
        return this;
    }

    public LoginPage clickLogin() {
        click(LOGIN_BTN);
        return this;
    }

    public LoginPage loginWith(String username, String password) {
        return enterUsername(username)
               .enterPassword(password)
               .clickLogin();
    }

    /**
     * Login and wait for dashboard to confirm success.
     */
    public void loginSuccessfully(String username, String password) {
               loginWith(username, password);
              wait.until(ExpectedConditions.visibilityOfElementLocated(PAGE_DASHBOARD));
               log.info("Logged in successfully as: {}", username);
    }

    public void logout() {
        click(AVATAR_BTN);
        acceptAlert();
        wait.until(ExpectedConditions.visibilityOfElementLocated(PAGE_LOGIN));
        log.info("Logged out");
    }

    public void attemptLoginMultipleTimes(String username, String wrongPass, int times) {
        for (int i = 0; i < times; i++) {
            type(USERNAME_INPUT, username);
            type(PASSWORD_INPUT, wrongPass + i);
            click(LOGIN_BTN);
            sleep(200);
            log.info("Login attempt {} with wrong password", i + 1);
        }
    }

    // ── Assertions helpers ────────────────────────────────────────
    public boolean isDashboardVisible() {
        return isVisible(PAGE_DASHBOARD);
    }

    public boolean isLoginPageVisible() {
        return isVisible(PAGE_LOGIN);
    }

    public String getLoginErrorText() {
        return getText(ERR_LOGIN);
    }

    public boolean isLoginErrorVisible() {
        return isVisible(ERR_LOGIN);
    }

    public boolean isLoginButtonDisabled() {
        return !isEnabled(LOGIN_BTN);
    }

    public String getNavUsername() {
        return getText(NAV_USERNAME);
    }

    public boolean isAdminNavVisible() {
        return isVisible(ADMIN_ONLY_BTN);
    }
}
