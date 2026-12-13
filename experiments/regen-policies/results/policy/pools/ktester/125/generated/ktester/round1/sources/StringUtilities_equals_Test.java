package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StringUtilities_equals_Test {

    private static Stream<Arguments> provideCharSequencePairs() {
        return Stream.of(// both null
        Arguments.of(null, null, true), // one null
        Arguments.of(null, "a", false), Arguments.of("a", null, false), // same reference
        Arguments.of("ref", "ref", true), // same content, both String
        Arguments.of("same", "same", true), // same content, different CharSequence implementations
        Arguments.of(new StringBuilder("sb"), new StringBuilder("sb"), true), Arguments.of(new StringBuilder("sb"), "sb", true), Arguments.of("sb", new StringBuilder("sb"), true), // different content
        Arguments.of("abc", "def", false), // different lengths
        Arguments.of("short", "longer", false), // same length but different characters
        Arguments.of("abcd", "abce", false), // empty strings
        Arguments.of("", "", true), // empty vs non‑empty
        Arguments.of("", "nonempty", false), Arguments.of("nonempty", "", false));
    }

    @Test
    void testEquals_sameReference_returnsTrue() {
        CharSequence cs = "same";
        assertTrue(StringUtilities.equals(cs, cs), "Same reference should be equal");
    }

    @Test
    void testEquals_bothNull_returnsTrue() {
        assertTrue(StringUtilities.equals(null, null), "Both null should be considered equal");
    }

    @Test
    void testEquals_oneNull_returnsFalse() {
        assertFalse(StringUtilities.equals("notnull", null), "One null should result in false");
        assertFalse(StringUtilities.equals(null, "notnull"), "One null should result in false");
    }

    @Test
    void testEquals_stringsSameContent_returnsTrue() {
        assertTrue(StringUtilities.equals("hello", "hello"));
    }

    @Test
    void testEquals_stringsDifferentContent_returnsFalse() {
        assertFalse(StringUtilities.equals("hello", "world"));
    }

    @Test
    void testEquals_stringsDifferentLength_returnsFalse() {
        assertFalse(StringUtilities.equals("short", "longer"));
    }

    @Test
    void testEquals_stringAndStringBuilderSameContent_returnsTrue() {
        CharSequence cs1 = "builder";
        CharSequence cs2 = new StringBuilder("builder");
        assertTrue(StringUtilities.equals(cs1, cs2));
    }

    @Test
    void testEquals_stringAndStringBuilderDifferentContent_returnsFalse() {
        CharSequence cs1 = "builder";
        CharSequence cs2 = new StringBuilder("different");
        assertFalse(StringUtilities.equals(cs1, cs2));
    }

    @ParameterizedTest
    @MethodSource("provideCharSequencePairs")
    void testEquals_variousCharSequences(CharSequence cs1, CharSequence cs2, boolean expected) {
        assertEquals(expected, StringUtilities.equals(cs1, cs2), () -> String.format("equals(%s, %s) should be %s", cs1, cs2, expected));
    }
}
