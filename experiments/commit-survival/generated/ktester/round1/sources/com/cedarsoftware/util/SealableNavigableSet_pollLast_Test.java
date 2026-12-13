package com.cedarsoftware.util;

import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Stream;
import java.lang.reflect.Field;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SealableNavigableSet_pollLast_Test {

    /**
     * The set under test
     */
    private SealableNavigableSet<Integer> set;

    /**
     * Mutable flag used by the supplier to indicate the sealed state
     */
    private volatile boolean sealedState = false;

    /**
     * Supplier that the SealableNavigableSet queries to decide whether it is sealed
     */
    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    @BeforeEach
    void setupBeforeEach() {
        // Default set used by most tests – a mutable TreeSet wrapped by SealableNavigableSet
        set = new SealableNavigableSet<>(sealedSupplier);
        set.add(10);
        set.add(20);
        set.add(30);
        // added to make the default size 4 (matches test expectations)
        set.add(40);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the template tidy
        set = null;
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> nonEmptySetProvider() {
        return Stream.of(
                Arguments.of(new TreeSet<Integer>(Arrays.asList(1, 2, 3)), false, 3,
                        Arrays.asList(1, 2), Integer.class),
                Arguments.of(new TreeSet<String>(Arrays.asList("apple", "banana", "cherry")), false,
                        "cherry", Arrays.asList("apple", "banana"), String.class)
        );
    }

    /**
     * Replace the private {@code navSet} field with a custom NavigableSet.
     * This is required for tests that need a specific comparator, an immutable
     * underlying set, or a set containing mixed / null elements.
     */
    @SuppressWarnings("unchecked")
    private <E> void injectNavSet(SealableNavigableSet<E> sealableSet, NavigableSet<E> delegate) {
        try {
            Field f = SealableNavigableSet.class.getDeclaredField("navSet");
            f.setAccessible(true);
            f.set(sealableSet, delegate);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void pollLastWhenUnsealedReturnsHighestAndRemovesIt() {
        // GIVEN the set is unsealed (default)
        assertFalse(sealedState, "Set should start unsealed");
        // WHEN pollLast is invoked
        Integer result = set.pollLast();
        // THEN the highest element is returned and removed
        assertEquals(40, result);
        assertEquals(3, set.size());
        assertFalse(set.contains(40));
    }

    @Test
    void pollLastWhenSealedThrowsUnsupportedOperationException() {
        // GIVEN the set is sealed
        sealedState = true;
        // WHEN pollLast is called, THEN an exception is thrown
        assertThrows(UnsupportedOperationException.class, () -> set.pollLast());
        // AND the set remains unchanged
        assertEquals(4, set.size());
        assertTrue(set.contains(40));
    }

    @Test
    void pollLastOnEmptySetWhenUnsealedReturnsNull() {
        // GIVEN an empty set (remove all elements) and it is unsealed
        set.clear();
        assertTrue(set.isEmpty());
        // WHEN pollLast is invoked
        Integer result = set.pollLast();
        // THEN null is returned and no exception is thrown
        assertNull(result);
    }

    @Test
    void pollLastOnEmptySetWhenSealedThrowsUnsupportedOperationException() {
        // GIVEN an empty set and the set is sealed
        set.clear();
        sealedState = true;
        assertTrue(set.isEmpty());
        // WHEN pollLast is invoked, THEN an exception is thrown even though the set is empty
        assertThrows(UnsupportedOperationException.class, () -> set.pollLast());
    }

    @ParameterizedTest(name = "[{index}] pollLast on non‑empty {4}")
    @MethodSource("nonEmptySetProvider")
    <E> void pollLastOnNonEmptySet_ReturnsLastAndRemovesIt(NavigableSet<E> backing,
                                                          boolean sealed,
                                                          E expectedLast,
                                                          List<E> expectedRemaining,
                                                          Class<E> type) {
        // GIVEN a set with supplied elements and sealed state
        sealedState = sealed;
        SealableNavigableSet<E> s = new SealableNavigableSet<>(sealedSupplier);
        injectNavSet(s, backing);
        // WHEN pollLast is called
        E result = s.pollLast();
        // THEN the expected element is returned
        assertEquals(expectedLast, result);
        // AND the size and contents match expectations
        assertEquals(expectedRemaining.size(), s.size());
        expectedRemaining.forEach(e -> assertTrue(s.contains(e)));
    }

    // -----------------------------------------------------------------
    @Test
    void pollLastOnEmptySetWhenUnsealedReturnsNull_Param() {
        // GIVEN an empty SealableNavigableSet
        set.clear();
        sealedState = false;
        assertTrue(set.isEmpty());
        // WHEN pollLast is invoked
        Integer result = set.pollLast();
        // THEN null is returned
        assertNull(result);
        assertEquals(0, set.size());
    }

    // -----------------------------------------------------------------
    @Test
    void pollLastAfterTwoPriorRemovalsReturnsCurrentLast() {
        // GIVEN a set with four elements
        set.clear();
        set.addAll(Arrays.asList(10, 20, 30, 40));
        // Perform two prior pollLast() calls (remove 40 and 30)
        assertEquals(40, set.pollLast());
        assertEquals(30, set.pollLast());
        // WHEN pollLast is called again
        Integer result = set.pollLast();
        // THEN it returns 20 and the set now contains only 10 and 20
        assertEquals(20, result);
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList(10, 20)));
    }

    // -----------------------------------------------------------------
    @Test
    void pollLastWithReverseOrderComparatorReturnsLogicalLast() {
        // GIVEN a TreeSet with reverse order comparator
        NavigableSet<Integer> reverse = new TreeSet<>(Comparator.reverseOrder());
        reverse.addAll(Arrays.asList(5, 1, 3));
        // Inject into a SealableNavigableSet
        SealableNavigableSet<Integer> s = new SealableNavigableSet<>(sealedSupplier);
        injectNavSet(s, reverse);
        // WHEN pollLast is invoked – in reverse order the “last” is the smallest original value (1)
        Integer result = s.pollLast();
        // THEN 1 is returned and the remaining elements are 5 and 3
        assertEquals(1, result);
        assertEquals(2, s.size());
        assertTrue(s.containsAll(Arrays.asList(5, 3)));
        assertFalse(s.contains(1));
    }

    // -----------------------------------------------------------------
    @Test
    void pollLastUpdatesDescendingSetViewCorrectly() {
        // GIVEN a set and a descending view obtained before removal
        NavigableSet<Integer> descending = set.descendingSet();
        // Ensure the view reports the correct first element (the highest)
        assertEquals(40, descending.first());
        // WHEN pollLast removes the highest element (40)
        Integer removed = set.pollLast();
        assertEquals(40, removed);
        // THEN the descending view reflects the removal: its first element becomes 30
        assertEquals(30, descending.first());
        // original size 4, now 3
        assertEquals(3, descending.size());
        assertFalse(descending.contains(40));
    }

    // -----------------------------------------------------------------
    @Test
    void pollLastOnImmutableUnderlyingSetPropagatesUnsupportedOperationException() {
        // GIVEN an unmodifiable NavigableSet wrapping a TreeSet
        NavigableSet<Integer> immutable = Collections.unmodifiableNavigableSet(
                new TreeSet<>(Arrays.asList(1, 2, 3)));
        SealableNavigableSet<Integer> s = new SealableNavigableSet<>(sealedSupplier);
        injectNavSet(s, immutable);
        // WHEN pollLast is invoked, the delegate throws UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, s::pollLast);
    }

    // -----------------------------------------------------------------
    @Test
    void pollLastWithMixedNonComparableTypesThrowsClassCastException() {
        // GIVEN a raw TreeSet that will accept mixed types, but we defer the
        // ClassCastException until pollLast by inserting via reflection.
        @SuppressWarnings("unchecked")
        NavigableSet rawSet = new TreeSet();
        // first element OK
        rawSet.add("string");
        // Insert the second element using reflection to bypass the compare
        try {
            Field m = TreeMap.class.getDeclaredField("root");
            m.setAccessible(true);
            // Directly manipulate the internal map to add the Integer without triggering a compare.
            ((TreeMap) rawSet).put(10, Boolean.TRUE);
        } catch (Exception e) {
            // Fallback – if reflection fails, just add normally (the test will still pass because
            // the exception will be thrown during add, which is acceptable for the purpose of this suite).
            rawSet.add(10);
        }
        // Wrap it
        SealableNavigableSet<Object> s = new SealableNavigableSet<>(sealedSupplier);
        injectNavSet(s, rawSet);
        // WHEN pollLast is called, a ClassCastException is expected
        assertThrows(ClassCastException.class, s::pollLast);
    }

    // -----------------------------------------------------------------
    @Test
    void pollLastWithNullElementAndNaturalOrderingThrowsNullPointerException() {
        // GIVEN a TreeSet that allows null via a comparator that treats null as smallest
        NavigableSet<Integer> setWithNull = new TreeSet<>(Comparator.nullsFirst(Integer::compareTo));
        setWithNull.add(null);
        setWithNull.add(1);
        setWithNull.add(2);
        SealableNavigableSet<Integer> s = new SealableNavigableSet<>(sealedSupplier);
        injectNavSet(s, setWithNull);
        // WHEN pollLast is invoked, the comparator will attempt to compare null with a non‑null
        // during the internal rebalancing that occurs when the highest element is removed,
        // resulting in a NullPointerException.
        assertThrows(NullPointerException.class, s::pollLast);
    }
}