package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import java.util.ConcurrentModificationException;
import org.junit.jupiter.api.extension.ExtendWith;
// Added static import for Mockito.doReturn
import static org.mockito.Mockito.doReturn;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_hashCode_Test {

    private ConcurrentSet<Object> set;

    /**
     * Simple object that returns a fixed hash code.
     */
    private static final class FixedHashObject {

        private final int hash;

        FixedHashObject(int hash) {
            this.hash = hash;
        }

        @Override
        public int hashCode() {
            return hash;
        }
    }

    /**
     * Object whose hashCode() throws a checked exception (wrapped in Runtime).
     */
    private static final class IllegalStateHashObject {

        @Override
        public int hashCode() {
            throw new IllegalStateException("Intentional exception from hashCode");
        }
    }

    /**
     * Object whose hashCode() throws NullPointerException.
     */
    private static final class NPEHashObject {

        @Override
        public int hashCode() {
            throw new NullPointerException("Intentional NPE from hashCode");
        }
    }

    /**
     * Object whose hashCode() throws an Error (AssertionError).
     */
    private static final class AssertionErrorHashObject {

        @Override
        public int hashCode() {
            throw new AssertionError("Intentional AssertionError from hashCode");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        set = new ConcurrentSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the set to help GC; not strictly required.
        set.clear();
    }

    @Test
    void testHashCodeEmptySet() {
        assertEquals(0, set.hashCode(), "hashCode of an empty ConcurrentSet should be 0");
    }

    @Test
    void testHashCodeWithIntegers() {
        set.addAll(Arrays.asList(1, 2, 3));
        int expected = // 1 + 2 + 3 = 6
        Integer.valueOf(1).hashCode() + Integer.valueOf(2).hashCode() + Integer.valueOf(3).hashCode();
        assertEquals(expected, set.hashCode(), "hashCode should be the sum of the hash codes of the elements");
    }

    @Test
    void testHashCodeWithNullAndString() {
        set.addAll(Arrays.asList(null, "a", "b"));
        // null contributes 0
        int // null contributes 0
        expected = 0 + "a".hashCode() + "b".hashCode();
        assertEquals(expected, set.hashCode(), "hashCode should treat null as 0 and sum the hash codes of non‑null elements");
    }

    @Test
    void testHashCodeConsistency() {
        set.addAll(Arrays.asList("x", "y", "z"));
        int first = set.hashCode();
        // second call without modification
        int second = set.hashCode();
        assertEquals(first, second, "hashCode should be consistent across multiple invocations when the set is unchanged");
    }

    @Test
    void testHashCodeAfterRemoval() {
        set.addAll(Arrays.asList(10, 20, 30));
        // 10+20+30 = 60
        int beforeRemoval = set.hashCode();
        assertEquals(60, beforeRemoval, "Pre‑condition check for expected hashCode");
        set.remove(20);
        // 10+30 = 40
        int afterRemoval = set.hashCode();
        assertEquals(40, afterRemoval, "hashCode should reflect the removal of an element (subtract its hash code)");
    }

    @Test
    void testHashCodeAfterAddAndClear() {
        set.addAll(Arrays.asList(5, null, 7));
        // 5 + 0 + 7 = 12
        int withElements = set.hashCode();
        assertEquals(12, withElements, "Pre‑condition check for hashCode with elements");
        set.clear();
        assertEquals(0, set.hashCode(), "After clearing, hashCode should return to 0");
    }

    @Test
    void testHashCodeSingleNonNullElement() {
        // Element with hashCode() == 42
        set.add(new FixedHashObject(42));
        assertEquals(42, set.hashCode(), "Single non‑null element with hash 42 should produce hashCode 42");
    }

    @Test
    void testHashCodeSingleNullElement() {
        set.add(null);
        assertEquals(0, set.hashCode(), "Single null element should contribute 0 to hashCode");
    }

    @Test
    void testHashCodeTwoDistinctElements() {
        set.addAll(Arrays.asList(new FixedHashObject(5), new FixedHashObject(10)));
        assertEquals(15, set.hashCode(), "Two elements with hash 5 and 10 should sum to 15");
    }

    @Test
    void testHashCodeThreeMixedElements() {
        set.addAll(Arrays.asList(new FixedHashObject(7), null, new FixedHashObject(18)));
        assertEquals(25, set.hashCode(), "Elements 7, null, 18 should sum to 25");
    }

    @Test
    void testHashCodeDuplicateValues() {
        FixedHashObject dup = new FixedHashObject(15);
        // duplicate values are allowed in Set only if equals differs; using distinct instances with same hash
        set.addAll(Arrays.asList(dup, dup));
        assertEquals(30, set.hashCode(), "Two distinct objects with same hash 15 should be summed twice -> 30");
    }

    @Test
    void testHashCodeOnlyNullElements() {
        set.addAll(Arrays.asList(null, null, null));
        assertEquals(0, set.hashCode(), "All null elements should result in hashCode 0");
    }

    @Test
    void testHashCodeNegativeSum() {
        set.addAll(Arrays.asList(new FixedHashObject(-2), new FixedHashObject(-3)));
        assertEquals(-5, set.hashCode(), "Sum of negative hash codes should be negative");
    }

    @Test
    void testHashCodeOverflow() {
        // Integer.MAX_VALUE + 1 overflows to Integer.MIN_VALUE
        set.addAll(Arrays.asList(Integer.MAX_VALUE, 1));
        assertEquals(Integer.MIN_VALUE, set.hashCode(), "Overflow should wrap according to two's complement arithmetic");
    }

    @Test
    void testHashCodeExceptionPropagationFromElement() {
        set.add(new IllegalStateHashObject());
        assertThrows(IllegalStateException.class, () -> set.hashCode(), "Exception from element hashCode() must propagate");
    }

    @Test
    void testHashCodeOrderIndependence() {
        // Two orders: (12,8) and (8,12)
        FixedHashObject a = new FixedHashObject(12);
        FixedHashObject b = new FixedHashObject(8);
        // First order
        set.addAll(Arrays.asList(a, b));
        int first = set.hashCode();
        set.clear();
        // Second order
        set.addAll(Arrays.asList(b, a));
        int second = set.hashCode();
        assertEquals(20, first, "First order should sum to 20");
        assertEquals(20, second, "Second order should also sum to 20");
        assertEquals(first, second, "Hash code must be order‑independent");
    }

    @Test
    void testHashCodeNonNullZeroHashContribution() {
        set.add(new FixedHashObject(0));
        assertEquals(0, set.hashCode(), "Element whose hashCode() returns 0 should contribute 0");
    }

    @Test
    void testHashCodeMixedNullAndDuplicateNonNullElements() {
        FixedHashObject dup = new FixedHashObject(20);
        set.addAll(Arrays.asList(dup, dup, null));
        assertEquals(40, set.hashCode(), "Two duplicate non‑null elements (hash 20) plus null should sum to 40");
    }

    @Test
    void testHashCodeIteratorExceptionPropagation() {
        // Spy on the set and replace its iterator with one that throws
        ConcurrentSet<Object> spySet = Mockito.spy(set);
        Iterator<Object> badIterator = new Iterator<Object>() {

            @Override
            public boolean hasNext() {
                throw new ConcurrentModificationException("Iterator broken");
            }

            @Override
            public Object next() {
                throw new NoSuchElementException();
            }
        };
        doReturn(badIterator).when(spySet).iterator();
        assertThrows(ConcurrentModificationException.class, spySet::hashCode, "Iterator exception must propagate from hashCode()");
    }

    @Test
    void testHashCodeElementHashCodeUncheckedException() {
        set.add(new NPEHashObject());
        assertThrows(NullPointerException.class, () -> set.hashCode(), "Unchecked exception from element hashCode() must propagate");
    }

    @Test
    void testHashCodeElementHashCodeErrorPropagation() {
        set.add(new AssertionErrorHashObject());
        assertThrows(AssertionError.class, () -> set.hashCode(), "Error thrown from element hashCode() must propagate");
    }
}
