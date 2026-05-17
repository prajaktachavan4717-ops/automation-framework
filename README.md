# 🚀 Automation Framework
### Selenium + Playwright · Cucumber BDD · REST Assured · TestNG · Allure

---

## 📂 Project Structure

```
automation-framework/
├── pom.xml
├── testng.xml
└── src/test/
    ├── java/com/automation/
    │   ├── config/
    │   │   ├── FrameworkConfig.java        ← Singleton property loader
    │   │   └── EnvironmentConfig.java      ← DEV / STAGING / PROD switcher
    │   ├── utils/
    │   │   ├── DriverFactory.java          ← Selenium + Playwright thread-safe factory
    │   │   ├── WaitUtils.java              ← Fluent / explicit wait helpers
    │   │   ├── ScreenshotUtils.java        ← Capture + Allure attach
    │   │   ├── ReportUtils.java            ← ExtentReports singleton
    │   │   └── DataHelper.java             ← JavaFaker test data generator
    │   ├── ui/
    │   │   ├── pages/
    │   │   │   ├── BasePage.java           ← Selenium Page Object base
    │   │   │   ├── LoginPage.java          ← Sample: Login (Selenium)
    │   │   │   ├── PlaywrightBasePage.java ← Playwright Page Object base
    │   │   │   └── PlaywrightLoginPage.java← Sample: Login (Playwright)
    │   │   ├── steps/
    │   │   │   └── LoginSteps.java         ← Cucumber step definitions
    │   │   └── hooks/
    │   │       └── UIHooks.java            ← Before/After lifecycle
    │   ├── api/
    │   │   ├── clients/
    │   │   │   ├── RestAssuredClient.java  ← Base REST client
    │   │   │   └── PostApiClient.java      ← Domain client: /posts
    │   │   ├── models/
    │   │   │   └── Post.java               ← Jackson POJO
    │   │   └── steps/
    │   │       ├── PostApiSteps.java       ← API step definitions
    │   │       └── ApiHooks.java           ← API before/after hooks
    │   └── runners/
    │       ├── UITestRunner.java           ← TestNG UI runner
    │       ├── ApiTestRunner.java          ← TestNG API runner
    │       └── SmokeTestRunner.java        ← Combined smoke runner
    └── resources/
        ├── features/
        │   ├── ui/login.feature            ← UI BDD scenarios
        │   └── api/posts.feature           ← API BDD scenarios
        ├── config.properties               ← Master configuration
        ├── log4j2.xml                      ← Logging config
        └── allure.properties               ← Allure report config
```

---

## ⚙️ Prerequisites

| Tool | Version |
|------|---------|
| Java | 17+ |
| Maven | 3.8+ |
| Chrome / Firefox / Edge | Latest |

---

## 🛠️ Setup

```bash
# 1. Clone and enter project
git clone <repo-url>
cd automation-framework

# 2. Install Playwright browsers (first time only)
mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI \
  -D exec.args="install"

# 3. Compile
mvn clean compile test-compile
```

---

## ▶️ Running Tests

### All tests (UI + API)
```bash
mvn clean test
```

### UI tests only
```bash
mvn clean test -Dtest=UITestRunner
```

### API tests only
```bash
mvn clean test -Dtest=ApiTestRunner
```

### Smoke suite
```bash
mvn clean test -Dtest=SmokeTestRunner
```

### Filter by Cucumber tag
```bash
mvn clean test -Dcucumber.filter.tags="@smoke"
mvn clean test -Dcucumber.filter.tags="@login and not @negative"
```

---

## 🔧 Configuration Overrides (System Properties)

| Property | Default | Example |
|----------|---------|---------|
| `browser` | `chrome` | `-Dbrowser=firefox` |
| `headless` | `false` | `-Dheadless=true` |
| `env` | `DEV` | `-Denv=STAGING` |
| `execution.engine` | `selenium` | `-Dexecution.engine=playwright` |
| `base.url` | (config) | `-Dbase.url=https://myapp.com` |
| `api.base.url` | (config) | `-Dapi.base.url=https://api.myapp.com` |

### Example: headless Chrome on staging
```bash
mvn clean test -Dtest=UITestRunner \
  -Dbrowser=chrome \
  -Dheadless=true \
  -Denv=STAGING
```

### Example: Run UI tests with Playwright
```bash
mvn clean test -Dtest=UITestRunner \
  -Dexecution.engine=playwright \
  -Dheadless=true
```

---

## 📊 Reports

### Allure Report
```bash
# Generate and open
mvn allure:serve

# Or generate static site
mvn allure:report
open target/site/allure-maven-plugin/index.html
```

### ExtentReports
```
target/reports/ExtentReport.html
```

### Cucumber HTML Report
```
target/reports/ui-report.html
target/reports/api-report.html
```

### Logs
```
target/logs/automation.log
```

---

## ➕ Adding New Tests

### Add a new Page Object (Selenium)
```java
public class DashboardPage extends BasePage {
    private final By pageHeader = By.cssSelector("h1.dashboard");

    public DashboardPage(WebDriver driver) { super(driver); }

    public String getHeaderText() { return getText(pageHeader); }
}
```

### Add a new Page Object (Playwright)
```java
public class DashboardPage extends PlaywrightBasePage {
    public DashboardPage(Page page) { super(page); }

    public String getHeaderText() { return getText("h1.dashboard"); }
}
```

### Add a new API client
```java
public class UserApiClient extends RestAssuredClient {
    public Response getUser(int id) { return get("/users/" + id); }
}
```

### Add a new feature file
Create `src/test/resources/features/ui/dashboard.feature`:
```gherkin
@ui @dashboard
Feature: Dashboard

  @smoke
  Scenario: Dashboard header is displayed after login
    Given the user opens the login page
    When  the user enters username "tomsmith" and password "SuperSecretPassword!"
    And   the user clicks the login button
    Then  the dashboard header should say "Secure Area"
```

---

## 🏷️ Tag Strategy

| Tag | Purpose |
|-----|---------|
| `@ui` | All UI / browser tests |
| `@api` | All API tests |
| `@smoke` | Critical path – run on every build |
| `@regression` | Full regression suite |
| `@positive` | Happy path scenarios |
| `@negative` | Error / edge-case scenarios |
| `@screenshot` | Capture screenshot after every step |

---

## 🤝 Contributing
1. Create a feature branch: `git checkout -b feature/my-test`
2. Add feature file + step definitions
3. Ensure `mvn clean test -Dcucumber.filter.tags="@smoke"` passes
4. Open a pull request
