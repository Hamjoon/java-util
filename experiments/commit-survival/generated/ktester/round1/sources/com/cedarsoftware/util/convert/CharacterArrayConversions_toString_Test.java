package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.Collections;
import java.util.stream.Stream;
import java.util.Arrays;

@ExtendWith(MockitoExtension.class)
class CharacterArrayConversions_toString_Test {

    @Mock
    private Converter // Converter is not used by the method, a mock is sufficient
    mockConverter;

    static Stream<Arguments> standardConversionProvider() {
        return Stream.of(Arguments.of("Converts a typical Character array containing multiple characters to the expected string.", new Character[] { 'J', 'a', 'v', 'a' }, "Java"), Arguments.of("Converts a single‑element Character array; verifies that the method works for the minimal non‑empty case.", new Character[] { 'A' }, "A"));
    }

    @Test
    void toString_convertsCharacterArrayToString() {
        // given
        Character[] input = new Character[] { 'J', 'a', 'v', 'a' };
        // when
        String result = CharacterArrayConversions.toString(input, mockConverter);
        // then
        assertEquals("Java", result);
    }

    @Test
    void toString_emptyArrayReturnsEmptyString() {
        // given
        Character[] input = new Character[0];
        // when
        String result = CharacterArrayConversions.toString(input, mockConverter);
        // then
        assertEquals("", result);
    }

    @Test
    void toString_nullArrayThrowsNullPointerException() {
        // given
        Object input = null;
        // when / then
        assertThrows(NullPointerException.class, () -> CharacterArrayConversions.toString(input, mockConverter));
    }

    @Test
    void toString_arrayContainingNullElementThrowsNullPointerException() {
        // given
        Character[] input = new Character[] { 'T', null, 'S' };
        // when / then
        assertThrows(NullPointerException.class, () -> CharacterArrayConversions.toString(input, mockConverter));
    }

    /**
     * Standard conversion tests – multiple characters and single‑character arrays.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("standardConversionProvider")
    void toString_standardConversion(String description, Character[] input, String expected) {
        String result = CharacterArrayConversions.toString(input, mockConverter);
        assertEquals(expected, result, description);
    }

    /**
     * Empty array handling – should return an empty string.
     */
    @Test
    void toString_emptyArrayHandling() {
        Character[] input = new Character[] {};
        String result = CharacterArrayConversions.toString(input, mockConverter);
        assertEquals("", result, "Converts an empty Character array; the method should return an empty string.");
    }

    /**
     * Unicode and surrogate‑pair handling – the method simply concatenates the characters.
     */
    @Test
    void toString_unicodeAndSurrogatePairHandling() {
        // Ω + surrogate pair for 😀
        Character[] input = new Character[] { '\u03A9', '\uD83D', '\uDE00' };
        String result = CharacterArrayConversions.toString(input, mockConverter);
        assertEquals("\u03A9\uD83D\uDE00", result, "Tests conversion of Greek capital letter Omega and a surrogate pair that forms the 😀 emoji.");
    }

    /**
     * Large array performance – 1 000 'x' characters.
     */
    @Test
    void toString_largeArrayPerformance() {
        Character[] input = new Character[1000];
        Arrays.fill(input, 'x');
        String result = CharacterArrayConversions.toString(input, mockConverter);
        assertEquals("x".repeat(1000), result, "Converts a very large Character array (1000 'x' characters) to ensure method handles large inputs without errors.");
    }

    /**
     * Null source object – should throw {@link NullPointerException}.
     */
    @Test
    void toString_nullSourceObject() {
        assertThrows(NullPointerException.class, () -> CharacterArrayConversions.toString(null, mockConverter), "Passing a null reference as the source should cause a NullPointerException when the method attempts to cast.");
    }

    /**
     * Invalid source type – {@code String[]} cannot be cast to {@code Character[]}.
     */
    @Test
    void toString_invalidSourceType_stringArray() {
        String[] wrongType = new String[] { "a", "b" };
        assertThrows(ClassCastException.class, () -> CharacterArrayConversions.toString(wrongType, mockConverter), "Providing an object that is not a Character[] should result in a ClassCastException at the cast site.");
    }

    /**
     * Primitive {@code char[]} source – cannot be cast to {@code Character[]}.
     */
    @Test
    void toString_invalidSourceType_primitiveCharArray() {
        char[] primitiveArray = new char[] { 'J', 'a', 'v', 'a' };
        assertThrows(ClassCastException.class, () -> CharacterArrayConversions.toString(primitiveArray, mockConverter), "A primitive char[] cannot be cast to Character[]; the cast should throw ClassCastException.");
    }

    /**
     * Multi‑dimensional {@code Character[][]} source – not a {@code Character[]}.
     */
    @Test
    void toString_invalidSourceType_multiDimensionalArray() {
        Character[][] multiDim = new Character[][] { { 'A', 'B' }, { 'C' } };
        assertThrows(ClassCastException.class, () -> CharacterArrayConversions.toString(multiDim, mockConverter), "A two‑dimensional Character array is not a Character[]; casting it to Character[] should raise ClassCastException.");
    }

    /**
     * Incompatible wrapper array – {@code Integer[]} cannot be cast to {@code Character[]}.
     */
    @Test
    void toString_invalidSourceType_integerArray() {
        Integer[] intArray = new Integer[] { 1, 2, 3 };
        assertThrows(ClassCastException.class, () -> CharacterArrayConversions.toString(intArray, mockConverter), "An Integer[] cannot be cast to Character[]; the method should throw ClassCastException at the cast site.");
    }

    /**
     * Non‑null {@code Converter} argument – the method ignores the converter,
     * so conversion should be identical to the null‑converter case.
     */
    @Test
    void toString_nonNullConverterArgument() {
        // Use the already injected mockConverter as a non‑null instance.
        Character[] input = new Character[] { 'T', 'e', 's', 't' };
        String result = CharacterArrayConversions.toString(input, mockConverter);
        assertEquals("Test", result, "The converter argument is ignored by the method; conversion should succeed identically to the null‑converter case.");
    }
}
