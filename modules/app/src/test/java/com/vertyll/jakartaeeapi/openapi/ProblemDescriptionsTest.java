package com.vertyll.jakartaeeapi.openapi;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import com.vertyll.jakartaeeapi.common.exception.ErrorCode;
import com.vertyll.jakartaeeapi.common.problem.CommonError;
import com.vertyll.jakartaeeapi.common.problem.Problems;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;

import static org.assertj.core.api.Assertions.assertThat;

/** The type of a problem is the address of its section in {@code docs/problems.md}, so every one needs its section. */
final class ProblemDescriptionsTest {

    private static final String HEADING = "## ";

    @Test
    void everyProblemIsDescribed() throws IOException {
        List<String> described = Files.readAllLines(Path.of("..", "..", "docs", "problems.md"))
            .stream()
            .filter(line -> line.startsWith(HEADING))
            .map(line -> line.substring(HEADING.length()))
            .toList();

        assertThat(described).containsExactlyInAnyOrderElementsOf(kindsOfProblems().map(Problems::titleOf).toList());
    }

    /** The values of the enum of every module, also of one added later. */
    private static Stream<ErrorCode> kindsOfProblems() {
        return new ClassFileImporter().withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("com.vertyll.jakartaeeapi")
            .stream()
            .filter(type -> type.isEnum() && type.isAssignableTo(ErrorCode.class))
            .map(JavaClass::reflect)
            .flatMap(type -> Stream.of(type.getEnumConstants()))
            .map(ErrorCode.class::cast)
            .filter(errorCode -> !(errorCode instanceof CommonError common && common.isOfStatus()));
    }
}
