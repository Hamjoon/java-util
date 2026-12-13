package com.cedarsoftware.util;

import static com.cedarsoftware.util.StringUtilities.commaSeparatedStringToSet;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Collections;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests for {@link StringUtilities#commaSeparatedStringToSet(String)}.
 */
@ExtendWith(MockitoExtension.class)
class StringUtilities_commaSeparatedStringToSet_Test{

    /* --------------------------------------------------------------------- */
    /*  Lifecycle hooks – nothing special is required for this stateless   */
    /*  utility method, but the methods are kept for completeness and       */
    /*  future extensions.                                                  */
    /* --------------------------------------------------------------------- */
    @BeforeAll
    static void setupBeforeAll() {
        // No global resources to initialise.
    }

    @BeforeEach
    void setupBeforeEach() {
        // No per‑test initialisation required.
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required.
    }

    /* --------------------------------------------------------------------- */
    /*  Test cases                                                          */
    /* --------------------------------------------------------------------- */

    @ParameterizedTest
    @NullAndEmptySource
    void whenInputIsNullOrEmpty_thenReturnsEmptySet(String input) {
        Set<String> result = commaSeparatedStringToSet(input);
        assertNotNull(result, "Result must never be null");
        assertTrue(result.isEmpty(), "Result should be empty for null/empty input");
        assertEquals(Collections.emptySet(), result, "Result should equal Collections.emptySet()");
    }

    @Test
    void whenInputIsOnlyWhitespace_thenReturnsEmptySet() {
        String input = "   \t  \n  ";
        Set<String> result = commaSeparatedStringToSet(input);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void whenSingleElementProvided_thenSetContainsThatElement() {
        String input = "foo";
        Set<String> result = commaSeparatedStringToSet(input);
        assertThat(result).containsExactly("foo");
    }

    @Test
    void whenElementsAreSeparatedByCommasAndSpaces_thenTheyAreTrimmedAndReturned() {
        String input = "  apple , banana,   cherry  ,date ";
        Set<String> result = commaSeparatedStringToSet(input);
        assertThat(result)
                .containsExactlyInAnyOrder("apple", "banana", "cherry", "date");
    }

    @Test
    void whenInputContainsEmptyTokens_thenTheyAreIgnored() {
        String input = "a,, ,b,,c";
        Set<String> result = commaSeparatedStringToSet(input);
        assertThat(result).containsExactlyInAnyOrder("a", "b", "c");
    }

    @Test
    void whenInputContainsDuplicateValues_thenResultHasNoDuplicates() {
        String input = "x, y, x , y ,z";
        Set<String> result = commaSeparatedStringToSet(input);
        assertThat(result).containsExactlyInAnyOrder("x", "y", "z");
        assertEquals(3, result.size(), "Duplicates must be removed");
    }

    @Test
    void whenInputHasLeadingAndTrailingCommas_thenTheyAreHandledGracefully() {
        String input = ",alpha,beta,gamma,";
        Set<String> result = commaSeparatedStringToSet(input);
        assertThat(result).containsExactlyInAnyOrder("alpha", "beta", "gamma");
    }

    @Test
    void resultIsModifiable_andIndependentFromInput() {
        String input = "one,two";
        Set<String> result = commaSeparatedStringToSet(input);
        // Modify the returned set – should not affect any internal state.
        result.add("three");
        assertThat(result).containsExactlyInAnyOrder("one", "two", "three");
    }

    /* --------------------------------------------------------------------- */
    /*  Parameterised source for more exhaustive whitespace scenarios      */
    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> whitespaceOnlyProvider() {
        return Stream.of(
                Arguments.of(" "),
                Arguments.of("\t"),
                Arguments.of("\n"),
                Arguments.of(" \t \n ")
        );
    }

    @ParameterizedTest
    @MethodSource("whitespaceOnlyProvider")
    void whenInputIsOnlyWhitespaceCharacters_thenReturnsEmptySet(String input) {
        Set<String> result = commaSeparatedStringToSet(input);
        assertTrue(result.isEmpty());
    }
}