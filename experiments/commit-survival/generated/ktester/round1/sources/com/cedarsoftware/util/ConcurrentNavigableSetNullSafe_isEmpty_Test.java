package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_isEmpty_Test {

    /**
     * The set under test – created fresh for each test method.
     */
    private NavigableSet<String> set;

    /**
     * A comparator used for the constructor‑with‑comparator tests.
     */
    private Comparator<String> lengthComparator;

    @BeforeEach
    void setupBeforeEach() {
        // Default (natural‑ordering) set for most tests.
        set = new ConcurrentNavigableSetNullSafe<>();
        // Comparator that orders strings by length, treating null as length 0.
        lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the set is cleared so that a failing test does not affect the next one.
        if (set != null) {
            set.clear();
        }
    }

    @Test
    void isEmpty_onNewSet_returnsTrue() {
        assertTrue(set.isEmpty(), "A newly created set must be empty");
    }

    @Test
    void isEmpty_afterAddingNonNullElement_returnsFalse() {
        set.add("apple");
        assertFalse(set.isEmpty(), "Set should not be empty after adding a non‑null element");
    }

    @Test
    void isEmpty_afterAddingNullElement_returnsFalse() {
        set.add(null);
        assertFalse(set.isEmpty(), "Set should not be empty after adding a null element");
    }

    @Test
    void isEmpty_afterClear_returnsTrue() {
        set.add("apple");
        set.add(null);
        assertFalse(set.isEmpty(), "Pre‑condition: set must be non‑empty before clear");
        set.clear();
        assertTrue(set.isEmpty(), "Set must be empty after clear()");
    }

    @Test
    void isEmpty_defaultConstructor_isTrue() {
        NavigableSet<String> s = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(s.isEmpty(), "Default constructor should produce an empty set");
    }

    @Test
    void isEmpty_comparatorConstructor_isTrue() {
        NavigableSet<String> s = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        assertTrue(s.isEmpty(), "Comparator constructor should produce an empty set");
    }

    @Test
    void isEmpty_collectionConstructor_nonEmptyCollection_returnsFalse() {
        Collection<String> coll = Arrays.asList("apple", "banana", null);
        NavigableSet<String> s = new ConcurrentNavigableSetNullSafe<>(coll);
        assertFalse(s.isEmpty(), "Set built from a non‑empty collection must not be empty");
        assertEquals(3, s.size(), "Size must match the number of distinct elements supplied");
    }

    @Test
    void isEmpty_collectionConstructor_emptyCollection_returnsTrue() {
        Collection<String> empty = Collections.emptyList();
        NavigableSet<String> s = new ConcurrentNavigableSetNullSafe<>(empty);
        assertTrue(s.isEmpty(), "Set built from an empty collection must be empty");
    }

    @Test
    void isEmpty_collectionAndComparatorConstructor_nonEmptyCollection_returnsFalse() {
        Collection<String> coll = Arrays.asList("a", "bb", null);
        NavigableSet<String> s = new ConcurrentNavigableSetNullSafe<>(coll, lengthComparator);
        assertFalse(s.isEmpty(), "Set built from a non‑empty collection with comparator must not be empty");
        assertEquals(3, s.size());
    }

    @Test
    void isEmpty_collectionAndComparatorConstructor_emptyCollection_returnsTrue() {
        Collection<String> empty = Collections.emptyList();
        NavigableSet<String> s = new ConcurrentNavigableSetNullSafe<>(empty, lengthComparator);
        assertTrue(s.isEmpty(), "Set built from an empty collection with comparator must be empty");
    }

    @Test
    void isEmpty_afterNavigationalOperations_behavesCorrectly() {
        set.add(null);
        set.add("apple");
        set.add("banana");
        // sanity checks using navigation methods
        assertEquals(null, set.lower("apple"));
        assertEquals("apple", set.higher(null));
        // after those reads the emptiness should still be false
        assertFalse(set.isEmpty(), "Set must remain non‑empty after navigation calls");
    }

    @Test
    void isEmpty_whenInternalSetIsNull_throwsNullPointerException() throws Exception {
        // Create a fresh instance using the default constructor.
        ConcurrentNavigableSetNullSafe<String> victim = new ConcurrentNavigableSetNullSafe<>();
        // Use reflection to set the private final field 'internalSet' to null.
        Field internalSetField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalSetField.setAccessible(true);
        internalSetField.set(victim, null);
        // The wrapper directly delegates to internalSet.isEmpty(), so a NPE is expected.
        assertThrows(NullPointerException.class, victim::isEmpty, "Calling isEmpty() when internalSet is null must throw NullPointerException");
    }

    @Test
    void isEmpty_whenInternalSetThrowsUnsupportedOperationException_propagatesException() throws Exception {
        // Mock a NavigableSet that throws UnsupportedOperationException on isEmpty().
        @SuppressWarnings("unchecked")
        NavigableSet<Object> mockedInternal = Mockito.mock(NavigableSet.class);
        Mockito.when(mockedInternal.isEmpty()).thenThrow(new UnsupportedOperationException("not supported"));
        // Create a real wrapper instance.
        ConcurrentNavigableSetNullSafe<String> victim = new ConcurrentNavigableSetNullSafe<>();
        // Replace the internalSet with our mock via reflection.
        Field internalSetField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalSetField.setAccessible(true);
        internalSetField.set(victim, mockedInternal);
        // Verify that the exception is propagated unchanged.
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, victim::isEmpty, "isEmpty() should propagate UnsupportedOperationException from internalSet");
        assertEquals("not supported", ex.getMessage());
    }

    @Test
    void isEmptyAfterClear_multipleElements_returnsTrue() {
        set.add("one");
        set.add("two");
        set.add(null);
        assertFalse(set.isEmpty(), "Pre‑condition: set must be non‑empty before clear");
        set.clear();
        assertTrue(set.isEmpty(), "After clear() the set must be empty");
    }
}
