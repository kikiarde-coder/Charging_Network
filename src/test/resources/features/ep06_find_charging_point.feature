@EP06
Feature: Find a charging point
  As a customer I want to see current tariffs and point availability before travelling.

  Background:
    Given an empty charging network

  @US06_1 @C4
  Scenario: Read AC and DC energy and parking tariffs
    Given station "Central" at "Road 1"
    And station tariffs "0.30,0.50,0.02,0.04"
    When the customer reads station tariffs
    Then the displayed tariffs are "0.30,0.50,0.02,0.04"

  @US06_1 @C4
  Scenario: Read a different station tariff before charging
    Given station "Central" at "Road 1"
    And station tariffs "0.40,0.65,0.03,0.06"
    When the customer reads station tariffs
    Then the displayed tariffs are "0.40,0.65,0.03,0.06"

  @US06_1 @C4
  Scenario: Do not advertise missing prices as free charging
    Given station "Central" at "Road 1"
    When the customer tries to read station tariffs
    Then the operation is rejected with "Tariffs have not been set"

  @US06_2 @C5
  Scenario: Browse stations with available and unavailable points
    Given two stations with tariffs and mixed point statuses
    When the customer lists stations
    Then the overview includes both stations, addresses, tariffs, modes and statuses

  @US06_2 @C5
  Scenario: Inspect a station with an out-of-order charging point
    Given two stations with tariffs and mixed point statuses
    When the customer lists stations
    Then station 2 point 1 is "OUT_OF_ORDER" and unavailable

  @US06_2 @C5
  Scenario: Browse an empty network
    When the customer lists stations
    Then the station overview is empty
