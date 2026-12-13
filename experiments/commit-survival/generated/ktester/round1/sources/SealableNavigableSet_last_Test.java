package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
// <-- added import
import java.util.function.Consumer;

@ExtendWith(MockitoExtension.class)
class SealableNavigableSet_last_Test {

    /**
     * shared fixtures **
     */
    private SealableNavigableSet<Integer> intSet;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh set for each test and populate it with a known ordering
        intSet = new SealableNavigableSet<>(sealedSupplier);
        intSet.add(10);
        intSet.add(20);
        intSet.add(30);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the sealed flag so that each test starts from the same baseline
        sealedState = false;
    }

    private static Stream<Arguments> normalBehaviourProvider() {
        return Stream.of(Arguments.of("Integer set {1,2,3} → last() should be 3", new TreeSet<>(Arrays.asList(1, 2, 3)), 3), Arguments.of("String set {a,m,z} → last() should be \"z\"", new TreeSet<>(Arrays.asList("a", "m", "z")), "z"));
    }

    private static Stream<Arguments> postMutationProvider() {
        return Stream.of(// Scenario 1: remove the current maximum (3) → last() should be 2
        Arguments.of("Remove max element 3 from {1,2,3} → last() should be 2", (Consumer<SealableNavigableSet<Integer>>) s -> s.remove(3), 2), // Scenario 2: start with {5,10}, add 20 → last() should be 20
        Arguments.of("Add element 20 to {5,10} → last() should be 20", (Consumer<SealableNavigableSet<Integer>>) s -> {
            s.clear();
            s.addAll(Arrays.asList(5, 10));
            s.add(20);
        }, 20));
    }

    @Test
    void lastReturnsHighestElementWhenUnsealed() {
        // natural ordering: highest element should be 30
        assertEquals(30, intSet.last(), "last() should return the greatest element according to natural order");
    }

    @Test
    void lastReturnsHighestElementWhenSealed() {
        // switch to sealed (read‑only) mode
        sealedState = true;
        // even when sealed, read‑only operations must still work
        assertEquals(30, intSet.last(), "last() must work correctly when the set is sealed");
    }

    @Test
    void lastThrowsNoSuchElementExceptionOnEmptySet() {
        SealableNavigableSet<String> emptySet = new SealableNavigableSet<>(sealedSupplier);
        assertThrows(NoSuchElementException.class, emptySet::last, "last() on an empty set should throw NoSuchElementException");
    }

    @Test
    void lastRespectsCustomComparator() {
        // Comparator that orders strings in reverse (descending) natural order
        Comparator<String> reverse = Comparator.reverseOrder();
        SealableNavigableSet<String> set = new SealableNavigableSet<>(reverse, sealedSupplier);
        set.add("a");
        set.add("b");
        set.add("c");
        // With reverse order, the “last” element is the smallest natural value: "a"
        assertEquals("a", set.last(), "last() should respect the custom comparator ordering");
    }

    /**
     * Normal behaviour: verify that {@code last()} returns the greatest element
     * for both Integer and String natural ordering.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("normalBehaviourProvider")
    void lastNormalBehaviour(String description, NavigableSet<?> sourceSet, Object expected) {
        // The SealableNavigableSet wraps the supplied source set via its add() API.
        @SuppressWarnings("unchecked")
        SealableNavigableSet<Object> wrapper = new SealableNavigableSet<>(sealedSupplier);
        sourceSet.forEach(wrapper::add);
        assertEquals(expected, wrapper.last(), description);
    }

    /**
     * Single‑element set should return that element regardless of its value.
     */
    @Test
    void lastSingleElement() {
        SealableNavigableSet<Integer> single = new SealableNavigableSet<>(sealedSupplier);
        single.add(42);
        assertEquals(42, single.last(), "last() must return the sole element when the set contains exactly one item");
    }

    /**
     * Custom comparator (reverse order) where the logical “last” is the smallest
     * natural element.
     */
    @Test
    void lastCustomComparatorReverseOrder() {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(reverse, sealedSupplier);
        set.addAll(Arrays.asList(1, 2, 3));
        assertEquals(1, set.last(), "With a reverse‑order comparator the last element should be the smallest natural value");
    }

    /**
     * After mutating the underlying set, {@code last()} must reflect the new state.
     * Two scenarios are covered:
     *   1. Removing the current maximum.
     *   2. Adding a new element that becomes the maximum.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("postMutationProvider")
    void lastAfterMutation(String description, Consumer<SealableNavigableSet<Integer>> mutator, Integer expectedLast) {
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(sealedSupplier);
        // Initialise with the base elements required for the scenario
        set.addAll(Arrays.asList(1, 2, 3));
        // Apply the specific mutation (remove or add)
        mutator.accept(set);
        assertEquals(expectedLast, set.last(), description);
    }
}
