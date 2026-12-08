@EP03
Feature: Monitor EV charging network
  As an owner I want to view all sites, points, current tariffs and statuses.

  Background:
    Given an empty charging network

  @US03_1 @O6
  Scenario: View all configured station details
    Given two stations with tariffs and mixed point statuses
    When the owner lists stations
    Then the overview includes both stations, addresses, tariffs, modes and statuses

  @US03_1 @O6
  Scenario: View an empty network
    When the owner lists stations
    Then the station overview is empty
