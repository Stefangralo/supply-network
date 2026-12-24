package com.supplynet;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/** Dependencies point inwards: adapters, then application, then domain. */
@AnalyzeClasses(packages = "com.supplynet", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    @ArchTest
    static final ArchRule domainIsPlainJava = classes().that().resideInAPackage("..domain..")
            .should().onlyDependOnClassesThat().resideInAnyPackage("java..", "com.supplynet..domain..");

    @ArchTest
    static final ArchRule applicationIgnoresAdapters = noClasses().that().resideInAPackage("..application..")
            .should().dependOnClassesThat().resideInAnyPackage("..adapter..", "jakarta.persistence..");

    @ArchTest
    static final ArchRule drivingAdaptersUseDrivingPorts = noClasses().that().resideInAPackage("..adapter.driving..")
            .should().dependOnClassesThat().resideInAnyPackage("..adapter.driven..", "..port.driven..");

    @ArchTest
    static final ArchRule drivenAdaptersIgnoreDrivingSide = noClasses().that().resideInAPackage("..adapter.driven..")
            .should().dependOnClassesThat().resideInAnyPackage("..adapter.driving..", "..port.driving..");
}
