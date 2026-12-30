package com.vertyll.jakartaeeapi.openapi;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import com.vertyll.jakartaeeapi.common.problem.Problems;

import static org.assertj.core.api.Assertions.assertThat;

/** The type of a problem is the address of its section in {@code docs/problems.md}, so every one needs its section. */
final class ProblemDescriptionsTest {
    private static final Pattern MESSAGE_KEY = Pattern.compile("\"(errors\\.[A-Za-z.]+[A-Za-z])\"");
    private static final List<String> CODES_OF_STATUSES =
            List.of(Problems.AUTHENTICATION_REQUIRED, Problems.ACCESS_DENIED, Problems.UNEXPECTED);

    @Test
    void everyProblemIsDescribed() throws IOException {
        String described = Files.readString(Path.of("..", "..", "docs", "problems.md"));

        assertThat(messageKeys()).isNotEmpty().allSatisfy(key -> assertThat(described).contains("code `" + key + "`"));
    }

    private static List<String> messageKeys() throws IOException {
        try (Stream<Path> files = Files.walk(Path.of(".."))) {
            return files.filter(file -> file.toString().contains("/src/main/java/"))
                .filter(file -> file.toString().endsWith(".java"))
                .flatMap(ProblemDescriptionsTest::messageKeysIn)
                .filter(key -> !CODES_OF_STATUSES.contains(key))
                .distinct()
                .toList();
        }
    }

    private static Stream<String> messageKeysIn(Path file) {
        try {
            return MESSAGE_KEY.matcher(Files.readString(file)).results().map((MatchResult found) -> found.group(1));
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }
}
