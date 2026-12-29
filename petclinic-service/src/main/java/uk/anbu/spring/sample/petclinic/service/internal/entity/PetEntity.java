package uk.anbu.spring.sample.petclinic.service.internal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;
import uk.anbu.spring.sample.petclinic.model.Pet;
import uk.anbu.spring.sample.petclinic.service.internal.BaseEntity;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "pets")
@Getter
@ToString
@EqualsAndHashCode(of = "name")
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class PetEntity implements BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE)
	private Integer eid;

	@Column(name = "owner_id")
	private Integer ownerId;

	@Column(name = "name")
	private String name;

	@Column(name = "birth_date")
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	private LocalDate birthDate;

	@Column(name = "type")
	private String type;

	@Column(name = "update_timestamp_utc")
	@NotNull
	private Timestamp updateTimestampUtc;

	@Transient
	@Builder.Default
	private List<VisitEntity> visits = List.of();

	/** Replaces the pet's visits, which are loaded separately and not persisted with the pet. */
	public void attachVisits(List<VisitEntity> loadedVisits) {
		this.visits = List.copyOf(loadedVisits);
	}

	/** Returns a copy of this pet with the new details, leaving this instance unchanged. */
	public PetEntity withDetails(Pet details, Timestamp updatedAt) {
		return toBuilder()
			.name(details.name())
			.birthDate(details.birthDate())
			.ownerId(details.ownerId())
			.type(details.type().code())
			.updateTimestampUtc(updatedAt)
			.build();
	}

}
