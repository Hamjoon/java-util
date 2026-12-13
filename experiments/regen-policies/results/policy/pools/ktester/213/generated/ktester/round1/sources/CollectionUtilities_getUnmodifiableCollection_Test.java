package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CollectionUtilities_getUnmodifiableCollection_Test {

    /**
     * Supplies empty collections together with the expected wrapper class.
     */
    private static Stream<Arguments> emptyCollectionProvider() {
        return Stream.of(Arguments.of("NavigableSet (TreeSet)", new TreeSet<Integer>(), Collections.unmodifiableNavigableSet(new TreeSet<Integer>()).getClass()), Arguments.of("Set (HashSet)", new HashSet<String>(), Collections.unmodifiableSet(new HashSet<String>()).getClass()), Arguments.of("List (ArrayList)", new ArrayList<String>(), Collections.unmodifiableList(new ArrayList<String>()).getClass()), Arguments.of("Generic Collection (PriorityQueue)", new PriorityQueue<Integer>(), Collections.unmodifiableCollection(new PriorityQueue<Integer>()).getClass()));
    }

    @Test
    void getUnmodifiableCollection_nullCollection_throwsNPE() {
        NullPointerException ex = assertThrows(NullPointerException.class, () -> CollectionUtilities.getUnmodifiableCollection(null));
        assertEquals("Collection must not be null", ex.getMessage());
    }

    @Test
    void getUnmodifiableCollection_navigableSet_returnsUnmodifiableNavigableSet() {
        NavigableSet<String> original = new TreeSet<>(Arrays.asList("a", "b", "c"));
        Collection<String> result = CollectionUtilities.getUnmodifiableCollection(original);
        // The most specific wrapper must be a NavigableSet
        assertTrue(result instanceof NavigableSet, "Result should be a NavigableSet");
        assertNotSame(original, result, "Result must be a new wrapper instance");
        assertEquals(original, result, "Elements must be preserved");
        // Mutating operations must fail
        NavigableSet<String> unmod = (NavigableSet<String>) result;
        assertThrows(UnsupportedOperationException.class, () -> unmod.add("d"));
    }

    @Test
    void getUnmodifiableCollection_sortedSet_returnsUnmodifiableSortedSet() {
        // A SortedSet that does NOT implement NavigableSet – the unmodifiable view
        // returned by Collections.unmodifiableSortedSet satisfies this.
        SortedSet<Integer> mutable = new TreeSet<>(Arrays.asList(1, 2, 3));
        SortedSet<Integer> original = Collections.unmodifiableSortedSet(mutable);
        Collection<Integer> result = CollectionUtilities.getUnmodifiableCollection(original);
        // Must be a SortedSet but not a NavigableSet
        assertTrue(result instanceof SortedSet, "Result should be a SortedSet");
        assertFalse(result instanceof NavigableSet, "Result must NOT be a NavigableSet");
        assertNotSame(original, result, "Result must be a new wrapper");
        assertEquals(original, result, "Elements must be preserved");
        SortedSet<Integer> unmod = (SortedSet<Integer>) result;
        assertThrows(UnsupportedOperationException.class, () -> unmod.add(4));
    }

    @Test
    void getUnmodifiableCollection_set_returnsUnmodifiableSet() {
        Set<Long> original = new HashSet<>(Arrays.asList(10L, 20L, 30L));
        Collection<Long> result = CollectionUtilities.getUnmodifiableCollection(original);
        assertTrue(result instanceof Set, "Result should be a Set");
        assertFalse(result instanceof List, "Result must not be a List");
        assertNotSame(original, result);
        assertEquals(original, result);
        Set<Long> unmod = (Set<Long>) result;
        assertThrows(UnsupportedOperationException.class, () -> unmod.remove(10L));
    }

    @Test
    void getUnmodifiableCollection_list_returnsUnmodifiableList() {
        List<String> original = new ArrayList<>(Arrays.asList("x", "y"));
        Collection<String> result = CollectionUtilities.getUnmodifiableCollection(original);
        assertTrue(result instanceof List, "Result should be a List");
        assertNotSame(original, result);
        assertEquals(original, result);
        List<String> unmod = (List<String>) result;
        assertThrows(UnsupportedOperationException.class, () -> unmod.add("z"));
    }

    @Test
    void getUnmodifiableCollection_genericCollection_returnsUnmodifiableCollection() {
        Collection<Integer> original = new PriorityQueue<>(Arrays.asList(5, 1, 3));
        Collection<Integer> result = CollectionUtilities.getUnmodifiableCollection(original);
        // Must be the generic unmodifiable collection wrapper
        assertFalse(result instanceof List, "Result must not be a List");
        assertFalse(result instanceof Set, "Result must not be a Set");
        assertFalse(result instanceof SortedSet, "Result must not be a SortedSet");
        assertFalse(result instanceof NavigableSet, "Result must not be a NavigableSet");
        assertNotSame(original, result);
        assertEquals(original, result);
        assertThrows(UnsupportedOperationException.class, () -> result.add(10));
    }

    /* --------------------------------------------------------------
     *  7️⃣ Empty collections – parameterised for each branch
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] Empty {0}")
    @MethodSource("emptyCollectionProvider")
    void getUnmodifiableCollection_emptyCollections_returnCorrectWrapper(String description, Collection<?> original, Class<?> expectedWrapperClass) {
        Collection<?> result = CollectionUtilities.getUnmodifiableCollection(original);
        // Verify the wrapper type
        assertTrue(expectedWrapperClass.isInstance(result), () -> "Expected wrapper of type " + expectedWrapperClass.getSimpleName());
        // The wrapper must be a different instance (Collections.unmodifiableXxx always creates a new view)
        assertNotSame(original, result, "Wrapper should not be the same instance as the original");
        // And it must be empty
        assertTrue(result.isEmpty(), "Resulting collection should be empty");
        // Mutating operation must fail
        assertThrows(UnsupportedOperationException.class, () -> result.add(null));
    }
}
