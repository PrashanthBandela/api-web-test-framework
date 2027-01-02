# API + Web Test Framework

### Browser automation and API testing with clear, maintainable test examples

[![Java 21](https://img.shields.io/badge/Java-21-007396?logo=openjdk&logoColor=white)](https://adoptium.net/)
[![Maven 3.8+](https://img.shields.io/badge/Maven-3.8%2B-C71A36?logo=apachemaven&logoColor=white)](https://maven.apache.org/)
[![Selenium 4.55.0](https://img.shields.io/badge/Selenium-4.55.0-43B02A?logo=selenium&logoColor=white)](https://www.selenium.dev/)
[![REST Assured 7.0.1](https://img.shields.io/badge/REST_Assured-7.0.1-4B32C3)](https://rest-assured.io/)
[![TestNG 7.13.0](https://img.shields.io/badge/TestNG-7.13.0-EF6C00)](https://testng.org/)
[![API and web tests](https://github.com/PrashanthBandela/selenium-rest-assured-test-framework/actions/workflows/api-web-tests.yml/badge.svg)](https://github.com/PrashanthBandela/selenium-rest-assured-test-framework/actions/workflows/api-web-tests.yml)
[![GitHub Pages](https://img.shields.io/badge/GitHub%20Pages-Allure%20report-222?logo=github)](https://prashanthbandela.github.io/selenium-rest-assured-test-framework/)

<div align="center">

### [View the live API and web report](https://prashanthbandela.github.io/selenium-rest-assured-test-framework/)

</div>

---

A Java test project combining positive and negative REST Assured checks for the Fruit Shop API with
Selenium automation for all 26 published AutomationExercise scenarios, built with Maven and TestNG.

See [Architecture and flowcharts](docs/architecture.md) for diagrams, test flows, and an explanation
of every source and configuration file.

---

## Software used and installation

| Software | What it does here | Install |
| --- | --- | --- |
| Java 21 | Language and compilation target. | Install a JDK from [Eclipse Temurin](https://adoptium.net/temurin/releases/), configure `JAVA_HOME` and `PATH`, then verify with `java -version`; see [Prerequisites](#1-prerequisites). |
| Maven 3.8+ | Dependency management and build. | Install from the [Maven guide](https://maven.apache.org/install.html), add `bin` to `PATH`, and verify with `mvn -version`. Maven downloads the test libraries declared in `pom.xml`. |
| TestNG 7.13.0 | Test framework and API/web test groups. | Managed by Maven; downloaded on the first `mvn test`. |
| Selenium WebDriver 4.55.0 | Browser automation for web tests. | Managed by Maven. Install [Google Chrome](https://www.google.com/chrome/); Selenium Manager obtains a matching ChromeDriver when needed. |
| REST Assured 7.0.1 with JSON path GPath | HTTP requests, API testing, and JSON response assertions. | Managed by Maven; no separate installer is needed. |
| Jackson 2.23.1 | JSON serialization for API request bodies. | Managed by Maven; no separate installer is needed. |
| Chrome and Selenium Manager | Browser execution and automatic ChromeDriver management. | Install Chrome; Selenium Manager is included with Selenium and manages the driver. |
| Maven Surefire 3.5.2 | Runs TestNG tests and generates test reports. | Managed by Maven through `pom.xml`. |
| Allure TestNG 2.35.6 and Allure Maven 2.18.0 | Generate the classic Allure Report 2 interface alongside TestNG's report. | Managed by Maven through `pom.xml`. |
| Predic8 Fruit Shop API | Public REST API described by the included OpenAPI 3.0.3 specification. | No local install; tests require network access to the API. |
| AutomationExercise | Public practice e-commerce site used by the browser scenarios. | No local install; tests require network access to the site. |

---

## Architecture

```mermaid
flowchart LR
    Maven["Maven / Surefire"] --> TestNG["TestNG groups"]
    TestNG --> APITest["FruitShopApiTest (API resource groups)"]
    TestNG --> WebTests["AutomationExercise*Test classes"]
    APITest --> Client["FruitShopClient"]
    Client --> Rest["REST Assured"]
    Rest --> API["Predic8 Fruit Shop API"]
    WebTests --> Page["AutomationExercisePage"]
    Page --> Selenium["Selenium WebDriver"]
    Selenium --> Browser["Chrome"]
    Browser --> Site["AutomationExercise"]
    Client --> Config["Config"]
    Page --> Config
    Config --> Properties["framework.properties / JVM properties"]
```

The API tests cover the Fruit Shop API's documented operations with positive and negative cases.
The web suite automates all 26 scenarios published by AutomationExercise. Tests use disposable
account data and remove accounts they create. `Config` provides shared settings with JVM
properties taking precedence over `framework.properties`. The filtered TestNG suite runs the
`api` and `web` groups; Maven writes reports under `target/surefire-reports`.

| Path | Responsibility |
| --- | --- |
| `src/main/java/.../api/FruitShopClient.java` | Reusable requests for all documented Fruit Shop API operations. |
| `src/main/java/.../web/AutomationExercisePage.java` | AutomationExercise page actions, locators, and explicit waits. |
| `src/main/java/.../config/Config.java` | Configuration loading and validation. |
| `src/main/resources/framework.properties` | Default target URLs and browser settings. |
| `pom.xml` | Maven dependencies, test execution, and Allure report configuration. |
| `src/test/java/.../api/FruitShopApiTest.java` | Positive and negative API integration cases, grouped by API resource. |
| `src/test/java/.../web/AutomationExerciseTestBase.java` | Shared browser lifecycle, session reset, and account helpers. |
| `src/test/java/.../web/AutomationExerciseAccountTest.java` | Registration, login, logout, and duplicate-account cases (1–5). |
| `src/test/java/.../web/AutomationExerciseNavigationTest.java` | Contact form, test-cases page, and scrolling scenarios (6–7, 25–26). |
| `src/test/java/.../web/AutomationExerciseProductTest.java` | Product details, search, categories, brands, and reviews (8–9, 18–19, 21). |
| `src/test/java/.../web/AutomationExerciseCartTest.java` | Subscriptions and cart scenarios (10–13, 17, 20, 22). |
| `src/test/java/.../web/AutomationExerciseCheckoutTest.java` | Checkout, orders, addresses, and invoice scenarios (14–16, 23–24). |
| `docs/fruit-shop-api-openapi.yaml` | Vendored OpenAPI 3.0.3 definition for the Fruit Shop API. |
| `docs/architecture.md` | Detailed diagrams, execution flows, and file reference. |

---

## 1. Prerequisites

- JDK 21 or later and Maven 3.8 or later on `PATH`.
- Google Chrome for web tests. Selenium Manager obtains a matching ChromeDriver when needed.
- Network access to Maven Central and the test targets.

Install a [Java JDK](https://adoptium.net/temurin/releases/) and
[Maven](https://maven.apache.org/install.html) if needed, then open a new
PowerShell window and verify:

```powershell
java -version
mvn -version
```

If either command is not recognized, add its installation's `bin` directory to `PATH` and reopen
PowerShell. Set `JAVA_HOME` to the JDK directory if Maven cannot find Java. The first run downloads
Maven dependencies; install [Google Chrome](https://www.google.com/chrome/) for web tests. Selenium
Manager obtains a matching ChromeDriver when needed.

---

## 2. Open the project directory

From the repository root in PowerShell:

```powershell
cd .\selenium-rest-assured-test-framework
```

Or open `selenium-rest-assured-test-framework` as a Maven project in your IDE and use its terminal.

---

## 3. Run tests

Run both API and web examples:

```powershell
mvn test
```

Run all API tests or all web tests; use a category group for a focused run:

```powershell
mvn test "-Dgroups=api"
mvn test "-Dgroups=web"
mvn test "-Dgroups=web" "-Dbrowser.headless=false"
mvn test "-Dgroups=api-products"
mvn test "-Dgroups=api-vendors"
mvn test "-Dgroups=api-orders"
mvn test "-Dgroups=api-customers"
mvn test "-Dgroups=api-docs"
mvn test "-Dgroups=web-account"
mvn test "-Dgroups=web-products"
mvn test "-Dgroups=web-cart"
mvn test "-Dgroups=web-checkout"
mvn test "-Dgroups=web-navigation"
```

API category groups are `api-products`, `api-vendors`, `api-orders`, `api-customers`, and
`api-docs` (overview/OpenAPI/Swagger UI checks). Each API test also belongs to `api`, so
`-Dgroups=api` runs every API category. Web cases are split across account, navigation, product,
cart, and checkout classes/groups; each also belongs to `web`, so `-Dgroups=web` runs all 26.

Run one class or one method:

```powershell
mvn test "-Dtest=FruitShopApiTest"
mvn test "-Dtest=AutomationExerciseAccountTest"
mvn test "-Dtest=AutomationExerciseAccountTest#testCase01RegisterUser"
```

API methods and web classes can run concurrently with separate thread limits:

```powershell
mvn test "-Dgroups=api" "-Dapi.threads=4"
mvn test "-Dgroups=web" "-Dweb.threads=2"
mvn test "-Dapi.threads=4" "-Dweb.threads=2"
```

Both thread counts default to `1` for predictable runs against the public services. `api.threads`
controls parallel API methods; `web.threads` controls parallel web test classes, each with its own
Chrome session. Increase web concurrency gradually because AutomationExercise may rate-limit traffic.

Failed test methods can be retried by setting the maximum number of additional attempts:

```powershell
mvn test "-Dtest.retries=1"
```

`test.retries` must be a non-negative integer and defaults to `0` in `pom.xml` (disabled); it applies
to API and web tests. TestNG
reruns the whole failed method, including its per-method setup and cleanup; configuration failures
and skipped tests are not retried. Retrying state-changing tests can create duplicate data if an
earlier attempt changed the remote service before failing. Reports retain the failed attempts;
a test that still fails after its retries fails the build. Run the isolated retry mechanism checks
with `mvn test "-Dtest=RetryMechanismTest"`.
Run the isolated home-page recovery checks with
`mvn test "-Dtest=HomePageRecoveryTest" "-Dwait.seconds=1"`.

The default test selection includes the `api` and `web` TestNG groups. The API and web suite sections
run concurrently; tests inside them use their respective thread limits. Web tests clear downloads,
cookies, and browser storage before each case and reuse Chrome for the class; headless mode is enabled by
default. An authenticated image-upload case is skipped unless `api.upload.username` and
`api.upload.password` are supplied as JVM properties. Browser or driver setup failures are
reported as test failures, not skipped. The APIs, website, and driver downloads require internet
access and may occasionally be unavailable. If the home page does not load, it is requested once
more; a second failure is reported normally. Home-page setup failures also capture browser evidence.

---

## 4. View results

Each Maven test run creates TestNG results and Allure results for the selected tests. The classic
Allure Report 2 interface groups cases under API and web feature labels; failed browser tests include a screenshot and
the current page URL as attachments. To generate and open the **Allure report**, run:

```powershell
mvn allure:serve
```

This starts a local server; press `Ctrl+C` to stop it. The first report generation downloads the
Allure command-line runtime, so it requires internet access. Alternatively, run
`mvn allure:report` to generate files under `target\site\allure-maven-plugin`; serve those files over
HTTP to view them.

To open the **TestNG report**:

```powershell
Start-Process .\target\surefire-reports\index.html
```

TestNG XML results are in `target\surefire-reports\testng-results.xml`; raw Allure results are in
`target\allure-results`. A new Maven test run replaces the previous results and removes the previous
generated Allure report. Generate it again after the run. A filtered run reports only its selected
tests. Allure groups retries under one test and may show configuration failures separately, so its
status breakdown can differ from Maven's.

### GitHub Actions and published report

[Run the API and web tests workflow](https://github.com/PrashanthBandela/selenium-rest-assured-test-framework/actions/workflows/api-web-tests.yml)
manually via **Actions → API and web tests → Run workflow**. The
`integration-tests` matrix runs the API and web groups in separate jobs using Java 21; only
the web job requires Chrome. Both use the `integration`
environment; configure any required environment approvals in GitHub. It does
not supply image-upload credentials, so that optional test is skipped.

The jobs upload available TestNG and raw Allure results as `api-test-results`
and `web-test-results`, including after test failure. The
web job records each browser test as an MP4 and uploads the files as the
`web-test-videos` artifact, including after test failure. Videos cover the browser
display during each test and cleanup; API tests do not produce videos. The web job
uses FFmpeg with a 1920×1080 Xvfb display and runs with one web class at a time.
The `generate-allure-report` job combines available results and uploads
`api-web-allure-report`. The
`deploy-allure-report` job publishes a successfully generated report from a
default-branch manual run, even if tests fail. The published report is available
at [GitHub Pages](https://prashanthbandela.github.io/selenium-rest-assured-test-framework/).
Each Pages upload uses a run-attempt-specific artifact name so deployments can be retried without
confusing it with an earlier upload.
Before the first deployment, enable
**Settings → Pages → Build and deployment → Source: GitHub Actions**.
Reports can contain request data, browser details, and attachments; Pages may
be public, so publish only non-sensitive test results. These tests modify shared
services, and failed or interrupted runs may leave test data behind.

---

## Test targets

- [Predic8 Fruit Shop API](https://api.predic8.de/api-docs/ui/fruit-shop-api-v2-2-0) documents
  products, vendors, orders, and customers. Its public educational API permits test writes and
  resets its data automatically. The OpenAPI document is also included at
  `docs/fruit-shop-api-openapi.yaml`.
- [AutomationExercise](https://automationexercise.com/test_cases) is a public practice storefront.
  The web tests create unique test accounts and delete them after account-based scenarios. Payment
  details are synthetic test values.

---

## Adapt it

Defaults are in `src/main/resources/framework.properties`. Override target URLs or browser
settings with JVM system properties, for example:

```powershell
mvn test "-Dgroups=api" "-Dapi.baseUrl=https://your-api.example"
mvn test "-Dgroups=web" "-Dweb.baseUrl=https://your-site.example" "-Dwait.seconds=15"
mvn test "-Dgroups=api" "-Dapi.upload.username=..." "-Dapi.upload.password=..."
```

Changing a URL alone does not adapt the target-specific assertions, endpoint paths, locators, or
credentials:
replace those for your application. Only test systems you are authorized to use.

Add API request methods under `src/main/java/com/example/framework/api`, page objects under
`web`, and TestNG tests under the corresponding `src/test/java` packages. Mark test methods with
`@Test(groups = "api")` or `@Test(groups = "web")` to include them in the commands above.
Keep credentials outside source control, and avoid logging secrets or personal data.

---

## Troubleshooting

- **`mvn` or `java` not found:** install the missing tool and update `PATH` as described above.
- **No web videos generated:** recording is enabled in the GitHub Actions web job. For local
  recording, use Linux with FFmpeg and an X11 display, and set `-Dvideo.recording=true`; the
  recorder writes one MP4 per web test under `target/test-videos`.
- **Dependency or driver download fails:** check network access and any organization proxy settings.
  Selenium Manager needs a compatible ChromeDriver and Chrome installed on the machine.
- **A test fails:** check that its target is reachable; public sites can change or be
  unavailable. Inspect the terminal and report for the failing assertion or setup error.
- **Your application's test fails after changing the URL:** update the relevant endpoint, payload,
  page locators, credentials, and assertions to match that application.
