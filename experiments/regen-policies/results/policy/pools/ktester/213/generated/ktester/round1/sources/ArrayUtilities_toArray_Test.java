package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import java.util.ConcurrentModificationException;
import java.lang.reflect.Array;

@ExtendWith(MockitoExtension.class)
class ArrayUtilities_toArray_Test {

    /* --------------------------------------------------------------------- */
    private static class ConcurrentModificationCollection<E> extends AbstractCollection<E> {

        private final List<E> delegate = new ArrayList<>();

        @Override
        public Iterator<E> iterator() {
            return new Iterator<E>() {

                private final Iterator<E> it = delegate.iterator();

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public E next() {
                    // Simulate concurrent modification by always throwing
                    throw new ConcurrentModificationException("Simulated CME");
                }
            };
        }

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean add(E e) {
            return delegate.add(e);
        }
    }

    private static Stream<Arguments> provideNormalAndEdgeCases() {
        return Stream.of(// Normal Cases
        Arguments.of(String.class, List.of("alpha", "beta", "gamma"), new String[] { "alpha", "beta", "gamma" }), Arguments.of(Integer.class, List.of(1, 2, 3, 4), new Integer[] { 1, 2, 3, 4 }), Arguments.of(Number.class, List.of(1, 2.5, 3L), new Number[] { 1, 2.5, 3L }), Arguments.of(Object.class, List.of("text", 42, null), new Object[] { "text", 42, null }), Arguments.of(String.class, Collections.emptyList(), new String[] {}), // Edge Cases
        Arguments.of(String.class, List.of("single"), new String[] { "single" }), Arguments.of(Boolean.class, List.of(true, false, true, false, true), new Boolean[] { true, false, true, false, true }));
    }

    @Test
    void toArray_withTypicalCollection_returnsTypedArray() {
        // given
        Collection<String> source = new ArrayList<>();
        source.add("alpha");
        source.add("beta");
        source.add("gamma");
        // when
        String[] result = ArrayUtilities.toArray(String.class, source);
        // then
        assertNotNull(result, "Resulting array must not be null");
        assertEquals(3, result.length, "Array length must match collection size");
        assertArrayEquals(new String[] { "alpha", "beta", "gamma" }, result, "Array contents must preserve insertion order");
        // ensure the runtime type is exactly String[]
        assertEquals(String[].class, result.getClass(), "Returned array must be of the requested component type");
    }

    @Test
    void toArray_withEmptyCollection_returnsEmptyTypedArray() {
        // given
        Collection<Integer> empty = Collections.emptyList();
        // when
        Integer[] result = ArrayUtilities.toArray(Integer.class, empty);
        // then
        assertNotNull(result, "Resulting array must not be null even for empty collection");
        assertEquals(0, result.length, "Array length must be zero for empty collection");
        assertEquals(Integer[].class, result.getClass(), "Returned array must be of the requested component type");
    }

    @Test
    void toArray_withCollectionContainingNullElements_preservesNulls() {
        // given
        List<String> source = new ArrayList<>();
        source.add("first");
        source.add(null);
        source.add("third");
        // when
        String[] result = ArrayUtilities.toArray(String.class, source);
        // then
        assertEquals(3, result.length);
        assertEquals("first", result[0]);
        assertNull(result[1], "Null element must be preserved in the resulting array");
        assertEquals("third", result[2]);
    }

    @Test
    void toArray_withMismatchedComponentType_throwsArrayStoreException() {
        // given
        Collection<String> strings = List.of("one", "two");
        // when / then
        assertThrows(ArrayStoreException.class, () -> ArrayUtilities.toArray(Integer.class, strings), "Storing String values into an Integer[] should trigger ArrayStoreException");
    }

    @Test
    void toArray_withNullCollection_throwsNullPointerException() {
        // given
        Collection<Object> nullCollection = null;
        // when / then
        assertThrows(NullPointerException.class, () -> ArrayUtilities.toArray(Object.class, nullCollection), "Passing a null collection should result in NPE");
    }

