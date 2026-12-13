package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_remove_Test {

    /**
     * Set used for the default‑ordering tests
     */
    private NavigableSet<String> defaultSet;

    /**
     * Set used for the comparator‑ordering tests
     */
    private NavigableSet<String> comparatorSet;

    /**
     * Comparator that orders strings by length (null is treated as length 0)
     */
    private static final Comparator<String> LENGTH_COMPARATOR = Comparator.comparingInt(s -> s == null ? 0 : s.length());

    @BeforeEach
    void setupBeforeEach() {
        // fresh instances for every test method
        defaultSet = new ConcurrentNavigableSetNullSafe<>();
        comparatorSet = new ConcurrentNavigableSetNullSafe<>(LENGTH_COMPARATOR);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the sets – not strictly required but keeps the
        // test harness tidy if additional resources are added later.
        defaultSet.clear();
        comparatorSet.clear();
    }

    @Test
    @DisplayName("remove() returns true for an existing element and actually removes it")
    void testRemoveExistingElement() {
        // given
        defaultSet.add("apple");
        defaultSet.add("banana");
        defaultSet.add(null);
        assertEquals(3, defaultSet.size());
        // when
        boolean removed = defaultSet.remove("banana");
        // then
        assertTrue(removed, "remove should return true for an element that existed");
        assertEquals(2, defaultSet.size());
        assertFalse(defaultSet.contains("banana"));
        // ensure other elements are still present
        assertTrue(defaultSet.contains("apple"));
        assertTrue(defaultSet.contains(null));
    }

    @Test
    @DisplayName("remove() returns true for null when null is present")
    void testRemoveNullElement() {
        // given
        defaultSet.add("apple");
        defaultSet.add(null);
        assertTrue(defaultSet.contains(null));
        assertEquals(2, defaultSet.size());
        // when
        boolean removed = defaultSet.remove(null);
        // then
        assertTrue(removed, "remove should return true when null is present");
        assertEquals(1, defaultSet.size());
        assertFalse(defaultSet.contains(null));
        assertTrue(defaultSet.contains("apple"));
    }

    @Test
    @DisplayName("remove() returns false for a non‑existent element")
    void testRemoveNonExistentElement() {
        // given
        defaultSet.add("apple");
        defaultSet.add("banana");
        assertEquals(2, defaultSet.size());
        // when
        boolean removed = defaultSet.remove("cherry");
        // then
        assertFalse(removed, "remove should return false when element is not present");
        assertEquals(2, defaultSet.size());
        assertTrue(defaultSet.containsAll(Arrays.asList("apple", "banana")));
    }

    @Test
    @DisplayName("remove() on an empty set returns false")
    void testRemoveFromEmptySet() {
        // given: defaultSet is empty
        assertTrue(defaultSet.isEmpty());
        // when
        boolean removed = defaultSet.remove("anything");
        // then
        assertFalse(removed);
    }

    @Test
    @DisplayName("remove() works correctly when a custom comparator is used")
    void testRemoveWithComparator() {
        // given
        // length 4
        comparatorSet.add("kiwi");
        // length 5
        comparatorSet.add("apple");
        // length 6
        comparatorSet.add("banana");
        // length 0
        comparatorSet.add(null);
        assertEquals(4, comparatorSet.size());
        // when – remove the element with length 5
        boolean removed = comparatorSet.remove("apple");
        // then
        assertTrue(removed);
        assertEquals(3, comparatorSet.size());
        assertFalse(comparatorSet.contains("apple"));
        // iterator order should reflect the comparator (null, kiwi, banana)
        Iterator<String> it = comparatorSet.iterator();
        // null (length 0)
        assertNull(it.next());
        // length 4
        assertEquals("kiwi", it.next());
        // length 6
        assertEquals("banana", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    @DisplayName("remove() correctly removes null when comparator treats null as smallest")
    void testRemoveNullWithComparator() {
        // given
        comparatorSet.add(null);
        comparatorSet.add("a");
        comparatorSet.add("ab");
        assertTrue(comparatorSet.contains(null));
        assertEquals(3, comparatorSet.size());
        // when
        boolean removed = comparatorSet.remove(null);
        // then
        assertTrue(removed);
        assertEquals(2, comparatorSet.size());
        assertFalse(comparatorSet.contains(null));
        // iterator order should now start with the shortest non‑null element
        Iterator<String> it = comparatorSet.iterator();
        assertEquals("a", it.next());
        assertEquals("ab", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    @DisplayName("remove() is idempotent – removing the same element twice")
    void testRemoveIdempotent() {
        // given
        defaultSet.add("apple");
        assertTrue(defaultSet.remove("apple"));
        assertFalse(defaultSet.contains("apple"));
        // when – second removal attempt
        boolean secondRemoval = defaultSet.remove("apple");
        // then
        assertFalse(secondRemoval, "second removal of the same element should return false");
        assertTrue(defaultSet.isEmpty());
    }

    @Test
    @DisplayName("remove() does not affect ordering of remaining elements")
    void testRemoveDoesNotDisturbOrder() {
        // given
        defaultSet.add("apple");
        defaultSet.add("banana");
        defaultSet.add("cherry");
        defaultSet.add(null);
        // natural ordering puts null last
        List<String> expectedOrder = Arrays.asList("apple", "banana", "cherry", null);
        assertIterableEquals(expectedOrder, defaultSet);
        // when
        defaultSet.remove("banana");
        // then – remaining elements keep their natural order
        List<String> afterRemoval = Arrays.asList("apple", "cherry", null);
        assertIterableEquals(afterRemoval, defaultSet);
    }

    @Test
    @DisplayName("remove() returns false when null is absent")
    void testRemoveNullWhenAbsent() {
        // given: set contains non‑null elements only
        defaultSet.add("alpha");
        defaultSet.add("beta");
        assertFalse(defaultSet.contains(null));
        assertEquals(2, defaultSet.size());
        // when
        boolean removed = defaultSet.remove(null);
        // then
        assertFalse(removed, "remove should return false when null is not present");
        assertEquals(2, defaultSet.size());
        assertTrue(defaultSet.containsAll(Arrays.asList("alpha", "beta")));
    }

    @Test
    @DisplayName("remove() throws ClassCastException for incompatible type")
    void testRemoveIncompatibleType() {
        // given
        defaultSet.add("string");
        // when / then
        assertThrows(ClassCastException.class, // 123 is an Integer, not a String
        () -> defaultSet.remove(123), "Removing an element of a different generic type should throw ClassCastException");
        // Ensure the original element is still present
        assertTrue(defaultSet.contains("string"));
    }

    @Test
    @DisplayName("remove() succeeds when a different String instance with same content is passed")
    void testRemoveEqualButDifferentInstance() {
        // given
        // added via literal
        defaultSet.add("epsilon");
        assertTrue(defaultSet.contains("epsilon"));
        // distinct object, same value
        String otherInstance = new String("epsilon");
        // when
        boolean removed = defaultSet.remove(otherInstance);
        // then
        assertTrue(removed, "remove should succeed for an equal but different instance");
        assertFalse(defaultSet.contains("epsilon"));
        assertTrue(defaultSet.isEmpty());
    }
}
