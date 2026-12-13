package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class SealableNavigableSet_first_Test {

    private SealableNavigableSet<Integer> set;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh set before each test and populate it with known values
        set = new SealableNavigableSet<>(sealedSupplier);
        set.add(30);
        set.add(10);
        set.add(20);
        // The natural ordering of Integer makes 10 the first element
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure no cross‑test contamination
        if (set != null) {
            set.clear();
        }
        // reset sealed flag for next test
        sealedState = false;
    }

    @Test
    void firstReturnsSmallestElement() {
        Integer first = set.first();
        assertEquals(10, first, "first() should return the smallest element according to natural order");
    }

    @Test
    void firstWorksWhenSealed() {
        // simulate a sealed set
        sealedState = true;
        // should still be allowed
        Integer first = set.first();
        assertEquals(10, first, "first() must be callable even when the set is sealed");
    }

    @Test
    void firstThrowsWhenSetIsEmpty() {
        // make the set empty
        set.clear();
        assertThrows(NoSuchElementException.class, set::first, "first() should throw NoSuchElementException when the set is empty");
    }

    @Test
    void firstRespectsCustomComparator() {
        // Comparator that orders integers in reverse (largest first)
        Comparator<Integer> reverse = (a, b) -> b.compareTo(a);
        SealableNavigableSet<Integer> reverseSet = new SealableNavigableSet<>(reverse, sealedSupplier);
        reverseSet.add(5);
        reverseSet.add(15);
        reverseSet.add(10);
        // With reverse order, the "first" element is the greatest one: 15
        assertEquals(15, reverseSet.first(), "first() should respect the provided comparator and return the greatest element for a reverse comparator");
    }

    /**
     * Normal behavior – set contains [3,1,2]; first() must return 1.
     */
    @Test
    void firstNormalBehaviorMultipleElements() {
        SealableNavigableSet<Integer> localSet = new SealableNavigableSet<>(sealedSupplier);
        localSet.addAll(Arrays.asList(3, 1, 2));
        assertEquals(1, localSet.first(), "first() should return the smallest element (1) from [3,1,2]");
    }

    /**
     * Single element – set contains only 42; first() must return 42.
     */
    @Test
    void firstSingleElement() {
        SealableNavigableSet<Integer> singleSet = new SealableNavigableSet<>(sealedSupplier);
        singleSet.add(42);
        assertEquals(42, singleSet.first(), "first() should return the sole element 42");
    }

    /**
     * After removal – start with [1,2,3], remove 1, then first() should be 2.
     */
    @Test
    void firstAfterRemoval() {
        SealableNavigableSet<Integer> removalSet = new SealableNavigableSet<>(sealedSupplier);
        removalSet.addAll(Arrays.asList(1, 2, 3));
        assertTrue(removalSet.remove(1), "Removal of element 1 should succeed");
        assertEquals(2, removalSet.first(), "After removing 1, first() should return the next smallest element 2");
    }

    /**
     * After adding a lower element – start with [0,10], add -5, first() should be -5.
     */
    @Test
    void firstAfterAddingLowerElement() {
        SealableNavigableSet<Integer> addSet = new SealableNavigableSet<>(sealedSupplier);
        addSet.addAll(Arrays.asList(0, 10));
        addSet.add(-5);
        assertEquals(-5, addSet.first(), "After adding -5, first() should return -5 as the new smallest element");
    }

    /**
     * Custom comparator (reverse order) – set contains [5,9,3]; first() should be 9.
     */
    @Test
    void firstCustomComparatorReverseOrder() {
        // same as (a,b)->b.compareTo(a)
        Comparator<Integer> descending = Comparator.reverseOrder();
        SealableNavigableSet<Integer> reverseSet = new SealableNavigableSet<>(descending, sealedSupplier);
        reverseSet.addAll(Arrays.asList(5, 9, 3));
        assertEquals(9, reverseSet.first(), "With a descending comparator, first() should return the greatest element 9");
    }

    /**
     * Null underlying NavigableSet – constructing the wrapper with a null delegate
     * should cause first() to throw NullPointerException.
     * <p>
     * Because the public API does not expose a constructor that accepts a raw
     * {@code NavigableSet}, we create a normal instance and then use reflection
     * to inject {@code null} into the private {@code navSet} field.
     * </p>
     */
    @Test
    void firstNullUnderlyingSetThrowsNPE() throws Exception {
        // Create a normal wrapper (the underlying set will be a TreeSet internally)
        SealableNavigableSet<Integer> nullDelegateSet = new SealableNavigableSet<>(sealedSupplier);
        // ensure construction succeeded
        nullDelegateSet.add(1);
        // Use reflection to set the private field 'navSet' to null
        Field navSetField = SealableNavigableSet.class.getDeclaredField("navSet");
        navSetField.setAccessible(true);
        navSetField.set(nullDelegateSet, null);
        // Expect a NullPointerException when delegating to the null field
        assertThrows(NullPointerException.class, nullDelegateSet::first, "first() should throw NullPointerException when the underlying navSet is null");
    }
}
