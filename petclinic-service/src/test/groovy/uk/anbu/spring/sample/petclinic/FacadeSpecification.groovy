package uk.anbu.spring.sample.petclinic

import org.springframework.dao.DataIntegrityViolationException
import org.springframework.data.domain.PageRequest
import spock.lang.Shared
import spock.lang.Specification
import uk.anbu.spring.sample.petclinic.dto.OwnerDto
import uk.anbu.spring.sample.petclinic.dto.PetDto
import uk.anbu.spring.sample.petclinic.dto.VetDto
import uk.anbu.spring.sample.petclinic.dto.VisitDto
import uk.anbu.spring.sample.petclinic.lib.ResettableGlobalUtcClock
import uk.anbu.spring.sample.petclinic.lib.db.DataSourceWrapper
import uk.anbu.spring.sample.petclinic.model.Pet
import uk.anbu.spring.sample.petclinic.model.Vet
import uk.anbu.spring.sample.petclinic.service.PetClinicServiceFacade
import uk.anbu.spring.sample.petclinic.service.config.PetClinicServiceContext
import uk.anbu.spring.sample.petclinic.testutil.DataSourceUtil

import java.time.LocalDate
import java.time.LocalTime

import static uk.anbu.spring.sample.petclinic.model.Vet.Type.RADIOLOGIST
import static uk.anbu.spring.sample.petclinic.model.Vet.Type.SURGEON

class FacadeSpecification extends Specification {
    @Shared
    PetClinicServiceFacade facade

    @Shared
    OwnerDto testOwner
    @Shared
    PetDto testPet
    @Shared
    VetDto testVet

    def setupSpec() {
        def config = PetClinicServiceContext.Config.builder()
                .dataSource(new DataSourceWrapper(DataSourceUtil.dataSource()))
                .clock(new ResettableGlobalUtcClock(
                        LocalDate.of(2020, 3, 4),
                        LocalTime.of(10, 10)))
                .build()
        facade = new PetClinicServiceFacade(config)
    }

    def "Able to save and retrieve owner"() {
        given:
        def owner = OwnerDto.builder()
                .firstName("first")
                .lastName("last")
                .address("1 honey blvd")
                .city("angel city")
                .telephone("1234567890")
                .build()
        Integer ownerEid = facade.registerNewOwner(owner)

        when:
        def readBack = facade.findOwnerById(ownerEid).get()
        testOwner = readBack

        then:
        CompareUtil.compareObjects(owner, readBack, ["eid", "updateTimestampUtc"])

    }

    def "Able to save and retrieve pet"() {
        given:
        def pet = PetDto.builder()
                .ownerId(testOwner.eid)
                .birthDate(LocalDate.of(2020, 3, 4))
                .name("pet name")
                .type(Pet.PetType.of("cat"))
                .build()
        def petId = facade.registerNewPet(pet)

        when:
        def readBack = facade.findPetById(petId).get()
        testPet = readBack

        then:
        CompareUtil.compareObjects(pet, readBack, ["eid", "updateTimestampUtc"])
    }

    def "Able to save and retrieve vet"() {
        given:
        def vet = VetDto.builder()
                .firstName("vet first")
                .lastName("vet last")
                .licenseNumber("RN-101")
                .email("vet@email.com")
                .phone("1234567890")
                .specialities([RADIOLOGIST, SURGEON].collect{Vet.SpecialtyType.of(it)}.toSet())
                .build()
        def vetId = facade.registerVet(vet)

        when:
        def readBack = facade.findVetById(vetId).get()
        testVet = readBack

        then:
        CompareUtil.compareObjects(vet, readBack, ["eid", "updateTimestampUtc"])
    }

    def "Able to save and retrieve visits"() {
        given:
        def visit = VisitDto.builder()
                .vetId(testVet.eid)
                .petId(testPet.eid)
                .visitDate(LocalDate.of(2020, 5, 7))
                .description("my pet was sick")
                .build()
        def visitId = facade.registerVisit(visit)

        when:
        def readBack = facade.findVisitById(visitId).get()

        then:
        CompareUtil.compareObjects(visit, readBack, ["eid", "updateTimestampUtc"])
    }

