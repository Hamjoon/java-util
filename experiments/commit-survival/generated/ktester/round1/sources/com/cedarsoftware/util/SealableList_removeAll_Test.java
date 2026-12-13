package com.cedarsoftware.util;

import java.util.function.Supplier;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;

@ExtendWith(MockitoExtension.class)
class SealableList_removeAll_Test {

    private SealableList<Integer> list;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    /**
     * A List implementation whose {@code removeAll} always throws {@link UnsupportedOperationException}.
     */
    private static class NoRemoveAllList<E> extends AbstractList<E> {

        private final List<E> delegate;

        NoRemoveAllList(List<E> delegate) {
            this.delegate = delegate;
        }

        @Override
        public E get(int index) {
            return delegate.get(index);
        }

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean add(E e) {
            return delegate.add(e);
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            throw new UnsupportedOperationException("removeAll not supported by backing list");
        }
    }

    /**
     * An object whose {@code equals} method always throws a {@link RuntimeException}.
     */
    private static class BadEquals {

        @Override
        public boolean equals(Object obj) {
            throw new RuntimeException("Bad equals invoked");
        }

        @Override
        public int hashCode() {
            return 0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the list starts un‑sealed and with a known content
        sealedState = false;
        list = new SealableList<>(new ArrayList<>(), sealedSupplier);
        list.add(10);
        list.add(20);
        list.add(30);
        // NOTE: The second creation of an empty SealableList that previously existed here
        // has been removed. It overwrote the list that contained the test data,
        // causing all tests to operate on an empty list.
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and guarantee a clean state for the next test
        list = null;
    }

    /**
     * Creates a new {@link SealableList} backed by an {@link ArrayList} containing the given elements.
     */
    private SealableList<String> createList(String... elements) {
        return new SealableList<>(new ArrayList<>(Arrays.asList(elements)), sealedSupplier);
    }

    /**
     * Returns a {@link SealableList} that delegates to a custom list whose {@code removeAll}
     *  always throws {@link UnsupportedOperationException}.
     */
    private SealableList<String> createListWithUnsupportedRemoveAll(String... elements) {
        List<String> backing = new NoRemoveAllList<>(new ArrayList<>(Arrays.asList(elements)));
        return new SealableList<>(backing, sealedSupplier);
    }

    private static Stream<Arguments> provideNormalRemoveAllCases() {
        return Stream.of(// remove existing elements (duplicates in the list are all removed)
        Arguments.of("removeAll existing elements", Arrays.asList("a", "b", "c", "a"), Arrays.asList("a", "c"), true, Collections.singletonList("b")), // collection with no matching elements
        Arguments.of("removeAll non‑existent elements", Arrays.asList("a", "b", "c"), Arrays.asList("x", "y"), false, Arrays.asList("a", "b", "c")), // empty collection – nothing removed
        Arguments.of("removeAll empty collection", Arrays.asList("a", "b", "c"), Collections.emptyList(), false, Arrays.asList("a", "b", "c")), // empty underlying list – nothing removed, false returned
        Arguments.of("removeAll on empty list", Collections.emptyList(), Arrays.asList("a"), false, Collections.emptyList()), // collection with null – remove null entries
        Arguments.of("removeAll null element", Arrays.asList("a", null, "b", null), Collections.singletonList(null), true, Arrays.asList("a", "b")), // collection with null and a non‑null element
        Arguments.of("removeAll null and non‑null", Arrays.asList("a", null, "b", null), Arrays.asList(null, "a"), true, Collections.singletonList("b")), // duplicate values in the collection – should behave idempotently
        Arguments.of("removeAll duplicate collection entries", Arrays.asList("a", "b", "c"), Arrays.asList("a", "a", "b"), true, Collections.singletonList("c")), // collection of different type – no matches
        Arguments.of("removeAll different element type", Arrays.asList("1", "2"), Arrays.asList(1, 2), false, Arrays.asList("1", "2")), // collection is the same instance as the list – clears the list
        Arguments.of("removeAll collection is the list itself", Arrays.asList("x", "y"), null, true, Collections.emptyList()), // larger collection than the list – only matching elements are removed
        Arguments.of("removeAll larger collection", Collections.singletonList("a"), Arrays.asList("a", "b", "c", "d"), true, Collections.emptyList()), // Set as the collection – works with any Collection implementation
        Arguments.of("removeAll with Set argument", Arrays.asList("a", "b", "c"), new HashSet<>(Arrays.asList("b", "c")), true, Collections.singletonList("a")));
    }

    @Test
    void testRemoveAllRemovesExistingElements() {
        // given
        Collection<Integer> toRemove = Arrays.asList(20, 30);
        // when
        boolean changed = list.removeAll(toRemove);
        // then
        assertTrue(changed, "removeAll should report a change when elements are removed");
        assertEquals(1, list.size(), "Only one element should remain");
        assertFalse(list.contains(20), "20 should have been removed");
        assertFalse(list.contains(30), "30 should have been removed");
        assertTrue(list.contains(10), "10 should still be present");
    }

    @Test
    void testRemoveAllWithNoMatchingElements() {
        // given
        Collection<Integer> toRemove = Arrays.asList(40, 50);
        // when
        boolean changed = list.removeAll(toRemove);
        // then
        assertFalse(changed, "removeAll should report no change when nothing matches");
        assertEquals(3, list.size(), "List size should be unchanged");
        assertTrue(list.containsAll(Arrays.asList(10, 20, 30)), "Original elements must remain");
    }

    @Test
    void testRemoveAllWithMixedElements() {
        // given
        // 20 exists, 40/50 do not
        Collection<Integer> toRemove = Arrays.asList(20, 40, 50);
        // when
        boolean changed = list.removeAll(toRemove);
        // then
        assertTrue(changed, "removeAll should report a change when at least one element is removed");
        assertEquals(2, list.size(), "One element should have been removed");
        assertFalse(list.contains(20), "20 should have been removed");
        assertTrue(list.containsAll(Arrays.asList(10, 30)), "Remaining elements should be unchanged");
    }
}
