package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_iterator_Test {

    /**
     * The list under test – created fresh for each test method.
     */
    private ConcurrentList<Integer> list;

    /**
     * A second instance that wraps an existing List – used to verify wrapper‑mode behaviour.
     */
    private ConcurrentList<Integer> wrappedList;

    @BeforeEach
    void setupBeforeEach() {
        // Stand‑alone mode
        list = new ConcurrentList<>();
        // Wrapper mode – the underlying list is a normal ArrayList that we control.
        List<Integer> backing = new ArrayList<>();
        wrappedList = new ConcurrentList<>(backing);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – helps the GC in long test runs.
        list = null;
        wrappedList = null;
    }

    /**
     * Verify that {@code iterator()} returns a snapshot of the list at the moment the call is made.
     * Subsequent modifications to the list must not be visible through the previously obtained iterator.
     */
    @Test
    void iteratorReturnsSnapshot_Standalone() {
        // Populate the list.
        list.add(1);
        list.add(2);
        list.add(3);
        // Obtain an iterator – this should capture the current state (1,2,3).
        Iterator<Integer> it = list.iterator();
        // Modify the list after the iterator has been created.
        list.add(4);
        list.remove(Integer.valueOf(2));
        // The iterator must still iterate over the original three elements.
        assertTrue(it.hasNext());
        assertEquals(1, it.next());
        assertTrue(it.hasNext());
        assertEquals(2, it.next());
        assertTrue(it.hasNext());
        assertEquals(3, it.next());
        assertFalse(it.hasNext(), "Iterator should be exhausted and must not see later modifications");
    }

    /**
     * Same snapshot behaviour when the {@code ConcurrentList} wraps an existing list.
     */
    @Test
    void iteratorReturnsSnapshot_WrapperMode() {
        // Use a String‑typed wrapper to avoid generic mismatch.
        List<String> backing = new ArrayList<>();
        ConcurrentList<String> stringWrapped = new ConcurrentList<>(backing);
        // Populate the backing list directly – the wrapper should see the same elements.
        stringWrapped.add("a");
        stringWrapped.add("b");
        stringWrapped.add("c");
        Iterator<String> it = stringWrapped.iterator();
        // Change the underlying list after the iterator is obtained.
        stringWrapped.add("d");
        stringWrapped.remove("b");
        // The iterator must still yield the original three elements.
        assertTrue(it.hasNext());
        assertEquals("a", it.next());
        assertTrue(it.hasNext());
        assertEquals("b", it.next());
        assertTrue(it.hasNext());
        assertEquals("c", it.next());
        assertFalse(it.hasNext());
    }

    /**
     * An iterator obtained from an empty {@code ConcurrentList} should behave like a normal empty iterator.
     */
    @Test
    void iteratorOnEmptyList() {
        Iterator<Integer> it = list.iterator();
        assertFalse(it.hasNext(), "Iterator on an empty list must have no next element");
    }

    /**
     * The iterator returned by {@code ConcurrentList} must be safe against concurrent modifications
     * performed after the iterator has been created. It should not throw {@link
     * java.util.ConcurrentModificationException}.
     */
    @Test
    void iteratorIsSafeAgainstConcurrentModification() {
        // Fill the list.
        for (int i = 0; i < 5; i++) {
            list.add(i);
        }
        Iterator<Integer> it = list.iterator();
        // Simulate concurrent modification while iterating.
        list.add(99);
        list.remove(Integer.valueOf(2));
        // The iterator should continue without throwing an exception.
        int count = 0;
        while (it.hasNext()) {
            it.next();
            count++;
        }
        assertEquals(5, count, "Iterator should have iterated over the original 5 elements");
    }

    /**
     * An iterator obtained from an empty {@code ConcurrentList} should behave like a normal empty iterator.
     */
    @Test
    void iteratorOnEmptyList_hasNextAndNextBehavior() {
        Iterator<Integer> it = list.iterator();
        assertFalse(it.hasNext(), "Iterator on an empty list must have no next element");
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on an empty iterator must throw NoSuchElementException");
    }

    /**
     * The iterator returned by {@code ConcurrentList} must be read‑only.
     * Calling {@code remove()} should always throw {@link UnsupportedOperationException},
     * regardless of whether {@code next()} has been called.
     */
    @Test
    void iteratorRemoveUnsupported_beforeNext() {
        list.add(10);
        Iterator<Integer> it = list.iterator();
        assertThrows(UnsupportedOperationException.class, it::remove, "remove() before any next() must be unsupported");
    }

    @Test
    void iteratorRemoveUnsupported_afterNext() {
        list.add(20);
        Iterator<Integer> it = list.iterator();
        assertTrue(it.hasNext());
        assertEquals(20, it.next());
        assertThrows(UnsupportedOperationException.class, it::remove, "remove() after a successful next() must be unsupported");
    }

    /**
     * Verify normal iteration order on a non‑empty list.
     */
    @Test
    void iteratorIteratesInInsertionOrder() {
        List<String> data = List.of("a", "b", "c");
        // Use a fresh ConcurrentList<String> for this test.
        ConcurrentList<String> stringList = new ConcurrentList<>();
        data.forEach(stringList::add);
        Iterator<String> it = stringList.iterator();
        assertTrue(it.hasNext());
        assertEquals("a", it.next());
        assertTrue(it.hasNext());
        assertEquals("b", it.next());
        assertTrue(it.hasNext());
        assertEquals("c", it.next());
        assertFalse(it.hasNext());
    }

    /**
     * Repeated calls to {@code hasNext()} must not advance the iterator.
     */
    @Test
    void iteratorMultipleHasNextCallsDoNotAdvance() {
        list.add(1);
        list.add(2);
        list.add(3);
        Iterator<Integer> it = list.iterator();
        // Call hasNext() three times before any next()
        for (int i = 0; i < 3; i++) {
            assertTrue(it.hasNext(), "hasNext() should remain true before elements are consumed");
        }
        // Now consume the elements and verify order
        assertEquals(1, it.next());
        assertEquals(2, it.next());
        assertEquals(3, it.next());
        assertFalse(it.hasNext());
    }

    /**
     * The iterator must correctly return {@code null} values that are present in the list.
     */
    @Test
    void iteratorHandlesNullElements() {
        ConcurrentList<String> nullList = new ConcurrentList<>();
        nullList.add(null);
        nullList.add("x");
        nullList.add(null);
        Iterator<String> it = nullList.iterator();
        assertTrue(it.hasNext());
        assertNull(it.next(), "First element should be null");
        assertTrue(it.hasNext());
        assertEquals("x", it.next(), "Second element should be \"x\"");
        assertTrue(it.hasNext());
        assertNull(it.next(), "Third element should be null");
        assertFalse(it.hasNext());
    }
}
