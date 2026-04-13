Feature: Pet Management
  As a petclinic user
  I want to manage pets for owners
  So that I can track pet information

  Scenario: Register a new pet for an owner
    Given an owner exists with first name "PetOwner", last name "Test", address "10 Pet St", city "Petville", telephone "5551110000"
    When I register a pet named "Buddy" of type "DOG" born on "2019-06-15" for the owner
    Then the pet should be saved successfully
    And I should be able to retrieve the pet by id
    And the retrieved pet name should be "Buddy"
    And the retrieved pet type should be "DOG"

  Scenario: Find a pet by owner and name
    Given an owner exists with first name "FindPet", last name "Owner", address "20 Search Rd", city "Findtown", telephone "5552220000"
    And the owner has a pet named "Whiskers" of type "CAT" born on "2021-01-10"
    When I look up pet "Whiskers" for the owner
    Then the found pet name should be "Whiskers"
    And the found pet type should be "CAT"

  Scenario: List all pets for an owner
    Given an owner exists with first name "Multi", last name "PetOwner", address "30 Zoo Ln", city "Animalia", telephone "5553330000"
    And the owner has a pet named "Rex" of type "DOG" born on "2018-03-20"
    And the owner has a pet named "Mittens" of type "CAT" born on "2020-07-04"
    When I list all pets for the owner
    Then the pet list should contain 2 pets

  Scenario: Update a pet
    Given an owner exists with first name "Update", last name "PetTest", address "40 Change Ave", city "Updateville", telephone "5554440000"
    And the owner has a pet named "OldName" of type "BIRD" born on "2022-01-01"
    When I update the pet name to "NewName"
    Then the updated pet name should be "NewName"

