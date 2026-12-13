package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;

class CompactSet_isEmpty_Test {

    /**
     * Instance used in the majority of tests.
     */
    private CompactSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh CompactSet before each test.
        set = new CompactSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no test leaks state.
        set = null;
    }

    @Test
    @DisplayName("isEmpty() returns true for a newly created CompactSet")
    void testIsEmptyOnNewSet() {
        assertTrue(set.isEmpty(), "A newly created CompactSet should be empty");
    }

    @Test
    @DisplayName("isEmpty() returns false after adding a non‑null element")
    void testIsEmptyAfterAdd() {
        assertTrue(set.isEmpty(), "Pre‑condition: set must start empty");
        set.add("foo");
        assertFalse(set.isEmpty(), "Set should not be empty after adding an element");
    }

    @Test
    @DisplayName("isEmpty() returns false after adding a null element")
    void testIsEmptyAfterAddNull() {
        set.add(null);
        assertFalse(set.isEmpty(), "Set should not be empty after adding a null element");
    }

    @Test
    @DisplayName("isEmpty() returns true after clear()")
    void testIsEmptyAfterClear() {
        set.add("bar");
        assertFalse(set.isEmpty(), "Set should not be empty after adding an element");
        set.clear();
        assertTrue(set.isEmpty(), "Set should be empty after clear()");
    }

    @Test
    @DisplayName("isEmpty() works correctly when constructed from a non‑empty collection")
    void testIsEmptyWithCollectionConstructor() {
        List<String> source = new ArrayList<>();
        source.add("a");
        source.add("b");
        CompactSet<String> fromCollection = new CompactSet<>(source);
        assertFalse(fromCollection.isEmpty(), "Set created from a non‑empty collection should not be empty");
    }

    @Test
    @DisplayName("isEmpty() works correctly when constructed from an empty collection")
    void testIsEmptyWithEmptyCollectionConstructor() {
        CompactSet<String> fromEmpty = new CompactSet<>(Collections.emptyList());
        assertTrue(fromEmpty.isEmpty(), "Set created from an empty collection should be empty");
    }

    @Test
    @DisplayName("isEmpty() remains false after adding multiple distinct elements")
    void testIsEmptyAfterAddingMultipleElements() {
        set.add("a");
        set.add("b");
        set.add("c");
        assertFalse(set.isEmpty(), "Set should stay non‑empty after adding several distinct elements");
    }

    @Test
    @DisplayName("isEmpty() returns true after removing the only element")
    void testIsEmptyAfterRemovingOnlyElement() {
        set.add("only");
        assertFalse(set.isEmpty(), "Set should be non‑empty after the single add");
        set.remove("only");
        assertTrue(set.isEmpty(), "Set should be empty after removing its only element");
    }

    @Test
    @DisplayName("isEmpty() stays false after removing one element from a multi‑element set")
    void testIsEmptyAfterRemovingOneOfMultiple() {
        set.add("x");
        set.add("y");
        set.add("z");
        assertFalse(set.isEmpty(), "Pre‑condition: set must be non‑empty");
        set.remove("y");
        assertFalse(set.isEmpty(), "Set should remain non‑empty after removing a single element");
    }

    @Test
    @DisplayName("isEmpty() returns true after clearing a populated set")
    void testIsEmptyAfterClearingPopulatedSet() {
        set.add("1");
        set.add("2");
        set.add("3");
        assertFalse(set.isEmpty(), "Set should be non‑empty before clear");
        set.clear();
        assertTrue(set.isEmpty(), "Set should be empty after clear");
    }

    @Test
    @DisplayName("isEmpty() returns true after adding and then removing all elements individually")
    void testIsEmptyAfterRemovingAllIndividually() {
        String[] elements = { "a", "b", "c", "d" };
        for (String e : elements) {
            set.add(e);
        }
        assertFalse(set.isEmpty(), "Set should be non‑empty after bulk add");
        for (String e : elements) {
            set.remove(e);
        }
        assertTrue(set.isEmpty(), "Set should be empty after removing every element");
    }

    @Test
    @DisplayName("isEmpty() stays false when attempting to remove a non‑existent element")
    void testIsEmptyAfterRemovingNonExistent() {
        set.add("present");
        assertFalse(set.isEmpty(), "Set should be non‑empty after adding an element");
        boolean removed = set.remove("absent");
        assertFalse(removed, "remove() should return false for a missing element");
        assertFalse(set.isEmpty(), "Set should still be non‑empty after failed removal");
    }

    @Test
    @DisplayName("isEmpty() remains false after adding the same element twice")
    void testIsEmptyAfterDuplicateAdd() {
        boolean firstAdd = set.add("dup");
        // should be false because set already contains it
        boolean secondAdd = set.add("dup");
        assertTrue(firstAdd, "First add should succeed");
        assertFalse(secondAdd, "Second add of same element should be a no‑op");
        assertFalse(set.isEmpty(), "Set should be non‑empty after duplicate adds");
    }

    @Test
    @DisplayName("isEmpty() returns true when internal sentinel is forced via reflection")
    void testIsEmptyAfterReflectiveSentinelManipulation() throws Exception {
        // Obtain the private static final sentinel value
        Field sentinelField = CompactSet.class.getDeclaredField("EMPTY_SET");
        sentinelField.setAccessible(true);
        Object sentinel = sentinelField.get(null);
        // Create a fresh instance and then replace its internal 'val' field with the sentinel
        CompactSet<String> reflectiveSet = new CompactSet<>();
        Field valField = CompactSet.class.getDeclaredField("val");
        valField.setAccessible(true);
        valField.set(reflectiveSet, sentinel);
        // The isEmpty() method should now report true regardless of previous state
        assertTrue(reflectiveSet.isEmpty(), "isEmpty() must return true when internal val equals the EMPTY_SET sentinel");
    }

    @ParameterizedTest(name = "isEmpty() after adding element \"{0}\"")
    @ValueSource(strings = { "alpha", "beta", "gamma" })
    @DisplayName("Parameterized test: isEmpty() returns false after adding a single element (various values)")
    void testIsEmptyParameterizedSingleAdd(String element) {
        assertTrue(set.isEmpty(), "Pre‑condition: set must start empty");
        set.add(element);
        assertFalse(set.isEmpty(), "Set should not be empty after adding element: " + element);
    }
}
