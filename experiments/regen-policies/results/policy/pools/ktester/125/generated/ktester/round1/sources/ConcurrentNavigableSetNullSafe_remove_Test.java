package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentSkipListSet;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_remove_Test {

    /**
     * Set used in the majority of tests – created fresh before each test method.
     */
    private NavigableSet<String> set;

    /**
     * A second set that uses a custom comparator – also created fresh before each test.
     */
    private NavigableSet<String> lengthOrderedSet;

    @BeforeEach
    void setupBeforeEach() {
        // Default (natural ordering) set.
        set = new ConcurrentNavigableSetNullSafe<>();
        // Comparator that orders strings by their length (null is treated as length 0).
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        lengthOrderedSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the sets to help the garbage collector and to guarantee isolation
        // if a test forgets to create a fresh instance.
        if (set != null) {
            set.clear();
        }
        if (lengthOrderedSet != null) {
            lengthOrderedSet.clear();
        }
    }

    @Test
    void removeExistingElement_returnsTrueAndDecreasesSize() {
        // Arrange
        set.add("apple");
        set.add("banana");
        set.add(null);
        assertEquals(3, set.size());
        // Act
        boolean removedApple = set.remove("apple");
        boolean removedNull = set.remove(null);
        // not present
        boolean removedMissing = set.remove("cherry");
        // Assert
        assertTrue(removedApple, "remove should return true for an element that existed");
        assertTrue(removedNull, "remove should return true for a null element that existed");
        assertFalse(removedMissing, "remove should return false for a missing element");
        assertEquals(1, set.size(), "size should reflect the two successful removals");
        assertFalse(set.contains("apple"));
        assertFalse(set.contains(null));
        assertTrue(set.contains("banana"));
    }

    @Test
    void removeFromEmptySet_returnsFalse() {
        // Act
        boolean result = set.remove("anything");
        // Assert
        assertFalse(result, "remove on an empty set must return false");
        assertTrue(set.isEmpty(), "set should still be empty");
    }

    @Test
    void removeNullWhenNullNotPresent_returnsFalse() {
        // Arrange
        set.add("apple");
        assertFalse(set.contains(null));
        // Act
        boolean removed = set.remove(null);
        // Assert
        assertFalse(removed, "remove should return false when null is not present");
        assertEquals(1, set.size());
        assertTrue(set.contains("apple"));
    }

    @Test
    void removeMultipleTimesIdempotentBehavior() {
        // Arrange
        set.add("apple");
        set.add("banana");
        assertEquals(2, set.size());
        // First removal – should succeed
        assertTrue(set.remove("banana"));
        assertEquals(1, set.size());
        // Second removal of the same element – should fail
        assertFalse(set.remove("banana"));
        assertEquals(1, set.size());
        // Removing the remaining element
        assertTrue(set.remove("apple"));
        assertTrue(set.isEmpty());
    }

    @Test
    void removeWithCustomComparator_preservesOrdering() {
        // Arrange – length ordered set
        // length 4
        lengthOrderedSet.add("kiwi");
        // length 5
        lengthOrderedSet.add("apple");
        // length 6
        lengthOrderedSet.add("banana");
        // length 0
        lengthOrderedSet.add(null);
        assertEquals(4, lengthOrderedSet.size());
        // Act – remove the middle element ("apple")
        assertTrue(lengthOrderedSet.remove("apple"));
        assertEquals(3, lengthOrderedSet.size());
        // Assert – iterator should reflect the remaining ordering (null, kiwi, banana)
        Iterator<String> it = lengthOrderedSet.iterator();
        assertNull(it.next(), "null (length 0) should be first");
        assertEquals("kiwi", it.next(), "next should be the shortest non‑null string");
        assertEquals("banana", it.next(), "last should be the longest remaining string");
        assertFalse(it.hasNext());
    }

    @Test
    void removeAllElementsOneByOne_resultsInEmptySet() {
        // Arrange
        List<String> elements = Arrays.asList("alpha", "beta", "gamma", null);
        set.addAll(elements);
        assertEquals(4, set.size());
        // Act & Assert – remove each element and verify the size after each removal
        for (String e : elements) {
            assertTrue(set.remove(e), "remove should succeed for element: " + e);
        }
        assertTrue(set.isEmpty(), "set should be empty after removing all elements");
    }

    @Test
    void removeExistingNormalElement_returnsTrue() {
        // Arrange
        set.add("alpha");
        assertTrue(set.contains("alpha"));
        // Act
        boolean result = set.remove("alpha");
        // Assert
        assertTrue(result, "Removing an existing element should return true");
        assertFalse(set.contains("alpha"));
    }

    @Test
    void removeNonExistingNormalElement_returnsFalse() {
        // Arrange – ensure the element is not present
        assertFalse(set.contains("beta"));
        // Act
        boolean result = set.remove("beta");
        // Assert
        assertFalse(result, "Removing a non‑existing element should return false");
    }

    @Test
    void removeNullWhenPresent_returnsTrue() {
        // Arrange
        set.add(null);
        assertTrue(set.contains(null));
        // Act
        boolean result = set.remove(null);
        // Assert
        assertTrue(result, "Removing a present null element should return true");
        assertFalse(set.contains(null));
    }

    @Test
    void removeNullWhenAbsent_returnsFalse() {
        // Arrange – ensure null is not present
        assertFalse(set.contains(null));
        // Act
        boolean result = set.remove(null);
        // Assert
        assertFalse(result, "Removing a null element that is not present should return false");
    }

    @Test
    void removeTypeMismatch_throwsClassCastException() {
        // Arrange
        set.add("string");
        // Act & Assert
        assertThrows(ClassCastException.class, () -> set.remove(42), "Removing an element of an incompatible type should throw ClassCastException");
    }

    @Test
    void removeFromUnmodifiableUnderlyingSet_throwsUnsupportedOperationException() throws Exception {
        // Create a normal ConcurrentSkipListSet and wrap it as unmodifiable
        ConcurrentSkipListSet<Object> backing = new ConcurrentSkipListSet<>();
        backing.add("anyElement");
        NavigableSet<Object> unmodifiable = Collections.unmodifiableNavigableSet(backing);
        // Inject the unmodifiable set into a new ConcurrentNavigableSetNullSafe instance via reflection
        ConcurrentNavigableSetNullSafe<String> unsafeSet = new ConcurrentNavigableSetNullSafe<>();
        Field internalField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalField.setAccessible(true);
        internalField.set(unsafeSet, unmodifiable);
        // Act & Assert
        assertThrows(UnsupportedOperationException.class, () -> unsafeSet.remove("anyElement"), "Removing from an unmodifiable underlying set should propagate UnsupportedOperationException");
    }

    @Test
    void removeWhenInternalSetIsNull_throwsNullPointerException() throws Exception {
        // Create a fresh instance
        ConcurrentNavigableSetNullSafe<String> brokenSet = new ConcurrentNavigableSetNullSafe<>();
        // Use reflection to nullify the internalSet field
        Field internalField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalField.setAccessible(true);
        internalField.set(brokenSet, null);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> brokenSet.remove("zeta"), "If internalSet is null, remove should throw NullPointerException");
    }

    @Test
    void removeElementWithEqualButDifferentInstance_returnsTrue() {
        // Arrange
        // distinct instance with same content
        set.add(new String("epsilon"));
        assertTrue(set.contains("epsilon"));
        // Act – remove using another instance with the same content
        boolean result = set.remove(new String("epsilon"));
        // Assert
        assertTrue(result, "Removal should succeed based on equality, not identity");
        assertFalse(set.contains("epsilon"));
    }

    @Test
    void removeAfterPreviousRemoval_behavesIdempotently() {
        // Arrange
        set.add("delta");
        // first removal succeeds
        assertTrue(set.remove("delta"));
        // Act – second removal of the same element
        boolean secondResult = set.remove("delta");
        // Assert
        assertFalse(secondResult, "Second removal of the same element should return false");
        assertFalse(set.contains("delta"));
    }
}
