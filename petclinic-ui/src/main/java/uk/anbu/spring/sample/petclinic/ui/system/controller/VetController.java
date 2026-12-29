package uk.anbu.spring.sample.petclinic.ui.system.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import uk.anbu.spring.sample.petclinic.dto.VetDto;
import uk.anbu.spring.sample.petclinic.model.Vet;
import uk.anbu.spring.sample.petclinic.service.PetClinicServiceFacade;

@Controller
@RequiredArgsConstructor
@Slf4j
public class VetController {


	private final PetClinicServiceFacade facade;

    @GetMapping("/vets.html")
    public String showVetList(@RequestParam(defaultValue = "1") int page, Model model) {
        Page<VetDto> paginated = findPaginated(Math.max(page, 1));
        if (page < 1 || page > Math.max(paginated.getTotalPages(), 1)) {
            return "redirect:/vets.html?page=1";
        }
        return addPaginationModel(page, paginated, model);
    }

    @InitBinder("vetDto")
    public void setAllowedFields(WebDataBinder dataBinder) {
        dataBinder.setAllowedFields("firstName", "lastName", "email", "phone", "licenseNumber", "specialities");
    }

    @GetMapping("/registerNewVet.html")
    public String registerNewVet(Model model) {
        prepareFormModel(model);
        return "vets/registerNewVet";
    }

	@PostMapping("/registerNewVet.html")
	public String registerNewVet(@Valid VetDto vetDto, BindingResult result,
								 RedirectAttributes redirectAttributes, Model model) {
        if (result.hasErrors()) {
            logValidationErrors(result);
            prepareFormModel(model);
            model.addAttribute("bindingResult", result);
            return "vets/registerNewVet";
        }

		facade.registerNewVet(vetDto);
		redirectAttributes.addFlashAttribute("message", "New Vet Created");
		return "redirect:/vets.html";
	}

    private void prepareFormModel(Model model) {
        model.addAttribute("title", "Register New Vet");
        List<String> specializations = Arrays.stream(Vet.Type.values())
            .map(Enum::name)
            .toList();
        model.addAttribute("specializations", specializations);
    }

    private String addPaginationModel(int page, Page<VetDto> paginated, Model model) {
        List<VetDto> listVets = paginated.getContent();
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", paginated.getTotalPages());
        model.addAttribute("totalItems", paginated.getTotalElements());
        model.addAttribute("listVets", listVets);
        return "vets/vetList";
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

    private Page<VetDto> findPaginated(int page) {
        int pageSize = 5;
        Pageable pageable = PageRequest.of(page - 1, pageSize);
        return facade.findAllVetsPaginated(pageable);
    }

    @GetMapping({ "/vets" })
    public @ResponseBody Map<String, List<VetDto>> showResourcesVetList() {
        // Here we are returning a map with a "vetList" key rather than a collection of Vet
        // objects so it is simpler for JSON/Object mapping
		List<VetDto> allVets = facade.findAllVets();
		return Map.of("vetList", allVets);
	}

}
