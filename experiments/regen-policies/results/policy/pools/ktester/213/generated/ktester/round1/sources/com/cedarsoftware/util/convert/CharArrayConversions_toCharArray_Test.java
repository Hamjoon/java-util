package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class CharArrayConversions_toCharArray_Test {

    @Mock
    private Converter // not used by the method but required by signature
    mockConverter;

    /**
     * Provides normal test data: a typical array and an empty array.
     */
    private static Stream<Arguments> normalBehaviourProvider() {
        return Stream.of(Arguments.of(new char[] { 'a', 'b', 'c' }, new char[] { 'a', 'b', 'c' }), Arguments.of(new char[] {}, new char[] {}));
    }

    @Test
    void toCharArray_returnsCopyOfInputArray() {
        // GIVEN
        char[] original = new char[] { 'a', 'b', 'c', 'd' };
        // WHEN
        char[] result = CharArrayConversions.toCharArray(original, mockConverter);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertNotSame(original, result, "Result should be a different instance (a copy)");
        assertArrayEquals(original, result, "Result should contain the same characters as the original");
    }

    @Test
    void modifyingOriginalDoesNotAffectReturnedArray() {
        // GIVEN
        char[] original = new char[] { 'x', 'y', 'z' };
        char[] result = CharArrayConversions.toCharArray(original, mockConverter);
        // WHEN
        original[0] = 'q';
        // THEN
        assertEquals('x', result[0], "Returned array must remain unchanged after the source array is mutated");
    }

    @Test
    void toCharArray_nullInputThrowsNullPointerException() {
        // GIVEN
        Object nullInput = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toCharArray(nullInput, mockConverter), "Passing null should result in a NullPointerException");
    }

    /**
     * Passing an object that is not a {@code char[]} should cause a {@link ClassCastException}
     * during the cast inside the method.
     */
    @Test
    void toCharArray_invalidSourceTypeThrowsClassCastException() {
        // GIVEN
        Object notACharArray = "not a char array";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> CharArrayConversions.toCharArray(notACharArray, mockConverter), "Passing a non‑char[] source should throw ClassCastException");
    }
}