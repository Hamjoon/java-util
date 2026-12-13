package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.Collections;
import java.util.Set;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

// No mocks are required but kept for consistency with the template
@ExtendWith(MockitoExtension.class)
class StringUtilities_commaSeparatedStringToSet_Test {

    private static Stream<Arguments> validCsvProvider() {
        return Stream.of(Arguments.of("one", Set.of("one")), Arguments.of("  one  ", Set.of("one")), Arguments.of("one,two", Set.of("one", "two")), Arguments.of("one, two , three ", Set.of("one", "two", "three")), Arguments.of("a,,b,,c", Set.of("a", "b", "c")), Arguments.of("   ,   ,   ", Set.of()), // Unicode characters
        Arguments.of("α,β,γ", Set.of("α", "β", "γ")), // Additional cases from the supplied JSON
        Arguments.of("apple", Set.of("apple")), Arguments.of("  banana  ", Set.of("banana")), Arguments.of("cat, dog, fish", Set.of("cat", "dog", "fish")), Arguments.of("a,,b, ,c", Set.of("a", "b", "c")), Arguments.of("x, y, x, X", Set.of("x", "y", "X")), Arguments.of(",first,second,", Set.of("first", "second")), Arguments.of("  alpha , , beta , , , gamma  ", Set.of("alpha", "beta", "gamma")), Arguments.of("a,a,a", Set.of("a")), Arguments.of("a,\tb,\n c", Set.of("a", "b", "c")), Arguments.of("\u00A0a\u00A0,\u00A0b", Set.of("\u00A0a\u00A0", "\u00A0b")), Arguments.of("1,2,3,4,5,6,7,8,9,10", Set.of("1", "2", "3", "4", "5", "6", "7", "8", "9", "10")), Arguments.of("   a   ,   ", Set.of("a")));
    }

    /* --------------------------------------------------------------------- *
     *  Null, empty and whitespace handling                                    *
     * --------------------------------------------------------------------- */
    @ParameterizedTest
    @NullAndEmptySource
    void commaSeparatedStringToSet_returnsEmptySet_whenNullOrEmpty(String input) {
        Set<String> result = StringUtilities.commaSeparatedStringToSet(input);
        assertEquals(Collections.emptySet(), result, "Result should be an empty immutable set");
        // The returned set from the implementation for empty input is Collections.emptySet()
        // which is immutable – verify that attempting to modify it throws.
        assertThrows(UnsupportedOperationException.class, () -> result.add("x"));
    }

    @Test
    void commaSeparatedStringToSet_returnsEmptySet_whenOnlyWhitespace() {
        Set<String> result = StringUtilities.commaSeparatedStringToSet("   \t  \n");
        assertEquals(Collections.emptySet(), result);
        assertThrows(UnsupportedOperationException.class, () -> result.clear());
    }

    /* --------------------------------------------------------------------- *
     *  Normal comma‑separated strings                                         *
     * --------------------------------------------------------------------- */
    @Test
    void commaSeparatedStringToSet_parsesSimpleCsv() {
        Set<String> result = StringUtilities.commaSeparatedStringToSet("a,b,c");
        assertEquals(Set.of("a", "b", "c"), result);
    }

    @Test
    void commaSeparatedStringToSet_ignoresExtraSpacesAndEmptyTokens() {
        Set<String> result = StringUtilities.commaSeparatedStringToSet("  foo , , bar ,, baz  ,");
        // Expected: "foo", "bar", "baz" – empty tokens are filtered out
        assertEquals(Set.of("foo", "bar", "baz"), result);
    }

    @Test
    void commaSeparatedStringToSet_preservesOrderIrrelevantButAllElementsPresent() {
        // The implementation uses Collectors.toSet() (HashSet) – order is not guaranteed.
        // We only assert presence and size.
        Set<String> result = StringUtilities.commaSeparatedStringToSet("z,y,x,w");
        assertEquals(4, result.size());
        assertTrue(result.containsAll(Set.of("x", "y", "z", "w")));
    }

    @Test
    void commaSeparatedStringToSet_handlesDuplicateValues() {
        Set<String> result = StringUtilities.commaSeparatedStringToSet("dup,dup,dup");
        assertEquals(Set.of("dup"), result);
    }

    /* --------------------------------------------------------------------- *
     *  Parameterised tests for a variety of inputs                           *
     * --------------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("validCsvProvider")
    void commaSeparatedStringToSet_returnsExpectedSet(String input, Set<String> expected) {
        Set<String> actual = StringUtilities.commaSeparatedStringToSet(input);
        assertEquals(expected, actual);
    }

    /* --------------------------------------------------------------------- *
     *  Defensive test – ensure the method never returns null                *
     * --------------------------------------------------------------------- */
    @Test
    void commaSeparatedStringToSet_neverReturnsNull() {
        assertNotNull(StringUtilities.commaSeparatedStringToSet(null));
        assertNotNull(StringUtilities.commaSeparatedStringToSet(""));
        assertNotNull(StringUtilities.commaSeparatedStringToSet("   "));
    }

    @Test
    void commaSeparatedStringToSet_returnsMutableSet_whenResultNonEmpty() {
        Set<String> result = StringUtilities.commaSeparatedStringToSet("x,y");
        // The implementation uses Collectors.toSet() which returns a mutable HashSet
        assertDoesNotThrow(() -> result.add("z"));
        assertTrue(result.contains("z"));
    }

    @Test
    void commaSeparatedStringToSet_handlesNonBreakingSpacesCorrectly() {
        // Non‑breaking space (U+00A0) is not trimmed by String.trim()
        Set<String> result = StringUtilities.commaSeparatedStringToSet("\u00A0a\u00A0,\u00A0b");
        assertEquals(Set.of("\u00A0a\u00A0", "\u00A0b"), result);
    }

    @Test
    void commaSeparatedStringToSet_handlesTabsAndNewlinesInsideTokens() {
        Set<String> result = StringUtilities.commaSeparatedStringToSet("a,\tb,\n c");
        // String.trim removes leading/trailing whitespace, including tabs and newlines
        assertEquals(Set.of("a", "b", "c"), result);
    }

    @Test
    void commaSeparatedStringToSet_scalesToLargeNumberOfTokens() {
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= 20; i++) {
            sb.append(i);
            if (i < 20)
                sb.append(',');
        }
        Set<String> result = StringUtilities.commaSeparatedStringToSet(sb.toString());
        assertEquals(20, result.size());
        for (int i = 1; i <= 20; i++) {
            assertTrue(result.contains(String.valueOf(i)));
        }
    }
}