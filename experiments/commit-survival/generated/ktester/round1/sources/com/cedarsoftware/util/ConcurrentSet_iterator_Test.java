package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_iterator_Test {

    /**
     * Set used for numeric tests
     */
    private ConcurrentSet<Integer> intSet;

    /**
     * Set used for tests that involve {@code null} values
     */
    private ConcurrentSet<String> stringSet;

    @BeforeEach
    void setupBeforeEach() {
        intSet = new ConcurrentSet<>();
        stringSet = new ConcurrentSet<>();
        intSet = new ConcurrentSet<>();
        stringSet = new ConcurrentSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure each test starts with a clean set.
        intSet.clear();
        stringSet.clear();
        intSet.clear();
        stringSet.clear();
    }

    /**
     * Verify that the iterator traverses all elements that were added.
     * The order of a {@link Set} is not guaranteed, so we check the
     * collection of returned values rather than a specific sequence.
     */
    @Test
    void iteratorShouldReturnAllAddedElements() {
        List<Integer> expected = Arrays.asList(1, 2, 3, 4, 5);
        intSet.addAll(expected);
        Set<Integer> seen = new HashSet<>();
        for (Integer i : intSet) {
            assertNotNull(i, "Iterator should never return a null reference for this test");
            seen.add(i);
        }
        assertEquals(new HashSet<>(expected), seen, "Iterator must return exactly the elements that were added");
    }

    /**
     * The {@code remove()} method of the iterator must delete the last
     * element returned by {@code next()} from the underlying set.
     */
    @Test
    void iteratorRemoveShouldDeleteElementFromSet() {
        intSet.addAll(Arrays.asList(10, 20, 30));
        Iterator<Integer> it = intSet.iterator();
        assertTrue(it.hasNext(), "Iterator should have a first element");
        Integer first = it.next();
        // remove the element we just obtained
        it.remove();
        // The removed element must no longer be present
        assertFalse(intSet.contains(first), "Element removed via iterator must not be present in the set");
        // The size must have decreased by one
        assertEquals(2, intSet.size(), "Set size should reflect the removal performed by the iterator");
    }

    /**
     * {@code ConcurrentSet} supports {@code null} values via an internal sentinel.
     * The iterator must correctly unwrap that sentinel and return {@code null}
     * to the caller.
     */
    @Test
    void iteratorShouldReturnNullWhenSetContainsNull() {
        stringSet.addAll(Arrays.asList("a", null, "b"));
        List<String> collected = new ArrayList<>();
        for (String s : stringSet) {
            // may be null
            collected.add(s);
        }
        assertTrue(collected.contains(null), "Iterator must return a null element when the set contains null");
        assertTrue(collected.containsAll(Arrays.asList("a", "b")), "Iterator must return all non‑null elements as well");
        assertEquals(3, collected.size(), "Iterator must return exactly three elements");
    }

    /**
     * Ensure that calling {@code hasNext()} repeatedly does not advance the iterator
     * and that {@code next()} throws {@link NoSuchElementException} after the
     * iterator is exhausted.
     */
    @Test
    void iteratorHasNextAndNoSuchElementBehaviour() {
        intSet.addAll(Arrays.asList(42));
        Iterator<Integer> it = intSet.iterator();
        // Multiple hasNext() calls before next()
        assertTrue(it.hasNext());
        assertTrue(it.hasNext());
        Integer value = it.next();
        assertEquals(42, value);
        // After the single element is consumed, hasNext must be false
        assertFalse(it.hasNext());
        // next() now must throw NoSuchElementException
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on an exhausted iterator should throw NoSuchElementException");
    }

    /**
     * Empty Set Iteration – the iterator must report no elements and throw
     * {@link NoSuchElementException} when {@code next()} is invoked.
     */
    @Test
    void iteratorOnEmptySet_ShouldBehaveAccordingToContract() {
        Iterator<Integer> it = intSet.iterator();
        // hasNext must be false immediately
        assertFalse(it.hasNext(), "Empty set iterator should report hasNext() == false");
        // calling next() must throw NoSuchElementException
        assertThrows(NoSuchElementException.class, it::next, "Empty set iterator must throw NoSuchElementException on next()");
    }

    /**
     * Iterator Remove IllegalState – calling {@code remove()} before any
     * {@code next()} must raise {@link IllegalStateException}.
     */
    @Test
    void iteratorRemoveBeforeNext_ShouldThrowIllegalStateException() {
        intSet.addAll(Arrays.asList(1, 2, 3));
        Iterator<Integer> it = intSet.iterator();
        // Direct remove without a preceding next()
        assertThrows(IllegalStateException.class, it::remove, "Calling remove() before next() must throw IllegalStateException");
    }

    /**
     * Iterator Remove IllegalState After Removal – a second call to {@code remove()}
     * without an intervening {@code next()} must also raise {@link IllegalStateException}.
     */
    @Test
    void iteratorRemoveTwiceWithoutNext_ShouldThrowIllegalStateException() {
        stringSet.addAll(Arrays.asList("x", "y"));
        Iterator<String> it = stringSet.iterator();
        // Move to first element and remove it – this is legal
        assertTrue(it.hasNext());
        it.next();
        it.remove();
        // Second remove without another next() should fail
        assertThrows(IllegalStateException.class, it::remove, "Calling remove() twice in a row must throw IllegalStateException");
    }

    /**
     * Iterator Weak Consistency – the iterator must tolerate concurrent modifications
     * (no {@link ConcurrentModificationException}) and reflect the new element after
     * iteration finishes.
     */
    @Test
    void iteratorWeakConsistencyOnConcurrentAdd_ShouldNotThrow() {
        stringSet.add("initial");
        Iterator<String> it = stringSet.iterator();
        // While iterating, add a new element
        assertTrue(it.hasNext());
        // should be "initial"
        String first = it.next();
        assertEquals("initial", first);
        // Concurrent modification (allowed for ConcurrentSet)
        stringSet.add("new");
        // Continue iteration – the iterator may or may not see the new element,
        // but it must not throw an exception.
        while (it.hasNext()) {
            // consume any remaining elements
            it.next();
        }
        // After iteration, both elements must be present
        assertTrue(stringSet.containsAll(Arrays.asList("initial", "new")), "Set must contain both original and newly added elements after iteration");
        assertEquals(2, stringSet.size(), "Set size should be 2 after concurrent addition");
    }

    /**
     * Iterator Type Safety – verify that {@code next()} returns objects of the
     * generic type {@code T}. The private {@code unwrap} method should cast the
     * underlying {@code Object} to {@code T}.
     */
    @Test
    void iteratorShouldReturnElementsOfGenericType() {
        intSet.addAll(Arrays.asList(10, 20));
        Iterator<Integer> it = intSet.iterator();
        while (it.hasNext()) {
            Integer value = it.next();
            assertNotNull(value, "Iterator must not return null for stored integers");
            assertTrue(value instanceof Integer, "Returned value must be an instance of the generic type Integer");
        }
    }

    /**
     * Iterator Unwrap Type Mismatch – insert an element of the wrong type directly
     * into the backing {@code Set<Object>} via reflection. The iterator's
     * {@code next()} should attempt to cast it to the generic type and therefore
     * throw {@link ClassCastException}.
     */
    @Test
    void iteratorUnwrapTypeMismatch_ShouldThrowClassCastException() throws Exception {
        // Create a ConcurrentSet<Integer> but inject a String into its private backing set.
        ConcurrentSet<Integer> mismatchedSet = new ConcurrentSet<>();
        // Access the private field 'set' (type Set<Object>)
        Field setField = ConcurrentSet.class.getDeclaredField("set");
        setField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Object> backingSet = (Set<Object>) setField.get(mismatchedSet);
        // Insert a String directly – this bypasses the generic safety of add()
        backingSet.add("not-an-integer");
        Iterator<Integer> it = mismatchedSet.iterator();
        // The first call to next() should attempt to unwrap the String as Integer
        assertThrows(ClassCastException.class, it::next, "Iterator unwrap should throw ClassCastException when underlying element type mismatches generic type");
    }
}
