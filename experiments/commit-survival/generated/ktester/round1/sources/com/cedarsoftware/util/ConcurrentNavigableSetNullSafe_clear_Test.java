package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Comparator;
import java.util.Iterator;
import java.util.NavigableSet;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.concurrent.ConcurrentSkipListSet;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_clear_Test {

    /**
     * Set used in the tests – created fresh for each test method.
     */
    private NavigableSet<String> set;

    /**
     * Set created with a custom comparator – also cleared before each test.
     */
    private NavigableSet<String> comparatorSet;

    /**
     * A simple comparator that orders strings by length, treating {@code null} as the shortest.
     */
    private static final Comparator<String> LENGTH_COMPARATOR = Comparator.comparingInt(s -> s == null ? 0 : s.length());

    @BeforeEach
    void setupBeforeEach() {
        // Default‑ordering set.
        set = new ConcurrentNavigableSetNullSafe<>();
        // Comparator‑ordering set.
        comparatorSet = new ConcurrentNavigableSetNullSafe<>(LENGTH_COMPARATOR);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the sets to make sure no stray references survive.
        if (set != null) {
            set.clear();
        }
        if (comparatorSet != null) {
            comparatorSet.clear();
        }
    }

    @Test
    void clearOnEmptySetLeavesItEmpty() {
        assertTrue(set.isEmpty(), "Pre‑condition: newly created set must be empty");
        // method under test
        set.clear();
        assertTrue(set.isEmpty(), "Set should remain empty after clear()");
        assertEquals(0, set.size(), "Size must be zero after clear()");
        assertFalse(set.iterator().hasNext(), "Iterator must have no elements after clear()");
    }

    @Test
    void clearRemovesAllElementsIncludingNull() {
        // Populate the set with a mixture of values and a null.
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add(null));
        assertTrue(set.add("cherry"));
        assertEquals(4, set.size(), "Set should contain four elements before clear()");
        assertTrue(set.contains(null), "Set must contain null before clear()");
        // method under test
        set.clear();
        // Verify that the set is completely empty.
        assertTrue(set.isEmpty(), "Set must be empty after clear()");
        assertEquals(0, set.size(), "Size must be zero after clear()");
        assertFalse(set.contains("apple"));
        assertFalse(set.contains(null));
        // The iterator should be exhausted immediately.
        Iterator<String> it = set.iterator();
        assertFalse(it.hasNext(), "Iterator must be exhausted after clear()");
    }

    @Test
    void clearWorksWithCustomComparator() {
        // The comparator‑based set orders by length, null being the shortest.
        assertTrue(comparatorSet.add(null));
        assertTrue(comparatorSet.add("kiwi"));
        assertTrue(comparatorSet.add("apple"));
        assertTrue(comparatorSet.add("banana"));
        assertEquals(4, comparatorSet.size(), "Comparator set should contain four elements before clear()");
        assertTrue(comparatorSet.contains(null), "Comparator set must contain null before clear()");
        // method under test
        comparatorSet.clear();
        // After clear the set must behave like a freshly constructed comparator set.
        assertTrue(comparatorSet.isEmpty(), "Comparator set must be empty after clear()");
        assertEquals(0, comparatorSet.size(), "Size must be zero after clear()");
        assertFalse(comparatorSet.contains("kiwi"));
        assertFalse(comparatorSet.contains(null));
        // Iterator should have no elements.
        Iterator<String> it = comparatorSet.iterator();
        assertFalse(it.hasNext(), "Iterator must be exhausted after clear()");
    }

    @Test
    void clearDoesNotAffectSubSetViews() {
        // Create a base set with several elements including null.
        set.add("apple");
        set.add("banana");
        set.add("cherry");
        set.add(null);
        // Obtain a view that includes a subset of the elements.
        NavigableSet<String> subSet = set.subSet("banana", true, null, true);
        assertEquals(3, subSet.size(), "Sub‑set should initially contain three elements");
        // Clear the original set.
        set.clear();
        // Both the original set and the sub‑set view must now be empty.
        assertTrue(set.isEmpty(), "Original set must be empty after clear()");
        assertTrue(subSet.isEmpty(), "Sub‑set view must reflect the clear() operation");
        assertEquals(0, subSet.size(), "Sub‑set size must be zero after clear()");
    }

    /**
     * Simulates a corrupted instance where the internal {@code NavigableSet}
     * reference is {@code null}. The {@code clear()} method should throw a
     * {@link NullPointerException} because it attempts to invoke {@code clear()}
     * on a null reference.
     */
    @Test
    void clearThrowsNullPointerExceptionWhenInternalSetIsNull() throws Exception {
        // Create a normal instance first.
        ConcurrentNavigableSetNullSafe<String> corrupted = new ConcurrentNavigableSetNullSafe<>();
        // Use reflection to set the private final field {@code internalSet} to null.
        Field internalSetField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalSetField.setAccessible(true);
        internalSetField.set(corrupted, null);
        // Verify that calling clear() now results in NPE.
        assertThrows(NullPointerException.class, corrupted::clear, "clear() should throw NullPointerException when internalSet is null");
    }

    /**
     * Verifies that if the underlying {@code NavigableSet} is unmodifiable,
     * the {@code clear()} call propagates the {@link UnsupportedOperationException}
     * thrown by the delegate.
     */
    @Test
    void clearPropagatesUnsupportedOperationExceptionFromUnderlyingSet() throws Exception {
        // Build an unmodifiable NavigableSet.
        NavigableSet<Object> unmodifiable = Collections.unmodifiableNavigableSet(new ConcurrentSkipListSet<>());
        // Create a fresh instance and replace its internalSet with the unmodifiable one.
        ConcurrentNavigableSetNullSafe<String> wrapper = new ConcurrentNavigableSetNullSafe<>();
        Field internalSetField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalSetField.setAccessible(true);
        internalSetField.set(wrapper, unmodifiable);
        // The clear operation on an unmodifiable set throws UnsupportedOperationException.
        assertThrows(UnsupportedOperationException.class, wrapper::clear, "clear() should propagate UnsupportedOperationException from the underlying set");
    }
}
