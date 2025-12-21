package org.umontpellier.m2info.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Product Page Object - Complete implementation
 * Contains all methods for product management interactions
 */
public class ProductPage {

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final WebDriverWait shortWait;

    // Locators - Adjust these to match your actual HTML
    private final By displayProductsBtn = By.cssSelector("[data-testid='btn-display-products']");
    private final By addProductBtn = By.cssSelector("[data-testid='btn-add-product']");
    private final By searchInput = By.cssSelector("[data-testid='search-product-id']");
    private final By searchBtn = By.cssSelector("[data-testid='btn-search']");
    private final By filterPriceInput = By.cssSelector("[data-testid='price-filter']");
    private final By filterBtn = By.cssSelector("[data-testid='btn-filter']");

    // Product list
    private final By productList = By.cssSelector("[data-testid^='product-row-']");
    private final By productName = By.cssSelector("[data-testid='col-name']");
    private final By productPrice = By.cssSelector("[data-testid='col-price']");
    private final By productExpiration = By.cssSelector("[data-testid='col-expiration']");

    // Form fields
    private final By productIdInput = By.cssSelector("[data-testid='form-input-id']");
    private final By productNameInput = By.cssSelector("[data-testid='form-input-name']");
    private final By productPriceInput = By.cssSelector("[data-testid='form-input-price']");
    private final By productExpirationInput = By.cssSelector("[data-testid='form-input-date']");
    private final By submitBtn = By.cssSelector("[data-testid='btn-form-submit']");
    private final By cancelBtn = By.cssSelector("[data-testid='btn-form-cancel']");

    // Action buttons
    private final By editBtn = By.cssSelector("[data-testid='btn-edit']");
    private final By deleteBtn = By.cssSelector("[data-testid='btn-delete']");

    // Messages

    // Form modal/container
    private final By formModal = By.cssSelector("[data-testid='product-form'], .modal, .form-container");

