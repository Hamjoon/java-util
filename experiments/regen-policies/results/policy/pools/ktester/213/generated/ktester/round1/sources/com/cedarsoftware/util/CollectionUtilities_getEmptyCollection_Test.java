package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CollectionUtilities_getEmptyCollection_Test {

    private static Stream<Arguments> navigableSetProvider() {
        return Stream.of(// java.util.TreeSet implements NavigableSet
        Arguments.of(new TreeSet<String>()), // java.util.concurrent.ConcurrentSkipListSet
        Arguments.of(new ConcurrentSkipListSet<String>()));
    }

    private static Stream<Arguments> setProvider() {
        return Stream.of(// plain HashSet
        Arguments.of(new HashSet<Double>()), // LinkedHashSet (preserves order)
        Arguments.of(new LinkedHashSet<Double>()));
    }

    private static Stream<Arguments> listProvider() {
        return Stream.of(// mutable List
        Arguments.of(new ArrayList<String>()), // immutable singleton list
        Arguments.of(Collections.singletonList("a")));
    }

    private static Stream<Arguments> otherCollectionProvider() {
        return Stream.of(// Deque, not List/Set/SortedSet/NavigableSet
        Arguments.of(new ArrayDeque<>()), // Queue, not any of the specific types
        Arguments.of(new PriorityQueue<>()));
    }

    @Test
    void getEmptyCollection_nullArgument_throwsNPE() {
        NullPointerException ex = assertThrows(NullPointerException.class, () -> CollectionUtilities.getEmptyCollection(null));
        assertEquals("Collection must not be null", ex.getMessage());
    }

    @Test
    void getEmptyCollection_navigableSet_returnsEmptyNavigableSet() {
        // Populate the input to prove that the result is a *different* empty collection
        NavigableSet<String> input = new TreeSet<>();
        input.add("dummy");
        Collection<String> result = CollectionUtilities.getEmptyCollection(input);
        // Verify type and identity
        assertTrue(result instanceof NavigableSet, "Result should be a NavigableSet");
        assertEquals(0, result.size(), "Result must be empty");
        assertSame(Collections.emptyNavigableSet(), result, "Result should be the standard emptyNavigableSet instance");
        // Verify immutability
        assertThrows(UnsupportedOperationException.class, () -> ((NavigableSet<String>) result).add("x"));
    }

    @Test
    void getEmptyCollection_sortedSet_returnsEmptySortedSet() {
        SortedSet<Integer> input = new TreeSet<>();
        input.add(1);
        Collection<Integer> result = CollectionUtilities.getEmptyCollection(input);
        assertTrue(result instanceof SortedSet, "Result should be a SortedSet");
        assertEquals(0, result.size(), "Resulting collection must be empty");
        assertSame(Collections.emptySortedSet(), result, "Result should be the standard emptySortedSet instance");
    }

    @Test
    void getEmptyCollection_set_returnsEmptySet() {
        // ensure input is non‑empty
        Set<Double> input = new HashSet<>();
        input.add(3.14);
        Collection<Double> result = CollectionUtilities.getEmptyCollection(input);
        assertTrue(result instanceof Set, "Result should be a Set");
        assertEquals(0, result.size(), "Result must be empty");
        assertSame(Collections.emptySet(), result, "Result should be the standard emptySet instance");
        // Immutability check
        assertThrows(UnsupportedOperationException.class, () -> ((Set<Double>) result).add(2.71));
    }

    @Test
    void getEmptyCollection_list_returnsEmptyList() {
        // The input may already contain elements – they must be ignored
        List<String> input = new ArrayList<>();
        input.add("foo");
        Collection<String> result = CollectionUtilities.getEmptyCollection(input);
        assertTrue(result instanceof List, "Result should be a List");
        assertEquals(0, result.size(), "Result must be empty");
        assertSame(Collections.emptyList(), result, "Result should be the standard emptyList instance");
        // Immutability check
        assertThrows(UnsupportedOperationException.class, () -> ((List<String>) result).add("bar"));
    }

    @Test
    void getEmptyCollection_otherCollection_returnsEmptyList() {
        // Using a custom collection type that is not List, Set, SortedSet or NavigableSet.
        // LinkedList implements List, so use a different type
        Collection<Character> input = new LinkedList<>();
        Collection<Character> custom = new AbstractCollection<>() {

            @Override
            public Iterator<Character> iterator() {
                return Collections.emptyIterator();
            }

            @Override
            public int size() {
                return 5;
            }
        };
        Collection<Character> result = CollectionUtilities.getEmptyCollection(custom);
        // The implementation falls back to emptyList()
        assertTrue(result instanceof List, "Fallback result should be a List");
        assertEquals(0, result.size(), "Fallback empty collection must be empty");
        assertSame(Collections.emptyList(), result, "Fallback should be the standard emptyList instance");
    }

    /* --------------------------------------------------------------------- *
     *  SortedSet handling (non‑Navigable)                                  *
     * --------------------------------------------------------------------- */
    @Test
    void getEmptyCollection_sortedSetOnly_returnsEmptySortedSet() {
        // Create a mock SortedSet that does NOT also implement NavigableSet
        @SuppressWarnings("unchecked")
        SortedSet<Integer> mockSortedSet = mock(SortedSet.class);
        // No stubbing needed – the method under test only checks the type
        Collection<Integer> result = CollectionUtilities.getEmptyCollection(mockSortedSet);
        assertTrue(result instanceof SortedSet, "Result should be a SortedSet");
        assertEquals(0, result.size(), "Result must be empty");
        assertSame(Collections.emptySortedSet(), result, "Result should be the standard emptySortedSet instance");
        // Immutability check
        assertThrows(UnsupportedOperationException.class, () -> ((SortedSet<Integer>) result).add(1));
    }
}
