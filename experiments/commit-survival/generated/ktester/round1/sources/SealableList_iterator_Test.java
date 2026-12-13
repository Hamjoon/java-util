package com.cedarsoftware.util;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.Supplier;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class SealableList_iterator_Test {

    /**
     * The list under test.
     */
    private SealableList<Integer> list;

    /**
     * Mutable flag that backs the sealed‑state supplier.
     */
    private volatile boolean sealedState = false;

    /**
     * Supplier used by {@link SealableList} to query the current sealed state.
     */
    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a fresh, un‑sealed list for each test.
        sealedState = false;
        list = new SealableList<>(new ArrayList<>(), sealedSupplier);
        list.add(10);
        list.add(20);
        list.add(30);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern symmetrical.
        list = null;
    }

    static Stream<org.junit.jupiter.params.provider.Arguments> basicIteratorProvider() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of("Empty list iterator", List.of(), List.of()), org.junit.jupiter.params.provider.Arguments.of("Non‑empty list iterator returns elements in order", List.of(5, 6, 7), List.of(5, 6, 7)));
    }

    static Stream<org.junit.jupiter.params.provider.Arguments> sealRemoveProvider() {
        return Stream.of(// not sealed at any point -> removal succeeds
        org.junit.jupiter.params.provider.Arguments.of(false, false), // sealed before iterator creation -> removal fails
        org.junit.jupiter.params.provider.Arguments.of(true, true));
    }

    /**
     * Verify that a normal iterator traverses the elements in insertion order.
     */
    @Test
    void testIteratorTraversesElementsInOrder() {
        Iterator<Integer> it = list.iterator();
        assertTrue(it.hasNext());
        assertEquals(10, it.next());
        assertTrue(it.hasNext());
        assertEquals(20, it.next());
        assertTrue(it.hasNext());
        assertEquals(30, it.next());
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next);
    }

    /**
     * When the list is not sealed, the iterator must support {@code remove()}.
     */
    @Test
    void testIteratorRemoveWhenUnsealed() {
        Iterator<Integer> it = list.iterator();
        // Advance to the second element (value 20)
        assertEquals(10, it.next());
        assertEquals(20, it.next());
        // Remove the element that was just returned (20)
        it.remove();
        // The underlying list should now reflect the removal
        assertEquals(2, list.size());
        assertFalse(list.contains(20));
        assertEquals(10, list.get(0));
        assertEquals(30, list.get(1));
    }

    /**
     * When the list is sealed, calling {@code remove()} on the iterator must fail.
     */
    @Test
    void testIteratorRemoveWhenSealedThrows() {
        Iterator<Integer> it = list.iterator();
        // Consume the first element while the list is still mutable
        assertEquals(10, it.next());
        // Seal the list *after* the iterator has been created
        sealedState = true;
        // The iterator should still be able to read the next element
        assertTrue(it.hasNext());
        assertEquals(20, it.next());
        // But any attempt to modify via remove() must be rejected
        assertThrows(UnsupportedOperationException.class, it::remove);
    }

    /**
     * The iterator must continue to return remaining elements even after the list becomes sealed.
     */
    @Test
    void testIteratorContinuesReadingAfterSeal() {
        Iterator<Integer> it = list.iterator();
        // Read the first element before sealing
        assertEquals(10, it.next());
        // Seal the list now
        sealedState = true;
        // Subsequent calls to next() should still succeed (read‑only view)
        assertTrue(it.hasNext());
        assertEquals(20, it.next());
        assertTrue(it.hasNext());
        assertEquals(30, it.next());
        // No more elements remain
        assertFalse(it.hasNext());
    }

    /**
     * A freshly created iterator on a sealed list must still be able to traverse the collection.
     */
    @Test
    void testIteratorOnAlreadySealedList() {
        // seal before iterator creation
        sealedState = true;
        Iterator<Integer> it = list.iterator();
        assertTrue(it.hasNext());
        assertEquals(10, it.next());
        assertTrue(it.hasNext());
        assertEquals(20, it.next());
        assertTrue(it.hasNext());
        assertEquals(30, it.next());
        assertFalse(it.hasNext());
        // Removal must be prohibited regardless of when the seal was applied
        assertThrows(UnsupportedOperationException.class, it::remove);
    }

    /**
     * Empty list iterator should report no elements.
     */
    @Test
    void testEmptyListIteratorHasNoElements() {
        SealableList<Integer> empty = new SealableList<>(new ArrayList<>(), sealedSupplier);
        Iterator<Integer> it = empty.iterator();
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next);
    }

    /**
     * Iterator over a list containing null values.
     */
    @Test
    void testIteratorHandlesNullElements() {
        List<Integer> backing = new ArrayList<>();
        backing.add(null);
        backing.add(1);
        backing.add(null);
        SealableList<Integer> withNulls = new SealableList<>(backing, sealedSupplier);
        Iterator<Integer> it = withNulls.iterator();
        assertTrue(it.hasNext());
        // first null
        assertNull(it.next());
        // remove first null
        it.remove();
        assertEquals(2, withNulls.size());
        assertFalse(withNulls.contains(null));
        assertTrue(it.hasNext());
        assertEquals(1, it.next());
        assertTrue(it.hasNext());
        // second null (now at index 1)
        assertNull(it.next());
        // remove second null
        it.remove();
        assertEquals(1, withNulls.size());
        assertFalse(withNulls.contains(null));
        assertEquals(1, withNulls.get(0));
    }

    /**
     * Iterator over a list with duplicate values – only the most‑recently returned element is removed.
     */
    @Test
    void testIteratorHandlesDuplicateElements() {
        List<Integer> backing = new ArrayList<>();
        Collections.addAll(backing, 5, 5, 5);
        SealableList<Integer> dupList = new SealableList<>(backing, sealedSupplier);
        Iterator<Integer> it = dupList.iterator();
        // First element
        assertEquals(5, it.next());
        // remove first 5
        it.remove();
        assertEquals(2, dupList.size());
        // Second element (originally second 5)
        assertEquals(5, it.next());
        // Do NOT remove here – we will test that later removal targets the right instance
        assertEquals(2, dupList.size());
        // Third element
        assertEquals(5, it.next());
        // remove third 5
        it.remove();
        assertEquals(1, dupList.size());
        // Remaining element should be the middle 5 (the one we didn't remove)
        assertEquals(5, dupList.get(0));
    }

    /**
     * Removing each element during iteration should leave the list empty.
     */
    @Test
    void testIteratorRemoveMultipleElementsSequentially() {
        SealableList<Integer> mutable = new SealableList<>(new ArrayList<>(List.of(1, 2, 3, 4)), sealedSupplier);
        Iterator<Integer> it = mutable.iterator();
        while (it.hasNext()) {
            it.next();
            it.remove();
        }
        assertTrue(mutable.isEmpty());
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next);
    }

    /**
     * Iterator should throw IllegalStateException when remove() is called before next().
     */
    @Test
    void testIteratorRemoveIllegalStateBeforeNext() {
        Iterator<Integer> it = list.iterator();
        assertThrows(IllegalStateException.class, it::remove);
    }

    /**
     * Iterator should throw IllegalStateException on consecutive remove() calls without an intervening next().
     */
    @Test
    void testIteratorRemoveIllegalStateConsecutiveCalls() {
        Iterator<Integer> it = list.iterator();
        assertEquals(10, it.next());
        // first remove succeeds
        it.remove();
        assertThrows(IllegalStateException.class, it::remove);
    }

    /**
     * Iterator should throw IllegalStateException when remove() is called after iterator is exhausted.
     */
    @Test
    void testIteratorRemoveIllegalStateAfterExhaustion() {
        Iterator<Integer> it = list.iterator();
        while (it.hasNext()) {
            it.next();
            it.remove();
        }
        // List is now empty, iterator exhausted
        assertThrows(IllegalStateException.class, it::remove);
    }

    /**
     * After iterator is exhausted, hasNext() must remain false on repeated calls.
     */
    @Test
    void testIteratorHasNextIdempotenceAfterExhaustion() {
        Iterator<Integer> it = list.iterator();
        while (it.hasNext()) {
            it.next();
        }
        assertFalse(it.hasNext());
        // second call – still false
        assertFalse(it.hasNext());
    }

    /**
     * next() after all elements have been consumed must throw NoSuchElementException.
     */
    @Test
    void testIteratorNextThrowsNoSuchElementExceptionAfterEnd() {
        Iterator<Integer> it = list.iterator();
        while (it.hasNext()) {
            it.next();
        }
        assertThrows(NoSuchElementException.class, it::next);
    }

    /**
     * Iterator must detect concurrent structural modifications of the underlying list.
     */
    @Test
    void testIteratorDetectsConcurrentModification() {
        List<Integer> backing = new ArrayList<>(List.of(1, 2, 3));
        SealableList<Integer> sl = new SealableList<>(backing, sealedSupplier);
        Iterator<Integer> it = sl.iterator();
        // Modify the backing list directly – this should invalidate the iterator
        backing.add(4);
        // The next call (or hasNext) must detect the change
        assertThrows(ConcurrentModificationException.class, it::next);
    }

    /**
     * Iterator remove on a SealableList that wraps an unmodifiable underlying list should fail.
     */
    @Test
    void testIteratorRemoveUnsupportedByUnderlyingUnmodifiableList() {
        List<Integer> unmodifiable = Collections.unmodifiableList(List.of(1, 2, 3));
        SealableList<Integer> sl = new SealableList<>(unmodifiable, sealedSupplier);
        Iterator<Integer> it = sl.iterator();
        assertEquals(1, it.next());
        // Even though SealableList is not sealed, the underlying list does not support remove
        assertThrows(UnsupportedOperationException.class, it::remove);
    }

    /**
     * Iterator remove on a SealableList whose underlying iterator always throws UnsupportedOperationException.
     */
    @Test
    void testIteratorRemoveUnsupportedByCustomIterator() {
        // Custom list whose iterator's remove method always throws
        List<Integer> custom = new ArrayList<>(List.of(1, 2, 3)) {

            @Override
            public Iterator<Integer> iterator() {
                Iterator<Integer> base = super.iterator();
                return new Iterator<Integer>() {

                    @Override
                    public boolean hasNext() {
                        return base.hasNext();
                    }

                    @Override
                    public Integer next() {
                        return base.next();
                    }

                    @Override
                    public void remove() {
                        throw new UnsupportedOperationException("custom");
                    }
                };
            }
        };
        SealableList<Integer> sl = new SealableList<>(custom, sealedSupplier);
        Iterator<Integer> it = sl.iterator();
        assertEquals(1, it.next());
        assertThrows(UnsupportedOperationException.class, it::remove);
    }

    /**
     * Parameterized test for iterator basic functionality (empty & non‑empty).
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("basicIteratorProvider")
    void testIteratorBasicFunctionality(String description, List<Integer> initial, List<Integer> expectedOrder) {
        SealableList<Integer> sl = new SealableList<>(new ArrayList<>(initial), sealedSupplier);
        Iterator<Integer> it = sl.iterator();
        for (Integer expected : expectedOrder) {
            assertTrue(it.hasNext(), "Expected more elements");
            assertEquals(expected, it.next());
        }
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next);
    }

    /**
     * Parameterized test for iterator remove behavior respecting seal state.
     */
    @ParameterizedTest(name = "{index}: sealed={1}")
    @MethodSource("sealRemoveProvider")
    void testIteratorRemoveRespectsSeal(boolean sealBeforeIteration, boolean expectException) {
        SealableList<Integer> sl = new SealableList<>(new ArrayList<>(List.of(1, 2, 3)), sealedSupplier);
        if (sealBeforeIteration) {
            // seal before iterator creation
            sealedState = true;
        }
        Iterator<Integer> it = sl.iterator();
        assertEquals(1, it.next());
        if (!sealBeforeIteration) {
            // seal after iterator creation to test dynamic seal handling
            sealedState = true;
        }
        if (expectException) {
            assertThrows(UnsupportedOperationException.class, it::remove);
        } else {
            it.remove();
            assertEquals(2, sl.size());
            assertFalse(sl.contains(1));
        }
    }
}
