package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Array;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ArrayUtilities_addAll_Test {

    /**
     * Simple POJO used for the custom‑object test case.
     */
    private static final class Person {

        private final String name;

        Person(String name) {
            this.name = name;
        }

        // equals & hashCode are required for assertArrayEquals to work correctly
        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Person))
                return false;
            Person person = (Person) o;
            return name.equals(person.name);
        }

        @Override
        public int hashCode() {
            return name.hashCode();
        }

        @Override
        public String toString() {
            return "Person{name='" + name + "'}";
        }
    }

    private static Stream<Arguments> provideNormalConcatenation() {
        return Stream.of(Arguments.of("Both arrays contain Integer elements", new Integer[] { 1, 2, 3 }, new Integer[] { 4, 5 }, new Integer[] { 1, 2, 3, 4, 5 }), Arguments.of("First array empty, second non‑empty", new Integer[] {}, new Integer[] { 7, 8 }, new Integer[] { 7, 8 }), Arguments.of("Second array empty, first non‑empty", new Integer[] { 9, 10 }, new Integer[] {}, new Integer[] { 9, 10 }), Arguments.of("Both arrays empty", new String[] {}, new String[] {}, new String[] {}), Arguments.of("String arrays concatenated", new String[] { "a", "b" }, new String[] { "c" }, new String[] { "a", "b", "c" }));
    }

    private static Stream<Arguments> provideArray1Null() {
        return Stream.of(Arguments.of("array1 null, array2 non‑empty Integer array", null, new Integer[] { 1, 2, 3 }, new Integer[] { 1, 2, 3 }), Arguments.of("array1 null, array2 empty Integer array", null, new Integer[] {}, new Integer[] {}));
    }

    private static Stream<Arguments> provideArray2Null() {
        return Stream.of(Arguments.of("array2 null, array1 non‑empty String array", new String[] { "x", "y" }, null, new String[] { "x", "y" }), Arguments.of("array2 null, array1 empty String array", new String[] {}, null, new String[] {}));
    }

    private static Stream<Arguments> provideWrapperTypes() {
        return Stream.of(Arguments.of("Byte wrapper concatenation", new Byte[] { 1, 2 }, new Byte[] { 3 }, new Byte[] { 1, 2, 3 }), Arguments.of("Character wrapper concatenation", new Character[] { 'x' }, new Character[] { 'y', 'z' }, new Character[] { 'x', 'y', 'z' }));
    }

    @Test
    void addAll_BothArraysNonNull_ReturnsCombinedArray() {
        // given
        String[] first = { "a", "b", "c" };
        String[] second = { "d", "e" };
        // when
        String[] result = ArrayUtilities.addAll(first, second);
        // then
        assertNotNull(result);
        assertEquals(5, result.length);
        assertArrayEquals(new String[] { "a", "b", "c", "d", "e" }, result);
        // ensure a new array instance was created
        assertNotSame(first, result);
        assertNotSame(second, result);
    }

    @Test
    void addAll_FirstArrayNull_ReturnsShallowCopyOfSecond() {
        // given
        Integer[] second = { 1, 2, 3 };
        // when
        Integer[] result = ArrayUtilities.addAll(null, second);
        // then
        assertNotNull(result);
        assertEquals(3, result.length);
        assertArrayEquals(new Integer[] { 1, 2, 3 }, result);
        // result must be a different instance from the source
        assertNotSame(second, result);
    }

    @Test
    void addAll_SecondArrayNull_ReturnsShallowCopyOfFirst() {
        // given
        Double[] first = { 1.1, 2.2 };
        // when
        Double[] result = ArrayUtilities.addAll(first, null);
        // then
        assertNotNull(result);
        assertEquals(2, result.length);
        assertArrayEquals(new Double[] { 1.1, 2.2 }, result);
        assertNotSame(first, result);
    }

    @Test
    void addAll_BothArraysEmpty_ReturnsEmptyArray() {
        // given
        String[] first = new String[0];
        String[] second = new String[0];
        // when
        String[] result = ArrayUtilities.addAll(first, second);
        // then
        assertNotNull(result);
        assertEquals(0, result.length);
        // The result type should be the same component type as the inputs
        assertEquals(String.class, result.getClass().getComponentType());
    }

    @Test
    void addAll_FirstArrayEmpty_SecondNonEmpty_ReturnsCopyOfSecond() {
        // given
        String[] first = new String[0];
        String[] second = { "x", "y" };
        // when
        String[] result = ArrayUtilities.addAll(first, second);
        // then
        assertArrayEquals(new String[] { "x", "y" }, result);
        assertNotSame(second, result);
    }

    @Test
    void addAll_SecondArrayEmpty_FirstNonEmpty_ReturnsCopyOfFirst() {
        // given
        Integer[] first = { 10, 20 };
        Integer[] second = new Integer[0];
        // when
        Integer[] result = ArrayUtilities.addAll(first, second);
        // then
        assertArrayEquals(new Integer[] { 10, 20 }, result);
        assertNotSame(first, result);
    }

    @Test
    void addAll_DifferentReferenceTypes_MaintainsRuntimeComponentType() {
        // given
        Number[] first = { 1, 2.5 };
        Number[] second = { 3L };
        // when
        Number[] result = ArrayUtilities.addAll(first, second);
        // then
        assertArrayEquals(new Number[] { 1, 2.5, 3L }, result);
        // Component type should be Number (the runtime type of the input arrays)
        assertEquals(Number.class, result.getClass().getComponentType());
    }

    /**
     * Group: Both arrays non‑null – normal concatenation (including empty cases).
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideNormalConcatenation")
    void addAll_NormalConcatenation(String description, Object[] array1, Object[] array2, Object[] expected) {
        // when
        Object[] result = ArrayUtilities.addAll(array1, array2);
        // then
        assertNotNull(result, "Result must not be null");
        assertArrayEquals(expected, result, "Result array content mismatch");
        // a new array instance must be created
        assertNotSame(array1, result);
        assertNotSame(array2, result);
    }

    /**
     * Group: array1 null – shallow copy of array2.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideArray1Null")
    void addAll_Array1Null(String description, Object[] array1, Object[] array2, Object[] expected) {
        // when
        Object[] result = ArrayUtilities.addAll(array1, array2);
        // then
        assertNotNull(result);
        assertArrayEquals(expected, result);
        assertNotSame(array2, result);
    }

    /**
     * Group: array2 null – shallow copy of array1.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideArray2Null")
    void addAll_Array2Null(String description, Object[] array1, Object[] array2, Object[] expected) {
        // when
        Object[] result = ArrayUtilities.addAll(array1, array2);
        // then
        assertNotNull(result);
        assertArrayEquals(expected, result);
        assertNotSame(array1, result);
    }

    /**
     * Group: both arrays null – null result.
     */
    @Test
    void addAll_BothArraysNull_ReturnsNull() {
        // when
        Object[] result = ArrayUtilities.addAll(null, null);
        // then
        assertNull(result, "When both inputs are null the method should return null");
    }

    /**
     * Group: arrays containing null elements.
     */
    @Test
    void addAll_ArraysContainingNullElements_PreservesNulls() {
        // given
        String[] first = { null, "a" };
        String[] second = { "b", null };
        // when
        String[] result = ArrayUtilities.addAll(first, second);
        // then
        assertArrayEquals(new String[] { null, "a", "b", null }, result);
        assertNotSame(first, result);
        assertNotSame(second, result);
    }

    /**
     * Group: arrays with subclass‑superclass component types.
     */
    @Test
    void addAll_SubclassSuperclassComponentTypes_ConcatenatesCorrectly() {
        // given
        // Integer instances
        Number[] first = { 1, 2 };
        // Double instances
        Number[] second = { 3.5, 4.5 };
        // when
        Number[] result = ArrayUtilities.addAll(first, second);
        // then
        assertArrayEquals(new Number[] { 1, 2, 3.5, 4.5 }, result);
        // The runtime component type must be Number (the type of the first array)
        assertEquals(Number.class, result.getClass().getComponentType());
    }

    /**
     * Group: arrays of custom object type.
     */
    @Test
    void addAll_CustomObjectArray_ConcatenatesAndPreservesEquality() {
        // given
        Person[] first = { new Person("Alice") };
        Person[] second = { new Person("Bob") };
        // when
        Person[] result = ArrayUtilities.addAll(first, second);
        // then
        assertArrayEquals(new Person[] { new Person("Alice"), new Person("Bob") }, result);
        assertNotSame(first, result);
        assertNotSame(second, result);
    }

    /**
     * Group: primitive wrapper types (Byte, Character).
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideWrapperTypes")
    void addAll_PrimitiveWrapperTypes(String description, Object[] array1, Object[] array2, Object[] expected) {
        // when
        Object[] result = ArrayUtilities.addAll(array1, array2);
        // then
        assertArrayEquals(expected, result);
        assertNotSame(array1, result);
        assertNotSame(array2, result);
    }

    /**
     * Group: component type mismatch – expect ArrayStoreException.
     */
    @Test
    void addAll_ComponentTypeMismatch_ThrowsArrayStoreException() {
        // given
        String[] first = { "a" };
        Integer[] second = { 1 };
        // when / then
        assertThrows(ArrayStoreException.class, () -> ArrayUtilities.addAll(first, second), "Mismatched component types should trigger ArrayStoreException");
    }
}