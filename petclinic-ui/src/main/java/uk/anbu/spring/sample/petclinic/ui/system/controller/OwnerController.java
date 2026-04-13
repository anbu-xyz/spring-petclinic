package uk.anbu.spring.sample.petclinic.ui.system.controller;

import gg.jte.TemplateEngine;
import gg.jte.TemplateOutput;
import gg.jte.output.StringOutput;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.junit.Ignore;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.validation.MapBindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import uk.anbu.spring.sample.petclinic.dto.OwnerDto;
import uk.anbu.spring.sample.petclinic.service.PetClinicServiceFacade;
import uk.anbu.spring.sample.petclinic.service.internal.model.OwnerModel;
import uk.anbu.spring.sample.petclinic.ui.system.WelcomeController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@Ignore
@RequiredArgsConstructor
@Slf4j
public class OwnerController {

	// Use logical view name with folder prefix (no extension) to match templates and avoid
	// conflicting requests like /owners/createOrUpdateOwnerForm.jte being routed to /owners/{ownerId}
	private static final String VIEWS_OWNER_CREATE_OR_UPDATE_FORM = "owners/createOrUpdateOwnerForm";

	private final OwnerModel owners;

	private final PetClinicServiceFacade petClinicService;

	private final TemplateEngine templateEngine;

	@InitBinder
	public void setAllowedFields(WebDataBinder dataBinder) {
		dataBinder.setDisallowedFields("id");
	}

	@ModelAttribute("owner")
	public OwnerDto findOwner(@PathVariable(name = "ownerId", required = false) Integer ownerId) {
		if (ownerId == null) {
			return OwnerDto.builder().build();
		}

		return this.owners.findOwnerById(ownerId).orElse(OwnerDto.builder().build());
	}

	@GetMapping("/owners/new")
	public String initCreationForm(Map<String, Object> model) {
		OwnerDto owner = OwnerDto.builder().build();
		model.put("owner", owner);
		model.put("isNew", true);
		return VIEWS_OWNER_CREATE_OR_UPDATE_FORM;
	}

	@PostMapping("/owners/new")
	public String processCreationForm(@Valid OwnerDto owner, BindingResult result, Model model, RedirectAttributes redirectAttributes) {
		if (result.hasErrors()) {
			// Log validation errors for diagnostics
			logValidationErrors(result);
			// When rendering the form view due to validation errors we must populate the model
			// with the same attributes the GET form expects (e.g. isNew) so the template doesn't
			// attempt to dereference a null Boolean.
			model.addAttribute("error", "There was an error in creating the owner.");
			model.addAttribute("isNew", true);
			model.addAttribute("owner", owner);
			// Expose BindingResult to the template under a simple name for easier access
			model.addAttribute("bindingResult", result);
			// Also expose the conventional Spring key just in case templates look it up
			model.addAttribute(org.springframework.validation.BindingResult.MODEL_KEY_PREFIX + "owner", result);
			return VIEWS_OWNER_CREATE_OR_UPDATE_FORM;
		}

		var id = petClinicService.registerNewOwner(owner);
		redirectAttributes.addFlashAttribute("message", "New Owner Created");
		return "redirect:/owners/" + id;
	}

	@GetMapping("/owners/find")
	public ResponseEntity<String> initFindForm() {
		return WelcomeController.jteTemplate(templateEngine, "owners/findOwners",
			// TODO: Not sure the following binding is correct. Just trying to get past the errors.
			Map.of("owner", OwnerDto.builder().build(), "bindingResult", new MapBindingResult(new HashMap<>(), "owner"))
		);
	}

	@GetMapping("/owners/findOwners")
	public ResponseEntity<?> showFindOwners(@RequestParam(defaultValue = "1") int page,
												 @RequestParam(name = "lastName", required = false) String lastName) {
		// If lastName not provided, show the search form with an empty binding result
		if (lastName == null) {
			MapBindingResult bindingResult = new MapBindingResult(new HashMap<>(), "owner");
			return WelcomeController.jteTemplate(templateEngine, "owners/findOwners",
				Map.of("owner", OwnerDto.builder().build(), "bindingResult", bindingResult)
			);
		}

		// perform search and render owners list or re-render the find form with an error
		Page<OwnerDto> ownersResults = findPaginatedForOwnersLastName(page, lastName);
		if (ownersResults.isEmpty()) {
			MapBindingResult bindingResult = new MapBindingResult(new HashMap<>(), "owner");
			bindingResult.rejectValue("lastName", "notFound", "not found");
			return WelcomeController.jteTemplate(templateEngine, "owners/findOwners",
				Map.of("owner", OwnerDto.builder().lastName(lastName).build(), "bindingResult", bindingResult)
			);
		}

		// multiple or single results handled by pagination helper; build a model and delegate
		Model model = new ConcurrentModel();
		return addPaginationModel(page, model, ownersResults);
	}

