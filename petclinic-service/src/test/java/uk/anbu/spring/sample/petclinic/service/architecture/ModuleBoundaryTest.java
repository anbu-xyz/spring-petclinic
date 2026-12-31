package uk.anbu.spring.sample.petclinic.service.architecture;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import jakarta.persistence.Entity;
import org.junit.jupiter.api.Test;
import org.springframework.data.repository.Repository;
import org.springframework.modulith.core.ApplicationModules;

import java.util.List;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ModuleBoundaryTest {

    private static final String SERVICE = "uk.anbu.spring.sample.petclinic.service";

    private static final JavaClasses CLASSES = new ClassFileImporter()
        .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
        .importPackages(SERVICE);

    private static final List<String> FEATURES = List.of("owner", "pet", "visit", "vet");

    @Test
    void modulesRespectTheirBoundaries() {
        var modules = ApplicationModules.of(SERVICE);
        // Guards against verify() passing because no modules were detected
        assertEquals(6, modules.stream().count());
        modules.verify();
    }

    @Test
    void internalsAreUsedOnlyByTheirOwnModule() {
        for (var module : FEATURES) {
            noClasses().that().resideOutsideOfPackage(SERVICE + "." + module + "..")
                .should().dependOnClassesThat().resideInAPackage(SERVICE + "." + module + ".internal..")
                .check(CLASSES);
        }
    }

    @Test
    void onlyTheServiceIsExposed() {
        for (var module : FEATURES) {
            classes().that().resideInAPackage(SERVICE + "." + module)
                .and().arePublic().and().areTopLevelClasses()
                .should().haveSimpleNameEndingWith("Service")
                .check(CLASSES);
        }
    }

    @Test
    void entitiesAndRepositoriesAreInternal() {
        classes().that().areAnnotatedWith(Entity.class).or().areAssignableTo(Repository.class)
            .should().resideInAPackage("..internal..")
            .check(CLASSES);
    }

    @Test
    void servicesDoNotReturnEntities() {
        methods().that().arePublic()
            .and().areDeclaredInClassesThat().haveSimpleNameEndingWith("Service")
            .should(notReturnEntities())
            .check(CLASSES);
    }

    private static ArchCondition<JavaMethod> notReturnEntities() {
        return new ArchCondition<>("not return entities") {
            @Override
            public void check(JavaMethod method, ConditionEvents events) {
                for (JavaClass type : method.getReturnType().getAllInvolvedRawTypes()) {
                    if (type.isAnnotatedWith(Entity.class)) {
                        events.add(SimpleConditionEvent.violated(method,
                            method.getFullName() + " returns " + type.getName()));
                    }
                }
            }
        };
    }
}
