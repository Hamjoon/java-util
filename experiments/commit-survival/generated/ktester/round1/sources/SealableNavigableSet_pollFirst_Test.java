package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class SealableNavigableSet_pollFirst_Test {

    private SealableNavigableSet<Integer> set;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh set for each test and populate it with known values
        set = new SealableNavigableSet<>(sealedSupplier);
        set.add(10);
        set.add(20);
        set.add(30);
        // Ensure the set starts in an unsealed (mutable) state
        sealedState = false;
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly necessary but keeps the pattern consistent
        set = null;
    }

    /**
     * Helper that replaces the private {@code navSet} field of a {@link SealableNavigableSet}
     * with a supplied NavigableSet instance. This is used for tests that need a custom
     * backing set (e.g., reverse comparator, mock that throws, etc.).
     */
    private static void setAddAllViaReflection(SealableNavigableSet<?> wrapper, NavigableSet<?> newNavSet) throws Exception {
        Field navSetField = SealableNavigableSet.class.getDeclaredField("navSet");
        navSetField.setAccessible(true);
        navSetField.set(wrapper, newNavSet);
    }

    @Test
    void pollFirst_Unsealed_ReturnsAndRemovesFirstElement() {
        // Given: the set is unsealed (default) and contains 10, 20, 30
        assertEquals(3, set.size());
        // When: pollFirst is invoked
        Integer first = set.pollFirst();
        // Then: the smallest element is returned and removed from the set
        assertEquals(10, first);
        assertEquals(2, set.size());
        assertFalse(set.contains(10));
        // The remaining elements should still be present
        assertTrue(set.contains(20));
        assertTrue(set.contains(30));
    }

    @Test
    void pollFirst_Sealed_ThrowsUnsupportedOperationException() {
        // Given: the set is sealed
        sealedState = true;
        // When/Then: invoking pollFirst should result in an exception
        assertThrows(UnsupportedOperationException.class, () -> set.pollFirst());
        // The set should remain unchanged
        assertEquals(3, set.size());
        assertTrue(set.contains(10));
        assertTrue(set.contains(20));
        assertTrue(set.contains(30));
    }

    @Test
    void pollFirst_SealedThenUnsealed_AllowsOperationAfterUnseal() {
        // Seal the set and verify that pollFirst is blocked
        sealedState = true;
        assertThrows(UnsupportedOperationException.class, () -> set.pollFirst());
        // Unseal the set and verify that pollFirst works as expected
        sealedState = false;
        Integer first = assertDoesNotThrow(() -> set.pollFirst());
        assertEquals(10, first);
        assertEquals(2, set.size());
    }

    @Test
    void pollFirst_OnEmptySet_ReturnsNull() {
        // Remove all elements first
        set.clear();
        assertTrue(set.isEmpty());
        // When: pollFirst is called on an empty set (unsealed)
        Integer result = set.pollFirst();
        // Then: it should return null and not throw
        assertNull(result);
    }

    /**
     * sealed behavior – expect the specific exception thrown by throwIfSealed **
     */
    @Test
    void pollFirst_Sealed_ThrowsIllegalStateException() throws Exception {
        // Simulate a sealed state; the real implementation throws IllegalStateException
        sealedState = true;
        // The exact exception type is not public; we assert the super‑type.
        assertThrows(IllegalStateException.class, () -> set.pollFirst());
        // Verify that the underlying set is untouched
        assertEquals(3, set.size());
        assertTrue(set.containsAll(Arrays.asList(10, 20, 30)));
    }

    /**
     * unsealed normal operation – first element removal **
     */
    @Test
    void pollFirst_Unsealed_ReturnsFirstAndRemovesIt() {
        // Set already contains 10,20,30 in natural order
        Integer result = set.pollFirst();
        assertEquals(10, result);
        assertEquals(2, set.size());
        assertFalse(set.contains(10));
    }

    /**
     * unsealed empty set – returns null **
     */
    @Test
    void pollFirst_UnsealedEmpty_ReturnsNull() {
        set.clear();
        assertTrue(set.isEmpty());
        Integer result = set.pollFirst();
        assertNull(result);
    }

    /**
     * side‑effects on size – after one poll **
     */
    @Test
    void pollFirst_SizeAfterSinglePoll_IsTwo() {
        // removes 10
        set.pollFirst();
        assertEquals(2, set.size());
    }

    /**
     * side‑effects on size – single element set **
     */
    @Test
    void pollFirst_SingleElement_SizeBecomesZero() {
        set.clear();
        set.add(99);
        assertEquals(1, set.size());
        Integer removed = set.pollFirst();
        assertEquals(99, removed);
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());
    }

    /**
     * ordering with custom comparator (reverse order) **
     */
    @Test
    void pollFirst_WithReverseComparator_ReturnsHighestValue() throws Exception {
        // Replace the internal navSet with a TreeSet that uses reverse order
        NavigableSet<Integer> reverseSet = new TreeSet<>(Comparator.reverseOrder());
        // logical order: 3,2,1
        reverseSet.addAll(Arrays.asList(1, 2, 3));
        // fresh wrapper
        set = new SealableNavigableSet<>(sealedSupplier);
        setAddAllViaReflection(set, reverseSet);
        // should be 3
        Integer first = set.pollFirst();
        assertEquals(3, first);
        assertEquals(2, set.size());
        assertFalse(set.contains(3));
        assertTrue(set.containsAll(Arrays.asList(2, 1)));
    }

    /**
     * repeated calls – second poll returns next element **
     */
    @Test
    void pollFirst_RepeatedCalls_SecondCallReturnsNext() {
        // 10
        Integer first = set.pollFirst();
        assertEquals(10, first);
        // 20
        Integer second = set.pollFirst();
        assertEquals(20, second);
        assertEquals(1, set.size());
        assertTrue(set.contains(30));
    }

    /**
     * repeated calls – after empty returns null **
     */
    @Test
    void pollFirst_RepeatedCalls_UntilEmptyThenNull() {
        // 10
        set.pollFirst();
        // 20
        set.pollFirst();
        // 30
        set.pollFirst();
        assertTrue(set.isEmpty());
        Integer afterEmpty = set.pollFirst();
        assertNull(afterEmpty);
    }

    /**
     * underlying set unsupported operation – propagate exception **
     */
    @Test
    void pollFirst_UnderlyingSetUnsupported_ThrowsUnsupportedOperationException() throws Exception {
        // Create a mock NavigableSet that throws UnsupportedOperationException on pollFirst()
        NavigableSet<Integer> mockSet = new TreeSet<Integer>() {

            @Override
            public Integer pollFirst() {
                throw new UnsupportedOperationException("Removal not supported");
            }
        };
        // Inject the mock into the SealableNavigableSet instance via reflection
        set = new SealableNavigableSet<>(sealedSupplier);
        setAddAllViaReflection(set, mockSet);
        // Unsealed – the exception should come from the underlying set
        assertThrows(UnsupportedOperationException.class, () -> set.pollFirst());
    }

    /**
     * internal navSet is null – NPE is expected **
     */
    @Test
    void pollFirst_NullUnderlyingSet_ThrowsNullPointerException() throws Exception {
        // Force the private field navSet to null
        Field navSetField = SealableNavigableSet.class.getDeclaredField("navSet");
        navSetField.setAccessible(true);
        navSetField.set(set, null);
        // The sealed check passes (unsealed), then a NPE should be thrown
        assertThrows(NullPointerException.class, () -> set.pollFirst());
    }
}
