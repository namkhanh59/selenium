package com.hms.booking;

import com.hms.pages.BookingPage;
import com.hms.utils.BaseTest;
import io.qameta.allure.*;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * TC_BOOK_001, TC_BOOK_002, TC_BOOK_003
 * Feature: Quản lý Đặt phòng
 */
@Epic("Hotel Management System")
@Feature("Quản lý Đặt phòng (Booking Management)")
public class TC_BOOK_CreateTest extends BaseTest {

    // ──────────────────────────────────────────────────────────────
    // TC_BOOK_001 – High / Critical
    // ──────────────────────────────────────────────────────────────
    @Test(
        testName    = "TC_BOOK_001",
        description = "Xác nhận đặt phòng mới thành công với thông tin hợp lệ",
        priority    = 1,
        groups      = {"regression", "booking"}
    )
    @Severity(SeverityLevel.CRITICAL)
    @Story("TC_BOOK_001 – Tạo booking mới thành công")
    @Description("""
        Test Data:
          Tên khách: Nguyễn Test Java
          Loại phòng: Standard
          Check-in:  2026-04-10
          Check-out: 2026-04-12
        Expected:
          - Booking được tạo thành công
          - Mã booking sinh tự động (BK...)
          - Trạng thái: "Đã xác nhận"
          - Toast thành công hiển thị
        """)
    public void tc_book_001_createBookingSuccessfully() {
        loginAsReceptionist();

        BookingPage bookingPage = new BookingPage();
        bookingPage.navigate();

        int countBefore = bookingPage.getBookingRowCount();

        // Steps
        bookingPage.createBooking(
            "Nguyễn Test Java",
            "Standard",
            "2026-04-10",
            "2026-04-12"
        );

        // Expected Results
        Assert.assertTrue(bookingPage.isToastSuccess(),
            "Success toast should appear after booking creation");

        String toastText = bookingPage.getToastText();
        Assert.assertTrue(toastText.contains("thành công"),
            "Toast should confirm booking success");
        Assert.assertTrue(toastText.matches(".*BK\\d+.*"),
            "Toast should contain auto-generated booking ID (BK...)");

        int countAfter = bookingPage.getBookingRowCount();
        Assert.assertTrue(countAfter > countBefore,
            "Booking table should have one more row after creation");
    }

    // ──────────────────────────────────────────────────────────────
    // TC_BOOK_002 – High / Critical
    // ──────────────────────────────────────────────────────────────
    @Test(
        testName    = "TC_BOOK_002",
        description = "Xác nhận không thể đặt phòng đã bị trùng ngày",
        priority    = 2,
        groups      = {"regression", "booking"}
    )
    @Severity(SeverityLevel.CRITICAL)
    @Story("TC_BOOK_002 – Không đặt phòng trùng lịch")
    @Description("""
        Pre-conditions: Phòng 201 đã có booking 14/03 – 17/03/2026
        Test Data:
          Loại: Deluxe
          Check-in:  2026-03-15
          Check-out: 2026-03-17
        Expected:
          - Hiển thị lỗi: "đã được đặt trong khoảng thời gian này"
          - Không tạo booking mới
        """)
    public void tc_book_002_cannotBookConflictingRoom() {
        loginAsReceptionist();

        BookingPage bookingPage = new BookingPage();
        bookingPage.navigate();
        bookingPage.openNewBookingModal();

        // Attempt to book room that already has booking in this period
        bookingPage.fillGuestName("Test Conflict Guest");
        bookingPage.selectRoomType("Deluxe");
        bookingPage.setCheckinDate("2026-03-15");
        bookingPage.setCheckoutDate("2026-03-17");
        bookingPage.clickConfirmBooking();

        // Expected: conflict error shown
        Assert.assertTrue(bookingPage.isRoomConflictError(),
            "Room conflict error should be shown");
        Assert.assertFalse(bookingPage.isToastSuccess(),
            "No success toast should appear when conflict exists");
    }

    // ──────────────────────────────────────────────────────────────
    // TC_BOOK_003 – High / Major
    // ──────────────────────────────────────────────────────────────
    @Test(
        testName    = "TC_BOOK_003",
        description = "Xác nhận tìm kiếm phòng trống theo ngày và loại phòng",
        priority    = 3,
        groups      = {"regression", "booking"}
    )
    @Severity(SeverityLevel.NORMAL)
    @Story("TC_BOOK_003 – Tìm kiếm phòng trống")
    @Description("""
        Steps:
          - Chọn loại phòng Standard
          - Kiểm tra dropdown phòng chỉ liệt kê phòng trống
          - Phòng 102 (đang bảo trì) không được hiển thị
        Expected:
          - Danh sách phòng Standard trống hiển thị đúng
          - Phòng đang bảo trì (102) không xuất hiện
        """)
    public void tc_book_003_roomSearchShowsAvailableOnly() {
        loginAsReceptionist();

        BookingPage bookingPage = new BookingPage();
        bookingPage.navigate();
        bookingPage.openNewBookingModal();

        // Select Standard room type
        bookingPage.selectRoomType("Standard");

        // Expected: some Standard rooms available
        int availCount = bookingPage.getAvailableRoomCount("Standard");
        Assert.assertTrue(availCount > 0,
            "Should show at least 1 available Standard room");

        // Phòng 102 (maintenance) should NOT appear
        Assert.assertFalse(bookingPage.isRoomInDropdown("102"),
            "Room 102 (under maintenance) should NOT appear in available rooms");
    }
}
