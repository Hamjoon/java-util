package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toPattern_Test {

    @Mock
    Converter // not used by the method but required by signature
    mockConverter;

    private static Stream<Arguments> validRegexProvider() {
        return Stream.of(Arguments.of("\\d+", "\\d+"), Arguments.of("[A-Z]{3}", "[A-Z]{3}"), Arguments.of("", ""));
    }

    private static Stream<Arguments> invalidRegexProvider() {
        return Stream.of(Arguments.of("*invalid"), Arguments.of("[a-Z"));
    }

    private static Stream<Arguments> nonStringFromProvider() {
        return Stream.of(// Integer
        Arguments.of(123), // Generic Object
        Arguments.of(new Object()));
    }

    private static Stream<Arguments> whitespaceProvider() {
        return Stream.of(// leading & trailing spaces are removed
        Arguments.of("  \\s+  ", "\\s+"), // string consisting only of whitespace becomes empty pattern
        Arguments.of("\t\n  ", ""));
    }

    @Test
    void toPattern_ValidRegex_ReturnsCompiledPattern() {
        // given
        String regex = "abc.*";
        Object from = regex;
        // when
        Pattern result = StringConversions.toPattern(from, mockConverter);
        // then
        assertNotNull(result);
        assertEquals(regex, result.pattern());
        assertTrue(result.matcher("abc123").matches());
        assertFalse(result.matcher("ab123").matches());
    }

    @Test
    void toPattern_TrimmedInput_WhitespaceRemovedBeforeCompilation() {
        // given
        String regexWithSpaces = "   xyz\\d{2}   ";
        Object from = regexWithSpaces;
        String expected = "xyz\\d{2}";
        // when
        Pattern result = StringConversions.toPattern(from, mockConverter);
        // then
        assertEquals(expected, result.pattern());
        assertTrue(result.matcher("xyz99").matches());
    }

    @Test
    void toPattern_NullInput_ThrowsNullPointerException() {
        // given
        Object from = null;
        // when / then
        assertThrows(NullPointerException.class, () -> StringConversions.toPattern(from, mockConverter));
    }

    @Test
    void toPattern_InvalidRegex_ThrowsPatternSyntaxException() {
        // given
        String invalidRegex = "(*";
        Object from = invalidRegex;
        // when / then
        assertThrows(PatternSyntaxException.class, () -> StringConversions.toPattern(from, mockConverter));
    }

    /**
     * Null {@code from} argument – the cast operation triggers a
     *  {@link NullPointerException}.
     */
    @Test
    void toPattern_NullFrom_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> StringConversions.toPattern(null, mockConverter), "Passing null as the source should raise NullPointerException");
    }

    /**
     * Non‑String {@code from} values – casting should cause a
     *  {@link ClassCastException}.
     */
    @ParameterizedTest(name = "[{index}] non‑String from: {0}")
    @MethodSource("nonStringFromProvider")
    void toPattern_NonStringFrom_ThrowsClassCastException(Object input) {
        assertThrows(ClassCastException.class, () -> StringConversions.toPattern(input, mockConverter), "Casting a non‑String to String must raise ClassCastException");
    }

    /**
     * Whitespace handling – leading/trailing whitespace must be trimmed
     *  before compilation.
     */
    @ParameterizedTest(name = "[{index}] whitespace handling: {0}")
    @MethodSource("whitespaceProvider")
    void toPattern_WhitespaceIsTrimmed(String input, String expectedPattern) {
        Pattern result = StringConversions.toPattern(input, mockConverter);
        assertEquals(expectedPattern, result.pattern(), "Whitespace should be trimmed before Pattern compilation");
    }

    /**
     * The {@code converter} argument is ignored – providing a non‑null
     *  implementation must not affect the result.
     */
    @Test
    void toPattern_ConverterArgumentIgnored() {
        // a dummy Converter implementation – we can instantiate the real class
        // using its required constructor (ConverterOptions).  The actual content
        // of the options is irrelevant for this test.
        Converter dummyConverter = new Converter(new ConverterOptions() {
        });
        String regex = "\\d{3}";
        Pattern result = StringConversions.toPattern(regex, dummyConverter);
        assertNotNull(result);
        assertEquals(regex, result.pattern(), "Converter argument should not influence pattern compilation");
    }

    @Test
    void toPattern_ValidRegex_ReturnsCompiledPattern_Original() {
        // given
        String regex = "abc.*";
        Object from = regex;
        // when
        Pattern result = StringConversions.toPattern(from, mockConverter);
        // then
        assertNotNull(result);
        assertEquals(regex, result.pattern());
        assertTrue(result.matcher("abc123").matches());
        assertFalse(result.matcher("ab123").matches());
    }
}
