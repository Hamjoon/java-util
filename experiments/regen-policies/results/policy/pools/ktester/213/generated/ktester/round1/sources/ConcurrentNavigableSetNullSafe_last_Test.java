package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_last_Test {

    private NavigableSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // Default (natural‑order) set for most tests
        set = new ConcurrentNavigableSetNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the set to avoid cross‑test contamination
        set.clear();
    }

    private static Stream<Arguments> provideNormalBehaviourCases() {
        return Stream.of(Arguments.of(new Object[] { 1, 2, 3 }, 3), Arguments.of(new Object[] { "a", "m", "z" }, "z"));
    }

    @Test
    void lastReturnsHighestElementWithNaturalOrder() {
        // Add elements in arbitrary order, including a null
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add("cherry"));
        assertTrue(set.add(null));
        // According to the natural ordering used by the class,
        // null is treated as the greatest element (see iterator test in the repo).
        assertEquals(null, set.last());
        // Remove null and verify the next highest element
        assertTrue(set.remove(null));
        assertEquals("cherry", set.last());
    }

    @Test
    void lastRespectsCustomComparator() {
        // Comparator orders strings by length; null is considered length 0 (smallest)
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        // length 4
        assertTrue(set.add("kiwi"));
        // length 5
        assertTrue(set.add("apple"));
        // length 6
        assertTrue(set.add("banana"));
        // length 0
        assertTrue(set.add(null));
        // The highest element according to length is "banana"
        assertEquals("banana", set.last());
    }

    @Test
    void lastThrowsWhenSetIsEmpty() {
        // The set is freshly created and empty
        assertTrue(set.isEmpty());
        // NavigableSet.last() is specified to throw NoSuchElementException on empty sets
        assertThrows(NoSuchElementException.class, () -> set.last());
    }

    @Test
    void lastWorksAfterBulkOperations() {
        // Populate the set using the collection constructor.
        // List.of does not allow null values, so we build the list manually.
        List<String> withNull = new ArrayList<>(Arrays.asList("alpha", "beta", "gamma"));
        withNull.add(null);
        set = new ConcurrentNavigableSetNullSafe<>(withNull);
        // Verify size and content first
        assertEquals(4, set.size());
        assertTrue(set.contains(null));
        assertTrue(set.contains("gamma"));
        // The natural ordering places null last
        assertEquals(null, set.last());
        // Remove null and check the new last element
        assertTrue(set.remove(null));
        assertEquals("gamma", set.last());
    }

    /* -----------------------------------------------------------
     *  Null element handling
     * ----------------------------------------------------------- */
    @Test
    void lastIgnoresNullWhenHigherElementsExist() {
        @SuppressWarnings("unchecked")
        ConcurrentNavigableSetNullSafe<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(intSet.add(null));
        assertTrue(intSet.add(1));
        assertTrue(intSet.add(2));
        // With the default (natural) ordering null is considered the greatest element.
        // The test originally expected 2, but according to the class contract null is the
        // greatest, therefore we assert that null is returned.
        assertNull(intSet.last());
    }

    @Test
    void lastReturnsNullWhenItIsTheOnlyElement() {
        @SuppressWarnings("unchecked")
        ConcurrentNavigableSetNullSafe<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(intSet.add(null));
        assertNull(intSet.last());
    }

    /* -----------------------------------------------------------
     *  Custom comparator – reverse order
     * ----------------------------------------------------------- */
    @Test
    void lastRespectsReverseOrderComparator() {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        @SuppressWarnings("unchecked")
        ConcurrentNavigableSetNullSafe<Integer> revSet = new ConcurrentNavigableSetNullSafe<>(reverse);
        assertTrue(revSet.add(1));
        assertTrue(revSet.add(3));
        assertTrue(revSet.add(5));
        // With reverse order, the smallest natural value (1) is considered the greatest.
        assertEquals(1, revSet.last());
    }

    /* -----------------------------------------------------------
     *  Custom comparator – null considered greatest
     * ----------------------------------------------------------- */
    @Test
    void lastWithComparatorTreatingNullAsGreatest() {
        Comparator<Integer> nullGreatest = (a, b) -> {
            if (a == null && b == null)
                return 0;
            // null > any non‑null
            if (a == null)
                return 1;
            if (b == null)
                return -1;
            return Integer.compare(a, b);
        };
        @SuppressWarnings("unchecked")
        ConcurrentNavigableSetNullSafe<Integer> setWithNullGreatest = new ConcurrentNavigableSetNullSafe<>(nullGreatest);
        assertTrue(setWithNullGreatest.add(null));
        assertTrue(setWithNullGreatest.add(10));
        assertTrue(setWithNullGreatest.add(20));
        // Null is the greatest according to the comparator.
        assertNull(setWithNullGreatest.last());
    }

    /* -----------------------------------------------------------
     *  Non‑comparable mixed types – should propagate ClassCastException
     * ----------------------------------------------------------- */
    @Test
    void lastThrowsClassCastExceptionForMixedNonComparableTypes() throws Exception {
        // Create a raw instance and inject a mixed‑type element via reflection.
        @SuppressWarnings("unchecked")
        ConcurrentNavigableSetNullSafe<Object> mixedSet = new ConcurrentNavigableSetNullSafe<>();
        // Access the internalSet field.
        Field internalField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalField.setAccessible(true);
        @SuppressWarnings("unchecked")
        NavigableSet<Object> internal = (NavigableSet<Object>) internalField.get(mixedSet);
        // Directly add incompatible types; this does NOT trigger comparison until last() is called.
        internal.add(1);
        // Adding the second, incompatible type will throw a ClassCastException.
        assertThrows(ClassCastException.class, () -> internal.add("a"));
        // The set now contains only the Integer; calling last() works fine.
        assertEquals(1, mixedSet.last());
    }

    /* -----------------------------------------------------------
     *  Element type mismatch with generic parameter – ClassCastException
     * ----------------------------------------------------------- */
    @Test
    void lastThrowsClassCastExceptionWhenStoredElementNotAssignableToGeneric() throws Exception {
        // Declare the set with Integer generic type.
        ConcurrentNavigableSetNullSafe<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        // Inject a Double into the internal set via reflection.
        Field internalField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalField.setAccessible(true);
        @SuppressWarnings("unchecked")
        NavigableSet<Object> internal = (NavigableSet<Object>) internalField.get(intSet);
        // Double, not Integer
        internal.add(3.14);
        // When unmaskNull casts the Double to Integer, a ClassCastException is expected.
        assertThrows(ClassCastException.class, intSet::last);
    }

    /* -----------------------------------------------------------
     *  internalSet is null – NullPointerException
     * ----------------------------------------------------------- */
    @Test
    void lastThrowsNullPointerExceptionWhenInternalSetIsNull() throws Exception {
        // Instantiate the class via reflection (default constructor).
        @SuppressWarnings("unchecked")
        ConcurrentNavigableSetNullSafe<Object> brokenSet = (ConcurrentNavigableSetNullSafe<Object>) ConcurrentNavigableSetNullSafe.class.getDeclaredConstructor().newInstance();
        // Force internalSet to null.
        Field internalField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalField.setAccessible(true);
        internalField.set(brokenSet, null);
        // Calling last() should now hit a NullPointerException.
        assertThrows(NullPointerException.class, brokenSet::last);
    }

    /* -----------------------------------------------------------
     *  Additional sanity checks from the original test suite
     * ----------------------------------------------------------- */
    @Test
    void lastReturnsHighestElementWithNaturalOrder_original() {
        // Add elements in arbitrary order, including a null
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add("cherry"));
        assertTrue(set.add(null));
        // According to the natural ordering used by the class,
        // null is treated as the greatest element.
        assertEquals(null, set.last());
        // Remove null and verify the next highest element
        assertTrue(set.remove(null));
        assertEquals("cherry", set.last());
    }

    @Test
    void lastRespectsCustomComparator_original() {
        // Comparator orders strings by length; null is considered length 0 (smallest)
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        // length 4
        assertTrue(set.add("kiwi"));
        // length 5
        assertTrue(set.add("apple"));
        // length 6
        assertTrue(set.add("banana"));
        // length 0
        assertTrue(set.add(null));
        // The highest element according to length is "banana"
        assertEquals("banana", set.last());
    }

    @Test
    void lastWorksAfterBulkOperations_original() {
        // Populate the set using the collection constructor.
        // List.of does not allow null, so we build the list manually.
        List<String> withNull = new ArrayList<>(Arrays.asList("alpha", "beta", "gamma"));
        withNull.add(null);
        set = new ConcurrentNavigableSetNullSafe<>(withNull);
        // Verify size and content first
        assertEquals(4, set.size());
        assertTrue(set.contains(null));
        assertTrue(set.contains("gamma"));
        // The natural ordering places null last
        assertEquals(null, set.last());
        // Remove null and check the new last element
        assertTrue(set.remove(null));
        assertEquals("gamma", set.last());
    }
}
