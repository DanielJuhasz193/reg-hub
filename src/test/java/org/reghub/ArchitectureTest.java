package org.reghub;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import jakarta.persistence.Entity;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.RestController;

@AnalyzeClasses(packages = "org.reghub", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

  // API layer must not access repositories directly
  @ArchTest
  static ArchRule controllers_must_not_access_repositories =
      noClasses()
          .that()
          .resideInAPackage("..api..")
          .should()
          .dependOnClassesThat()
          .areAnnotatedWith(Repository.class);

  // Service layer must not depend on @RestController classes
  @ArchTest
  static ArchRule services_must_not_depend_on_controllers =
      noClasses()
          .that()
          .resideInAPackage("..service..")
          .should()
          .dependOnClassesThat()
          .areAnnotatedWith(RestController.class);

  // @RestController classes must live in *.api packages
  @ArchTest
  static ArchRule rest_controllers_must_be_in_api_packages =
      classes().that().areAnnotatedWith(RestController.class).should().resideInAPackage("..api..");

  // @Entity classes must live in *.domain packages
  @ArchTest
  static ArchRule entities_must_be_in_domain_packages =
      classes().that().areAnnotatedWith(Entity.class).should().resideInAPackage("..domain..");

  // @Repository classes must live in *.repository packages
  @ArchTest
  static ArchRule repositories_must_be_in_repository_packages =
      classes()
          .that()
          .areAnnotatedWith(Repository.class)
          .should()
          .resideInAPackage("..repository..");

  // Filters must live in auth.filter package
  @ArchTest
  static ArchRule filters_must_be_in_auth_filter_package =
      classes()
          .that()
          .haveSimpleNameEndingWith("Filter")
          .and()
          .resideInAPackage("org.reghub..")
          .should()
          .resideInAPackage("..auth.filter..");
}
