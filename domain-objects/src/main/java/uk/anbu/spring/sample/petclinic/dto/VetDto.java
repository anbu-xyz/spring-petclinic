package uk.anbu.spring.sample.petclinic.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import uk.anbu.spring.sample.petclinic.model.Vet;

import java.io.Serializable;
import java.util.Set;

/**
 * Mutability exception (framework): Spring MVC form binding populates this class
 * through its no-argument or all-argument constructor and setters.
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VetDto implements Serializable {
	Integer eid;

	@NotBlank
	@Size(max = 30)
	String firstName;

	@NotBlank
	@Size(max = 30)
	String lastName;

	@NotBlank
	@Size(max = 30)
	String licenseNumber;

	@NotBlank
	@Size(max = 100)
	String email;

	@NotBlank
	@Size(max = 20)
	String phone;

	@NotNull
	@NotEmpty
	Set<Vet.SpecialtyType> specialities;

	public boolean isNew() {
		// TODO: is this needed?
		return eid == null;
	}

}
