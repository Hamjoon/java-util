package com.cedarsoftware.util;

import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.Arrays;
import java.util.Locale;
import java.util.LinkedHashMap;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSetRemoveAllTest {

    private CaseInsensitiveSet<Object> set;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh set for each test
        set = new CaseInsensitiveSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the set is cleared after each test (good practice, though not strictly needed)
        set.clear();
    }

    /**
     * Normalises a key for storage / lookup.
     */
    private static Object normalize(Object o) {
        return (o instanceof String) ? ((String) o).toLowerCase(Locale.ROOT) : o;
    }

    @Test
    void testRemoveAllRemovesExistingElementsAndReturnsTrue() {
        set.add("Apple");
        set.add("Banana");
        set.add(42);
        // "apple" differs only by case
        Collection<Object> toRemove = Arrays.asList("apple", 42);
        boolean result = set.removeAll(toRemove);
        assertTrue(result, "removeAll should return true when at least one element is removed");
        assertEquals(1, set.size(), "Set should contain only the element that was not removed");
        assertTrue(set.contains("Banana"));
        assertFalse(set.contains("Apple"));
        assertFalse(set.contains(42));
    }

    @Test
    void testRemoveAllNoElementsRemovedReturnsFalse() {
        set.add("One");
        set.add("Two");
        Collection<Object> toRemove = Arrays.asList("three", 99);
        boolean result = set.removeAll(toRemove);
        assertFalse(result, "removeAll should return false when no elements are removed");
        assertEquals(2, set.size(), "Set size should remain unchanged");
        assertTrue(set.contains("One"));
        assertTrue(set.contains("Two"));
    }

    @Test
    void testRemoveAllCaseInsensitiveStringRemoval() {
        set.add("Hello");
        set.add("World");
        set.add("TeSt");
        // Different capitalisations
        Collection<Object> toRemove = Arrays.asList("hello", "WORLD", "test");
        boolean result = set.removeAll(toRemove);
        assertTrue(result, "removeAll should succeed for case‑insensitive matches");
        assertTrue(set.isEmpty(), "All elements should have been removed");
    }

    @Test
    void testRemoveAllWithMixedTypes() {
        set.add("String");
        set.add(100);
        set.add(3.14);
        set.add('c');
        // Remove a mix of present and absent elements
        Collection<Object> toRemove = Arrays.asList("string", 100, "missing", 3.14);
        boolean result = set.removeAll(toRemove);
        assertTrue(result, "removeAll should return true when some elements are removed");
        assertEquals(1, set.size(), "Only the element that was not requested for removal should remain");
        assertTrue(set.contains('c'));
        assertFalse(set.contains("String"));
        assertFalse(set.contains(100));
        assertFalse(set.contains(3.14));
    }

    @Test
    void testRemoveAllWithEmptyCollection() {
        set.add("Alpha");
        set.add("Beta");
        Collection<Object> empty = Collections.emptyList();
        boolean result = set.removeAll(empty);
        assertFalse(result, "removeAll should return false when the supplied collection is empty");
        assertEquals(2, set.size(), "Set should be unchanged when removing an empty collection");
    }

    @Test
    void testRemoveAllIdempotentBehavior() {
        set.add("Dup");
        set.add("Unique");
        Collection<Object> first = Collections.singletonList("dup");
        Collection<Object> second = Collections.singletonList("dup");
        // First call removes the element
        assertTrue(set.removeAll(first));
        assertEquals(1, set.size());
        // Second call should not remove anything and return false
        assertFalse(set.removeAll(second));
        assertEquals(1, set.size());
        assertTrue(set.contains("Unique"));
    }

    @Test
    void testRemoveAllEmptyCollection() {
        set.add("x");
        set.add("y");
        boolean result = set.removeAll(Collections.emptyList());
        assertFalse(result, "Calling removeAll with an empty collection should not modify the set and return false.");
        assertEquals(2, set.size(), "Set size should stay unchanged.");
    }

    @Test
    void testRemoveAllNoMatchingElements() {
        set.addAll(Arrays.asList("a", "b", "c"));
        boolean result = set.removeAll(Arrays.asList("x", "y", "z"));
        assertFalse(result, "No elements match; removeAll should return false.");
        assertEquals(3, set.size(), "Set should remain unchanged.");
    }

    @Test
    void testRemoveAllSomeMatchingElements() {
        set.addAll(Arrays.asList("alpha", "beta", "delta"));
        boolean result = set.removeAll(Arrays.asList("alpha", "beta", "gamma"));
        assertTrue(result, "At least one element is removed; should return true.");
        assertEquals(1, set.size(), "Only the non‑matching element should remain.");
        assertTrue(set.contains("delta"));
    }

    @Test
    void testRemoveAllAllMatchingElements() {
        set.addAll(Arrays.asList("ONE", "TWO", "THREE"));
        boolean result = set.removeAll(Arrays.asList("ONE", "TWO", "THREE"));
        assertTrue(result, "All elements are removed; should return true.");
        assertTrue(set.isEmpty(), "Set should be empty after removing all elements.");
    }

    @Test
    void testRemoveAllIncompatibleElementType() {
        CaseInsensitiveSet<String> stringSet = new CaseInsensitiveSet<>();
        stringSet.add("validString");
        // The collection mixes a valid String and an Integer (incompatible with String)
        Collection<Object> mixed = Arrays.asList(123, "validString");
        assertThrows(ClassCastException.class, () -> stringSet.removeAll(mixed), "When the collection contains an element that cannot be cast to the set's generic type, a ClassCastException should be thrown.");
    }

    @Test
    void testRemoveAllNullCollection() {
        set.add("anything");
        assertThrows(NullPointerException.class, () -> set.removeAll(null), "Passing a null collection should result in a NullPointerException.");
    }

    @Test
    void testRemoveAllSetEmptyNonEmptyCollection() {
        // set is already empty from @BeforeEach
        boolean result = set.removeAll(Arrays.asList("a", "b"));
        assertFalse(result, "Removing from an empty set should return false.");
        assertTrue(set.isEmpty(), "Set should remain empty.");
    }

    @Test
    void testRemoveAllCollectionWithDuplicateElements() {
        set.addAll(Arrays.asList("ONE", "TWO"));
        boolean result = set.removeAll(Arrays.asList("ONE", "ONE", "TWO"));
        assertTrue(result, "At least one distinct element is removed; should return true.");
        assertTrue(set.isEmpty(), "All distinct elements should have been removed.");
    }

    @Test
    void testRemoveAllCollectionContainingNullElement() {
        set.addAll(Arrays.asList("valid", "another"));
        Collection<Object> withNull = Arrays.asList(null, "valid");
        assertThrows(NullPointerException.class, () -> set.removeAll(withNull), "A collection containing a null element should cause NullPointerException.");
    }

    @Test
    void testRemoveAllSelfRemoval() {
        set.addAll(Arrays.asList("one", "two", "three"));
        // Passing the set itself should remove all its elements.
        boolean result = set.removeAll(set);
        assertTrue(result, "Self‑removal should return true when elements are removed.");
        assertTrue(set.isEmpty(), "Set should be empty after self‑removal.");
    }

    @Test
    void testRemoveAllCaseInsensitiveMatching() {
        set.addAll(Arrays.asList("One", "Two", "Three"));
        boolean result = set.removeAll(Arrays.asList("one", "Two", "THREE"));
        assertTrue(result, "Case‑insensitive matches should cause removal and return true.");
        assertTrue(set.isEmpty(), "All elements should have been removed case‑insensitively.");
    }
}
