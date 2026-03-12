package com.hms.booking;

import com.hms.config.Config;
import com.hms.pages.BookingPage;
import com.hms.utils.BaseTest;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * TC_BOOK_004 – Cancel booking
 */
@Epic("Hotel Management System")
@Feature("Quản lý Đặt phòng (Booking Management)")
public class TC_BOOK_CancelTest extends BaseTest {

    @Test(
        testName    = "TC_BOOK_004",
        description = "Xác nhận hủy booking trước ngày check-in",
        priority    = 4,
        groups      = {"regression", "booking"}
    )
    @Severity(SeverityLevel.NORMAL)
    @Story("TC_BOOK_004 – Hủy booking thành công")
    @Description("""
        Pre-conditions: Booking BK20260315001 ở trạng thái "Đã xác nhận"
        Steps:
          1. Tìm booking BK20260315001
          2. Nhấn "Hủy đặt phòng"
          3. Xác nhận hủy
        Expected:
          - Booking chuyển trạng thái "Đã hủy"
          - Toast xác nhận thành công
        """)
    public void tc_book_004_cancelBookingSuccessfully() {
        loginAsReceptionist();

        BookingPage bookingPage = new BookingPage();
        bookingPage.navigate();

        // Pre-condition: booking should be in "Đã xác nhận" state
        String statusBefore = bookingPage.getBookingStatus(Config.VALID_BOOKING_ID);
        Assert.assertTrue(statusBefore.contains("Đã xác nhận"),
            "Pre-condition: Booking should be in 'Đã xác nhận' state. Actual: " + statusBefore);

        // Steps: cancel the booking
        bookingPage.cancelBooking(Config.VALID_BOOKING_ID);

        // Expected
        Assert.assertTrue(bookingPage.isToastSuccess(),
            "Success toast should appear after cancellation");

        String statusAfter = bookingPage.getBookingStatus(Config.VALID_BOOKING_ID);
        Assert.assertTrue(statusAfter.contains("Đã hủy"),
            "Booking status should change to 'Đã hủy'. Actual: " + statusAfter);
    }
}
