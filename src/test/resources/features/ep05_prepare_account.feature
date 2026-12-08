@EP05
Feature: Prepare customer account
  As a customer I want to register with name, email and password.
  Payment processing is outside the static Part 1 scope.

  Background:
    Given an empty charging network

  @US05_1 @C1
  Scenario: Register a new customer
    When a customer registers as "Anna Berger" with email "Anna@Example.test" and password "DemoPass123!"
    Then the new customer is "Anna Berger" with email "anna@example.test" and zero balance
    And there is 1 registered customer
    And the customer description contains the registered name and email

  @US05_1 @C1
  Scenario: Reject a duplicate email ignoring case and surrounding spaces
    Given customer "Anna" with email "anna@example.test" and password "DemoPass123!"
    When a customer tries to register as "Other" with email " ANNA@example.test " and password "OtherPass123!"
    Then the operation is rejected with "Email is already registered"
    And there is 1 registered customer

  @US05_1 @C1
  Scenario Outline: Reject incomplete or invalid registration
    When a customer tries to register as "<name>" with email "<email>" and password "<password>"
    Then the operation is rejected with "<error>"
    And there is 0 registered customer
    Examples:
      | name | email | password | error |
      |      | anna@example.test | DemoPass123! | Customer name is required |
      | Anna | invalid | DemoPass123! | Invalid email |
      | Anna | anna@example.test | | Password is required |
