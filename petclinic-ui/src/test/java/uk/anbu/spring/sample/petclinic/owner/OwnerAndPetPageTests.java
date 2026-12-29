package uk.anbu.spring.sample.petclinic.owner;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import gg.jte.springframework.boot.autoconfigure.JteAutoConfiguration;
import gg.jte.springframework.boot.autoconfigure.ServletJteAutoConfiguration;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import uk.anbu.spring.sample.petclinic.dto.OwnerDto;
import uk.anbu.spring.sample.petclinic.dto.PetDto;
import uk.anbu.spring.sample.petclinic.model.Pet;
import uk.anbu.spring.sample.petclinic.service.PetClinicServiceFacade;
import uk.anbu.spring.sample.petclinic.ui.PetClinicApplication;
import uk.anbu.spring.sample.petclinic.ui.system.controller.OwnerController;
import uk.anbu.spring.sample.petclinic.ui.system.controller.PetController;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {OwnerController.class, PetController.class})
@ContextConfiguration(classes = PetClinicApplication.class)
@ImportAutoConfiguration({JteAutoConfiguration.class, ServletJteAutoConfiguration.class})
class OwnerAndPetPageTests {

    private static final LocalDate TODAY = LocalDate.of(2024, 6, 1);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PetClinicServiceFacade facade;

    @BeforeEach
    void setup() {
        OwnerDto owner = OwnerDto.builder().eid(1).firstName("Ann").lastName("Tester")
            .pets(List.of(pet(7, "Rex"), pet(8, "Milo"))).build();
        given(facade.findOwnerById(1)).willReturn(Optional.of(owner));
        given(facade.currentDate()).willReturn(TODAY);
    }

    private static PetDto pet(int eid, String name) {
        return PetDto.builder().eid(eid).ownerId(1).name(name)
            .type(Pet.PetType.of("DOG")).birthDate(LocalDate.of(2020, 1, 1)).build();
    }

    private void submitPet(String path, String name, String birthDate, String field) throws Exception {
        mockMvc.perform(post(path).param("name", name).param("birthDate", birthDate).param("type", "DOG"))
            .andExpect(status().isOk())
            .andExpect(model().attributeHasFieldErrors("petForm", field));
        verify(facade, never()).registerNewPet(any());
        verify(facade, never()).updatePet(any());
    }

    @Test
    void newPetWithDuplicateNameIsRejected() throws Exception {
        submitPet("/owners/1/pets/new", "Milo", "2020-01-01", "name");
    }

    @Test
    void renamingPetToAnotherPetsNameIsRejected() throws Exception {
        submitPet("/owners/1/pets/7/edit", "Milo", "2020-01-01", "name");
    }

    @Test
    void duplicateRejectedByTheDatabaseRedisplaysForm() throws Exception {
        given(facade.registerNewPet(any()))
            .willThrow(new DataIntegrityViolationException("violation: UNIQUE_OWNER_PET_NAME"));
        mockMvc.perform(post("/owners/1/pets/new")
                .param("name", "Fresh").param("birthDate", "2020-01-01").param("type", "DOG"))
            .andExpect(status().isOk())
            .andExpect(model().attributeHasFieldErrors("petForm", "name"));
    }

    @Test
    void petCanKeepItsOwnName() throws Exception {
        mockMvc.perform(post("/owners/1/pets/7/edit")
                .param("name", "Rex").param("birthDate", "2019-01-01").param("type", "DOG"))
            .andExpect(status().is3xxRedirection());
    }

    @Test
    void blankPetEditRedisplaysForm() throws Exception {
        submitPet("/owners/1/pets/7/edit", "", "", "name");
    }

    @Test
    void futureBirthDateShowsMessageOnNewPet() throws Exception {
        submitPet("/owners/1/pets/new", "Fresh", TODAY.plusDays(1).toString(), "birthDate");
        mockMvc.perform(post("/owners/1/pets/new")
                .param("name", "Fresh").param("birthDate", TODAY.plusDays(1).toString()).param("type", "DOG"))
            .andExpect(content().string(containsString("invalid date")));
    }

    @Test
    void futureBirthDateIsRejectedOnEdit() throws Exception {
        submitPet("/owners/1/pets/7/edit", "Rex", TODAY.plusDays(1).toString(), "birthDate");
    }

    @Test
    void pageLinksKeepTheSearchTerm() throws Exception {
        List<OwnerDto> owners = List.of(OwnerDto.builder().eid(1).firstName("A").lastName("Mc & Co").build());
        given(facade.findOwnerByLastName(eq("Mc & Co"), any(Pageable.class)))
            .willReturn(new PageImpl<>(owners, PageRequest.of(0, 5), 7));
        mockMvc.perform(get("/owners").param("lastName", "Mc & Co"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("/owners?lastName=Mc+%26+Co&amp;page=2")));
    }

    @Test
    void unknownOwnerIsNotFound() throws Exception {
        for (String path : List.of("/owners/99", "/owners/99/edit", "/owners/99/pets/new")) {
            mockMvc.perform(get(path)).andExpect(status().isNotFound());
        }
    }

}
