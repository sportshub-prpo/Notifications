package si.sporthub.notifications.api;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(packages = "si.sporthub.notifications")
class ArchitectureTest {

    @ArchTest
    static final ArchRule persistenceShouldNotDependOnServicesOrApi =
            noClasses().that().resideInAPackage("..persistence..")
                    .should().dependOnClassesThat().resideInAnyPackage("..services..", "..api..");

    @ArchTest
    static final ArchRule servicesShouldNotDependOnApi =
            noClasses().that().resideInAPackage("..services..")
                    .should().dependOnClassesThat().resideInAPackage("..api..");

    @ArchTest
    static final ArchRule apiShouldNotUseRepositoriesOrEntityManagerDirectly =
            noClasses().that().resideInAPackage("..api..")
                    .should().dependOnClassesThat().haveSimpleNameEndingWith("Repository")
                    .orShould().dependOnClassesThat().haveFullyQualifiedName("jakarta.persistence.EntityManager");
}
