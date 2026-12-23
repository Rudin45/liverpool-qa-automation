@public
Feature: Product discovery on Liverpool
  Background:
    Given I open Liverpool as a guest

  @functional @F02
  Scenario Outline: Navigate to a product from the requested category
    When I search for and open a product from "<category>"
    Then the product detail matches the requested category

    Examples:
      | category  |
      | BOTAS     |
      | MOCASINES |
      | PERFUME   |
      | LENOVO    |
      | SONY      |
      | XBOX      |

  @negative @N01
  Scenario: Unknown search must not claim a matching product
    When I search for "zzqaaut20261222sinresultados"
    Then the catalog has no product title matching "zzqaaut20261222sinresultados"

  @negative @N02
  Scenario: A new guest session has an empty bag
    When I open the shopping bag
    Then the bag is empty

  @edge @E01
  Scenario: Minimum product quantity is one
    When I search for and open a product from "BOTAS"
    Then the product quantity cannot decrease below one

  @edge @E02
  Scenario: Quantity can be increased and restored
    When I search for and open a product from "BOTAS"
    Then I can change quantity from one to two and back to one
