package uk.anbu.spring.sample.petclinic.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Mutability exception (framework): Spring MVC form binding populates this class
 * through its no-argument or all-argument constructor and setters.
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VisitDto {
	private Integer eid;

	// @NotNull
	private Integer vetId;

	@NotNull
	private Integer petId;

	@DateTimeFormat(pattern = "yyyy-MM-dd")
	@NotNull
	private LocalDate visitDate;

	@NotBlank
	@Size(max = 255)
	private String description;

	public boolean isNew() {
		// TODO: is this needed?
		return eid == null;
	}
}
