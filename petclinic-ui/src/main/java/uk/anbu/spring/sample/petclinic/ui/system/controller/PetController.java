package uk.anbu.spring.sample.petclinic.ui.system.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import uk.anbu.spring.sample.petclinic.dto.OwnerDto;
import uk.anbu.spring.sample.petclinic.dto.PetDto;
import uk.anbu.spring.sample.petclinic.model.Pet;
import uk.anbu.spring.sample.petclinic.service.PetClinicServiceFacade;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

@Controller
@RequestMapping("/owners/{ownerId:[0-9]+}")
@RequiredArgsConstructor
@Slf4j
public class PetController {

	private static final String VIEWS_PETS_CREATE_OR_UPDATE_FORM = "pets/createOrUpdatePetForm";

	private final PetClinicServiceFacade facade;

	public static Collection<Pet.PetType> populatePetTypes() {
		return Arrays.stream(Pet.Type.values())
			.map(Pet.PetType::of)
			.toList();
	}

	@ModelAttribute("types")
	public List<String> petTypeCodes() {
		return populatePetTypes().stream().map(Pet.PetType::code).toList();
	}

	@ModelAttribute("owner")
	public OwnerDto findOwner(@PathVariable("ownerId") int ownerId) {
		return facade.findOwnerById(ownerId).orElseThrow(
			() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner ID not found: " + ownerId));
	}

	@ModelAttribute("petForm")
	public PetDto petForm(@ModelAttribute(name = "owner", binding = false) OwnerDto owner,
						  @PathVariable(name = "petId", required = false) Integer petId) {
		if (petId == null) {
			return PetDto.builder().ownerId(owner.getEid()).build();
		}
		var pet = existingPet(owner, petId);
		return PetDto.builder()
			.eid(pet.getEid())
			.ownerId(owner.getEid())
			.name(pet.getName())
			.type(pet.getType())
			.birthDate(pet.getBirthDate())
			.build();
	}

	@InitBinder("owner")
	public void initOwnerBinder(WebDataBinder dataBinder) {
		dataBinder.setAllowedFields("firstName", "lastName", "address", "city", "telephone");
	}

	@InitBinder("petForm")
	public void initPetBinder(WebDataBinder dataBinder) {
		dataBinder.setValidator(new PetValidator());
		dataBinder.setAllowedFields("name", "birthDate", "type");
	}

	@GetMapping("/pets/new")
	public String initCreationForm() {
		return VIEWS_PETS_CREATE_OR_UPDATE_FORM;
	}

	@PostMapping("/pets/new")
	public String processCreationForm(@ModelAttribute(name = "owner", binding = false) OwnerDto owner,
									  @Valid @ModelAttribute("petForm") PetDto petForm, BindingResult result,
									  Model model, RedirectAttributes redirectAttributes) {
		if (isNameTaken(owner, petForm.getName())) {
			result.rejectValue("name", "duplicate", "already exists");
		}
		validateBirthDate(petForm, result);

		if (result.hasErrors()) {
			return redisplayForm(result, model);
		}

		try {
			facade.registerNewPet(petForm);
		}
		catch (DataIntegrityViolationException ex) {
			rejectDuplicateName(ex, result);
			return redisplayForm(result, model);
		}
		redirectAttributes.addFlashAttribute("message", "New Pet has been Added");
		return "redirect:/owners/{ownerId}";
	}

	@GetMapping("/pets/{petId:[0-9]+}/edit")
	public String initUpdateForm() {
		return VIEWS_PETS_CREATE_OR_UPDATE_FORM;
	}

	@PostMapping("/pets/{petId:[0-9]+}/edit")
	public String processUpdateForm(@ModelAttribute(name = "owner", binding = false) OwnerDto owner,
									@Valid @ModelAttribute("petForm") PetDto petForm, BindingResult result,
									@PathVariable("petId") int petId, Model model,
									RedirectAttributes redirectAttributes) {
		// only a changed name is checked, so a pet never collides with itself
		var currentName = existingPet(owner, petId).getName();
		if (petForm.getName() != null && !petForm.getName().equalsIgnoreCase(currentName)
			&& isNameTaken(owner, petForm.getName())) {
			result.rejectValue("name", "duplicate", "already exists");
		}
		validateBirthDate(petForm, result);

		if (result.hasErrors()) {
			return redisplayForm(result, model);
		}

		try {
			facade.updatePet(new Pet(petId, owner.getEid(), petForm.getType(), petForm.getName(), petForm.getBirthDate()));
		}
		catch (DataIntegrityViolationException ex) {
			rejectDuplicateName(ex, result);
			return redisplayForm(result, model);
		}
		redirectAttributes.addFlashAttribute("message", "Pet details has been edited");
		return "redirect:/owners/{ownerId}";
	}

	private PetDto existingPet(OwnerDto owner, int petId) {
		return owner.getPets().stream()
			.filter(pet -> Integer.valueOf(petId).equals(pet.getEid()))
			.findFirst()
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pet ID not found: " + petId));
	}

	private boolean isNameTaken(OwnerDto owner, String name) {
		return StringUtils.hasText(name)
			&& owner.getPets().stream().anyMatch(pet -> name.equalsIgnoreCase(pet.getName()));
	}

	private void rejectDuplicateName(DataIntegrityViolationException ex, BindingResult result) {
		var message = ex.getMessage();
		if (message == null || !message.toLowerCase(Locale.ROOT).contains("unique_owner_pet_name")) {
			throw ex;
		}
		result.rejectValue("name", "duplicate", "already exists");
	}

	private void validateBirthDate(PetDto petForm, BindingResult result) {
		if (petForm.getBirthDate() != null && petForm.getBirthDate().isAfter(facade.currentDate())) {
			result.rejectValue("birthDate", "typeMismatch.birthDate", "invalid date");
		}
	}

	private String redisplayForm(BindingResult result, Model model) {
		result.getFieldErrors().forEach(error -> log.warn("Field error - field='{}' rejectedValue='{}' message='{}'",
			error.getField(), error.getRejectedValue(), error.getDefaultMessage()));
		model.addAttribute("bindingResult", result);
		return VIEWS_PETS_CREATE_OR_UPDATE_FORM;
	}
}
