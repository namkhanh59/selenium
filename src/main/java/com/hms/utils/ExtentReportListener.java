package com.hms.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.hms.config.Config;
import org.testng.*;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * ExtentReports listener – generates an HTML dashboard report.
 */
public class ExtentReportListener implements ISuiteListener, ITestListener {

    private static ExtentReports extent;
    private static ThreadLocal<ExtentTest> extentTest = new ThreadLocal<>();

    @Override
    public void onStart(ISuite suite) {
        new File("test-output").mkdirs();
        new File(Config.SCREENSHOT_DIR).mkdirs();

        ExtentSparkReporter spark = new ExtentSparkReporter(Config.EXTENT_REPORT_PATH);
        spark.config().setTheme(Theme.DARK);
        spark.config().setDocumentTitle("HMS Test Report");
        spark.config().setReportName("Hotel Management System – Selenium Test Results");
        spark.config().setTimeStampFormat("dd/MM/yyyy HH:mm:ss");

        extent = new ExtentReports();
        extent.attachReporter(spark);
        extent.setSystemInfo("Application", "Hotel Management System");
        extent.setSystemInfo("Browser", Config.BROWSER);
        extent.setSystemInfo("Base URL", Config.BASE_URL);
        extent.setSystemInfo("OS", System.getProperty("os.name"));
        extent.setSystemInfo("Java", System.getProperty("java.version"));
        extent.setSystemInfo("Executed At",
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
    }

    @Override
    public void onFinish(ISuite suite) {
        if (extent != null) extent.flush();
    }

    @Override
    public void onTestStart(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        String description = result.getMethod().getDescription();
        ExtentTest test = extent.createTest(testName, description);
        test.assignCategory(result.getTestContext().getName());
        extentTest.set(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        extentTest.get().log(Status.PASS, "✅ PASSED");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        extentTest.get().log(Status.FAIL, "❌ FAILED: " + result.getThrowable());
        // Attach screenshot path
        String screenshotPath = Config.SCREENSHOT_DIR + result.getName() + ".png";
        if (new File(screenshotPath).exists()) {
            try {
                extentTest.get().addScreenCaptureFromPath(screenshotPath);
            } catch (Exception ignored) {}
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        extentTest.get().log(Status.SKIP, "⚠️ SKIPPED: " + result.getThrowable());
    }
}
