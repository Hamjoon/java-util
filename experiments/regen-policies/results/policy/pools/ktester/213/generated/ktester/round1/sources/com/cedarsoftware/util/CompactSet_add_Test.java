package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CompactSet_add_Test {

    /**
     * The set under test – created fresh for each test method.
     */
    private Set<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor – it creates a default CompactMap internally.
        set = new CompactSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the set to guarantee isolation between tests.
        set.clear();
    }

    /**
     * Default (case‑sensitive, insertion‑order) set of Strings.
     */
    private CompactSet<String> newDefaultStringSet() {
        return new CompactSet<>();
    }

    /**
     * Case‑insensitive set using the default ordering (LinkedHashMap).
     */
    private CompactSet<String> newCaseInsensitiveSet() {
        return CompactSet.<String>builder().caseSensitive(// make string handling case‑insensitive
        false).build();
    }

    /**
     * Case‑sensitive set backed by a TreeMap (sorted order).
     */
    private CompactSet<String> newTreeMapSet(boolean caseSensitive) {
        return CompactSet.<String>builder().caseSensitive(caseSensitive).// forces use of a TreeMap internally
        sortedOrder().build();
    }

    /**
     * Insertion‑order set (LinkedHashMap).
     */
    private CompactSet<String> newLinkedHashSet() {
        return CompactSet.<String>builder().insertionOrder().build();
    }

    /**
     * Set for non‑String element types (e.g., Integer).
     */
    private CompactSet<Integer> newIntegerSet() {
        return new CompactSet<>();
    }

    @Test
    @DisplayName("add() returns true for a brand‑new element")
    void addReturnsTrueForNewElement() {
        // given
        String element = "alpha";
        // when
        boolean result = set.add(element);
        // then
        assertTrue(result, "add() should return true when the element is not already present");
        assertTrue(set.contains(element), "Set must contain the newly added element");
        assertEquals(1, set.size(), "Set size must be 1 after adding a single element");
    }

    @Test
    @DisplayName("add() returns false for a duplicate element")
    void addReturnsFalseForDuplicate() {
        // given
        String element = "beta";
        // first insertion – should succeed
        set.add(element);
        // when
        // duplicate insertion
        boolean secondAddResult = set.add(element);
        // then
        assertFalse(secondAddResult, "add() should return false when the element is already present");
        assertTrue(set.contains(element), "Set must still contain the element after duplicate add");
        assertEquals(1, set.size(), "Set size must remain 1 after attempting to add a duplicate");
    }

    @Test
    @DisplayName("add() correctly handles multiple distinct elements")
    void addMultipleDistinctElements() {
        // given
        String[] elements = { "one", "two", "three" };
        // when
        for (String e : elements) {
            assertTrue(set.add(e), "First insertion of '" + e + "' must return true");
        }
        // then
        for (String e : elements) {
            assertTrue(set.contains(e), "Set must contain '" + e + "'");
        }
        assertEquals(elements.length, set.size(), "Set size must match number of distinct elements added");
    }

    @Test
    @DisplayName("add() returns false when adding null if the underlying map permits null keys")
    void addNullElementBehaviour() {
        // This test documents the current behaviour of CompactSet when null is added.
        // CompactMap (the backing map) allows a null key, therefore add(null) should behave
        // like any other element: true on first insertion, false on subsequent insertions.
        // If the implementation changes, this test will fail, signalling a contract change.
        // first insertion of null
        boolean first = set.add(null);
        assertTrue(first, "First add(null) should return true");
        // second insertion of null
        boolean second = set.add(null);
        assertFalse(second, "Second add(null) should return false");
        // the set must now contain exactly one element (the null)
        assertTrue(set.contains(null), "Set must contain null after insertion");
        assertEquals(1, set.size(), "Set size must be 1 after adding null once");
    }

    @Test
    @DisplayName("add() does not affect other elements when a duplicate is added")
    void addDuplicateDoesNotAffectOtherElements() {
        // given
        set.add("x");
        set.add("y");
        // when
        boolean duplicateResult = set.add("x");
        // then
        assertFalse(duplicateResult, "Duplicate add must return false");
        assertTrue(set.contains("x"));
        assertTrue(set.contains("y"));
        assertEquals(2, set.size(), "Set size must stay unchanged after duplicate addition");
    }

    @Test
    @DisplayName("case‑insensitive set treats Unicode 'ß' as distinct key")
    void caseInsensitiveUnicodeBeta() {
        CompactSet<String> set = newCaseInsensitiveSet();
        assertTrue(set.add("ß"), "first insertion of 'ß' should return true");
        assertFalse(set.add("ß"), "second insertion should return false");
        assertTrue(set.contains("ß"));
        assertEquals(1, set.size());
    }

    @Test
    @DisplayName("case‑sensitive set distinguishes 'Alpha' and 'alpha'")
    void caseSensitiveDistinctCasing() {
        CompactSet<String> set = newDefaultStringSet();
        assertTrue(set.add("Alpha"));
        assertFalse(set.add("Alpha"));
        assertTrue(set.add("alpha"), "different case must be considered a new element");
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList("Alpha", "alpha")));
    }

    @Test
    @DisplayName("TreeMap‑backed case‑insensitive set treats 'beta' and 'BETA' as equal")
    void treeMapCaseInsensitiveComparator() {
        // false -> case‑insensitive
        CompactSet<String> set = newTreeMapSet(false);
        assertTrue(set.add("beta"));
        assertFalse(set.add("BETA"), "case‑insensitive comparator should consider them equal");
        assertEquals(1, set.size());
        assertTrue(set.contains("beta"));
    }

    @Test
    @DisplayName("LinkedHashMap ordering does not change add() return values")
    void linkedHashMapOrdering() {
        CompactSet<String> set = newLinkedHashSet();
        assertTrue(set.add("first"));
        assertTrue(set.add("second"));
        assertFalse(set.add("first"));
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList("first", "second")));
    }

    @Test
    @DisplayName("add() works with Integer elements")
    void addIntegerElements() {
        CompactSet<Integer> set = newIntegerSet();
        assertTrue(set.add(42));
        assertFalse(set.add(42));
        assertTrue(set.contains(42));
        assertEquals(1, set.size());
    }

    @Test
    @DisplayName("add() returns true after an element has been removed")
    void reAddAfterRemoval() {
        CompactSet<String> set = newDefaultStringSet();
        assertTrue(set.add("gamma"));
        assertTrue(set.remove("gamma"));
        assertFalse(set.contains("gamma"));
        assertTrue(set.add("gamma"), "re‑adding after removal should succeed");
        assertEquals(1, set.size());
    }

    @Test
    @DisplayName("add() returns true after the set has been cleared")
    void reAddAfterClear() {
        CompactSet<String> set = newDefaultStringSet();
        assertTrue(set.add("delta"));
        set.clear();
        assertTrue(set.isEmpty());
        assertTrue(set.add("delta"), "adding after clear should succeed");
        assertEquals(1, set.size());
    }

    @Test
    @DisplayName("add(null) on a TreeMap‑backed set throws NullPointerException")
    void addNullToTreeMapThrowsNPE() {
        // TreeMap (sorted order) does not accept null keys.
        // case‑sensitive, uses TreeMap
        CompactSet<String> set = newTreeMapSet(true);
        assertThrows(NullPointerException.class, () -> set.add(null), "Adding null to a TreeMap‑backed CompactSet must throw NPE");
    }
}
