# Architecture and flowcharts

This guide describes the Java/Maven API and web testing framework. The diagrams use Mermaid,
supported by GitHub and many Markdown viewers.

## Architecture

```mermaid
flowchart TD
    User["Developer or CI"] --> Maven["Maven and Surefire"]
    Maven --> TestNG["Filtered TestNG suite"]
    TestNG --> APItests["API methods: api.threads"]
    TestNG --> WEBtests["Web classes: web.threads"]
    APItests --> Client["FruitShopClient"]
    Client --> Rest["REST Assured"]
    Rest --> Service["Predic8 Fruit Shop API"]
    WEBtests --> Page["AutomationExercisePage"]
    WEBtests --> Driver["ChromeDriver"]
    WEBtests --> Video["Optional per-test FFmpeg recording"]
    Page --> Driver
    Driver --> Site["AutomationExercise"]
    Video --> Videos["target/test-videos"]
    Client --> Config["Config"]
    Page --> Config
    WEBtests --> Config
    Config --> Defaults["framework.properties"]
    Config --> Overrides["JVM system properties"]
    TestNG --> Reports["Surefire and TestNG reports"]
    TestNG --> AllureResults["Allure result files"]
    AllureResults --> AllureReport["Allure Maven report"]
    Spec["Vendored OpenAPI document"] --> APItests
```

- **Build and execution:** Maven resolves dependencies, compiles code, and invokes Surefire, which
  runs the filtered `src/test/resources/testng.xml` suite. API and web tests have independent thread
  limits; the `api` and `web` groups can be run separately or together.
- **API layer:** `FruitShopClient` constructs requests for the documented Fruit Shop operations.
  `FruitShopApiTest` checks positive responses and invalid inputs/resources, with TestNG groups for
  products, vendors, orders, customers, and API documentation. The OpenAPI 3.0.3 document is
  included at `docs/fruit-shop-api-openapi.yaml`.
- **Web layer:** The five `AutomationExercise*Test` classes split the 26 published scenarios into
  account, navigation, product, cart, and checkout areas. `AutomationExerciseTestBase` owns shared
  browser setup, cleanup, and test data helpers; `AutomationExercisePage` encapsulates locators,
  interactions, and explicit waits. Chrome is reused per test class, with cookies and browser
  storage cleared before each test. When enabled, FFmpeg records the X11 display to a separate MP4
  for each test method.
- **Configuration:** `Config` reads defaults from `framework.properties` and gives a JVM system
  property with the same name precedence.

## Test execution flow

```mermaid
flowchart TD
    Start["Run mvn test"] --> Build["Resolve dependencies and compile"]
    Build --> Select["Surefire selects TestNG groups"]
    Select --> API["API tests"]
    Select --> Web["Web tests"]
    API --> Check["TestNG records assertion results"]
    Web --> Video["Optional: record one MP4 per test"]
    Video --> Check
    Check --> Report["Write TestNG and Allure results under target"]
    Report --> Result{"Any failure?"}
    Result -->|No| Pass["Maven build succeeds"]
    Result -->|Yes| Fail["Maven build fails"]
```

