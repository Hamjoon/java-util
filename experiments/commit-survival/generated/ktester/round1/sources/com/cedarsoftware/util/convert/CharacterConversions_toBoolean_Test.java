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
class CharacterConversions_toBoolean_Test {

    @Mock
    private Converter // not used by the method, but required by signature
    mockConverter;

    /**
     * Minimal dummy implementation of {@link Converter}.
     * The actual conversion logic is irrelevant for these tests because
     * {@code CharacterConversions.toBoolean} does not use the converter.
     */
//     private static class DummyConverter extends Converter {
        // No additional behavior needed for the current test suite.
    }

    private static Stream<Arguments> trueCasesProvider() {
        return Stream.of(// primitive char literals
        Arguments.of('t', null, "Character 't' should be true"), Arguments.of('T', null, "Character 'T' should be true"), Arguments.of('1', null, "Character digit '1' should be true"), Arguments.of('y', null, "Character 'y' should be true"), Arguments.of('Y', null, "Character 'Y' should be true"), // control character with numeric value 1 (cast to char)
        Arguments.of((char) 1, null, "Control character with numeric value 1 should be true"), // numeric wrapper types that cast to char value 1
        Arguments.of(1L, null, "Long value 1L casts to char 1 -> true"), Arguments.of((short) 1, null, "Short value 1 casts to char 1 -> true"), Arguments.of((byte) 1, null, "Byte value 1 casts to char 1 -> true"), // using a non‑null Converter (mock) – method should ignore it
        Arguments.of('t', createDummyConverter(), "Non‑null Converter ignored, 't' -> true"), Arguments.of('a', createDummyConverter(), "Non‑null Converter ignored, 'a' -> false (handled in false test)"));
    }

    private static Stream<Arguments> falseCasesProvider() {
        return Stream.of(// characters not in the true set
        Arguments.of('a', null, "Character 'a' should be false"), Arguments.of('n', null, "Character 'n' should be false"), Arguments.of('N', null, "Character 'N' should be false"), Arguments.of('f', null, "Character 'f' should be false"), Arguments.of('F', null, "Character 'F' should be false"), Arguments.of('0', null, "Character digit '0' should be false"), Arguments.of(' ', null, "Space character should be false"), Arguments.of('\n', null, "Newline character should be false"), Arguments.of('\t', null, "Tab character should be false"), // numeric values that map to other control chars (e.g., 0, 2)
        Arguments.of(0, null, "Integer 0 casts to char 0 -> false"), Arguments.of(2, null, "Integer 2 casts to char 2 -> false"), Arguments.of(2L, null, "Long 2L casts to char 2 -> false"));
    }

    private static Stream<Arguments> exceptionCasesProvider() {
        return Stream.of(Arguments.of(null, null, NullPointerException.class, "Passing null as source should throw NullPointerException"), Arguments.of("true", null, ClassCastException.class, "String cannot be cast to char – expect ClassCastException"), Arguments.of(new Object(), null, ClassCastException.class, "Generic Object cannot be cast to char – expect ClassCastException"), Arguments.of(Boolean.TRUE, null, ClassCastException.class, "Boolean cannot be cast to char – expect ClassCastException"), Arguments.of(new int[] { 1, 2 }, null, ClassCastException.class, "Array cannot be cast to char – expect ClassCastException"), Arguments.of(new java.util.Date(), null, ClassCastException.class, "Date cannot be cast to char – expect ClassCastException"));
    }

    /**
     * Helper method that creates a minimal {@link Converter} instance.
     * The conversion logic inside {@code Converter} is irrelevant for these tests
     * because {@code CharacterConversions.toBoolean} never calls the converter.
     */
    private static Converter createDummyConverter() {
        // {@code Converter} requires a {@code ConverterOptions} argument.
        // An anonymous subclass of the abstract class is sufficient.
        return new Converter(new ConverterOptions() {
        });
    }

    @Test
    void toBoolean_returnsTrue_forCharOne() {
        Character input = (char) 1;
        boolean result = CharacterConversions.toBoolean(input, mockConverter);
        assertTrue(result, "Character value 1 should be interpreted as true");
    }

    @Test
    void toBoolean_returnsTrue_forLowerCaseT() {
        Character input = 't';
        boolean result = CharacterConversions.toBoolean(input, mockConverter);
        assertTrue(result);
    }

    @Test
    void toBoolean_returnsTrue_forUpperCaseT() {
        Character input = 'T';
        boolean result = CharacterConversions.toBoolean(input, mockConverter);
        assertTrue(result);
    }

    @Test
    void toBoolean_returnsTrue_forCharOneDigit() {
        Character input = '1';
        boolean result = CharacterConversions.toBoolean(input, mockConverter);
        assertTrue(result);
    }

    @Test
    void toBoolean_returnsTrue_forLowerCaseY() {
        Character input = 'y';
        boolean result = CharacterConversions.toBoolean(input, mockConverter);
        assertTrue(result);
    }

    @Test
    void toBoolean_returnsTrue_forUpperCaseY() {
        Character input = 'Y';
        boolean result = CharacterConversions.toBoolean(input, mockConverter);
        assertTrue(result);
    }

    @Test
    void toBoolean_returnsFalse_forOtherCharacters() {
        char[] falseChars = { '0', 'f', 'F', 'n', 'N', 'a', 'Z', ' ' };
        for (char c : falseChars) {
            boolean result = CharacterConversions.toBoolean(c, mockConverter);
            assertFalse(result, "Character '" + c + "' should be interpreted as false");
        }
    }

    @Test
    void toBoolean_throwsClassCastException_whenNotACharacter() {
        Object notAChar = "not a char";
        assertThrows(ClassCastException.class, () -> CharacterConversions.toBoolean(notAChar, mockConverter), "Passing a non‑Character should result in ClassCastException");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("trueCasesProvider")
    void toBoolean_returnsTrue(Object from, Converter converter, String description) {
        boolean result = CharacterConversions.toBoolean(from, converter);
        assertTrue(result, description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("falseCasesProvider")
    void toBoolean_returnsFalse(Object from, Converter converter, String description) {
        boolean result = CharacterConversions.toBoolean(from, converter);
        assertFalse(result, description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("exceptionCasesProvider")
    void toBoolean_throwsExpectedException(Object from, Converter converter, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> CharacterConversions.toBoolean(from, converter), description);
    }
}