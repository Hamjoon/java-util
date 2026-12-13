package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListSet;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_descendingIterator_Test {

    /**
     * Set used by all tests in this class.
     */
    private NavigableSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // Use the default constructor (natural ordering) for simplicity.
        set = new ConcurrentNavigableSetNullSafe<>();
        // Populate with a known order that includes a null element.
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add("cherry"));
        assertTrue(set.add(null));
        // Verify the set contains exactly the four elements.
        assertEquals(4, set.size());
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the set to guarantee isolation between tests.
        set.clear();
    }

    @Test
    void testDescendingIteratorOrder() {
        Iterator<String> it = set.descendingIterator();
        // Expected order is reverse of natural ordering: null (sentinel), cherry, banana, apple
        assertTrue(it.hasNext());
        assertNull(it.next(), "First element of descending iterator should be the null sentinel");
        assertTrue(it.hasNext());
        assertEquals("cherry", it.next(), "Second element should be 'cherry'");
        assertTrue(it.hasNext());
        assertEquals("banana", it.next(), "Third element should be 'banana'");
        assertTrue(it.hasNext());
        assertEquals("apple", it.next(), "Fourth element should be 'apple'");
        assertFalse(it.hasNext(), "No more elements should be present");
    }

    @Test
    void testDescendingIteratorRemove() {
        Iterator<String> it = set.descendingIterator();
        // Remove the first element (null) via iterator.remove()
        assertTrue(it.hasNext());
        assertNull(it.next());
        // removes the null element from the set
        it.remove();
        // After removal, the set size should decrease.
        assertEquals(3, set.size());
        assertFalse(set.contains(null));
        // Continue iteration to remove "cherry"
        assertTrue(it.hasNext());
        assertEquals("cherry", it.next());
        it.remove();
        assertEquals(2, set.size());
        assertFalse(set.contains("cherry"));
        // Remaining elements should be "banana" and "apple" in that order.
        assertTrue(it.hasNext());
        assertEquals("banana", it.next());
        assertTrue(it.hasNext());
        assertEquals("apple", it.next());
        assertFalse(it.hasNext());
        // Verify the final content of the set using the regular (ascending) iterator.
        assertTrue(set.contains("apple"));
        assertTrue(set.contains("banana"));
        assertEquals(2, set.size());
    }

    @Test
    void testDescendingIteratorWithCustomComparator() {
        // Use a comparator that orders strings by length (null is treated as length 0)
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        // Populate with elements of varying length plus null.
        assertTrue(set.add("a"));
        assertTrue(set.add("bb"));
        assertTrue(set.add("ccc"));
        assertTrue(set.add(null));
        // Descending iterator should give longest to shortest (null last)
        Iterator<String> it = set.descendingIterator();
        assertTrue(it.hasNext());
        assertEquals("ccc", it.next());
        assertTrue(it.hasNext());
        assertEquals("bb", it.next());
        assertTrue(it.hasNext());
        assertEquals("a", it.next());
        assertTrue(it.hasNext());
        assertNull(it.next());
        assertFalse(it.hasNext());
    }

    /**
     * Test group: testDescendingIterator_NullInternalSet
     * Verify that a NullPointerException is thrown when internalSet is null.
     */
    @Test
    void testDescendingIterator_NullInternalSet() throws Exception {
        // Create an instance using the public constructor.
        ConcurrentNavigableSetNullSafe<String> customSet = new ConcurrentNavigableSetNullSafe<>();
        // Use reflection to set the private final field 'internalSet' to null.
        Field internalSetField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalSetField.setAccessible(true);
        internalSetField.set(customSet, null);
        // The call should fail with NPE because we try to invoke internalSet.descendingIterator().
        assertThrows(NullPointerException.class, customSet::descendingIterator, "descendingIterator() should throw NPE when internalSet is null");
    }

    /**
     * Test group: testDescendingIterator_IncompatibleElement
     * Underlying set holds Integer objects while the wrapper is typed as String.
     * The next() call should cause a ClassCastException.
     */
    @Test
    void testDescendingIterator_IncompatibleElement() throws Exception {
        // Create a wrapper typed as String.
        ConcurrentNavigableSetNullSafe<String> customSet = new ConcurrentNavigableSetNullSafe<>();
        // Prepare a ConcurrentSkipListSet<Integer> with some integers.
        ConcurrentSkipListSet<Integer> intSet = new ConcurrentSkipListSet<>();
        intSet.addAll(Arrays.asList(1, 2, 3));
        // Inject the integer set into the wrapper via reflection.
        Field internalSetField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalSetField.setAccessible(true);
        internalSetField.set(customSet, intSet);
        // Obtain the descending iterator and trigger next().
        Iterator<String> it = customSet.descendingIterator();
        // The first call to next() attempts to cast Integer to String => ClassCastException.
        assertThrows(ClassCastException.class, it::next, "Calling next() should throw ClassCastException when element types are incompatible");
    }

    /**
     * Test group: testDescendingIterator_RemoveWithoutNext
     * Calling remove() before any next() should forward to the underlying iterator
     * and throw IllegalStateException as per the Iterator contract.
     */
    @Test
    void testDescendingIterator_RemoveWithoutNext() throws Exception {
        // Create a wrapper and inject a simple set containing two strings.
        ConcurrentNavigableSetNullSafe<String> customSet = new ConcurrentNavigableSetNullSafe<>();
        ConcurrentSkipListSet<String> backing = new ConcurrentSkipListSet<>();
        backing.addAll(Arrays.asList("a", "b"));
        Field internalSetField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalSetField.setAccessible(true);
        internalSetField.set(customSet, backing);
        Iterator<String> it = customSet.descendingIterator();
        // According to Iterator contract, remove() before next() must throw IllegalStateException.
        assertThrows(IllegalStateException.class, it::remove, "remove() without a preceding next() should throw IllegalStateException");
    }

    /**
     * Test group: testDescendingIterator_NextBeyondEnd
     * After iterating past the last element, a subsequent next() call should throw NoSuchElementException.
     */
    @Test
    void testDescendingIterator_NextBeyondEnd() throws Exception {
        // Create a wrapper and inject a set with a single element.
        ConcurrentNavigableSetNullSafe<String> customSet = new ConcurrentNavigableSetNullSafe<>();
        ConcurrentSkipListSet<String> backing = new ConcurrentSkipListSet<>();
        backing.add("x");
        Field internalSetField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalSetField.setAccessible(true);
        internalSetField.set(customSet, backing);
        Iterator<String> it = customSet.descendingIterator();
        // First call returns the only element.
        assertTrue(it.hasNext());
        assertEquals("x", it.next());
        // No more elements – next() now must throw NoSuchElementException.
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next, "Calling next() after the iterator is exhausted should throw NoSuchElementException");
    }
}
