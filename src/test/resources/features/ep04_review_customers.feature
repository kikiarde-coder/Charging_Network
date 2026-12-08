@EP04
Feature: Review registered customers
  As an owner I want to list and search registered customers.
  Billing, top-ups and ledger entries are deferred to the transactional iteration.

  Background:
    Given an empty charging network
    And the following registered customers:
      | name | email | password |
      | Anna Berger | anna@example.test | DemoPass123! |
      | Ben Huber | ben@example.test | DemoPass123! |
      | Clara Wolf | clara@example.test | DemoPass123! |
      | David Steiner | david@example.test | DemoPass123! |
      | Eva Gruber | eva@example.test | DemoPass123! |

  @US04_1 @O7
  Scenario: List five registered customers
    When the owner lists customers
    Then the customer list contains 5 customers with the registered details
    And all customer identifiers are distinct

  @US04_1 @O7
  Scenario Outline: Search by a name or email fragment ignoring case
    When the owner searches customers for "<query>"
    Then the search returns only "<email>"
    Examples:
      | query | email |
      | ANNA | anna@example.test |
      | ben@EXAMPLE | ben@example.test |

  @US04_1 @O7
  Scenario: Search without a matching customer
    When the owner searches customers for "Nobody"
    Then the customer search is empty

  @US04_1 @O7
  Scenario: Clear the search to show all registered customers again
    When the owner searches customers for "   "
    Then the search contains 5 customers
