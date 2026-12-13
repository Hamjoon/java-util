package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class CompactSet_isEmpty_Test {

    /**
     * The instance under test – created fresh for each test method.
     */
    private CompactSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor – it creates an internally configured CompactMap
        set = new CompactSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the set to help the GC and to guarantee isolation
        set.clear();
        set = null;
    }

    @Test
    void isEmptyOnNewSet() {
        assertTrue(set.isEmpty(), "A newly created CompactSet must be empty");
        assertEquals(0, set.size(), "Size of a newly created CompactSet must be 0");
    }

    @Test
    void isEmptyAfterAddingElements() {
        assertTrue(set.isEmpty(), "Pre‑condition: set should start empty");
        assertTrue(set.add("alpha"), "First addition must succeed");
        assertFalse(set.isEmpty(), "Set should no longer be empty after adding an element");
        assertEquals(1, set.size(), "Size must be 1 after a single addition");
        assertTrue(set.add("beta"));
        assertFalse(set.isEmpty(), "Set remains non‑empty after additional elements");
        assertEquals(2, set.size(), "Size must reflect the number of distinct elements");
    }

    @Test
    void isEmptyAfterRemovingAllElements() {
        // Populate the set
        set.add("one");
        set.add("two");
        set.add("three");
        assertFalse(set.isEmpty(), "Set must be non‑empty after population");
        // Remove each element individually
        assertTrue(set.remove("one"));
        assertTrue(set.remove("two"));
        assertTrue(set.remove("three"));
        // Final state
        assertTrue(set.isEmpty(), "Set should be empty after all elements are removed");
        assertEquals(0, set.size(), "Size must be 0 after removal of all elements");
    }

    @Test
    void isEmptyWhenCreatedFromEmptyCollection() {
        Collection<String> empty = new ArrayList<>();
        CompactSet<String> fromEmpty = new CompactSet<>(empty);
        assertTrue(fromEmpty.isEmpty(), "CompactSet built from an empty collection must be empty");
        assertEquals(0, fromEmpty.size(), "Size must be 0 for a set created from an empty collection");
    }

    @Test
    void isEmptyWhenCreatedFromNonEmptyCollection() {
        List<String> list = List.of("x", "y", "z");
        CompactSet<String> fromList = new CompactSet<>(list);
        assertFalse(fromList.isEmpty(), "CompactSet built from a non‑empty collection must not be empty");
        assertEquals(3, fromList.size(), "Size must match the number of distinct elements in the source collection");
    }

    @Test
    void isEmptyAfterClearViaIterator() {
        // Populate the set with a few elements
        set.add("apple");
        set.add("banana");
        set.add("cherry");
        assertFalse(set.isEmpty(), "Set should be non‑empty before iterator clear");
        // Remove all elements using the iterator's remove()
        var iterator = set.iterator();
        while (iterator.hasNext()) {
            iterator.next();
            iterator.remove();
        }
        assertTrue(set.isEmpty(), "Set must be empty after all elements are removed via iterator");
        assertEquals(0, set.size(), "Size must be 0 after iterator‑based clear");
    }

    @Test
    void isEmptyWithBuilderConfiguration() {
        // Build a case‑insensitive, sorted CompactSet via the builder API
        CompactSet<String> built = CompactSet.<String>builder().caseSensitive(false).sortedOrder().compactSize(4).build();
        assertTrue(built.isEmpty(), "Builder‑created set must start empty");
        assertEquals(0, built.size(), "Size must be 0 for a freshly built set");
        // Add a value and verify the change
        assertTrue(built.add("delta"));
        assertFalse(built.isEmpty(), "Set should no longer be empty after adding an element");
    }

    @Test
    void isEmptyAfterClear() {
        set.add("one");
        set.add("two");
        assertFalse(set.isEmpty(), "Set should be non‑empty before clear()");
        set.clear();
        assertTrue(set.isEmpty(), "Set must be empty after clear()");
        assertEquals(0, set.size(), "Size must be 0 after clear()");
    }

    @Test
    void isEmptyAfterRemoveAll() {
        set.add("a");
        set.add("b");
        set.add("c");
        assertFalse(set.isEmpty(), "Set must be non‑empty before removeAll");
        // Remove all elements via removeAll(Collection)
        Collection<String> toRemove = List.of("a", "b", "c");
        assertTrue(set.removeAll(toRemove), "removeAll should report a change");
        assertTrue(set.isEmpty(), "Set should be empty after removeAll removes everything");
    }

    @Test
    void isEmptyWithBuilderAndEmptyInitialCollection() {
        // Builder with no elements added – should be empty
        CompactSet<String> built = CompactSet.<String>builder().insertionOrder().build();
        assertTrue(built.isEmpty(), "Builder‑created set with no initial elements must be empty");
    }

    @Test
    void isEmptyAfterAddingNullElement() {
        // CompactSet permits null values (as per Set contract); verify emptiness changes
        assertTrue(set.isEmpty(), "Pre‑condition: set should be empty");
        assertTrue(set.add(null), "Adding null should succeed");
        assertFalse(set.isEmpty(), "Set should not be empty after adding null");
        assertEquals(1, set.size(), "Size should be 1 after adding null");
    }

    @Test
    void isEmptyAfterAddingDuplicateElement() {
        assertTrue(set.add("dup"));
        assertFalse(set.isEmpty(), "Set should be non‑empty after first addition");
        // Adding the same element again must return false (no change)
        assertFalse(set.add("dup"), "Adding duplicate should return false");
        assertFalse(set.isEmpty(), "Set remains non‑empty after duplicate addition");
        assertEquals(1, set.size(), "Size must stay 1 after duplicate addition");
    }

    @Test
    void isEmptyAfterRemovingNonExistentElement() {
        set.add("present");
        assertFalse(set.isEmpty(), "Set should be non‑empty before removal attempt");
        // Attempt to remove an element that is not in the set
        assertFalse(set.remove("absent"), "Removing non‑existent element should return false");
        assertFalse(set.isEmpty(), "Set should remain non‑empty after failed removal");
        assertEquals(1, set.size(), "Size must stay unchanged after failed removal");
    }

    @Test
    void isEmptyAfterRetainAllWithDisjointCollection() {
        set.add("a");
        set.add("b");
        set.add("c");
        assertFalse(set.isEmpty(), "Set should be non‑empty before retainAll");
        // Retain only elements that are not present – should clear the set
        Collection<String> disjoint = List.of("x", "y");
        assertTrue(set.retainAll(disjoint), "retainAll should report a change");
        assertTrue(set.isEmpty(), "Set must be empty after retainAll with disjoint collection");
    }

    @Test
    void isEmptyAfterClearOnAlreadyEmptySet() {
        assertTrue(set.isEmpty(), "Pre‑condition: set is empty");
        // clear on empty set
        set.clear();
        assertTrue(set.isEmpty(), "Set should remain empty after clear() on an empty set");
    }

    @Test
    void isEmptyAfterRemoveAllWithEmptyCollection() {
        set.add("elem1");
        set.add("elem2");
        assertFalse(set.isEmpty(), "Set should be non‑empty before removeAll with empty collection");
        Collection<String> empty = Collections.emptyList();
        assertFalse(set.removeAll(empty), "removeAll with empty collection should report no change");
        assertFalse(set.isEmpty(), "Set should stay non‑empty after removeAll with empty collection");
        assertEquals(2, set.size(), "Size must be unchanged after removeAll with empty collection");
    }

    @Test
    void isEmptyCaseInsensitiveRemovalViaConfig() {
        // Enable case‑insensitive mode via withConfig
        Map<String, Object> cfg = new HashMap<>();
        cfg.put("caseInsensitive", Boolean.TRUE);
        CompactSet<String> ciSet = set.withConfig(cfg);
        assertTrue(ciSet.add("Apple"), "Adding \"Apple\" should succeed");
        assertFalse(ciSet.isEmpty(), "Set should be non‑empty after addition");
        // Remove using different case
        assertTrue(ciSet.remove("apple"), "Removal should succeed in case‑insensitive mode");
        assertTrue(ciSet.isEmpty(), "Set should be empty after case‑insensitive removal");
    }

    @Test
    void isEmptySortedOrderSingleElement() {
        CompactSet<String> sorted = CompactSet.<String>builder().sortedOrder().build();
        assertTrue(sorted.isEmpty(), "Sorted builder set starts empty");
        assertTrue(sorted.add("only"));
        assertFalse(sorted.isEmpty(), "Set with one element must not be empty");
    }
}
