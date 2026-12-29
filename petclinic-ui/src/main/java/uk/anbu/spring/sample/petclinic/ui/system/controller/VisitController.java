package uk.anbu.spring.sample.petclinic.ui.system.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import uk.anbu.spring.sample.petclinic.dto.OwnerDto;
import uk.anbu.spring.sample.petclinic.dto.PetDto;
import uk.anbu.spring.sample.petclinic.dto.VisitDto;
import uk.anbu.spring.sample.petclinic.service.PetClinicServiceFacade;

import java.time.LocalDate;

@Controller
@RequiredArgsConstructor
@Slf4j
public class VisitController {

	private static final String VIEWS_VISIT_FORM = "pets/createOrUpdateVisitForm";

	private final PetClinicServiceFacade petClinicFacade;

	@InitBinder("visit")
	public void setAllowedFields(WebDataBinder dataBinder) {
		dataBinder.setAllowedFields("visitDate", "description");
	}

	@ModelAttribute("visit")
	public VisitDto loadPetWithVisit(@PathVariable("ownerId") int ownerId, @PathVariable("petId") int petId,
									 Model model) {
		OwnerDto owner = petClinicFacade.findOwnerById(ownerId).orElseThrow(
			() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner ID not found: " + ownerId));
		// the pet must belong to this owner
		PetDto pet = owner.getPets().stream()
			.filter(p -> Integer.valueOf(petId).equals(p.getEid()))
			.findFirst()
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pet ID not found: " + petId));

		model.addAttribute("owner", owner);
		model.addAttribute("pet", pet);

		return VisitDto.builder()
			.petId(petId)
			.visitDate(minVisitDate())
			.build();
	}

	@ModelAttribute("minVisitDate")
	public LocalDate minVisitDate() {
		return petClinicFacade.currentDate().plusDays(1);
	}

	@GetMapping("/owners/{ownerId:[0-9]+}/pets/{petId:[0-9]+}/visits/new")
	public String initNewVisitForm() {
		return VIEWS_VISIT_FORM;
	}

	@PostMapping("/owners/{ownerId:[0-9]+}/pets/{petId:[0-9]+}/visits/new")
	public String processNewVisitForm(@Valid @ModelAttribute("visit") VisitDto visit, BindingResult result,
									  Model model, RedirectAttributes redirectAttributes) {
		if (visit.getVisitDate() != null && !visit.getVisitDate().isAfter(petClinicFacade.currentDate())) {
			result.rejectValue("visitDate", "typeMismatch.visitDate", "Visit date must be in the future");
		}

		if (result.hasErrors()) {
			result.getFieldErrors().forEach(error -> log.warn("Field error - field='{}' rejectedValue='{}' message='{}'",
				error.getField(), error.getRejectedValue(), error.getDefaultMessage()));
			model.addAttribute("bindingResult", result);
			return VIEWS_VISIT_FORM;
		}

		petClinicFacade.addVisit(visit);
		redirectAttributes.addFlashAttribute("message", "Your visit has been booked");
		return "redirect:/owners/{ownerId}";
	}
}
