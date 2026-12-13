package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.NavigableSet;
import java.util.TreeSet;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class SealableNavigableSet_hashCode_Test {

    private SealableNavigableSet<Integer> set;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    private NavigableSet<Integer> referenceSet;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the SealableNavigableSet with a few elements
        set = new SealableNavigableSet<>(sealedSupplier);
        set.add(null);
        set.add(10);
        set.add(20);
        set.add(30);
        // A plain TreeSet that mirrors the contents of the SealableNavigableSet
        referenceSet = new TreeSet<>();
        referenceSet.add(null);
        referenceSet.add(10);
        referenceSet.add(20);
        referenceSet.add(30);
    }

    @AfterEach
    void teardownAfterEach() {
        set = null;
        referenceSet = null;
        sealedState = false;
    }

    @Test
    void testHashCodeDelegatesToUnderlyingSet() {
        int expected = referenceSet.hashCode();
        int actual = set.hashCode();
        assertEquals(expected, actual, "hashCode() should delegate to the underlying NavigableSet's hashCode");
    }

    @Test
    void testHashCodeIsConsistentAcrossCalls() {
        int first = set.hashCode();
        int second = set.hashCode();
        assertEquals(first, second, "hashCode() should be consistent across multiple invocations");
    }

    @Test
    void testHashCodeChangesWhenElementsChange() {
        int before = set.hashCode();
        set.add(40);
        referenceSet.add(40);
        int after = set.hashCode();
        assertNotEquals(before, after, "hashCode() should change when the set's contents are modified");
        assertEquals(referenceSet.hashCode(), set.hashCode(), "After modification, hashCode() should still match the underlying set");
    }

    @Test
    void testHashCodeUnaffectedBySealedState() {
        int unsealedHash = set.hashCode();
        // simulate sealed state
        sealedState = true;
        int sealedHash = set.hashCode();
        assertEquals(unsealedHash, sealedHash, "hashCode() must not be influenced by the sealed/unsealed state");
    }

    @Test
    void testHashCodeEqualityBetweenTwoInstancesWithSameElements() {
        // Second instance uses a different supplier instance to ensure independence
        Supplier<Boolean> otherSupplier = () -> false;
        SealableNavigableSet<Integer> otherSet = new SealableNavigableSet<>(otherSupplier);
        otherSet.add(null);
        otherSet.add(10);
        otherSet.add(20);
        otherSet.add(30);
        assertEquals(set.hashCode(), otherSet.hashCode(), "Two SealableNavigableSet instances containing the same elements should have equal hashCodes");
    }

    @Test
    void testHashCodeWithNullElementOnly() {
        // Create a set that only contains null
        SealableNavigableSet<Integer> nullOnlySet = new SealableNavigableSet<>(sealedSupplier);
        nullOnlySet.add(null);
        TreeSet<Integer> nullOnlyRef = new TreeSet<>();
        nullOnlyRef.add(null);
        assertEquals(nullOnlyRef.hashCode(), nullOnlySet.hashCode(), "hashCode() should correctly handle sets that contain only null");
    }

    /**
     * An empty {@link SealableNavigableSet} should produce a hash code of {@code 0},
     * which is the defined hash for an empty {@link java.util.Set}.
     */
    @Test
    void testHashCodeEmptySetReturnsZero() {
        // Create a fresh instance without adding any elements.
        SealableNavigableSet<Integer> emptySet = new SealableNavigableSet<>(sealedSupplier);
        int actualHash = emptySet.hashCode();
        assertEquals(0, actualHash, "hashCode() of an empty SealableNavigableSet should be 0 according to Set contract");
    }

    /**
     * If the internal backing {@code NavigableSet} reference is {@code null},
     * {@code hashCode()} must throw a {@link NullPointerException}.  The field
     * is private, so we set it to {@code null} via reflection.
     */
    @Test
    void testHashCodeNullUnderlyingSetThrowsNPE() throws Exception {
        // Create a normal instance first.
        SealableNavigableSet<Integer> faultySet = new SealableNavigableSet<>(sealedSupplier);
        // Use reflection to null out the private final field "navSet".
        Field navSetField = SealableNavigableSet.class.getDeclaredField("navSet");
        navSetField.setAccessible(true);
        navSetField.set(faultySet, null);
        // Verify that invoking hashCode now results in NPE.
        assertThrows(NullPointerException.class, faultySet::hashCode, "hashCode() should throw NullPointerException when the underlying NavigableSet is null");
    }
}
