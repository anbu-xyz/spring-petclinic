package uk.anbu.spring.sample.petclinic.service.pet;

import lombok.RequiredArgsConstructor;
import org.springframework.core.NestedRuntimeException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import uk.anbu.spring.sample.petclinic.dto.PetDto;
import uk.anbu.spring.sample.petclinic.dto.VisitDto;
import uk.anbu.spring.sample.petclinic.lib.GlobalUtcClock;
import uk.anbu.spring.sample.petclinic.model.Pet;
import uk.anbu.spring.sample.petclinic.service.pet.internal.PetEntity;
import uk.anbu.spring.sample.petclinic.service.pet.internal.PetRepository;
import uk.anbu.spring.sample.petclinic.service.visit.VisitService;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class PetService {
	private final PetRepository petRepository;
	private final VisitService visitService;
	private final GlobalUtcClock clock;

	public Integer register(PetDto dto) {
		var entity = PetEntity.builder()
			.birthDate(dto.getBirthDate())
			.name(dto.getName())
			.type(dto.getType().code())
			.ownerId(dto.getOwnerId())
			.updateTimestampUtc(clock.sqlTimestamp())
			.build();
		return save(entity).getEid();
	}

	public void update(Pet pet) {
		var entity = petRepository.findById(pet.eid()).orElseThrow();

		save(entity.withDetails(pet, clock.sqlTimestamp()));
	}

	public Optional<PetDto> findById(int petId) {
		return petRepository.findById(petId).map(e -> toDto(e).build());
	}

	/** Returns the owner's first pet with this name, ignoring case, or {@code null} if there is none. */
	public PetDto findByName(Integer ownerId, String petName) {
		return petRepository.findByPetName(ownerId, petName).stream()
			.findFirst()
			.map(e -> toDto(e).ownerId(ownerId).build())
			.orElse(null);
	}

	/** The owner's pets without ids or visits. */
	public List<PetDto> findSummariesByOwnerId(Integer ownerId) {
		return petRepository.findByOwnerId(ownerId).stream()
			.map(e -> toDto(e).eid(null).visits(List.of()).build())
			.toList();
	}

	/** The owner's pets ordered by name, without their visits. */
	public List<PetDto> findByOwnerId(Integer ownerId) {
		return sortedByOwnerId(ownerId)
			.map(e -> toDto(e).visits(List.of()).build())
			.toList();
	}

	/** The owner's pets ordered by name, each with its visits ordered by date. */
	public List<PetDto> findByOwnerIdWithVisits(Integer ownerId) {
		return sortedByOwnerId(ownerId)
			.map(e -> toDto(e)
				.visits(visitService.findByPetId(e.getEid()).stream()
					.sorted(Comparator.comparing(VisitDto::getVisitDate))
					.toList())
				.build())
			.toList();
	}

	private Stream<PetEntity> sortedByOwnerId(Integer ownerId) {
		return petRepository.findByOwnerId(ownerId).stream()
			.sorted(Comparator.comparing(PetEntity::getName, String.CASE_INSENSITIVE_ORDER));
	}

	private static PetDto.PetDtoBuilder toDto(PetEntity e) {
		return PetDto.builder()
			.eid(e.getEid())
			.name(e.getName())
			.type(Pet.PetType.of(e.getType()))
			.ownerId(e.getOwnerId())
			.birthDate(e.getBirthDate());
	}

	/**
	 * Saves a pet, reporting a clash with another of the owner's pet names as a
	 * {@link DataIntegrityViolationException}. The service's JPA setup does not translate it.
	 */
	private PetEntity save(PetEntity entity) {
		try {
			return petRepository.save(entity);
		}
		catch (NestedRuntimeException ex) {
			var cause = ex.getMostSpecificCause().getMessage();
			if (cause != null && cause.toLowerCase(Locale.ROOT).contains("unique_owner_pet_name")) {
				throw new DataIntegrityViolationException(cause, ex);
			}
			throw ex;
		}
	}
}
