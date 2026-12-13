package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_add_Test {

    /**
     * Set used in most tests – created fresh before each test method.
     */
    private NavigableSet<String> set;

    /**
     * Comparator used for the comparator‑based constructor test.
     */
    private Comparator<String> lengthComparator;

    @BeforeEach
    void setupBeforeEach() {
        // Default constructor gives a natural‑ordering set that accepts nulls.
        set = new ConcurrentNavigableSetNullSafe<>();
        // Comparator that orders strings by length (null is treated as length 0).
        lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the set to ensure no leftover state interferes with the next test.
        if (set != null) {
            set.clear();
        }
    }

    @Test
    void addElementsToDefaultSet() {
        assertTrue(set.isEmpty());
        // Adding distinct non‑null values
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add("cherry"));
        // Adding a null value – the class masks it internally
        assertTrue(set.add(null));
        // Adding an element that already exists must return false
        assertFalse(set.add("apple"));
        assertFalse(set.add(null));
        // Verify size and containment
        assertEquals(4, set.size());
        assertTrue(set.containsAll(Arrays.asList("apple", "banana", "cherry", null)));
        // Verify natural ordering (null is the greatest element in the internal set,
        // therefore it appears last when iterating)
        Iterator<String> it = set.iterator();
        assertEquals("apple", it.next());
        assertEquals("banana", it.next());
        assertEquals("cherry", it.next());
        assertEquals(null, it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void addElementsWithLengthComparator() {
        set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        assertTrue(set.isEmpty());
        // length 4
        assertTrue(set.add("kiwi"));
        // length 5
        assertTrue(set.add("apple"));
        // length 6
        assertTrue(set.add("banana"));
        // length 0
        assertTrue(set.add(null));
        // Duplicate insertions must return false
        assertFalse(set.add("kiwi"));
        assertFalse(set.add(null));
        assertEquals(4, set.size());
        // Verify ordering by length (null first because its length is 0)
        Iterator<String> it = set.iterator();
        assertEquals(null, it.next());
        assertEquals("kiwi", it.next());
        assertEquals("apple", it.next());
        assertEquals("banana", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void addElementsFromCollectionConstructor() {
        Collection<String> source = Arrays.asList("apple", "banana", null, "cherry", "apple");
        set = new ConcurrentNavigableSetNullSafe<>(source);
        // Duplicates are eliminated by the set semantics
        assertEquals(4, set.size());
        assertTrue(set.containsAll(Arrays.asList("apple", "banana", "cherry", null)));
        // Verify natural ordering (null last)
        Iterator<String> it = set.iterator();
        assertEquals("apple", it.next());
        assertEquals("banana", it.next());
        assertEquals("cherry", it.next());
        assertEquals(null, it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void addNullMultipleTimes() {
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertEquals(1, set.size());
        // Adding null again must return false and not increase size
        assertFalse(set.add(null));
        assertEquals(1, set.size());
    }

    @Test
    void addNullAndNavigate() {
        set.add(null);
        set.add("apple");
        set.add("banana");
        // Navigational methods must treat the masked null correctly
        // element just higher than null
        assertEquals("apple", set.lower(null));
        // null itself
        assertEquals(null, set.floor(null));
        // null itself
        assertEquals(null, set.ceiling(null));
        // next after null is "apple"
        assertNull(set.higher(null));
    }

    @Test
    void subsetWithNullBounds() {
        set.add("apple");
        set.add("banana");
        set.add("cherry");
        set.add(null);
        // Subset from "banana" (inclusive) to null (inclusive)
        NavigableSet<String> sub = set.subSet("banana", true, null, true);
        assertEquals(3, sub.size());
        assertTrue(sub.containsAll(Arrays.asList("banana", "cherry", null)));
        // Subset where both bounds are null – should contain only the null element
        NavigableSet<String> nullOnly = set.subSet(null, true, null, true);
        assertEquals(1, nullOnly.size());
        assertTrue(nullOnly.contains(null));
    }

    @Test
    void concurrentAdditions() throws Exception {
        // Use the default constructor (thread‑safe internal set)
        set = new ConcurrentNavigableSetNullSafe<>();
        final int THREAD_COUNT = 5;
        final int ELEMENTS_PER_THREAD = 200;
        Thread[] threads = new Thread[THREAD_COUNT];
        for (int t = 0; t < THREAD_COUNT; t++) {
            final int base = t * ELEMENTS_PER_THREAD;
            threads[t] = new Thread(() -> {
                for (int i = 0; i < ELEMENTS_PER_THREAD; i++) {
                    // Convert the integer to a String before insertion
                    set.add(String.valueOf(base + i));
                }
            });
            threads[t].start();
        }
        for (Thread t : threads) {
            t.join();
        }
        // Expected total distinct elements
        int expectedSize = THREAD_COUNT * ELEMENTS_PER_THREAD;
        assertEquals(expectedSize, set.size());
        // Spot‑check a few values (as Strings)
        assertTrue(set.contains("0"));
        assertTrue(set.contains(String.valueOf(expectedSize - 1)));
        assertFalse(set.contains("-1"));
    }

    /**
     * Group: add(E) - basic functionality
     *
     * Verifies that adding a new non‑null element returns {@code true}
     * and that adding the same element again returns {@code false}.
     */
    @Test
    void addBasicFunctionalityGroup() {
        // First insertion – should succeed
        assertTrue(set.add("apple"), "First insertion of a non‑null element must return true");
        // Duplicate insertion – should fail
        assertFalse(set.add("apple"), "Second insertion of the same element must return false");
    }

    /**
     * Group: add(E) - null handling
     *
     * Checks that the first null insertion succeeds and a subsequent null
     * insertion is ignored (returns {@code false}).
     */
    @Test
    void addNullHandlingGroup() {
        // First null – should succeed
        assertTrue(set.add(null), "First insertion of null must return true");
        // Duplicate null – should fail
        assertFalse(set.add(null), "Second insertion of null must return false");
    }

    /**
     * Group: add(E) - NullPointerException when internalSet is null
     *
     * Uses reflection to set the private {@code internalSet} field to {@code null}
     * and verifies that {@code add(E)} throws a {@link NullPointerException}.
     */
    @Test
    void addThrowsNPEWhenInternalSetIsNull() throws Exception {
        // Create a fresh instance
        ConcurrentNavigableSetNullSafe<String> unsafeSet = new ConcurrentNavigableSetNullSafe<>();
        // Use reflection to nullify the internalSet field
        Field internalSetField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalSetField.setAccessible(true);
        internalSetField.set(unsafeSet, null);
        // Expect NPE when invoking add()
        assertThrows(NullPointerException.class, () -> unsafeSet.add("sample"), "Calling add() with a null internalSet should throw NullPointerException");
    }
}