By default both top-level groups run. Select an API resource with `-Dgroups=api-products`,
`api-vendors`, `api-orders`, `api-customers`, or `api-docs`; select a web area with
`-Dgroups=web-account`, `web-navigation`, `web-products`, `web-cart`, or `web-checkout`.
The category groups also belong to their `api` or `web` parent group. See the
[run instructions](../README.md#3-run-tests) for complete commands.

`api.threads` controls parallel API methods; `web.threads` controls parallel web classes, with a
separate Chrome session per class. Both default to `1`; increasing web threads opens more browser
sessions and may trigger rate limits on the public practice site.

Video recording is enabled in the GitHub Actions web job. It uses FFmpeg and Xvfb on a 1920×1080
display, writes files under `target/test-videos`, and uploads them as `web-test-videos` even when
tests fail. For local runs, set `-Dvideo.recording=true` on Linux with FFmpeg and an X11 display.
The recorder does not support Windows or macOS.

Each Maven test run removes previous Allure results and generated HTML before writing new results.
Use `mvn allure:serve` to generate and view the current Allure report, or open the TestNG report
under `target/surefire-reports`. Allure groups retries and may include configuration failures as
separate results; its status breakdown can therefore differ from TestNG's.

## API test flow

```mermaid
flowchart TD
    Start["FruitShopApiTest"] --> Case{"TestNG resource group"}
    Case -->|Products| Products["List, create, read, update, patch, delete, images"]
    Case -->|Vendors| Vendors["List, create, read, update, product associations"]
    Case -->|Orders| Orders["List, read, items, purchase, cancel"]
    Case -->|Customers| Customers["List, read, customer orders, create order"]
    Case -->|Docs| Docs["Overview, OpenAPI document, Swagger UI"]
    Products --> Client["FruitShopClient"]
    Vendors --> Client
    Orders --> Client
    Customers --> Client
    Docs --> Client
    Client --> Service["Predic8 Fruit Shop API"]
    Service --> Response["HTTP response"]
    Response --> Assert["Assert positive response or negative input/resource response"]
    Assert --> Result["TestNG records pass or failure"]
```

Create/update/order cases use disposable test data where the API allows it. The Fruit Shop API is a
public educational service that automatically resets its data. Image upload requires API Basic Auth;
the authenticated positive case runs when `api.upload.username` and `api.upload.password` are
provided. An unauthenticated upload rejection is covered without credentials.

## Web test flow

```mermaid
flowchart TD
    Start["Before each AutomationExercise*Test class"] --> Options["Read headless setting and configure Chrome"]
    Options --> Browser["Create ChromeDriver"]
    Browser --> Reset["Before each test: clear cookies and storage"]
    Reset --> Open["AutomationExercisePage opens the configured URL"]
    Open --> Case{"Published scenario"}
    Case -->|Accounts| Accounts["Register, login, logout, duplicate email, delete account"]
    Case -->|Catalog and cart| Catalog["Search, categories, brands, product details, cart"]
    Case -->|Checkout| Checkout["Addresses, order placement, payment, invoice"]
    Case -->|Other| Other["Contact, subscription, reviews, scrolling"]
    Accounts --> Cleanup["After method: remove test account"]
    Catalog --> Cleanup
    Checkout --> Cleanup
    Other --> Cleanup
    Cleanup --> Result["TestNG records pass or failure"]
    Result --> Close["After class: quit browser and remove temporary files"]
```

The account scenarios create unique synthetic accounts and delete them after use. Checkout uses
synthetic payment data. Cleanup is configured to run after failures, including when setup fails
after a driver was created.

## Configuration flow

```mermaid
flowchart TD
    Start["Code requests a configuration key"] --> Override{"System property supplied?"}
    Override -->|Yes| System["Use system property"]
    Override -->|No| Default["Use framework.properties default"]
    System --> Validate["Validate required value"]
    Default --> Validate
    Validate -->|Valid| Use["Use value in request or browser"]
    Validate -->|Missing or invalid| Fail["Report configuration error"]
```

| Property | Default | Purpose |
| --- | --- | --- |
| `api.threads` | `1` | Maximum API test methods run in parallel. |
| `web.threads` | `1` | Maximum web test classes run in parallel; each class uses a separate Chrome session. |
| `test.retries` | `0` | Maximum additional attempts for a failed API or web test method. Configuration failures and skips are not retried. |
| `api.baseUrl` | `https://api.predic8.de/shop/v2` | Fruit Shop API base URL used by `FruitShopClient`. |
| `api.docsUrl` | `https://api.predic8.de/api-docs/fruit-shop-api-v2-2-0` | OpenAPI document endpoint. |
| `api.swaggerUiUrl` | `https://api.predic8.de/api-docs/ui/fruit-shop-api-v2-2-0` | Swagger UI page. |
| `api.upload.username` | Not set | Optional Basic Auth username for positive product-image upload. |
| `api.upload.password` | Not set | Optional Basic Auth password for positive product-image upload. |
| `web.baseUrl` | `https://automationexercise.com` | URL opened by `AutomationExercisePage`. |
| `browser.headless` | `true` | Run Chrome without a visible window; accepts `true` or `false`. |
| `video.recording` | `false` | Record one Linux/X11 display video per web test with FFmpeg; disabled locally by default, enabled by the CI web job; accepts `true` or `false`. |
| `wait.seconds` | `10` | Positive explicit-wait timeout, in seconds, for page elements. |

The configuration values do not adapt the application-specific tests. For a different target,
update request paths and payloads or page locators and assertions as well.

## File-by-file guide

Paths are relative to `api-web-test-framework`.

| File | Purpose |
| --- | --- |
| `.gitignore` | Excludes Maven build output and local IntelliJ project files from Git. |
| `pom.xml` | Defines Java 21 compilation, dependencies, parallelism and retry defaults, and Allure configuration. |
| `src/test/resources/testng.xml` | Splits API and web execution into independently filtered TestNG tests with separate parallelism settings. |
| `src/test/resources/META-INF/services/org.testng.ITestNGListener` | Registers the retry listener for suite and individual-test runs. |
| `src/test/java/com/example/framework/retry/` | Retry listener and analyzer for failed test methods. |
| `README.md` | Explains prerequisites, commands, test targets, customization, reports, and troubleshooting. |
| `docs/architecture.md` | This architecture, flowchart, and file-reference guide. |
| `src/main/resources/framework.properties` | Holds the default API and website URLs, Chrome headless setting, and explicit-wait timeout. |
| `src/main/java/com/example/framework/config/Config.java` | Loads defaults, applies system-property overrides, and validates required settings, headless mode, and wait timeout. |
| `docs/fruit-shop-api-openapi.yaml` | Official OpenAPI 3.0.3 definition for the Fruit Shop API. |
| `src/main/java/com/example/framework/api/FruitShopClient.java` | Reusable client for the documented API operations. |
| `src/main/java/com/example/framework/web/AutomationExercisePage.java` | Page actions, locators, form helpers, and explicit waits for the practice site. |
| `src/test/java/com/example/framework/api/FruitShopApiTest.java` | Positive and negative API integration tests grouped by resource. |
| `src/test/java/com/example/framework/web/AutomationExerciseTestBase.java` | Shared browser lifecycle, session reset, and account helpers. |
| `src/test/java/com/example/framework/web/ScreenVideoRecorder.java` | Starts and stops an FFmpeg X11 recording for each web test method. |
| `src/test/java/com/example/framework/web/AutomationExerciseAccountTest.java` | Registration, login, logout, and duplicate-account scenarios (1–5). |
| `src/test/java/com/example/framework/web/AutomationExerciseNavigationTest.java` | Contact form, test-cases page, and scrolling scenarios (6–7, 25–26). |
| `src/test/java/com/example/framework/web/AutomationExerciseProductTest.java` | Product details, search, categories, brands, and reviews (8–9, 18–19, 21). |
| `src/test/java/com/example/framework/web/AutomationExerciseCartTest.java` | Subscription and cart scenarios (10–13, 17, 20, 22). |
| `src/test/java/com/example/framework/web/AutomationExerciseCheckoutTest.java` | Checkout, orders, address details, and invoice scenarios (14–16, 23–24). |

`target/` is generated by Maven and is not source code. Its `surefire-reports/` directory contains
the latest execution results.

## Adding tests for another application

```mermaid
flowchart TD
    Start["Choose an authorized API or website"] --> Type{"What are you testing?"}
    Type -->|API| API["Add a client with endpoint paths and payloads"]
    Type -->|Website| Web["Add page objects with locators and actions"]
    API --> Tests["Add independent TestNG tests and assertions"]
    Web --> Tests
    Tests --> Group["Assign api or web group"]
    Group --> Config["Set target URL and externalize real credentials"]
    Config --> Run["Run the selected group and inspect results"]
```

Keep application-specific assertions in tests, actions and locators in page objects, and HTTP request
construction in API clients. Do not commit real passwords, tokens, or personal data.
