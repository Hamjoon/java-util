package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StringUtilities_equalsIgnoreCase_2_Test {

    private static Stream<Arguments> bothNullProvider() {
        return Stream.of(Arguments.of(null, null));
    }

    private static Stream<Arguments> oneNullProvider() {
        return Stream.of(Arguments.of(null, "abc"), Arguments.of("abc", null));
    }

    private static Stream<Arguments> emptyStringsProvider() {
        return Stream.of(Arguments.of("", ""), // already covered by oneNullProvider – kept for clarity
        Arguments.of("", null), Arguments.of(null, ""));
    }

    private static Stream<Arguments> identicalStringsProvider() {
        return Stream.of(Arguments.of("HelloWorld", "HelloWorld"), Arguments.of("123456", "123456"));
    }

    private static Stream<Arguments> differentCaseProvider() {
        return Stream.of(Arguments.of("HelloWorld", "helloworld"), Arguments.of("TeSt", "tEsT"), Arguments.of("JAVA", "java"));
    }

    private static Stream<Arguments> differentStringsProvider() {
        return Stream.of(Arguments.of("abc", "def"), Arguments.of("Java", "Kotlin"), Arguments.of("Case", "casey"));
    }

    private static Stream<Arguments> whitespaceSensitiveProvider() {
        return Stream.of(Arguments.of(" abc", "abc"), Arguments.of("abc ", "abc"), Arguments.of(" abc ", "abc"), Arguments.of("\tHello", "hello"));
    }

    /**
     * Unicode strings that Java's {@code equalsIgnoreCase} treats as equal.
     */
    private static Stream<Arguments> unicodeTrueProvider() {
        return Stream.of(// Greek sigma – case‑insensitive equality
        Arguments.of("Σ", "σ"), // Greek final sigma vs normal sigma – also equal
        Arguments.of("ς", "σ"));
    }

    /**
     * Unicode strings that Java's {@code equalsIgnoreCase} treats as NOT equal.
     */
    private static Stream<Arguments> unicodeFalseProvider() {
        return Stream.of(// German sharp‑s vs "SS"
        Arguments.of("Straße", "STRASSE"), // Turkish dotted capital I vs lowercase i with dot
        Arguments.of("İstanbul", "i̇stanbul"));
    }

    /**
     * Special‑character strings where equality should be true.
     */
    private static Stream<Arguments> specialCharsTrueProvider() {
        return Stream.of(// Whitespace characters are preserved; case is ignored
        Arguments.of(" line\t", " LINE\t"), // Non‑breaking space compared to itself
        Arguments.of("\u00A0", "\u00A0"));
    }

    @ParameterizedTest
    @MethodSource("bothNullProvider")
    void equalsIgnoreCase_bothNull_returnsTrue(String s1, String s2) {
        assertTrue(StringUtilities.equalsIgnoreCase(s1, s2), () -> "Both arguments are null – expected true");
    }

    @ParameterizedTest
    @MethodSource("identicalStringsProvider")
    void equalsIgnoreCase_identicalStrings_returnsTrue(String s1, String s2) {
        assertTrue(StringUtilities.equalsIgnoreCase(s1, s2), () -> "Identical strings (case‑sensitive) should be equal ignoring case");
    }

    @ParameterizedTest
    @MethodSource("differentCaseProvider")
    void equalsIgnoreCase_differentCase_returnsTrue(String s1, String s2) {
        assertTrue(StringUtilities.equalsIgnoreCase(s1, s2), () -> "Strings that differ only by case should be equal ignoring case");
    }

    @ParameterizedTest
    @MethodSource("emptyStringsProvider")
    void equalsIgnoreCase_emptyStrings_returnsTrue(String s1, String s2) {
        assertTrue(StringUtilities.equalsIgnoreCase(s1, s2), () -> "Two empty strings should be equal ignoring case");
    }

    @ParameterizedTest
    @MethodSource("oneNullProvider")
    void equalsIgnoreCase_oneNull_returnsFalse(String s1, String s2) {
        assertFalse(StringUtilities.equalsIgnoreCase(s1, s2), () -> "One argument is null – expected false");
    }

    @ParameterizedTest
    @MethodSource("differentStringsProvider")
    void equalsIgnoreCase_differentStrings_returnsFalse(String s1, String s2) {
        assertFalse(StringUtilities.equalsIgnoreCase(s1, s2), () -> "Completely different strings should not be equal ignoring case");
    }

    @ParameterizedTest
    @MethodSource("whitespaceSensitiveProvider")
    void equalsIgnoreCase_whitespaceDifference_returnsFalse(String s1, String s2) {
        assertFalse(StringUtilities.equalsIgnoreCase(s1, s2), () -> "Strings that differ only by surrounding whitespace are not equal (no trim)");
    }

    @ParameterizedTest(name = "[{index}] Unicode true cases")
    @MethodSource("unicodeTrueProvider")
    void equalsIgnoreCase_unicodeTrue_returnsTrue(String s1, String s2) {
        assertTrue(StringUtilities.equalsIgnoreCase(s1, s2), () -> "Unicode case‑insensitive equality expected to be true");
    }

    @ParameterizedTest(name = "[{index}] Special characters true cases")
    @MethodSource("specialCharsTrueProvider")
    void equalsIgnoreCase_specialCharsTrue_returnsTrue(String s1, String s2) {
        assertTrue(StringUtilities.equalsIgnoreCase(s1, s2), () -> "Special‑character comparison expected to be true");
    }

    @ParameterizedTest(name = "[{index}] Unicode false cases")
    @MethodSource("unicodeFalseProvider")
    void equalsIgnoreCase_unicodeFalse_returnsFalse(String s1, String s2) {
        assertFalse(StringUtilities.equalsIgnoreCase(s1, s2), () -> "Unicode case‑insensitive equality expected to be false");
    }
}
