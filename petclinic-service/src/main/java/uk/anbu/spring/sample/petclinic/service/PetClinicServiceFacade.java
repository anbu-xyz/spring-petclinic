package uk.anbu.spring.sample.petclinic.service;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import uk.anbu.spring.sample.petclinic.dto.OwnerDto;
import uk.anbu.spring.sample.petclinic.dto.PetDto;
import uk.anbu.spring.sample.petclinic.dto.VetDto;
import uk.anbu.spring.sample.petclinic.dto.VisitDto;
import uk.anbu.spring.sample.petclinic.lib.GlobalUtcClock;
import uk.anbu.spring.sample.petclinic.lib.PropertySourceBuilder;
import uk.anbu.spring.sample.petclinic.model.Pet;
import uk.anbu.spring.sample.petclinic.service.config.PetClinicServiceContext;
import uk.anbu.spring.sample.petclinic.service.owner.OwnerService;
import uk.anbu.spring.sample.petclinic.service.pet.PetService;
import uk.anbu.spring.sample.petclinic.service.vet.VetService;
import uk.anbu.spring.sample.petclinic.service.visit.VisitService;

import javax.sql.DataSource;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class PetClinicServiceFacade {
	private final AnnotationConfigApplicationContext petClinicContext;

	public static PetClinicServiceFacade create(DataSource dataSource, GlobalUtcClock clock) {
		return new PetClinicServiceFacade(PetClinicServiceContext.Config.builder()
			.dataSource(dataSource)
			.clock(clock)
			.build());
	}

	public PetClinicServiceFacade(PetClinicServiceContext.Config config) {
		this.petClinicContext = new AnnotationConfigApplicationContext();

		this.petClinicContext.registerBean(GlobalUtcClock.class, config::clock);
		this.petClinicContext.registerBean(DataSource.class, config::dataSource);

		this.petClinicContext.register(PetClinicServiceContext.class);

		this.petClinicContext.getEnvironment().getPropertySources()
			.addLast(PropertySourceBuilder.forService(PetClinicServiceContext.class));

		this.petClinicContext.addBeanFactoryPostProcessor(
			PropertySourceBuilder.propertyConfigurer(PetClinicServiceContext.class));

		this.petClinicContext.refresh();
	}

	public <T> T getBean(Class<T> clazz) {
		return petClinicContext.getBean(clazz);
	}

	public GlobalUtcClock clock() {
		return petClinicContext.getBean(GlobalUtcClock.class);
	}

	public Integer registerNewOwner(OwnerDto dto) {
		return getBean(OwnerService.class).register(dto);
	}

	public void updateOwner(OwnerDto dto) {
		getBean(OwnerService.class).update(dto);
	}

	public Optional<OwnerDto> findOwnerById(Integer ownerId) {
		return getBean(OwnerService.class).findById(ownerId);
	}

	public PetDto getPet(Integer ownerEid, String petName) {
		if (!getBean(OwnerService.class).exists(ownerEid)) {
			throw new IllegalArgumentException("Owner with id #" + ownerEid + " is not present");
		}
		return getBean(PetService.class).findByName(ownerEid, petName);
	}

	public Integer registerNewPet(PetDto dto) {
		return getBean(PetService.class).register(dto);
	}

	public Integer registerVisit(VisitDto dto) {
		return getBean(VisitService.class).register(dto);
	}

	public LocalDate currentDate() {
		return clock().currentDate();
	}

	public Optional<PetDto> findPetById(int petId) {
		return getBean(PetService.class).findById(petId);
	}

	Optional<VisitDto> findVisitById(Integer visitId) {
		return getBean(VisitService.class).findById(visitId);
	}

	public void updatePet(Pet pet) {
		getBean(PetService.class).update(pet);
	}

	public List<PetDto> findPetsForOwnerId(Integer ownerId) {
		return getBean(PetService.class).findSummariesByOwnerId(ownerId);
	}

	public void addVisit(VisitDto dto) {
		getBean(VisitService.class).add(dto);
	}

	public Page<OwnerDto> findOwnerByLastName(String lastname, Pageable pageable) {
		return getBean(OwnerService.class).findByLastName(lastname, pageable);
	}

	public Integer registerVet(VetDto dto) {
		return getBean(VetService.class).register(dto);
	}

	public List<VetDto> findAllVets() {
		return getBean(VetService.class).findAll();
	}

	public Page<VetDto> findAllVetsPaginated(Pageable pageable) {
		return getBean(VetService.class).findAll(pageable);
	}

	public Object findVetById(Integer vetId) {
		return getBean(VetService.class).findById(vetId);
	}

	public Object registerNewVet(VetDto vetDto) {
		return getBean(VetService.class).register(vetDto);
	}
}
