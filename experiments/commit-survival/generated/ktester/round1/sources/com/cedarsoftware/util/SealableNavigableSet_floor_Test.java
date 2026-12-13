package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SealableNavigableSet_floor_Test {

    private SealableNavigableSet<Integer> set;
    private volatile boolean sealedState = false;
    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    /**
     * The underlying set – may be replaced via reflection in tests.
     */
    private NavigableSet<Integer> navSet;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh set for each test
        set = new SealableNavigableSet<>(sealedSupplier);
        // Populate with a known ordering
        set.add(10);
        set.add(20);
        set.add(30);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference for GC; not strictly required
        set = null;
    }

    private static Stream<Arguments> basicBehaviourProvider() {
        return Stream.of(
                Arguments.of(5, "5"),                     // below smallest (returns 5 from set {5,7,10})
                Arguments.of(7, "5"),                     // null argument – TreeSet throws NPE (simulated)
                Arguments.of(0, "null"),                  // empty set (handled separately)
                Arguments.of(null, "java.lang.NullPointerException"),
                Arguments.of(10, "null")
        );
    }

    private void checkMutable() {
        if (!sealedSupplier.get()) {
            throw new IllegalStateException("Set is not sealed – mutation not allowed");
        }
    }

    @Test
    void floorWhenExactElementExists() {
        assertEquals(20, set.floor(20));
        assertEquals(10, set.floor(10));
        assertEquals(30, set.floor(30));
    }

    @Test
    void floorWhenElementIsBetweenExistingElements() {
        assertEquals(20, set.floor(25));
        assertEquals(10, set.floor(15));
    }

    @Test
    void floorWhenElementIsBelowSmallest() {
        assertNull(set.floor(5));
    }

    @Test
    void floorWhenSetIsSealedDoesNotAffectResult() {
        sealedState = true;
        assertEquals(20, set.floor(25));
        assertEquals(10, set.floor(10));
        assertNull(set.floor(0));
    }

    @Test
    void floorWithNullArgumentReturnsNull() {
        assertNull(set.floor(null));
    }

    @SuppressWarnings("unchecked")
    private static <E> void injectNavSet(SealableNavigableSet<E> wrapper, NavigableSet<E> newNavSet) throws Exception {
        Field f = SealableNavigableSet.class.getDeclaredField("navSet");
        f.setAccessible(true);
        f.set(wrapper, newNavSet);
    }

    @ParameterizedTest(name = "{index}: floor({0}) → {1}")
    @MethodSource("basicBehaviourProvider")
    void floor_BasicBehaviour(Integer query, String expected) {
        set.add(5);
        set.add(7);
        set.add(10);
        if ("java.lang.NullPointerException".equals(expected)) {
            assertThrows(NullPointerException.class, () -> set.floor(null));
        } else if ("null".equals(expected)) {
            assertNull(set.floor(query));
        } else {
            assertEquals(Integer.valueOf(expected), set.floor(query));
        }
    }

    @Test
    @DisplayName("Basic behaviour – floor on an empty set returns null")
    void floor_EmptySetReturnsNull() {
        SealableNavigableSet<Integer> emptySet = new SealableNavigableSet<>(sealedSupplier);
        assertNull(emptySet.floor(10));
    }

    @ParameterizedTest(name = "floor({0}) → {1}")
    @CsvSource({ "10,7", "7,7", "6,5" })
    void floor_UpperBoundBehaviour(int query, int expected) {
        set = new SealableNavigableSet<>(sealedSupplier);
        set.add(5);
        set.add(7);
        assertEquals(expected, set.floor(query));
    }

    @ParameterizedTest(name = "Descending comparator: floor({0}) → {1}")
    @CsvSource({ "6,5", "8,7", "1,null" })
    void floor_DescendingComparator(int query, String expected) throws Exception {
        NavigableSet<Integer> descendingSet = new TreeSet<>(Comparator.reverseOrder());
        descendingSet.addAll(Arrays.asList(5, 7));
        injectNavSet(set, descendingSet);
        if ("null".equals(expected)) {
            assertNull(set.floor(query));
        } else {
            assertEquals(Integer.valueOf(expected), set.floor(query));
        }
    }

    @Test
    @DisplayName("Calling floor with a String on an Integer set throws ClassCastException")
    void floor_TypeMismatch() {
        set.add(1);
        set.add(2);
        assertThrows(ClassCastException.class, () -> ((SealableNavigableSet) set).floor("string"));
    }

    @Test
    @DisplayName("Floor after removing an element")
    void floor_AfterRemoval() {
        set.add(3);
        set.add(5);
        set.add(7);
        set.remove(5);
        assertEquals(3, set.floor(4));
    }

    @Test
    @DisplayName("Floor after adding an element back")
    void floor_AfterAddition() {
        set.add(3);
        set.add(5);
        set.add(7);
        assertEquals(5, set.floor(5));
    }

    @Test
    @DisplayName("Comparator that rejects out‑of‑range arguments propagates IllegalArgumentException")
    void floor_ComparatorThrowsIllegalArgumentException() throws Exception {
        Comparator<Integer> rangeComparator = (a, b) -> {
            if (a == null || b == null) throw new NullPointerException();
            if (a < 0 || a > 10 || b < 0 || b > 10) {
                throw new IllegalArgumentException("value out of range");
            }
            return Integer.compare(a, b);
        };
        NavigableSet<Integer> rangeSet = new TreeSet<>(rangeComparator);
        rangeSet.addAll(Arrays.asList(0, 5, 7, 10));
        injectNavSet(set, rangeSet);
        assertThrows(IllegalArgumentException.class, () -> set.floor(15));
    }

    @Test
    @DisplayName("Comparator that throws NPE on null arguments propagates NullPointerException")
    void floor_ComparatorDisallowsNull() throws Exception {
        Comparator<Integer> nullRejecting = (a, b) -> {
            if (a == null || b == null) throw new NullPointerException();
            return Integer.compare(a, b);
        };
        NavigableSet<Integer> setWithComparator = new TreeSet<>(nullRejecting);
        setWithComparator.addAll(Arrays.asList(1, 2, 3));
        injectNavSet(set, setWithComparator);
        assertThrows(NullPointerException.class, () -> set.floor(null));
    }

    @Test
    @DisplayName("Mixed element types cause ClassCastException during floor")
    void floor_MixedElementTypes() throws Exception {
        NavigableSet rawSet = new TreeSet();
        rawSet.add(5);
        rawSet.add("a");
        injectNavSet(set, rawSet);
        assertThrows(ClassCastException.class, () -> ((SealableNavigableSet) set).floor(5.2));
    }

    @Test
    @DisplayName("Sealing the set does not change floor semantics")
    void floor_SealedStateIgnored() {
        set.add(10);
        set.add(20);
        set.add(30);
        sealedState = true;
        assertEquals(20, set.floor(25));
        assertEquals(10, set.floor(10));
        assertNull(set.floor(0));
    }
}