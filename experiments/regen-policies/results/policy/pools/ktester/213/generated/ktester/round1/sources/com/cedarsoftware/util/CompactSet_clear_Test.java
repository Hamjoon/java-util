package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CompactSet_clear_Test {

    /**
     * The set under test – created fresh for each test method.
     */
    private Set<String> set;

    /**
     * The set under test – created fresh for each test method.
     */
    private Set<String> stringSet;

    /**
     * Runs before each test method – creates a new CompactSet instance.
     */
    @BeforeEach
    void setupBeforeEach() {
        stringSet = new CompactSet<>();
    }

    /**
     * Runs after each test method – clears the reference.
     */
    @AfterEach
    void teardownAfterEach() {
        stringSet = null;
    }

    /**
     * Verify that {@code clear()} empties a populated set.
     */
    @Test
    void clearRemovesAllElements() {
        // given
        stringSet.add("alpha");
        stringSet.add("beta");
        stringSet.add("gamma");
        assertFalse(stringSet.isEmpty(), "Pre‑condition: set should contain elements");
        assertEquals(3, stringSet.size(), "Pre‑condition: size should be 3");
        // when
        stringSet.clear();
        // then
        assertTrue(stringSet.isEmpty(), "Set should be empty after clear()");
        assertEquals(0, stringSet.size(), "Size should be 0 after clear()");
        assertFalse(stringSet.contains("alpha"));
        assertFalse(stringSet.contains("beta"));
        assertFalse(stringSet.contains("gamma"));
    }

    /**
     * Verify that calling {@code clear()} on an already empty set is a no‑op.
     */
    @Test
    void clearOnEmptySetIsIdempotent() {
        // given
        assertTrue(stringSet.isEmpty(), "Set starts empty");
        assertEquals(0, stringSet.size());
        // when
        stringSet.clear();
        // then
        assertTrue(stringSet.isEmpty(), "Set should remain empty after clear()");
        assertEquals(0, stringSet.size());
    }

    /**
     * After a clear, the set should behave like a fresh instance.
     */
    @Test
    void clearAllowsSubsequentOperations() {
        // given
        stringSet.add("one");
        stringSet.add("two");
        assertEquals(2, stringSet.size());
        // when
        stringSet.clear();
        // then – the set is empty
        assertTrue(stringSet.isEmpty());
        // when – add new elements after clear
        assertTrue(stringSet.add("three"));
        assertTrue(stringSet.add("four"));
        assertEquals(2, stringSet.size());
        assertTrue(stringSet.contains("three"));
        assertTrue(stringSet.contains("four"));
    }

    /**
     * Clear after adding a single {@code null} element.
     */
    @Test
    void clearAfterAddingNullElement() {
        // CompactSet permits a null element
        Set<String> set = new CompactSet<>();
        assertTrue(set.add(null), "Adding null should succeed");
        assertTrue(set.contains(null), "Set should contain null before clear");
        assertEquals(1, set.size());
        set.clear();
        assertTrue(set.isEmpty(), "Set should be empty after clear");
        assertEquals(0, set.size());
        assertFalse(set.contains(null), "Null should no longer be contained");
        // verify the set is still usable
        assertTrue(set.add("new"));
        assertEquals(1, set.size());
        assertTrue(set.contains("new"));
    }

    /**
     * Clear after {@code addAll} with duplicates and nulls.
     */
    @Test
    void clearAfterAddAllWithDuplicatesAndNulls() {
        Set<String> set = new CompactSet<>();
        List<String> source = Arrays.asList("a", null, "b", "a", null);
        // addAll should keep only unique non‑null elements ("a" and "b")
        assertTrue(set.addAll(source));
        assertEquals(2, set.size(), "Size should reflect unique non‑null elements");
        assertTrue(set.contains("a"));
        assertTrue(set.contains("b"));
        assertFalse(set.contains(null));
        set.clear();
        assertTrue(set.isEmpty(), "Set should be empty after clear");
        assertEquals(0, set.size());
        assertFalse(set.contains("a"));
        assertFalse(set.contains("b"));
        // add two new distinct elements
        assertTrue(set.add("x"));
        assertTrue(set.add("y"));
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList("x", "y")));
    }

    /**
     * Clear after a {@code retainAll} operation.
     */
    @Test
    void clearAfterRetainAll() {
        Set<String> set = new CompactSet<>();
        set.addAll(Arrays.asList("x", "y", "z"));
        assertEquals(3, set.size());
        // retain only "y"
        assertTrue(set.retainAll(Collections.singleton("y")));
        assertEquals(1, set.size());
        assertTrue(set.contains("y"));
        set.clear();
        assertTrue(set.isEmpty(), "Set should be empty after clear");
        assertEquals(0, set.size());
        assertFalse(set.contains("y"));
        // verify we can add again
        assertTrue(set.add("new"));
        assertEquals(1, set.size());
        assertTrue(set.contains("new"));
    }

    /**
     * Clear after a {@code removeAll} operation.
     */
    @Test
    void clearAfterRemoveAll() {
        Set<Integer> set = new CompactSet<>();
        set.addAll(Arrays.asList(1, 2, 3, 4));
        assertEquals(4, set.size());
        // remove 2 and 4
        assertTrue(set.removeAll(Arrays.asList(2, 4)));
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList(1, 3)));
        assertFalse(set.contains(2));
        assertFalse(set.contains(4));
        set.clear();
        assertTrue(set.isEmpty(), "Set should be empty after clear");
        assertEquals(0, set.size());
        // add two new numbers
        assertTrue(set.add(5));
        assertTrue(set.add(6));
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList(5, 6)));
    }

    /**
     * Clear after using {@code Iterator.remove()}.
     */
    @Test
    void clearAfterIteratorRemove() {
        Set<String> set = new CompactSet<>();
        set.addAll(Arrays.asList("alpha", "beta", "gamma"));
        assertEquals(3, set.size());
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext());
        // could be any element; remove it
        String first = it.next();
        // remove the element returned by next()
        it.remove();
        assertEquals(2, set.size());
        assertFalse(set.contains(first));
        set.clear();
        assertTrue(set.isEmpty(), "Set should be empty after clear");
        assertEquals(0, set.size());
        // verify we can add again
        assertTrue(set.add("delta"));
        assertEquals(1, set.size());
        assertTrue(set.contains("delta"));
    }

    /**
     * Clear on a case‑insensitive CompactSet.
     */
    @Test
    void clearOnCaseInsensitiveCompactSet() {
        // Build a case‑insensitive set (caseSensitive = false)
        CompactSet<String> ciSet = CompactSet.<String>builder().caseSensitive(// makes it case‑insensitive
        false).build();
        assertTrue(ciSet.add("Test"));
        // second add should be ignored because "test" equals "Test" case‑insensitively
        assertFalse(ciSet.add("test"));
        assertEquals(1, ciSet.size());
        assertTrue(ciSet.contains("TEST"));
        ciSet.clear();
        assertTrue(ciSet.isEmpty(), "Case‑insensitive set should be empty after clear");
        assertEquals(0, ciSet.size());
        // after clear, a new element can be added normally
        assertTrue(ciSet.add("NEW"));
        assertEquals(1, ciSet.size());
        assertTrue(ciSet.contains("new"));
    }

    /**
     * Clear on a CompactSet with custom sorted ordering.
     */
    @Test
    void clearOnSortedCompactSet() {
        // Build a sorted CompactSet (ordering = "sorted")
        CompactSet<Integer> sortedSet = CompactSet.<Integer>builder().// request sorted ordering
        sortedOrder().build();
        // Add unsorted elements
        sortedSet.addAll(Arrays.asList(5, 1, 3));
        assertEquals(3, sortedSet.size());
        // Verify iterator returns elements in natural sorted order
        Iterator<Integer> it = sortedSet.iterator();
        List<Integer> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }
        assertEquals(Arrays.asList(1, 3, 5), iterated, "Iterator should respect sorted ordering");
        sortedSet.clear();
        assertTrue(sortedSet.isEmpty(), "Sorted set should be empty after clear");
        assertEquals(0, sortedSet.size());
        // Add three new elements and verify they are also sorted
        sortedSet.addAll(Arrays.asList(2, 4, 6));
        assertEquals(3, sortedSet.size());
        List<Integer> afterClearIterated = new ArrayList<>();
        for (Integer i : sortedSet) {
            afterClearIterated.add(i);
        }
        assertEquals(Arrays.asList(2, 4, 6), afterClearIterated, "Iterator after clear should still respect sorted ordering");
    }

    /**
     * Repeated clear on an already empty set (idempotence).
     */
    @Test
    void repeatedClearOnEmptySet() {
        Set<String> set = new CompactSet<>();
        assertTrue(set.isEmpty());
        // invoke clear multiple times
        for (int i = 0; i < 5; i++) {
            assertDoesNotThrow(set::clear, "clear() should not throw even when called repeatedly");
            assertTrue(set.isEmpty(), "Set should remain empty after clear #" + (i + 1));
            assertEquals(0, set.size(), "Size should stay 0 after clear #" + (i + 1));
        }
    }
}
