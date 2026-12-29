package uk.anbu.spring.sample.petclinic.ui.system;

import org.junit.jupiter.api.Test;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import uk.anbu.spring.sample.petclinic.lib.DefaultGlobalUtcClock;
import uk.anbu.spring.sample.petclinic.service.PetClinicServiceFacade;

import static org.assertj.core.api.Assertions.assertThat;

class DemoDataSeederTests {

	@Test
	void seedsAnEmptyDatabaseOnlyOnce() {
		var dataSource = new DriverManagerDataSource("jdbc:h2:mem:demoseed;DB_CLOSE_DELAY=-1", "sa", "");
		var facade = PetClinicServiceFacade.create(dataSource, new DefaultGlobalUtcClock());
		var seeder = new DemoDataSeeder(facade);

		seeder.run(new DefaultApplicationArguments());
		seeder.run(new DefaultApplicationArguments());

		var owners = facade.findOwnerByLastName("", PageRequest.of(0, 20));
		assertThat(owners.getTotalElements()).isEqualTo(6);
		assertThat(facade.findAllVets()).hasSize(3);

		var coleman = facade.findOwnerByLastName("Coleman", PageRequest.of(0, 5)).getContent().get(0);
		var pets = facade.findOwnerById(coleman.getEid()).orElseThrow().getPets();
		assertThat(pets).hasSize(2).allSatisfy(pet -> assertThat(pet.getVisits()).hasSize(1));
	}
}
