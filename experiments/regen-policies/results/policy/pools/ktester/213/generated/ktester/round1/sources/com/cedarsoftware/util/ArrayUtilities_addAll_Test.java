package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Array;
import java.util.Objects;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ArrayUtilities_addAll_Test {

    /* --------------------------------------------------------------------- */
    private static final class Person {

        private final String name;

        private final int age;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        // Equality based on field values – useful for assertArrayEquals
        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Person))
                return false;
            Person person = (Person) o;
            return age == person.age && Objects.equals(name, person.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, age);
        }

        @Override
        public String toString() {
            return "Person{name='" + name + '\'' + ", age=" + age + '}';
        }
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> mergeScenarios() {
        return Stream.of(// Both non‑null, normal merge
        org.junit.jupiter.params.provider.Arguments.of("Both arrays non‑null, simple integers", new Integer[] { 1, 2 }, new Integer[] { 3, 4 }, new Integer[] { 1, 2, 3, 4 }), // First empty, second non‑empty
        org.junit.jupiter.params.provider.Arguments.of("First empty, second non‑empty", new Integer[] {}, new Integer[] { 7, 8 }, new Integer[] { 7, 8 }), // Second empty, first non‑empty
        org.junit.jupiter.params.provider.Arguments.of("Second empty, first non‑empty", new Integer[] { 9, 10 }, new Integer[] {}, new Integer[] { 9, 10 }), // Both empty
        org.junit.jupiter.params.provider.Arguments.of("Both arrays empty", new Integer[] {}, new Integer[] {}, new Integer[] {}));
    }

    @Test
    void whenFirstArrayIsNull_thenReturnsShallowCopyOfSecond() {
        Long[] second = new Long[] { 1L, 2L, 3L };
        Long[] result = ArrayUtilities.addAll(null, second);
        // result must be a new array, not the same reference
        assertNotSame(second, result);
        // but must contain the exact same element references
        assertArrayEquals(second, result);
    }

    @Test
    void whenSecondArrayIsNull_thenReturnsShallowCopyOfFirst() {
        String[] first = new String[] { "alpha", "beta" };
        String[] result = ArrayUtilities.addAll(first, null);
        assertNotSame(first, result);
        assertArrayEquals(first, result);
    }

    @Test
    void whenBothArraysAreNonNull_thenConcatenatesInOrder() {
        Integer[] a = new Integer[] { 10, 20 };
        Integer[] b = new Integer[] { 30, 40, 50 };
        Integer[] result = ArrayUtilities.addAll(a, b);
        // New array, not the same as either source
        assertNotSame(a, result);
        assertNotSame(b, result);
        // Expected concatenated content
        Integer[] expected = new Integer[] { 10, 20, 30, 40, 50 };
        assertArrayEquals(expected, result);
    }

    @Test
    void whenBothArraysAreEmpty_thenResultIsEmptyArray() {
        String[] empty1 = new String[0];
        String[] empty2 = new String[0];
        String[] result = ArrayUtilities.addAll(empty1, empty2);
        assertNotSame(empty1, result);
        assertNotSame(empty2, result);
        assertEquals(0, result.length);
    }

    @Test
    void whenArraysHaveIncompatibleComponentTypes_thenArrayStoreExceptionIsThrown() {
        Long[] longs = new Long[] { 1L, 2L };
        String[] strings = new String[] { "a", "b" };
        // The generic signature allows the call, but at runtime the
        // Array.newInstance uses the component type of the first array,
        // so copying a String into a Long[] triggers ArrayStoreException.
        assertThrows(ArrayStoreException.class, () -> ArrayUtilities.addAll(longs, strings));
    }

    @Test
    void whenArraysContainNullElements_thenNullsArePreserved() {
        String[] a = new String[] { "x", null };
        String[] b = new String[] { null, "y" };
        String[] result = ArrayUtilities.addAll(a, b);
        String[] expected = new String[] { "x", null, null, "y" };
        assertArrayEquals(expected, result);
    }

    @Test
    void whenBothArraysAreNull_thenResultIsNull() {
        // Both arguments are null → shallowCopy(null) returns null
        assertNull(ArrayUtilities.addAll(null, null));
    }

    @Test
    void whenArray2HasUnsafeRuntimeElement_thenArrayStoreExceptionIsThrown() {
        // array1 is a proper Integer[]
        Integer[] a = new Integer[] { 1, 2 };
        // Create an Integer[] reference that actually points to an Object[]
        // containing a String. This simulates an unsafe cast that the compiler
        // cannot catch.
        @SuppressWarnings("unchecked")
        Integer[] b = (Integer[]) (Object) new Object[] { "not-an-integer" };
        // The generic call compiles, but at copy time a String is inserted into
        // an Integer[] → ArrayStoreException.
        assertThrows(ArrayStoreException.class, () -> ArrayUtilities.addAll(a, b));
    }

    @Test
    void whenResultArrayMustPreserveComponentType_thenClassIsFirstArrayComponent() {
        String[] first = new String[] { "x", "y" };
        String[] second = new String[] { "z" };
        String[] result = ArrayUtilities.addAll(first, second);
        // Verify runtime component type
        assertEquals(String[].class, result.getClass());
    }

    @Test
    void whenMergingCustomObjects_thenReferencesArePreserved() {
        Person[] first = new Person[] { new Person("Alice", 30), new Person("Bob", 25) };
        Person[] second = new Person[] { new Person("Carol", 27) };
        Person[] result = ArrayUtilities.addAll(first, second);
        // Shallow copy – the same object references must appear in the result
        Person[] expected = new Person[] { first[0], first[1], second[0] };
        assertArrayEquals(expected, result);
    }

    @Test
    void whenResultIsReturned_thenItIsANewArrayInstance() {
        Integer[] a = new Integer[] { 10, 20 };
        Integer[] b = new Integer[] { 30, 40 };
        Integer[] result = ArrayUtilities.addAll(a, b);
        // The returned array must be a freshly allocated instance
        assertNotSame(a, result);
        assertNotSame(b, result);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("mergeScenarios")
    void whenMergingArrays_thenResultMatchesExpectation(String description, Object[] array1, Object[] array2, Object[] expected) {
        // The generic method works with any reference type, so we cast to Object[]
        Object[] result = ArrayUtilities.addAll(array1, array2);
        assertArrayEquals(expected, result, description);
    }
}
