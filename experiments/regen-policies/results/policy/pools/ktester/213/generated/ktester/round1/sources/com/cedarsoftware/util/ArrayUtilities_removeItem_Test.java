package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class ArrayUtilities_removeItem_Test {

    /**
     * Simple POJO with proper {@code equals} and {@code hashCode} to allow
     * array comparison in tests.
     */
    private static final class SimpleObj {

        private final int id;

        SimpleObj(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof SimpleObj))
                return false;
            SimpleObj that = (SimpleObj) o;
            return this.id == that.id;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(id);
        }

        @Override
        public String toString() {
            return "SimpleObj{id=" + id + '}';
        }
    }

    private static Stream<Arguments> validRemovalProvider() {
        return Stream.of(// Remove first element
        arguments(new Integer[] { 1, 2, 3, 4 }, 0, new Integer[] { 2, 3, 4 }), // Remove middle element (String)
        arguments(new String[] { "a", "b", "c", "d" }, 2, new String[] { "a", "b", "d" }), // Remove last element (Boolean)
        arguments(new Boolean[] { true, false, true }, 2, new Boolean[] { true, false }), // Remove sole element (single‑element array)
        arguments(new String[] { "only" }, 0, new String[] {}), // Edge case: array with nulls, remove first null
        arguments(new Object[] { null, "a", null }, 0, new Object[] { "a", null }), // Edge case: array with nulls, remove last null
        arguments(new Object[] { null, "a", null }, 2, new Object[] { null, "a" }), // Edge case: duplicate booleans, remove element at index 2
        arguments(new Boolean[] { true, false, true, false }, 2, new Boolean[] { true, false, false }), // Edge case: custom objects
        arguments(new SimpleObj[] { new SimpleObj(1), new SimpleObj(2), new SimpleObj(3) }, 1, new SimpleObj[] { new SimpleObj(1), new SimpleObj(3) }));
    }

    private static Stream<Arguments> invalidRemovalProvider() {
        return Stream.of(// Null array
        arguments(null, 0, NullPointerException.class), // Negative index
        arguments(new Integer[] { 1, 2, 3 }, -1, ArrayIndexOutOfBoundsException.class), // Index equal to length
        arguments(new Integer[] { 1, 2, 3 }, 3, ArrayIndexOutOfBoundsException.class), // Index greater than length
        arguments(new Integer[] { 1, 2, 3 }, 5, ArrayIndexOutOfBoundsException.class), // Empty source array – results in NegativeArraySizeException
        arguments(new Integer[] {}, 0, NegativeArraySizeException.class));
    }

    @Test
    void removeLastElement() {
        // given
        String[] original = new String[] { "foo", "bar", "baz" };
        // when
        String[] result = ArrayUtilities.removeItem(original, 2);
        // then
        String[] expected = new String[] { "foo", "bar" };
        assertArrayEquals(expected, result, "Removing the last element should produce the expected subset");
        assertNotSame(original, result, "Result array must be a new instance");
    }

    @Test
    void removeFirstElement() {
        // given
        String[] original = new String[] { "foo", "bar", "baz" };
        // when
        String[] result = ArrayUtilities.removeItem(original, 0);
        // then
        String[] expected = new String[] { "bar", "baz" };
        assertArrayEquals(expected, result);
        assertNotSame(original, result);
    }

    @Test
    void removeMiddleElement() {
        // given
        String[] original = new String[] { "foo", "bar", "baz" };
        // when
        String[] result = ArrayUtilities.removeItem(original, 1);
        // then
        String[] expected = new String[] { "foo", "baz" };
        assertArrayEquals(expected, result);
        assertNotSame(original, result);
    }

    @Test
    void removeFromSingleElementArray() {
        // given
        Integer[] original = new Integer[] { 42 };
        // when
        Integer[] result = ArrayUtilities.removeItem(original, 0);
        // then
        Integer[] expected = new Integer[0];
        assertArrayEquals(expected, result);
        assertNotSame(original, result);
    }

    @Test
    void removeItem_nullArray_throwsNPE() {
        // given
        String[] original = null;
        // when / then
        assertThrows(NullPointerException.class, () -> ArrayUtilities.removeItem(original, 0), "Calling removeItem with a null array should throw NullPointerException");
    }

    @Test
    void removeItem_negativeIndex_throwsArrayIndexOutOfBoundsException() {
        // given
        String[] original = new String[] { "a", "b", "c" };
        // when / then
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> ArrayUtilities.removeItem(original, -1));
    }

    @Test
    void removeItem_indexEqualToLength_throwsArrayIndexOutOfBoundsException() {
        // given
        String[] original = new String[] { "a", "b", "c" };
        // when / then
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> ArrayUtilities.removeItem(original, original.length));
    }

    @Test
    void removeItem_indexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        // given
        String[] original = new String[] { "a", "b", "c" };
        // when / then
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> ArrayUtilities.removeItem(original, 5));
    }

    @ParameterizedTest(name = "{index}: removeItem({0}, pos={1}) → {2}")
    @MethodSource("validRemovalProvider")
    void removeItem_validScenarios(Object[] original, int pos, Object[] expected) {
        // when
        Object[] result = ArrayUtilities.removeItem(original, pos);
        // then
        assertArrayEquals(expected, result, () -> "Result does not match expected after removing position " + pos);
        assertNotSame(original, result, () -> "Result array must be a new instance, not the original reference");
    }

    @ParameterizedTest(name = "{index}: removeItem({0}, pos={1}) throws {2}")
    @MethodSource("invalidRemovalProvider")
    void removeItem_invalidScenarios(Object[] original, int pos, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> ArrayUtilities.removeItem(original, pos), () -> "Expected " + expectedException.getSimpleName() + " for pos=" + pos);
    }

    @Test
    void removeItem_resultIntegrity_originalUnchanged() {
        // given
        Integer[] original = { 1, 2, 3, 4 };
        Integer[] copyBefore = original.clone();
        // when
        // remove '3'
        Integer[] result = ArrayUtilities.removeItem(original, 2);
        // then
        assertArrayEquals(new Integer[] { 1, 2, 4 }, result, "Result should contain elements except the removed one");
        assertArrayEquals(copyBefore, original, "Original array must remain unchanged");
        assertNotSame(original, result, "Result must be a new array instance");
    }

    @Test
    void removeItem_resultIntegrity_orderPreserved() {
        // given
        String[] original = { "x", "y", "z" };
        // when
        // remove 'y'
        String[] result = ArrayUtilities.removeItem(original, 1);
        // then
        assertArrayEquals(new String[] { "x", "z" }, result, "Ordering after removal must be preserved");
        assertNotSame(original, result);
    }
}
