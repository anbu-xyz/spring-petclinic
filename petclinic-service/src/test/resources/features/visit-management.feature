Feature: Visit Management
  As a petclinic user
  I want to record visits for pets
  So that I can track a pet's medical history

  Scenario: Register a visit for a pet
    Given a registered owner "Visit" "OwnerTest" at "50 Clinic Rd", "Healthville", phone "5558880000"
    And the owner has a registered pet "Spot" of type "DOG" born on "2017-09-12"
    And a registered vet "Dr. Visit" "Tester" with license "VET-V01", email "visit@clinic.com", phone "5559990000" specialising in "GENERAL"
    When I register a visit on "2024-01-15" with description "Annual checkup" for the pet with the vet
    Then the visit should be saved successfully

  Scenario: Register multiple visits for the same pet
    Given a registered owner "MultiVisit" "Owner" at "60 History Ln", "Pastville", phone "5550000001"
    And the owner has a registered pet "Luna" of type "CAT" born on "2020-02-14"
    And a registered vet "Dr. History" "Recorder" with license "VET-H01", email "history@clinic.com", phone "5550000002" specialising in "SURGEON"
    When I register a visit on "2023-06-01" with description "Vaccination" for the pet with the vet
    And I register a visit on "2023-12-01" with description "Dental cleaning" for the pet with the vet
    Then 2 visits should have been recorded

  Scenario: Add a visit using the addVisit method
    Given a registered owner "AddVisit" "OwnerAlt" at "70 Alt Ave", "Altville", phone "5550000003"
    And the owner has a registered pet "Coco" of type "BIRD" born on "2021-05-20"
    And a registered vet "Dr. Alt" "Visitor" with license "VET-A01", email "alt@clinic.com", phone "5550000004" specialising in "DENTIST"
    When I add a visit on "2024-03-10" with description "Wing trim" for the pet with the vet
    Then the visit should be added successfully
