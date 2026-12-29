package uk.anbu.spring.sample.petclinic.ui.system;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import uk.anbu.spring.sample.petclinic.dto.OwnerDto;
import uk.anbu.spring.sample.petclinic.dto.PetDto;
import uk.anbu.spring.sample.petclinic.dto.VetDto;
import uk.anbu.spring.sample.petclinic.dto.VisitDto;
import uk.anbu.spring.sample.petclinic.model.Pet;
import uk.anbu.spring.sample.petclinic.model.Vet;
import uk.anbu.spring.sample.petclinic.service.PetClinicServiceFacade;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Seeds sample data when the {@code demo} profile is active. Does nothing if the
 * database already holds owners or vets.
 */
@Component
@Profile("demo")
@RequiredArgsConstructor
@Slf4j
public class DemoDataSeeder implements ApplicationRunner {

	private final PetClinicServiceFacade facade;

	@Override
	public void run(ApplicationArguments args) {
		if (facade.findOwnerByLastName("", PageRequest.of(0, 1)).getTotalElements() > 0
			|| !facade.findAllVets().isEmpty()) {
			log.info("Demo data not seeded: the database already has data");
			return;
		}

		int carter = vet("James", "Carter", "VET-001", Vet.Type.GENERAL);
		int leary = vet("Helen", "Leary", "VET-002", Vet.Type.RADIOLOGIST);
		int douglas = vet("Linda", "Douglas", "VET-003", Vet.Type.SURGEON, Vet.Type.DENTIST);

		int franklin = owner("George", "Franklin", "110 W. Liberty St.", "Madison", "6085551023");
		int betty = owner("Betty", "Davis", "638 Cardinal Ave.", "Sun Prairie", "6085551749");
		int rodriquez = owner("Eduardo", "Rodriquez", "2693 Commerce St.", "McFarland", "6085558763");
		int harold = owner("Harold", "Davis", "563 Friendly St.", "Windsor", "6085553198");
		int mctavish = owner("Peter", "McTavish", "2387 S. Fair Way", "Madison", "6085552765");
		int coleman = owner("Jean", "Coleman", "105 N. Lake St.", "Monona", "6085552654");

		pet(franklin, "Leo", Pet.Type.CAT, LocalDate.of(2018, 9, 7));
		pet(betty, "Basil", Pet.Type.HAMSTER, LocalDate.of(2022, 8, 6));
		int rosy = pet(rodriquez, "Rosy", Pet.Type.DOG, LocalDate.of(2019, 4, 17));
		pet(rodriquez, "Jewel", Pet.Type.DOG, LocalDate.of(2020, 3, 7));
		pet(harold, "Iggy", Pet.Type.LIZARD, LocalDate.of(2021, 11, 30));
		pet(mctavish, "George", Pet.Type.SNAKE, LocalDate.of(2017, 1, 20));
		int samantha = pet(coleman, "Samantha", Pet.Type.CAT, LocalDate.of(2016, 9, 4));
		int max = pet(coleman, "Max", Pet.Type.CAT, LocalDate.of(2016, 9, 4));

		visit(rosy, douglas, 200, "dental check");
		visit(samantha, carter, 90, "rabies shot");
		visit(max, leary, 30, "x-ray of left paw");

		log.info("Demo data seeded");
	}

	private int vet(String firstName, String lastName, String license, Vet.Type... specialities) {
		Set<Vet.SpecialtyType> types = Arrays.stream(specialities)
			.map(Vet.SpecialtyType::of)
			.collect(Collectors.toSet());
		return facade.registerVet(VetDto.builder()
			.firstName(firstName)
			.lastName(lastName)
			.licenseNumber(license)
			.email(firstName.toLowerCase() + "." + lastName.toLowerCase() + "@example.com")
			.phone("6085550100")
			.specialities(types)
			.build());
	}

	private int owner(String firstName, String lastName, String address, String city, String telephone) {
		return facade.registerNewOwner(OwnerDto.builder()
			.firstName(firstName)
			.lastName(lastName)
			.address(address)
			.city(city)
			.telephone(telephone)
			.build());
	}

	private int pet(int ownerId, String name, Pet.Type type, LocalDate birthDate) {
		return facade.registerNewPet(PetDto.builder()
			.ownerId(ownerId)
			.name(name)
			.type(Pet.PetType.of(type))
			.birthDate(birthDate)
			.build());
	}

	private void visit(int petId, int vetId, int daysAgo, String description) {
		facade.registerVisit(VisitDto.builder()
			.petId(petId)
			.vetId(vetId)
			.visitDate(facade.currentDate().minusDays(daysAgo))
			.description(description)
			.build());
	}
}
