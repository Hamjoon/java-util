package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Array;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ArrayUtilities_toArray_Test {

    class Person {

        final String name;

        Person(String name) {
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof Person) && ((Person) o).name.equals(this.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name);
        }
    }

    private static Stream<Arguments> provideSuccessfulCases() {
        return Stream.of(// Empty collection – String[]
        Arguments.of("Empty collection should result in an empty array of the requested type.", String.class, Collections.emptyList(), new String[0]), // Non‑empty collection – String[]
        Arguments.of("Non‑empty collection of Strings should be copied preserving order.", String.class, Arrays.asList("alpha", "beta", "gamma"), new String[] { "alpha", "beta", "gamma" }), // Heterogeneous collection – Object[]
        Arguments.of("When the target type is Object, a heterogeneous collection should be converted to an Object[] containing the same elements.", Object.class, Arrays.asList("text", 42, true), new Object[] { "text", 42, true }), // CharSequence collection (String + StringBuilder)
        Arguments.of("A collection of objects that implement CharSequence should be cast to a CharSequence[]; the StringBuilder element is represented by its toString() value in the expected array.", CharSequence.class, Arrays.asList("one", new StringBuilder("two")), new CharSequence[] { "one", new StringBuilder("two") }), // Integer collection
        Arguments.of("A collection of Integer objects should be converted to an Integer[] preserving order and with the correct component type.", Integer.class, Arrays.asList(1, 2, 3), new Integer[] { 1, 2, 3 }), // Number collection (Integer + Double)
        Arguments.of("A heterogeneous numeric collection (Integer and Double) cast to Number[]; each element is a subclass of Number.", Number.class, Arrays.asList(5, 2.5), new Number[] { 5, 2.5 }), // List collection (ArrayList + LinkedList)
        Arguments.of("A collection of List implementations should be converted to a List[]; verifies handling of interface component types.", List.class, Arrays.asList(Collections.singletonList("a"), new LinkedList<>(Arrays.asList("b", "c"))), new List[] { Collections.singletonList("a"), new LinkedList<>(Arrays.asList("b", "c")) }), // Empty CharSequence collection
        Arguments.of("Empty collection with an interface as target type should produce an empty CharSequence array.", CharSequence.class, Collections.emptyList(), new CharSequence[0]), // Single‑element String collection
        Arguments.of("Single‑element collection should result in a one‑element String[].", String.class, Collections.singletonList("single"), new String[] { "single" }), // Comparable collection
        Arguments.of("Elements that implement Comparable are cast to a Comparable[]; checks that a common super‑interface works.", Comparable.class, Arrays.asList("a", "b"), new Comparable[] { "a", "b" }), // LinkedHashSet preserving insertion order
        Arguments.of("A LinkedHashSet preserves insertion order; converting it to Object[] should keep that order.", Object.class, new LinkedHashSet<>(Arrays.asList("first", "second")), new Object[] { "first", "second" }), // Collection with nulls (Integer[])
        Arguments.of("Null values are allowed in reference‑type arrays; verifies that nulls are copied unchanged.", Integer.class, Arrays.asList(null, 10), new Integer[] { null, 10 }), // Collection with null elements (String[])
        Arguments.of("Collections containing null elements should be converted to an array with nulls preserved at the same positions.", String.class, Arrays.asList(null, "present", null), new String[] { null, "present", null }));
    }

    private static Stream<Arguments> provideExceptionCases() {
        return Stream.of(// Incompatible element (String[] cannot hold Integer)
        Arguments.of("If the collection contains an element (Integer) that cannot be stored in a String[] the method must throw ArrayStoreException when Array.set is invoked.", String.class, Arrays.asList("valid", 123), ArrayStoreException.class), // Null collection
        Arguments.of("Passing a null collection should cause a NullPointerException when c.toArray(...) is called.", String.class, null, NullPointerException.class), // Null class argument
        Arguments.of("Passing a null Class argument should cause a NullPointerException when Array.newInstance is invoked.", null, Collections.emptyList(), NullPointerException.class), // Primitive component type (int)
        Arguments.of("Using a primitive component type (int) with a Collection of Integer objects leads to an ArrayStoreException during the c.toArray(...) call because a primitive array cannot store reference values.", int.class, Arrays.asList(1, 2, 3), ArrayStoreException.class), // void.class – illegal component type
        Arguments.of("Array.newInstance does not accept void.class as a component type and throws IllegalArgumentException.", void.class, Collections.emptyList(), IllegalArgumentException.class), // Number.class with incompatible String element
        Arguments.of("When the target component type is Number but the collection contains an incompatible element (String), the Collection.toArray call throws ArrayStoreException before the manual copying loop.", Number.class, Collections.singletonList("text"), ArrayStoreException.class));
    }

    @Test
    void toArray_WithIntegerCollection_ReturnsIntegerArray() {
        // given
        Collection<Integer> source = Arrays.asList(1, 2, 3, 4);
        // when
        Integer[] result = ArrayUtilities.toArray(Integer.class, source);
        // then
        assertNotNull(result);
        assertEquals(source.size(), result.length);
        assertArrayEquals(new Integer[] { 1, 2, 3, 4 }, result);
        // verify the runtime component type of the array
        assertEquals(Integer.class, result.getClass().getComponentType());
    }

    @Test
    void toArray_WithStringCollection_ReturnsStringArray() {
        // given
        List<String> source = new ArrayList<>();
        source.add("alpha");
        source.add("beta");
        source.add("gamma");
        // when
        String[] result = ArrayUtilities.toArray(String.class, source);
        // then
        assertArrayEquals(new String[] { "alpha", "beta", "gamma" }, result);
        assertEquals(String.class, result.getClass().getComponentType());
    }

    @Test
    void toArray_WithEmptyCollection_ReturnsEmptyArray() {
        // given
        Collection<Double> source = Collections.emptyList();
        // when
        Double[] result = ArrayUtilities.toArray(Double.class, source);
        // then
        assertNotNull(result);
        assertEquals(0, result.length);
        assertEquals(Double.class, result.getClass().getComponentType());
    }

    @Test
    void toArray_WithNullElements_PreservesNulls() {
        // given
        List<String> source = Arrays.asList("first", null, "third");
        // when
        String[] result = ArrayUtilities.toArray(String.class, source);
        // then
        assertArrayEquals(new String[] { "first", null, "third" }, result);
    }

    @Test
    void toArray_WithIncompatibleElement_ThrowsIllegalArgumentException() {
        // given: a collection of Numbers, but we ask for an Integer[] array.
        Collection<Number> source = Arrays.asList(1, 2L, 3.0);
        // when / then
        assertThrows(IllegalArgumentException.class, () -> {
            // The cast to Integer[] is safe for compilation; the runtime
            // failure occurs inside Array.set when it cannot store a Long
            // or Double into an Integer array.
            ArrayUtilities.toArray(Integer.class, source);
        });
    }

    @Test
    void toArray_WithCustomObject_ReturnsCustomArray() {
        // given
        class Person {

            final String name;

            Person(String name) {
                this.name = name;
            }

            @Override
            public boolean equals(Object o) {
                return (o instanceof Person) && ((Person) o).name.equals(this.name);
            }

            @Override
            public int hashCode() {
                return Objects.hash(name);
            }
        }
        List<Person> source = Arrays.asList(new Person("Bob"), new Person("Alice"));
        // when
        Person[] result = ArrayUtilities.toArray(Person.class, source);
        // then
        assertArrayEquals(source.toArray(new Person[0]), result);
        assertEquals(Person.class, result.getClass().getComponentType());
    }

    /* -------------------------------------------------------------
     *  Successful conversions – parameterised tests covering the
     *  JSON “toArray tests” and “additional tests” groups.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideSuccessfulCases")
    void toArray_Successful(String description, Class<?> targetClass, Collection<?> collection, Object[] expected) {
        // when
        Object result = ArrayUtilities.toArray(targetClass, collection);
        // then – generic checks
        assertNotNull(result, "Resulting array must not be null");
        assertTrue(result.getClass().isArray(), "Result must be an array");
        assertEquals(targetClass, result.getClass().getComponentType(), "Component type must match the requested class");
        int length = Array.getLength(result);
        assertEquals(expected.length, length, "Result array length must match expected length");
        // element‑wise verification
        for (int i = 0; i < length; i++) {
            Object actualElement = Array.get(result, i);
            Object expectedElement = expected[i];
            // CharSequence special case – compare via toString()
            if (CharSequence.class.isAssignableFrom(targetClass)) {
                assertEquals(String.valueOf(expectedElement), String.valueOf(actualElement), "Element at index " + i + " must match (toString comparison)");
            } else {
                assertEquals(expectedElement, actualElement, "Element at index " + i + " must match");
            }
        }
    }

    /* -------------------------------------------------------------
     *  Exception scenarios – parameterised tests covering the JSON
     *  “exception tests” group.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideExceptionCases")
    void toArray_Exceptions(String description, Class<?> targetClass, Collection<?> collection, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> ArrayUtilities.toArray(targetClass, collection), description);
    }
}