	@GetMapping("/owners")
	public ResponseEntity<?> processFindForm(@RequestParam(defaultValue = "1") int page, OwnerDto owner, BindingResult result,
												  Model model) {
		// If there are any validation errors from binding the OwnerDto, log them for troubleshooting
		if (result != null && result.hasErrors()) {
			logValidationErrors(result);
		}
		// allow parameterless GET request for /owners to return all records
		if (owner.getLastName() == null) {
			owner.setLastName(""); // empty string signifies broadest possible search
		}

		// find owners by last name
		var ownersResults = findPaginatedForOwnersLastName(page, owner.getLastName());
		if (ownersResults.isEmpty()) {
			// no owners found
			result.rejectValue("lastName", "notFound", "not found");
			return ResponseEntity.status(HttpStatus.FOUND)
				.header(HttpHeaders.LOCATION, "/owners/findOwners")
				.build();
		}

		if (ownersResults.getTotalElements() == 1) {
			// 1 owner found
			owner = ownersResults.iterator().next();

			return ResponseEntity.status(HttpStatus.FOUND)
				.header(HttpHeaders.LOCATION, "/owners/" + owner.getEid())
				.build();
		}

		// multiple owners found
		return addPaginationModel(page, model, ownersResults);
	}

	private ResponseEntity<String> addPaginationModel(int page, Model model, Page<OwnerDto> paginated) {
		List<OwnerDto> listOwners = paginated.getContent();
		model.addAttribute("currentPage", page);
		model.addAttribute("totalPages", paginated.getTotalPages());
		model.addAttribute("totalItems", paginated.getTotalElements());
		model.addAttribute("listOwners", listOwners);


		TemplateOutput output = new StringOutput();
		// Pass the model as a Map so the JTE engine invokes the generated renderMap(Map) method
		templateEngine.render("owners/ownersList.jte", model.asMap(), output);

		return ResponseEntity.ok()
			.contentType(org.springframework.http.MediaType.TEXT_HTML)
			.body(output.toString());
	}

	private Page<OwnerDto> findPaginatedForOwnersLastName(int page, String lastname) {
		int pageSize = 5;
		Pageable pageable = PageRequest.of(page - 1, pageSize);
		return petClinicService.findOwnerByLastName(lastname, pageable);
	}

	@GetMapping("/owners/{ownerId:[0-9]+}/edit")
	public String initUpdateOwnerForm(@PathVariable("ownerId") int ownerId, Model model) {
		OwnerDto owner = this.owners.findOwnerById(ownerId).orElseThrow(() -> new IllegalArgumentException("Owner ID not found: " + ownerId));
		model.addAttribute("isNew", false);
		model.addAttribute(owner);
		return VIEWS_OWNER_CREATE_OR_UPDATE_FORM;
	}

	@PostMapping("/owners/{ownerId:[0-9]+}/edit")
	public String processUpdateOwnerForm(@Valid OwnerDto owner, BindingResult result, @PathVariable("ownerId") int ownerId,
										 Model model, RedirectAttributes redirectAttributes) {
		if (result.hasErrors()) {
			// Log validation errors
			logValidationErrors(result);
			// Populate model for re-rendering the form so the template has the expected attributes
			model.addAttribute("error", "There was an error in updating the owner.");
			model.addAttribute("isNew", false);
			model.addAttribute("owner", owner);
			// Expose BindingResult to the template so errors can be rendered
			model.addAttribute("bindingResult", result);
			model.addAttribute(org.springframework.validation.BindingResult.MODEL_KEY_PREFIX + "owner", result);
			return VIEWS_OWNER_CREATE_OR_UPDATE_FORM;
		}

		owner.setEid(ownerId);
		petClinicService.updateOwner(owner);
		redirectAttributes.addFlashAttribute("message", "Owner Values Updated");
		return "redirect:/owners/{ownerId}";
	}

	/**
	 * Custom handler for displaying an owner.
	 *
	 * @param ownerId the ID of the owner to display
	 * @return a ModelMap with the model attributes for the view
	 */
	@GetMapping("/owners/{ownerId:[0-9]+}")
	public ModelAndView showOwner(@PathVariable("ownerId") int ownerId) {
		// Use logical view name with owners/ prefix
		ModelAndView mav = new ModelAndView("owners/ownerDetails");
		OwnerDto owner = petClinicService.findOwnerById(ownerId).orElseThrow(() -> new IllegalArgumentException("Owner ID not found: " + ownerId));
		mav.addObject(owner);
		return mav;
	}

	private void logValidationErrors(BindingResult result) {
		if (result == null || !result.hasErrors()) {
			return;
		}
		log.warn("Validation failed: totalErrors={}", result.getErrorCount());
		for (ObjectError error : result.getAllErrors()) {
			if (error instanceof FieldError) {
				FieldError fe = (FieldError) error;
				log.warn("Field error - object='{}' field='{}' rejectedValue='{}' message='{}'",
					fe.getObjectName(), fe.getField(), fe.getRejectedValue(), fe.getDefaultMessage());
			} else {
				log.warn("Object error - object='{}' message='{}'", error.getObjectName(), error.getDefaultMessage());
			}
		}
	}

}
