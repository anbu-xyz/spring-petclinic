package uk.anbu.spring.sample.petclinic.ui.system.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import uk.anbu.spring.sample.petclinic.dto.VisitDto;
import uk.anbu.spring.sample.petclinic.dto.OwnerDto;
import uk.anbu.spring.sample.petclinic.dto.PetDto;
import uk.anbu.spring.sample.petclinic.service.PetClinicServiceFacade;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
@Slf4j
public class VisitController {

    private final PetClinicServiceFacade petClinicFacade;

    @InitBinder
    public void setAllowedFields(WebDataBinder dataBinder) {
        dataBinder.setDisallowedFields("id");
    }

    @ModelAttribute("visit")
    public VisitDto loadPetWithVisit(@PathVariable("ownerId") int ownerId, @PathVariable("petId") int petId,
                                     Map<String, Object> model) {
        // Use DTOs for model attributes so templates expecting OwnerDto/PetDto receive DTOs
        OwnerDto owner = petClinicFacade.findOwnerById(ownerId).orElseThrow();
        PetDto pet = petClinicFacade.findPetById(petId).orElseThrow();

        model.put("pet", pet);
        model.put("owner", owner);
        // Provide existing visits (DTOs) for display
        model.put("visits", pet.getVisits() != null ? pet.getVisits() : List.of());

        // Create a new VisitDto for binding the form; set default visit date to today so the template can render it
        return VisitDto.builder()
            .petId(pet.getEid())
            .visitDate(LocalDate.now())
            .description("")
            .build();
    }

    // Spring MVC calls method loadPetWithVisit(...) before initNewVisitForm is
    // called
    @GetMapping("/owners/{ownerId:[0-9]+}/pets/{petId:[0-9]+}/visits/new")
    public String initNewVisitForm() {
        return "pets/createOrUpdateVisitForm";
    }

    // Spring MVC calls method loadPetWithVisit(...) before processNewVisitForm is
    // called
    @PostMapping("/owners/{ownerId:[0-9]+}/pets/{petId:[0-9]+}/visits/new")
    public String processNewVisitForm(@PathVariable int ownerId, @PathVariable int petId, @Valid VisitDto visit,
                                      BindingResult result, java.util.Map<String, Object> model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            logValidationErrors(result);
            // Ensure the template has the binding result available under expected keys
            model.put("visit", visit);
            model.put("bindingResult", result);
            model.put(org.springframework.validation.BindingResult.MODEL_KEY_PREFIX + "visit", result);
            return "pets/createOrUpdateVisitForm";
        }

        petClinicFacade.addVisit(visit);
        redirectAttributes.addFlashAttribute("message", "Your visit has been booked");
        return "redirect:/owners/{ownerId}";
    }

    private void logValidationErrors(BindingResult result) {
        if (result == null || !result.hasErrors()) {
            return;
        }
        log.warn("Validation failed: totalErrors={}", result.getErrorCount());
        for (org.springframework.validation.ObjectError error : result.getAllErrors()) {
            if (error instanceof org.springframework.validation.FieldError) {
                org.springframework.validation.FieldError fe = (org.springframework.validation.FieldError) error;
                log.warn("Field error - object='{}' field='{}' rejectedValue='{}' message='{}'",
                        fe.getObjectName(), fe.getField(), fe.getRejectedValue(), fe.getDefaultMessage());
            } else {
                log.warn("Object error - object='{}' message='{}'", error.getObjectName(), error.getDefaultMessage());
            }
        }
    }

}
