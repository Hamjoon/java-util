package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.ParameterizedTest;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_iterator_Test {

    /**
     * The instance under test.
     */
    private ConcurrentSet<Integer> set;

    /**
     * IteratorRemove – verifies removal of a specific element and contract violation
     * when remove() is called before next().
     */
    @Nested
    class IteratorRemoveTests {

        @Test
        void removeSpecificElement_X_ShouldUpdateSetCorrectly() {
            ConcurrentSet<String> cs = new ConcurrentSet<>();
            cs.addAll(List.of("X", "Y", "Z"));
            Iterator<String> it = cs.iterator();
            // advance to "X"
            assertTrue(it.hasNext());
            String first = it.next();
            assertEquals("X", first);
            it.remove();
            assertFalse(cs.contains("X"), "Set must not contain the removed element");
            assertEquals(2, cs.size(), "Set size must be decremented after removal");
        }

        @Test
        void removeBeforeNext_ShouldThrowIllegalStateException() {
            Iterator<Integer> it = set.iterator();
            assertThrows(IllegalStateException.class, it::remove,
                    "Calling remove() before next() must throw IllegalStateException");
        }
    }

    /**
     * Populate a fresh set before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        set = new ConcurrentSet<>();
        // Use a deterministic collection so the test does not depend on ordering.
        set.addAll(List.of(1, 2, 3, 4, 5));
    }

    /**
     * Release references after each test.
     */
    @AfterEach
    void teardownAfterEach() {
        set = null;
    }

    private static Stream<Arguments> provideNonEmptySetData() {
        return Stream.of(
                arguments(new ArrayList<>(List.of("A", "B", "C"))),
                arguments(new ArrayList<>(List.of(1, 2, 3))));
    }

    /**
     * Verify that the iterator traverses all elements that were added to the set.
     * The order is not guaranteed (the underlying {@code ConcurrentHashMap} does not
     * preserve insertion order), so we compare the collected elements as a {@code List}
     * after sorting.
     */
    @Test
    void iteratorShouldTraverseAllElements() {
        // given – set already populated in {@code setupBeforeEach}
        Iterator<Integer> it = set.iterator();
        // when – collect elements
        List<Integer> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }
        // then – the collected elements must match the original ones (order‑independent)
        List<Integer> expected = List.of(1, 2, 3, 4, 5);
        collected.sort(Integer::compareTo);
        assertEquals(expected, collected, "Iterator should return all elements that were added");
    }

    /**
     * Verify that {@code Iterator.remove()} removes the current element from the
     * underlying {@code ConcurrentSet}. After removal the set size must be reduced
     * and the element must no longer be present.
     */
    @Test
    void iteratorRemoveShouldDeleteCurrentElement() {
        // given
        Iterator<Integer> it = set.iterator();
        assertTrue(it.hasNext(), "Iterator must have at least one element");
        // when – advance to the first element and remove it
        Integer first = it.next();
        it.remove();
        // then – the set no longer contains the removed element
        assertFalse(set.contains(first), "Set should not contain the element removed via iterator");
        assertEquals(4, set.size(), "Set size should be decremented after removal");
    }

    /**
     * Verify that the iterator works correctly when the set is empty.
     * The iterator should report {@code hasNext()} as {@code false} and
     * calling {@code next()} must throw {@code java.util.NoSuchElementException}.
     */
    @Test
    void iteratorOnEmptySet() {
        // given
        set.clear();
        Iterator<Integer> it = set.iterator();
        // when / then
        assertFalse(it.hasNext(), "Empty set iterator must report no next element");
        assertThrows(java.util.NoSuchElementException.class, it::next,
                "Calling next() on an empty iterator should throw NoSuchElementException");
    }

    /**
     * Verify that the iterator returned by {@code ConcurrentSet.iterator()} is
     * weakly consistent: modifications made to the set after the iterator is
     * created may be reflected but must not cause {@code ConcurrentModificationException}.
     * This test adds a new element after obtaining the iterator and ensures that
     * iterating does not fail.
     */
    @Test
    void iteratorShouldBeWeaklyConsistent() {
        // given
        Iterator<Integer> it = set.iterator();
        // when – modify the set after the iterator has been created
        // new element that may or may not appear during iteration
        set.add(99);
        // remove an existing element
        set.remove(1);
        // then – iterating must not throw and must return a subset of the current elements
        List<Integer> observed = new ArrayList<>();
        while (it.hasNext()) {
            observed.add(it.next());
        }
        // The observed collection must contain only elements that were present at some
        // point during iteration; we simply verify that no unexpected exception occurred
        // and that the size is within the expected bounds.
        assertTrue(observed.size() >= 4 && observed.size() <= 6,
                "Observed size should be between the original size (5) minus removals and plus new additions");
    }

    /**
     * EmptySetIterator – verifies that an iterator over an empty set reports
     * {@code hasNext()==false} and throws {@code NoSuchElementException} on {@code next()}.
     */
    @Test
    void emptySetIterator_ShouldBehaveAccordingToContract() {
        // ensure empty
        set.clear();
        Iterator<Integer> it = set.iterator();
        assertFalse(it.hasNext(), "hasNext() must be false for an empty set");
        assertThrows(java.util.NoSuchElementException.class, it::next,
                "next() on an empty iterator must throw NoSuchElementException");
    }

    /**
     * Parameterized test for NonEmptySetIterator covering both String and Integer variants.
     *
     * The iterator must return each element exactly once and finally report hasNext()==false.
     */
    @ParameterizedTest(name = "{index} => elements={0}")
    @MethodSource("provideNonEmptySetData")
    <T> void nonEmptySetIterator_ShouldReturnAllElementsExactlyOnce(List<T> elements) {
        // create a fresh set of the appropriate generic type
        @SuppressWarnings("unchecked")
        ConcurrentSet<T> cs = new ConcurrentSet<>();
        cs.addAll(elements);
        Iterator<T> it = cs.iterator();
        List<T> observed = new ArrayList<>();
        while (it.hasNext()) {
            observed.add(it.next());
        }
        // order is not guaranteed – compare as collections after sorting when possible
        if (elements.stream().allMatch(e -> e instanceof Comparable)) {
            observed.sort(null);
            elements.sort(null);
        }
        assertEquals(elements.size(), observed.size(),
                "Iterator must return exactly the same number of elements as added");
        assertTrue(observed.containsAll(elements),
                "All originally added elements must be present in the iteration result");
        assertFalse(it.hasNext(), "After full traversal hasNext() must be false");
    }

    /**
     * IteratorNextException – after the iterator is exhausted, further calls to next()
     * must throw NoSuchElementException.
     */
    @Test
    void nextAfterExhaustion_ShouldThrowNoSuchElementException() {
        Iterator<Integer> it = set.iterator();
        while (it.hasNext()) {
            // exhaust
            it.next();
        }
        assertFalse(it.hasNext(), "Iterator should report no next element after exhaustion");
        assertThrows(java.util.NoSuchElementException.class, it::next,
                "Calling next() after exhaustion must throw NoSuchElementException");
    }

    /**
     * NullElementIteration – a set containing {@code null} together with regular values
     * must return {@code null} as a legitimate element during iteration.
     */
    @Test
    void nullElementIteration_ShouldIncludeNullInResult() {
        ConcurrentSet<Object> cs = new ConcurrentSet<>();
        cs.addAll(Arrays.asList(null, "alpha", "beta"));
        Iterator<Object> it = cs.iterator();
        List<Object> observed = new ArrayList<>();
        while (it.hasNext()) {
            observed.add(it.next());
        }
        assertEquals(3, observed.size(), "Iterator must return three elements");
        assertTrue(observed.contains(null), "Iteration result must contain null");
        assertTrue(observed.containsAll(List.of("alpha", "beta")),
                "Iteration result must contain all non‑null elements");
    }

    /**
     * HasNextIdempotent – multiple consecutive calls to hasNext() must not advance the iterator.
     */
    @Test
    void hasNextIdempotent_MultipleCallsShouldReturnSameValue() {
        Iterator<Integer> it = set.iterator();
        // first call
        boolean first = it.hasNext();
        // second call without calling next()
        boolean second = it.hasNext();
        assertEquals(first, second, "Repeated hasNext() calls must return the same boolean value");
        assertTrue(first, "Initial hasNext() should be true for a non‑empty set");
        // after a next(), hasNext() may change; we only verify idempotence before next()
    }

    /**
     * ConcurrentModificationDuringIteration – verify that modifying the set after
     * obtaining an iterator does not throw {@code ConcurrentModificationException}.
     */
    @Test
    void concurrentModificationDuringIteration_ShouldNotThrowCME() {
        Iterator<Integer> it = set.iterator();
        // modify after iterator creation
        set.add(42);
        set.remove(2);
        // iterate – no CME should be thrown
        List<Integer> observed = new ArrayList<>();
        while (it.hasNext()) {
            observed.add(it.next());
        }
        // The new element may or may not appear; we only assert that iteration completed safely.
        assertTrue(observed.size() >= 4 && observed.size() <= 6,
                "Iteration should complete without CME and size should be within expected bounds");
    }

    /**
     * IteratorRemoveAfterExternalRemoval – if an element returned by next() is removed
     * directly from the set before iterator.remove() is called, the iterator must throw
     * IllegalStateException.
     */
    @Test
    void iteratorRemoveAfterExternalRemoval_ShouldThrowIllegalStateException() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.addAll(List.of("first", "second"));
        Iterator<String> it = cs.iterator();
        // retrieve "first"
        String element = it.next();
        // external removal
        cs.remove(element);
        assertThrows(IllegalStateException.class, it::remove,
                "Calling iterator.remove() after the element has been removed externally must throw IllegalStateException");
    }

    /**
     * IteratorRemoveMultiple – remove two elements via iterator.remove() and verify the
     * remaining element stays in the set.
     */
    @Test
    void iteratorRemoveMultiple_ShouldRemoveEachReturnedElement() {
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.addAll(List.of("first", "second", "third"));
        Iterator<String> it = cs.iterator();
        // remove first element
        assertTrue(it.hasNext());
        String first = it.next();
        it.remove();
        // remove second element
        assertTrue(it.hasNext());
        String second = it.next();
        it.remove();
        // after two removals, only one element should remain
        assertEquals(1, cs.size(), "Set size should be 1 after removing two elements");
        assertFalse(cs.contains(first), "Set must not contain the first removed element");
        assertFalse(cs.contains(second), "Set must not contain the second removed element");
        // the remaining element should be "third"
        assertTrue(cs.contains("third"), "Set must still contain the element that was not removed");
    }

    /**
     * IteratorCreationWithNullSet – using reflection we set the internal {@code set}
     * field to {@code null} and verify that calling {@code iterator()} throws
     * {@code NullPointerException}.
     */
    @Test
    void iteratorCreationWithNullInternalSet_ShouldThrowNullPointerException() throws Exception {
        // Create a fresh instance
        ConcurrentSet<Integer> cs = new ConcurrentSet<>();
        // Use reflection to null out the private 'set' field
        Field field = ConcurrentSet.class.getDeclaredField("set");
        field.setAccessible(true);
        field.set(cs, null);
        assertThrows(NullPointerException.class, cs::iterator,
                "Calling iterator() when internal set is null must throw NullPointerException");
    }
}