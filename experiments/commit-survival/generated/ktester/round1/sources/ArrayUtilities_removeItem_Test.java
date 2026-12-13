package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Array;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ArrayUtilities_removeItem_Test {

    /* --------------------------------------------------------------------- */
    static class MyObj {

        int id;

        String name;

        MyObj(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof MyObj))
                return false;
            MyObj myObj = (MyObj) o;
            return id == myObj.id && name.equals(myObj.name);
        }

        @Override
        public int hashCode() {
            return 31 * id + name.hashCode();
        }

        @Override
        public String toString() {
            return "MyObj{id=" + id + ", name='" + name + "'}";
        }
    }

    static Stream<Arguments> provideNormalMiddleRemoval() {
        return Stream.of(Arguments.of(new Integer[] { 1, 2, 3, 4, 5 }, 2, new Integer[] { 1, 2, 4, 5 }), Arguments.of(new String[] { "alpha", "beta", "gamma", "delta" }, 2, new String[] { "alpha", "beta", "delta" }));
    }

    static Stream<Arguments> provideBoundaryPositions() {
        return Stream.of(Arguments.of(new String[] { "a", "b", "c" }, 0, new String[] { "b", "c" }), Arguments.of(new String[] { "a", "b", "c" }, 2, new String[] { "a", "b" }), Arguments.of(new Integer[] { 1, 2, 3 }, 0, new Integer[] { 2, 3 }), Arguments.of(new Character[] { 'x', 'y', 'z' }, 2, new Character[] { 'x', 'y' }));
    }

    static Stream<Arguments> provideDifferentComponentTypes() {
        return Stream.of(Arguments.of(new Boolean[] { true, false, true }, 1, new Boolean[] { true, true }), Arguments.of(new String[] { "x", "y" }, 0, new String[] { "y" }));
    }

    static Stream<Arguments> provideRemovalOfNullElements() {
        return Stream.of(Arguments.of(new Object[] { null, "a", null }, 0, new Object[] { "a", null }), Arguments.of(new Object[] { "x", null, "y" }, 1, new Object[] { "x", "y" }));
    }

    @Test
    @DisplayName("Remove an element from the middle of the array")
    void removeMiddleElement() {
        String[] original = new String[] { "alpha", "beta", "gamma", "delta" };
        // remove "gamma"
        String[] result = ArrayUtilities.removeItem(original, 2);
        assertArrayEquals(new String[] { "alpha", "beta", "delta" }, result);
        // Verify that the original array is unchanged
        assertArrayEquals(new String[] { "alpha", "beta", "gamma", "delta" }, original);
    }

    @Test
    @DisplayName("Remove the first element")
    void removeFirstElement() {
        Integer[] original = new Integer[] { 1, 2, 3 };
        // remove 1
        Integer[] result = ArrayUtilities.removeItem(original, 0);
        assertArrayEquals(new Integer[] { 2, 3 }, result);
    }

    @Test
    @DisplayName("Remove the last element")
    void removeLastElement() {
        Character[] original = new Character[] { 'x', 'y', 'z' };
        // remove 'z'
        Character[] result = ArrayUtilities.removeItem(original, 2);
        assertArrayEquals(new Character[] { 'x', 'y' }, result);
    }

    @Test
    @DisplayName("Remove the only element resulting in an empty array")
    void removeOnlyElement() {
        Double[] original = new Double[] { 3.14 };
        Double[] result = ArrayUtilities.removeItem(original, 0);
        assertEquals(0, result.length);
        // The component type should still be Double
        assertEquals(Double.class, result.getClass().getComponentType());
    }

    @Test
    @DisplayName("Attempt to remove with a negative index throws ArrayIndexOutOfBoundsException")
    void removeWithNegativeIndex() {
        String[] original = new String[] { "a", "b" };
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> ArrayUtilities.removeItem(original, -1));
    }

    @Test
    @DisplayName("Attempt to remove with an index equal to length throws ArrayIndexOutOfBoundsException")
    void removeWithIndexEqualToLength() {
        String[] original = new String[] { "a", "b" };
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> ArrayUtilities.removeItem(original, original.length));
    }

    @Test
    @DisplayName("Passing a null array results in NullPointerException")
    void removeFromNullArray() {
        assertThrows(NullPointerException.class, () -> ArrayUtilities.removeItem(null, 0));
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: remove index {1} from {0}")
    @MethodSource("provideBoundaryPositions")
    @DisplayName("Boundary positions")
    void removeBoundaryPositions(Object[] array, int pos, Object[] expected) {
        Object[] result = ArrayUtilities.removeItem(array, pos);
        assertArrayEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Removing from an empty array throws NegativeArraySizeException")
    void removeFromEmptyArray() {
        String[] empty = new String[0];
        assertThrows(NegativeArraySizeException.class, () -> ArrayUtilities.removeItem(empty, 0));
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: remove index {1} from {0}")
    @MethodSource("provideDifferentComponentTypes")
    @DisplayName("Different component types")
    void removeDifferentComponentTypes(Object[] array, int pos, Object[] expected) {
        Object[] result = ArrayUtilities.removeItem(array, pos);
        assertArrayEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: remove index {1} from {0}")
    @MethodSource("provideRemovalOfNullElements")
    @DisplayName("Removal of null element")
    void removeNullElements(Object[] array, int pos, Object[] expected) {
        Object[] result = ArrayUtilities.removeItem(array, pos);
        assertArrayEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Original array remains unchanged after removal")
    void originalArrayImmutability() {
        Integer[] original = { 1, 2, 3, 4 };
        Integer[] result = ArrayUtilities.removeItem(original, 2);
        assertArrayEquals(new Integer[] { 1, 2, 4 }, result);
        assertArrayEquals(new Integer[] { 1, 2, 3, 4 }, original);
    }

    @Test
    @DisplayName("Component type preservation for custom objects")
    void componentTypePreservationCustomObject() {
        MyObj[] array = { new MyObj(1, "A"), new MyObj(2, "B"), new MyObj(3, "C") };
        MyObj[] result = ArrayUtilities.removeItem(array, 1);
        assertArrayEquals(new MyObj[] { new MyObj(1, "A"), new MyObj(3, "C") }, result);
        // Verify component type is still MyObj
        assertEquals(MyObj.class, result.getClass().getComponentType());
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Removal from an array of Class objects")
    void removalFromClassArray() {
        Class<?>[] array = { String.class, Integer.class, Boolean.class };
        Class<?>[] result = ArrayUtilities.removeItem(array, 1);
        assertArrayEquals(new Class<?>[] { String.class, Boolean.class }, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Removal from a two‑dimensional array")
    void removalFromMultidimensionalArray() {
        Integer[][] array = { { 1, 2 }, { 3, 4 }, { 5, 6 } };
        Integer[][] result = ArrayUtilities.removeItem(array, 1);
        Integer[][] expected = { { 1, 2 }, { 5, 6 } };
        assertArrayEquals(expected, result);
        // Component type should be Integer[]
        assertEquals(Integer[].class, result.getClass().getComponentType());
    }
}