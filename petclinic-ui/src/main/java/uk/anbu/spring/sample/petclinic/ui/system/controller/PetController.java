package uk.anbu.spring.sample.petclinic.ui.system.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import uk.anbu.spring.sample.petclinic.dto.PetDto;
import uk.anbu.spring.sample.petclinic.dto.OwnerDto;
import uk.anbu.spring.sample.petclinic.model.Pet;
import uk.anbu.spring.sample.petclinic.service.PetClinicServiceFacade;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collection;
import java.util.Optional;

@Controller
@RequestMapping("/owners/{ownerId:[0-9]+}")
@RequiredArgsConstructor
@Slf4j
public class PetController {

	private static final String VIEWS_PETS_CREATE_OR_UPDATE_FORM = "pets/createOrUpdatePetForm";


	private final PetClinicServiceFacade facade;

	@ModelAttribute("types")
	public static Collection<Pet.PetType> populatePetTypes() {
		return Arrays.stream(Pet.Type.values())
			.map(Pet.PetType::of)
			.toList();
	}

	private void logValidationErrors(org.springframework.validation.BindingResult result) {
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

	@ModelAttribute("owner")
	public OwnerDto findOwner(@PathVariable("ownerId") int ownerId) {
		// Return a DTO so templates expecting OwnerDto don't get OwnerEntity and cause ClassCastException
		return facade.findOwnerById(ownerId).orElseThrow(() -> new IllegalArgumentException("Owner ID not found: " + ownerId));
	}

	@ModelAttribute("pet")
	public Optional<PetDto> findPet(@PathVariable(name = "petId", required = false) Integer petId) {
		if (petId == null) {
			return Optional.empty();
		}

		return facade.findPetById(petId);
	}

	@InitBinder("owner")
	public void initOwnerBinder(WebDataBinder dataBinder) {
		dataBinder.setDisallowedFields("id");
	}

	@InitBinder("pet")
	public void initPetBinder(WebDataBinder dataBinder) {
//		dataBinder.setValidator(new PetValidator()); // TODO: fix this
	}

	private void prepareFormModel(ModelMap model, boolean isNew) {
		model.put("isNew", isNew);
		Object rawTypes = model.get("types");
		if (rawTypes instanceof Collection<?> col && !col.isEmpty() && col.iterator().next() instanceof Pet.PetType) {
			var typeStrings = col.stream()
				.map(t -> ((Pet.PetType) t).code())
				.toList();
			model.put("types", typeStrings);
		}
	}

	@GetMapping("/pets/new")
	public String initCreationForm(OwnerDto owner, ModelMap model) {
		PetDto pet = new PetDto();
		pet.setOwnerId(owner.getEid());
		model.put("pet", pet);
		prepareFormModel(model, true);
		return VIEWS_PETS_CREATE_OR_UPDATE_FORM;
	}

	@PostMapping("/pets/new")
	public String processCreationForm(OwnerDto owner, @Valid PetDto petDto, BindingResult result, ModelMap model,
									  RedirectAttributes redirectAttributes) {
		var storedPetDetails = facade.getPet(petDto.getOwnerId(), petDto.getName());
		if (storedPetDetails != null && StringUtils.hasText(storedPetDetails.getName()) && storedPetDetails.isNew()) {
			result.rejectValue("name", "duplicate", "already exists");
		}

		LocalDate currentDate = facade.currentDate();
		if (petDto.getBirthDate() != null && petDto.getBirthDate().isAfter(currentDate)) {
			result.rejectValue("birthDate", "typeMismatch.birthDate");
		}

		if (result.hasErrors()) {
			logValidationErrors(result);
			model.put("pet", petDto);
			// expose binding result for the template under both a convenient name and the Spring conventional key
			model.put("bindingResult", result);
			model.put(org.springframework.validation.BindingResult.MODEL_KEY_PREFIX + "pet", result);
			prepareFormModel(model, true);
			return VIEWS_PETS_CREATE_OR_UPDATE_FORM;
		}

		facade.registerNewPet(petDto);
		redirectAttributes.addFlashAttribute("message", "New Pet has been Added");
		return "redirect:/owners/{ownerId}";
	}

	@GetMapping("/pets/{petId:[0-9]+}/edit")
	public String initUpdateForm(@PathVariable("petId") int petId, ModelMap model) {
		var pet = facade.findPetById(petId).orElseThrow();
		model.put("pet", pet);
		prepareFormModel(model, false);
		return VIEWS_PETS_CREATE_OR_UPDATE_FORM;
	}

	@PostMapping("/pets/{petId:[0-9]+}/edit")
	public String processUpdateForm(@Valid PetDto petDto, @PathVariable("petId") int petId, BindingResult result, ModelMap model,
									RedirectAttributes redirectAttributes) {
		// Big lesson: Only traditional bean classes can be bound, not records.
		var pet = facade.findPetById(petId).orElseThrow();

		LocalDate currentDate = LocalDate.now();
		if (pet.getBirthDate() != null && pet.getBirthDate().isAfter(currentDate)) {
			result.rejectValue("birthDate", "typeMismatch.birthDate");
		}

		if (result.hasErrors()) {
			logValidationErrors(result);
			model.put("pet", pet);
			// expose binding result for the template so field errors can be rendered
			model.put("bindingResult", result);
			model.put(org.springframework.validation.BindingResult.MODEL_KEY_PREFIX + "pet", result);
			prepareFormModel(model, false);
			return VIEWS_PETS_CREATE_OR_UPDATE_FORM;
		}

		facade.updatePet(new Pet(petId, petDto.getOwnerId(), petDto.getType(), petDto.getName(), petDto.getBirthDate()));

		redirectAttributes.addFlashAttribute("message", "Pet details has been edited");
		return "redirect:/owners/{ownerId}";
	}
}
