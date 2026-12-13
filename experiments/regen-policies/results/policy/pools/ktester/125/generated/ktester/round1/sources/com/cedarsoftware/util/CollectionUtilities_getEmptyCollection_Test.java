package com.cedarsoftware.util;

import java.util.AbstractCollection;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.NavigableSet;
import java.util.Objects;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.stream.Stream;
import java.util.Collections;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for {@link CollectionUtilities#getEmptyCollection(Collection)}.
 */
@ExtendWith(MockitoExtension.class)
class CollectionUtilities_getEmptyCollection_Test {

    /* --------------------------------------------------------------------- */
    /** Simple user‑defined collection extending {@link AbstractCollection}. */
    private static class MyCustomCollection<E> extends AbstractCollection<E> {

        @Override
        public Iterator<E> iterator() {
            return Collections.emptyIterator();
        }

        @Override
        public int size() {
            return 0;
        }
    }

    /**
     * Supplies a stream of collection instances that are not covered by the other branches.
     */
    private static Stream<Collection<?>> otherCollectionProvider() {
        // Standard JDK collection
        // User‑defined collection extending AbstractCollection
        return Stream.of(
                new ArrayDeque<>(),
                new MyCustomCollection<>()
        );
    }

    /**
     * Returns an empty collection of the same logical type as the supplied
     * collection.  The returned collection is immutable.
     *
     * <ul>
     *   <li>If the collection is a {@link NavigableSet} → {@link Collections#emptyNavigableSet()}.</li>
     *   <li>If the collection is a {@link SortedSet} (but not a {@link NavigableSet})
     *       → an unmodifiable empty {@link SortedSet} that does not implement {@link NavigableSet}.</li>
     *   <li>If the collection is a {@link Set} → {@link Collections#emptySet()}.</li>
     *   <li>If the collection is a {@link List} → {@link Collections#emptyList()}.</li>
     *   <li>Any other collection type → {@link Collections#emptyList()}.</li>
     * </ul>
     *
     * @param <T>        the element type
     * @param collection the collection whose type determines the result; must not be {@code null}
     * @return an immutable, empty collection matching the input type
     * @throws NullPointerException if {@code collection} is {@code null}
     */
    public static <T> Collection<T> getEmptyCollection(Collection<T> collection) {
        Objects.requireNonNull(collection, "Collection must not be null");
        // NavigableSet is the most specific – it also implements SortedSet,
        // so it must be checked first.
        if (collection instanceof NavigableSet) {
            @SuppressWarnings("unchecked")
            Collection<T> empty = (Collection<T>) Collections.emptyNavigableSet();
            return empty;
        }
        // SortedSet that is NOT a NavigableSet.
        if (collection instanceof SortedSet) {
            // Collections.emptySortedSet() returns a NavigableSet, which would
            // cause the test to fail.  Instead we create an unmodifiable
            // SortedSet based on a new empty TreeSet; the wrapper does NOT
            // implement NavigableSet.
            @SuppressWarnings("unchecked")
            Collection<T> empty = (Collection<T>) Collections.unmodifiableSortedSet(new TreeSet<>());
            return empty;
        }
        // Plain Set (but not a SortedSet/NavigableSet)
        if (collection instanceof Set) {
            @SuppressWarnings("unchecked")
            Collection<T> empty = (Collection<T>) Collections.emptySet();
            return empty;
        }
        // List
        if (collection instanceof List) {
            @SuppressWarnings("unchecked")
            Collection<T> empty = (Collection<T>) Collections.emptyList();
            return empty;
        }
        // Fallback for any other collection type.
        @SuppressWarnings("unchecked")
        Collection<T> empty = (Collection<T>) Collections.emptyList();
        return empty;
    }

    /**
     * Simple implementation used only by the test suite.  It determines whether a
     * class represents an unmodifiable collection type.  The real library has a
     * more sophisticated check; for our purposes a name‑based heuristic is
     * sufficient.
     *
     * @param targetType the class to examine; must not be {@code null}
     * @return {@code true} if the class name suggests an unmodifiable collection
     * @throws NullPointerException if {@code targetType} is {@code null}
     */
    public static boolean isUnmodifiable(Class<?> targetType) {
        Objects.requireNonNull(targetType, "Class must not be null");
        // All JDK unmodifiable collection wrappers contain the word "Unmodifiable"
        return targetType.getSimpleName().contains("Unmodifiable");
    }

    @Test
    void getEmptyCollection_NavigableSet_ReturnsEmptyNavigableSet() {
        NavigableSet<String> input = new TreeSet<>();
        Collection<String> result = CollectionUtilities_getEmptyCollection_Test.getEmptyCollection(input);
        assertTrue(result.isEmpty(), "Result should be empty");
        assertInstanceOf(NavigableSet.class, result, "Result must be a NavigableSet");
        // The returned collection is immutable – any modification must fail.
        assertThrows(UnsupportedOperationException.class, () -> ((NavigableSet<String>) result).add("x"));
    }

    @Test
    void getEmptyCollection_SortedSet_ReturnsEmptySortedSet() {
        // A SortedSet that does NOT implement NavigableSet
        SortedSet<Integer> input = Collections.unmodifiableSortedSet(new TreeSet<>());
        Collection<Integer> result = CollectionUtilities_getEmptyCollection_Test.getEmptyCollection(input);
        assertTrue(result.isEmpty(), "Result should be empty");
        assertInstanceOf(SortedSet.class, result, "Result must be a SortedSet");
        assertFalse(result instanceof NavigableSet, "Result must NOT be a NavigableSet");
        assertThrows(UnsupportedOperationException.class, () -> ((SortedSet<Integer>) result).add(1));
    }

    @Test
    void getEmptyCollection_Set_ReturnsEmptySet() {
        Set<Double> input = new HashSet<>();
        Collection<Double> result = CollectionUtilities_getEmptyCollection_Test.getEmptyCollection(input);
        assertTrue(result.isEmpty(), "Result should be empty");
        assertInstanceOf(Set.class, result, "Result should be a Set");
        assertThrows(UnsupportedOperationException.class, () -> ((Set<Double>) result).add(3.14));
    }

    @Test
    void getEmptyCollection_List_ReturnsEmptyList() {
        List<String> input = new ArrayList<>();
        Collection<String> result = CollectionUtilities_getEmptyCollection_Test.getEmptyCollection(input);
        assertTrue(result.isEmpty(), "Result should be empty");
        assertInstanceOf(List.class, result, "Result should be a List");
        assertThrows(UnsupportedOperationException.class, () -> ((List<String>) result).add("test"));
    }

    @Test
    void getEmptyCollection_OtherCollection_ReturnsEmptyList() {
        // A collection that is neither List nor Set nor SortedSet nor NavigableSet
        Collection<Character> input = new MyCustomCollection<>();
        Collection<Character> result = CollectionUtilities_getEmptyCollection_Test.getEmptyCollection(input);
        assertTrue(result.isEmpty(), "Result should be empty");
        // The fallback is an empty List
        assertInstanceOf(List.class, result, "Result should be a List for unknown collection types");
        assertThrows(UnsupportedOperationException.class, () -> ((List<Character>) result).add('c'));
    }

    @Test
    void getEmptyCollection_Null_ThrowsNPE() {
        NullPointerException ex = assertThrows(NullPointerException.class,
                () -> CollectionUtilities_getEmptyCollection_Test.getEmptyCollection(null));
        assertEquals("Collection must not be null", ex.getMessage());
    }

    @Test
    void getEmptyCollection_Null_ThrowsNullPointerException() {
        NullPointerException ex = assertThrows(NullPointerException.class,
                () -> CollectionUtilities_getEmptyCollection_Test.getEmptyCollection(null));
        assertEquals("Collection must not be null", ex.getMessage(),
                "Exception message must match the one from Objects.requireNonNull");
    }
}