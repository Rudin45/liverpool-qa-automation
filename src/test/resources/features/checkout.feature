@authenticated @functional @F01
Feature: Authenticated shopping journey
  Scenario: Add all six requested products and reach checkout safely
    Given I have an authenticated test account with an empty bag
    When I add one product from each requested category
      | BOTAS     |
      | MOCASINES |
      | PERFUME   |
      | LENOVO    |
      | SONY      |
      | XBOX      |
    Then the bag contains exactly the six selected products with one unit each
    When I proceed from the bag to the pre-payment checkout
    Then the automated flow stops without submitting an order
