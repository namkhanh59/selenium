package com.hms.config;

/**
 * Centralized configuration constants for the HMS test suite.
 * Values can be overridden via system properties (e.g. -Dbase.url=http://...)
 */
public final class Config {

    private Config() {}

    // ── URLs ──────────────────────────────────────────────────────────
    public static final String BASE_URL =
            System.getProperty("base.url", "http://localhost:3000");

    // ── Browser ───────────────────────────────────────────────────────
    public static final String BROWSER =
            System.getProperty("browser", "chrome").toLowerCase();
    public static final boolean HEADLESS =
            Boolean.parseBoolean(System.getProperty("headless", "true"));

    // ── Timeouts (seconds) ────────────────────────────────────────────
    public static final int IMPLICIT_WAIT =
            Integer.parseInt(System.getProperty("implicit.wait", "10"));
    public static final int EXPLICIT_WAIT =
            Integer.parseInt(System.getProperty("explicit.wait", "15"));
    public static final int PAGE_LOAD_TIMEOUT = 30;

    // ── Test Accounts ──────────────────────────────────────────────────
    public static final String RECEPTIONIST_USER = "receptionist01";
    public static final String RECEPTIONIST_PASS = "Test@1234";
    public static final String ADMIN_USER         = "admin";
    public static final String ADMIN_PASS         = "Admin@2026";
    public static final String MANAGER_USER       = "manager";
    public static final String MANAGER_PASS       = "Manager@2026";

    // ── Test Data ─────────────────────────────────────────────────────
    public static final String VALID_BOOKING_ID   = "BK20260315001";
    public static final String OCCUPIED_ROOM      = "201";
    public static final String MAINTENANCE_ROOM   = "102";
    public static final String VALID_DISCOUNT     = "HOTEL10";
    public static final String EXPIRED_DISCOUNT   = "EXPIRED01";

    // ── Paths ─────────────────────────────────────────────────────────
    public static final String SCREENSHOT_DIR     = "test-output/screenshots/";
    public static final String EXTENT_REPORT_PATH = "test-output/ExtentReport.html";
    public static final String ALLURE_RESULTS_DIR = "allure-results/";
}
