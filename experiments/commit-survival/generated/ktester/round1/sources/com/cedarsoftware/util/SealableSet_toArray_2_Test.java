package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SealableSet_toArray_2_Test {

    private SealableSet<Integer> set;

    private volatile boolean sealed;

    private Supplier<Boolean> sealedSupplier;

    private SealableSet<Integer> intSet;

    @BeforeEach
    void setupBeforeEach() {
        sealed = false;
        sealedSupplier = () -> sealed;
        intSet = new SealableSet<>(sealedSupplier);
        // Populate the set with deterministic values (including a null)
        intSet.add(10);
        intSet.add(20);
        intSet.add(null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the set is cleared for the next test
        if (intSet != null) {
            intSet.clear();
        }
        intSet = null;
    }

    /**
     * Helper that checks the supplied array contains exactly the three values we expect:
     * 10, 20 and null (order is irrelevant).
     */
    private boolean containsAllValues(Object[] array) {
        boolean has10 = false, has20 = false, hasNull = false;
        for (Object o : array) {
            if (o == null) {
                hasNull = true;
            } else if (Integer.valueOf(10).equals(o)) {
                has10 = true;
            } else if (Integer.valueOf(20).equals(o)) {
                has20 = true;
            }
        }
        return has10 && has20 && hasNull;
    }

    /**
     * Utility method to create a {@link SealableSet} of a given type,
     * populate it with the supplied elements and return it.
     */
    private <E> SealableSet<E> createSet(E... elements) {
        // never sealed for these read‑only tests
        Supplier<Boolean> supplier = () -> false;
        SealableSet<E> set = new SealableSet<>(supplier);
        for (E e : elements) {
            set.add(e);
        }
        return set;
    }

    @Test
    void testToArrayWithZeroLengthArray() {
        Integer[] result = intSet.toArray(new Integer[0]);
        assertNotNull(result);
        assertEquals(3, result.length);
        assertTrue(containsAllValues(result));
    }

    @Test
    void testToArrayWithExactSizeArrayReturnsSameInstance() {
        Integer[] supplied = new Integer[3];
        Integer[] result = intSet.toArray(supplied);
        // The Set contract says the supplied array is returned when it fits exactly
        assertSame(supplied, result);
        assertTrue(containsAllValues(result));
    }

    @Test
    void testToArrayWithLargerArrayFillsAndNullsRemainder() {
        Integer[] supplied = new Integer[5];
        Integer[] result = intSet.toArray(supplied);
        // Should return the supplied array
        assertSame(supplied, result);
        // First three elements contain the set values (order not guaranteed)
        assertTrue(containsAllValues(new Integer[] { result[0], result[1], result[2] }));
        // The element immediately after the last set element must be null
        assertNull(result[3]);
        // The final element remains untouched (could be null or original value); we only check that it is null
        // because the JDK implementation sets it to null as well.
        assertNull(result[4]);
    }

    @Test
    void testToArrayWithDifferentComponentType() {
        Object[] supplied = new Object[3];
        Object[] result = intSet.toArray(supplied);
        assertSame(supplied, result);
        assertTrue(containsAllValues(result));
    }

    @Test
    void testToArrayWhenSealedDoesNotThrow() {
        // make the set read‑only
        sealed = true;
        // toArray is a read‑only operation, it must succeed even when sealed
        Integer[] result = intSet.toArray(new Integer[0]);
        assertEquals(3, result.length);
        assertTrue(containsAllValues(result));
    }

    @Test
    void testToArrayNullArgumentThrowsNPE() {
        // Cast null to the expected array type to disambiguate the overload.
        assertThrows(NullPointerException.class, () -> intSet.toArray((Integer[]) null));
    }

    /* 1. toArray with array length equal to set size */
    @Test
    void testToArrayArrayLengthEqualToSetSize() {
        // Set contains exactly two elements "x" and "y"
        SealableSet<String> set = createSet("x", "y");
        String[] supplied = new String[2];
        String[] result = set.toArray(supplied);
        // The supplied array should be returned unchanged
        assertSame(supplied, result);
        assertArrayEquals(new String[] { "x", "y" }, result, "Array should contain the set elements");
    }

    /* 2. toArray with array length greater than set size */
    @Test
    void testToArrayArrayLengthGreaterThanSetSize() {
        // Set holds two elements "a" and "b"
        SealableSet<String> set = createSet("a", "b");
        // larger than needed
        String[] supplied = new String[3];
        String[] result = set.toArray(supplied);
        // The same array instance must be returned
        assertSame(supplied, result);
        // First two positions contain the elements (order not guaranteed)
        assertTrue((result[0].equals("a") && result[1].equals("b")) || (result[0].equals("b") && result[1].equals("a")), "First two entries must be the set elements");
        // The element after the last entry must be null (sentinel)
        assertNull(result[2], "Sentinel null must follow the last element");
    }

    /* 3. toArray with array length smaller than set size */
    @Test
    void testToArrayArrayLengthSmallerThanSetSize() {
        // Set contains three elements "1", "2", "3"
        SealableSet<String> set = createSet("1", "2", "3");
        // too small
        String[] supplied = new String[1];
        String[] result = set.toArray(supplied);
        // A new array must be allocated – it cannot be the supplied one
        assertNotSame(supplied, result);
        assertEquals(3, result.length);
        assertTrue((result[0].equals("1") && result[1].equals("2") && result[2].equals("3")) || (result[0].equals("1") && result[1].equals("3") && result[2].equals("2")) || (result[0].equals("2") && result[1].equals("1") && result[2].equals("3")) || (result[0].equals("2") && result[1].equals("3") && result[2].equals("1")) || (result[0].equals("3") && result[1].equals("1") && result[2].equals("2")) || (result[0].equals("3") && result[1].equals("2") && result[2].equals("1")), "Result must contain all three set elements (order not important)");
    }

    /* 4. toArray with null array argument */
    @Test
    void testToArrayNullArrayArgumentThrowsNPE() {
        SealableSet<String> set = createSet("any");
        // Cast null to String[] to resolve overload ambiguity.
        assertThrows(NullPointerException.class, () -> set.toArray((String[]) null));
    }

    /* 5. toArray with incompatible component type */
    @Test
    void testToArrayIncompatibleComponentTypeThrowsArrayStoreException() {
        // Set holds String elements
        SealableSet<String> set = createSet("foo", "bar");
        // Supply an Integer[] – incompatible component type
        Integer[] supplied = new Integer[2];
        assertThrows(ArrayStoreException.class, () -> set.toArray(supplied));
    }

    /* 6. toArray on empty set */
    @Test
    void testToArrayOnEmptySetReturnsEmptyArray() {
        // no elements
        SealableSet<String> emptySet = createSet();
        String[] supplied = new String[0];
        String[] result = emptySet.toArray(supplied);
        // According to Set contract, the supplied empty array may be returned
        assertSame(supplied, result);
        assertEquals(0, result.length);
    }

    /* 7. toArray with zero‑length array and non‑empty set */
    @Test
    void testToArrayZeroLengthArrayNonEmptySet() {
        // Set contains two elements "alpha" and "beta"
        SealableSet<String> set = createSet("alpha", "beta");
        String[] supplied = new String[0];
        String[] result = set.toArray(supplied);
        assertEquals(2, result.length);
        assertTrue((result[0].equals("alpha") && result[1].equals("beta")) || (result[0].equals("beta") && result[1].equals("alpha")), "Result must contain both elements");
    }
}
