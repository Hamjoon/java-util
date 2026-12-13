package com.cedarsoftware.util;

import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Stream;
// import java.util.concurrent.ConcurrentModificationException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SealableNavigableSet_containsAll_Test {

    private SealableNavigableSet<Integer> set;
    private SealableNavigableSet<Integer> intSet;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    /**
     * A collection whose iterator's {@code next()} immediately throws
     * {@link IllegalStateException}. Used to verify exception propagation.
     */
    private static class ThrowingCollection<E> extends AbstractCollection<E> {

        @Override
        public Iterator<E> iterator() {
            return new Iterator<E>() {
                @Override
                public boolean hasNext() {
                    return true;
                }

                @Override
                public E next() {
                    throw new IllegalStateException("Iterator forced failure");
                }

                @Override
                public void remove() {
                    throw new UnsupportedOperationException();
                }
            };
        }

        @Override
        public int size() {
            return 1;
        }
    }

    /**
     * A collection that modifies its backing list on the first call to {@code next()},
     * causing the underlying {@link ArrayList} iterator to detect a concurrent
     * modification on the subsequent call.
     */
    private static class ModifyingCollection<E> extends AbstractCollection<E> {

        private final List<E> backing;

        ModifyingCollection(Collection<E> initial) {
            this.backing = new ArrayList<>(initial);
        }

        @Override
        public Iterator<E> iterator() {
            final Iterator<E> it = backing.iterator();
            return new Iterator<E>() {
                private boolean first = true;

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public E next() {
                    if (first) {
                        first = false;
                        // Modify the list after the iterator has been created.
                        // The cast is safe because the test only uses Integer.
                        @SuppressWarnings("unchecked")
                        E value = (E) Integer.valueOf(99);
                        backing.add(value);
                    }
                    // will throw CME on next call after modification
                    return it.next();
                }

                @Override
                public void remove() {
                    it.remove();
                }
            };
        }

        @Override
        public int size() {
            return backing.size();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Set used for generic tests (String, empty‑set cases, etc.)
        set = new SealableNavigableSet<>(sealedSupplier);
        set.add(null);
        set.add(10);
        set.add(20);
        set.add(30);

        // Integer set used by the majority of the tests.
        intSet = new SealableNavigableSet<>(sealedSupplier);
        intSet.add(null);
        intSet.add(10);
        intSet.add(20);
        intSet.add(30);
    }

    @AfterEach
    void teardownAfterEach() {
        set = null;
        intSet = null;
    }

    // ---------- containsAll - basic behavior (String set) ----------
    private static Stream<Arguments> basicStringProvider() {
        return Stream.of(
                Arguments.of(Collections.emptyList(), true,
                        "An empty collection should be considered contained by any set."),
                Arguments.of(Arrays.asList("apple", "banana"), true,
                        "All elements are present."),
                Arguments.of(Arrays.asList("apple", "cherry"), false,
                        "One element is missing."),
                Arguments.of(Arrays.asList("apple", "apple", "banana"), true,
                        "Duplicates do not affect the result.")
        );
    }

    // ---------- containsAll - edge cases with empty underlying set ----------
    private static Stream<Arguments> emptyUnderlyingProvider() {
        return Stream.of(
                Arguments.of(Collections.emptyList(), true,
                        "Both the underlying set and the collection are empty."),
                Arguments.of(Arrays.asList("any"), false,
                        "Underlying set empty while collection has an element.")
        );
    }

    @Test
    void testContainsAllWhenAllElementsPresent() {
        Collection<Integer> query = Arrays.asList(10, 20, 30);
        assertTrue(intSet.containsAll(query), "Set should contain all queried elements");
    }

    @Test
    void testContainsAllWhenMissingElements() {
        // 99 is not in the set
        Collection<Integer> query = Arrays.asList(10, 99);
        assertFalse(intSet.containsAll(query), "Set should not contain all queried elements");
    }

    @Test
    void testContainsAllWithEmptyCollection() {
        Collection<Integer> empty = Collections.emptyList();
        // By contract, any collection contains all elements of an empty collection.
        assertTrue(set.containsAll(empty), "Set should contain all elements of an empty collection");
    }

    @Test
    void testContainsAllWithNullCollectionThrowsNPE() {
        assertThrows(NullPointerException.class,
                () -> intSet.containsAll(null),
                "containsAll(null) should throw NullPointerException");
    }

    @Test
    void testContainsAllWhenSealedStateTrue() {
        // Switch the sealed flag – containsAll must still work because it is a read‑only operation.
        sealedState = true;
        Collection<Integer> query = Arrays.asList(null, 20);
        assertTrue(set.containsAll(query), "containsAll should succeed even when the set is sealed");
    }

    @Test
    void testContainsAllWithMixedTypes() {
        // The underlying set stores Integer (and null). Passing a collection with a different type should return false.
        Collection<Object> mixed = Arrays.asList(10, "string");
        assertFalse(set.containsAll(mixed), "Set should not claim to contain elements of an incompatible type");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("basicStringProvider")
    void testContainsAllBasicBehaviorStringSet(Collection<String> col, boolean expected, String description) {
        // Create a dedicated String set for this group.
        SealableNavigableSet<String> stringSet = new SealableNavigableSet<>(sealedSupplier);
        stringSet.add("apple");
        stringSet.add("banana");
        assertEquals(expected, stringSet.containsAll(col), description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("emptyUnderlyingProvider")
    void testContainsAllEmptyUnderlyingSet(Collection<String> col, boolean expected, String description) {
        // Underlying set is deliberately left empty.
        SealableNavigableSet<String> emptySet = new SealableNavigableSet<>(sealedSupplier);
        assertEquals(expected, emptySet.containsAll(col), description);
    }

    // ---------- containsAll - null handling ----------
    @Test
    void testContainsAllNullCollectionPropagatesNPE() {
        assertThrows(NullPointerException.class,
                () -> intSet.containsAll(null),
                "Passing a null collection should throw NullPointerException");
    }

    @Test
    void testContainsAllCollectionWithNullElementPropagatesNPE() {
        // Use a set that does NOT contain null (TreeSet semantics) to trigger NPE on contains(null).
        SealableNavigableSet<Integer> noNullSet = new SealableNavigableSet<>(sealedSupplier);
        noNullSet.add(1);
        noNullSet.add(2);
        Collection<Integer> col = Collections.singletonList(null);
        assertThrows(NullPointerException.class,
                () -> noNullSet.containsAll(col),
                "A collection containing null should cause NullPointerException when the underlying set disallows null");
    }

    // ---------- containsAll - self reference ----------
    @Test
    void testContainsAllSelfReference() {
        // The set should contain all of its own elements.
        assertTrue(intSet.containsAll(intSet), "Passing the set itself should return true");
    }

    // ---------- containsAll - type mismatch ----------
    @Test
    void testContainsAllTypeMismatchThrowsClassCastException() {
        // intSet holds Integer; collection holds String.
        Collection<String> wrongType = Collections.singletonList("string");
        assertThrows(ClassCastException.class,
                () -> intSet.containsAll(wrongType),
                "Mismatched element type should result in ClassCastException");
    }

    // ---------- containsAll - collection iterator throws exception ----------
    @Test
    void testContainsAllIteratorThrowsIllegalStateException() {
        Collection<Object> badCollection = new ThrowingCollection<>();
        assertThrows(IllegalStateException.class,
                () -> intSet.containsAll(badCollection),
                "Exception from iterator should propagate");
    }

    // ---------- containsAll - concurrent modification during iteration ----------
    @Test
    void testContainsAllConcurrentModificationException() {
        Collection<Integer> modifyingCollection = new ModifyingCollection<>(Arrays.asList(1, 2));
        assertThrows(ConcurrentModificationException.class,
                () -> intSet.containsAll(modifyingCollection),
                "Concurrent modification of the collection during iteration should throw CME");
    }
}