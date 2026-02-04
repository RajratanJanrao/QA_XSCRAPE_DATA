package demo.wrappers;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import org.openqa.selenium.WebDriver;

public class Wrappers {
    /*
     * Write your selenium wrappers here
     */
    private WebDriver driver;
    private WebDriverWait wait;

    public Wrappers(WebDriver driver){
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }
    public void click( By locator){
        WebElement element = wait.until(
            ExpectedConditions.elementToBeClickable(locator)
        );

        element.click();
        System.out.println("Clicked on Element.");
    }

    public String getText(By locator){

        WebElement element = wait.until(
            ExpectedConditions.visibilityOfElementLocated(locator)
        );
        String text = element.getText().trim();
        System.out.println(text);
        return text;
    }

    public void waitForElementVisible(By locator){
        wait.until(ExpectedConditions.visibilityOfElementLocated(locator));

    }

    public List<WebElement> findElements(By locator){
        wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        return driver.findElements(locator);
    }

    public String getText(WebElement parent, By childLocator){
        //find child element inside parent
        String text = parent.findElement(childLocator).getText().trim();
        //return trimmer text
        return text;
    }

    public void waitForAllElements (By locator){
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(locator));
    }

    //Best picture winner
    public boolean isElementPresent(WebElement parent, By childLocator){
        //If the list is not empty, return true
        return !parent.findElements(childLocator).isEmpty();
    }

}
