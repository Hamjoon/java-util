package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_descendingKeySet_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test (String keys are used by the original tests)
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to aid GC; not strictly required
        map.clear();
    }

    // Example of a parameter source – not used currently but kept for future extensions.
    static Stream<Arguments> emptyMapProvider() {
        return Stream.of(Arguments.of(new ConcurrentNavigableMapNullSafe<Integer, Integer>()));
    }

    /**
     * Verify that {@code descendingKeySet()} returns a view whose iterator
     * yields keys in strict descending order, with a {@code null} key (if present)
     * appearing first according to the class contract.
     */
    @Test
    void testDescendingKeySetOrder() {
        // Arrange – insert keys in natural order and a null key
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // null is considered last in ascending order
        map.put(null, 99);
        // Act – obtain the descending key set
        NavigableSet<String> descendingKeys = map.descendingKeySet();
        // Assert – the iterator should produce null first, then c, b, a
        List<String> expectedOrder = Arrays.asList(null, "c", "b", "a");
        List<String> actualOrder = new ArrayList<>(descendingKeys);
        assertEquals(expectedOrder, actualOrder, "descendingKeySet should iterate null first followed by keys in reverse natural order");
        // Additional sanity checks
        assertTrue(descendingKeys.contains(null), "descending set must contain the null key");
        assertEquals(4, descendingKeys.size(), "descending set size must match map size");
    }

    /**
     * Ensure that modifications performed through the descending key set view
     * are reflected in the underlying map.
     */
    @Test
    void testDescendingKeySetModificationReflectsInMap() {
        // Arrange
        map.put("x", 10);
        map.put("y", 20);
        map.put(null, 0);
        NavigableSet<String> descendingKeys = map.descendingKeySet();
        // Act – remove the first element (which should be the null key)
        boolean removed = descendingKeys.remove(null);
        // Assert
        assertTrue(removed, "Removing null via descendingKeySet should succeed");
        assertFalse(map.containsKey(null), "Underlying map must no longer contain the null key");
        assertEquals(2, map.size(), "Map size should decrease after removal through view");
        // Verify remaining order
        // descending order without null
        List<String> expected = Arrays.asList("y", "x");
        assertEquals(expected, new ArrayList<>(descendingKeys), "Remaining keys should be in descending order after removal");
    }

    /**
     * Verify that the descending key set is a live view: changes to the map are
     * immediately visible in the set.
     */
    @Test
    void testDescendingKeySetReflectsMapChanges() {
        // Arrange
        map.put("m", 1);
        map.put("n", 2);
        NavigableSet<String> descendingKeys = map.descendingKeySet();
        // Act – add a new entry directly to the map
        map.put(null, 5);
        // Assert – the descending set should now contain the null key as the first element
        List<String> expected = Arrays.asList(null, "n", "m");
        assertEquals(expected, new ArrayList<>(descendingKeys), "descendingKeySet must reflect newly added null key at the beginning");
    }

    /**
     * Group: descendingKeySet – empty map returns an empty set.
     */
    @Test
    void descendingKeySet_emptyMap() {
        NavigableSet<Integer> set = new ConcurrentNavigableMapNullSafe<Integer, Integer>().descendingKeySet();
        assertTrue(set.isEmpty(), "Empty map should produce an empty descendingKeySet");
    }

    /**
     * Group: descendingKeySet – natural integer ordering, verify reverse order.
     */
    @Test
    void descendingKeySet_naturalOrder() {
        ConcurrentNavigableMapNullSafe<Integer, Integer> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, 1);
        intMap.put(2, 2);
        intMap.put(3, 3);
        NavigableSet<Integer> set = intMap.descendingKeySet();
        assertEquals(Arrays.asList(3, 2, 1), new ArrayList<>(set), "descendingKeySet should return keys in reverse natural order");
    }

    /**
     * Group: descendingKeySet – custom comparator that already orders descending.
     * The descending view should therefore present the keys in ascending order.
     */
    @Test
    void descendingKeySet_customComparatorDesc() {
        Comparator<Integer> descendingComparator = Collections.reverseOrder();
        ConcurrentNavigableMapNullSafe<Integer, Integer> intMap = new ConcurrentNavigableMapNullSafe<>(descendingComparator);
        intMap.put(1, 1);
        intMap.put(2, 2);
        intMap.put(3, 3);
        NavigableSet<Integer> set = intMap.descendingKeySet();
        assertEquals(Arrays.asList(1, 2, 3), new ArrayList<>(set), "When the map comparator is descending, descendingKeySet should appear ascending");
    }

    /**
     * Group: descendingKeySet – live view after adding a new element.
     */
    @Test
    void descendingKeySet_liveViewAfterAdd() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        intMap.put(3, "three");
        NavigableSet<Integer> set = intMap.descendingKeySet();
        // Add a new entry after obtaining the view
        intMap.put(5, "five");
        assertEquals(Arrays.asList(5, 3, 2, 1), new ArrayList<>(set), "The descending set must reflect newly added keys immediately");
    }

    /**
     * Group: descendingKeySet – removal through the view.
     */
    @Test
    void descendingKeySet_removeThroughView() {
        ConcurrentNavigableMapNullSafe<Integer, Integer> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, 1);
        intMap.put(2, 2);
        intMap.put(3, 3);
        NavigableSet<Integer> set = intMap.descendingKeySet();
        assertTrue(set.remove(1), "remove(1) via descendingKeySet should succeed");
        assertEquals(Arrays.asList(3, 2), new ArrayList<>(set));
        assertFalse(intMap.containsKey(1), "Underlying map must no longer contain the removed key");
    }

    /**
     * Group: descendingKeySet – null‑key handling.
     */
    @Test
    void descendingKeySet_nullKeyHandling() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(null, "nullVal");
        intMap.put(1, "one");
        intMap.put(2, "two");
        NavigableSet<Integer> set = intMap.descendingKeySet();
        assertEquals(Arrays.asList(null, 2, 1), new ArrayList<>(set), "null key should appear first in descending view");
    }

    /**
     * Group: descendingKeySet_singleElement – single entry map.
     */
    @Test
    void descendingKeySet_singleElement() {
        ConcurrentNavigableMapNullSafe<Integer, Integer> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(42, 420);
        NavigableSet<Integer> set = intMap.descendingKeySet();
        assertEquals(Collections.singletonList(42), new ArrayList<>(set));
    }

    /**
     * Group: descendingKeySet_reflectsMapRemoval – direct map removal.
     */
    @Test
    void descendingKeySet_reflectsMapRemoval() {
        ConcurrentNavigableMapNullSafe<Integer, Integer> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, 1);
        intMap.put(2, 2);
        intMap.put(3, 3);
        NavigableSet<Integer> set = intMap.descendingKeySet();
        intMap.remove(1);
        assertEquals(Arrays.asList(3, 2), new ArrayList<>(set), "descendingKeySet must reflect removal performed directly on the map");
    }

    /**
     * Group: descendingKeySet_iteratorRemove – iterator remove semantics.
     */
    @Test
    void descendingKeySet_iteratorRemove() {
        ConcurrentNavigableMapNullSafe<Integer, Integer> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, 1);
        intMap.put(2, 2);
        intMap.put(3, 3);
        NavigableSet<Integer> set = intMap.descendingKeySet();
        Iterator<Integer> it = set.iterator();
        assertEquals(3, it.next());
        // remove 3
        it.remove();
        assertEquals(Arrays.asList(2, 1), new ArrayList<>(set));
        assertFalse(intMap.containsKey(3));
        assertEquals(2, it.next());
        // remove 2
        it.remove();
        assertEquals(Collections.singletonList(1), new ArrayList<>(set));
        assertFalse(intMap.containsKey(2));
    }

    /**
     * Group: descendingKeySet_clear – clearing the view clears the map.
     */
    @Test
    void descendingKeySet_clear() {
        ConcurrentNavigableMapNullSafe<Integer, Integer> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, 1);
        intMap.put(2, 2);
        intMap.put(3, 3);
        NavigableSet<Integer> set = intMap.descendingKeySet();
        set.clear();
        assertTrue(set.isEmpty(), "Clearing the descendingKeySet should empty the set");
        assertTrue(intMap.isEmpty(), "Underlying map must also be empty after clear()");
    }

    /**
     * Group: descendingKeySet_containsNull – contains(null) works.
     */
    @Test
    void descendingKeySet_containsNull() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(null, "nullVal");
        intMap.put(1, "one");
        intMap.put(2, "two");
        NavigableSet<Integer> set = intMap.descendingKeySet();
        assertTrue(set.contains(null), "descendingKeySet should report containing the null key");
    }

    /**
     * Group: descendingKeySet_comparatorReversal – verify the set's comparator
     * is the reverse of the map's comparator.
     */
    @Test
    void descendingKeySet_comparatorReversal() {
        Comparator<Integer> natural = Comparator.naturalOrder();
        ConcurrentNavigableMapNullSafe<Integer, Integer> intMap = new ConcurrentNavigableMapNullSafe<>(natural);
        NavigableSet<Integer> set = intMap.descendingKeySet();
        Comparator<? super Integer> setComp = set.comparator();
        assertNotNull(setComp, "Comparator of descendingKeySet should not be null");
        // The reverse comparator created by Collections.reverseOrder() has the same runtime class
        assertEquals(Collections.reverseOrder().getClass(), setComp.getClass(), "Comparator should be the internal reverse comparator");
    }

    /**
     * Group: descendingKeySet_nullsFirstComparator – map uses nullsFirst().
     */
    @Test
    void descendingKeySet_nullsFirstComparator() {
        Comparator<Integer> nullsFirst = Comparator.nullsFirst(Integer::compareTo);
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>(nullsFirst);
        intMap.put(null, "null");
        intMap.put(1, "one");
        intMap.put(3, "three");
        intMap.put(5, "five");
        NavigableSet<Integer> set = intMap.descendingKeySet();
        assertEquals(Arrays.asList(null, 5, 3, 1), new ArrayList<>(set), "Descending view with nullsFirst comparator should place null first");
    }

    /**
     * Group: descendingKeySet_sizeConsistency – size must match map size.
     */
    @Test
    void descendingKeySet_sizeConsistency() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(null, "null");
        intMap.put(1, "one");
        intMap.put(2, "two");
        intMap.put(3, "three");
        intMap.put(4, "four");
        NavigableSet<Integer> set = intMap.descendingKeySet();
        assertEquals(5, set.size(), "Set size should equal map size");
        assertEquals(intMap.size(), set.size(), "Both sizes must be identical");
    }

    /**
     * Group: descendingKeySet_toArrayOrder – toArray respects descending order.
     */
    @Test
    void descendingKeySet_toArrayOrder() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(10, "ten");
        intMap.put(20, "twenty");
        intMap.put(30, "thirty");
        NavigableSet<Integer> set = intMap.descendingKeySet();
        Object[] array = set.toArray();
        assertArrayEquals(new Object[] { 30, 20, 10 }, array, "toArray() must return elements in descending order");
    }

    /**
     * Group: descendingKeySet_comparatorThrowsException – comparator throws during iteration.
     */
    @Test
    void descendingKeySet_comparatorThrowsException() {
        Comparator<Integer> flaky = (a, b) -> {
            if (a == 2 || b == 2) {
                throw new IllegalArgumentException("Comparator rejected value 2");
            }
            return Integer.compare(a, b);
        };
        ConcurrentNavigableMapNullSafe<Integer, Integer> intMap = new ConcurrentNavigableMapNullSafe<>(flaky);
        intMap.put(1, 1);
        intMap.put(2, 2);
        intMap.put(3, 3);
        NavigableSet<Integer> set = intMap.descendingKeySet();
        Iterator<Integer> it = set.iterator();
        // The first call to next() will need to compare 2 with other keys and should throw
        assertThrows(IllegalArgumentException.class, it::next, "Iterator should propagate IllegalArgumentException from comparator");
    }

    /**
     * Group: descendingKeySet_nullKeyWithNonNullComparator – natural order comparator does not accept null.
     */
    @Test
    void descendingKeySet_nullKeyWithNonNullComparator() {
        // does not allow null
        Comparator<Integer> natural = Comparator.naturalOrder();
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>(natural);
        intMap.put(null, "null");
        intMap.put(1, "one");
        NavigableSet<Integer> set = intMap.descendingKeySet();
        // contains(null) forces a comparison between null and a non‑null key
        assertThrows(NullPointerException.class, () -> set.contains(null), "Comparator that does not support null should cause NPE when contains(null) is called");
    }
}
