package demo;

import org.openqa.selenium.By;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

import java.io.File;
import java.sql.Time;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.logging.Level;
// import io.github.bonigarcia.wdm.WebDriverManager;
import demo.wrappers.Wrappers;
import test.java.demo.utils.JsonUtil;

import java.util.List;
import java.util.Map;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import java.time.Duration;



public class TestCases {
    ChromeDriver driver;

    /*
     * TODO: Write your tests here with testng @Test annotation. 
     * Follow `testCase01` `testCase02`... format or what is provided in instructions
     */

     
    /*
     * Do not change the provided methods unless necessary, they will help in automation and assessment
     */
    @BeforeTest
    public void startBrowser()
    {
        System.setProperty("java.util.logging.config.file", "logging.properties");

        // NOT NEEDED FOR SELENIUM MANAGER
        // WebDriverManager.chromedriver().timeout(30).setup();

        ChromeOptions options = new ChromeOptions();
        LoggingPreferences logs = new LoggingPreferences();

        logs.enable(LogType.BROWSER, Level.ALL);
        logs.enable(LogType.DRIVER, Level.ALL);
        options.setCapability("goog:loggingPrefs", logs);
        options.addArguments("--remote-allow-origins=*");

        System.setProperty(ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY, "build/chromedriver.log"); 

        driver = new ChromeDriver(options);

        driver.manage().window().maximize();
    }

    @AfterTest
    public void endTest()
    {
        driver.close();
        driver.quit();

    }
    
    @Test
    public void testCase01(){
        //Test scenario:
        //Scrape hockey teams with Win % < 40% across first 4 pages
        // and store the results in a JSON file

        

        System.out.println("Started TestCase 01.");

        Wrappers wrappers = new Wrappers(driver);
        final String OUTPUT_FILE = "hockey-team-data.json";

        //Step 1: Navigate to the Hockey Teams page
        driver.get("https://www.scrapethissite.com/pages/");
        WebDriverWait explicitWait = new WebDriverWait(driver, Duration.ofSeconds(10));
        explicitWait.until(ExpectedConditions.urlContains("scrapethissite"));


        wrappers.click(By.xpath("//a[contains(text(),'Hockey Teams')]"));
        
        System.out.println("url is "+driver.getCurrentUrl());
        System.out.println("Navigated to Hockey Teams page");

        // Locator for all team rows in the table
        By tableRowsLocator = By.xpath("//tr[contains(@class,'team')]");

        // Xpath tempalte for pagination links (1, 2, ,3 ,4)
        String pageXpathTemplate = "//a[normalize-space()='%s']";

       //Collection to store filtered team data across all pages
       List<Map<String, Object>> hockeyData = new ArrayList<>();

       //Step 2: Iterate through exactly 4 pages as per requirements 
       System.out.println("Starting data extraction for Hockey Teams");
       for(int page=1; page <=4; page++){

            //Page 1 is already loaded; click page links only for page > 1
            if (page > 1) {
                By pageLocator = By.xpath(String.format(pageXpathTemplate, page));
                wrappers.click(pageLocator);
            }

            //Wait for the table rows to be present after page navigation
            wrappers.waitForAllElements(tableRowsLocator);
            List<WebElement> rows = wrappers.findElements(tableRowsLocator);
            
            //Step 3: Iterate through each team rwo on the current page
            for(WebElement row : rows){

                String teamName = wrappers.getText(
                    row, By.xpath(".//td[contains(@class,'name')]")
                );

                int year = Integer.parseInt(
                    wrappers.getText(row, By.xpath(".//td[contains(@class,'year')]"))
                );

                double winPct = Double.parseDouble(
                    wrappers.getText(row, By.xpath(".//td[contains(@class,'pct')]"))
                );

                //Collect only teams with Win % less than 40%
                if(winPct < 0.40){
                    Map<String, Object> teamData = new HashMap<>();
                    teamData.put("epochTime", System.currentTimeMillis());
                    teamData.put("teamName", teamName);
                    teamData.put("year", year);
                    teamData.put("winPercentage", winPct);

                    hockeyData.add(teamData);
                }
            }
        
        }
        System.out.println("Completed Hockey Teams data collection");
        System.out.println("Collected records: " + hockeyData.size());

        //Step 4: Save collected data from Array list to JSON file
        JsonUtil.writeToJsonFile(OUTPUT_FILE, hockeyData);

        System.out.println("Ended TestCase 01.");
    }

    @Test
    public void testCase02() throws InterruptedException{
        File outputDir = new File("output");
        if (!outputDir.exists()) {
            outputDir.mkdirs();
        }

        System.out.println("Started TestCase 02.");

        Wrappers wrappers = new Wrappers(driver);
        final String OUTPUT_FILE = "output/oscar-winner-data.json";

        // Step 1: Navigate to the Oscar Winning Films page
        driver.get("https://www.scrapethissite.com/pages/");
        WebDriverWait explicitWait = new WebDriverWait(driver, Duration.ofSeconds(10));
        explicitWait.until(ExpectedConditions.urlContains("scrapethissite"));

        wrappers.click(By.xpath("//a[contains(text(),'Oscar Winning Films:')]"));
        System.out.println("Navigated to Oscar Winning Films page");

        System.out.println("url is " + driver.getCurrentUrl());

        String filmXpathTemplate = "//a[normalize-space()='%s']";
        By tableRowsLocator = By.xpath("//tr[@class='film']");
        List<Map<String, Object>> oscarData = new ArrayList<>();

        // Step 2: Iterate through years
        System.out.println("Starting Oscar film data extraction");
        for (int year = 2015; year > 2009; year--) {

            int filmCount = 0;

            By yearLocator = By.xpath(String.format(filmXpathTemplate, year));
            wrappers.click(yearLocator);

            wrappers.waitForAllElements(tableRowsLocator);
            Thread.sleep(2000);
            List<WebElement> rows = wrappers.findElements(tableRowsLocator);

            // Step 3: Collect top 5 valid films
            for (WebElement row : rows) {

                if (filmCount == 5) {
                    break;
                }

                String title = wrappers.getText(
                    row, By.className("film-title")
                );

                String nominationsText = wrappers.getText(
                    row, By.className("film-nominations")
                );

                String awardsText = wrappers.getText(
                    row, By.className("film-awards")
                );

                if (nominationsText.isEmpty() || awardsText.isEmpty()) {
                    continue;
                }

                int nominations = Integer.parseInt(nominationsText);
                int awards = Integer.parseInt(awardsText);

                boolean isWinner = wrappers.isElementPresent(
                    row, By.cssSelector("td.film-best-picture i")
                );

                Map<String, Object> filmData = new HashMap<>();
                filmData.put("title", title);
                filmData.put("nominations", nominations);
                filmData.put("awards", awards);
                filmData.put("isWinner", isWinner);
                filmData.put("year", year);
                filmData.put("epochTime", System.currentTimeMillis());

                oscarData.add(filmData);
                filmCount++;
            }

            System.out.println(year + " -> collected films: " + filmCount);
        }
        System.out.println("Completed Oscar film data collection");
        System.out.println("Ended TestCase 02.");

        // Step 4: Persist data and validate output
        JsonUtil.writeToJsonFile(OUTPUT_FILE, oscarData);

        File jsonFile = new File(OUTPUT_FILE);

        Assert.assertTrue(jsonFile.exists(),
            "Oscar winner JSON file was not created");

        Assert.assertTrue(jsonFile.length() > 0,
            "Oscar winner JSON file is empty");
    }

}


