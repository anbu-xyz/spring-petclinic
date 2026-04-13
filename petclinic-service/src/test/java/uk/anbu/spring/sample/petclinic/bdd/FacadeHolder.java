package uk.anbu.spring.sample.petclinic.bdd;

import uk.anbu.spring.sample.petclinic.lib.ResettableGlobalUtcClock;
import uk.anbu.spring.sample.petclinic.lib.db.DataSourceWrapper;
import uk.anbu.spring.sample.petclinic.service.PetClinicServiceFacade;
import uk.anbu.spring.sample.petclinic.service.internal.PetClinicServiceContext;
import uk.anbu.spring.sample.petclinic.testutil.DataSourceUtil;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Lazily initialises a single {@link PetClinicServiceFacade} instance shared
 * across all Cucumber step definitions within a test run.
 */
public final class FacadeHolder {

    private static volatile PetClinicServiceFacade instance;

    private FacadeHolder() {
    }

    public static PetClinicServiceFacade facade() {
        if (instance == null) {
            synchronized (FacadeHolder.class) {
                if (instance == null) {
                    PetClinicServiceContext.Config config = PetClinicServiceContext.Config.builder()
                        .dataSource(new DataSourceWrapper(DataSourceUtil.dataSource()))
                        .clock(new ResettableGlobalUtcClock(
                            LocalDate.of(2020, 3, 4),
                            LocalTime.of(10, 10)))
                        .build();
                    instance = new PetClinicServiceFacade(config);
                }
            }
        }
        return instance;
    }
}

