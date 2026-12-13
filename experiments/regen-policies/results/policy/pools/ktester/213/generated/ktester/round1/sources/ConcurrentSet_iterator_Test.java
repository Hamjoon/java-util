package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_iterator_Test {

    /**
     * Instance under test – a fresh ConcurrentSet for each test method.
     */
    private ConcurrentSet<Integer> set;

    /**
     * Runs before each test method – creates a new set instance.
     */
    @BeforeEach
    void setupBeforeEach() {
        set = new ConcurrentSet<>();
    }

    /**
     * Runs after each test method – clears the set (good practice, though not strictly required).
     */
    @AfterEach
    void teardownAfterEach() {
        set.clear();
    }

    /**
     * Verifies that the {@code iterator()} method returns an iterator that:
     * <ul>
     *   <li>traverses all elements added to the set,</li>
     *   <li>unwraps the internal representation correctly,</li>
     *   <li>supports the {@code remove()} operation.</li>
     * </ul>
     */
    @Test
    void testIteratorTraversalAndRemove() {
        // GIVEN – a set with known elements
        List<Integer> elements = Arrays.asList(10, 20, 30);
        set.addAll(elements);
        assertEquals(3, set.size(), "Pre‑condition: set should contain three elements");
        // WHEN – we obtain an iterator and iterate over the set
        Iterator<Integer> it = set.iterator();
        // THEN – the iterator should report the correct number of elements
        int count = 0;
        int sum = 0;
        while (it.hasNext()) {
            Integer value = it.next();
            assertNotNull(value, "Iterator should never return null for these elements");
            sum += value;
            count++;
            // Remove the element 20 during iteration to test the remove() method
            if (value == 20) {
                it.remove();
            }
        }
        assertEquals(3, count, "Iterator should have visited three elements");
        assertEquals(60, sum, "Sum of visited elements should be 60");
        // AFTER removal, the set must no longer contain the removed element
        assertFalse(set.contains(20), "Element 20 should have been removed via iterator");
        assertEquals(2, set.size(), "Set size should reflect the removal");
    }

    /**
     * Ensures that the iterator works correctly when the set is empty.
     */
    @Test
    void testIteratorOnEmptySet() {
        assertTrue(set.isEmpty(), "Set should be empty initially");
        Iterator<Integer> it = set.iterator();
        assertFalse(it.hasNext(), "Iterator should report no next element for an empty set");
        assertThrows(java.util.NoSuchElementException.class, it::next, "Calling next() on an empty iterator should throw NoSuchElementException");
    }

    @Test
    void testIteratorNonEmptyHasNextAndTermination() {
        // GIVEN
        set.addAll(Arrays.asList(1, 2, 3));
        Iterator<Integer> it = set.iterator();
        // WHEN / THEN – hasNext() must be true initially
        assertTrue(it.hasNext(), "Iterator should have a next element after creation");
        // Consume all elements
        Set<Integer> visited = new HashSet<>();
        while (it.hasNext()) {
            visited.add(it.next());
        }
        // After consumption, hasNext() must be false and next() must throw
        assertFalse(it.hasNext(), "Iterator should report no further elements after full traversal");
        assertThrows(NoSuchElementException.class, it::next, "Calling next() after exhaustion must throw NoSuchElementException");
        // Verify that exactly the added elements were visited (order is unspecified)
        assertEquals(Set.of(1, 2, 3), visited, "Iterator must return exactly the elements that were added");
        assertEquals(3, set.size(), "Iterating must not modify the set size");
    }

    @Test
    void testIteratorNonEmptyElementsUnchangedAfterIteration() {
        // GIVEN
        List<Integer> original = Arrays.asList(42, 7, 19);
        set.addAll(original);
        Iterator<Integer> it = set.iterator();
        // WHEN – iterate without calling remove()
        List<Integer> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }
        // THEN – the set still contains the original elements and size unchanged
        assertTrue(set.containsAll(original), "All originally added elements must still be present");
        assertEquals(original.size(), set.size(), "Set size must remain unchanged after iteration");
        // The collection of iterated elements must be a permutation of the original list
        assertTrue(set.containsAll(iterated) && iterated.containsAll(set), "Iterated elements must match the set contents (order not guaranteed)");
    }

    @Test
    void testIteratorRemoveDeletesReturnedElement() {
        set.addAll(Arrays.asList(5, 6, 7));
        Iterator<Integer> it = set.iterator();
        // Advance to first element and remove it
        assertTrue(it.hasNext());
        Integer first = it.next();
        it.remove();
        assertFalse(set.contains(first), "Element removed via iterator must no longer be present");
        assertEquals(2, set.size(), "Set size must decrease by one after removal");
    }

    @Test
    void testIteratorRemoveWithoutNextThrowsIllegalStateException() {
        set.addAll(Arrays.asList(8, 9));
        Iterator<Integer> it = set.iterator();
        // Directly call remove() before any next()
        assertThrows(IllegalStateException.class, it::remove, "Calling remove() before next() must throw IllegalStateException");
    }

    @Test
    void testIteratorRemoveCalledTwiceAfterSingleNextThrowsIllegalStateException() {
        set.addAll(Arrays.asList(11, 12));
        Iterator<Integer> it = set.iterator();
        assertTrue(it.hasNext());
        // first element
        it.next();
        // first removal – OK
        it.remove();
        // Second removal without an intervening next()
        assertThrows(IllegalStateException.class, it::remove, "Calling remove() twice after a single next() must throw IllegalStateException");
    }

    @Test
    void testIteratorWeakConsistencyWhenAddingDuringIteration() {
        set.addAll(Arrays.asList(100, 200));
        Iterator<Integer> it = set.iterator();
        // Add a new element after iterator creation
        set.add(300);
        // Iterate – should not throw ConcurrentModificationException
        List<Integer> visited = new ArrayList<>();
        while (it.hasNext()) {
            visited.add(it.next());
        }
        // The newly added element may or may not be present; we only assert no exception
        assertTrue(visited.containsAll(Arrays.asList(100, 200)), "Iterator must return the elements that existed at creation time");
        assertTrue(set.contains(300), "Set must still contain the element added after iterator creation");
    }

    @Test
    void testIteratorWeakConsistencyWhenRemovingExternallyDuringIteration() {
        set.addAll(Arrays.asList(400, 500, 600));
        Iterator<Integer> it = set.iterator();
        // Remove an element directly from the set (not via iterator)
        set.remove(500);
        // Iterate – should not throw ConcurrentModificationException
        List<Integer> visited = new ArrayList<>();
        while (it.hasNext()) {
            visited.add(it.next());
        }
        // The removed element may still appear or be skipped; we only verify no exception
        assertTrue(set.containsAll(Arrays.asList(400, 600)), "Set must still contain the elements that were not removed");
        assertFalse(set.contains(500), "Element 500 must have been removed from the set");
    }

    @Test
    void testIteratorNextThrowsClassCastExceptionWhenUnderlyingTypeMismatches() throws Exception {
        // Create a raw ConcurrentSet and inject a String into its internal Set<Object>
        // raw type to bypass generics
        ConcurrentSet rawSet = new ConcurrentSet();
        Field internal = ConcurrentSet.class.getDeclaredField("set");
        internal.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Object> internalSet = (Set<Object>) internal.get(rawSet);
        // inject wrong type
        internalSet.add("I am not an Integer");
        // Cast back to the generic view for the test
        @SuppressWarnings("unchecked")
        ConcurrentSet<Integer> typedSet = (ConcurrentSet<Integer>) rawSet;
        Iterator<Integer> it = typedSet.iterator();
        // The first call to next() should attempt to unwrap a String as Integer and fail
        assertThrows(ClassCastException.class, it::next, "Iterator.next() must throw ClassCastException when the stored element type does not match the generic type");
    }
}
