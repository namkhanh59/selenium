package com.hms.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class BookingPage extends BasePage {

    private static final By BOOKING_NAV_BTN    = By.cssSelector("[data-page='booking']");
    private static final By PAGE_BOOKING       = By.cssSelector("#page-booking.active");
    private static final By NEW_BOOKING_BTN    = By.xpath("//button[contains(text(),'Đặt phòng mới')]");
    private static final By GUEST_NAME_INPUT   = By.cssSelector("[data-testid='guest-name']");
    private static final By ROOM_TYPE_SELECT   = By.cssSelector("[data-testid='room-type-select']");
    private static final By ROOM_NUMBER_SELECT = By.cssSelector("[data-testid='room-select']");
    private static final By CHECKIN_DATE       = By.cssSelector("[data-testid='checkin-date']");
    private static final By CHECKOUT_DATE      = By.cssSelector("[data-testid='checkout-date']");
    private static final By GUESTS_INPUT       = By.id("new-guests");
    private static final By CONFIRM_BOOKING_BTN= By.cssSelector("[data-testid='confirm-booking-btn']");
    private static final By CANCEL_BTN_MODAL   = By.xpath("//div[@id='modal-new-booking']//button[text()='Hủy']");
    private static final By ERR_CHECKOUT_BEFORE= By.id("err-checkout-before");
    private static final By ERR_ROOM_CONFLICT  = By.id("err-room-conflict");
    private static final By SEARCH_INPUT       = By.cssSelector("[data-testid='search-booking']");
    private static final By STATUS_FILTER      = By.id("filter-booking-status");
    private static final By FILTER_BTN         = By.xpath("//button[contains(text(),'Lọc')]");
    private static final By BOOKING_ROWS       = By.cssSelector("#booking-tbody tr");
    private static final By TOAST_ANY          = By.cssSelector("#toast-container .toast");
    private static final By TOAST_SUCCESS      = By.cssSelector("#toast-container .toast-success");

    // Cache toast vì app xóa toast sau 4 giây
    private boolean lastToastSuccess = false;
    private String  lastToastText    = "";

    private void captureToast() {
        try {
            WebElement toast = wait.until(ExpectedConditions.visibilityOfElementLocated(TOAST_ANY));
            lastToastText    = toast.getText().trim();
            lastToastSuccess = !driver.findElements(TOAST_SUCCESS).isEmpty();
            log.info("Toast captured: success={} text={}", lastToastSuccess, lastToastText);
        } catch (TimeoutException e) {
            lastToastSuccess = false;
            lastToastText    = "";
            log.warn("No toast appeared within timeout");
        }
    }

    @Override
    public boolean isToastSuccess() { return lastToastSuccess; }

    @Override
    public String getToastText() { return lastToastText; }

    public BookingPage navigate() {
        click(BOOKING_NAV_BTN);
        wait.until(ExpectedConditions.visibilityOfElementLocated(PAGE_BOOKING));
        log.info("Navigated to BookingPage");
        return this;
    }

    public BookingPage openNewBookingModal() {
        click(NEW_BOOKING_BTN);
        waitModalOpen("modal-new-booking");
        return this;
    }

    public BookingPage closeModal() {
        click(CANCEL_BTN_MODAL);
        return this;
    }

    public BookingPage fillGuestName(String name) {
        type(GUEST_NAME_INPUT, name);
        return this;
    }

    public BookingPage selectRoomType(String type) {
        selectByVisibleText(ROOM_TYPE_SELECT, type);
        sleep(400);
        return this;
    }

    public BookingPage selectFirstAvailableRoom() {
        selectByIndex(ROOM_NUMBER_SELECT, 0);
        return this;
    }

    public BookingPage setCheckinDate(String date) {
        jsSetValue(CHECKIN_DATE, date);
        return this;
    }

    public BookingPage setCheckoutDate(String date) {
        jsSetValue(CHECKOUT_DATE, date);
        return this;
    }

    public BookingPage setGuests(int count) {
        type(GUESTS_INPUT, String.valueOf(count));
        return this;
    }

    public BookingPage clickConfirmBooking() {
        click(CONFIRM_BOOKING_BTN);
        return this;
    }

    public void createBooking(String guestName, String roomType, String checkin, String checkout) {
        openNewBookingModal();
        fillGuestName(guestName);
        selectRoomType(roomType);
        selectFirstAvailableRoom();
        setCheckinDate(checkin);
        setCheckoutDate(checkout);
        clickConfirmBooking();
        captureToast();
        log.info("Created booking for guest: {}", guestName);
    }

    public BookingPage searchBooking(String query) {
        type(SEARCH_INPUT, query);
        click(FILTER_BTN);
        return this;
    }

    public BookingPage filterByStatus(String status) {
        selectByVisibleText(STATUS_FILTER, status);
        click(FILTER_BTN);
        return this;
    }

    public void cancelBooking(String bookingId) {
        executeJs(
            "var rows = document.querySelectorAll('#booking-tbody tr');" +
            "for (var i = 0; i < rows.length; i++) {" +
            "  if (rows[i].innerText.includes('" + bookingId + "')) {" +
            "    var btns = rows[i].querySelectorAll('button');" +
            "    for (var j = 0; j < btns.length; j++) {" +
            "      var t = btns[j].innerText.trim();" +
            "      if (t.includes('H\u1ee7y') || t.includes('Cancel')) { btns[j].click(); return; }" +
            "    }" +
            "  }" +
            "}"
        );
        acceptAlert();
        captureToast();
        log.info("Cancelled booking: {}", bookingId);
    }

    public boolean isCheckoutBeforeError() {
        try {
            shortWait.until(d -> (Boolean) executeJs(
                "return document.getElementById('err-checkout-before').classList.contains('show');"));
            return true;
        } catch (Exception e) { return false; }
    }

    public boolean isRoomConflictError() {
        try {
            shortWait.until(d -> (Boolean) executeJs(
                "return document.getElementById('err-room-conflict').classList.contains('show');"));
            return true;
        } catch (Exception e) { return false; }
    }

    public String getBookingStatus(String bookingId) {
        searchBooking(bookingId);
        String status = (String) executeJs(
            "var rows = document.querySelectorAll('#booking-tbody tr');" +
            "for (var i = 0; i < rows.length; i++) {" +
            "  if (rows[i].innerText.includes('" + bookingId + "')) {" +
            "    var badge = rows[i].querySelector('.badge, [class*=badge]');" +
            "    if (badge) return badge.innerText.trim();" +
            "  }" +
            "} return '';");
        if (status == null || status.isEmpty()) {
            String html = (String) executeJs(
                "var el = document.getElementById('booking-tbody');" +
                "return el ? el.innerHTML.substring(0,800) : 'not found';");
            log.warn("Badge not found for {}. HTML: {}", bookingId, html);
        }
        log.info("Booking {} status: {}", bookingId, status);
        return status != null ? status : "";
    }

    public int getBookingRowCount() { return countElements(BOOKING_ROWS); }

    public boolean isBookingVisible(String bookingId) {
        return isVisible(By.xpath("//td[contains(text(),'" + bookingId + "')]"));
    }

    public int getAvailableRoomCount(String roomType) {
        selectRoomType(roomType);
        return countElements(By.cssSelector("#new-room-number option"));
    }

    public boolean isRoomInDropdown(String roomNum) {
        String allOptions = (String) executeJs(
            "return Array.from(document.querySelectorAll('#new-room-number option')).map(o=>o.text).join(',');");
        return allOptions.contains(roomNum);
    }
}
