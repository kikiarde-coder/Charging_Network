@EP01
Feature: Manage EV charging network
  As an owner I want to add and view stations and charging points.
  New stations may be configured incrementally; the supplied network has 2-5 points each.

  Background:
    Given an empty charging network

  @US01_1 @O1
  Scenario: Add and list ten stations with their charging points
    When the owner configures the following stations:
      | name | address | modes |
      | Wien Mitte | Landstrasser Hauptstrasse 1, Wien | AC,DC |
      | Wien Nord | Prager Strasse 10, Wien | AC,AC,DC |
      | Wien West | Huetteldorfer Strasse 20, Wien | AC,AC,DC,DC |
      | Graz Zentrum | Herrengasse 5, Graz | AC,AC,AC,DC,DC |
      | Linz Zentrum | Landstrasse 12, Linz | AC,DC |
      | Salzburg Nord | Linzer Bundesstrasse 30, Salzburg | AC,DC,DC |
      | Innsbruck Ost | Amraser Strasse 40, Innsbruck | AC,AC,DC,DC |
      | Klagenfurt See | Villacher Strasse 50, Klagenfurt | AC,AC,AC,DC,DC |
      | St Poelten | Mariazeller Strasse 60, St Poelten | AC,DC |
      | Bregenz Hafen | Seestrasse 7, Bregenz | AC,AC,DC |
    Then the network contains 10 stations
    And every station has between 2 and 5 charging points
    And all station identifiers are distinct
    And all configured station details and point modes are retained

  @US01_1 @O1
  Scenario: View a network before any station has been added
    When the owner lists stations
    Then the station overview is empty

  @US01_1 @O1
  Scenario Outline: Reject incomplete station details
    When the owner tries to add station "<name>" at "<address>"
    Then the operation is rejected with "<error>"
    And the network contains 0 stations
    Examples:
      | name | address | error |
      |      | Road 1  | Station name is required |
      | Site |         | Address is required |

  @US01_2 @O2
  Scenario: Add both AC and DC charging points
    Given station "Central" at "Road 1"
    When the owner adds an "AC" charging point
    And the owner adds a "DC" charging point
    Then the station has point modes "AC,DC"
    And both points have distinct identifiers and are available
    And the station and charging point descriptions contain their details

  @US01_2 @O2
  Scenario: Do not add a sixth charging point
    Given station "Central" at "Road 1"
    And the station has 5 AC charging points
    When the owner tries to add a "DC" charging point
    Then the operation is rejected with "A station supports at most 5 charging points"
    And the station still has 5 charging points

  @US01_2 @O2
  Scenario: Reject an unsupported charging mode
    Given station "Central" at "Road 1"
    When the owner tries to add a "FAST" charging point
    Then the operation is rejected with "Unsupported charging mode"
    And the station still has 0 charging points
