package uk.anbu.spring.sample.petclinic.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import uk.anbu.spring.sample.petclinic.dto.OwnerDto;
import uk.anbu.spring.sample.petclinic.dto.PetDto;
import uk.anbu.spring.sample.petclinic.dto.VetDto;
import uk.anbu.spring.sample.petclinic.dto.VisitDto;
import org.springframework.stereotype.Service;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;
import uk.anbu.spring.sample.petclinic.model.Pet;

@DataJpaTest(includeFilters = @ComponentScan.Filter(Service.class))
// Ensure that if the mysql profile is active we connect to the real database:
@AutoConfigureTestDatabase(replace = Replace.NONE)
// @TestPropertySource("/application-postgres.properties")
@Disabled
class ClinicServiceTests {

    @Autowired
    protected PetClinicServiceFacade facade;

    Pageable pageable;

    @Test
	@Sql("classpath:db/h2/data.sql")
    void shouldFindOwnersByLastName() {
        Page<OwnerDto> owners = facade.findOwnerByLastName("Davis", pageable);
        assertThat(owners).hasSize(2);

        owners = facade.findOwnerByLastName("Daviss", pageable);
        assertThat(owners).isEmpty();
    }

    @Test
	@Sql("classpath:db/h2/data.sql")
    void shouldFindSingleOwnerWithPet() {
        Optional<OwnerDto> ownerOpt = facade.findOwnerById(1);
        assertThat(ownerOpt).isPresent();
        OwnerDto owner = ownerOpt.get();
        assertThat(owner.getLastName()).startsWith("Franklin");
        assertThat(owner.getPets()).hasSize(1);
        assertThat(owner.getPets().get(0).getType()).isNotNull();
    }

    @Test
    @Transactional
	@Sql("classpath:db/h2/data.sql")
    void shouldInsertOwner() {
        Page<OwnerDto> owners = facade.findOwnerByLastName("Schultz", pageable);
        int found = (int) owners.getTotalElements();

        OwnerDto owner = OwnerDto.builder()
            .firstName("Sam")
            .lastName("Schultz")
            .address("4, Evans Street")
            .city("Wollongong")
            .telephone("4444444444")
            .build();
        Integer eid = facade.registerNewOwner(owner);
        assertThat(eid).isNotZero();

        owners = facade.findOwnerByLastName("Schultz", pageable);
        assertThat(owners.getTotalElements()).isEqualTo(found + 1);
    }

    @Test
    @Transactional
	@Sql("classpath:db/h2/data.sql")
    void shouldUpdateOwner() {
        Optional<OwnerDto> ownerOpt = facade.findOwnerById(1);
        assertThat(ownerOpt).isPresent();
        OwnerDto owner = ownerOpt.get();
        String oldLastName = owner.getLastName();
        String newLastName = oldLastName + "X";

        owner.setLastName(newLastName);
        facade.updateOwner(owner);

        // retrieving new name from database
        owner = facade.findOwnerById(1).get();
        assertThat(owner.getLastName()).isEqualTo(newLastName);
    }

    @Test
    @Transactional
	@Sql("classpath:db/h2/data.sql")
    void shouldInsertPetIntoDatabaseAndGenerateId() {
        Optional<OwnerDto> ownerOpt = facade.findOwnerById(6);
        assertThat(ownerOpt).isPresent();
        OwnerDto owner6 = ownerOpt.get();
        int found = owner6.getPets().size();

        PetDto pet = PetDto.builder()
            .name("bowser")
            .type(Pet.PetType.of("dog"))
            .birthDate(LocalDate.now())
            .ownerId(6)
            .build();
        Integer petEid = facade.registerNewPet(pet);
        assertThat(petEid).isNotNull();

        owner6 = facade.findOwnerById(6).get();
        assertThat(owner6.getPets()).hasSize(found + 1);
    }

    @Test
    @Transactional
	@Sql("classpath:db/h2/data.sql")
    void shouldUpdatePetName() {
        Optional<PetDto> petOpt = facade.findPetById(7);
        assertThat(petOpt).isPresent();
        PetDto pet7 = petOpt.get();
        String oldName = pet7.getName();

        String newName = oldName + "X";
        pet7.setName(newName);
        facade.updatePet(new uk.anbu.spring.sample.petclinic.model.Pet(
            pet7.getEid(), pet7.getOwnerId(), pet7.getType(), pet7.getName(), pet7.getBirthDate()));

        pet7 = facade.findPetById(7).get();
        assertThat(pet7.getName()).isEqualTo(newName);
    }

    @Test
	@Sql("classpath:db/h2/data.sql")
	void shouldFindVets() {
        List<VetDto> vets = facade.findAllVets();

        assertThat(vets).isNotEmpty();
    }

    @Test
    @Transactional
	@Sql("classpath:db/h2/data.sql")
    void shouldAddNewVisitForPet() {
        VisitDto visit = VisitDto.builder()
            .petId(7)
            .description("test")
            .visitDate(LocalDate.now())
            .build();
		Integer visitEid = facade.registerVisit(visit);
		assertThat(visitEid).isNotNull();
	}

	@Test
	@Sql("classpath:db/h2/data.sql")
	void shouldFindVisitsByPetId() {
		List<PetDto> pets = facade.findPetsForOwnerId(6);
		assertThat(pets).isNotEmpty();
		PetDto pet7 = pets.stream().filter(p -> p.getEid() != null && p.getEid() == 7).findFirst().orElse(null);
		assertThat(pet7).isNotNull();
	}

}
