package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static com.cedarsoftware.util.StringUtilities.removeLeadingAndTrailingQuotes;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StringUtilities_removeLeadingAndTrailingQuotes_Test {

    private static Stream<Arguments> removeQuotesProvider() {
        return Stream.of(// -----------------------------------------------------------------
        // Null and empty
        // -----------------------------------------------------------------
        Arguments.of(null, null), Arguments.of("", ""), // -----------------------------------------------------------------
        // No quotes at all
        // -----------------------------------------------------------------
        Arguments.of("hello", "hello"), Arguments.of("Foo", "Foo"), Arguments.of("Hello World", "Hello World"), // -----------------------------------------------------------------
        // Single leading / trailing quotes
        // -----------------------------------------------------------------
        Arguments.of("\"hello", "hello"), Arguments.of("hello\"", "hello"), Arguments.of("\"Foo", "Foo"), Arguments.of("Foo\"", "Foo"), // -----------------------------------------------------------------
        // Both leading and trailing quotes
        // -----------------------------------------------------------------
        Arguments.of("\"hello\"", "hello"), Arguments.of("\"Foo\"", "Foo"), Arguments.of("\"Hello World\"", "Hello World"), // -----------------------------------------------------------------
        // Multiple leading / trailing quotes
        // -----------------------------------------------------------------
        Arguments.of("\"\"\"hello", "hello"), Arguments.of("hello\"\"\"", "hello"), Arguments.of("\"\"Bar", "Bar"), Arguments.of("Bar\"\"", "Bar"), Arguments.of("\"\"Foo\"\"", "Foo"), Arguments.of("\"\"\"Hello\"\"\"", "Hello"), // four on each side
        Arguments.of("\"\"\"\"hello\"\"\"\"", "hello"), // -----------------------------------------------------------------
        // Mixed leading and trailing quotes of different counts
        // -----------------------------------------------------------------
        Arguments.of("\"\"Foo\"\"", "Foo"), Arguments.of("\"\"\"Hello\"\"\"", "Hello"), Arguments.of("\"\"\"Hello World\"\"", "Hello World"), Arguments.of("\"\"\"Embedded \"quote\" inside\"\"\"", "Embedded \"quote\" inside"), // -----------------------------------------------------------------
        // Strings consisting only of quotes
        // -----------------------------------------------------------------
        Arguments.of("\"", ""), Arguments.of("\"\"", ""), Arguments.of("\"\"\"\"", ""), // six quotes
        Arguments.of("\"\"\"\"\"\"", ""), // -----------------------------------------------------------------
        // Internal quotes must stay untouched
        // -----------------------------------------------------------------
        Arguments.of("\"He said, \\\"Hi\\\"!\"", "He said, \\\"Hi\\\"!"), Arguments.of("\"\"\"This is \"really\" weird.\"\"\"", "This is \"really\" weird."), // -----------------------------------------------------------------
        // Quotes not at the very start/end because of surrounding spaces
        // -----------------------------------------------------------------
        Arguments.of(" \"hello\" ", " \"hello\" "), Arguments.of("   \"hello", "   \"hello"), Arguments.of("\"hello   ", "\"hello   "), // -----------------------------------------------------------------
        // Unicode left/right double‑quote characters (should be untouched)
        // -----------------------------------------------------------------
        Arguments.of("“hello”", "“hello”"), // -----------------------------------------------------------------
        // Quote, space, quote – outer quotes stripped, inner space remains
        // -----------------------------------------------------------------
        Arguments.of("\" \"", " "), // -----------------------------------------------------------------
        // Complex internal‑quote scenarios
        // -----------------------------------------------------------------
        Arguments.of("\"a\"b", "a\"b"), Arguments.of("\"a\"b\"", "a\"b"), Arguments.of("\"a\"\"b\"", "a\"\"b"), Arguments.of("\"a\"\"b\"\"", "a\"\"b"), Arguments.of("\"a\"\"b\"\"c\"", "a\"\"b\"\"c"));
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] input=''{0}'' → expected=''{1}''")
    @MethodSource("removeQuotesProvider")
    void testRemoveLeadingAndTrailingQuotes(String input, String expected) {
        assertEquals(expected, removeLeadingAndTrailingQuotes(input));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testRemoveQuotes_simpleScenarios() {
        assertEquals("Foo", removeLeadingAndTrailingQuotes("\"Foo\""));
        assertEquals("Foo", removeLeadingAndTrailingQuotes("\"Foo"));
        assertEquals("Foo", removeLeadingAndTrailingQuotes("Foo\""));
        assertEquals("Foo", removeLeadingAndTrailingQuotes("Foo"));
        assertEquals("", removeLeadingAndTrailingQuotes("\"\""));
        assertEquals("", removeLeadingAndTrailingQuotes("\""));
    }

    @Test
    void testRemoveQuotes_complexStringWithInternalQuotes() {
        String source = "\"\"\"This is \"really\" weird.\"\"\"";
        String expected = "This is \"really\" weird.";
        assertEquals(expected, removeLeadingAndTrailingQuotes(source));
    }

    @Test
    void testRemoveQuotes_stringContainingOnlyQuotesIsEmpty() {
        assertEquals("", removeLeadingAndTrailingQuotes("\"\""));
        assertEquals("", removeLeadingAndTrailingQuotes("\""));
    }
}