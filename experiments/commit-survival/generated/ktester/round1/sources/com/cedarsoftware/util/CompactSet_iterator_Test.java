package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CompactSet_iterator_Test {

    private CompactSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh CompactSet for each test.
        set = new CompactSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the set to aid garbage collection and ensure isolation.
        if (set != null) {
            set.clear();
        }
    }

    static Stream<Set<String>> nonEmptySetProvider() {
        return Stream.of(Set.of("x", "y", "z"), Set.of("one", "two", "three", "four"));
    }

    @Test
    void iteratorIteratesOverAllElements() {
        // given
        Iterator<String> it = set.iterator();
        // when & then
        assertTrue(it.hasNext(), "Iterator should have a first element");
        String first = it.next();
        assertNotNull(first, "First element should not be null");
        assertTrue(set.contains(first), "First element must be in the set");
        assertTrue(it.hasNext(), "Iterator should have a second element");
        String second = it.next();
        assertNotNull(second, "Second element should not be null");
        assertTrue(set.contains(second), "Second element must be in the set");
        assertTrue(it.hasNext(), "Iterator should have a third element");
        String third = it.next();
        assertNotNull(third, "Third element should not be null");
        assertTrue(set.contains(third), "Third element must be in the set");
        assertFalse(it.hasNext(), "Iterator should be exhausted after three elements");
    }

    @Test
    void iteratorRemoveDeletesCurrentElement() {
        // given
        Iterator<String> it = set.iterator();
        // when
        // advance to first element
        String element = it.next();
        // remove the element we just visited
        it.remove();
        // then
        assertFalse(set.contains(element), "Element should have been removed from the set");
        // The iterator should still be usable for remaining elements
        assertTrue(it.hasNext(), "Iterator should still have elements after a remove");
        // Ensure the size decreased by one
        assertEquals(2, set.size(), "Set size should be reduced after removal");
    }

    @Test
    void iteratorRemoveWithoutNextThrowsIllegalStateException() {
        // given
        Iterator<String> it = set.iterator();
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, it::remove, "Calling remove() before next() must throw IllegalStateException");
        assertEquals("remove() called on an Iterator before calling next()", ex.getMessage(), "Exception message should match the contract");
    }

    @Test
    void iteratorRemoveMultipleTimesBehavesCorrectly() {
        // given
        Iterator<String> it = set.iterator();
        // when
        String first = it.next();
        // remove first
        it.remove();
        // second element becomes the next()
        String second = it.next();
        // remove second
        it.remove();
        // then
        assertEquals(1, set.size(), "Two removals should leave exactly one element");
        assertFalse(set.contains(first), "First removed element should not be present");
        assertFalse(set.contains(second), "Second removed element should not be present");
        // The remaining element should still be iterated correctly
        assertTrue(it.hasNext(), "Iterator should still have the last element");
        String last = it.next();
        assertTrue(set.contains(last), "Last element should still be present");
        assertFalse(it.hasNext(), "Iterator should be exhausted after the last element");
    }

    /**
     * Verify that an iterator created from an empty CompactSet reports
     * {@code hasNext()} as {@code false}.
     */
    @Test
    void emptySetIteratorHasNoNext() {
        CompactSet<String> empty = new CompactSet<>();
        Iterator<String> it = empty.iterator();
        assertFalse(it.hasNext(), "Iterator over an empty set must report hasNext() == false");
    }

    /**
     * Parameterized test that checks normal iteration over a non‑empty set
     * where the order of elements is not significant.
     */
    @ParameterizedTest
    @MethodSource("nonEmptySetProvider")
    void normalIterationOverNonEmptySet(Set<String> initialElements) {
        CompactSet<String> localSet = new CompactSet<>();
        initialElements.forEach(localSet::add);
        Iterator<String> it = localSet.iterator();
        Set<String> collected = new HashSet<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }
        assertEquals(initialElements, collected, "Collected elements must match the originally added elements (order not significant)");
    }

    /**
     * After calling {@code remove()} once, a second call to {@code remove()}
     * without an intervening {@code next()} must throw {@code IllegalStateException}.
     */
    @Test
    void removeAfterRemoveWithoutNextThrowsIllegalStateException() {
        Iterator<String> it = set.iterator();
        // First successful removal
        it.next();
        it.remove();
        // Second removal without next()
        IllegalStateException ex = assertThrows(IllegalStateException.class, it::remove, "Second remove() without next() must throw IllegalStateException");
        assertEquals("remove() called on an Iterator before calling next()", ex.getMessage(), "Exception message should be consistent");
    }

    /**
     * Verify snapshot behavior: elements added after iterator creation are
     * not visible to the iterator.
     */
    @Test
    void iteratorSnapshotIgnoresLaterAdditions() {
        set.add("a");
        set.add("b");
        // snapshot contains a and b
        Iterator<String> it = set.iterator();
        // Add a new element after iterator creation
        set.add("c");
        Set<String> seen = new HashSet<>();
        while (it.hasNext()) {
            seen.add(it.next());
        }
        assertTrue(seen.containsAll(Set.of("a", "b")), "Snapshot must contain original elements");
        assertFalse(seen.contains("c"), "Iterator must not see elements added after its creation");
    }

    /**
     * Verify that external removals after iterator creation do not affect
     * the iterator's view (no ConcurrentModificationException is expected).
     */
    @Test
    void iteratorSnapshotIgnoresExternalRemovals() {
        set.add("x");
        set.add("y");
        set.add("z");
        // snapshot of x,y,z
        Iterator<String> it = set.iterator();
        // Consume first element
        String first = it.next();
        assertNotNull(first);
        // Remove a different element directly from the set
        set.remove("y");
        // Continue iterating – the iterator should still return the remaining
        // elements from the original snapshot (including "y" if it was still in the copy)
        Set<String> remaining = new HashSet<>();
        while (it.hasNext()) {
            remaining.add(it.next());
        }
        // The snapshot may still contain "y" because it was taken before removal.
        // The only guarantee is that no exception is thrown and iteration completes.
        assertTrue(remaining.containsAll(Set.of("x", "y", "z")) || remaining.containsAll(Set.of("x", "z")), "Iterator should continue over snapshot elements");
    }

    /**
     * After a successful {@code remove()}, the iterator should correctly
     * return the element that follows the removed one.
     */
    @Test
    void iteratorStateResetAfterRemove() {
        set.clear();
        set.add("1");
        set.add("2");
        set.add("3");
        Iterator<String> it = set.iterator();
        // could be any of 1,2,3
        String first = it.next();
        // remove the element we just visited
        it.remove();
        // The next call must return one of the remaining elements.
        assertTrue(it.hasNext(), "Iterator should still have elements after removal");
        String next = it.next();
        assertNotEquals(first, next, "Next element must be different from the removed one");
        assertTrue(set.contains(next), "Returned element must still be present in the set");
    }

    /**
     * Calling {@code next()} on an iterator of an empty set must throw
     * {@code NoSuchElementException}.
     */
    @Test
    void nextOnEmptySetThrowsNoSuchElementException() {
        CompactSet<String> empty = new CompactSet<>();
        Iterator<String> it = empty.iterator();
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on an empty iterator must throw NoSuchElementException");
    }

    /**
     * After the iterator is exhausted, a further call to {@code next()}
     * must throw {@code NoSuchElementException}.
     */
    @Test
    void nextAfterExhaustedThrowsNoSuchElementException() {
        // Use a set with a single element to simplify the scenario
        CompactSet<String> single = new CompactSet<>();
        single.add("only");
        Iterator<String> it = single.iterator();
        assertTrue(it.hasNext(), "Iterator should have the single element");
        // consume the only element
        it.next();
        assertFalse(it.hasNext(), "Iterator should now be exhausted");
        assertThrows(NoSuchElementException.class, it::next, "Calling next() after exhaustion must throw NoSuchElementException");
    }
}
