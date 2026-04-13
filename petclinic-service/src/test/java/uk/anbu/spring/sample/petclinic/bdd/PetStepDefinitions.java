package uk.anbu.spring.sample.petclinic.bdd;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import uk.anbu.spring.sample.petclinic.dto.OwnerDto;
import uk.anbu.spring.sample.petclinic.dto.PetDto;
import uk.anbu.spring.sample.petclinic.model.Pet;
import uk.anbu.spring.sample.petclinic.service.PetClinicServiceFacade;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class PetStepDefinitions {

    private final PetClinicServiceFacade facade = FacadeHolder.facade();

    private Integer ownerId;
    private Integer petId;
    private PetDto retrievedPet;
    private PetDto foundPet;
    private List<PetDto> petList;

    // --- helpers ---

    private Integer ensureOwner(String firstName, String lastName, String address, String city, String telephone) {
        OwnerDto owner = OwnerDto.builder()
            .firstName(firstName)
            .lastName(lastName)
            .address(address)
            .city(city)
            .telephone(telephone)
            .build();
        return facade.registerNewOwner(owner);
    }

    // --- Register a new pet ---

    @Given("an owner exists with first name {string}, last name {string}, address {string}, city {string}, telephone {string}")
    public void anOwnerExists(String firstName, String lastName, String address, String city, String telephone) {
        ownerId = ensureOwner(firstName, lastName, address, city, telephone);
    }

    @When("I register a pet named {string} of type {string} born on {string} for the owner")
    public void iRegisterAPetForTheOwner(String name, String type, String birthDate) {
        PetDto pet = PetDto.builder()
            .ownerId(ownerId)
            .name(name)
            .type(Pet.PetType.of(type))
            .birthDate(LocalDate.parse(birthDate))
            .build();
        petId = facade.registerNewPet(pet);
    }

    @Then("the pet should be saved successfully")
    public void thePetShouldBeSavedSuccessfully() {
        assertNotNull(petId, "Pet id must not be null after save");
    }

    @And("I should be able to retrieve the pet by id")
    public void iShouldBeAbleToRetrieveThePetById() {
        retrievedPet = facade.findPetById(petId)
            .orElseThrow(() -> new AssertionError("Pet not found for id " + petId));
    }

    @And("the retrieved pet name should be {string}")
    public void theRetrievedPetNameShouldBe(String expected) {
        assertEquals(expected, retrievedPet.getName());
    }

    @And("the retrieved pet type should be {string}")
    public void theRetrievedPetTypeShouldBe(String expected) {
        assertEquals(expected, retrievedPet.getType().code());
    }

    // --- Find pet by owner and name ---

    @And("the owner has a pet named {string} of type {string} born on {string}")
    public void theOwnerHasAPet(String name, String type, String birthDate) {
        PetDto pet = PetDto.builder()
            .ownerId(ownerId)
            .name(name)
            .type(Pet.PetType.of(type))
            .birthDate(LocalDate.parse(birthDate))
            .build();
        petId = facade.registerNewPet(pet);
    }

    @When("I look up pet {string} for the owner")
    public void iLookUpPetForTheOwner(String petName) {
        foundPet = facade.getPet(ownerId, petName);
    }

    @Then("the found pet name should be {string}")
    public void theFoundPetNameShouldBe(String expected) {
        assertNotNull(foundPet, "Pet should be found");
        assertEquals(expected, foundPet.getName());
    }

    @And("the found pet type should be {string}")
    public void theFoundPetTypeShouldBe(String expected) {
        assertEquals(expected, foundPet.getType().code());
    }

    // --- List all pets for an owner ---

    @When("I list all pets for the owner")
    public void iListAllPetsForTheOwner() {
        petList = facade.findPetsForOwnerId(ownerId);
    }

    @Then("the pet list should contain {int} pets")
    public void thePetListShouldContain(int expectedCount) {
        assertEquals(expectedCount, petList.size());
    }

    // --- Update a pet ---

    @When("I update the pet name to {string}")
    public void iUpdateThePetNameTo(String newName) {
        PetDto existing = facade.findPetById(petId).orElseThrow();
        Pet updatedPet = new Pet(existing.getEid(), existing.getOwnerId(), existing.getType(),
            newName, existing.getBirthDate());
        facade.updatePet(updatedPet);
        retrievedPet = facade.findPetById(petId).orElseThrow();
    }

    @Then("the updated pet name should be {string}")
    public void theUpdatedPetNameShouldBe(String expected) {
        assertEquals(expected, retrievedPet.getName());
    }
}

