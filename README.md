# Playwright Java Automation Framework – OrangeHRM

[![Playwright Java Tests](https://github.com/saurabhsinghtest/playwright-orangehrm-framework/actions/workflows/playwright-tests.yml/badge.svg)](https://github.com/saurabhsinghtest/playwright-orangehrm-framework/actions/workflows/playwright-tests.yml)

A UI test automation framework built with **Playwright for Java** and **TestNG**, targeting the public
[OrangeHRM demo](https://opensource-demo.orangehrmlive.com) application.

It shows how I structure a maintainable framework and run it the same way everywhere:
locally, in **Docker**, in **GitHub Actions**, and in **Jenkins**, with **Allure** reports
that include screenshots and Playwright traces for every failure.

> Personal learning and portfolio project. Not affiliated with OrangeHRM.

---

## Tech stack

| Area | Tools |
|---|---|
| Language | Java 21 |
| UI automation | Playwright for Java 1.61 |
| Test runner | TestNG 7.12, Maven Surefire |
| Assertions | Playwright web-first assertions, AssertJ |
| Reporting | Allure 3 (classic report), screenshots, Playwright traces |
| Logging | SLF4J + Logback |
| Containers | Docker (official Playwright Java image) |
| CI/CD | GitHub Actions, Jenkins |

## Key features

- **Page Object Model with fluent navigation** – actions return the next page, so tests read like user flows:
  `new LoginPage(page).open().loginAs(user, pass).openPim().clickAddEmployee()`
- **Web-first assertions** – page objects expose `Locator`s instead of booleans, so assertions auto-wait and retry (no `Thread.sleep`)
- **Stable locators** – role, label and placeholder locators first; helpers such as `fieldGroup(label)` and `formContaining(text)` for OrangeHRM's custom widgets
- **Thread-safe browser management** – `PlaywrightManager` keeps Playwright, Browser, Context and Page in `ThreadLocal`s and cleans them up safely
- **Failure diagnostics** – on failure, a full-page screenshot, the page URL and a Playwright trace are attached to the Allure report; traces are discarded for passing tests
- **Configuration without code changes** – every setting resolves from system property → environment variable → local file/default, and fails fast with a clear message if a required value is missing
- **No secrets in code** – credentials come from CI secrets, Jenkins credentials or a gitignored local file
- **Smoke and regression suites** – TestNG groups, selected with `-Dsuite=smoke|regression`
- **Unique test data** – `TestDataFactory` generates new employee data for every run

## Project structure

```
playwright-orangehrm-framework
├── .github/workflows/playwright-tests.yml   # GitHub Actions pipeline
├── Dockerfile / .dockerignore               # test image
├── Jenkinsfile                              # Jenkins pipeline
├── allurerc.mjs                             # Allure report configuration
├── pom.xml                                  # dependencies, Surefire suite selection
├── secrets.properties.example               # template for local credentials
└── src
    ├── main/java/com/saurabh/automation
    │   ├── config/TestConfig.java           # settings: -D → env var → file/default
    │   ├── core/PlaywrightManager.java      # browser lifecycle, tracing, failure capture
    │   ├── pages/                           # LoginPage, DashboardPage, PimPage,
    │   │                                    # AddEmployeePage, EmployeeDetailsPage
    │   └── testdata/                        # EmployeeData (record), TestDataFactory
    ├── main/resources/logback.xml
    └── test
        ├── java/com/saurabh/automation
        │   ├── base/BaseTest.java           # setup/teardown, Allure environment
        │   └── tests/{login,pim,smoke}/     # test classes
        └── resources
            ├── suites/testng-smoke.xml
            ├── suites/testng-regression.xml
            └── allure.properties
```

## Test coverage

| Area | Scenarios | In smoke |
|---|---|---|
| Login | valid login, invalid username/password, blank-field validation | valid login |
| Logout | logout returns to the login page | ✅ |
| PIM – Add Employee | add employee with generated data; required-field validation | add employee |
| Availability | login page opens | ✅ |

## Getting started

### Prerequisites
- Java 21
- Maven 3.9+
- (Optional) Docker, Node.js 18+ for the Allure CLI

### 1. Set credentials

The OrangeHRM demo uses the **public demo login shown on its login page** (`Admin` / `admin123`).
They are still read from configuration, never hard-coded in page objects.

```bash
cp secrets.properties.example secrets.properties   # file is gitignored
# then fill in:
# appUsername=Admin
# appPassword=admin123
```

Or use environment variables `APP_USERNAME` and `APP_PASSWORD`.

### 2. Run the tests

```bash
mvn test                                   # regression suite (default), headed Chromium
mvn test -Dsuite=smoke                     # smoke suite only
mvn test -Dsuite=smoke -Dbrowser=firefox   # chromium | firefox | webkit
mvn test -Dheadless=true                   # run without a visible browser
```

### Configuration

| Setting | System property | Environment variable | Default |
|---|---|---|---|
| Base URL | `baseUrl` | `BASE_URL` | OrangeHRM demo URL |
| Browser | `browser` | `BROWSER` | `chromium` |
| Headless | `headless` | `HEADLESS` | `false` |
| Username | `appUsername` | `APP_USERNAME` | from `secrets.properties` |
| Password | `appPassword` | `APP_PASSWORD` | from `secrets.properties` |
| Suite | `suite` | – | `regression` |

## Reports

Allure results are written to `target/allure-results`. Generate and open the report:

```bash
npx allure generate target/allure-results   # output: target/allure-report (single HTML file)
```

Then open `target/allure-report/index.html`. Failed tests include a screenshot, the page URL and a
Playwright trace (open it at [trace.playwright.dev](https://trace.playwright.dev) or with
`mvn exec:java -e -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="show-trace <file>.zip"`).

<!-- Add a dashboard screenshot here later, e.g. ![Allure report](docs/allure-dashboard.png) -->

## Run in Docker

The image is based on `mcr.microsoft.com/playwright/java`, pinned to the same Playwright version as `pom.xml`.

```bash
docker build -t orangehrm-tests .

# .env (gitignored) contains APP_USERNAME=... and APP_PASSWORD=...
docker run --rm --init --ipc=host --env-file .env \
  -v "$(pwd)/target:/tests/target" \
  orangehrm-tests mvn -B test -Dsuite=smoke
```

`--init` cleans up browser processes, `--ipc=host` gives Chromium enough shared memory, and the volume
brings reports back to the host.

## CI/CD

### GitHub Actions
- Runs on push to `main`/`develop`, pull requests to `main`, a weekday nightly schedule, and manually
- **Cross-browser matrix**: Chromium, Firefox, WebKit (`fail-fast: false`)
- **Smoke** on push/PR, **regression** on the nightly schedule
- Headed runs use Xvfb; a manual run can switch to headless
- Uploads the Allure report for every browser, plus screenshots and traces on failure
- A `notify` job emails a pass/fail summary with the reports attached
- Credentials come from repository secrets; the workflow token is read-only

### Jenkins
- Pipeline as code in `Jenkinsfile`
- Builds the Docker image, then runs the tests inside it
- Parameters for `SUITE` and `BROWSER`; nightly regression with `parameterizedCron`
- Credentials injected from the Jenkins credential store with `withCredentials`
- Always publishes Allure, archives screenshots/traces, and emails the result

## License

[MIT](LICENSE)
