package org.umontpellier.m2info.steps;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.*;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.umontpellier.m2info.pages.LoginPage;
import org.umontpellier.m2info.pages.ProductPage;
import org.umontpellier.m2info.utils.DriverManager;

import java.util.List;
import java.util.Map;

/**
 * Product Step Definitions - Adapted for Read/Write scenarios
 */
public class ProductSteps {

    private final WebDriver driver;
    private final ProductPage productPage;
    private final LoginPage loginPage;

    public ProductSteps() {
        this.driver = DriverManager.getDriver();
        this.productPage = new ProductPage(driver);
        this.loginPage = new LoginPage(driver);
    }

    // ========== GIVEN (Preconditions) ==========

    @Given("the user is on the Product Management page")
    public void userIsOnProductPage() {
        driver.get(DriverManager.getBaseUrl());
    }

    @Given("the user is logged in with the id {string}")
    public void userIsLoggedIn(String userId) {
        loginPage.loginAs(userId);
        Assert.assertTrue(productPage.isUserLoggedIn(),
                "User should be logged in with ID: " + userId);
    }

    @Given("the following products exist via the UI:")
    public void productsExistViaUI(DataTable dataTable) {
        List<Map<String, String>> products = dataTable.asMaps();

        // First, display all products to check what exists
        System.out.println("Checking existing products...");
        productPage.clickDisplayProducts();

        for (Map<String, String> product : products) {
            String id = product.get("id");
            String name = product.get("name");
            String price = product.get("price");
            String expirationDate = product.get("expirationDate");

            System.out.println("Checking product: " + id);

            // Check if product already exists
            if (productPage.isProductListed(id)) {
                System.out.println("Product " + id + " already exists. Skipping creation.");
                continue;
            }

            // Product doesn't exist, so create it
            System.out.println("Adding product: " + id);

            // Click add product button
            productPage.clickAddProduct();

            // Fill the form
            productPage.fillProductForm(id, name, price, expirationDate);

            // Submit the form
            productPage.submitForm();

            // Refresh the product list to show the newly added product
            System.out.println("Refreshing product list...");
            productPage.clickDisplayProducts();

            // Wait for the product to appear and verify
            boolean appeared = productPage.waitForProductToAppear(id, 10);

            Assert.assertTrue(appeared,
                    "Failed to create Product " + id + " - it did not appear in the table after creation.");

            System.out.println("Product " + id + " successfully created and verified");
        }

        System.out.println("All products verified/created successfully");
    }

    // ========== WHEN (Actions) ==========

    @When("the user clicks on {string}")
    public void userClicksOn(String action) {
        if ("Display Products".equals(action)) {
            productPage.clickDisplayProducts();
        } else {
            throw new IllegalArgumentException("Unknown action: " + action);
        }
    }

    @When("the user searches for product ID {string}")
    public void userSearchesForProductId(String productId) {
        productPage.searchProduct(productId);
    }

    @When("the user adds a product with:")
    public void userAddsProduct(DataTable dataTable) {
        Map<String, String> product = dataTable.asMaps().getFirst();

        productPage.clickAddProduct();
        productPage.fillProductForm(
                product.get("id"),
                product.get("name"),
                product.get("price"),
                product.get("expirationDate")
        );
        productPage.submitForm();

        // Refresh to show the new product
        productPage.clickDisplayProducts();
    }

    @When("the user deletes product with ID {string}")
    public void userDeletesProduct(String productId) {
        productPage.searchProduct(productId);
        productPage.clickDeleteProduct();
        productPage.confirmDeletion();

        // Wait for deletion to complete
        productPage.waitForProductToDisappear(productId, 5);

        // Refresh the list
        productPage.clickDisplayProducts();
    }

    @When("the user updates product {string} with:")
    public void userUpdatesProduct(String productId, DataTable dataTable) {
        Map<String, String> updates = dataTable.asMaps().getFirst();

        productPage.searchProduct(productId);
        productPage.clickEditProduct();
        productPage.updateProductForm(
                updates.get("name"),
                updates.get("price"),
                updates.get("expirationDate")
        );
        productPage.submitForm();

        // Refresh to show the updated product
        productPage.clickDisplayProducts();
    }

    @When("the user filters products with minimum price {double}")
    public void userFiltersProductsWithMinPrice(Double threshold) {
        productPage.filterByPriceAbove(String.valueOf(threshold));
    }

    // ========== THEN (Assertions) ==========

    @Then("the product list contains {string}")
    @Then("the product list shows {string}")
    @Then("the product {string} is visible in the list")
    @Then("the product {word} is visible in the list")
    public void productListShows(String productName) {
        Assert.assertTrue(productPage.isProductNameDisplayed(productName),
                "Product Name '" + productName + "' should be displayed in the list");
    }

    @Then("the product list does not contain {string}")
    @Then("the product {string} is not visible in the list")
    @Then("the product {word} is not visible in the list")
    public void productListDoesNotContain(String productName) {
        Assert.assertFalse(productPage.isProductNameDisplayed(productName),
                "Product Name '" + productName + "' should NOT be visible in the list");
    }

    @Then("the price shown is {string}")
    public void priceShownIs(String expectedPrice) {
        String actualPrice = productPage.getDisplayedPrice();

        // Normalize both prices to handle format differences (e.g., "3" vs "3.00")
        String normalizedActual = normalizePrice(actualPrice);
        String normalizedExpected = normalizePrice(expectedPrice);

        Assert.assertEquals(normalizedActual, normalizedExpected,
                "Price should be " + expectedPrice + " but was " + actualPrice);
    }

    @Then("the price shown for {string} is {string}")
    public void priceShownForProductIs(String productId, String expectedPrice) {
        String actualPrice = productPage.getProductPrice(productId);

        // Normalize both prices to handle format differences (e.g., "3" vs "3.00")
        String normalizedActual = normalizePrice(actualPrice);
        String normalizedExpected = normalizePrice(expectedPrice);

        Assert.assertEquals(normalizedActual, normalizedExpected,
                "Price for " + productId + " should be " + expectedPrice + " but was " + actualPrice);
    }

    @Then("the expiration date shown is {string}")
    public void expirationDateShownIs(String expectedDate) {
        String actualDate = productPage.getDisplayedExpirationDate();
        Assert.assertEquals(actualDate, expectedDate,
                "Expiration date should be " + expectedDate);
    }

    // ========== Helper Methods ==========

    /**
     * Helper method to normalize price strings for comparison
     */
    private String normalizePrice(String price) {
        if (price == null || price.isEmpty()) {
            return "0.00";
        }

        try {
            // Parse as double and format to 2 decimal places
            double priceValue = Double.parseDouble(price.trim());
            return String.format("%.2f", priceValue);
        } catch (NumberFormatException e) {
            // If parsing fails, return as-is
            return price;
        }
    }
}