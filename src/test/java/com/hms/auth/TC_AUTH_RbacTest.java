package com.hms.auth;

import com.hms.config.Config;
import com.hms.pages.LoginPage;
import com.hms.utils.BaseTest;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * TC_AUTH_005 – Role-based Access Control
 */
@Epic("Hotel Management System")
@Feature("Đăng nhập / Xác thực (Login & Authentication)")
public class TC_AUTH_RbacTest extends BaseTest {

    @Test(
        testName    = "TC_AUTH_005",
        description = "Xác nhận phân quyền: Receptionist không thể truy cập trang Admin",
        priority    = 5,
        groups      = {"regression", "auth"}
    )
    @Severity(SeverityLevel.CRITICAL)
    @Story("TC_AUTH_005 – Phân quyền RBAC")
    @Description("""
        Pre-conditions: Tài khoản receptionist01 có role Receptionist
        Steps:
          1. Đăng nhập với tài khoản receptionist01
          2. Kiểm tra menu hiển thị
          3. Thử truy cập module admin
        Expected:
          - Menu chỉ hiển thị: Đặt phòng, Check-in, Check-out, Dịch vụ
          - Không thấy tab Nhân sự và Báo cáo
          - Truy cập admin bị từ chối
        """)
    public void tc_auth_005_receptionistCannotAccessAdminModules() {
        LoginPage loginPage = new LoginPage();
        loginPage.open();
        loginPage.loginSuccessfully(Config.RECEPTIONIST_USER, Config.RECEPTIONIST_PASS);

        // Expected: admin-only nav items should be hidden
        Assert.assertFalse(loginPage.isAdminNavVisible(),
            "Admin-only navigation buttons should NOT be visible for Receptionist role");

        Assert.assertTrue(loginPage.isDashboardVisible(),
            "Dashboard should be accessible");
    }

    @Test(
        testName    = "TC_AUTH_005b",
        description = "Xác nhận Admin có thể truy cập module Nhân sự và Báo cáo",
        priority    = 6,
        groups      = {"regression", "auth"}
    )
    @Severity(SeverityLevel.NORMAL)
    @Story("TC_AUTH_005 – Admin có đầy đủ quyền")
    public void tc_auth_005b_adminCanAccessAllModules() {
        LoginPage loginPage = new LoginPage();
        loginPage.open();
        loginPage.loginSuccessfully(Config.ADMIN_USER, Config.ADMIN_PASS);

        // Admin should see all navigation including admin-only items
        Assert.assertTrue(loginPage.isAdminNavVisible(),
            "Admin-only navigation should be visible for Admin role");
        Assert.assertTrue(loginPage.isDashboardVisible(),
            "Dashboard should be accessible for Admin");
    }
}
