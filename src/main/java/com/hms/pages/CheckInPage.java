package com.hms.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * CheckInPage POM
 * Covers: TC_CHECKIN_001 ~ TC_CHECKIN_002
 */
public class CheckInPage extends BasePage {

    private static final By CHECKIN_NAV_BTN   = By.cssSelector("[data-page='checkin']");
    private static final By PAGE_CHECKIN      = By.cssSelector("#page-checkin.active");
    private static final By CHECKIN_TBODY     = By.id("checkin-tbody");
    private static final By ID_NUMBER_INPUT   = By.cssSelector("[data-testid='id-number-input']");
    private static final By CONFIRM_BTN       = By.cssSelector("[data-testid='confirm-checkin-btn']");
    private static final By CHECKIN_ROWS      = By.cssSelector("#checkin-tbody tr:not([td[colspan]])");

    public CheckInPage navigate() {
        click(CHECKIN_NAV_BTN);
        wait.until(ExpectedConditions.visibilityOfElementLocated(PAGE_CHECKIN));
        log.info("Navigated to CheckInPage");
        return this;
    }

    public CheckInPage clickCheckinFor(String bookingId) {
        By btn = By.cssSelector("[data-testid='checkin-btn-" + bookingId + "']");
        click(btn);
        waitModalOpen("modal-checkin");
        return this;
    }

    public CheckInPage enterIdNumber(String idNum) {
        type(ID_NUMBER_INPUT, idNum);
        return this;
    }

    public CheckInPage confirmCheckin() {
        click(CONFIRM_BTN);
        return this;
    }

    /**
     * Full check-in flow
     */
    public void performCheckin(String bookingId, String idNumber) {
        clickCheckinFor(bookingId);
        enterIdNumber(idNumber);
        confirmCheckin();
        sleep(500);
        log.info("Performed check-in for booking: {}", bookingId);
    }

    public boolean isBookingInCheckinList(String bookingId) {
        return isVisible(By.xpath(
            "//tbody[@id='checkin-tbody']//td[contains(text(),'" + bookingId + "')]"));
    }

    public int getPendingCheckinCount() {
        try {
            return driver.findElements(
                By.cssSelector("#checkin-tbody tr:not(:has(td[colspan]))")
            ).size();
        } catch (Exception e) { return 0; }
    }
}