    def "Owner search reports the total number of matches across pages"() {
        given:
        7.times {
            facade.registerNewOwner(OwnerDto.builder()
                    .firstName("first$it")
                    .lastName("Pager")
                    .address("1 honey blvd")
                    .city("angel city")
                    .telephone("1234567890")
                    .build())
        }

        when:
        def page = facade.findOwnerByLastName("Pager", PageRequest.of(0, 5))

        then:
        page.content.size() == 5
        page.totalElements == 7
        page.totalPages == 2
    }

    def "Database rejects a second pet with the same name for an owner, ignoring case"() {
        given:
        def pet = { String name ->
            PetDto.builder()
                    .ownerId(testOwner.eid)
                    .birthDate(LocalDate.of(2020, 1, 1))
                    .name(name)
                    .type(Pet.PetType.of("dog"))
                    .build()
        }
        facade.registerNewPet(pet("Unique"))

        when:
        facade.registerNewPet(pet("UNIQUE"))

        then:
        def e = thrown(DataIntegrityViolationException)
        e.message.toLowerCase().contains("unique_owner_pet_name")

        when: "another pet is renamed to the taken name"
        def otherId = facade.registerNewPet(pet("Other"))
        facade.updatePet(new Pet(otherId, testOwner.eid, Pet.PetType.of("dog"), "unique", LocalDate.of(2020, 1, 1)))

        then:
        thrown(DataIntegrityViolationException)
    }

    def "Updating a pet persists the new details"() {
        given:
        def petId = facade.registerNewPet(PetDto.builder()
                .ownerId(testOwner.eid)
                .birthDate(LocalDate.of(2020, 1, 1))
                .name("Before")
                .type(Pet.PetType.of("dog"))
                .build())

        when:
        facade.updatePet(new Pet(petId, testOwner.eid, Pet.PetType.of("bird"), "After", LocalDate.of(2019, 2, 3)))
        def readBack = facade.findPetById(petId).get()

        then:
        readBack.name == "After"
        readBack.type == Pet.PetType.of("bird")
        readBack.birthDate == LocalDate.of(2019, 2, 3)
    }

    def "Owners are returned with pets ordered by name, and visits by date when read by id"() {
        given:
        def ownerId = facade.registerNewOwner(OwnerDto.builder()
                .firstName("many").lastName("Assembly").address("1 honey blvd")
                .city("angel city").telephone("1234567890").build())
        def newPet = { String name ->
            facade.registerNewPet(PetDto.builder().ownerId(ownerId).name(name)
                    .birthDate(LocalDate.of(2020, 1, 1)).type(Pet.PetType.of("dog")).build())
        }
        def zed = newPet("zed")
        newPet("Amy")
        [LocalDate.of(2020, 6, 1), LocalDate.of(2020, 2, 1)].each {
            facade.addVisit(VisitDto.builder().petId(zed).vetId(testVet.eid)
                    .visitDate(it).description("checkup").build())
        }

        when:
        def byId = facade.findOwnerById(ownerId).get()
        def search = facade.findOwnerByLastName("Assembly", PageRequest.of(0, 5))

        then:
        byId.pets*.name == ["Amy", "zed"]
        byId.pets[1].visits*.visitDate == [LocalDate.of(2020, 2, 1), LocalDate.of(2020, 6, 1)]
        search.totalElements == 1
        search.content[0].pets*.name == ["Amy", "zed"]
        search.content[0].pets.every { it.visits.isEmpty() }
        facade.findPetsForOwnerId(ownerId).every { it.visits.isEmpty() }
        facade.getPet(ownerId, "ZED").eid == zed
        facade.getPet(ownerId, "nobody") == null
    }
}
