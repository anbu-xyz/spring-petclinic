package uk.anbu.spring.sample.petclinic.bdd;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import uk.anbu.spring.sample.petclinic.dto.VetDto;
import uk.anbu.spring.sample.petclinic.model.Vet;
import uk.anbu.spring.sample.petclinic.service.PetClinicServiceFacade;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class VetStepDefinitions {

    private final PetClinicServiceFacade facade = FacadeHolder.facade();

    private VetDto vetInput;
    private Integer savedVetId;
    private VetDto retrievedVet;
    private Set<Vet.SpecialtyType> specialities;
    private Page<VetDto> vetPage;

    // --- Register a vet ---

    @Given("I provide vet details with first name {string}, last name {string}, license {string}, email {string}, phone {string}")
    public void iProvideVetDetails(String firstName, String lastName, String license, String email, String phone) {
        vetInput = VetDto.builder()
            .firstName(firstName)
            .lastName(lastName)
            .licenseNumber(license)
            .email(email)
            .phone(phone)
            .build();
        specialities = new HashSet<>();
    }

    @And("the vet specialises in {string} and {string}")
    public void theVetSpecialisesInAnd(String spec1, String spec2) {
        specialities.add(Vet.SpecialtyType.of(spec1));
        specialities.add(Vet.SpecialtyType.of(spec2));
        vetInput.setSpecialities(specialities);
    }

    @And("the vet specialises in {string}")
    public void theVetSpecialisesIn(String spec) {
        specialities.add(Vet.SpecialtyType.of(spec));
        vetInput.setSpecialities(specialities);
    }

    @When("I register the vet")
    public void iRegisterTheVet() {
        savedVetId = facade.registerVet(vetInput);
    }

    @Then("the vet should be saved successfully")
    public void theVetShouldBeSavedSuccessfully() {
        assertNotNull(savedVetId, "Vet id must not be null after save");
    }

    @And("I should be able to retrieve the vet by id")
    public void iShouldBeAbleToRetrieveTheVetById() {
        @SuppressWarnings("unchecked")
        var optional = (java.util.Optional<VetDto>) facade.findVetById(savedVetId);
        retrievedVet = optional
            .orElseThrow(() -> new AssertionError("Vet not found for id " + savedVetId));
    }

    @And("the retrieved vet first name should be {string}")
    public void theRetrievedVetFirstNameShouldBe(String expected) {
        assertEquals(expected, retrievedVet.getFirstName());
    }

    @And("the retrieved vet last name should be {string}")
    public void theRetrievedVetLastNameShouldBe(String expected) {
        assertEquals(expected, retrievedVet.getLastName());
    }

    @And("the retrieved vet license number should be {string}")
    public void theRetrievedVetLicenseNumberShouldBe(String expected) {
        assertEquals(expected, retrievedVet.getLicenseNumber());
    }

    @And("the retrieved vet should have {int} specialities")
    public void theRetrievedVetShouldHaveSpecialities(int expectedCount) {
        // Re-fetch for single-speciality scenario where retrievedVet may not yet be loaded
        if (retrievedVet == null) {
            @SuppressWarnings("unchecked")
            var optional = (java.util.Optional<VetDto>) facade.findVetById(savedVetId);
            retrievedVet = optional.orElseThrow();
        }
        assertEquals(expectedCount, retrievedVet.getSpecialities().size());
    }

    // --- List vets paginated ---

    @Given("the following vets are registered:")
    public void theFollowingVetsAreRegistered(DataTable dataTable) {
        List<Map<String, String>> rows = dataTable.asMaps(String.class, String.class);
        for (Map<String, String> row : rows) {
            VetDto dto = VetDto.builder()
                .firstName(row.get("firstName"))
                .lastName(row.get("lastName"))
                .licenseNumber(row.get("license"))
                .email(row.get("email"))
                .phone(row.get("phone"))
                .specialities(Set.of(Vet.SpecialtyType.of(row.get("speciality"))))
                .build();
            facade.registerVet(dto);
        }
    }

    @When("I request the first page of vets with page size {int}")
    public void iRequestTheFirstPageOfVetsWithPageSize(int pageSize) {
        vetPage = facade.findAllVetsPaginated(PageRequest.of(0, pageSize));
    }

    @Then("the vet page should contain {int} vets")
    public void theVetPageShouldContain(int expectedCount) {
        assertEquals(expectedCount, vetPage.getContent().size());
    }

    @And("the vet page total elements should be at least {int}")
    public void theVetPageTotalElementsShouldBeAtLeast(int minTotal) {
        assertTrue(vetPage.getTotalElements() >= minTotal,
            "Expected at least " + minTotal + " total vets but found " + vetPage.getTotalElements());
    }
}

