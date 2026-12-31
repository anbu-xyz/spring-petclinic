package uk.anbu.spring.sample.petclinic.ui;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import uk.anbu.spring.sample.petclinic.service.PetClinicServiceFacade;
import uk.anbu.spring.sample.petclinic.service.config.PetClinicServiceContext;

import static com.tngtech.archunit.base.DescribedPredicate.not;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.belongToAnyOf;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(
    packages = "uk.anbu.spring.sample.petclinic.ui",
    importOptions = ImportOption.DoNotIncludeTests.class
)
class ServiceAccessTest {

    @ArchTest
    static final ArchRule ui_uses_the_service_only_through_the_facade =
        noClasses().should().dependOnClassesThat(
            resideInAPackage("uk.anbu.spring.sample.petclinic.service..")
                .and(not(belongToAnyOf(PetClinicServiceFacade.class, PetClinicServiceContext.Config.class))));
}
