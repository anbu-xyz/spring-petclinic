package uk.anbu.spring.sample.petclinic.service.owner.internal;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface OwnerRepository extends CrudRepository<OwnerEntity, Integer> {

    @Query("SELECT DISTINCT owner FROM OwnerEntity owner WHERE owner.lastName LIKE :lastName% ")
    @Transactional(readOnly = true)
    Page<OwnerEntity> findByLastName(@Param("lastName") String lastName, Pageable pageable);

    @Query("SELECT owner FROM OwnerEntity owner")
    @Transactional(readOnly = true)
    Page<OwnerEntity> findAll(Pageable pageable);

}
