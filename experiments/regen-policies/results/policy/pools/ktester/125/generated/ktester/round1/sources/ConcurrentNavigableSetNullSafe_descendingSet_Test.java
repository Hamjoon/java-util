package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_descendingSet_Test {

    private NavigableSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // Use the default (natural ordering) constructor for each test
        set = new ConcurrentNavigableSetNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the set to avoid any accidental cross‑test contamination
        set.clear();
    }

    @Test
    void descendingSetShouldReturnElementsInReverseNaturalOrder() {
        // Given: a set with natural ordering containing null
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add("cherry"));
        // null is allowed
        assertTrue(set.add(null));
        // When: obtaining the descending view
        NavigableSet<String> descending = set.descendingSet();
        // Then: iterator should return elements in reverse order, null being the greatest element
        Iterator<String> it = descending.iterator();
        // null is considered greater than any non‑null element
        assertEquals(null, it.next());
        assertEquals("cherry", it.next());
        assertEquals("banana", it.next());
        assertEquals("apple", it.next());
        assertFalse(it.hasNext());
        // The descending set should report the same size
        assertEquals(set.size(), descending.size());
        // And it should be a live view – removing from the descending set removes from the original
        assertTrue(descending.remove("banana"));
        assertFalse(set.contains("banana"));
        assertEquals(3, set.size());
    }

    @Test
    void descendingSetShouldRespectCustomComparator() {
        // Given: a set ordered by length (null considered length 0)
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> lengthSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        assertTrue(lengthSet.add(null));
        assertTrue(lengthSet.add("kiwi"));
        assertTrue(lengthSet.add("apple"));
        assertTrue(lengthSet.add("banana"));
        // When: obtaining the descending view
        NavigableSet<String> descending = lengthSet.descendingSet();
        // Then: iterator should return elements in reverse of the length order
        Iterator<String> it = descending.iterator();
        // longest
        assertEquals("banana", it.next());
        // next longest
        assertEquals("apple", it.next());
        // next
        assertEquals("kiwi", it.next());
        // shortest (null)
        assertEquals(null, it.next());
        assertFalse(it.hasNext());
        // Verify that navigation methods honor the reversed ordering
        // element just before "banana" in descending order
        assertEquals("apple", descending.lower("banana"));
        // element just after "apple" in descending order
        assertEquals("banana", descending.higher("apple"));
    }

    @Test
    void descendingSetIsLiveAndBidirectional() {
        // Given: a set with a few elements
        set.add("a");
        set.add("b");
        set.add("c");
        NavigableSet<String> descending = set.descendingSet();
        // When: we add a new element via the original set
        set.add("d");
        // Then: the descending view reflects the addition
        assertTrue(descending.contains("d"));
        // In descending order, the greatest element is first
        assertEquals("d", descending.first());
        // When: we add via the descending view
        descending.add("e");
        // Then: the original set also sees the new element
        assertTrue(set.contains("e"));
        // In natural order, "e" is the greatest
        assertEquals("e", set.last());
    }

    /**
     * Verify that the descending view returns a *different* instance,
     * but that both share the same underlying {@code internalSet} (as a
     * descending view of the original internal set).
     */
    @Test
    void descendingSetIsDistinctInstanceWithCorrectInternalSet() throws Exception {
        // Given a set with some elements
        set.add("x");
        set.add("y");
        set.add("z");
        // When we obtain the descending view
        NavigableSet<String> descending = set.descendingSet();
        // Then the view must be a different object
        assertNotSame(set, descending, "descendingSet() should return a new view instance");
        // Use reflection to fetch the private 'internalSet' field from both objects
        Field internalField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalField.setAccessible(true);
        @SuppressWarnings("unchecked")
        NavigableSet<Object> originalInternal = (NavigableSet<Object>) internalField.get(set);
        @SuppressWarnings("unchecked")
        NavigableSet<Object> descendingInternal = (NavigableSet<Object>) internalField.get(descending);
        // The descending internal set must be the descending view of the original internal set
        assertSame(originalInternal.descendingSet(), descendingInternal, "The descending view should wrap originalInternal.descendingSet()");
    }

    /**
     * The contract of {@link NavigableSet#descendingSet()} states that
     * {@code comparator()} of the descending view must impose the reverse
     * ordering of the original set's comparator (or {@code null} for natural order).
     *
     * This test checks that behaviour for both natural ordering and a custom comparator.
     */
    @ParameterizedTest
    @ValueSource(strings = { "natural", "custom" })
    void descendingSetComparatorBehaviour(String mode) {
        NavigableSet<String> original;
        Comparator<String> originalComparator = null;
        if ("custom".equals(mode)) {
            // Custom comparator: reverse alphabetical order (null is considered smallest)
            originalComparator = Comparator.nullsFirst(Comparator.reverseOrder());
            original = new ConcurrentNavigableSetNullSafe<>(originalComparator);
        } else {
            // Natural ordering (no comparator supplied)
            original = new ConcurrentNavigableSetNullSafe<>();
        }
        // Populate with distinct values (including null for the custom case)
        original.add("a");
        original.add("b");
        original.add("c");
        if (originalComparator != null) {
            original.add(null);
        }
        NavigableSet<String> descending = original.descendingSet();
        Comparator<? super String> descendingComparator = descending.comparator();
        if ("natural".equals(mode)) {
            // For natural ordering the descending set's comparator should be null
            assertNull(descendingComparator, "Descending view of a naturally ordered set should report a null comparator");
        } else {
            // For a custom comparator the descending comparator must reverse the original ordering
            assertNotNull(descendingComparator, "Descending comparator must not be null for custom ordering");
            // Verify a few pairwise comparisons are reversed
            List<String> sample = Arrays.asList(null, "c", "b", "a");
            for (int i = 0; i < sample.size(); i++) {
                for (int j = 0; j < sample.size(); j++) {
                    String x = sample.get(i);
                    String y = sample.get(j);
                    int originalResult = originalComparator.compare(x, y);
                    int descendingResult = descendingComparator.compare(x, y);
                    assertEquals(-originalResult, descendingResult, String.format("Comparator reversal failed for pair (%s, %s)", x, y));
                }
            }
        }
    }

    /**
     * Ensure that iterator remove on the descending view works correctly and
     * updates the original set. This also implicitly checks that the descending
     * view's iterator respects the reversed order.
     */
    @Test
    void iteratorRemoveFromDescendingViewAffectsOriginalSet() {
        // Given a set with known order
        set.add("one");
        set.add("two");
        set.add("three");
        NavigableSet<String> descending = set.descendingSet();
        // The iterator should start with the greatest element ("three")
        Iterator<String> it = descending.iterator();
        assertEquals("three", it.next());
        // Remove the element via iterator
        it.remove();
        // The original set must no longer contain the removed element
        assertFalse(set.contains("three"));
        assertEquals(2, set.size());
        // The descending view must also reflect the removal
        assertFalse(descending.contains("three"));
        assertEquals(2, descending.size());
        // Verify the new first element of the descending view
        assertEquals("two", descending.first());
    }
}
