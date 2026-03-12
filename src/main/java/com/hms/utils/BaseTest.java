package com.hms.utils;

import com.hms.config.Config;
import com.hms.pages.LoginPage;
import org.testng.ITestResult;
import org.testng.annotations.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * BaseTest – parent of all test classes.
 * Handles driver lifecycle + common login helper.
 */
public abstract class BaseTest {

    protected final Logger log = LoggerFactory.getLogger(getClass());

    // ── Lifecycle ─────────────────────────────────────────────────
    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DriverManager.initDriver();
        log.info("=== Test started: {} ===", getClass().getSimpleName());
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            ScreenshotListener.captureScreenshot(
                DriverManager.getDriver(),
                result.getName()
            );
            log.error("Test FAILED: {}", result.getName());
        }
        DriverManager.quitDriver();
        log.info("=== Test ended: {} – {} ===",
            result.getName(),
            result.getStatus() == ITestResult.SUCCESS ? "PASSED" : "FAILED");
    }

    // ── Common helpers ────────────────────────────────────────────
    /**
     * Login as receptionist (default for most tests)
     */
    protected LoginPage loginAsReceptionist() {
        LoginPage lp = new LoginPage();
        lp.open();
        lp.loginSuccessfully(Config.RECEPTIONIST_USER, Config.RECEPTIONIST_PASS);
        return lp;
    }

    /**
     * Login as admin
     */
    protected LoginPage loginAsAdmin() {
        LoginPage lp = new LoginPage();
        lp.open();
        lp.loginSuccessfully(Config.ADMIN_USER, Config.ADMIN_PASS);
        return lp;
    }

    /**
     * Login as manager
     */
    protected LoginPage loginAsManager() {
        LoginPage lp = new LoginPage();
        lp.open();
        lp.loginSuccessfully(Config.MANAGER_USER, Config.MANAGER_PASS);
        return lp;
    }
}
