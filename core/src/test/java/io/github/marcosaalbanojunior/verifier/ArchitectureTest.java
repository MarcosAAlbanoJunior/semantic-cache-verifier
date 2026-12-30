package io.github.marcosaalbanojunior.verifier;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(packages = "io.github.marcosaalbanojunior.verifier", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    @ArchTest
    static final ArchRule coreUsesOnlyTheJdk = classes()
            .should().onlyDependOnClassesThat()
            .resideInAnyPackage("io.github.marcosaalbanojunior.verifier..", "java..")
            .because("o núcleo é Java puro (ADR-0003): sem Spring, sem bibliotecas de terceiros");
}
