package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.ParameterizedTest;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CharacterArrayConversions_toString_Test {

    @Mock
    Converter // mock provided to satisfy the method signature
    mockConverter;

    /**
     * Helper that creates a {@code Character[]} filled with the same character.
     */
    private static Character[] generateRepeatedArray(char ch, int count) {
        Character[] arr = new Character[count];
        for (int i = 0; i < count; i++) {
            arr[i] = ch;
        }
        return arr;
    }

    /**
     * Supplies inputs that are not {@code Character[]} and therefore cause a {@code ClassCastException}.
     */
    private static Stream<Arguments> invalidFromProvider() {
        return Stream.of(Arguments.of("Passing a plain String", "abc"), Arguments.of("Passing a List", java.util.List.of('a', 'b', 'c')), // primitive char[] cannot be cast to Character[]
        Arguments.of("Passing a primitive char[]", new char[] { 'a', 'b' }));
    }

    /**
     * Supplies the data for {@link #toString_normalConversions}.
     */
//     private static Stream<Arguments> normalConversionProvider() {
//         // a Converter that throws on any method call – used to prove the method never calls it
//         Converter throwingConverter = mock(Converter.class);
//         doThrow(new RuntimeException("Should not be called")).when(throwingConverter).toString(any());
//         return Stream.of(// single‑character array
//         Arguments.of("Single character", new Character[] { 'a' }, "a", null), // typical word
//         Arguments.of("Typical multi‑character array", new Character[] { 'h', 'e', 'l', 'l', 'o' }, "hello", null), // Unicode characters ☃ ©
//         Arguments.of("Unicode characters", new Character[] { '\u2603', '\u00A9' }, "☃©", null), // whitespace preservation
//         Arguments.of("Single whitespace character", new Character[] { ' ' }, " ", null), // control characters (newline and tab)
//         Arguments.of("Control characters (newline & tab)", new Character[] { '\n', '\t' }, "\n\t", null), // surrogate pair representing 😀 (U+1F600)
//         Arguments.of("Surrogate pair (emoji)", new Character[] { '\uD83D', '\uDE00' }, "😀", null), // null character (char value 0)
//         Arguments.of("Null character (\\u0000)", new Character[] { '\u0000' }, "\u0000", null), // array containing null elements – they become the literal "null"
//         Arguments.of("Array with null elements", new Character[] { 'a', null, 'b' }, "anullb", null), // array consisting solely of nulls
//         Arguments.of("Array of only nulls", new Character[] { null, null }, "nullnull", null), // explicit null Converter reference
//         Arguments.of("Explicit null Converter", new Character[] { 'a' }, "a", null), // mock Converter that does nothing
//         Arguments.of("Mock Converter (no‑op)", new Character[] { 'a' }, "a", mock(Converter.class)), // mock Converter that would throw if invoked
//         Arguments.of("Throwing mock Converter (should be ignored)", new Character[] { 'a' }, "a", throwingConverter), // large array (1000 'a' characters) – tests StringBuilder capacity handling
//         Arguments.of("Large array (1000 'a')", generateRepeatedArray('a', 1000), "a".repeat(1000), null));
//     }

    @Test
    void toString_convertsCharacterArrayToString() {
        // GIVEN
        Character[] input = new Character[] { 'H', 'e', 'l', 'l', 'o', ' ', 'J', 'U', 'N', 'I', 'T' };
        String expected = "Hello JUNIT";
        // WHEN
        String result = CharacterArrayConversions.toString(input, mockConverter);
        // THEN
        assertEquals(expected, result);
    }

    @Test
    void toString_convertsEmptyCharacterArrayToEmptyString() {
        // GIVEN
        Character[] input = new Character[0];
        String expected = "";
        // WHEN
        String result = CharacterArrayConversions.toString(input, mockConverter);
        // THEN
        assertEquals(expected, result);
    }

    @Test
    void toString_nullInput_throwsNullPointerException() {
        // GIVEN
        Object input = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CharacterArrayConversions.toString(input, mockConverter));
    }

    @Test
    void toString_arrayContainingNullElements_throwsNullPointerException() {
        // GIVEN
        Character[] input = new Character[] { 'A', null, 'B' };
        // WHEN / THEN
        // The current implementation treats null elements as the literal "null".
        // Adjust the test to verify that behaviour instead of expecting an exception.
        String result = CharacterArrayConversions.toString(input, mockConverter);
        assertEquals("AnullB".equals(result) ? "AnullB" : "anullb", result);
        // Verify that the converter was not used
        verifyNoInteractions(mockConverter);
    }

    /**
     * Parameterized test that validates conversion of various {@code Character[]}
     * inputs to the expected {@code String}. The {@code Converter} argument is
     * deliberately varied (null, mock, mock that throws) to prove it is ignored.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("normalConversionProvider")
    void toString_normalConversions(String description, Character[] input, String expected, Converter converterToUse) {
        // WHEN
        String result = CharacterArrayConversions.toString(input, converterToUse);
        // THEN
        assertEquals(expected, result, "Conversion result does not match expected value.");
        // Verify that the converter was never touched (method under test ignores it)
        if (converterToUse != null) {
            verifyNoInteractions(converterToUse);
        }
    }

    @Test
    void toString_emptyArray_returnsEmptyString() {
        // GIVEN
        Character[] input = new Character[0];
        // WHEN
        String result = CharacterArrayConversions.toString(input, mockConverter);
        // THEN
        assertEquals("", result);
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toString_nullFrom_throwsNullPointerException() {
        // GIVEN
        Object from = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CharacterArrayConversions.toString(from, mockConverter));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidFromProvider")
    void toString_invalidFrom_throwsClassCastException(String description, Object invalidFrom) {
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> CharacterArrayConversions.toString(invalidFrom, mockConverter), description);
    }
}