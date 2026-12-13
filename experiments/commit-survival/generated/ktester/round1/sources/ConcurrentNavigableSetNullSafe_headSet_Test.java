package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

class ConcurrentNavigableSetNullSafe_headSet_Test {

    private NavigableSet<String> original;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh set for each test case (string based – used by the original tests)
        original = new ConcurrentNavigableSetNullSafe<>();
        original.add("apple");
        original.add("banana");
        original.add("cherry");
        // null is allowed and is ordered after non‑null values
        original.add(null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference for GC
        original = null;
    }

    private static Stream<Arguments> provideBasicHeadSetScenarios() {
        return Stream.of(// inclusive = true, toElement = 3 → [1,2,3]
        Arguments.of(3, true, Arrays.asList(1, 2, 3)), // inclusive = false, toElement = 3 → [1,2]
        Arguments.of(3, false, Arrays.asList(1, 2)));
    }

    @Test
    void headSetExclusive_nonNullBound() {
        // toElement = "banana", inclusive = false  → elements < "banana"
        NavigableSet<String> head = original.headSet("banana", false);
        assertNotNull(head);
        assertEquals(1, head.size());
        assertTrue(head.contains("apple"));
        assertFalse(head.contains("banana"));
        assertFalse(head.contains("cherry"));
        assertFalse(head.contains(null));
        // Verify ordering (natural order)
        Iterator<String> it = head.iterator();
        assertEquals("apple", it.next());
        assertFalse(it.hasNext());
        // The returned set should be a ConcurrentNavigableSetNullSafe instance
        assertTrue(head instanceof ConcurrentNavigableSetNullSafe);
    }

    @Test
    void headSetInclusive_nonNullBound() {
        // toElement = "banana", inclusive = true  → elements ≤ "banana"
        NavigableSet<String> head = original.headSet("banana", true);
        assertNotNull(head);
        assertEquals(2, head.size());
        assertTrue(head.containsAll(Arrays.asList("apple", "banana")));
        assertFalse(head.contains("cherry"));
        assertFalse(head.contains(null));
        // Verify ordering
        Iterator<String> it = head.iterator();
        assertEquals("apple", it.next());
        assertEquals("banana", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void headSetInclusive_nullBound() {
        // toElement = null, inclusive = true  → all elements (null is the greatest)
        NavigableSet<String> head = original.headSet(null, true);
        assertNotNull(head);
        assertEquals(4, head.size());
        assertTrue(head.containsAll(Arrays.asList("apple", "banana", "cherry", null)));
        // Verify ordering – null appears last
        Iterator<String> it = head.iterator();
        assertEquals("apple", it.next());
        assertEquals("banana", it.next());
        assertEquals("cherry", it.next());
        assertEquals(null, it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void headSetExclusive_nullBound() {
        // toElement = null, inclusive = false  → all non‑null elements
        NavigableSet<String> head = original.headSet(null, false);
        assertNotNull(head);
        assertEquals(3, head.size());
        assertTrue(head.containsAll(Arrays.asList("apple", "banana", "cherry")));
        assertFalse(head.contains(null));
        // Verify ordering – null is omitted
        Iterator<String> it = head.iterator();
        assertEquals("apple", it.next());
        assertEquals("banana", it.next());
        assertEquals("cherry", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void headSetReflectsChangesInOriginal() {
        // Obtain a headSet view (exclusive) and modify it
        NavigableSet<String> head = original.headSet("cherry", false);
        // "avocado" < "cherry"
        assertTrue(head.add("avocado"));
        // The addition should be visible in the original set
        assertTrue(original.contains("avocado"));
        assertEquals(5, original.size());
        // Removing via the headSet should also affect the original
        assertTrue(head.remove("banana"));
        assertFalse(original.contains("banana"));
        assertEquals(4, original.size());
    }

    @Test
    void headSetPreservesComparator() {
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> setWithComparator = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        setWithComparator.addAll(Arrays.asList("a", "bb", "ccc", null));
        // all non‑null elements
        NavigableSet<String> head = setWithComparator.headSet(null, false);
        assertNotNull(head);
        assertEquals(3, head.size());
        // Verify that the comparator of the head set is the same as the original
        assertEquals(lengthComparator, head.comparator());
    }

    /**
     * Parameterized test covering the basic inclusive and exclusive scenarios
     * on an integer set {@code [1,2,3,4,5]}.
     */
    @ParameterizedTest(name = "{index} ⇒ toElement={0}, inclusive={1}, expected={2}")
    @MethodSource("provideBasicHeadSetScenarios")
    void headSetBasicScenarios(Integer toElement, boolean inclusive, List<Integer> expected) {
        NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        intSet.addAll(Arrays.asList(1, 2, 3, 4, 5));
        NavigableSet<Integer> head = intSet.headSet(toElement, inclusive);
        assertNotNull(head);
        assertEquals(expected.size(), head.size());
        assertEquals(expected, new ArrayList<>(head));
    }

    /**
     * Verifies that passing {@code null} as the bound throws a {@link NullPointerException}.
     * The implementation of {@code maskNull} does not accept {@code null} for the bound,
     * therefore the underlying {@code internalSet.headSet(null, …)} should raise NPE.
     */
    @Test
    void headSetNullBoundThrowsNPE() {
        NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        intSet.addAll(Arrays.asList(1, 2, 3));
        // inclusive = true
        assertThrows(NullPointerException.class, () -> intSet.headSet(null, true));
        // inclusive = false
        assertThrows(NullPointerException.class, () -> intSet.headSet(null, false));
    }

    /**
     * Verifies that using a bound of an incompatible type results in a {@link ClassCastException}.
     */
    @Test
    void headSetIncompatibleElementTypeThrowsCCE() {
        NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        intSet.addAll(Arrays.asList(1, 2, 3, 4, 5));
        // String as bound
        assertThrows(ClassCastException.class, () -> ((NavigableSet) intSet).headSet("string", true));
        // Double as bound
        assertThrows(ClassCastException.class, () -> ((NavigableSet) intSet).headSet(3.14, false));
    }

    /**
     * Forces the private {@code internalSet} field to {@code null} via reflection and
     * verifies that calling {@code headSet} results in a {@link NullPointerException}.
     */
    @Test
    void headSetWhenInternalSetIsNullThrowsNPE() throws Exception {
        // Create a normal set with a few elements
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 2, 3));
        // Use reflection to nullify the private field 'internalSet'
        Field internalSetField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalSetField.setAccessible(true);
        internalSetField.set(set, null);
        // Now invoking headSet should throw NPE because the delegate is missing
        assertThrows(NullPointerException.class, () -> set.headSet(2, true));
    }
}
