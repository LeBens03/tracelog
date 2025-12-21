@regression
Feature: Product Management
  As a user
  I want to manage products via the UI
  So that I can maintain a product catalog

  Background:
    Given the user is on the Product Management page
    And the user is logged in with the id "1"
    And the following products exist via the UI:
      | id   | name  | price | expirationDate |
      | P001 | Apple | 2.50  | 2025-12-31     |
      | P002 | Milk  | 1.20  | 2025-01-15     |
      | P003 | Bread | 0.90  | 2024-12-20     |

  @smoke @read
  Scenario: Display all products
    When the user clicks on "Display Products"
    Then the product list contains "Apple"
    And the product list contains "Milk"
    And the product list contains "Bread"

  @smoke @read
  Scenario: Search for existing product by ID
    When the user searches for product ID "P003"
    Then the product list shows "Bread"
    And the price shown is "0.90"
    And the expiration date shown is "2024-12-20"

  @smoke @write
  Scenario: Add a new valid product
    When the user adds a product with:
      | id   | name   | price | expirationDate |
      | P004 | Cheese | 5.80  | 2025-02-28     |
    Then the product list contains "Cheese"

  @smoke @write
  Scenario: Delete existing product
    When the user deletes product with ID "P002"
    Then the product list does not contain "Milk"

  @smoke @write
  Scenario: Update existing product
    When the user updates product "P001" with:
      | name         | price | expirationDate |
      | Golden Apple | 3.00  | 2026-01-15     |
    Then the product list shows "Golden Apple"
    And the price shown for "P001" is "3.00"

  @read @parameterized
  Scenario Outline: Filter products by price
    When the user filters products with minimum price <threshold>
    Then the product <included_product> is visible in the list
    And the product <excluded_product> is not visible in the list

    Examples:
      | threshold | included_product | excluded_product |
      | 2.00      | Apple            | Milk             |
      | 1.00      | Milk             | Bread            |