package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ArrayUtilities_shallowCopy_Test {

    /**
     * Simple POJO used to verify that object references are preserved.
     */
    private static final class Dummy {

        final String value;

        Dummy(String value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Dummy))
                return false;
            Dummy dummy = (Dummy) o;
            return value.equals(dummy.value);
        }

        @Override
        public int hashCode() {
            return value.hashCode();
        }
    }

    /**
     * Provides a stream of array instances of various component types.
     * Each argument is a pair: the original array and a description used
     * for the test display name.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> arrayProvider() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(new String[] { "a", "b", "c" }, "String[] with non‑null elements"), org.junit.jupiter.params.provider.Arguments.of(new Integer[] { 1, 2, 3, 4 }, "Integer[] with primitive wrapper elements"), org.junit.jupiter.params.provider.Arguments.of(new Object[] { new Dummy("x"), null, new Dummy("y") }, "Object[] containing nulls and custom objects"));
    }

    @Test
    void shallowCopy_nonNullArray_returnsNewArrayWithSameElements() {
        // given
        String[] original = new String[] { "alpha", "beta", "gamma" };
        // when
        String[] copy = ArrayUtilities.shallowCopy(original);
        // then
        assertNotNull(copy, "Copy should not be null");
        assertNotSame(original, copy, "Copy should be a different array instance");
        assertArrayEquals(original, copy, "Copy should contain the same elements");
        // each element reference should be identical (shallow copy)
        for (int i = 0; i < original.length; i++) {
            assertSame(original[i], copy[i], "Element at index " + i + " should be the same reference");
        }
    }

    @Test
    void shallowCopy_emptyArray_returnsEmptyArray() {
        // given
        Integer[] empty = new Integer[0];
        // when
        Integer[] copy = ArrayUtilities.shallowCopy(empty);
        // then
        assertNotNull(copy, "Copy of empty array should not be null");
        assertNotSame(empty, copy, "Copy should be a new array instance");
        assertEquals(0, copy.length, "Copy should also be empty");
    }

    @Test
    void shallowCopy_nullArray_returnsNull() {
        // given
        Object[] nullArray = null;
        // when
        Object[] copy = ArrayUtilities.shallowCopy(nullArray);
        // then
        assertNull(copy, "shallowCopy should return null when input is null");
    }

    @Test
    void shallowCopy_modifyingOriginalDoesNotAffectCopyReference() {
        // given
        String[] original = new String[] { "one", "two", "three" };
        String[] copy = ArrayUtilities.shallowCopy(original);
        // when: replace an element in the original array
        original[1] = "changed";
        // then: copy should still hold the original element reference
        assertEquals("two", copy[1], "Copy should retain the original element reference after original array is modified");
        // also verify that the other elements are still the same references
        assertSame(original[0], copy[0]);
        assertSame(original[2], copy[2]);
    }

    @ParameterizedTest(name = "[{index}] shallowCopy works for {1}")
    @MethodSource("arrayProvider")
    void shallowCopy_variousArrays_returnsShallowCopy(Object[] original, String description) {
        // when
        Object[] copy = ArrayUtilities.shallowCopy(original);
        // then
        assertNotNull(copy, "Copy must not be null for " + description);
        assertNotSame(original, copy, "Copy must be a new array instance for " + description);
        assertEquals(original.length, copy.length, "Copy length must match original length for " + description);
        assertEquals(original.getClass(), copy.getClass(), "Copy must have the same runtime component type for " + description);
        // Verify shallow copy semantics (reference equality for each element)
        for (int i = 0; i < original.length; i++) {
            assertSame(original[i], copy[i], "Element at index " + i + " should be the same reference for " + description);
        }
    }
}