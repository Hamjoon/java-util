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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SealableNavigableSet_ceiling_Test {

    private SealableNavigableSet<Integer> set;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh set for each test using the default constructor.
        // The underlying NavigableSet is a TreeSet (natural ordering).
        set = new SealableNavigableSet<>(sealedSupplier);
        // Populate with a known ordering – the default tests use these values.
        set.add(null);
        set.add(10);
        set.add(20);
        set.add(30);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference for GC – not strictly required but keeps symmetry with the template
        set = null;
    }

    // ---------- Group: Ceiling operation delegation ---------------------------
    private static Stream<Arguments> delegationCases() {
        return Stream.of(// element exists
        Arguments.of(5, 5, null, "Element 5 exists in the set {1,3,5,7}."), // next higher element
        Arguments.of(4, 5, null, "Element 4 not present, next higher is 5."), // greater than any element
        Arguments.of(8, null, null, "Element 8 greater than any element."), // null argument – TreeSet does not allow null keys
        Arguments.of(null, null, NullPointerException.class, "null argument should cause NPE."), // wrong type – ClassCastException
        Arguments.of("string", null, ClassCastException.class, "String argument should cause CCE."), // empty backing set – ceiling should return null for any non‑null element
        Arguments.of(1, null, null, "Empty set, any element returns null."));
    }

    // ---------- Group: Ceiling lower bound cases --------------------------------
    private static Stream<Arguments> lowerBoundCases() {
        return Stream.of(Arguments.of(0, 1, "Below minimum element, should return first element."), Arguments.of(-5, 1, "Negative far below minimum, should still return first element."), Arguments.of(1, 1, "Exact match with minimum element."));
    }

    // ---------- Group: Ceiling upper bound and interior cases --------------------
    private static Stream<Arguments> upperBoundCases() {
        return Stream.of(Arguments.of(6, 7, "Interior value, next higher is 7."), Arguments.of(7, 7, "Exact match with maximum element."), Arguments.of(9, null, "Value exceeds maximum, should return null."));
    }

    // ---------- Group: Ceiling with custom reverse comparator --------------------
    private static Stream<Arguments> reverseComparatorCases() {
        return Stream.of(Arguments.of(4, 3, "Reverse order {7,5,3,1}: ceiling of 4 is 3."), Arguments.of(8, null, "Reverse order: 8 greater than any element, returns null."), Arguments.of(null, null, NullPointerException.class, "null argument should propagate NPE."));
    }

    // ---------- Group: Ceiling with null‑allowing comparator --------------------
    private static Stream<Arguments> nullAllowingComparatorCases() {
        return Stream.of(Arguments.of(null, null, "Comparator treats null as smallest; ceiling(null) returns null."), Arguments.of(0, null, "With null as smallest, ceiling(0) returns null."));
    }

    // ---------- Group: Ceiling with comparator throwing IllegalArgumentException ----
    private static Stream<Arguments> throwingComparatorCases() {
        return Stream.of(Arguments.of(42, IllegalArgumentException.class, "Comparator throws for values >40."), Arguments.of(-1, -1, "Comparator works normally for -1."));
    }

    @Test
    void ceilingReturnsExactMatch() {
        assertEquals(20, set.ceiling(20), "Ceiling of an existing element should return the element itself");
    }

    @Test
    void ceilingReturnsNextHigherElement() {
        assertEquals(20, set.ceiling(15), "Ceiling should return the smallest element greater than the argument");
    }

    @Test
    void ceilingReturnsNullWhenNoHigherElement() {
        assertNull(set.ceiling(35), "Ceiling should return null when there is no element greater than or equal to the argument");
    }

    @Test
    void ceilingHandlesNullElement() {
        // The set contains a null element; ceiling(null) should return null (the null element itself)
        assertNull(set.ceiling(null), "Ceiling of null should return the null element if present");
    }

    @Test
    void ceilingWorksWhenSealed() {
        // switch to sealed (read‑only) mode
        sealedState = true;
        // Read operations must still be permitted
        assertDoesNotThrow(() -> {
            Integer result = set.ceiling(15);
            assertEquals(20, result);
        });
    }

    @Test
    void ceilingAfterModificationsAndSealing() {
        // Modify the set, then seal and call ceiling
        set.add(25);
        sealedState = true;
        assertEquals(25, set.ceiling(22), "Ceiling should reflect modifications made before sealing");
    }

    // ---------- Helper to inject a custom backing NavigableSet -----------------
    @SuppressWarnings("unchecked")
    private <T> SealableNavigableSet<T> createSealableSetWithBacking(NavigableSet<T> backing) throws Exception {
        SealableNavigableSet<T> s = new SealableNavigableSet<>(sealedSupplier);
        Field f = SealableNavigableSet.class.getDeclaredField("navSet");
        f.setAccessible(true);
        f.set(s, backing);
        return s;
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("delegationCases")
    void testCeilingOperationDelegation(Object input, Object expectedValue, Class<? extends Throwable> expectedException, String description) throws Exception {
        // Build the backing set according to the case requirements
        NavigableSet<Integer> backing;
        if (description.contains("Empty set")) {
            // empty
            backing = new TreeSet<>();
        } else {
            backing = new TreeSet<>(Arrays.asList(1, 3, 5, 7));
        }
        // Create SealableNavigableSet with the custom backing set
        SealableNavigableSet<Integer> s = createSealableSetWithBacking(backing);
        // Perform the call and assert
        if (expectedException != null) {
            assertThrows(expectedException, () -> s.ceiling((Integer) input));
        } else {
            assertEquals(expectedValue, s.ceiling((Integer) input));
        }
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("lowerBoundCases")
    void testCeilingLowerBound(Integer e, Integer expected, String description) throws Exception {
        NavigableSet<Integer> backing = new TreeSet<>(Arrays.asList(1, 3, 5, 7));
        SealableNavigableSet<Integer> s = createSealableSetWithBacking(backing);
        assertEquals(expected, s.ceiling(e), description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("upperBoundCases")
    void testCeilingUpperBound(Integer e, Integer expected, String description) throws Exception {
        NavigableSet<Integer> backing = new TreeSet<>(Arrays.asList(1, 3, 5, 7));
        SealableNavigableSet<Integer> s = createSealableSetWithBacking(backing);
        assertEquals(expected, s.ceiling(e), description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("reverseComparatorCases")
    void testCeilingReverseComparator(Object input, Object expected, Class<? extends Throwable> expectedException, String description) throws Exception {
        Comparator<Integer> reverse = Collections.reverseOrder();
        NavigableSet<Integer> backing = new TreeSet<>(reverse);
        // stored as 7,5,3,1 internally
        backing.addAll(Arrays.asList(1, 3, 5, 7));
        SealableNavigableSet<Integer> s = createSealableSetWithBacking(backing);
        if (expectedException != null) {
            assertThrows(expectedException, () -> s.ceiling((Integer) input));
        } else {
            assertEquals(expected, s.ceiling((Integer) input), description);
        }
    }

    // ---------- Group: Ceiling after mutation of the backing set -----------------
    @Test
    void testCeilingAfterRemoval() throws Exception {
        NavigableSet<Integer> backing = new TreeSet<>(Arrays.asList(1, 3, 5, 7));
        // Remove 5 before creating the SealableNavigableSet
        backing.remove(5);
        SealableNavigableSet<Integer> s = createSealableSetWithBacking(backing);
        assertEquals(7, s.ceiling(5), "After removing 5, ceiling(5) should be 7.");
    }

    @Test
    void testCeilingAfterAddition() throws Exception {
        NavigableSet<Integer> backing = new TreeSet<>(Arrays.asList(1, 3, 7));
        // Add 2 before creating the SealableNavigableSet
        backing.add(2);
        SealableNavigableSet<Integer> s = createSealableSetWithBacking(backing);
        assertEquals(2, s.ceiling(2), "After adding 2, ceiling(2) should return 2 itself.");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("nullAllowingComparatorCases")
    void testCeilingNullAllowingComparator(Object input, Object expected, String description) throws Exception {
        Comparator<Integer> nullFirst = (a, b) -> {
            if (a == null && b == null)
                return 0;
            if (a == null)
                return -1;
            if (b == null)
                return 1;
            return Integer.compare(a, b);
        };
        NavigableSet<Integer> backing = new TreeSet<>(nullFirst);
        backing.add(null);
        backing.add(1);
        SealableNavigableSet<Integer> s = createSealableSetWithBacking(backing);
        assertEquals(expected, s.ceiling((Integer) input), description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("throwingComparatorCases")
    void testCeilingComparatorThrows(Object input, Object expectedOrException, String description) throws Exception {
        Comparator<Integer> risky = (a, b) -> {
            if (a != null && a > 40)
                throw new IllegalArgumentException("Value > 40 not allowed");
            if (b != null && b > 40)
                throw new IllegalArgumentException("Value > 40 not allowed");
            return Integer.compare(a, b);
        };
        NavigableSet<Integer> backing = new TreeSet<>(risky);
        // Populate with -1 and 42 to trigger both behaviours
        backing.add(-1);
        backing.add(42);
        SealableNavigableSet<Integer> s = createSealableSetWithBacking(backing);
        if (expectedOrException instanceof Class) {
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expectedOrException;
            assertThrows(exClass, () -> s.ceiling((Integer) input), description);
        } else {
            assertEquals(expectedOrException, s.ceiling((Integer) input), description);
        }
    }

    // ---------- Group: Ceiling when underlying set throws UnsupportedOperationException ----
    @Test
    void testCeilingUnsupportedOperationException() throws Exception {
        @SuppressWarnings("unchecked")
        NavigableSet<Integer> mockSet = mock(NavigableSet.class);
        when(mockSet.ceiling(10)).thenThrow(new UnsupportedOperationException("Not supported"));
        SealableNavigableSet<Integer> s = createSealableSetWithBacking(mockSet);
        assertThrows(UnsupportedOperationException.class, () -> s.ceiling(10));
    }

    // ---------- Group: Ceiling with null backing set (defensive check) ------------
    @Test
    void testCeilingWithNullBackingSet() throws Exception {
        SealableNavigableSet<Integer> s = new SealableNavigableSet<>(sealedSupplier);
        // Force the private navSet field to null via reflection
        Field f = SealableNavigableSet.class.getDeclaredField("navSet");
        f.setAccessible(true);
        f.set(s, null);
        assertThrows(NullPointerException.class, () -> s.ceiling(5));
    }
}
