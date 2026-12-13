package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class SealableNavigableSet_headSet_Test {

    private SealableNavigableSet<Integer> set;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh set for each test – do not include null to keep ordering predictable
        set = new SealableNavigableSet<>(sealedSupplier);
        set.add(10);
        set.add(20);
        set.add(30);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset sealed state so that each test starts unsealed
        sealedState = false;
    }

    /**
     * Helper to create a SealableNavigableSet populated with the given elements.
     * Uses the default (unsealed) supplier.
     */
    private SealableNavigableSet<Integer> createIntegerSet(Integer... elements) {
        SealableNavigableSet<Integer> s = new SealableNavigableSet<>(sealedSupplier);
        for (Integer e : elements) {
            s.add(e);
        }
        return s;
    }

    /**
     * Helper to create a SealableNavigableSet with a custom comparator.
     */
    private <T> SealableNavigableSet<T> createSetWithComparator(Comparator<? super T> comparator, T... elements) {
        try {
            // The class provides a (Comparator, Supplier) constructor – use reflection to avoid compile‑time coupling.
            var ctor = SealableNavigableSet.class.getDeclaredConstructor(Comparator.class, Supplier.class);
            ctor.setAccessible(true);
            @SuppressWarnings("unchecked")
            SealableNavigableSet<T> set = (SealableNavigableSet<T>) ctor.newInstance(comparator, sealedSupplier);
            for (T e : elements) {
                set.add(e);
            }
            return set;
        } catch (Exception e) {
            throw new RuntimeException("Failed to instantiate SealableNavigableSet with comparator", e);
        }
    }

    @Test
    void testHeadSetExclusiveRange() {
        // headSet(E) delegates to headSet(E, false) – exclusive upper bound
        SortedSet<Integer> head = set.headSet(20);
        assertEquals(1, head.size(), "Head set should contain only elements < 20");
        assertTrue(head.contains(10), "Head set should contain 10");
        // Adding a value that is within the exclusive bound is allowed
        assertDoesNotThrow(() -> head.add(15));
        assertTrue(head.contains(15));
        assertEquals(2, head.size());
        // Adding the exact upper‑bound value should fail
        assertThrows(IllegalArgumentException.class, () -> head.add(20));
        // Adding a value below the lower bound (null is not present) is allowed
        assertDoesNotThrow(() -> head.add(5));
        assertTrue(head.contains(5));
        assertEquals(3, head.size());
        // Verify that changes are reflected in the backing set
        assertEquals(5, set.size(), "Original set should reflect additions made via headSet");
        assertTrue(set.contains(5));
        assertTrue(set.contains(15));
    }

    @Test
    void testHeadSetModificationWhenSealed() {
        SortedSet<Integer> head = set.headSet(20);
        // Seal the underlying set – view should become read‑only
        sealedState = true;
        // Reading is still allowed
        assertDoesNotThrow(() -> head.iterator().next());
        // Any mutating operation on the view must throw UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, () -> head.add(5));
        assertThrows(UnsupportedOperationException.class, head::clear);
        assertThrows(UnsupportedOperationException.class, () -> head.remove(10));
    }

    @Test
    void testHeadSetReflectsRemovalsFromBackingSet() {
        SortedSet<Integer> head = set.headSet(20);
        assertTrue(head.contains(10));
        // Remove element directly from the backing set
        assertTrue(set.remove(10));
        assertFalse(head.contains(10), "Head set view should no longer contain a removed element");
        assertEquals(0, head.size());
    }

    @ParameterizedTest(name = "headSet({0}) on {1}")
    @CsvSource({ // toElement, expectedElements (comma‑separated)
    "5, 1,2,3,4", "3, 1,2", "0, ", "10, 1,2,3,4,5,6,7,8,9" })
    void testBasicHeadSetExclusive(int toElement, String expectedCsv) {
        // Build a set containing 1..9
        SealableNavigableSet<Integer> intSet = createIntegerSet(1, 2, 3, 4, 5, 6, 7, 8, 9);
        SortedSet<Integer> head = intSet.headSet(toElement);
        // Parse expected elements
        Set<Integer> expected = new HashSet<>();
        if (!expectedCsv.isBlank()) {
            for (String part : expectedCsv.split(",")) {
                expected.add(Integer.valueOf(part.trim()));
            }
        }
        assertEquals(expected.size(), head.size(), "Unexpected size for headSet(" + toElement + ")");
        assertTrue(head.containsAll(expected), "headSet does not contain the expected elements for toElement=" + toElement);
        // Verify view semantics – modifications affect the backing set
        if (!expected.isEmpty()) {
            int newVal = Collections.max(expected) + 1;
            assertDoesNotThrow(() -> head.add(newVal));
            assertTrue(intSet.contains(newVal), "Backing set should reflect addition via view");
        }
    }

    @Test
    void testHeadSetOnEmptySet() {
        SealableNavigableSet<Integer> empty = new SealableNavigableSet<>(sealedSupplier);
        SortedSet<Integer> head = empty.headSet(5);
        assertTrue(head.isEmpty(), "headSet on an empty set must be empty");
    }

    @Test
    void testHeadSetNullArgument() {
        assertThrows(NullPointerException.class, () -> set.headSet(null));
    }

    @Test
    void testHeadSetWithIncompatibleType() {
        // The set holds Integer, passing a String should cause ClassCastException
        assertThrows(ClassCastException.class, () -> set.headSet((Integer) (Object) "A"));
    }

    @Test
    void testHeadSetWithComparatorThatCannotCompare() {
        // Comparator that throws IllegalArgumentException for any comparison
        Comparator<Integer> badComparator = (a, b) -> {
            throw new IllegalArgumentException("Comparator cannot compare");
        };
        SealableNavigableSet<Integer> badSet = createSetWithComparator(badComparator, 1, 2, 3);
        assertThrows(IllegalArgumentException.class, () -> badSet.headSet(2));
    }

    @Test
    void testViewReflectsAdditionsAndRemovals() {
        SealableNavigableSet<Integer> intSet = createIntegerSet(1, 2, 3, 4, 5, 6, 7, 8, 9);
        SortedSet<Integer> head = intSet.headSet(5);
        // add via backing set
        // 3 already present – add returns false, but we want a new element
        assertTrue(intSet.add(3));
        assertTrue(intSet.add(0));
        assertTrue(head.contains(0), "View should see element added directly to backing set");
        // remove via view
        assertTrue(head.remove(2));
        assertFalse(intSet.contains(2), "Backing set should reflect removal performed on view");
    }

    @Test
    void testHeadSetUpperBoundEqualsGreatestElement() {
        SealableNavigableSet<Integer> intSet = createIntegerSet(1, 2, 3, 4, 5, 6, 7, 8, 9);
        SortedSet<Integer> head = intSet.headSet(9);
        Set<Integer> expected = Set.of(1, 2, 3, 4, 5, 6, 7, 8);
        assertEquals(expected, new HashSet<>(head), "Elements less than 9 should be returned");
    }

    @Test
    void testHeadSetReturnedType() {
        SortedSet<Integer> head = set.headSet(20);
        assertTrue(head instanceof SortedSet, "Returned object must be a SortedSet");
        assertTrue(head instanceof NavigableSet, "Returned object must also implement NavigableSet");
    }

    @Test
    void testHeadSetBecomesEmptyAfterBackingClear() {
        SealableNavigableSet<Integer> intSet = createIntegerSet(1, 2, 3, 4, 5, 6);
        SortedSet<Integer> head = intSet.headSet(5);
        assertFalse(head.isEmpty(), "Pre‑condition: head set not empty");
        intSet.clear();
        assertTrue(head.isEmpty(), "Head set view must reflect clearing of the backing set");
    }

    @Test
    void testClearingHeadSetViewRemovesElementsFromBackingSet() {
        SealableNavigableSet<Integer> intSet = createIntegerSet(1, 2, 3, 4, 5, 6, 7, 8, 9);
        SortedSet<Integer> head = intSet.headSet(5);
        head.clear();
        // Elements <5 should be gone from the original set
        Set<Integer> expectedRemaining = Set.of(5, 6, 7, 8, 9);
        assertEquals(expectedRemaining, new HashSet<>(intSet), "Original set should retain only elements >= toElement after view.clear()");
    }

    @Test
    void testHeadSetWithStringElements() {
        SealableNavigableSet<String> strSet = new SealableNavigableSet<>(sealedSupplier);
        List<String> elems = List.of("a", "c", "e", "g", "i", "k", "m", "o", "q");
        elems.forEach(strSet::add);
        SortedSet<String> head = strSet.headSet("m");
        Set<String> expected = Set.of("a", "c", "e", "g", "i", "k");
        assertEquals(expected, new HashSet<>(head), "Strings less than \"m\" should be returned");
    }

    @Test
    void testHeadSetStringSmallestElement() {
        SealableNavigableSet<String> strSet = new SealableNavigableSet<>(sealedSupplier);
        List.of("a", "b", "c").forEach(strSet::add);
        SortedSet<String> head = strSet.headSet("a");
        assertTrue(head.isEmpty(), "No element is less than the smallest element");
    }

    @Test
    void testHeadSetWithReverseComparator() {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        SealableNavigableSet<Integer> revSet = createSetWithComparator(reverse, 1, 2, 3, 4, 5, 6, 7, 8, 9);
        SortedSet<Integer> head = revSet.headSet(5);
        // In reverse order, "less than" means greater than 5
        Set<Integer> expected = Set.of(9, 8, 7, 6);
        assertEquals(expected, new HashSet<>(head), "Reverse comparator should treat larger numbers as 'less'");
    }

    @Test
    void testHeadSetReverseComparatorUpperBoundLargerThanAny() {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        SealableNavigableSet<Integer> revSet = createSetWithComparator(reverse, 1, 2, 3, 4, 5, 6, 7, 8, 9);
        SortedSet<Integer> head = revSet.headSet(10);
        // All elements are considered less than 10 in reverse order
        Set<Integer> expected = Set.of(9, 8, 7, 6, 5, 4, 3, 2, 1);
        assertEquals(expected, new HashSet<>(head));
    }

    @Test
    void testHeadSetWithComparatorAllowingNull() {
        // Comparator that treats null as the smallest element
        Comparator<Integer> nullFriendly = (a, b) -> {
            if (a == null && b == null)
                return 0;
            if (a == null)
                return -1;
            if (b == null)
                return 1;
            return Integer.compare(a, b);
        };
        SealableNavigableSet<Integer> setWithNull = createSetWithComparator(nullFriendly, 1, 2, 3, 4, 5);
        // Adding null is allowed because comparator permits it
        assertDoesNotThrow(() -> setWithNull.add(null));
        // headSet(null) should be empty because nothing is less than null in this ordering
        SortedSet<Integer> head = setWithNull.headSet(null);
        assertTrue(head.isEmpty(), "When null is the smallest element, headSet(null) must be empty");
    }

    @Test
    void testHeadSetViewIsUnmodifiableWhenSealedBeforeCreation() {
        // Seal before creating the view
        sealedState = true;
        SortedSet<Integer> head = set.headSet(20);
        assertThrows(UnsupportedOperationException.class, () -> head.add(5));
        assertThrows(UnsupportedOperationException.class, head::clear);
        assertThrows(UnsupportedOperationException.class, () -> head.remove(10));
    }
}
