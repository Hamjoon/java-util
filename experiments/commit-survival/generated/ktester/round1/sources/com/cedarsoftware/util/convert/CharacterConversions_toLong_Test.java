package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CharacterConversions_toLong_Test {

    @Mock
    private Converter // unused by the method under test
    mockConverter;

    /**
     * A simple, non‑null {@link Converter} instance required by one of the
     * parameterised test cases.  The {@code Converter} class is {@code final}
     * and its constructor requires a {@link ConverterOptions} object, so we
     * create a real instance with default options.
     */
//     private static final Converter DUMMY_CONVERTER = new Converter(new ConverterOptions());

    /* ------------------------------------------------------------
     *  Helper class to provide a non‑null Converter instance.
     * ------------------------------------------------------------ */
//     private static class MockConverter extends Converter {

        // The real Converter class is abstract; we provide a minimal concrete
        // implementation that does nothing because the method under test never
        // calls any Converter functionality.
        @Override
        @SuppressWarnings("unchecked")
        public <T> T convert(Object source, Class<T> target) {
            return null;
        }
    }

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Basic functionality
        Arguments.of("Valid Character 'A' (code 65)", Character.valueOf('A'), null, 65L), Arguments.of("Character '\\u00FF' (code 255)", Character.valueOf('\u00FF'), null, 255L), Arguments.of("Uppercase Z (code 90)", Character.valueOf('Z'), null, 90L), Arguments.of("Line feed '\\n' (code 10)", Character.valueOf('\n'), null, 10L), Arguments.of("Horizontal tab '\\t' (code 9)", Character.valueOf('\t'), null, 9L), Arguments.of("High surrogate '\\uD800' (code 55296)", Character.valueOf('\uD800'), null, 55296L), Arguments.of("Low surrogate '\\uDC00' (code 56320)", Character.valueOf('\uDC00'), null, 56320L), Arguments.of("Space character ' ' (code 32)", Character.valueOf(' '), null, 32L), Arguments.of("Bullet character '\\u2022' (code 8226)", Character.valueOf('\u2022'), null, 8226L), Arguments.of("Null character '\\0' (code 0)", Character.valueOf('\0'), null, 0L), Arguments.of("Maximum char value '\\uFFFF' (code 65535)", Character.valueOf('\uFFFF'), null, 65535L), // Converter argument is ignored – using a non‑null dummy instance (null works as well)
        Arguments.of("Valid Character 'A' with non‑null Converter", Character.valueOf('A'), null, 65L));
    }

    private static Stream<Arguments> exceptionProvider() {
        return Stream.of(Arguments.of("Null input should cause NullPointerException", null, null, NullPointerException.class), Arguments.of("Integer input should cause ClassCastException", Integer.valueOf(123), null, ClassCastException.class), Arguments.of("String input should cause ClassCastException", "B", null, ClassCastException.class));
    }

    @Test
    void toLong_WithCharacter_ReturnsCorrectLongValue() {
        // GIVEN
        Character input = 'Z';
        // WHEN
        long result = CharacterConversions.toLong(input, mockConverter);
        // THEN
        assertEquals(90L, result, "The long value should match the char's numeric code point");
    }

    @Test
    void toLong_WithNull_ThrowsNullPointerException() {
        // GIVEN
        Object input = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CharacterConversions.toLong(input, mockConverter), "Casting null to char should result in NullPointerException");
    }

    @Test
    void toLong_WithNonCharacterObject_ThrowsClassCastException() {
        // GIVEN
        Object input = Integer.valueOf(123);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> CharacterConversions.toLong(input, mockConverter), "Casting a non‑Character object to char should throw ClassCastException");
    }

    /* ------------------------------------------------------------
     *  Successful conversion test cases (expected long values)
     * ------------------------------------------------------------ */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("validConversionProvider")
    void toLong_ValidInputs_ReturnsExpectedLong(String description, Object from, Converter converter, long expected) {
        // WHEN
        long result = CharacterConversions.toLong(from, converter);
        // THEN
        assertEquals(expected, result, description);
    }

    /* ------------------------------------------------------------
     *  Exception test cases (invalid inputs)
     * ------------------------------------------------------------ */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("exceptionProvider")
    void toLong_InvalidInputs_ThrowsExpectedException(String description, Object from, Converter converter, Class<? extends Throwable> expectedException) {
        // WHEN / THEN
        assertThrows(expectedException, () -> CharacterConversions.toLong(from, converter), description);
    }
}