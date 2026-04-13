package uk.anbu.spring.sample.petclinic.bdd;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import uk.anbu.spring.sample.petclinic.dto.OwnerDto;
import uk.anbu.spring.sample.petclinic.dto.PetDto;
import uk.anbu.spring.sample.petclinic.dto.VetDto;
import uk.anbu.spring.sample.petclinic.dto.VisitDto;
import uk.anbu.spring.sample.petclinic.model.Pet;
import uk.anbu.spring.sample.petclinic.model.Vet;
import uk.anbu.spring.sample.petclinic.service.PetClinicServiceFacade;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class VisitStepDefinitions {

    private final PetClinicServiceFacade facade = FacadeHolder.facade();

    private Integer ownerId;
    private Integer petId;
    private Integer vetId;
    private final List<Integer> visitIds = new ArrayList<>();
    private boolean visitAdded;

    // --- Setup helpers ---

    @Given("a registered owner {string} {string} at {string}, {string}, phone {string}")
    public void aRegisteredOwner(String firstName, String lastName, String address, String city, String phone) {
        OwnerDto owner = OwnerDto.builder()
            .firstName(firstName)
            .lastName(lastName)
            .address(address)
            .city(city)
            .telephone(phone)
            .build();
        ownerId = facade.registerNewOwner(owner);
    }

    @And("the owner has a registered pet {string} of type {string} born on {string}")
    public void theOwnerHasARegisteredPet(String name, String type, String birthDate) {
        PetDto pet = PetDto.builder()
            .ownerId(ownerId)
            .name(name)
            .type(Pet.PetType.of(type))
            .birthDate(LocalDate.parse(birthDate))
            .build();
        petId = facade.registerNewPet(pet);
    }

    @And("a registered vet {string} {string} with license {string}, email {string}, phone {string} specialising in {string}")
    public void aRegisteredVet(String firstName, String lastName, String license, String email, String phone, String speciality) {
        VetDto vet = VetDto.builder()
            .firstName(firstName)
            .lastName(lastName)
            .licenseNumber(license)
            .email(email)
            .phone(phone)
            .specialities(Set.of(Vet.SpecialtyType.of(speciality)))
            .build();
        vetId = facade.registerVet(vet);
    }

    // --- Register a visit ---

    @When("I register a visit on {string} with description {string} for the pet with the vet")
    public void iRegisterAVisit(String date, String description) {
        VisitDto visit = VisitDto.builder()
            .petId(petId)
            .vetId(vetId)
            .visitDate(LocalDate.parse(date))
            .description(description)
            .build();
        Integer visitId = facade.registerVisit(visit);
        visitIds.add(visitId);
    }

    @Then("the visit should be saved successfully")
    public void theVisitShouldBeSavedSuccessfully() {
        assertNotNull(visitIds.get(0), "Visit id must not be null after save");
    }

    // --- Multiple visits ---

    @Then("{int} visits should have been recorded")
    public void visitsShouldHaveBeenRecorded(int expectedCount) {
        assertEquals(expectedCount, visitIds.size());
        for (Integer id : visitIds) {
            assertNotNull(id, "Each visit id must not be null");
        }
    }

    // --- Add visit via addVisit ---

    @When("I add a visit on {string} with description {string} for the pet with the vet")
    public void iAddAVisit(String date, String description) {
        VisitDto visit = VisitDto.builder()
            .petId(petId)
            .vetId(vetId)
            .visitDate(LocalDate.parse(date))
            .description(description)
            .build();
        facade.addVisit(visit);
        visitAdded = true;
    }

    @Then("the visit should be added successfully")
    public void theVisitShouldBeAddedSuccessfully() {
        // addVisit does not return an id, so we verify it didn't throw
        assertEquals(true, visitAdded);
    }
}
