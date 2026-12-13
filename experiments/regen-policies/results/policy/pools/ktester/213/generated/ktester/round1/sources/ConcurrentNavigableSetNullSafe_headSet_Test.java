package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;

class ConcurrentNavigableSetNullSafe_headSet_Test {

    private NavigableSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh set for each test
        set = new ConcurrentNavigableSetNullSafe<>();
        set.add("apple");
        set.add("banana");
        set.add("cherry");
        set.add(null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the set to help GC and avoid cross‑test contamination
        if (set != null) {
            set.clear();
        }
    }

    private static Stream<Arguments> normalBehaviorProvider() {
        return Stream.of(Arguments.of(3, true, List.of(1, 2, 3)), Arguments.of(3, false, List.of(1, 2)), Arguments.of(6, true, List.of(1, 2, 3, 4, 5)), Arguments.of(0, false, List.of()));
    }

    private static Stream<Arguments> nullElementAbsentProvider() {
        return Stream.of(Arguments.of(true), Arguments.of(false));
    }

    private static Stream<Arguments> boundaryProvider() {
        return Stream.of(Arguments.of(5, true, List.of(1, 2, 3, 4, 5)), Arguments.of(5, false, List.of(1, 2, 3, 4)), Arguments.of(1, false, List.of()), Arguments.of(1, true, List.of(1)));
    }

    private static Stream<Arguments> nullPresentProvider() {
        return Stream.of(// only the null sentinel
        Arguments.of(null, true, List.of((Integer) null)), Arguments.of(null, false, List.of()), Arguments.of(2, true, List.of((Integer) null, 1, 2)));
    }

    private static Stream<Arguments> descendingComparatorProvider() {
        return Stream.of(Arguments.of(3, true, List.of(5, 4, 3)), Arguments.of(3, false, List.of(5, 4)), Arguments.of(6, false, List.of()));
    }

    @Test
    void headSetExclusive() {
        NavigableSet<String> head = set.headSet("banana", false);
        assertNotNull(head);
        assertEquals(1, head.size());
        // Only "apple" should be present (null is ordered after non‑null elements)
        assertTrue(head.contains("apple"));
        assertFalse(head.contains("banana"));
        assertFalse(head.contains(null));
        // The view is backed by the original set – adding through the view reflects in the original
        assertTrue(head.add("avocado"));
        assertTrue(set.contains("avocado"));
    }

    @Test
    void headSetInclusive() {
        NavigableSet<String> head = set.headSet("banana", true);
        assertNotNull(head);
        assertEquals(2, head.size());
        assertTrue(head.contains("apple"));
        assertTrue(head.contains("banana"));
        assertFalse(head.contains(null));
    }

    @Test
    void headSetToNullInclusive() {
        NavigableSet<String> head = set.headSet(null, true);
        assertNotNull(head);
        // All elements, including the null sentinel, should be present
        assertEquals(4, head.size());
        assertTrue(head.contains("apple"));
        assertTrue(head.contains("banana"));
        assertTrue(head.contains("cherry"));
        assertTrue(head.contains(null));
    }

    @Test
    void headSetToNullExclusive() {
        NavigableSet<String> head = set.headSet(null, false);
        assertNotNull(head);
        // All non‑null elements should be present
        assertEquals(3, head.size());
        assertTrue(head.contains("apple"));
        assertTrue(head.contains("banana"));
        assertTrue(head.contains("cherry"));
        assertFalse(head.contains(null));
    }

    @Test
    void headSetWithComparatorInclusive() {
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> compSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        // length 4
        compSet.add("kiwi");
        // length 5
        compSet.add("apple");
        // length 6
        compSet.add("banana");
        // length 0 (sentinel)
        compSet.add(null);
        // Order: null, kiwi, apple, banana
        NavigableSet<String> head = compSet.headSet("banana", false);
        assertNotNull(head);
        assertEquals(3, head.size());
        assertTrue(head.contains(null));
        assertTrue(head.contains("kiwi"));
        assertTrue(head.contains("apple"));
        assertFalse(head.contains("banana"));
    }

    @Test
    void headSetModificationReflectsInOriginal() {
        NavigableSet<String> head = set.headSet("cherry", true);
        assertTrue(head.remove("banana"));
        assertFalse(set.contains("banana"));
        // apple, cherry (null is after cherry, not included)
        assertEquals(2, head.size());
    }

    /* ---------- Normal behavior with non‑null element ---------- */
    @ParameterizedTest(name = "[{index}] toElement={0}, inclusive={1} → {2}")
    @MethodSource("normalBehaviorProvider")
    void headSetNormalBehavior(Integer toElement, boolean inclusive, List<Integer> expected) {
        NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        // Populate {1,2,3,4,5}
        for (int i = 1; i <= 5; i++) intSet.add(i);
        NavigableSet<Integer> head = intSet.headSet(toElement, inclusive);
        assertIterableEquals(expected, head);
    }

