package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CollectionUtilities_getSynchronizedCollection_Test {

    /* -------------------------------------------------
     *  Helper class for parameterized test data
     * ------------------------------------------------- */
    private static class ArgumentsHolder {

        final Collection<?> original;

        final Class<?> expectedInterface;

        final String wrapperSuffix;

        final String typeName;

        ArgumentsHolder(Collection<?> original, String typeName, String wrapperSuffix) {
            this.original = original;
            this.typeName = typeName;
            this.wrapperSuffix = wrapperSuffix;
            // Determine the most specific interface we expect the wrapper to still implement
            if (original instanceof NavigableSet) {
                this.expectedInterface = NavigableSet.class;
            } else if (original instanceof SortedSet) {
                this.expectedInterface = SortedSet.class;
            } else if (original instanceof Set) {
                this.expectedInterface = Set.class;
            } else if (original instanceof List) {
                this.expectedInterface = List.class;
            } else {
                this.expectedInterface = Collection.class;
            }
        }

        @Override
        public String toString() {
            return typeName;
        }
    }

    /* -------------------------------------------------
     *  Specific collection type handling – parameterized
     * ------------------------------------------------- */
    private static Stream<ArgumentsHolder> collectionProvider() {
        return Stream.of(new ArgumentsHolder(// NavigableSet (TreeSet implements it)
        new TreeSet<>(List.of("a", "b")), "NavigableSet", "SynchronizedNavigableSet"), new ArgumentsHolder(// SortedSet (TreeSet also implements it)
        new TreeSet<>(List.of(1, 2, 3)), "SortedSet", "SynchronizedSortedSet"), new ArgumentsHolder(// plain Set
        new HashSet<>(Set.of(1.1, 2.2)), "Set", "SynchronizedSet"), new ArgumentsHolder(// List
        new ArrayList<>(List.of("x", "y")), "List", "SynchronizedList"), new ArgumentsHolder(// generic Collection (no more specific interface)
        new ArrayDeque<>(List.of(10L, 20L)), "Collection", "SynchronizedCollection"));
    }

    @Test
    void getSynchronizedCollection_NullArgument_ThrowsNPE() {
        NullPointerException ex = assertThrows(NullPointerException.class, () -> CollectionUtilities.getSynchronizedCollection(null));
        assertEquals("Collection must not be null", ex.getMessage(), "Exception message should match Objects.requireNonNull message");
    }

    @Test
    void getSynchronizedCollection_NavigableSet_ReturnsSynchronizedNavigableSet() {
        NavigableSet<String> original = new TreeSet<>(List.of("a", "b"));
        Collection<String> result = CollectionUtilities.getSynchronizedCollection(original);
        assertNotNull(result);
        assertTrue(result instanceof NavigableSet, "Result should still implement NavigableSet");
        assertTrue(result.getClass().getName().contains("SynchronizedNavigableSet"), "Result should be a synchronized wrapper");
    }

    @Test
    void getSynchronizedCollection_SortedSet_ReturnsSynchronizedSortedSet() {
        SortedSet<Integer> original = new TreeSet<>(List.of(1, 2, 3));
        Collection<Integer> result = CollectionUtilities.getSynchronizedCollection(original);
        assertNotNull(result);
        assertTrue(result instanceof SortedSet, "Result should still implement SortedSet");
        assertTrue(result.getClass().getName().contains("SynchronizedSortedSet"), "Result should be a synchronized wrapper");
    }

    @Test
    void getSynchronizedCollection_Set_ReturnsSynchronizedSet() {
        Set<Double> original = new HashSet<>(Set.of(1.1, 2.2));
        Collection<Double> result = CollectionUtilities.getSynchronizedCollection(original);
        assertNotNull(result);
        assertTrue(result instanceof Set, "Result should still implement Set");
        assertTrue(result.getClass().getName().contains("SynchronizedSet"), "Result should be a synchronized wrapper");
    }

    @Test
    void getSynchronizedCollection_List_ReturnsSynchronizedList() {
        List<String> original = new ArrayList<>(List.of("x", "y"));
        Collection<String> result = CollectionUtilities.getSynchronizedCollection(original);
        assertNotNull(result);
        assertTrue(result instanceof List, "Result should still implement List");
        assertTrue(result.getClass().getName().contains("SynchronizedList"), "Result should be a synchronized wrapper");
    }

    @Test
    void getSynchronizedCollection_GenericCollection_ReturnsSynchronizedCollection() {
        // ArrayDeque implements Collection but not List/Set/NavigableSet/SortedSet
        Collection<Long> original = new ArrayDeque<>(List.of(10L, 20L));
        Collection<Long> result = CollectionUtilities.getSynchronizedCollection(original);
        assertNotNull(result);
        // The wrapper does not implement any more specific interface, only Collection
        assertTrue(result instanceof Collection, "Result should be a Collection");
        assertTrue(result.getClass().getName().contains("SynchronizedCollection"), "Result should be a synchronized wrapper");
    }

    @ParameterizedTest(name = "getSynchronizedCollection_{index}_{0.typeName}")
    @MethodSource("collectionProvider")
    void getSynchronizedCollection_SpecificTypes_ReturnsCorrectWrapper(ArgumentsHolder holder) {
        Collection<?> original = holder.original;
        Collection<?> result = CollectionUtilities.getSynchronizedCollection(original);
        // General sanity checks
        assertNotNull(result, "Result must not be null");
        assertTrue(holder.expectedInterface.isInstance(result), () -> "Result should still implement " + holder.expectedInterface.getSimpleName());
        // Verify that the concrete wrapper class name contains the expected suffix.
        // The JDK creates package‑private inner classes whose names contain the suffix,
        // e.g. java.util.Collections$SynchronizedNavigableSet
        assertTrue(result.getClass().getName().contains(holder.wrapperSuffix), () -> "Result class name should contain '" + holder.wrapperSuffix + "'");
        // Behavioural check: modifications on the wrapper affect the original collection.
        // For a List we add an element; for a Set we add a distinct element; for generic
        // collections we also add an element.
        if (result instanceof List) {
            ((List<Object>) result).add("new");
            assertTrue(((List<?>) original).contains("new"));
        } else if (result instanceof Set) {
            ((Set<Object>) result).add("new");
            assertTrue(((Set<?>) original).contains("new"));
        } else {
            // For generic collections (e.g., ArrayDeque) we just add and verify.
            ((Collection<Object>) result).add("new");
            assertTrue(original.contains("new"));
        }
    }
}
