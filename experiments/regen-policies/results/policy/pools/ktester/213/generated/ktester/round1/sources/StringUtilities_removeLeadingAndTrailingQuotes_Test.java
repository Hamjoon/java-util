package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static com.cedarsoftware.util.StringUtilities.removeLeadingAndTrailingQuotes;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

// No mocks are required, but kept to match the template
@ExtendWith(MockitoExtension.class)
class StringUtilities_removeLeadingAndTrailingQuotes_Test {

    private static Stream<Arguments> removeQuotesProvider() {
        return Stream.of(// Null and empty handling
        Arguments.of(null, null), Arguments.of("", ""), // No quotes at all
        Arguments.of("abc", "abc"), // Simple leading / trailing quotes
        Arguments.of("\"abc", "abc"), Arguments.of("abc\"", "abc"), Arguments.of("\"abc\"", "abc"), // Multiple leading / trailing quotes
        Arguments.of("\"\"abc\"\"", "abc"), Arguments.of("\"\"\"abc", "abc"), Arguments.of("abc\"\"\"", "abc"), Arguments.of("\"\"\"abc\"\"\"", "abc"), Arguments.of("\"\"\"\"", ""), // Single quote character only
        Arguments.of("\"", ""), // Quotes inside the string must stay untouched
        Arguments.of("a\"b\"c", "a\"b\"c"), Arguments.of("\"He said \\\"Hi\\\" today\"", "He said \\\"Hi\\\" today"), Arguments.of("\"\"\"This is \"really\" weird.\"\"\"", "This is \"really\" weird."), // Spaces surrounded by quotes
        Arguments.of("\" \"", " "), Arguments.of("\"  \"", "  "), Arguments.of("\"   \"", "   "), Arguments.of("\" abc", " abc"), Arguments.of("abc\" ", "abc\" "), // Newline characters surrounded by quotes
        Arguments.of("\"\nabc\n\"", "\nabc\n"), // Mixed leading/trailing quotes with internal quotes
        Arguments.of("\"\"\"abc\"def\"\"\"\"\"", "abc\"def"), // Unicode curly quotes – not the standard double quote, so unchanged
        Arguments.of("“abc”", "“abc”"), // Two quotes with nothing between them
        Arguments.of("\"\"", ""), // Additional complex cases from the original suite
        Arguments.of("\"<tag attr=\\\"value\\\">content</tag>\"", "<tag attr=\\\"value\\\">content</tag>"), Arguments.of("\"   \"", "   "), Arguments.of("\"\"\"abc\"\"\"", "abc"));
    }

    /**
     * Verify that the method correctly strips any leading and/or trailing
     * double‑quote characters while leaving interior quotes untouched.
     */
    @ParameterizedTest
    @MethodSource("removeQuotesProvider")
    void testRemoveLeadingAndTrailingQuotes(String input, String expected) {
        assertEquals(expected, removeLeadingAndTrailingQuotes(input));
    }

    @Test
    void testRemoveQuotes_withOnlyQuotesAndWhitespace() {
        // Leading/trailing quotes are removed, whitespace inside is retained
        String input = "\"   \"";
        String expected = "   ";
        assertEquals(expected, removeLeadingAndTrailingQuotes(input));
    }

    @Test
    void testRemoveQuotes_whenStringIsOnlyQuotesAndEmptyResult() {
        // Two quotes with nothing between them -> empty string
        assertEquals("", removeLeadingAndTrailingQuotes("\"\""));
    }

    @Test
    void testRemoveQuotes_whenStringContainsNoQuotesButIsEmpty() {
        assertEquals("", removeLeadingAndTrailingQuotes(""));
    }

    @Test
    void testRemoveQuotes_whenStringIsNull() {
        assertNull(removeLeadingAndTrailingQuotes(null));
    }

    @Test
    void testRemoveQuotes_multipleConsecutiveQuotes() {
        // The algorithm removes *all* leading and trailing quotes
        assertEquals("abc", removeLeadingAndTrailingQuotes("\"\"\"abc\"\"\""));
        assertEquals("abc", removeLeadingAndTrailingQuotes("\"\"abc\""));
        assertEquals("abc", removeLeadingAndTrailingQuotes("abc\"\""));
    }

    @Test
    void testRemoveQuotes_preservesNonQuoteCharacters() {
        // Ensure characters other than double‑quote are untouched
        String input = "\"<tag attr=\\\"value\\\">content</tag>\"";
        String expected = "<tag attr=\\\"value\\\">content</tag>";
        assertEquals(expected, removeLeadingAndTrailingQuotes(input));
    }
}