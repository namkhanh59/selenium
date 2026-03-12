package com.hms.checkin;

import com.hms.config.Config;
import com.hms.pages.CheckInPage;
import com.hms.utils.BaseTest;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Feature: Quản lý Check-in
 * Test cases: TC_CHECKIN_001, TC_CHECKIN_002
 */
@Epic("Hotel Management System")
@Feature("Quản lý Check-in / Check-out")
public class TC_CHECKIN_Test extends BaseTest {

    // ──────────────────────────────────────────────────────────────
    // TC_CHECKIN_001 – High / Critical
    // ──────────────────────────────────────────────────────────────
    @Test(
        testName    = "TC_CHECKIN_001",
        description = "Xác nhận check-in thành công cho booking đã xác nhận",
        priority    = 1,
        groups      = {"regression", "checkin"}
    )
    @Severity(SeverityLevel.CRITICAL)
    @Story("TC_CHECKIN_001 – Check-in thành công")
    @Description("""
        Pre-conditions:
          - Booking BK20260315001 ở trạng thái "Đã xác nhận"
          - Ngày hiện tại = ngày check-in
        Test Data:
          CMND: 038200012345
        Expected:
          - Check-in thành công
          - Trạng thái booking: "Đang ở"
          - Phòng 201 chuyển trạng thái "Đang sử dụng"
          - Thẻ phòng được in (toast xác nhận)
        """)
    public void tc_checkin_001_checkinSuccessfully() {
        loginAsReceptionist();

        CheckInPage checkInPage = new CheckInPage();
        checkInPage.navigate();

        // Pre-condition: booking in list
        Assert.assertTrue(checkInPage.isBookingInCheckinList(Config.VALID_BOOKING_ID),
            "Pre-condition: Booking " + Config.VALID_BOOKING_ID + " should be in check-in list");

        // Steps
        checkInPage.performCheckin(Config.VALID_BOOKING_ID, "038200012345");

        // Expected Results
        Assert.assertTrue(checkInPage.isToastSuccess(),
            "Success toast should appear after check-in");

        String toastText = checkInPage.getToastText();
        Assert.assertTrue(toastText.contains("Check-in thành công"),
            "Toast should confirm check-in success");
        Assert.assertTrue(toastText.contains(Config.OCCUPIED_ROOM),
            "Toast should mention room number");

        // Booking should be removed from pending check-in list
        Assert.assertFalse(checkInPage.isBookingInCheckinList(Config.VALID_BOOKING_ID),
            "Booking should be removed from check-in list after check-in");
    }

    // ──────────────────────────────────────────────────────────────
    // TC_CHECKIN_002 – Medium / Major
    // ──────────────────────────────────────────────────────────────
    @Test(
        testName    = "TC_CHECKIN_002",
        description = "Xác nhận check-in yêu cầu nhập CMND/hộ chiếu",
        priority    = 2,
        groups      = {"regression", "checkin"}
    )
    @Severity(SeverityLevel.NORMAL)
    @Story("TC_CHECKIN_002 – Bắt buộc nhập CMND")
    @Description("""
        Steps:
          1. Mở modal check-in cho booking
          2. Không nhập CMND
          3. Nhấn Confirm
        Expected:
          - Toast lỗi yêu cầu nhập CMND/hộ chiếu
          - Không check-in thành công
        """)
    public void tc_checkin_002_checkinRequiresIdNumber() {
        loginAsReceptionist();

        CheckInPage checkInPage = new CheckInPage();
        checkInPage.navigate();

        // Open check-in modal without entering ID
        checkInPage.clickCheckinFor(Config.VALID_BOOKING_ID);
        // Do NOT enter ID number - click confirm directly
        checkInPage.confirmCheckin();

        // Expected: error toast
        Assert.assertTrue(checkInPage.isToastError(),
            "Error toast should appear when CMND is missing");

        String toastText = checkInPage.getToastText();
        Assert.assertTrue(toastText.contains("CMND"),
            "Error should mention CMND requirement");
    }
}
