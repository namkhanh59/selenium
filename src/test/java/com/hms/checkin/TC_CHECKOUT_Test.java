package com.hms.checkin;

import com.hms.pages.CheckOutPage;
import com.hms.utils.BaseTest;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Feature: Quản lý Check-out
 * Test cases: TC_CHECKOUT_001, TC_CHECKOUT_002
 */
@Epic("Hotel Management System")
@Feature("Quản lý Check-in / Check-out")
public class TC_CHECKOUT_Test extends BaseTest {

    // ──────────────────────────────────────────────────────────────
    // TC_CHECKOUT_001 – High / Critical
    // ──────────────────────────────────────────────────────────────
    @Test(
        testName    = "TC_CHECKOUT_001",
        description = "Xác nhận check-out thành công và thanh toán đầy đủ",
        priority    = 1,
        groups      = {"regression", "checkin"}
    )
    @Severity(SeverityLevel.CRITICAL)
    @Story("TC_CHECKOUT_001 – Check-out thành công")
    @Description("""
        Pre-conditions: Booking BK20260314001 đang ở trạng thái "Đang ở"
        Steps:
          1. Vào Check-out
          2. Xem hóa đơn tổng hợp
          3. Xác nhận check-out
        Expected:
          - Check-out thành công, hóa đơn in
          - Phòng chuyển trạng thái "Cần dọn dẹp"
          - Toast xác nhận thành công
        """)
    public void tc_checkout_001_checkoutSuccessfully() {
        loginAsReceptionist();

        CheckOutPage checkOutPage = new CheckOutPage();
        checkOutPage.navigate();

        // Pre-condition: booking in checkout list
        int countBefore = checkOutPage.getActiveCheckoutCount();
        Assert.assertTrue(countBefore > 0,
            "Pre-condition: There should be at least one booking in checkout list");

        boolean bookingVisible = checkOutPage.isBookingInCheckoutList("BK20260314001");
        Assert.assertTrue(bookingVisible,
            "Booking BK20260314001 should be in checkout list");

        // Steps: perform checkout
        checkOutPage.clickCheckoutFor("BK20260314001");

        // Expected Results
        Assert.assertTrue(checkOutPage.isToastSuccess(),
            "Success toast should appear after check-out");

        String toastText = checkOutPage.getToastText();
        Assert.assertTrue(toastText.contains("Check-out thành công"),
            "Toast should confirm check-out success. Actual: " + toastText);

        // Booking removed from checkout list
        Assert.assertFalse(checkOutPage.isBookingInCheckoutList("BK20260314001"),
            "Booking should be removed from checkout list after completion");
    }

    // ──────────────────────────────────────────────────────────────
    // TC_CHECKOUT_002 – Medium / Major
    // ──────────────────────────────────────────────────────────────
    @Test(
        testName    = "TC_CHECKOUT_002",
        description = "Xác nhận tổng tiền check-out bao gồm dịch vụ và phòng",
        priority    = 2,
        groups      = {"regression", "checkin"}
    )
    @Severity(SeverityLevel.NORMAL)
    @Story("TC_CHECKOUT_002 – Tổng tiền bao gồm dịch vụ")
    @Description("""
        Pre-conditions:
          - Phòng 305 đã sử dụng dịch vụ Spa + bữa tối
          - Booking BK20260315002 đang ở trạng thái "Đang ở"
        Expected:
          - Tổng tiền = tiền phòng + dịch vụ
          - Số tiền > 10,000,000 VND (phòng Suite 3 đêm + dịch vụ)
        """)
    public void tc_checkout_002_totalIncludesServices() {
        loginAsReceptionist();

        CheckOutPage checkOutPage = new CheckOutPage();
        checkOutPage.navigate();

        // Get total for booking with services (room 305)
        String totalText = checkOutPage.getTotalAmountFor("BK20260315002");
        Assert.assertNotNull(totalText, "Total amount should be displayed");
        Assert.assertFalse(totalText.isEmpty(), "Total amount should not be empty");

        // Extract numeric value and verify it includes services
        long amount = Long.parseLong(totalText.replaceAll("[^0-9]", ""));
        Assert.assertTrue(amount > 10_000_000L,
            "Total (suite 3 nights + services) should exceed 10,000,000 VND. Actual: " + amount);
    }
}
