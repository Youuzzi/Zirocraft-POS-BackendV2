package com.zirocraft.pos.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * Executable guardrails for the isolated POS Modular Monolith namespace.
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
    static final ArchRule coreMustNotDependOnPlatform =
            noClasses()
                    .that()
                    .resideInAPackage("com.zirocraft.pos.core..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAPackage("com.zirocraft.pos.platform..");

    @ArchTest
    static final ArchRule businessMustNotDependOnInfrastructure =
            noClasses()
                    .that()
                    .resideInAPackage("com.zirocraft.pos.business..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAPackage("com.zirocraft.pos.infrastructure..")
                    .allowEmptyShould(true);

    @ArchTest
    static final ArchRule infrastructureMustNotDependOnBootstrap =
            noClasses()
                    .that()
                    .resideInAPackage("com.zirocraft.pos.infrastructure..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAPackage("com.zirocraft.pos.bootstrap..")
                    .allowEmptyShould(true);

    @ArchTest
    static final ArchRule businessModulesMustNotDependOnBootstrap =
            noClasses()
                    .that()
                    .resideInAnyPackage(
                            "com.zirocraft.pos.core..",
                            "com.zirocraft.pos.business..",
                            "com.zirocraft.pos.platform..",
                            "com.zirocraft.pos.infrastructure.."
                    )
                    .should()
                    .dependOnClassesThat()
                    .resideInAPackage("com.zirocraft.pos.bootstrap..");

    @ArchTest
    static final ArchRule domainMustNotDependOnFrameworkOrInfrastructure =
            noClasses()
                    .that()
                    .resideInAPackage("com.zirocraft.pos..domain..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(
                            "org.springframework..",
                            "jakarta.persistence..",
                            "javax.persistence..",
                            "org.hibernate..",
                            "com.zirocraft.pos.infrastructure..",
                            "com.zirocraft.pos.bootstrap.."
                    );

    @ArchTest
    static final ArchRule domainMustNotDependOnApplicationLayer =
            noClasses()
                    .that()
                    .resideInAPackage("com.zirocraft.pos..domain..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAPackage("com.zirocraft.pos..application..");

    @ArchTest
    static final ArchRule applicationMustNotDependOnTransportOrPersistenceInternals =
            noClasses()
                    .that()
                    .resideInAPackage("com.zirocraft.pos..application..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(
                            "org.springframework.web..",
                            "org.springframework.data..",
                            "org.springframework.security.web..",
                            "jakarta.persistence..",
                            "javax.persistence..",
                            "org.hibernate..",
                            "com.zirocraft.pos.infrastructure..",
                            "com.zirocraft.pos.bootstrap.."
                    )
                    .allowEmptyShould(true);

    @ArchTest
    static final ArchRule apiAdaptersMustNotAccessPersistenceInternals =
            noClasses()
                    .that()
                    .resideInAPackage("com.zirocraft.pos..api..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(
                            "org.springframework.data..",
                            "jakarta.persistence..",
                            "javax.persistence..",
                            "org.hibernate..",
                            "com.zirocraft.pos.infrastructure.persistence.."
                    )
                    .allowEmptyShould(true);

    @ArchTest
    static final ArchRule retailMustNotDependOnOtherVerticals =
            noClasses()
                    .that()
                    .resideInAPackage("com.zirocraft.pos.business.retail..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(
                            "com.zirocraft.pos.business.fnb..",
                            "com.zirocraft.pos.business.service.."
                    )
                    .allowEmptyShould(true);

    @ArchTest
    static final ArchRule fnbMustNotDependOnOtherVerticals =
            noClasses()
                    .that()
                    .resideInAPackage("com.zirocraft.pos.business.fnb..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(
                            "com.zirocraft.pos.business.retail..",
                            "com.zirocraft.pos.business.service.."
                    )
                    .allowEmptyShould(true);

    @ArchTest
    static final ArchRule serviceMustNotDependOnOtherVerticals =
            noClasses()
                    .that()
                    .resideInAPackage("com.zirocraft.pos.business.service..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(
                            "com.zirocraft.pos.business.retail..",
                            "com.zirocraft.pos.business.fnb.."
                    )
                    .allowEmptyShould(true);
}
