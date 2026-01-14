package tests;



import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.*;

import java.time.Duration;
import java.util.List;

public class AmazonWristWatchTest {

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeTest
    public void setUp() {
        // Set driver path if needed:
        // System.setProperty("webdriver.chrome.driver", "path/to/chromedriver");
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    @Test
    public void wristWatchAssignmentTest() throws Exception {

        // 1. Open Amazon India
        System.out.println("Step 1: Open Amazon India");
        driver.get("https://www.amazon.in/");
        Thread.sleep(3000);

        // 2. Search for "Wrist Watches"
        System.out.println("Step 2: Search for 'Wrist Watches'");
        WebElement searchBox = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("twotabsearchtextbox")));
        searchBox.clear();
        searchBox.sendKeys("Wrist Watches");
        searchBox.submit();
        Thread.sleep(4000);

        // 3. Apply filters

        // Display Type: Analogue (clickable text)
        System.out.println("Step 3: Apply Display Type = Analogue");
        clickByText("Analogue");
        Thread.sleep(3000);

        // Band Material: Leather (clickable text)
        System.out.println("Step 3: Apply Band Material = Leather");
        clickByText("Leather");
        Thread.sleep(3000);

        // Brand: Titan (clickable text)
        System.out.println("Step 3: Apply Brand = Titan");
        clickByText("Titan");
        Thread.sleep(3000);

        // Discount: 25% Off or more (direct text, not checkbox)
        System.out.println("Step 3: Apply Discount = 25% Off or more");
        clickByPartialText("25% Off or more");
        Thread.sleep(3000);

        // Price Range: 6000 - 8000 (slider)
        System.out.println("Step 3: Apply Price Range slider = 6000 - 8000");
        setPriceSlider(6000, 8000);
        Thread.sleep(5000);

        // 4. Get all products from first search result page
        System.out.println("Step 4: Collect all products");
        List<WebElement> products = wait.until(
                ExpectedConditions.presenceOfAllElementsLocatedBy(
                        By.xpath("//div[@data-component-type='s-search-result']")));

        boolean productFound = false;

        // 5. Find FIRST product with price between 6000 and 8000 and print details
        System.out.println("Step 5: Find first matching product and print details");
        for (WebElement product : products) {
            try {
                // Price: class="a-price-whole"
                WebElement priceElement = product.findElement(
                        By.xpath(".//span[@class='a-price-whole']"));
                String priceText = priceElement.getText()
                        .replace(",", "")
                        .replace(".", "")
                        .trim();

                if (priceText.isEmpty()) {
                    continue;
                }

                int price = Integer.parseInt(priceText);
                if (price < 6000 || price > 8000) {
                    continue;
                }

                // MRP: class="a-size-small a-color-secondary aok-align-center basisPrice"
                WebElement mrpElement = product.findElement(
                        By.xpath(".//span[contains(@class,'a-size-small') " +
                                "and contains(@class,'a-color-secondary') " +
                                "and contains(@class,'aok-align-center') " +
                                "and contains(@class,'basisPrice')]"));

                String mrpText = mrpElement.getText()
                        .replace("₹", "")
                        .replace(",", "")
                        .trim();

                if (mrpText.isEmpty()) {
                    continue;
                }

                int mrp = Integer.parseInt(mrpText);

                // Calculate Percentage Discount
                int discountPercent = ((mrp - price) * 100) / mrp;

                // 6. Print output in console
                System.out.println("===== Extracted First Product =====");
                System.out.println("Price               : ₹" + price);
                System.out.println("MRP                 : ₹" + mrp);
                System.out.println("Percentage Discount : " + discountPercent + "%");
                System.out.println("==================================");

                productFound = true;
                break;

            } catch (NoSuchElementException | NumberFormatException e) {
                // If price or mrp not found/parsable, skip this product
            }
        }

        if (!productFound) {
            System.out.println("No product found between ₹6000 and ₹8000.");
        }
    }

    // Click exact visible text (for Analogue, Leather, Titan etc.)
    private void clickByText(String text) {
        try {
            WebElement element = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.xpath("//span[@class='a-size-base a-color-base' and text()='" + text + "']")));
            element.click();
            System.out.println("Clicked filter text: " + text);
        } catch (Exception e) {
            System.out.println("Could not click filter text: " + text);
        }
    }

    // Click partial text (for "25% Off or more" etc.)
    private void clickByPartialText(String partialText) {
        try {
            WebElement element = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.xpath("//span[@class='a-size-base a-color-base' and contains(text(),'" + partialText + "')]")));
            element.click();
            System.out.println("Clicked filter text (partial): " + partialText);
        } catch (Exception e) {
            System.out.println("Could not click filter text (partial): " + partialText);
        }
    }

    // Handle price slider using its min/max input boxes linked to the slider
    private void setPriceSlider(int min, int max) {
        try {
            // These IDs are bound to the slider; fill them and submit
            WebElement minInput = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.id("p_36/range-slider_slider-item_lower-bound-slider")));
            WebElement maxInput = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.id("p_36/range-slider_slider-item_upper-bound-slider")));

            minInput.clear();
            minInput.sendKeys(String.valueOf(min));

            maxInput.clear();
            maxInput.sendKeys(String.valueOf(max));
            maxInput.sendKeys(Keys.ENTER);

            System.out.println("Price slider set: " + min + " - " + max);
        } catch (Exception e) {
            System.out.println("Price slider elements not found. Price filter may not be applied.");
        }
    }

    @AfterTest
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
        System.out.println("Test finished. Browser closed.");
    }
}
