package uk.anbu.spring.sample.petclinic.service.owner;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uk.anbu.spring.sample.petclinic.dto.OwnerDto;
import uk.anbu.spring.sample.petclinic.dto.PetDto;
import uk.anbu.spring.sample.petclinic.lib.GlobalUtcClock;
import uk.anbu.spring.sample.petclinic.service.owner.internal.OwnerEntity;
import uk.anbu.spring.sample.petclinic.service.owner.internal.OwnerRepository;
import uk.anbu.spring.sample.petclinic.service.pet.PetService;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OwnerService {
	private final OwnerRepository ownerRepository;
	private final PetService petService;
	private final GlobalUtcClock clock;

	public Integer register(OwnerDto dto) {
		return ownerRepository.save(toEntity(dto).eid(null).build()).getEid();
	}

	public void update(OwnerDto dto) {
		ownerRepository.save(toEntity(dto).eid(dto.getEid()).build());
	}

	public boolean exists(Integer ownerId) {
		return ownerRepository.existsById(ownerId);
	}

	@Transactional
	public Optional<OwnerDto> findById(Integer ownerId) {
		return ownerRepository.findById(ownerId)
			.map(owner -> toDto(owner, petService.findByOwnerIdWithVisits(ownerId)));
	}

	public Page<OwnerDto> findByLastName(String lastName, Pageable pageable) {
		var result = ownerRepository.findByLastName(lastName, pageable);
		var dtoList = result.getContent().stream()
			.map(owner -> toDto(owner, petService.findByOwnerId(owner.getEid())))
			.toList();
		return new PageImpl<>(dtoList, pageable, result.getTotalElements());
	}

	private OwnerEntity.OwnerEntityBuilder toEntity(OwnerDto dto) {
		return OwnerEntity.builder()
			.firstName(dto.getFirstName())
			.lastName(dto.getLastName())
			.city(dto.getCity())
			.address(dto.getAddress())
			.telephone(dto.getTelephone())
			.updateTimestampUtc(clock.sqlTimestamp());
	}

	private static OwnerDto toDto(OwnerEntity owner, List<PetDto> pets) {
		return OwnerDto.builder()
			.eid(owner.getEid())
			.firstName(owner.getFirstName())
			.lastName(owner.getLastName())
			.address(owner.getAddress())
			.city(owner.getCity())
			.telephone(owner.getTelephone())
			.pets(pets)
			.build();
	}
}
