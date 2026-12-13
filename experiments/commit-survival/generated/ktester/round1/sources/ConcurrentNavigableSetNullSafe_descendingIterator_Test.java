package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentSkipListSet;
// <-- added import
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_descendingIterator_Test {

    private NavigableSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // Use the default constructor for most tests; individual tests may replace this instance
        set = new ConcurrentNavigableSetNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the set is cleared between tests to avoid cross‑test contamination
        if (set != null) {
            set.clear();
        }
    }

    @Test
    void testDescendingIteratorEmptySet() {
        Iterator<String> descIt = set.descendingIterator();
        assertNotNull(descIt);
        assertFalse(descIt.hasNext());
    }

    @Test
    void testDescendingIteratorNaturalOrder() {
        // Add elements in natural order; include a null to verify sentinel handling
        set.add("apple");
        set.add("banana");
        set.add("cherry");
        set.add(null);
        // Expected descending order: null (greatest), cherry, banana, apple
        Iterator<String> descIt = set.descendingIterator();
        assertTrue(descIt.hasNext());
        assertEquals(null, descIt.next());
        assertTrue(descIt.hasNext());
        assertEquals("cherry", descIt.next());
        assertTrue(descIt.hasNext());
        assertEquals("banana", descIt.next());
        assertTrue(descIt.hasNext());
        assertEquals("apple", descIt.next());
        assertFalse(descIt.hasNext());
    }

    @Test
    void testDescendingIteratorWithComparator() {
        // Comparator orders by string length; null is treated as length 0
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        // length 4
        set.add("kiwi");
        // length 5
        set.add("apple");
        // length 6
        set.add("banana");
        // length 0
        set.add(null);
        // Ascending order would be: null, kiwi, apple, banana
        // Descending order should be the reverse
        Iterator<String> descIt = set.descendingIterator();
        assertTrue(descIt.hasNext());
        assertEquals("banana", descIt.next());
        assertTrue(descIt.hasNext());
        assertEquals("apple", descIt.next());
        assertTrue(descIt.hasNext());
        assertEquals("kiwi", descIt.next());
        assertTrue(descIt.hasNext());
        assertEquals(null, descIt.next());
        assertFalse(descIt.hasNext());
    }

    @Test
    void testRemoveViaDescendingIterator() {
        set.add("one");
        set.add("two");
        set.add("three");
        set.add(null);
        // Verify initial size
        assertEquals(4, set.size());
        Iterator<String> descIt = set.descendingIterator();
        // Remove the first element returned by the descending iterator (null)
        assertTrue(descIt.hasNext());
        assertEquals(null, descIt.next());
        descIt.remove();
        // After removal, set should no longer contain null and size should be 3
        assertEquals(3, set.size());
        assertFalse(set.contains(null));
        // Continue iteration to ensure iterator remains functional
        List<String> remaining = new ArrayList<>();
        while (descIt.hasNext()) {
            remaining.add(descIt.next());
        }
        // Remaining elements should be in descending natural order without null
        assertEquals(Arrays.asList("three", "two", "one"), remaining);
    }

    @Test
    void testEmptySetNextThrows() {
        Iterator<String> it = set.descendingIterator();
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on an empty iterator must throw NoSuchElementException");
    }

    @Test
    void testSingleElement() {
        set.add("A");
        Iterator<String> it = set.descendingIterator();
        assertTrue(it.hasNext());
        assertEquals("A", it.next());
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next);
    }

    @Test
    void testMultipleElements() {
        set.addAll(Arrays.asList("a", "b", "c"));
        Iterator<String> it = set.descendingIterator();
        List<String> order = new ArrayList<>();
        while (it.hasNext()) {
            order.add(it.next());
        }
        assertEquals(Arrays.asList("c", "b", "a"), order);
    }

    @Test
    void testNullElementOnly() {
        set.add(null);
        Iterator<String> it = set.descendingIterator();
        assertTrue(it.hasNext());
        assertNull(it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void testRemoveOperation() {
        set.addAll(Arrays.asList("A", "B", "C"));
        Iterator<String> it = set.descendingIterator();
        // iterator order: C, B, A
        // skip C
        assertEquals("C", it.next());
        assertEquals("B", it.next());
        // remove B
        it.remove();
        assertFalse(set.contains("B"));
        assertEquals(2, set.size());
        // Remaining elements should be C and A
        List<String> remaining = new ArrayList<>(set);
        // natural order for verification
        Collections.sort(remaining);
        assertEquals(Arrays.asList("A", "C"), remaining);
    }

    @Test
    void testIllegalStateRemove() {
        Iterator<String> it = set.descendingIterator();
        assertThrows(IllegalStateException.class, it::remove, "remove() before next() must throw IllegalStateException");
    }

    @Test
    void testRemoveAfterEnd() {
        set.addAll(Arrays.asList("x", "y"));
        Iterator<String> it = set.descendingIterator();
        // Exhaust iterator
        while (it.hasNext()) {
            it.next();
        }
        assertFalse(it.hasNext());
        assertThrows(IllegalStateException.class, it::remove, "remove() after iterator is exhausted must throw IllegalStateException");
    }

    @Test
    void testRepeatedHasNextCalls() {
        set.addAll(Arrays.asList("a", "b"));
        Iterator<String> it = set.descendingIterator();
        // Expected sequence: true, true (still before first next), false after exhaustion
        List<Boolean> results = new ArrayList<>();
        // true
        results.add(it.hasNext());
        // true (still true)
        results.add(it.hasNext());
        // consume "b"
        it.next();
        // true (still one element left)
        results.add(it.hasNext());
        // consume "a"
        it.next();
        // false
        results.add(it.hasNext());
        // false (stable)
        results.add(it.hasNext());
        // false (stable)
        results.add(it.hasNext());
        List<Boolean> expected = Arrays.asList(true, true, true, false, false, false, false);
        assertEquals(expected, results);
    }

    @Test
    void testNextAfterExhaustion() {
        set.add("only");
        Iterator<String> it = set.descendingIterator();
        assertEquals("only", it.next());
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next, "Calling next() after exhaustion must throw NoSuchElementException");
    }

    @Test
    void testCustomComparatorReverseOrder() {
        // Reverse natural order comparator
        Comparator<Integer> reverse = Collections.reverseOrder();
        ConcurrentNavigableSetNullSafe<Integer> intSet = new ConcurrentNavigableSetNullSafe<>(reverse);
        intSet.addAll(Arrays.asList(1, 2, 3));
        Iterator<Integer> it = intSet.descendingIterator();
        // Internal order is reverse (3,2,1); descending iterator should give natural order (1,2,3)
        List<Integer> order = new ArrayList<>();
        while (it.hasNext()) {
            order.add(it.next());
        }
        assertEquals(Arrays.asList(1, 2, 3), order);
    }

    @Test
    void testMixedNullAndElements() {
        set.addAll(Arrays.asList("x", "y", null));
        Iterator<String> it = set.descendingIterator();
        List<String> order = new ArrayList<>();
        while (it.hasNext()) {
            order.add(it.next());
        }
        assertEquals(Arrays.asList("y", "x", null), order);
    }

    @Test
    void testConcurrentModification() {
        set.addAll(Arrays.asList("a", "b", "c"));
        Iterator<String> it = set.descendingIterator();
        // Modify underlying set after iterator creation
        set.add("d");
        // Iterator should reflect snapshot (c,b,a) and not throw CME
        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }
        assertEquals(Arrays.asList("c", "b", "a"), iterated);
        // After iteration the set must contain the newly added element
        assertTrue(set.contains("d"));
        assertEquals(4, set.size());
    }

    @Test
    void testRemoveFirstElementViaIterator() {
        set.addAll(Arrays.asList("a", "b", "c"));
        // order: c, b, a
        Iterator<String> it = set.descendingIterator();
        assertEquals("c", it.next());
        // remove c
        it.remove();
        assertFalse(set.contains("c"));
        assertEquals(Arrays.asList("a", "b"), new ArrayList<>(set));
    }

    @Test
    void testRemoveLastElementViaIterator() {
        set.addAll(Arrays.asList("a", "b", "c"));
        // c, b, a
        Iterator<String> it = set.descendingIterator();
        // Advance to last element
        assertEquals("c", it.next());
        assertEquals("b", it.next());
        assertEquals("a", it.next());
        // remove a
        it.remove();
        assertFalse(set.contains("a"));
        assertEquals(Arrays.asList("b", "c"), new ArrayList<>(set));
    }

    @Test
    void testNullInternalSetThrowsNPE() throws Exception {
        // Create instance via default constructor
        ConcurrentNavigableSetNullSafe<String> faulty = new ConcurrentNavigableSetNullSafe<>();
        // Use reflection to set internalSet to null
        Field f = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        f.setAccessible(true);
        f.set(faulty, null);
        assertThrows(NullPointerException.class, faulty::descendingIterator, "Calling descendingIterator() when internalSet is null must throw NPE");
    }

    @Test
    void testUnsupportedDescendingIteratorPropagation(@Mock NavigableSet<Object> mockSet) {
        // Configure mock to throw UnsupportedOperationException on descendingIterator()
        when(mockSet.descendingIterator()).thenThrow(new UnsupportedOperationException("not supported"));
        // Wrap the mock via reflection
        ConcurrentNavigableSetNullSafe<String> wrapper = new ConcurrentNavigableSetNullSafe<>();
        try {
            Field f = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
            f.setAccessible(true);
            f.set(wrapper, mockSet);
        } catch (Exception e) {
            fail("Reflection setup failed: " + e);
        }
        assertThrows(UnsupportedOperationException.class, wrapper::descendingIterator, "UnsupportedOperationException from internalSet must propagate");
    }

    @Test
    void testRemoveUnsupportedPropagation() throws Exception {
        // Create an unmodifiable navigable set (remove not supported)
        NavigableSet<String> base = new ConcurrentSkipListSet<>();
        base.add("immutable");
        NavigableSet<String> unmodifiable = Collections.unmodifiableNavigableSet(base);
        // Wrap via reflection
        ConcurrentNavigableSetNullSafe<String> wrapper = new ConcurrentNavigableSetNullSafe<>();
        Field f = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        f.setAccessible(true);
        f.set(wrapper, unmodifiable);
        Iterator<String> it = wrapper.descendingIterator();
        assertTrue(it.hasNext());
        assertEquals("immutable", it.next());
        // remove() should throw UnsupportedOperationException because underlying iterator is immutable
        assertThrows(UnsupportedOperationException.class, it::remove, "remove() on an iterator backed by an unmodifiable set must throw UnsupportedOperationException");
    }
}
