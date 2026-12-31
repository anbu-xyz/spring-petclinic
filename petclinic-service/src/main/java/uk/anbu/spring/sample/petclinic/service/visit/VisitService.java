package uk.anbu.spring.sample.petclinic.service.visit;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import uk.anbu.spring.sample.petclinic.dto.VisitDto;
import uk.anbu.spring.sample.petclinic.lib.GlobalUtcClock;
import uk.anbu.spring.sample.petclinic.service.visit.internal.VisitEntity;
import uk.anbu.spring.sample.petclinic.service.visit.internal.VisitRepository;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class VisitService {
	private final VisitRepository visitRepository;
	private final GlobalUtcClock clock;

	public Integer register(VisitDto dto) {
		var entity = VisitEntity.builder()
			.petId(dto.getPetId())
			.vetId(dto.getVetId())
			.visitDate(dto.getVisitDate())
			.description(dto.getDescription())
			.updateTimestampUtc(clock.sqlTimestamp())
			.build();
		return visitRepository.save(entity).getEid();
	}

	public void add(VisitDto dto) {
		var entity = VisitEntity.builder()
			.petId(dto.getPetId())
			.vetId(dto.getVetId())
			.visitDate(dto.getVisitDate())
			.eid(dto.getEid())
			.updateTimestampUtc(clock.sqlTimestamp())
			.description(dto.getDescription())
			.build();
		visitRepository.save(entity);
	}

	public Optional<VisitDto> findById(Integer visitId) {
		return visitRepository.findById(visitId).map(VisitService::toDto);
	}

	public List<VisitDto> findByPetId(Integer petId) {
		return visitRepository.findByPetId(petId).stream()
			.map(VisitService::toDto)
			.toList();
	}

	private static VisitDto toDto(VisitEntity e) {
		return VisitDto.builder()
			.eid(e.getEid())
			.petId(e.getPetId())
			.vetId(e.getVetId())
			.visitDate(e.getVisitDate())
			.description(e.getDescription())
			.build();
	}
}
