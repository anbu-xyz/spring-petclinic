package uk.anbu.spring.sample.petclinic.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import lombok.Builder;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * Mutability exception (framework): Spring MVC form binding populates this class
 * through its no-argument or all-argument constructor and setters.
 */
@Data
@Builder
public class OwnerDto {
	private Integer eid;

	@NotBlank
	@Size(max = 30)
	private String firstName;

	@NotBlank
	@Size(max = 30)
	private String lastName;

	@NotBlank
	@Size(max = 255)
	private String address;

	@NotBlank
	@Size(max = 80)
	private String city;

	@NotBlank
	@Pattern(regexp = "\\d{10}", message = "{telephone.invalid}")
	private String telephone;

	@Builder.Default
	private List<PetDto> pets = new ArrayList<>();

	public boolean isNew() {
		// TODO: is this needed?
		return eid == null;
	}
}
