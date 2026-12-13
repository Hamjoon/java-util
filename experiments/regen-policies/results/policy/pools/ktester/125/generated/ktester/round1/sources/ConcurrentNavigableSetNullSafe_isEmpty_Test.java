package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.NavigableSet;
import java.util.Collections;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_isEmpty_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private NavigableSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // Use the default (natural‑ordering) constructor.
        set = new ConcurrentNavigableSetNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the set is cleared so that a stray element cannot affect the next test.
        if (set != null) {
            set.clear();
        }
    }

    @Test
    @DisplayName("isEmpty() returns true for a newly created set")
    void testIsEmptyOnNewSet() {
        // GIVEN – a freshly constructed set (handled in @BeforeEach)
        // WHEN
        boolean empty = set.isEmpty();
        // THEN
        assertTrue(empty, "A newly created set should be empty");
    }

    @Test
    @DisplayName("isEmpty() returns false after adding non‑null elements")
    void testIsEmptyAfterAddingElements() {
        // GIVEN
        assertTrue(set.isEmpty(), "Pre‑condition: set should start empty");
        // WHEN
        set.add("apple");
        set.add("banana");
        // THEN
        assertFalse(set.isEmpty(), "Set should not be empty after adding elements");
        assertEquals(2, set.size(), "Size should reflect the added elements");
    }

    @Test
    @DisplayName("isEmpty() returns false after adding a null element")
    void testIsEmptyAfterAddingNull() {
        // GIVEN
        assertTrue(set.isEmpty());
        // WHEN
        set.add(null);
        // THEN
        assertFalse(set.isEmpty(), "Set should not be empty after adding null");
        assertEquals(1, set.size());
        assertTrue(set.contains(null), "Set must contain the null element");
    }

    @Test
    @DisplayName("isEmpty() returns true after clearing the set")
    void testIsEmptyAfterClear() {
        // GIVEN
        set.add("apple");
        set.add(null);
        assertFalse(set.isEmpty());
        // WHEN
        set.clear();
        // THEN
        assertTrue(set.isEmpty(), "Set should be empty after clear()");
        assertEquals(0, set.size());
    }

    @Test
    @DisplayName("isEmpty() works with the collection constructor")
    void testIsEmptyWithCollectionConstructor() {
        // GIVEN – empty collection
        NavigableSet<String> emptyFromCollection = new ConcurrentNavigableSetNullSafe<>(Collections.emptyList());
        // THEN
        assertTrue(emptyFromCollection.isEmpty(), "Set created from an empty collection must be empty");
        // GIVEN – non‑empty collection
        NavigableSet<String> nonEmpty = new ConcurrentNavigableSetNullSafe<>(Collections.singleton("apple"));
        // THEN
        assertFalse(nonEmpty.isEmpty(), "Set created from a non‑empty collection must not be empty");
        assertEquals(1, nonEmpty.size());
        assertTrue(nonEmpty.contains("apple"));
    }

    @Test
    @DisplayName("isEmpty() returns false after adding a single non‑null element")
    void testIsEmptyAfterAddingSingleElement() {
        // GIVEN
        assertTrue(set.isEmpty(), "Pre‑condition: set should start empty");
        // WHEN
        set.add("apple");
        // THEN
        assertFalse(set.isEmpty(), "Set should not be empty after adding an element");
        assertEquals(1, set.size(), "Size must reflect the added element");
    }

    @Test
    @DisplayName("isEmpty() returns false after adding multiple distinct elements")
    void testIsEmptyAfterAddingMultipleElements() {
        // GIVEN
        assertTrue(set.isEmpty());
        // WHEN
        set.add("apple");
        set.add("banana");
        set.add("cherry");
        // THEN
        assertFalse(set.isEmpty(), "Set should not be empty after adding multiple elements");
        assertEquals(3, set.size(), "Size must reflect all added elements");
    }

    @Test
    @DisplayName("isEmpty() returns true after removing all elements individually")
    void testIsEmptyAfterRemovingAllIndividually() {
        // GIVEN
        set.add("apple");
        set.add("banana");
        set.add(null);
        assertFalse(set.isEmpty());
        // WHEN – remove each element one by one
        set.remove("apple");
        set.remove("banana");
        set.remove(null);
        // THEN
        assertTrue(set.isEmpty(), "Set should be empty after all elements are removed");
        assertEquals(0, set.size());
    }

    @Test
    @DisplayName("isEmpty() throws NullPointerException when internalSet is null")
    void testIsEmptyWhenInternalSetIsNull() throws Exception {
        // GIVEN – force the private field internalSet to null via reflection
        Field field = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        field.setAccessible(true);
        // 'set' is actually a ConcurrentNavigableSetNullSafe instance
        field.set(set, null);
        // WHEN / THEN – invoking isEmpty() should throw NPE
        assertThrows(NullPointerException.class, () -> set.isEmpty(), "Calling isEmpty() with a null internalSet must throw NullPointerException");
    }

    @Test
    @DisplayName("isEmpty() propagates IllegalStateException from internalSet")
    void testIsEmptyPropagatesIllegalStateException() throws Exception {
        // GIVEN – a mock NavigableSet whose isEmpty() throws IllegalStateException
        @SuppressWarnings("unchecked")
        NavigableSet<Object> mockSet = Mockito.mock(NavigableSet.class);
        Mockito.when(mockSet.isEmpty()).thenThrow(new IllegalStateException("boom"));
        // Inject the mock into the instance under test
        Field field = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        field.setAccessible(true);
        field.set(set, mockSet);
        // WHEN / THEN – the exception must propagate unchanged
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> set.isEmpty(), "IllegalStateException from internalSet.isEmpty() should propagate");
        assertEquals("boom", ex.getMessage());
    }
}