    @ParameterizedTest(name = "{index}: toArray({0}, {1}) => {2}")
    @MethodSource("provideNormalAndEdgeCases")
    void toArray_parameterized_normalAndEdge(Class<?> componentType, Collection<?> input, Object[] expected) {
        // when
        @SuppressWarnings("unchecked")
        Object[] result = ArrayUtilities.toArray((Class<Object>) componentType, input);
        // then
        assertNotNull(result, "Result must never be null");
        assertEquals(expected.length, result.length, "Result length must match expected");
        assertArrayEquals(expected, result, "Array contents must be equal to expected");
        assertEquals(Array.newInstance(componentType, 0).getClass(), result.getClass(), "Runtime array type must match the requested component type");
    }

    @Test
    void toArray_withInterfaceComponentType_CharSequence() {
        // given
        List<CharSequence> source = new ArrayList<>();
        // String implements CharSequence
        source.add("abc");
        // StringBuilder implements CharSequence
        source.add(new StringBuilder("def"));
        // when
        CharSequence[] result = ArrayUtilities.toArray(CharSequence.class, source);
        // then
        assertEquals(2, result.length);
        assertEquals("abc", result[0].toString());
        assertEquals("def", result[1].toString());
        assertEquals(CharSequence[].class, result.getClass(), "Returned array must be of type CharSequence[]");
    }

    @Test
    void toArray_withAbstractClassComponentType_AbstractList() {
        // given
        List<AbstractList<Integer>> source = new ArrayList<>();
        source.add(new ArrayList<>(Arrays.asList(1, 2)));
        source.add(new LinkedList<>(Arrays.asList(3, 4)));
        // when
        AbstractList<?>[] result = ArrayUtilities.toArray(AbstractList.class, source);
        // then
        assertEquals(2, result.length);
        assertTrue(result[0] instanceof ArrayList);
        assertTrue(result[1] instanceof LinkedList);
        assertArrayEquals(new Integer[] { 1, 2 }, result[0].toArray());
        assertArrayEquals(new Integer[] { 3, 4 }, result[1].toArray());
        assertEquals(AbstractList[].class, result.getClass(), "Returned array must be of type AbstractList[]");
    }

    @Test
    void toArray_withNullComponentClass_throwsNullPointerException() {
        // given
        Collection<String> source = List.of("a", "b");
        // when / then
        assertThrows(NullPointerException.class, () -> ArrayUtilities.toArray(null, source), "Null component class should cause NPE from Array.newInstance");
    }

    @Test
    void toArray_withNullCollection_throwsNullPointerException_again() {
        // given
        Collection<String> nullColl = null;
        // when / then
        assertThrows(NullPointerException.class, () -> ArrayUtilities.toArray(String.class, nullColl), "Null collection must cause NPE");
    }

    @Test
    void toArray_withIncompatibleElement_throwsArrayStoreException() {
        // given
        Collection<String> source = List.of("not an integer");
        // when / then
        assertThrows(ArrayStoreException.class, () -> ArrayUtilities.toArray(Integer.class, source), "Storing a String into an Integer[] must throw ArrayStoreException");
    }

    @Test
    void toArray_withVoidComponentClass_throwsIllegalArgumentException() {
        // given
        Collection<String> source = List.of("dummy");
        // when / then
        assertThrows(IllegalArgumentException.class, () -> ArrayUtilities.toArray(void.class, source), "void.class is illegal for array component type");
    }

    @Test
    void toArray_withConcurrentModificationCollection_throwsConcurrentModificationException() {
        // given
        Collection<String> source = new ConcurrentModificationCollection<>();
        source.add("one");
        source.add("two");
        // when / then
        assertThrows(ConcurrentModificationException.class, () -> ArrayUtilities.toArray(String.class, source), "Iterator that throws CME should propagate the exception");
    }
}