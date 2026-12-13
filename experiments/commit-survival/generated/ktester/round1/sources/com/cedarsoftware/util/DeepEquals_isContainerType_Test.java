import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
// import java.util.ConcurrentHashMap;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.Collection;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DeepEquals_isContainerType_Test {

    class MyList extends ArrayList<String> {
    }

    class MyMap extends HashMap<String, Integer> {
    }

    /**
     * Simple subclass of {@link ArrayList}.
     */
//     class MyList extends ArrayList<String> {
    }

    /**
     * Simple subclass of {@link HashMap}.
     */
//     class MyMap extends HashMap<String, Integer> {
    }

    /**
     * Simple subclass of {@link ArrayList} used for the parameterized test.
     */
    private static class MyArrayList<E> extends ArrayList<E> {
    }

    /**
     * Simple subclass of {@link HashMap} used for the parameterized test.
     */
    private static class MyHashMap<K, V> extends HashMap<K, V> {
    }

    /**
     * Implements only {@link Iterable}; does NOT implement {@link Collection}.
     */
    private static class MyIterable implements Iterable<Object> {

        @Override
        public Iterator<Object> iterator() {
            return Collections.emptyIterator();
        }
    }

    /**
     * An object that implements {@link Collection}. The test only cares about the
     * {@code instanceof} relationship, so we keep the implementation minimal.
     */
    private static class DualContainer implements Collection<Object> {

        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public boolean contains(Object o) {
            return false;
        }

        @Override
        public Iterator<Object> iterator() {
            return Collections.emptyIterator();
        }

        @Override
        public Object[] toArray() {
            return new Object[0];
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return a;
        }

        @Override
        public boolean add(Object e) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean remove(Object o) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean addAll(Collection<? extends Object> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void clear() {
            /* no‑op */
        }
    }

//     class MyList extends ArrayList<String> {
    }

//     class MyMap extends HashMap<String, Integer> {
    }

    /**
     * Provides a stream of arguments: the object to test and the expected result.
     */
    private static Stream<Arguments> containerTypeProvider() {
        return Stream.of(Arguments.of(new ArrayDeque<>(), true, "ArrayDeque implements Deque/Collection"), Arguments.of(new TreeMap<>(), true, "TreeMap implements SortedMap/Map"), Arguments.of(new TreeSet<>(), true, "TreeSet implements NavigableSet/Set → Collection"), Arguments.of(new int[3], false, "Primitive int[] array should not be a container"), Arguments.of(new Object[3], false, "Object[] array should not be a container"), Arguments.of(new MyArrayList<>(), true, "Custom subclass of ArrayList should be a container"), Arguments.of(new MyHashMap<>(), true, "Custom subclass of HashMap should be a container"), Arguments.of(new MyIterable(), false, "Iterable‑only class should not be a container"), Arguments.of(Collections.emptyList(), true, "Collections.emptyList() is a List → Collection"), Arguments.of(new DualContainer(), true, "Object implementing Collection should be true"));
    }

//     @Test
//     @DisplayName("Collection implementations are recognised as container types")
//     void testCollectionsAreContainerTypes() {
//         assertTrue(DeepEquals.isContainerType(new ArrayList<>()), "ArrayList should be recognised as a container type");
//         assertTrue(DeepEquals.isContainerType(new LinkedList<>()), "LinkedList should be recognised as a container type");
//         assertTrue(DeepEquals.isContainerType(new HashSet<>()), "HashSet (a Set) should be recognised as a container type");
//     }

//     @Test
//     @DisplayName("Map implementations are recognised as container types")
//     void testMapsAreContainerTypes() {
//         assertTrue(DeepEquals.isContainerType(new HashMap<>()), "HashMap should be recognised as a container type");
//         assertTrue(DeepEquals.isContainerType(new ConcurrentHashMap<>()), "ConcurrentHashMap should be recognised as a container type");
//     }

//     @Test
//     @DisplayName("Non‑container objects are not recognised as container types")
//     void testNonContainersReturnFalse() {
//         assertFalse(DeepEquals.isContainerType("a string"), "String should not be recognised as a container type");
//         assertFalse(DeepEquals.isContainerType(123), "Integer should not be recognised as a container type");
//         assertFalse(DeepEquals.isContainerType(new Object()), "Plain Object should not be recognised as a container type");
//         assertFalse(DeepEquals.isContainerType(null), "null should not be recognised as a container type");
//     }

//     @Test
//     @DisplayName("Custom class implementing Collection is recognised")
//     void testCustomCollectionImplementation() {
//         class MyList extends ArrayList<String> {
//         }
//         MyList myList = new MyList();
//         assertTrue(DeepEquals.isContainerType(myList), "Custom class extending a Collection should be recognised as a container type");
//     }

//     @Test
//     @DisplayName("Custom class implementing Map is recognised")
//     void testCustomMapImplementation() {
//         class MyMap extends HashMap<String, Integer> {
//         }
//         MyMap myMap = new MyMap();
//         assertTrue(DeepEquals.isContainerType(myMap), "Custom class extending a Map should be recognised as a container type");
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("containerTypeProvider")
//     @DisplayName("Parameterized tests for various container and non‑container objects")
//     void testIsContainerTypeParameterized(Object candidate, boolean expected, String description) {
//         assertEquals(expected, DeepEquals.isContainerType(candidate), description);
//     }
}