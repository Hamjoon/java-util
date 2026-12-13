package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.CharBuffer;
import java.util.Collections;
import org.junit.jupiter.api.extension.ExtendWith;

// Mockito not actually used but kept per template
@ExtendWith(MockitoExtension.class)
class StringUtilities_equalsIgnoreCase_Test {

    private static Stream<Arguments> equalsIgnoreCaseTrueCases() {
        return Stream.of(// Reference Equality group
        Arguments.of("sample", "sample"), Arguments.of(null, null), // Case‑Insensitive Equality (regionMatches true) group
        Arguments.of("Java", "jAvA"), Arguments.of(new StringBuilder("TeSt"), new StringBuilder("tEsT")), Arguments.of("", ""), // Unicode Case Folding group
        // Turkish İ vs i
        Arguments.of("\u0130", "i"), // Greek Σ vs final sigma ς
        Arguments.of("\u03A3", "\u03C2"), // Note: German ß vs "SS" is expected FALSE, so not added here
        // Different CharSequence Implementations group
        Arguments.of(new StringBuilder("Case"), "case"), Arguments.of(new StringBuffer("Mix"), new StringBuilder("mIX")), Arguments.of(CharBuffer.wrap("Wrap"), "wRaP"), // Surrogate Pair Handling – equal case
        Arguments.of("𝔘𝔫𝔦𝔠𝔬𝔡𝔢", "𝔲𝔫𝔦𝔠𝔬𝔡𝔢"), // Non‑letter Characters – identical
        Arguments.of("123!@#", "123!@#"), // Large Identical Strings – 1000 'a's
        Arguments.of(generateRepeatedString('a', 1000), generateRepeatedString('a', 1000)), // Large strings differing only by case
        Arguments.of(generateRepeatedString('A', 1000), generateRepeatedString('a', 1000)));
    }

    private static Stream<Arguments> equalsIgnoreCaseFalseCases() {
        return Stream.of(// Null handling (one side null)
        Arguments.of(null, "nonNull"), Arguments.of("nonNull", null), // Length Mismatch group
        Arguments.of("short", "longer"), Arguments.of("", "a"), // Case‑Sensitive Mismatch (regionMatches false) group
        Arguments.of("Hello", "Helli"), Arguments.of(new StringBuilder("ABC"), new StringBuilder("ABd")), // Unicode Case Folding – false case
        Arguments.of("ß", "SS"), // Surrogate Pair Handling – length mismatch
        Arguments.of("𝔘𝔫𝔦𝔠𝔬𝔡𝔢", "𝔲𝔫𝔦𝔠𝔬𝔡𝔢X"), // Non‑letter Characters – one differing character
        Arguments.of("123!@#", "123!@$"));
    }

    /**
     * Creates a new {@link String} consisting of {@code count} repetitions of the given character.
     *
     * @param ch    the character to repeat
     * @param count how many times to repeat it
     * @return the generated string
     */
    private static String generateRepeatedString(char ch, int count) {
        char[] arr = new char[count];
        java.util.Arrays.fill(arr, ch);
        return new String(arr);
    }

    @Test
    void testEqualsIgnoreCase_whenBothReferencesAreSame_returnsTrue() {
        CharSequence cs = "SameString";
        assertTrue(StringUtilities.equalsIgnoreCase(cs, cs));
    }

    @Test
    void testEqualsIgnoreCase_whenBothNull_returnsTrue() {
        CharSequence cs1 = null;
        CharSequence cs2 = null;
        assertTrue(StringUtilities.equalsIgnoreCase(cs1, cs2));
    }

    @Test
    void testEqualsIgnoreCase_whenOneIsNull_returnsFalse() {
        assertFalse(StringUtilities.equalsIgnoreCase(null, "notNull"));
        assertFalse(StringUtilities.equalsIgnoreCase("notNull", null));
    }

    @Test
    void testEqualsIgnoreCase_whenLengthsDiffer_returnsFalse() {
        assertFalse(StringUtilities.equalsIgnoreCase("short", "longer"));
    }

    @Test
    void testEqualsIgnoreCase_whenContentEqualsIgnoringCase_returnsTrue() {
        assertTrue(StringUtilities.equalsIgnoreCase("TeSt", "tEsT"));
    }

    @Test
    void testEqualsIgnoreCase_whenContentEqualsExactly_returnsTrue() {
        assertTrue(StringUtilities.equalsIgnoreCase("Exact", "Exact"));
    }

    @Test
    void testEqualsIgnoreCase_whenContentDiffers_returnsFalse() {
        assertFalse(StringUtilities.equalsIgnoreCase("Hello", "World"));
    }

    @Test
    void testEqualsIgnoreCase_withEmptyStrings_returnsTrue() {
        assertTrue(StringUtilities.equalsIgnoreCase("", ""));
    }

    @Test
    void testEqualsIgnoreCase_withCharSequenceImplementations() {
        CharSequence sb1 = new StringBuilder("MiXeD");
        CharSequence sb2 = new StringBuffer("mixed");
        assertTrue(StringUtilities.equalsIgnoreCase(sb1, sb2));
    }

    @ParameterizedTest
    @MethodSource("equalsIgnoreCaseTrueCases")
    void testEqualsIgnoreCase_trueCases(CharSequence cs1, CharSequence cs2) {
        assertTrue(StringUtilities.equalsIgnoreCase(cs1, cs2), () -> "Expected true for inputs: [" + cs1 + "] and [" + cs2 + "]");
    }

    @ParameterizedTest
    @MethodSource("equalsIgnoreCaseFalseCases")
    void testEqualsIgnoreCase_falseCases(CharSequence cs1, CharSequence cs2) {
        assertFalse(StringUtilities.equalsIgnoreCase(cs1, cs2), () -> "Expected false for inputs: [" + cs1 + "] and [" + cs2 + "]");
    }
}