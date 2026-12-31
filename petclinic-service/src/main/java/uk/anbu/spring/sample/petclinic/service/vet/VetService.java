package uk.anbu.spring.sample.petclinic.service.vet;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import uk.anbu.spring.sample.petclinic.dto.VetDto;
import uk.anbu.spring.sample.petclinic.lib.GlobalUtcClock;
import uk.anbu.spring.sample.petclinic.model.Vet;
import uk.anbu.spring.sample.petclinic.service.vet.internal.VetEntity;
import uk.anbu.spring.sample.petclinic.service.vet.internal.VetRepository;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VetService {
	private final VetRepository vetRepository;
	private final GlobalUtcClock clock;

	public Integer register(VetDto dto) {
		var entity = VetEntity.builder()
			.licenseNumber(dto.getLicenseNumber())
			.firstName(dto.getFirstName())
			.lastName(dto.getLastName())
			.email(dto.getEmail())
			.phone(dto.getPhone())
			.updateTimestampUtc(clock.sqlTimestamp())
			.specialties(dto.getSpecialities().stream().map(Vet.SpecialtyType::toString).collect(Collectors.toSet()))
			.build();
		return vetRepository.save(entity).getEid();
	}

	public List<VetDto> findAll() {
		return vetRepository.findAll().stream()
			.map(VetService::toDto)
			.toList();
	}

	public Page<VetDto> findAll(Pageable pageable) {
		return vetRepository.findAll(pageable).map(VetService::toDto);
	}

	/** Looks up a vet, leaving out the contact details. */
	public Optional<VetDto> findById(Integer vetId) {
		return vetRepository.findById(vetId)
			.map(e -> VetDto.builder()
				.eid(e.getEid())
				.specialities(specialitiesOf(e))
				.licenseNumber(e.getLicenseNumber())
				.firstName(e.getFirstName())
				.lastName(e.getLastName())
				.build());
	}

	private static VetDto toDto(VetEntity e) {
		return VetDto.builder()
			.eid(e.getEid())
			.firstName(e.getFirstName())
			.lastName(e.getLastName())
			.email(e.getEmail())
			.phone(e.getPhone())
			.licenseNumber(e.getLicenseNumber())
			.specialities(specialitiesOf(e))
			.build();
	}

	private static Set<Vet.SpecialtyType> specialitiesOf(VetEntity e) {
		return e.getSpecialties().stream().map(Vet.SpecialtyType::of).collect(Collectors.toSet());
	}
}