    public ProductPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        this.shortWait = new WebDriverWait(driver, Duration.ofSeconds(3));
    }

    // ========== Navigation Methods ==========

    public void clickDisplayProducts() {
        wait.until(ExpectedConditions.elementToBeClickable(displayProductsBtn)).click();
        // Wait for products to load
        waitForLoadingToFinish();
    }

    public void clickAddProduct() {
        wait.until(ExpectedConditions.elementToBeClickable(addProductBtn)).click();
        // Wait for form to appear
        wait.until(ExpectedConditions.visibilityOfElementLocated(productIdInput));
    }

    // ========== Search Methods ==========

    public void searchProduct(String productId) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(searchInput));
        driver.findElement(searchInput).clear();
        driver.findElement(searchInput).sendKeys(productId);
        driver.findElement(searchBtn).click();
        // Wait for search results
        waitForLoadingToFinish();
    }

    public void filterByPriceAbove(String minPrice) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(filterPriceInput));
        driver.findElement(filterPriceInput).clear();
        driver.findElement(filterPriceInput).sendKeys(minPrice);
        driver.findElement(filterBtn).click();
        // Wait for filter results
        waitForLoadingToFinish();
    }

    // ========== Form Methods ==========

    public void fillProductForm(String id, String name, String price, String expiration) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(productIdInput));

        if (id != null && !id.isEmpty()) {
            driver.findElement(productIdInput).clear();
            driver.findElement(productIdInput).sendKeys(id);
        }

        if (name != null && !name.isEmpty()) {
            driver.findElement(productNameInput).clear();
            driver.findElement(productNameInput).sendKeys(name);
        }

        if (price != null && !price.isEmpty()) {
            driver.findElement(productPriceInput).clear();
            driver.findElement(productPriceInput).sendKeys(price);
        }

        if (expiration != null && !expiration.isEmpty()) {
            driver.findElement(productExpirationInput).clear();
            driver.findElement(productExpirationInput).sendKeys(expiration);
        }
    }

    public void updateProductForm(String name, String price, String expiration) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(productNameInput));

        if (name != null) {
            driver.findElement(productNameInput).clear();
            driver.findElement(productNameInput).sendKeys(name);
        }

        if (price != null) {
            driver.findElement(productPriceInput).clear();
            driver.findElement(productPriceInput).sendKeys(price);
        }

        if (expiration != null) {
            driver.findElement(productExpirationInput).clear();
            driver.findElement(productExpirationInput).sendKeys(expiration);
        }
    }

    public void submitForm() {
        wait.until(ExpectedConditions.elementToBeClickable(submitBtn)).click();

        // Wait for form to close
        waitForFormToClose();
    }

    /**
     * Wait for the form/modal to close after submission
     */
    public void waitForFormToClose() {
        try {
            // Wait for the form inputs to disappear
            shortWait.until(ExpectedConditions.invisibilityOfElementLocated(productIdInput));

            // Additional small wait for any animations
            Thread.sleep(300);
        } catch (TimeoutException e) {
            // Form might have closed already
            System.out.println("ℹ️ Form already closed or not found");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // ========== Action Methods ==========

    public void clickEditProduct() {
        wait.until(ExpectedConditions.elementToBeClickable(editBtn)).click();
        // Wait for form to appear
        wait.until(ExpectedConditions.visibilityOfElementLocated(productNameInput));
    }

    public void clickDeleteProduct() {
        wait.until(ExpectedConditions.elementToBeClickable(deleteBtn)).click();
    }

    public void confirmDeletion() {
        try {
            wait.until(ExpectedConditions.alertIsPresent());
            driver.switchTo().alert().accept();
            // Wait for deletion to complete
            Thread.sleep(500);
        } catch (Exception e) {
            // No alert present, maybe a confirm button
            System.out.println("No alert found, assuming direct deletion");
        }
    }

    /**
     * Wait for product to disappear after deletion
     */
    public void waitForProductToDisappear(String productId, int timeoutSeconds) {
        try {
            WebDriverWait customWait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
            By productRow = By.cssSelector("[data-testid='product-row-" + productId + "']");
            customWait.until(ExpectedConditions.invisibilityOfElementLocated(productRow));
        } catch (TimeoutException e) {
            System.out.println("ℹ️ Product disappearance timeout (may already be gone)");
        }
    }

    // ========== Verification Methods ==========

    public int getProductCount() {
        try {
            waitForLoadingToFinish();
            List<WebElement> products = driver.findElements(productList);
            return products.size();
        } catch (Exception e) {
            return 0;
        }
    }

    public boolean isProductDisplayed(String productId) {
        try {
            By productRow = By.cssSelector("[data-testid='product-row-" + productId + "']");
            wait.until(ExpectedConditions.visibilityOfElementLocated(productRow));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean isProductNameDisplayed(String name) {
        try {
            // First wait for loading to finish
            waitForLoadingToFinish();

            String xpathExpression = String.format("//td[@data-testid='col-name' and contains(text(), '%s')]", name);
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(xpathExpression)));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public String getDisplayedPrice() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(productPrice))
                    .getText()
                    .replace("€", "")
                    .replace("$", "")
                    .trim();
        } catch (Exception e) {
            return "";
        }
    }

    public String getDisplayedExpirationDate() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(productExpiration))
                    .getText()
                    .trim();
        } catch (Exception e) {
            return "";
        }
    }

    public String getProductPrice(String productId) {
        try {
            // First approach: try with data-product-id attribute
            By priceLocator = By.cssSelector(
                    String.format("[data-testid='product-row-%s'] [data-testid='col-price']", productId)
            );
            WebElement priceElement = wait.until(ExpectedConditions.visibilityOfElementLocated(priceLocator));
            return priceElement.getText()
                    .replace("€", "")
                    .replace("$", "")
                    .trim();
        } catch (Exception e) {
            System.err.println("⚠️ Could not find price for product: " + productId);
            return "";
        }
    }

    // ========== Message Methods ==========

    // ========== Login Methods ==========

    public boolean isUserLoggedIn() {
        try {
            // Check if we can see the product management elements
            wait.until(ExpectedConditions.visibilityOfElementLocated(addProductBtn));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // ========== Loading & Waiting Methods ==========

    /**
     * Checks if the loading spinner is gone.
     * Crucial before checking if a product exists.
     */
    public void waitForLoadingToFinish() {
        try {
            // Wait for loading indicator to appear first (if it exists)
            shortWait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//*[contains(@class, 'loading') or contains(@class, 'spinner') or contains(text(), 'Loading')]")
            ));
        } catch (TimeoutException e) {
            // Loading didn't appear, that's fine
        }

        try {
            // Then wait for it to disappear
            wait.until(ExpectedConditions.invisibilityOfElementLocated(
                    By.xpath("//*[contains(@class, 'loading') or contains(@class, 'spinner') or contains(text(), 'Loading')]")
            ));
        } catch (TimeoutException e) {
            // No loading indicator found, proceed
        }

        // Small buffer to ensure DOM is stable
        try {
            Thread.sleep(200);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Checks if a product is currently listed in the table using data-testid.
     * Uses findElements() to avoid throwing an exception if not found.
     *
     * IMPORTANT: This should be called AFTER ensuring products are displayed
     */
    public boolean isProductListed(String productId) {
        // 1. Ensure any loading is finished
        waitForLoadingToFinish();

        // 2. Check for the element using the list size check
        List<WebElement> rows = driver.findElements(
                By.cssSelector("[data-testid='product-row-" + productId + "']")
        );

        boolean found = !rows.isEmpty();

        if (found) {
            System.out.println("✓ Product " + productId + " found in table");
        } else {
            System.out.println("✗ Product " + productId + " NOT found in table");
        }

        return found;
    }

    /**
     * Waits for the product to appear (used AFTER adding/updating)
     * Uses explicit wait with custom timeout
     */
    public boolean waitForProductToAppear(String productId) {
        return waitForProductToAppear(productId, 10);
    }

    /**
     * Waits for the product to appear with custom timeout
     */
    public boolean waitForProductToAppear(String productId, int timeoutSeconds) {
        try {
            WebDriverWait customWait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
            By productRow = By.cssSelector("[data-testid='product-row-" + productId + "']");

            System.out.println("⏳ Waiting for product " + productId + " to appear...");

            customWait.until(ExpectedConditions.presenceOfElementLocated(productRow));

            // Additional check for visibility
            customWait.until(ExpectedConditions.visibilityOfElementLocated(productRow));

            System.out.println("✓ Product " + productId + " appeared successfully");
            return true;

        } catch (TimeoutException e) {
            System.err.println("✗ Timeout: Product " + productId + " did not appear within " + timeoutSeconds + " seconds");

            // Debug: print all visible products
            List<WebElement> allProducts = driver.findElements(productList);
            System.err.println("   Current products in table: " + allProducts.size());
            for (WebElement product : allProducts) {
                System.err.println("   - " + product.getAttribute("data-testid"));
            }

            return false;
        }
    }
}