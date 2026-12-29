package uk.anbu.spring.sample.petclinic.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import uk.anbu.spring.sample.petclinic.model.Pet;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Mutability exception (framework): Spring MVC form binding populates this class
 * through its no-argument or all-argument constructor and setters.
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PetDto {
	Integer eid;

	@NotNull
	Integer ownerId;

	@NotBlank
	String name;

	@NotNull
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	LocalDate birthDate;

	@NotNull
	Pet.PetType type;

	@Builder.Default
	List<VisitDto> visits = new ArrayList<>();

	public boolean isNew() {
		// TODO: is this needed?
		return eid == null;
	}
}
