package uk.anbu.spring.sample.petclinic.bdd;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import uk.anbu.spring.sample.petclinic.dto.OwnerDto;
import uk.anbu.spring.sample.petclinic.service.PetClinicServiceFacade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class OwnerStepDefinitions {

    private final PetClinicServiceFacade facade = FacadeHolder.facade();

    private OwnerDto ownerInput;
    private Integer savedOwnerId;
    private OwnerDto retrievedOwner;
    private Page<OwnerDto> ownerPage;

    // --- Register a new owner ---

    @Given("I provide owner details with first name {string}, last name {string}, address {string}, city {string}, telephone {string}")
    public void iProvideOwnerDetails(String firstName, String lastName, String address, String city, String telephone) {
        ownerInput = OwnerDto.builder()
            .firstName(firstName)
            .lastName(lastName)
            .address(address)
            .city(city)
            .telephone(telephone)
            .build();
    }

    @When("I register the owner")
    public void iRegisterTheOwner() {
        savedOwnerId = facade.registerNewOwner(ownerInput);
    }

    @Then("the owner should be saved successfully")
    public void theOwnerShouldBeSavedSuccessfully() {
        assertNotNull(savedOwnerId, "Owner id must not be null after save");
    }

    @And("I should be able to retrieve the owner by id")
    public void iShouldBeAbleToRetrieveTheOwnerById() {
        retrievedOwner = facade.findOwnerById(savedOwnerId)
            .orElseThrow(() -> new AssertionError("Owner not found for id " + savedOwnerId));
    }

    @And("the retrieved owner first name should be {string}")
    public void theRetrievedOwnerFirstNameShouldBe(String expected) {
        assertEquals(expected, retrievedOwner.getFirstName());
    }

    @And("the retrieved owner last name should be {string}")
    public void theRetrievedOwnerLastNameShouldBe(String expected) {
        assertEquals(expected, retrievedOwner.getLastName());
    }

    @And("the retrieved owner address should be {string}")
    public void theRetrievedOwnerAddressShouldBe(String expected) {
        assertEquals(expected, retrievedOwner.getAddress());
    }

    @And("the retrieved owner city should be {string}")
    public void theRetrievedOwnerCityShouldBe(String expected) {
        assertEquals(expected, retrievedOwner.getCity());
    }

    @And("the retrieved owner telephone should be {string}")
    public void theRetrievedOwnerTelephoneShouldBe(String expected) {
        assertEquals(expected, retrievedOwner.getTelephone());
    }

    // --- Update an existing owner ---

    @Given("I have a registered owner with first name {string}, last name {string}, address {string}, city {string}, telephone {string}")
    public void iHaveARegisteredOwner(String firstName, String lastName, String address, String city, String telephone) {
        ownerInput = OwnerDto.builder()
            .firstName(firstName)
            .lastName(lastName)
            .address(address)
            .city(city)
            .telephone(telephone)
            .build();
        savedOwnerId = facade.registerNewOwner(ownerInput);
    }

    @When("I update the owner city to {string}")
    public void iUpdateTheOwnerCityTo(String newCity) {
        retrievedOwner = facade.findOwnerById(savedOwnerId).orElseThrow();
        OwnerDto updated = OwnerDto.builder()
            .eid(retrievedOwner.getEid())
            .firstName(retrievedOwner.getFirstName())
            .lastName(retrievedOwner.getLastName())
            .address(retrievedOwner.getAddress())
            .city(newCity)
            .telephone(retrievedOwner.getTelephone())
            .build();
        facade.updateOwner(updated);
        retrievedOwner = facade.findOwnerById(savedOwnerId).orElseThrow();
    }

    @Then("the updated owner city should be {string}")
    public void theUpdatedOwnerCityShouldBe(String expected) {
        assertEquals(expected, retrievedOwner.getCity());
    }

    @And("the updated owner first name should still be {string}")
    public void theUpdatedOwnerFirstNameShouldStillBe(String expected) {
        assertEquals(expected, retrievedOwner.getFirstName());
    }

    // --- Find owners by last name ---

    @When("I search for owners with last name {string}")
    public void iSearchForOwnersWithLastName(String lastName) {
        ownerPage = facade.findOwnerByLastName(lastName, PageRequest.of(0, 20));
    }

    @Then("I should find {int} owners with last name {string}")
    public void iShouldFindOwnersWithLastName(int count, String lastName) {
        assertTrue(ownerPage.getTotalElements() >= count,
            "Expected at least " + count + " owners but found " + ownerPage.getTotalElements());
    }
}

