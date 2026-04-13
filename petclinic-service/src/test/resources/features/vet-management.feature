Feature: Vet Management
  As a petclinic administrator
  I want to manage veterinarians
  So that I can assign them to visits

  Scenario: Register a new vet
    Given I provide vet details with first name "Dr. Emily", last name "Carter", license "VET-001", email "emily@clinic.com", phone "5556660000"
    And the vet specialises in "SURGEON" and "DENTIST"
    When I register the vet
    Then the vet should be saved successfully
    And I should be able to retrieve the vet by id
    And the retrieved vet first name should be "Dr. Emily"
    And the retrieved vet last name should be "Carter"
    And the retrieved vet license number should be "VET-001"
    And the retrieved vet should have 2 specialities

  Scenario: Register a vet with a single speciality
    Given I provide vet details with first name "Dr. James", last name "Wilson", license "VET-002", email "james@clinic.com", phone "5557770000"
    And the vet specialises in "RADIOLOGIST"
    When I register the vet
    Then the vet should be saved successfully
    And the retrieved vet should have 1 specialities

  Scenario: List all vets paginated
    Given the following vets are registered:
      | firstName | lastName | license | email             | phone      | speciality  |
      | Dr. A     | Alpha    | VET-A01 | a@clinic.com      | 5001000001 | GENERAL     |
      | Dr. B     | Beta     | VET-B02 | b@clinic.com      | 5001000002 | SURGEON     |
      | Dr. C     | Gamma    | VET-C03 | c@clinic.com      | 5001000003 | NUTRITIONIST|
    When I request the first page of vets with page size 2
    Then the vet page should contain 2 vets
    And the vet page total elements should be at least 3

