package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

// No mocks are actually needed but kept to match the template
@ExtendWith(MockitoExtension.class)
class StringUtilities_equalsIgnoreCase_2_Test {

    private static Stream<Arguments> provideEqualIgnoreCasePairs() {
        return Stream.of(Arguments.of("abc", "ABC"), Arguments.of("Java", "java"), Arguments.of("MiXeD CaSe", "mixed case"), Arguments.of("   spaced   ", "   SPACED   "), Arguments.of("", ""), Arguments.of(null, null));
    }

    private static Stream<Arguments> provideUnequalIgnoreCasePairs() {
        return Stream.of(Arguments.of("abc", "ab"), Arguments.of("abc", "abd"), Arguments.of("test", "testing"), Arguments.of("null", null), Arguments.of(null, "null"), Arguments.of(" ", ""), Arguments.of("Hello", "HellO!"), Arguments.of("Case", "case "));
    }

    private static Stream<Arguments> provideAllJsonCases() {
        return Stream.of(// Null handling
        Arguments.of(null, null, true, "Both arguments are null – should be equal"), Arguments.of(null, "any", false, "First null, second non‑null – should be false"), Arguments.of("any", null, false, "Second null, first non‑null – should be false"), // Empty strings
        Arguments.of("", "", true, "Both strings empty – equal"), Arguments.of("", " ", false, "Empty vs single space – not equal"), // Exact case‑sensitive equality
        Arguments.of("HelloWorld", "HelloWorld", true, "Identical strings with same case"), // Case‑insensitive equality
        Arguments.of("HelloWorld", "helloworld", true, "Same letters, different case"), Arguments.of("JAVA", "java", true, "All‑uppercase vs all‑lowercase"), Arguments.of("ß", "SS", false, "German sharp‑s vs \"SS\" – should be false"), // Length mismatch
        Arguments.of("short", "longer", false, "Different lengths – shortcut false"), Arguments.of("abc", "ab", false, "Second is proper prefix – false"), // Mixed Unicode characters
        Arguments.of("café", "CAFÉ", true, "Unicode with accent – case‑insensitive true"), Arguments.of("İstanbul", "i̇stanbul", true, "Turkish dotted capital I vs lowercase i with dot – true"), // Special characters and whitespace
        Arguments.of(" line\t", " LINE\t", true, "Whitespace and tab characters – case‑insensitive true"), Arguments.of("\n\r", "\n\r", true, "Only control characters – identical"));
    }

    @Test
    void equalsIgnoreCase_sameReference_returnsTrue() {
        String s = "HelloWorld";
        assertTrue(StringUtilities.equalsIgnoreCase(s, s));
    }

    @Test
    void equalsIgnoreCase_sameContentDifferentCase_returnsTrue() {
        assertTrue(StringUtilities.equalsIgnoreCase("TeSt", "test"));
        assertTrue(StringUtilities.equalsIgnoreCase("TeSt", "TEST"));
        assertTrue(StringUtilities.equalsIgnoreCase("TeSt", "TeSt"));
    }

    @Test
    void equalsIgnoreCase_differentContent_returnsFalse() {
        assertFalse(StringUtilities.equalsIgnoreCase("abc", "abd"));
        assertFalse(StringUtilities.equalsIgnoreCase("Java", "Javascript"));
    }

    @Test
    void equalsIgnoreCase_emptyStrings_returnsTrue() {
        assertTrue(StringUtilities.equalsIgnoreCase("", ""));
    }

    @Test
    void equalsIgnoreCase_oneEmptyOneNonEmpty_returnsFalse() {
        assertFalse(StringUtilities.equalsIgnoreCase("", " "));
        assertFalse(StringUtilities.equalsIgnoreCase("a", ""));
    }

    @Test
    void equalsIgnoreCase_nullBoth_returnsTrue() {
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));
    }

    @Test
    void equalsIgnoreCase_oneNull_returnsFalse() {
        assertFalse(StringUtilities.equalsIgnoreCase(null, "notnull"));
        assertFalse(StringUtilities.equalsIgnoreCase("notnull", null));
    }

    @ParameterizedTest
    @MethodSource("provideEqualIgnoreCasePairs")
    void equalsIgnoreCase_variousEqualPairs(String s1, String s2) {
        assertTrue(StringUtilities.equalsIgnoreCase(s1, s2), () -> "Expected true for [" + s1 + "] vs [" + s2 + "]");
    }

    @ParameterizedTest
    @MethodSource("provideUnequalIgnoreCasePairs")
    void equalsIgnoreCase_variousUnequalPairs(String s1, String s2) {
        assertFalse(StringUtilities.equalsIgnoreCase(s1, s2), () -> "Expected false for [" + s1 + "] vs [" + s2 + "]");
    }

    @Test
    void equalsIgnoreCase_doesNotThrowWhenBothNull() {
        assertDoesNotThrow(() -> StringUtilities.equalsIgnoreCase(null, null));
    }

    @Test
    void equalsIgnoreCase_doesNotThrowWhenOneNull() {
        assertDoesNotThrow(() -> StringUtilities.equalsIgnoreCase(null, "test"));
        assertDoesNotThrow(() -> StringUtilities.equalsIgnoreCase("test", null));
    }

    /**
     * Executes the exhaustive list of cases defined in the JSON payload.
     * Each row contains the two input strings, the expected boolean result,
     * and a short description (used only for readability in the test name).
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("provideAllJsonCases")
    void equalsIgnoreCase_jsonDriven(String s1, String s2, boolean expected, String description) {
        boolean actual = StringUtilities.equalsIgnoreCase(s1, s2);
        assertEquals(expected, actual, () -> String.format("Case \"%s\": expected %s but got %s for inputs [%s] vs [%s]", description, expected, actual, s1, s2));
    }
}
