package com.epltracker.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;
import static org.assertj.core.api.Assertions.assertThat;

@AnalyzeClasses(packages = "com.epltracker")
class ArchitectureRulesTest {

    @ArchTest
    static final ArchRule domain_has_no_technology_or_outer_dependencies = noClasses()
            .that().resideInAPackage("..domain..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "org.springframework..", "jakarta.persistence..", "com.fasterxml.jackson..",
                    "..application..", "..adapter..", "..config..");

    @ArchTest
    static final ArchRule domain_has_no_spring_annotations = classes()
            .that().resideInAPackage("..domain..")
            .should().notBeMetaAnnotatedWith("org.springframework.stereotype.Component")
            .andShould().notBeMetaAnnotatedWith("org.springframework.transaction.annotation.Transactional");

    @ArchTest
    static final ArchRule application_does_not_depend_on_adapters_or_web_jpa = noClasses()
            .that().resideInAPackage("..application..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "..adapter..", "org.springframework.web..", "jakarta.persistence..");

    @ArchTest
    static final ArchRule application_has_no_spring_annotations = classes()
            .that().resideInAPackage("..application..")
            .should().notBeMetaAnnotatedWith("org.springframework.stereotype.Component")
            .andShould().notBeMetaAnnotatedWith("org.springframework.transaction.annotation.Transactional");

    @ArchTest
    static final ArchRule input_adapters_do_not_depend_on_output_adapters = noClasses()
            .that().resideInAPackage("..adapter.in..")
            .should().dependOnClassesThat().resideInAnyPackage("..adapter.out..");

    @ArchTest
    static final ArchRule output_adapters_do_not_depend_on_input_adapters = noClasses()
            .that().resideInAPackage("..adapter.out..")
            .should().dependOnClassesThat().resideInAnyPackage("..adapter.in..");

    @ArchTest
    static final ArchRule output_adapters_do_not_depend_on_each_other = slices()
            .matching("com.epltracker.adapter.out.(*)..")
            .should().notDependOnEachOther();

    @Test
    void should_import_all_application_packages() {
        JavaClasses classes = new ClassFileImporter().importPackages("com.epltracker");

        assertThat(classes.contain("com.epltracker.EplTrackerApplication")).isTrue();
    }
}
