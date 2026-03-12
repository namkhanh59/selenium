package com.hms.auth;

import com.hms.config.Config;
import com.hms.pages.LoginPage;
import com.hms.utils.BaseTest;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Feature: Đăng nhập / Xác thực
 * Test cases: TC_AUTH_001, TC_AUTH_002, TC_AUTH_003
 */
@Epic("Hotel Management System")
@Feature("Đăng nhập / Xác thực (Login & Authentication)")
public class TC_AUTH_LoginTest extends BaseTest {

    // ──────────────────────────────────────────────────────────────
    // TC_AUTH_001 – High / Critical
    // ──────────────────────────────────────────────────────────────
    @Test(
        testName     = "TC_AUTH_001",
        description  = "Xác nhận đăng nhập thành công với thông tin hợp lệ",
        priority     = 1,
        groups       = {"smoke", "regression", "auth"}
    )
    @Severity(SeverityLevel.CRITICAL)
    @Story("TC_AUTH_001 – Đăng nhập với thông tin hợp lệ")
    @Description("""
        Pre-conditions:
          - Hệ thống đang hoạt động bình thường
          - Tài khoản receptionist01 tồn tại và đang active
          - Đang ở trang Login
        Test Data:
          Username: receptionist01
          Password: Test@1234
        Expected:
          - Đăng nhập thành công
          - Chuyển hướng đến Dashboard
          - Hiển thị tên người dùng ở góc phải
        """)
    public void tc_auth_001_loginWithValidCredentials() {
        LoginPage loginPage = new LoginPage();
        loginPage.open();

        // Pre-condition: đang ở trang Login
        Assert.assertTrue(loginPage.isLoginPageVisible(),
            "Pre-condition failed: Login page should be visible");

        // Steps
        loginPage.loginWith(Config.RECEPTIONIST_USER, Config.RECEPTIONIST_PASS);

        // Expected Results
        Assert.assertTrue(loginPage.isDashboardVisible(),
            "Dashboard should be visible after login");
        Assert.assertEquals(loginPage.getNavUsername(), Config.RECEPTIONIST_USER,
            "Nav bar should display logged-in username");
        Assert.assertTrue(loginPage.isToastSuccess(),
            "Success toast should appear");
    }

    // ──────────────────────────────────────────────────────────────
    // TC_AUTH_002 – High / Critical
    // ──────────────────────────────────────────────────────────────
    @Test(
        testName    = "TC_AUTH_002",
        description = "Xác nhận đăng nhập thất bại khi nhập sai password",
        priority    = 2,
        groups      = {"smoke", "regression", "auth"}
    )
    @Severity(SeverityLevel.CRITICAL)
    @Story("TC_AUTH_002 – Đăng nhập sai mật khẩu")
    @Description("""
        Test Data:
          Username: receptionist01
          Password: WrongPass123 (sai)
        Expected:
          - Hiển thị thông báo lỗi: "Tên đăng nhập hoặc mật khẩu không đúng"
          - Không chuyển hướng
          - Vẫn ở trang Login
        """)
    public void tc_auth_002_loginWithWrongPassword() {
        LoginPage loginPage = new LoginPage();
        loginPage.open();

        // Steps
        loginPage.loginWith(Config.RECEPTIONIST_USER, "WrongPass123");

        // Expected Results
        Assert.assertTrue(loginPage.isLoginErrorVisible(),
            "Login error message should be visible");
        Assert.assertTrue(loginPage.getLoginErrorText().contains("không đúng"),
            "Error message should say credentials are incorrect");
        Assert.assertFalse(loginPage.isDashboardVisible(),
            "Dashboard should NOT be visible after wrong password");
        Assert.assertTrue(loginPage.isLoginPageVisible(),
            "Login page should still be visible");
    }

    // ──────────────────────────────────────────────────────────────
    // TC_AUTH_003 – High / Major
    // ──────────────────────────────────────────────────────────────
    @Test(
        testName    = "TC_AUTH_003",
        description = "Xác nhận tài khoản bị khóa sau 5 lần đăng nhập sai",
        priority    = 3,
        groups      = {"regression", "auth"}
    )
    @Severity(SeverityLevel.NORMAL)
    @Story("TC_AUTH_003 – Khóa tài khoản sau 5 lần sai")
    @Description("""
        Steps:
          - Nhập username hợp lệ
          - Nhập password SAI 5 lần liên tiếp
        Expected:
          - Tài khoản bị khóa 30 phút
          - Thông báo khóa hiển thị
          - Nút đăng nhập bị disable
        """)
    public void tc_auth_003_accountLockedAfterFiveFailedAttempts() {
        LoginPage loginPage = new LoginPage();
        loginPage.open();

        // Steps: nhập sai 5 lần liên tiếp
        loginPage.attemptLoginMultipleTimes(Config.RECEPTIONIST_USER, "Wrong@Pass", 5);

        // Expected Results
        String errorText = loginPage.getLoginErrorText().toLowerCase();
        Assert.assertTrue(
            errorText.contains("khóa") || errorText.contains("lock"),
            "Account should be locked. Actual message: " + errorText
        );
        Assert.assertTrue(loginPage.isLoginButtonDisabled(),
            "Login button should be disabled after account lockout");
        Assert.assertFalse(loginPage.isDashboardVisible(),
            "Dashboard should NOT be accessible after lockout");
    }
}
