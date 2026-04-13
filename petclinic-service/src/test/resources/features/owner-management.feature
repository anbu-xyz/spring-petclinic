Feature: Owner Management
  As a petclinic user
  I want to manage pet owners
  So that I can track owner information

  Scenario: Register a new owner
    Given I provide owner details with first name "John", last name "Doe", address "123 Main St", city "Springfield", telephone "5551234567"
    When I register the owner
    Then the owner should be saved successfully
    And I should be able to retrieve the owner by id
    And the retrieved owner first name should be "John"
    And the retrieved owner last name should be "Doe"
    And the retrieved owner address should be "123 Main St"
    And the retrieved owner city should be "Springfield"
    And the retrieved owner telephone should be "5551234567"

  Scenario: Update an existing owner
    Given I have a registered owner with first name "Jane", last name "Smith", address "456 Oak Ave", city "Shelbyville", telephone "5559876543"
    When I update the owner city to "Capital City"
    Then the updated owner city should be "Capital City"
    And the updated owner first name should still be "Jane"

  Scenario: Find owners by last name
    Given I have a registered owner with first name "Alice", last name "Wonderland", address "1 Rabbit Hole", city "Fantasy", telephone "5550001111"
    And I have a registered owner with first name "Bob", last name "Wonderland", address "2 Mad Hatter Ln", city "Fantasy", telephone "5550002222"
    When I search for owners with last name "Wonderland"
    Then I should find 2 owners with last name "Wonderland"

