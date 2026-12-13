package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.Objects;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ArrayUtilities_removeItem_Test {

    // ---------- Helper class for custom‑object test ----------
    private static final class SimpleItem {

        private final int id;

        private final String name;

        SimpleItem(int id, String name) {
            this.id = id;
            this.name = name;
        }

        // Equality based on both fields – required for assertArrayEquals
        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof SimpleItem))
                return false;
            SimpleItem that = (SimpleItem) o;
            return id == that.id && Objects.equals(name, that.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id, name);
        }

        @Override
        public String toString() {
            return "SimpleItem{id=" + id + ", name='" + name + "'}";
        }
    }

    private static Stream<Arguments> provideNormalRemovalCases() {
        return Stream.of(// Remove middle element (String[])
        Arguments.of("Remove middle element (index 1) from a String array; expect array without \"banana\".", new String[] { "apple", "banana", "cherry" }, 1, new String[] { "apple", "cherry" }), // Remove first element (String[])
        Arguments.of("Remove first element (index 0) from a String array; expect array starting with \"second\".", new String[] { "first", "second", "third" }, 0, new String[] { "second", "third" }), // Remove last element (String[])
        Arguments.of("Remove last element (index 2) from a String array; expect array without \"three\".", new String[] { "one", "two", "three" }, 2, new String[] { "one", "two" }), // Remove first element from Integer array of size 2
        Arguments.of("Remove first element from an Integer array of size 2; expect single-element array containing 2.", new Integer[] { 1, 2 }, 0, new Integer[] { 2 }), // Remove middle element from custom object array
        Arguments.of("Remove middle element from an array of custom objects; verify the resulting array contains the remaining objects.", new SimpleItem[] { new SimpleItem(1, "A"), new SimpleItem(2, "B"), new SimpleItem(3, "C") }, 1, new SimpleItem[] { new SimpleItem(1, "A"), new SimpleItem(3, "C") }));
    }

    private static Stream<Arguments> provideEdgeCaseRemovalCases() {
        return Stream.of(// Single‑element array → empty array
        Arguments.of("Remove the only element from a single‑element array; expect an empty array.", new String[] { "solo" }, 0, new String[] {}), // Empty array → NegativeArraySizeException
        Arguments.of("Attempt to remove an element from an empty array; expect NegativeArraySizeException.", new String[] {}, 0, NegativeArraySizeException.class));
    }

    private static Stream<Arguments> provideInvalidParameterCases() {
        return Stream.of(// Negative index
        Arguments.of("Negative position index; should raise IndexOutOfBoundsException.", new String[] { "a", "b", "c" }, -1, ArrayIndexOutOfBoundsException.class), // Index equal to length
        Arguments.of("Position equal to array length (out of bounds); should raise IndexOutOfBoundsException.", new String[] { "a", "b", "c" }, 3, ArrayIndexOutOfBoundsException.class), // Null array argument
        Arguments.of("Null array argument; should raise NullPointerException.", null, 0, NullPointerException.class));
    }

    @Test
    void removeItemFromMiddle() {
        String[] original = new String[] { "foo", "bar", "baz" };
        String[] result = ArrayUtilities.removeItem(original, 1);
        String[] expected = new String[] { "foo", "baz" };
        assertArrayEquals(expected, result, "Removing the element at index 1 should yield ['foo','baz']");
        // original array must stay unchanged
        assertEquals(3, original.length, "Original array must not be modified");
    }

    @Test
    void removeItemFromStart() {
        Integer[] original = new Integer[] { 1, 2, 3, 4 };
        Integer[] result = ArrayUtilities.removeItem(original, 0);
        Integer[] expected = new Integer[] { 2, 3, 4 };
        assertArrayEquals(expected, result, "Removing the first element should shift the remaining elements left");
    }

    @Test
    void removeItemFromEnd() {
        Long[] original = new Long[] { 10L, 20L, 30L };
        Long[] result = ArrayUtilities.removeItem(original, 2);
        Long[] expected = new Long[] { 10L, 20L };
        assertArrayEquals(expected, result, "Removing the last element should produce an array without it");
    }

    @Test
    void removeItemWithSingleElementArray() {
        String[] original = new String[] { "only" };
        String[] result = ArrayUtilities.removeItem(original, 0);
        // empty array
        String[] expected = new String[0];
        assertArrayEquals(expected, result, "Removing the sole element should result in an empty array");
        assertEquals(0, result.length);
    }

    @Test
    void removeItemInvalidNegativeIndex() {
        String[] original = new String[] { "a", "b" };
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> ArrayUtilities.removeItem(original, -1), "Negative index should trigger ArrayIndexOutOfBoundsException");
    }

    @Test
    void removeItemInvalidTooLargeIndex() {
        String[] original = new String[] { "a", "b" };
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> ArrayUtilities.removeItem(original, 2), "Index equal to array length should trigger ArrayIndexOutOfBoundsException");
    }

    @Test
    void removeItemDoesNotAlterOriginalArrayReference() {
        // Verify that the method returns a *new* array instance.
        Character[] original = new Character[] { 'x', 'y', 'z' };
        Character[] result = ArrayUtilities.removeItem(original, 1);
        assertNotSame(original, result, "removeItem must create a new array instance, not reuse the original");
        // Ensure the original content is still intact.
        assertArrayEquals(new Character[] { 'x', 'y', 'z' }, original);
    }

    // ---------- Normal removal scenarios ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideNormalRemovalCases")
    void testRemoveItemNormal(String description, Object[] inputArray, int pos, Object[] expectedArray) {
        // The generic method requires a typed array; we rely on the runtime type of inputArray.
        @SuppressWarnings("unchecked")
        Object[] result = ArrayUtilities.removeItem(inputArray, pos);
        assertArrayEquals(expectedArray, result, description);
    }

    // ---------- Edge case scenarios ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideEdgeCaseRemovalCases")
    void testRemoveItemEdgeCases(String description, Object[] inputArray, int pos, Object expected) {
        if (expected instanceof Class && ((Class<?>) expected).isAssignableFrom(Throwable.class)) {
            // Expected an exception
            Class<? extends Throwable> exceptionClass = (Class<? extends Throwable>) expected;
            assertThrows(exceptionClass, () -> ArrayUtilities.removeItem(inputArray, pos), description);
        } else {
            // Expected a normal result array
            @SuppressWarnings("unchecked")
            Object[] result = ArrayUtilities.removeItem(inputArray, pos);
            assertArrayEquals((Object[]) expected, result, description);
        }
    }

    // ---------- Invalid parameter scenarios ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideInvalidParameterCases")
    void testRemoveItemInvalidParameters(String description, Object[] inputArray, int pos, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> ArrayUtilities.removeItem(inputArray, pos), description);
    }
}
