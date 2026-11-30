package com.zirocraft.pos.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * Executable guardrails for the isolated replacement namespace.
 */
@AnalyzeClasses(
        packages = "com.zirocraft.pos",
        importOptions = ImportOption.DoNotIncludeTests.class
)
class NewCodeBoundaryTest {

    @ArchTest
    static final ArchRule replacementMustNotDependOnLegacy =
            noClasses()
                    .should()
                    .dependOnClassesThat()
                    .resideInAPackage("com.zirocraft.billingsoftware..");

    @ArchTest
    static final ArchRule coreMustNotDependOnBusiness =
            noClasses()
                    .that()
                    .resideInAPackage("com.zirocraft.pos.core..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAPackage("com.zirocraft.pos.business..");

    @ArchTest
    static final ArchRule coreMustNotDependOnInfrastructure =
            noClasses()
                    .that()
                    .resideInAPackage("com.zirocraft.pos.core..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAPackage("com.zirocraft.pos.infrastructure..");

    @ArchTest
    static final ArchRule businessMustNotDependOnInfrastructure =
            noClasses()
                    .that()
                    .resideInAPackage("com.zirocraft.pos.business..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAPackage("com.zirocraft.pos.infrastructure..")
                    .allowEmptyShould(true);
}
