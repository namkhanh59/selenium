package com.hms.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * CheckOutPage POM
 * Covers: TC_CHECKOUT_001 ~ TC_CHECKOUT_002
 */
public class CheckOutPage extends BasePage {

    private static final By CHECKOUT_NAV_BTN = By.cssSelector("[data-page='checkout']");
    private static final By PAGE_CHECKOUT    = By.cssSelector("#page-checkout.active");

    public CheckOutPage navigate() {
        click(CHECKOUT_NAV_BTN);
        wait.until(ExpectedConditions.visibilityOfElementLocated(PAGE_CHECKOUT));
        log.info("Navigated to CheckOutPage");
        return this;
    }

    public CheckOutPage clickCheckoutFor(String bookingId) {
        By btn = By.cssSelector("[data-testid='checkout-btn-" + bookingId + "']");
        click(btn);
        acceptAlert();
        sleep(500);
        log.info("Performed check-out for booking: {}", bookingId);
        return this;
    }

    public boolean isBookingInCheckoutList(String bookingId) {
        return isVisible(By.xpath(
            "//tbody[@id='checkout-tbody']//td[contains(text(),'" + bookingId + "')]"));
    }

    public String getTotalAmountFor(String bookingId) {
        By totalCell = By.xpath(
            "//tbody[@id='checkout-tbody']"
            + "//tr[.//td[contains(text(),'" + bookingId + "')]]"
            + "/td[7]");
        return getText(totalCell);
    }

    public int getActiveCheckoutCount() {
        try {
            return driver.findElements(
                By.cssSelector("#checkout-tbody tr")
            ).size();
        } catch (Exception e) { return 0; }
    }
}
