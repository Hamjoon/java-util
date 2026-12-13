package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.DayOfWeek;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class ArrayUtilities_shallowCopy_Test {

    /* --------------------------------------------------------------------- */
    static class Person {

        String name;

        Person(String name) {
            this.name = name;
        }

        void setName(String newName) {
            this.name = newName;
        }

        String getName() {
            return name;
        }
    }

    private static Stream<Arguments> provideArraysForParameterizedCopy() {
        return Stream.of(arguments((Object) null), arguments((Object) new String[0]), arguments((Object) new Integer[] { 42 }), arguments((Object) new String[] { "x", "y", "z" }));
    }

    @Test
    void shallowCopyReturnsNullWhenInputIsNull() {
        assertNull(ArrayUtilities.shallowCopy(null), "shallowCopy(null) should return null");
    }

    @Test
    void shallowCopyCreatesNewArrayInstance() {
        String[] original = new String[] { "alpha", "beta", "gamma" };
        String[] copy = ArrayUtilities.shallowCopy(original);
        // The returned array must be a different instance
        assertNotSame(original, copy, "The shallow copy should be a different array instance");
        // Elements themselves must be the same (shallow copy)
        for (int i = 0; i < original.length; i++) {
            assertSame(original[i], copy[i], "Element at index " + i + " should be the same reference in the copy");
        }
    }

    @Test
    void shallowCopyDoesNotAffectOriginalWhenModified() {
        String[] original = new String[] { "one", "two", "three" };
        String[] copy = ArrayUtilities.shallowCopy(original);
        // Change the copy's element reference
        copy[0] = "changed";
        // Original must stay unchanged
        assertEquals("one", original[0], "Modifying the copy must not modify the original array");
        assertEquals("changed", copy[0], "The copy should reflect the modification made to it");
    }

    @Test
    void shallowCopyWorksWithEmptyArray() {
        Integer[] empty = new Integer[0];
        Integer[] result = ArrayUtilities.shallowCopy(empty);
        assertNotSame(empty, result, "Even an empty array should be cloned to a new instance");
        assertEquals(0, result.length, "The cloned empty array must have length 0");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void shallowCopySingleElementArray() {
        Integer[] original = new Integer[] { 42 };
        Integer[] copy = ArrayUtilities.shallowCopy(original);
        assertNotSame(original, copy, "The copy must be a different array instance");
        assertEquals(1, copy.length);
        assertSame(original[0], copy[0], "The single element reference must be identical (shallow copy)");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void shallowCopyMultipleElementArray() {
        String[] original = new String[] { "a", "b", "c" };
        String[] copy = ArrayUtilities.shallowCopy(original);
        assertNotSame(original, copy, "The copy must be a different array instance");
        assertArrayEquals(original, copy, "Content order must be preserved");
        // Verify shallow nature
        for (int i = 0; i < original.length; i++) {
            assertSame(original[i], copy[i], "Element at index " + i + " should be the same reference");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void shallowCopyPreservesMutableElementReferences() {
        Person p1 = new Person("Alice");
        Person p2 = new Person("Bob");
        Person[] original = new Person[] { p1, p2 };
        Person[] copy = ArrayUtilities.shallowCopy(original);
        // Verify same element references
        assertSame(p1, copy[0]);
        assertSame(p2, copy[1]);
        // Mutate original element and ensure copy sees the change (shallow copy)
        p1.setName("Alice‑Changed");
        assertEquals("Alice‑Changed", copy[0].getName(), "Changing a field of an original element must be reflected in the copy");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void shallowCopyHandlesNullElements() {
        String[] original = new String[] { null, "foo", null };
        String[] copy = ArrayUtilities.shallowCopy(original);
        assertNotSame(original, copy);
        assertArrayEquals(original, copy);
        // Explicitly check null positions
        assertNull(copy[0]);
        assertEquals("foo", copy[1]);
        assertNull(copy[2]);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void shallowCopyRetainsDuplicateReferences() {
        Person shared = new Person("Alice");
        Person[] original = new Person[] { shared, shared };
        Person[] copy = ArrayUtilities.shallowCopy(original);
        assertNotSame(original, copy);
        assertSame(original[0], copy[0]);
        assertSame(original[1], copy[1]);
        // Both positions should refer to the same object
        assertSame(copy[0], copy[1]);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void shallowCopyCovariantArray() {
        Number[] original = new Number[] { Integer.valueOf(1), Double.valueOf(2.5) };
        Number[] copy = ArrayUtilities.shallowCopy(original);
        assertNotSame(original, copy);
        assertArrayEquals(original, copy);
        // Verify concrete types are preserved
        assertTrue(copy[0] instanceof Integer);
        assertTrue(copy[1] instanceof Double);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void shallowCopyEnumArray() {
        DayOfWeek[] original = DayOfWeek.values();
        DayOfWeek[] copy = ArrayUtilities.shallowCopy(original);
        assertNotSame(original, copy);
        assertArrayEquals(original, copy);
        // Enums are singletons – reference equality expected
        for (int i = 0; i < original.length; i++) {
            assertSame(original[i], copy[i]);
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void shallowCopyPreservesRuntimeComponentType() {
        Integer[] original = new Integer[] { 1, 2, 3 };
        Integer[] copy = ArrayUtilities.shallowCopy(original);
        assertEquals(Integer[].class, copy.getClass(), "The cloned array must have the exact same runtime component type");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void shallowCopyIsIndependentFromLaterSourceModifications() {
        String[] original = new String[] { "a", "b", "c" };
        String[] copy = ArrayUtilities.shallowCopy(original);
        // Modify the original after copying
        original[0] = "z";
        assertEquals("a", copy[0], "Changing the source array after copying must not affect the copy");
        assertEquals("z", original[0], "Original array should reflect the modification");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => array={0}")
    @MethodSource("provideArraysForParameterizedCopy")
    void shallowCopyParameterized(Object[] inputArray) {
        // Cast to generic Object[]; the method is generic, so this works for any reference type
        Object[] copy = ArrayUtilities.shallowCopy(inputArray);
        if (inputArray == null) {
            assertNull(copy);
        } else {
            assertNotSame(inputArray, copy, "Copy must be a new instance");
            assertArrayEquals(inputArray, copy, "Content must be equal");
            // Verify shallow nature for non‑null elements
            for (int i = 0; i < inputArray.length; i++) {
                if (inputArray[i] != null) {
                    assertSame(inputArray[i], copy[i], "Element at index " + i + " should be the same reference");
                } else {
                    assertNull(copy[i]);
                }
            }
        }
    }
}
