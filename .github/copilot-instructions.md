# Copilot Instructions for QA Automation Testing Project

## Project Overview
This is a **Selenium-based web scraping and testing automation project** (rajratan43-ME_QA_XSCRAPE_DATA) that:
- Scrapes data from [scrapethissite.com](https://www.scrapethissite.com/pages/) (Hockey Teams, Oscar Films)
- Uses TestNG for test execution and reporting
- Filters and stores scraped data in JSON format
- Follows strict code quality standards (Checkstyle, WebDriverWait usage)

## Architecture & Key Components

### Test Structure (`src/test/java/demo/`)
- **TestCases.java**: Main test class with @Test methods (testCase01, testCase02, etc.)
- **Wrappers.java**: Reusable Selenium wrapper methods with 10-second WebDriverWait
- **JsonUtil.java**: Jackson-based utility for writing data to JSON files

### Critical Patterns

#### 1. **Selenium Wrapper Pattern** (Required for all element interactions)
All element interactions must use `Wrappers` class methods with explicit waits:
```java
Wrappers wrappers = new Wrappers(driver);
wrappers.click(By.xpath("...")); // Auto-waits for clickable
String text = wrappers.getText(By.xpath("...")); // Auto-waits for visibility
```
**Why**: Prevents flaky tests and ensures elements are ready before interaction.

#### 2. **XPath-based Locator Strategy**
- Use XPath (not CSS selectors) for all element location
- Template-based pagination XPath: `"//a[normalize-space()='%s']"` with String.format()
- Relative XPaths for child elements: `.//td[contains(@class,'name')]` (note leading dot)

#### 3. **Data Collection Loop Pattern**
Typical workflow for multi-page scraping:
1. Navigate to page
2. Wait for table rows with `wrappers.waitForAllElements(locator)`
3. Iterate rows: extract child elements with `getText(WebElement parent, By childLocator)`
4. Filter data (e.g., winPct < 0.40)
5. Add to ArrayList<Map<String, Object>>
6. Use JsonUtil.writeToJsonFile() to persist

#### 4. **JSON Output Format**
Always include `epochTime` timestamp and filter criteria:
```java
Map<String, Object> teamData = new HashMap<>();
teamData.put("epochTime", System.currentTimeMillis());
teamData.put("teamName", teamName);
teamData.put("winPercentage", winPct);
```

## Build & Test Commands

### Build
```bash
./gradlew build
```

### Run All Tests
```bash
./gradlew test
```

### Scripts
- **Windows**: `run_platform_assesment.bat`
- **Unix/Mac**: `run_platform_assesment.sh`

### Test Reports
Generated in `build/reports/tests/test/` (HTML + TestNG XML)

## Code Quality Requirements

### Assessment Criteria (from INSTRUCTIONS.json)
- **Minimum 3 comments** (not enforced but expected)
- **Minimum 1 WebDriverWait** use (critical - never use Thread.sleep())
- **Maximum 20 Thread.sleep() statements** (avoid; use explicit waits)
- **Minimum 3 System.out.println()** for logging test flow

### Checkstyle Validation
- Tool: Gradle Checkstyle plugin (runs on tests only)
- Config: `__CRIO__/checkstyle.xml`
- Report: `build/reports/checkstyle/test.xml`

## Browser Setup

### Key Driver Configuration (BeforeTest method)
```java
ChromeOptions options = new ChromeOptions();
LoggingPreferences logs = new LoggingPreferences();
logs.enable(LogType.BROWSER, Level.ALL);
logs.enable(LogType.DRIVER, Level.ALL);
options.setCapability("goog:loggingPrefs", logs);
options.addArguments("--remote-allow-origins=*");
// Selenium Manager auto-downloads ChromeDriver (no manual setup needed)
```

## Dependencies
- **Selenium**: 4.21.0 (with auto-managed ChromeDriver via Selenium Manager)
- **TestNG**: 6.9.10
- **Jackson**: 2.17.1 (JSON serialization)

## Common Patterns to Follow

### Page Navigation
```java
driver.get("https://www.scrapethissite.com/pages/");
wrappers.click(By.xpath("//a[contains(text(),'Hockey Teams')]"));
```

### Pagination
```java
for(int page=1; page<=4; page++){
    if(page > 1) {
        By pageLocator = By.xpath(String.format("//a[normalize-space()='%s']", page));
        wrappers.click(pageLocator);
    }
    // Process page content
}
```

### Type Conversion
Hockey data uses typed fields (year as int, winPct as double):
```java
int year = Integer.parseInt(wrappers.getText(row, By.xpath(".//td[contains(@class,'year')]")));
double winPct = Double.parseDouble(wrappers.getText(row, By.xpath(".//td[contains(@class,'pct')]")));
```

## File Organization
- Test classes: `src/test/java/demo/`
- Output files (JSON): Root directory (e.g., `hockey-team-data.json`)
- Never commit generated files: `build/`, `*.json` output

## Debugging Tips
- Check logs: `build/reports/tests/test/` for test failures
- Browser logs auto-enabled (see driver configuration)
- Use `System.out.println()` at key checkpoints
