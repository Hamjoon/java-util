package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.AbstractCollection;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CollectionUtilities_hasContent_Test {

    /**
     * A collection that is always reported as *not* empty, regardless of its actual contents.
     */
    private static class AlwaysNotEmptyCollection<E> extends AbstractCollection<E> {

        @Override
        public Iterator<E> iterator() {
            return Collections.emptyIterator();
        }

        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            // Deliberately lie about emptiness.
            return false;
        }
    }

    /**
     * A collection that contains elements but overrides isEmpty() to claim it is empty.
     */
    private static class AlwaysEmptyCollection<E> extends AbstractCollection<E> {

        private final Collection<E> delegate;

        AlwaysEmptyCollection(Collection<E> delegate) {
            this.delegate = delegate;
        }

        @Override
        public Iterator<E> iterator() {
            return delegate.iterator();
        }

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean isEmpty() {
            // Force empty semantics even when underlying data exists.
            return true;
        }
    }

    /**
     * A collection whose isEmpty() throws UnsupportedOperationException.
     */
    private static class ThrowingCollection<E> extends AbstractCollection<E> {

        @Override
        public Iterator<E> iterator() {
            return Collections.emptyIterator();
        }

        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            throw new UnsupportedOperationException("isEmpty not supported");
        }
    }

    /**
     * A collection whose isEmpty() throws IllegalStateException.
     */
    private static class IllegalStateThrowingCollection<E> extends AbstractCollection<E> {

        @Override
        public Iterator<E> iterator() {
            return Collections.emptyIterator();
        }

        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            throw new IllegalStateException("Illegal state while checking emptiness");
        }
    }

    /**
     * A collection whose isEmpty() throws a generic RuntimeException.
     */
    private static class RuntimeExceptionThrowingCollection<E> extends AbstractCollection<E> {

        @Override
        public Iterator<E> iterator() {
            return Collections.emptyIterator();
        }

        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            throw new RuntimeException("Unexpected runtime exception");
        }
    }

    private static Stream<Arguments> emptyCollectionsProvider() {
        return Stream.of(// mutable empty list
        Arguments.of(new ArrayList<>()), // immutable empty set
        Arguments.of(Collections.emptySet()));
    }

    private static Stream<Arguments> nonEmptyCollectionsProvider() {
        return Stream.of(// List with several elements
        Arguments.of(Arrays.asList(1, 2, 3)), // Set with elements
        Arguments.of(new LinkedHashSet<>(Arrays.asList("a", "b"))));
    }

    private static Stream<Arguments> customCollectionProvider() {
        // AlwaysNotEmptyCollection reports !isEmpty() even though it stores nothing.
        // AlwaysEmptyCollection overrides isEmpty() to true even though it stores elements.
        return Stream.of(Arguments.of(new AlwaysNotEmptyCollection<>(), true), Arguments.of(new AlwaysEmptyCollection<>(Arrays.asList(1, 2, 3)), false));
    }

    private static Stream<Arguments> exceptionThrowingCollectionsProvider() {
        return Stream.of(Arguments.of(new ThrowingCollection<>(), UnsupportedOperationException.class), Arguments.of(new IllegalStateThrowingCollection<>(), IllegalStateException.class), Arguments.of(new RuntimeExceptionThrowingCollection<>(), RuntimeException.class));
    }

    @Test
    void hasContent_returnsFalse_whenCollectionIsNull() {
        Collection<?> nullCollection = null;
        assertFalse(CollectionUtilities.hasContent(nullCollection), "hasContent should return false for a null collection");
    }

    @Test
    void hasContent_returnsFalse_whenCollectionIsEmpty() {
        Collection<String> emptyList = Collections.emptyList();
        assertFalse(CollectionUtilities.hasContent(emptyList), "hasContent should return false for an empty collection");
    }

    @Test
    void hasContent_returnsTrue_whenCollectionHasOneElement() {
        Collection<Integer> list = new ArrayList<>();
        list.add(42);
        assertTrue(CollectionUtilities.hasContent(list), "hasContent should return true for a collection containing a single element");
    }

    @Test
    void hasContent_returnsTrue_whenCollectionHasMultipleElements() {
        Collection<String> set = new LinkedHashSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");
        assertTrue(CollectionUtilities.hasContent(set), "hasContent should return true for a collection containing multiple elements");
    }

    @Test
    void hasContent_isConsistentAcrossDifferentCollectionImplementations() {
        // ArrayList
        Collection<Integer> arrayList = new ArrayList<>();
        arrayList.add(1);
        assertTrue(CollectionUtilities.hasContent(arrayList));
        // LinkedHashSet
        Collection<Integer> linkedHashSet = new LinkedHashSet<>();
        linkedHashSet.add(2);
        assertTrue(CollectionUtilities.hasContent(linkedHashSet));
        // Unmodifiable collection (still non‑empty)
        Collection<Integer> unmodifiable = Collections.unmodifiableCollection(arrayList);
        assertTrue(CollectionUtilities.hasContent(unmodifiable));
    }

    @Test
    void hasContent_returnsFalse_forEmptyUnmodifiableCollection() {
        Collection<Object> emptyUnmodifiable = Collections.unmodifiableCollection(Collections.emptyList());
        assertFalse(CollectionUtilities.hasContent(emptyUnmodifiable), "hasContent should return false for an empty unmodifiable collection");
    }

    @ParameterizedTest(name = "{index}: non‑empty collection {0}")
    @MethodSource("nonEmptyCollectionsProvider")
    void hasContent_returnsTrue_whenCollectionHasContent(Collection<?> col) {
        assertTrue(CollectionUtilities.hasContent(col), "hasContent should return true for a collection containing elements");
    }

    @Test
    void hasContent_returnsTrue_whenCollectionContainsOnlyNull() {
        Collection<?> singletonNull = Collections.singletonList(null);
        assertTrue(CollectionUtilities.hasContent(singletonNull), "A collection that holds a single null value is not empty, so hasContent must return true.");
    }

    @ParameterizedTest(name = "{index}: custom collection {0}")
    @MethodSource("customCollectionProvider")
    void hasContent_respectsCustomIsEmptySemantics(Collection<?> col, boolean expected) {
        assertEquals(expected, CollectionUtilities.hasContent(col), "hasContent should follow the overridden isEmpty() contract.");
    }

    @ParameterizedTest(name = "{index}: exception throwing collection {0}")
    @MethodSource("exceptionThrowingCollectionsProvider")
    void hasContent_propagatesExceptionFromIsEmpty(Collection<?> col, Class<? extends Throwable> exceptionClass) {
        assertThrows(exceptionClass, () -> CollectionUtilities.hasContent(col), "hasContent must propagate exceptions thrown by isEmpty().");
    }
}
