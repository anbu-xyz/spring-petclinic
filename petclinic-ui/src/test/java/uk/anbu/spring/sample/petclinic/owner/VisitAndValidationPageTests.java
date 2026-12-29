package uk.anbu.spring.sample.petclinic.owner;

import gg.jte.springframework.boot.autoconfigure.JteAutoConfiguration;
import gg.jte.springframework.boot.autoconfigure.ServletJteAutoConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import uk.anbu.spring.sample.petclinic.dto.OwnerDto;
import uk.anbu.spring.sample.petclinic.dto.PetDto;
import uk.anbu.spring.sample.petclinic.dto.VisitDto;
import uk.anbu.spring.sample.petclinic.model.Pet;
import uk.anbu.spring.sample.petclinic.service.PetClinicServiceFacade;
import uk.anbu.spring.sample.petclinic.ui.PetClinicApplication;
import uk.anbu.spring.sample.petclinic.ui.system.controller.OwnerController;
import uk.anbu.spring.sample.petclinic.ui.system.controller.VisitController;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {OwnerController.class, VisitController.class})
@ContextConfiguration(classes = PetClinicApplication.class)
@ImportAutoConfiguration({JteAutoConfiguration.class, ServletJteAutoConfiguration.class})
class VisitAndValidationPageTests {

    private static final LocalDate TODAY = LocalDate.of(2024, 6, 1);

    private static final String NEW_VISIT = "/owners/1/pets/7/visits/new";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PetClinicServiceFacade facade;

    @BeforeEach
    void setup() {
        var visit = VisitDto.builder().petId(7).visitDate(TODAY.minusDays(3)).description("old checkup").build();
        var pet = PetDto.builder().eid(7).ownerId(1).name("Rex").type(Pet.PetType.of("DOG"))
            .birthDate(LocalDate.of(2020, 1, 1)).visits(List.of(visit)).build();
        var owner = OwnerDto.builder().eid(1).firstName("Ann").lastName("Tester").pets(List.of(pet)).build();
        given(facade.findOwnerById(1)).willReturn(Optional.of(owner));
        given(facade.currentDate()).willReturn(TODAY);
    }

    @Test
    void visitFormShowsPreviousVisits() throws Exception {
        mockMvc.perform(get(NEW_VISIT))
            .andExpect(content().string(containsString("old checkup")))
            .andExpect(content().string(containsString("/resources/css/petclinic.css")));
    }

    @Test
    void visitDateMustBeInTheFuture() throws Exception {
        mockMvc.perform(post(NEW_VISIT).param("visitDate", TODAY.toString()).param("description", "checkup"))
            .andExpect(model().attributeHasFieldErrors("visit", "visitDate"))
            .andExpect(content().string(containsString("Visit date must be in the future")));
        verify(facade, never()).addVisit(any());
    }

    @Test
    void visitIgnoresFieldsNotOnTheForm() throws Exception {
        mockMvc.perform(post(NEW_VISIT).param("visitDate", TODAY.plusDays(1).toString())
                .param("description", "checkup").param("petId", "99").param("eid", "5"))
            .andExpect(status().is3xxRedirection());
        var saved = ArgumentCaptor.forClass(VisitDto.class);
        verify(facade).addVisit(saved.capture());
        assertThat(saved.getValue().getPetId()).isEqualTo(7);
        assertThat(saved.getValue().getEid()).isNull();
    }

    @Test
    void visitForAnotherOwnersPetIsNotFound() throws Exception {
        mockMvc.perform(get("/owners/1/pets/99/visits/new")).andExpect(status().isNotFound());
    }

    @Test
    void overlongOwnerFieldsAreRejected() throws Exception {
        mockMvc.perform(post("/owners/new").param("firstName", "a".repeat(31)).param("lastName", "b")
                .param("address", "c").param("city", "d").param("telephone", "0123456789"))
            .andExpect(model().attributeHasFieldErrors("owner", "firstName"));
        verify(facade, never()).registerNewOwner(any());
    }

    @Test
    void languageCanBeSwitched() throws Exception {
        mockMvc.perform(get("/owners/find").param("lang", "de"))
            .andExpect(content().string(containsString("Besitzer suchen")));
    }
}
