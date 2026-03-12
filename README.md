# 🏨 HMS – Selenium Java Test Suite (POM + TestNG + Allure)

Bộ kiểm thử tự động cho Hệ Thống Quản Lý Khách Sạn sử dụng **Java + Selenium WebDriver + TestNG** theo mô hình **Page Object Model (POM)**.

---

## 📁 Cấu trúc dự án

```
hms-java/
├── src/
│   ├── main/java/com/hms/
│   │   ├── config/
│   │   │   └── Config.java              ← Cấu hình tập trung (URL, timeout, accounts)
│   │   ├── pages/                       ← POM classes
│   │   │   ├── BasePage.java            ← Base: driver, waits, helpers
│   │   │   ├── LoginPage.java           ← TC_AUTH_001~005
│   │   │   ├── BookingPage.java         ← TC_BOOK_001~005
│   │   │   ├── CheckInPage.java         ← TC_CHECKIN_001~002
│   │   │   ├── CheckOutPage.java        ← TC_CHECKOUT_001~002
│   │   │   └── BillingPage.java         ← TC_BILL_001~004
│   │   └── utils/
│   │       ├── DriverManager.java       ← ThreadLocal WebDriver factory
│   │       ├── BaseTest.java            ← Setup/Teardown + login helpers
│   │       ├── ScreenshotListener.java  ← Chụp màn hình khi fail
│   │       ├── AllureListener.java      ← Allure TestNG listener
│   │       └── ExtentReportListener.java← Extent Reports HTML
│   └── test/java/com/hms/
│       ├── auth/
│       │   ├── TC_AUTH_LoginTest.java   ← TC_AUTH_001, 002, 003
│       │   ├── TC_AUTH_LogoutTest.java  ← TC_AUTH_004
│       │   └── TC_AUTH_RbacTest.java    ← TC_AUTH_005
│       ├── booking/
│       │   ├── TC_BOOK_CreateTest.java  ← TC_BOOK_001, 002, 003
│       │   ├── TC_BOOK_ValidationTest.java ← TC_BOOK_005
│       │   └── TC_BOOK_CancelTest.java  ← TC_BOOK_004
│       ├── checkin/
│       │   ├── TC_CHECKIN_Test.java     ← TC_CHECKIN_001, 002
│       │   └── TC_CHECKOUT_Test.java    ← TC_CHECKOUT_001, 002
│       └── billing/
│           └── TC_BILL_Test.java        ← TC_BILL_001~004
├── testng.xml                           ← TestNG suite (full regression)
├── testng-smoke.xml                     ← Smoke test suite
├── pom.xml                              ← Maven dependencies
├── .github/workflows/selenium-tests.yml ← GitHub Actions CI/CD
└── .gitlab-ci.yml                       ← GitLab CI/CD
```

---

## 🚀 Cài đặt & Chạy

### Yêu cầu
- **Java 17+**
- **Maven 3.8+**
- **Chrome / Firefox / Edge** (WebDriverManager tự tải driver)

### 1. Cài dependencies
```bash
mvn clean install -DskipTests
```

### 2. Khởi động HMS web app
```bash
npm install -g serve
serve src -p 3000
# → http://localhost:3000
```

### 3. Chạy toàn bộ test
```bash
mvn test
```

### 4. Chạy theo feature (nhóm)
```bash
mvn test -Dgroups=auth        # Chỉ Authentication
mvn test -Dgroups=booking     # Chỉ Booking
mvn test -Dgroups=checkin     # Chỉ CheckIn/Out
mvn test -Dgroups=billing     # Chỉ Billing
mvn test -Dgroups=smoke       # Smoke tests
```

### 5. Chạy theo browser
```bash
mvn test -Dbrowser=chrome
mvn test -P firefox
mvn test -P edge
mvn test -P headed    # Có giao diện (không headless)
```

### 6. Xem báo cáo Allure
```bash
mvn allure:report
mvn allure:serve     # Mở browser tự động
```

---

## 🧪 Test Cases Coverage

| Class | Test Cases | Priority | Group |
|-------|-----------|----------|-------|
| TC_AUTH_LoginTest | TC_AUTH_001, 002, 003 | High/Critical | auth, smoke |
| TC_AUTH_LogoutTest | TC_AUTH_004 | High/Critical | auth, smoke |
| TC_AUTH_RbacTest | TC_AUTH_005 | High/Critical | auth |
| TC_BOOK_CreateTest | TC_BOOK_001, 002, 003 | High | booking |
| TC_BOOK_ValidationTest | TC_BOOK_005 | Medium | booking |
| TC_BOOK_CancelTest | TC_BOOK_004 | Medium | booking |
| TC_CHECKIN_Test | TC_CHECKIN_001, 002 | High/Medium | checkin |
| TC_CHECKOUT_Test | TC_CHECKOUT_001, 002 | High/Medium | checkin |
| TC_BILL_Test | TC_BILL_001~004 | High/Medium | billing |

---

## 🏗️ Page Object Model (POM)

```
Test Class (assertions only)
    ↓
Page Object (actions + locators)
    ↓
BasePage (driver + waits + helpers)
    ↓
DriverManager (ThreadLocal WebDriver)
```

```java
// ✅ ĐÚNG – Test chỉ chứa assertions
@Test
public void tc_auth_001_loginWithValidCredentials() {
    LoginPage loginPage = new LoginPage();
    loginPage.open();
    loginPage.loginWith("receptionist01", "Test@1234");
    Assert.assertTrue(loginPage.isDashboardVisible());
}

// ❌ SAI – Không hardcode locator trong test
driver.findElement(By.id("login-username")).sendKeys("...");
```

---

## 📊 Reports

| Report | Location |
|--------|----------|
| Allure HTML | `allure-report/index.html` |
| Extent HTML | `test-output/ExtentReport.html` |
| TestNG XML | `target/surefire-reports/` |
| Screenshots | `test-output/screenshots/` |

---

## ⚙️ CI/CD

### GitHub Actions (`.github/workflows/selenium-tests.yml`)
- **Trigger**: push/PR main, nightly 2AM UTC
- **Matrix**: auth × booking × checkin × billing (parallel)
- **Browsers**: Chrome (full) + Firefox (smoke)
- **Report**: Allure → GitHub Pages

### GitLab CI (`.gitlab-ci.yml`)
- **Stages**: compile → test → report → deploy
- **Image**: `selenium/standalone-chrome` (Chrome in Docker)
- **Report**: Allure → GitLab Pages
- **Nightly**: Full regression on schedule
