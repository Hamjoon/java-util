package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_isEmpty_Test {

    /**
     * The set under test – created fresh before each test method.
     */
    private CaseInsensitiveSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // Use the default constructor – it creates an empty backing map.
        set = new CaseInsensitiveSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – helps the GC in long test suites.
        set = null;
    }

    @Test
    @DisplayName("isEmpty() returns true for a newly‑created set")
    void testIsEmptyInitially() {
        assertTrue(set.isEmpty(), "A brand‑new set should be empty");
    }

    @Test
    @DisplayName("isEmpty() returns false after adding an element")
    void testIsEmptyAfterAdd() {
        set.add("Seven");
        assertFalse(set.isEmpty(), "Set should not be empty after adding an element");
    }

    @Test
    @DisplayName("isEmpty() returns true after removing the only element (case‑insensitive)")
    void testIsEmptyAfterRemoveCaseInsensitive() {
        set.add("Seven");
        // Removal should be case‑insensitive – "SEVEN" matches "Seven".
        boolean removed = set.remove("SEVEN");
        assertTrue(removed, "Removal should succeed for a case‑insensitive match");
        assertTrue(set.isEmpty(), "Set should be empty after removing its sole element");
    }

    @Test
    @DisplayName("isEmpty() works with the collection‑based constructor")
    void testIsEmptyWithCollectionConstructor() {
        // Initialise with a non‑empty collection – the set must report not empty.
        CaseInsensitiveSet<String> populated = new CaseInsensitiveSet<>(Collections.singleton("Hello"));
        assertFalse(populated.isEmpty(), "Constructor with a non‑empty collection should produce a non‑empty set");
        // Initialise with an empty collection – the set must report empty.
        CaseInsensitiveSet<String> empty = new CaseInsensitiveSet<>(Collections.emptySet());
        assertTrue(empty.isEmpty(), "Constructor with an empty collection should produce an empty set");
    }

    @Test
    @DisplayName("isEmpty() returns true after clear() following an addition")
    void testIsEmptyAfterClear() {
        set.add("Alpha");
        set.clear();
        assertTrue(set.isEmpty(), "Set should be empty after clear() removes all elements");
    }

    @Test
    @DisplayName("isEmpty() returns false after addAll() with duplicate elements")
    void testIsEmptyAfterAddAllDuplicates() {
        // same element twice
        List<String> dupes = Arrays.asList("dup", "dup");
        set.addAll(dupes);
        assertFalse(set.isEmpty(), "Set should contain one element after addAll() with duplicates");
        assertEquals(1, set.size(), "Size must be 1 because duplicates are ignored");
    }

    @Test
    @DisplayName("isEmpty() returns true after case‑insensitive removal of a single element")
    void testIsEmptyCaseInsensitiveRemoval() {
        set.add("Test");
        // different case
        boolean removed = set.remove("test");
        assertTrue(removed, "Removal should succeed for case‑insensitive match");
        assertTrue(set.isEmpty(), "Set should be empty after removing the only element");
    }

    @Test
    @DisplayName("isEmpty() returns false after adding a null element (null is allowed)")
    void testIsEmptyAfterAddNull() {
        // According to the implementation, null is a valid key.
        set.add(null);
        assertFalse(set.isEmpty(), "Set should not be empty after adding null");
        assertTrue(set.contains(null), "Set must contain the null element");
    }

    @Test
    @DisplayName("isEmpty() remains true after clearing an already empty set")
    void testIsEmptyAfterClearAlreadyEmpty() {
        // clearing when already empty
        set.clear();
        assertTrue(set.isEmpty(), "Calling clear() on an empty set should leave it empty");
    }

    @Test
    @DisplayName("isEmpty() returns true after iterator‑based removal of all elements")
    void testIsEmptyAfterIteratorRemoval() {
        set.add("One");
        set.add("Two");
        Iterator<String> it = set.iterator();
        while (it.hasNext()) {
            it.next();
            // remove via iterator
            it.remove();
        }
        assertTrue(set.isEmpty(), "Set should be empty after iterator removes all elements");
    }

    @Test
    @DisplayName("isEmpty() throws NullPointerException when internal map is null")
    void testIsEmptyInternalMapNull() throws Exception {
        // Use reflection to set the private 'map' field to null.
        Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(set, null);
        // The method should now throw NPE because it dereferences the map.
        assertThrows(NullPointerException.class, set::isEmpty, "Calling isEmpty() with a null backing map must throw NullPointerException");
    }
}
