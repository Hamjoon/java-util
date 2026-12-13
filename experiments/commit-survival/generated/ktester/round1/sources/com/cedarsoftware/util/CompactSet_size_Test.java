package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CompactSet_size_Test {

    /**
     * A subclass that forces a low {@code compactSize()} so we can test the
     *  transition from array‑backed to Set‑backed storage without adding dozens
     *  of elements.
     */
    private static class TinyCompactSet<E> extends CompactSet<E> {

        @Override
        protected int compactSize() {
            // Use a very small threshold to make the test fast.
            return 3;
        }
    }

    /* --------------------------------------------------------------
     * Helper to set the private field {@code val} via reflection.
     * -------------------------------------------------------------- */
    private static void setInternalVal(CompactSet<?> set, Object newVal) {
        try {
            Field f = CompactSet.class.getDeclaredField("val");
            f.setAccessible(true);
            f.set(set, newVal);
        } catch (Exception e) {
            throw new RuntimeException("Unable to set internal val via reflection", e);
        }
    }

    private static Stream<Arguments> branchCoverageProvider() {
        // 1) Object[] of length 3
        Object[] threeElements = new Object[] { "a", "b", "c" };
        // 2) Set with 5 distinct elements
        Set<Integer> fiveSet = new HashSet<>(Arrays.asList(1, 2, 3, 4, 5));
        // 3) EMPTY_SET sentinel – we obtain it via a fresh CompactSet (its default)
        CompactSet<?> emptySet = new CompactSet<>();
        // The EMPTY_SET sentinel is a private static constant; we retrieve it via reflection.
        Object emptySentinel;
        try {
            Field f = CompactSet.class.getDeclaredField("val");
            f.setAccessible(true);
            emptySentinel = f.get(emptySet);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return Stream.of(Arguments.of(threeElements, 3, "Internal representation is an Object[] array of length 3."), Arguments.of(fiveSet, 5, "Internal representation is a Set containing 5 distinct elements."), Arguments.of(emptySentinel, 0, "Internal representation is the EMPTY_SET sentinel (empty set)."));
    }

    private static Stream<Arguments> edgeCaseProvider() {
        // Empty Object[]
        Object[] emptyArray = new Object[0];
        // Empty Set
        Set<Object> emptySet = new HashSet<>();
        return Stream.of(Arguments.of(emptyArray, 0, "Internal representation is an empty Object[] (length 0)."), Arguments.of(emptySet, 0, "Internal representation is an empty Set."));
    }

    @Test
    void sizeReturnsZeroWhenSetIsEmpty() {
        CompactSet<String> set = new CompactSet<>();
        assertEquals(0, set.size(), "Empty CompactSet should have size 0");
    }

    @Test
    void sizeReturnsCorrectCountWhenBackedByArray() {
        // Using the tiny threshold ensures the internal representation stays
        // as an Object[] for the first few adds.
        CompactSet<Integer> set = new TinyCompactSet<>();
        set.add(1);
        set.add(2);
        // still <= compactSize (3)
        set.add(3);
        assertEquals(3, set.size(), "CompactSet backed by Object[] should report correct size");
    }

    @Test
    void sizeReturnsCorrectCountWhenBackedBySetAfterThreshold() {
        // Adding more elements than the overridden compactSize forces a switch
        // from Object[] to a regular Set implementation.
        CompactSet<String> set = new TinyCompactSet<>();
        set.add("a");
        set.add("b");
        // at the threshold, still array backed
        set.add("c");
        // triggers conversion to Set
        set.add("d");
        // Verify that the size reflects all inserted elements.
        assertEquals(4, set.size(), "CompactSet after crossing compactSize should report correct size");
    }

    @Test
    void sizeRemainsAccurateAfterMultipleAddsAndRemoves() {
        CompactSet<String> set = new TinyCompactSet<>();
        // Fill up to just before the threshold.
        set.add("one");
        set.add("two");
        set.add("three");
        assertEquals(3, set.size());
        // Add one more to cross the threshold.
        set.add("four");
        assertEquals(4, set.size());
        // Remove an element and check size again.
        set.remove("two");
        assertEquals(3, set.size());
        // Clear the set and verify size is zero.
        set.clear();
        assertEquals(0, set.size());
    }

    /* --------------------------------------------------------------
     * 1. Branch coverage – direct manipulation of internal representation.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("branchCoverageProvider")
    void size_branchCoverage(Object internalVal, int expectedSize, String description) {
        CompactSet<String> set = new CompactSet<>();
        setInternalVal(set, internalVal);
        assertEquals(expectedSize, set.size(), "Incorrect size for internal representation: " + description);
    }

    /* --------------------------------------------------------------
     * 2. Edge cases – empty array and empty Set representations.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("edgeCaseProvider")
    void size_edgeCases(Object internalVal, int expectedSize, String description) {
        CompactSet<String> set = new CompactSet<>();
        setInternalVal(set, internalVal);
        assertEquals(expectedSize, set.size(), "Edge case failed: " + description);
    }

    /* --------------------------------------------------------------
     * 3. Transition behavior – array to Set when crossing compactSize().
     * -------------------------------------------------------------- */
    @Test
    void size_transition_upToCompactSize() {
        CompactSet<String> set = new TinyCompactSet<>();
        // Add exactly compactSize() elements (3). Should stay array‑backed.
        set.add("a");
        set.add("b");
        set.add("c");
        assertEquals(3, set.size(), "Size should equal compactSize() when exactly at the threshold.");
    }

    @Test
    void size_transition_crossCompactSize() {
        CompactSet<String> set = new TinyCompactSet<>();
        // Add compactSize() + 1 elements (4). Should switch to Set.
        set.add("a");
        set.add("b");
        set.add("c");
        set.add("d");
        assertEquals(4, set.size(), "Size should reflect compactSize() + 1 after crossing the threshold.");
    }

    /* --------------------------------------------------------------
     * 4. After clear – ensure internal sentinel resets and size() = 0.
     * -------------------------------------------------------------- */
    @Test
    void size_afterClear_returnsZero() {
        CompactSet<Integer> set = new TinyCompactSet<>();
        // Populate with a mixture of representations (array then Set)
        set.add(1);
        set.add(2);
        // still array‑backed (threshold = 3)
        set.add(3);
        // forces conversion to Set
        set.add(4);
        assertTrue(set.size() > 0, "Pre‑condition: set should contain elements before clear.");
        set.clear();
        assertEquals(0, set.size(), "Size after clear() must be 0.");
    }
}