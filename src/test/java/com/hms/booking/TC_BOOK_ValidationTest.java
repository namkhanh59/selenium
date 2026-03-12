package com.hms.booking;

import com.hms.pages.BookingPage;
import com.hms.utils.BaseTest;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * TC_BOOK_005 – Validation: checkout date before checkin date
 */
@Epic("Hotel Management System")
@Feature("Quản lý Đặt phòng (Booking Management)")
public class TC_BOOK_ValidationTest extends BaseTest {

    @Test(
        testName    = "TC_BOOK_005",
        description = "Xác nhận validation khi check-out trước check-in",
        priority    = 5,
        groups      = {"regression", "booking"}
    )
    @Severity(SeverityLevel.MINOR)
    @Story("TC_BOOK_005 – Date validation: check-out trước check-in")
    @Description("""
        Test Data:
          Check-in:  2026-04-20
          Check-out: 2026-04-18 (trước check-in!)
        Expected:
          - Hiển thị lỗi: "Ngày check-out phải sau ngày check-in"
          - Không cho phép submit form
        """)
    public void tc_book_005_checkoutBeforeCheckinValidation() {
        loginAsReceptionist();

        BookingPage bookingPage = new BookingPage();
        bookingPage.navigate();
        bookingPage.openNewBookingModal();

        // Fill with invalid dates
        bookingPage.fillGuestName("Test Date Validation")
                   .selectRoomType("Standard")
                   .setCheckinDate("2026-04-20")
                   .setCheckoutDate("2026-04-18")  // before check-in!
                   .clickConfirmBooking();

        // Expected: validation error
        Assert.assertTrue(bookingPage.isCheckoutBeforeError(),
            "Checkout-before-checkin error should be shown");
        Assert.assertFalse(bookingPage.isToastSuccess(),
            "No success toast should appear on validation error");
    }
}
