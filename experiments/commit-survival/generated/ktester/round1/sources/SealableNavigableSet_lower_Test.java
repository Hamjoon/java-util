package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SealableNavigableSet_lower_Test {

    private SealableNavigableSet<Integer> set;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    @BeforeEach
    void setupBeforeEach() {
        // default constructor used in the original test suite
        set = new SealableNavigableSet<>(sealedSupplier);
        // Populate the set with a known ordering and a null element
        set.add(null);
        set.add(10);
        set.add(20);
        set.add(30);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure each test starts with a fresh, un‑sealed state
        sealedState = false;
    }

    // ---------- basic behavior ----------
    private static Stream<Arguments> basicBehaviorProvider() {
        return Stream.of(Arguments.of(4, 3, "Set contains [1,3,5]; the greatest element less than 4 is 3."), Arguments.of(1, null, "1 is the smallest element in the set; there is no lower element, so null is returned."), Arguments.of(0, null, "All elements are greater than 0; lower should return null."), Arguments.of(6, 5, "6 is greater than the greatest element; lower returns the highest element 5."));
    }

    // ---------- empty set ----------
    private static Stream<Arguments> emptySetProvider() {
        return Stream.of(Arguments.of(5, null, "When the underlying set is empty, any call to lower should return null."), Arguments.of(null, null, "Calling lower(null) on an empty set should also return null (no elements to compare)."));
    }

    // ---------- custom comparator (nullsLast) ----------
    private static Stream<Arguments> nullsLastProvider() {
        return Stream.of(Arguments.of(null, 4, "Comparator orders null as the greatest element (nullsLast). lower(null) should return the greatest non‑null element, which is 4."), Arguments.of(3, 2, "With nullsLast comparator, lower(3) returns the greatest element strictly less than 3, i.e., 2."), Arguments.of(2, null, "lower(2) returns null because there is no element less than 2; null is considered greater, not less."));
    }

    // ---------- custom comparator (reverse order) ----------
    private static Stream<Arguments> reverseOrderProvider() {
        return Stream.of(Arguments.of(4, 5, "Set is ordered in descending natural order. The greatest element less than 4 (according to reverse comparator) is 5."), Arguments.of(5, null, "5 is the highest element in a descending set; there is no element lower than it, so null is returned."), Arguments.of(0, 1, "In descending order, lower(0) yields the element that would appear after 0, which is 1."));
    }

    // ---------- boundary integer values ----------
    private static Stream<Arguments> boundaryValuesProvider() {
        return Stream.of(Arguments.of(Integer.MAX_VALUE, 0, "Set contains Integer.MIN_VALUE, 0, Integer.MAX_VALUE. lower(Integer.MAX_VALUE) returns the greatest element less than MAX_VALUE, which is 0."), Arguments.of(Integer.MIN_VALUE, null, "lower(Integer.MIN_VALUE) returns null because there is no element smaller than the minimum value."), Arguments.of(-100, Integer.MIN_VALUE, "For e = -100, the greatest element less than -100 is Integer.MIN_VALUE."));
    }

    @Test
    void lowerReturnsGreatestElementLessThanGiven() {
        assertEquals(10, set.lower(20), "lower(20) should return 10");
        assertEquals(20, set.lower(25), "lower(25) should return 20");
        assertNull(set.lower(10), "lower(10) should return null because no element is less");
    }

    @Test
    void lowerHandlesNullElementCorrectly() {
        // The set contains a null element, which is considered the smallest.
        // According to TreeSet semantics, lower(null) throws NPE, but the
        // ConcurrentNavigableSetNullSafe implementation tolerates null.
        assertNull(set.lower(null), "lower(null) should return null when null is the smallest element");
    }

    @Test
    void lowerWorksWhenSetIsSealed() {
        // switch to sealed (read‑only) mode
        sealedState = true;
        assertDoesNotThrow(() -> {
            Integer result = set.lower(25);
            assertEquals(20, result);
        }, "lower should be callable even when the set is sealed");
    }

    @Test
    void lowerReturnsNullWhenSetIsEmpty() {
        // Clear the set (the view respects the sealed state, but we are unsealed)
        set.clear();
        assertTrue(set.isEmpty(), "Set should be empty after clear");
        assertNull(set.lower(10), "lower on an empty set must return null");
    }

    /* ----------------------------------------------------------------------
     * Helper to replace the private delegate NavigableSet (navSet) via reflection.
     * ---------------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private <E> SealableNavigableSet<E> createSetWithDelegate(NavigableSet<E> delegate) {
        SealableNavigableSet<E> wrapper = new SealableNavigableSet<>(sealedSupplier);
        try {
            Field f = SealableNavigableSet.class.getDeclaredField("navSet");
            f.setAccessible(true);
            f.set(wrapper, delegate);
        } catch (Exception ex) {
            throw new RuntimeException("Failed to inject delegate set", ex);
        }
        return wrapper;
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("basicBehaviorProvider")
    void lowerBasicBehavior(Integer query, Integer expected, String description) {
        // set = [1,3,5]
        NavigableSet<Integer> delegate = new TreeSet<>(Arrays.asList(1, 3, 5));
        SealableNavigableSet<Integer> s = createSetWithDelegate(delegate);
        assertEquals(expected, s.lower(query), description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("emptySetProvider")
    void lowerEmptySet(Integer query, Integer expected, String description) {
        NavigableSet<Integer> delegate = new TreeSet<>();
        SealableNavigableSet<Integer> s = createSetWithDelegate(delegate);
        assertEquals(expected, s.lower(query), description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("nullsLastProvider")
    void lowerCustomComparatorNullsLast(Integer query, Integer expected, String description) {
        Comparator<Integer> nullsLast = Comparator.nullsLast(Integer::compareTo);
        NavigableSet<Integer> delegate = new TreeSet<>(nullsLast);
        delegate.addAll(Arrays.asList(1, 2, 3, 4, null));
        SealableNavigableSet<Integer> s = createSetWithDelegate(delegate);
        assertEquals(expected, s.lower(query), description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("reverseOrderProvider")
    void lowerCustomComparatorReverse(Integer query, Integer expected, String description) {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        NavigableSet<Integer> delegate = new TreeSet<>(reverse);
        delegate.addAll(Arrays.asList(1, 2, 3, 4, 5));
        SealableNavigableSet<Integer> s = createSetWithDelegate(delegate);
        assertEquals(expected, s.lower(query), description);
    }

    // ---------- type mismatch ----------
    @Test
    void lowerTypeMismatchThrowsClassCastException() {
        // underlying set holds Integers
        NavigableSet<Integer> delegate = new TreeSet<>(Arrays.asList(1, 2, 3));
        SealableNavigableSet<Integer> s = createSetWithDelegate(delegate);
        assertThrows(ClassCastException.class, () -> s.lower((Integer) (Object) "string"), "Passing a String to a set of Integers should cause ClassCastException.");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("boundaryValuesProvider")
    void lowerBoundaryIntegerValues(Integer query, Integer expected, String description) {
        NavigableSet<Integer> delegate = new TreeSet<>(Arrays.asList(Integer.MIN_VALUE, 0, Integer.MAX_VALUE));
        SealableNavigableSet<Integer> s = createSetWithDelegate(delegate);
        assertEquals(expected, s.lower(query), description);
    }

    // ---------- null argument with natural ordering ----------
    @Test
    void lowerNullArgumentWithNaturalOrderingThrowsNPE() {
        NavigableSet<Integer> delegate = new TreeSet<>(Arrays.asList(1, 2, 3));
        SealableNavigableSet<Integer> s = createSetWithDelegate(delegate);
        assertThrows(NullPointerException.class, () -> s.lower(null), "Calling lower(null) on a naturally ordered set should throw NullPointerException.");
    }

    // ---------- null underlying set ----------
    @Test
    void lowerWithNullUnderlyingSetThrowsNPE() throws Exception {
        // Construct a normal wrapper then replace the delegate with null.
        SealableNavigableSet<Integer> s = new SealableNavigableSet<>(sealedSupplier);
        Field f = SealableNavigableSet.class.getDeclaredField("navSet");
        f.setAccessible(true);
        // force null delegate
        f.set(s, null);
        assertThrows(NullPointerException.class, () -> s.lower(10), "When the underlying NavigableSet is null, lower(e) should throw NullPointerException.");
    }

    // ---------- comparator throws exception ----------
    @Test
    void lowerWhenComparatorThrowsExceptionPropagates() {
        Comparator<Integer> exploding = (a, b) -> {
            if (Objects.equals(a, 5) || Objects.equals(b, 5)) {
                throw new IllegalArgumentException("Comparator refuses to compare value 5");
            }
            return Integer.compare(a, b);
        };
        NavigableSet<Integer> delegate = new TreeSet<>(exploding);
        delegate.addAll(Arrays.asList(1, 2, 3, 4, 5));
        SealableNavigableSet<Integer> s = createSetWithDelegate(delegate);
        assertThrows(IllegalArgumentException.class, () -> s.lower(5), "Comparator that throws should cause lower(5) to propagate IllegalArgumentException.");
    }
}
