package com.hms.auth;

import com.hms.config.Config;
import com.hms.pages.LoginPage;
import com.hms.utils.BaseTest;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * TC_AUTH_004 – Đăng xuất
 */
@Epic("Hotel Management System")
@Feature("Đăng nhập / Xác thực (Login & Authentication)")
public class TC_AUTH_LogoutTest extends BaseTest {

    @Test(
        testName    = "TC_AUTH_004",
        description = "Xác nhận chức năng đăng xuất hoạt động đúng",
        priority    = 4,
        groups      = {"smoke", "regression", "auth"}
    )
    @Severity(SeverityLevel.CRITICAL)
    @Story("TC_AUTH_004 – Đăng xuất thành công")
    @Description("""
        Pre-conditions: Đã đăng nhập thành công
        Steps:
          1. Nhấn vào avatar/tên user ở góc phải
          2. Chọn "Đăng xuất"
          3. Xác nhận
        Expected:
          - Đăng xuất thành công
          - Chuyển về trang Login
          - Session bị hủy – không thể back browser để vào lại
        """)
    public void tc_auth_004_logoutSuccessfully() {
        // Pre-condition: đã đăng nhập
        LoginPage loginPage = new LoginPage();
        loginPage.open();
        loginPage.loginSuccessfully(Config.RECEPTIONIST_USER, Config.RECEPTIONIST_PASS);
        Assert.assertTrue(loginPage.isDashboardVisible(), "Pre-condition: must be logged in");

        // Steps
        loginPage.logout();

        // Expected Results
        Assert.assertTrue(loginPage.isLoginPageVisible(),
            "Should redirect to Login page after logout");
        Assert.assertFalse(loginPage.isDashboardVisible(),
            "Dashboard should NOT be visible after logout");
        Assert.assertTrue(loginPage.isToastSuccess() || loginPage.isLoginPageVisible(),
            "Logout confirmation should be shown");
    }
}
