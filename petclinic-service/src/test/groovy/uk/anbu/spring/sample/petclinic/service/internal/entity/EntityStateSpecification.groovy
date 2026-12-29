package uk.anbu.spring.sample.petclinic.service.internal.entity

import spock.lang.Specification
import uk.anbu.spring.sample.petclinic.model.Pet

import java.sql.Timestamp
import java.time.LocalDate

class EntityStateSpecification extends Specification {

    def "Updating a pet's details returns a new instance and leaves the original unchanged"() {
        given:
        def original = PetEntity.builder().eid(1).ownerId(2).name("Leo").type("cat")
                .birthDate(LocalDate.of(2020, 1, 1)).build()
        def updatedAt = Timestamp.valueOf("2021-05-06 07:08:09")

        when:
        def updated = original.withDetails(
                new Pet(1, 2, Pet.PetType.of("dog"), "Max", LocalDate.of(2019, 2, 3)), updatedAt)

        then:
        updated.eid == 1
        updated.name == "Max"
        updated.type == "DOG"
        updated.birthDate == LocalDate.of(2019, 2, 3)
        updated.updateTimestampUtc == updatedAt
        original.name == "Leo"
        original.type == "cat"
    }

    def "Attached pets and visits are copied and cannot be modified from outside"() {
        given:
        def owner = OwnerEntity.builder().build()
        def pet = PetEntity.builder().build()
        def pets = [pet]
        def visits = [VisitEntity.builder().build()]

        when:
        owner.attachPets(pets)
        pet.attachVisits(visits)
        pets.clear()
        visits.clear()

        then:
        owner.pets.size() == 1
        pet.visits.size() == 1

        when:
        owner.pets.clear()

        then:
        thrown(UnsupportedOperationException)

        when:
        pet.visits.clear()

        then:
        thrown(UnsupportedOperationException)
    }

    def "A vet's specialties are exposed read-only"() {
        given:
        def vet = VetEntity.builder().specialties(["SURGEON"] as Set).build()

        when:
        vet.specialties.add("DENTIST")

        then:
        thrown(UnsupportedOperationException)
    }

    def "Owners are equal only when they have the same id"() {
        expect:
        OwnerEntity.builder().eid(1).build() == OwnerEntity.builder().eid(1).lastName("other").build()
        OwnerEntity.builder().eid(1).build() != OwnerEntity.builder().eid(2).build()
    }
}
