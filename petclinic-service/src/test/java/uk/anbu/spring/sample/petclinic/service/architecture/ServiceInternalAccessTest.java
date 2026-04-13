package uk.anbu.spring.sample.petclinic.service.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

@AnalyzeClasses(
    packages = "uk.anbu.spring.sample.petclinic.service",
    importOptions = ImportOption.DoNotIncludeTests.class
)
class ServiceInternalAccessTest {

    @ArchTest
    static final ArchRule only_facade_should_access_internal_packages =
        layeredArchitecture()
            .consideringOnlyDependenciesInLayers()
            .layer("Facade").definedBy("uk.anbu.spring.sample.petclinic.service")
            .layer("Internal").definedBy("uk.anbu.spring.sample.petclinic.service.internal..")
            .whereLayer("Internal").mayOnlyBeAccessedByLayers("Facade");
}

