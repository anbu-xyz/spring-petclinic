package uk.anbu.spring.sample.petclinic.ui.system.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import uk.anbu.spring.sample.petclinic.dto.OwnerDto;
import uk.anbu.spring.sample.petclinic.service.PetClinicServiceFacade;

@Controller
@RequiredArgsConstructor
@Slf4j
public class OwnerController {

	private static final String VIEWS_OWNER_CREATE_OR_UPDATE_FORM = "owners/createOrUpdateOwnerForm";

	private static final String VIEWS_FIND_OWNERS = "owners/findOwners";

	private static final int PAGE_SIZE = 5;

	private final PetClinicServiceFacade petClinicService;

	@InitBinder("owner")
	public void setAllowedFields(WebDataBinder dataBinder) {
		dataBinder.setAllowedFields("firstName", "lastName", "address", "city", "telephone");
	}

	@ModelAttribute("owner")
	public OwnerDto findOwner(@PathVariable(name = "ownerId", required = false) Integer ownerId) {
		if (ownerId == null) {
			return OwnerDto.builder().build();
		}
		return existingOwner(ownerId);
	}

	@GetMapping("/owners/new")
	public String initCreationForm() {
		return VIEWS_OWNER_CREATE_OR_UPDATE_FORM;
	}

	@PostMapping("/owners/new")
	public String processCreationForm(@Valid @ModelAttribute("owner") OwnerDto owner, BindingResult result,
									  Model model, RedirectAttributes redirectAttributes) {
		if (result.hasErrors()) {
			logValidationErrors(result);
			model.addAttribute("bindingResult", result);
			return VIEWS_OWNER_CREATE_OR_UPDATE_FORM;
		}

		var id = petClinicService.registerNewOwner(owner);
		redirectAttributes.addFlashAttribute("message", "New Owner Created");
		return "redirect:/owners/" + id;
	}

	@GetMapping("/owners/find")
	public String initFindForm() {
		return VIEWS_FIND_OWNERS;
	}

	@GetMapping("/owners/findOwners")
	public String showFindOwners(@RequestParam(name = "lastName", required = false) String lastName,
								 RedirectAttributes redirectAttributes) {
		if (lastName == null) {
			return "redirect:/owners/find";
		}
		redirectAttributes.addAttribute("lastName", lastName);
		return "redirect:/owners";
	}

	@GetMapping("/owners")
	public String processFindForm(@RequestParam(defaultValue = "1") int page,
								  @RequestParam(name = "lastName", defaultValue = "") String lastName,
								  Model model, RedirectAttributes redirectAttributes) {
		// an empty last name is the broadest possible search
		var searchTerm = lastName.strip();
		Page<OwnerDto> results = petClinicService.findOwnerByLastName(searchTerm,
			PageRequest.of(Math.max(page, 1) - 1, PAGE_SIZE));

		if (page < 1 || page > Math.max(results.getTotalPages(), 1)) {
			redirectAttributes.addAttribute("page", 1);
			redirectAttributes.addAttribute("lastName", searchTerm);
			return "redirect:/owners";
		}

		if (results.isEmpty()) {
			var owner = OwnerDto.builder().lastName(searchTerm).build();
			var result = new BeanPropertyBindingResult(owner, "owner");
			result.rejectValue("lastName", "notFound", "not found");
			model.addAttribute("owner", owner);
			model.addAttribute("bindingResult", result);
			return VIEWS_FIND_OWNERS;
		}

		if (results.getTotalElements() == 1) {
			return "redirect:/owners/" + results.iterator().next().getEid();
		}

		model.addAttribute("lastName", searchTerm);
		model.addAttribute("currentPage", page);
		model.addAttribute("totalPages", results.getTotalPages());
		model.addAttribute("listOwners", results.getContent());
		return "owners/ownersList";
	}

	@GetMapping("/owners/{ownerId:[0-9]+}/edit")
	public String initUpdateOwnerForm() {
		return VIEWS_OWNER_CREATE_OR_UPDATE_FORM;
	}

	@PostMapping("/owners/{ownerId:[0-9]+}/edit")
	public String processUpdateOwnerForm(@Valid @ModelAttribute("owner") OwnerDto owner, BindingResult result,
										 @PathVariable("ownerId") int ownerId,
										 Model model, RedirectAttributes redirectAttributes) {
		if (result.hasErrors()) {
			logValidationErrors(result);
			model.addAttribute("bindingResult", result);
			return VIEWS_OWNER_CREATE_OR_UPDATE_FORM;
		}

		owner.setEid(ownerId);
		petClinicService.updateOwner(owner);
		redirectAttributes.addFlashAttribute("message", "Owner Values Updated");
		return "redirect:/owners/{ownerId}";
	}

	@GetMapping("/owners/{ownerId:[0-9]+}")
	public String showOwner() {
		return "owners/ownerDetails";
	}

	private OwnerDto existingOwner(int ownerId) {
		return petClinicService.findOwnerById(ownerId).orElseThrow(
			() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner ID not found: " + ownerId));
	}

	private void logValidationErrors(BindingResult result) {
		result.getFieldErrors().forEach(error -> log.warn("Field error - field='{}' rejectedValue='{}' message='{}'",
			error.getField(), error.getRejectedValue(), error.getDefaultMessage()));
	}
}
