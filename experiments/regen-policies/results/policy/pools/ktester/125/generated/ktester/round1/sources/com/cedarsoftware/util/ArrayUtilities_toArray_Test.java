package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.IntStream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Iterator;
import java.util.Objects;

@ExtendWith(MockitoExtension.class)
class ArrayUtilities_toArray_Test {

    /**
     * Simple POJO used for the “Custom POJO handling” test case.
     */
    static final class MyPojo {

        private final int id;

        private final String name;

        MyPojo(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof MyPojo))
                return false;
            MyPojo myPojo = (MyPojo) o;
            return id == myPojo.id && Objects.equals(name, myPojo.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id, name);
        }

        @Override
        public String toString() {
            return "MyPojo{id=" + id + ", name='" + name + "'}";
        }
    }

    /**
     * A list that deliberately mutates itself after {@code iterator()} is called.
     * This forces the iterator to detect a structural change and throw
     * {@link ConcurrentModificationException} on the first {@code next()} call.
     */
    static final class ConcurrentModificationList<E> extends ArrayList<E> {

        ConcurrentModificationList(Collection<? extends E> c) {
            super(c);
        }

        @Override
        public Iterator<E> iterator() {
            // iterator sees current modCount
            Iterator<E> it = super.iterator();
            // mutate the list *after* the iterator has been created
            this.add(null);
            return it;
        }
    }

    static Stream<Arguments> normalScenarios() {
        return Stream.of(
                Arguments.of("Typical usage with a non‑empty collection of Strings", String.class,
                        List.of("alpha", "beta", "gamma"),
                        new String[] { "alpha", "beta", "gamma" }),
                Arguments.of("Empty collection of Integers", Integer.class,
                        Collections.emptyList(),
                        new Integer[] {}),
                Arguments.of("Collection contains a null element (String)", String.class,
                        List.of("first", null, "last"),
                        new String[] { "first", null, "last" }),
                Arguments.of("Number abstract class as target – heterogeneous numeric types", Number.class,
                        List.of(42, 3.14, -7),
                        new Number[] { 42, 3.14, -7 }),
                Arguments.of("Object.class as target – mixed element types", Object.class,
                        List.of("string", 99, true, null),
                        new Object[] { "string", 99, true, null }),
                Arguments.of("Custom POJO handling", MyPojo.class,
                        List.of(new MyPojo(1, "Alice"), new MyPojo(2, "Bob")),
                        new MyPojo[] { new MyPojo(1, "Alice"), new MyPojo(2, "Bob") }),
                Arguments.of("Collection consisting solely of nulls", String.class,
                        List.of(null, null, null),
                        new String[] { null, null, null }),
                Arguments.of("Large collection boundary (100 integers)", Integer.class,
                        IntStream.range(0, 100).boxed().toList(),
                        IntStream.range(0, 100).boxed().toArray(Integer[]::new))
        );
    }

    static Stream<Arguments> exceptionScenarios() {
        return Stream.of(
                Arguments.of("Type mismatch – trying to store Integer into String[]", String.class,
                        List.of("hello", 123, "world"),
                        ArrayStoreException.class),
                Arguments.of("Null classToCastTo – should throw NullPointerException", null,
                        List.of("a", "b"),
                        NullPointerException.class),
                Arguments.of("Null collection – should throw NullPointerException", Integer.class,
                        null,
                        NullPointerException.class),
                Arguments.of("Primitive component type (int.class) – illegal for Collection.toArray", int.class,
                        List.of(1, 2, 3),
                        ArrayStoreException.class),
                Arguments.of("Invalid class type (void) – IllegalArgumentException from Array.newInstance", void.class,
                        List.of((Object) null),
                        IllegalArgumentException.class),
                Arguments.of("Concurrent modification during iteration – should throw ConcurrentModificationException", String.class,
                        new ConcurrentModificationList<>(List.of("a", "b", "c")),
                        ConcurrentModificationException.class)
        );
    }

    @Test
    void toArray_WithStringCollection_ReturnsCorrectArray() {
        // given
        Collection<String> strings = new ArrayList<>();
        strings.add("foo");
        strings.add("bar");
        strings.add("baz");
        // when
        String[] result = ArrayUtilities.toArray(String.class, strings);
        // then
        assertNotNull(result);
        assertEquals(3, result.length);
        assertSame("foo", result[0]);
        assertSame("bar", result[1]);
        assertSame("baz", result[2]);
    }

    @Test
    void toArray_WithEmptyCollection_ReturnsEmptyArray() {
        // given
        Collection<Integer> empty = Collections.emptyList();
        // when
        Integer[] result = ArrayUtilities.toArray(Integer.class, empty);
        // then
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    void toArray_WithNullCollection_ThrowsNullPointerException() {
        // given
        Collection<Double> nullCollection = null;
        // when / then
        assertThrows(NullPointerException.class,
                () -> ArrayUtilities.toArray(Double.class, nullCollection));
    }

    @Test
    void toArray_WithCollectionContainingNullElements_PreservesNulls() {
        // given
        List<String> list = new ArrayList<>();
        list.add("first");
        list.add(null);
        list.add("last");
        // when
        String[] result = ArrayUtilities.toArray(String.class, list);
        // then
        assertNotNull(result);
        assertEquals(3, result.length);
        assertSame("first", result[0]);
        assertNull(result[1]);
        assertSame("last", result[2]);
    }

    @Test
    void toArray_WithIntegerCollection_ReturnsCorrectTypedArray() {
        // given
        Collection<Integer> ints = List.of(1, 2, 3, 4);
        // when
        Integer[] result = ArrayUtilities.toArray(Integer.class, ints);
        // then
        assertArrayEquals(new Integer[] { 1, 2, 3, 4 }, result);
    }

    /* --------------------------------------------------------------
     *  Normal scenarios – successful conversion of collections
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{0}")
    @MethodSource("normalScenarios")
    void toArray_NormalScenarios(String description, Class<?> targetClass,
                                 Collection<?> collection, Object[] expected) {
        // when
        Object[] result = ArrayUtilities.toArray(targetClass, collection);
        // then
        assertArrayEquals(expected, result);
    }

    /* --------------------------------------------------------------
     *  Exception scenarios – verify that the method throws as expected
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{0}")
    @MethodSource("exceptionScenarios")
    void toArray_ExceptionScenarios(String description, Class<?> targetClass,
                                    Collection<?> collection,
                                    Class<? extends Throwable> expectedException) {
        assertThrows(expectedException,
                () -> ArrayUtilities.toArray(targetClass, collection),
                description);
    }
}