    /* ---------- Null element handling (set does NOT contain null) ---------- */
    @ParameterizedTest(name = "[{index}] toElement=null, inclusive={1} → empty")
    @MethodSource("nullElementAbsentProvider")
    void headSetNullAbsent(boolean inclusive) {
        NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        // Populate {1,2,3}
        intSet.addAll(List.of(1, 2, 3));
        NavigableSet<Integer> head = intSet.headSet(null, inclusive);
        assertTrue(head.isEmpty(), "Result should be empty when the set has no null element");
    }

    /* ---------- Empty internal set ---------- */
    @Test
    void headSetOnEmptySet() {
        NavigableSet<Integer> empty = new ConcurrentNavigableSetNullSafe<>();
        NavigableSet<Integer> head = empty.headSet(10, true);
        assertTrue(head.isEmpty(), "headSet on an empty set must be empty");
    }

    /* ---------- Boundary conditions with extreme elements ---------- */
    @ParameterizedTest(name = "[{index}] toElement={0}, inclusive={1} → {2}")
    @MethodSource("boundaryProvider")
    void headSetBoundaryConditions(Integer toElement, boolean inclusive, List<Integer> expected) {
        NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        // Populate {1,2,3,4,5}
        for (int i = 1; i <= 5; i++) intSet.add(i);
        NavigableSet<Integer> head = intSet.headSet(toElement, inclusive);
        assertIterableEquals(expected, head);
    }

    /* ---------- Null element present in the set ---------- */
    @ParameterizedTest(name = "[{index}] toElement={0}, inclusive={1} → {2}")
    @MethodSource("nullPresentProvider")
    void headSetNullPresent(Object toElement, boolean inclusive, List<Integer> expected) {
        NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        // sentinel for null
        intSet.add(null);
        intSet.addAll(List.of(1, 2));
        @SuppressWarnings("unchecked")
        NavigableSet<Integer> head = intSet.headSet((Integer) toElement, inclusive);
        // Convert expected list that may contain null (represented by null)
        assertIterableEquals(expected, head);
    }

    /* ---------- Custom comparator ordering (descending) ---------- */
    @ParameterizedTest(name = "[{index}] toElement={0}, inclusive={1} → {2}")
    @MethodSource("descendingComparatorProvider")
    void headSetDescendingComparator(Integer toElement, boolean inclusive, List<Integer> expected) {
        Comparator<Integer> descending = Comparator.reverseOrder();
        NavigableSet<Integer> compSet = new ConcurrentNavigableSetNullSafe<>(descending);
        compSet.addAll(List.of(1, 2, 3, 4, 5));
        NavigableSet<Integer> head = compSet.headSet(toElement, inclusive);
        assertIterableEquals(expected, head);
    }

    /* ---------- Invalid element type handling ---------- */
    @Test
    void headSetInvalidElementType() {
        NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        intSet.addAll(List.of(1, 2, 3));
        assertThrows(ClassCastException.class, () -> intSet.headSet((Integer) (Object) "string", true), "Calling headSet with an incompatible element type must throw ClassCastException");
    }

    /* ---------- Null internal set handling (reflection) ---------- */
    @Test
    void headSetNullInternalSet() throws Exception {
        // Construct an instance via the default constructor
        ConcurrentNavigableSetNullSafe<Integer> broken = new ConcurrentNavigableSetNullSafe<>();
        // Use reflection to set the private field 'internalSet' to null
        Field internalField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalField.setAccessible(true);
        internalField.set(broken, null);
        assertThrows(NullPointerException.class, () -> broken.headSet(5, true), "If internalSet is null, headSet should throw NullPointerException");
    }

    /* ---------- Custom comparator sentinel incompatibility ---------- */
    @Test
    void headSetComparatorSentinelIncompatibility() {
        // Comparator that only knows how to compare Integer values (no handling for null sentinel)
        Comparator<Integer> intOnlyComparator = (a, b) -> {
            // Simulate a comparator that throws when either argument is null (sentinel is a non‑null object)
            if (a == null || b == null) {
                throw new ClassCastException("Cannot compare null sentinel with Integer");
            }
            return Integer.compare(a, b);
        };
        ConcurrentNavigableSetNullSafe<Integer> setWithBadComp = new ConcurrentNavigableSetNullSafe<>(intOnlyComparator);
        setWithBadComp.addAll(List.of(1, 2, 3));
        // sentinel
        setWithBadComp.add(null);
        assertThrows(ClassCastException.class, () -> setWithBadComp.headSet(null, true), "Comparator that cannot handle the sentinel should cause ClassCastException");
    }
}
