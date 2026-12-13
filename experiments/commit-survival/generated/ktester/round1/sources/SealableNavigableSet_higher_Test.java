package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.*;

class SealableNavigableSet_higher_Test {

    private SealableNavigableSet<Integer> set;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    private SealableNavigableSet<Integer> intSet;

    @BeforeEach
    void setupBeforeEach() {
        // natural ordering set
        set = new SealableNavigableSet<>(sealedSupplier);
        set.add(10);
        set.add(20);
        set.add(30);
        // natural ordering integer set used by a few simple tests
        intSet = new SealableNavigableSet<>(sealedSupplier);
        intSet.add(10);
        intSet.add(20);
        intSet.add(30);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset sealed flag for the next test
        sealedState = false;
        sealedState = false;
    }

    @Test
    void higherReturnsNextElementInNaturalOrder() {
        assertEquals(20, intSet.higher(10), "higher(10) should return 20");
        assertEquals(30, intSet.higher(20), "higher(20) should return 30");
    }

    @Test
    void higherReturnsNullWhenNoHigherElementExists() {
        assertNull(intSet.higher(30), "higher(30) should return null because 30 is the greatest element");
        assertNull(intSet.higher(40), "higher(40) should return null because 40 is greater than any element in the set");
    }

    @Test
    void higherWorksWhenSetIsSealed() {
        // put the set into sealed (read‑only) mode
        sealedState = true;
        // The higher method must still be callable and must not be affected by the sealed state
        assertDoesNotThrow(() -> {
            Integer result = set.higher(10);
            assertEquals(20, result);
        });
    }

    @Test
    void higherRespectsCustomComparator() {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        SealableNavigableSet<Integer> reverseSet = new SealableNavigableSet<>(reverse, sealedSupplier);
        reverseSet.add(10);
        reverseSet.add(20);
        reverseSet.add(30);
        // In descending order, the element greater than 20 is 10
        assertEquals(10, reverseSet.higher(20), "With reverse comparator, higher(20) should return 10");
        // The greatest element (according to reverse order) is 10, so higher(10) is null
        assertNull(reverseSet.higher(10), "With reverse comparator, higher(10) should return null");
    }

    @Test
    void higherHandlesNullArgumentWhenSetContainsNull() {
        // The original test class adds a null element; we replicate that scenario
        set.add(null);
        // According to NavigableSet contract, higher(null) returns the least *non‑null* element
        assertEquals(10, set.higher(null), "higher(null) should return the smallest non‑null element");
    }

    /* -------------------------------------------------------------
     *  Parameterized tests for the "basic behavior" group
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] higher({0}) ⇒ {1}")
    @CsvSource({ // empty set – any argument returns null
    "'any',null,empty", // single element set – higher of that element is null
    "'A',null,single", // argument smaller than smallest element
    "'A','B',list", // normal progression
    "'B','C',list", "'C','D',list", "'D',null,largest", // null argument – TreeSet throws NPE (expected handled separately)
    "'null','NPE',nullarg" })
    void higherBasicBehavior(String input, String expected, String scenario) {
        // Build the appropriate set for each scenario
        NavigableSet<String> backing;
        switch(scenario) {
            case "empty":
                backing = new TreeSet<>();
                break;
            case "single":
                backing = new TreeSet<>(Collections.singleton("A"));
                break;
            case "list":
                backing = new TreeSet<>(Arrays.asList("B", "C", "D"));
                break;
            case "largest":
                backing = new TreeSet<>(Arrays.asList("B", "C", "D"));
                break;
            case "nullarg":
                // TreeSet does not allow null elements for natural ordering
                backing = new TreeSet<>(Arrays.asList("A", "B"));
                break;
            default:
                throw new IllegalArgumentException("Unexpected scenario");
        }
        SealableNavigableSet<String> set = new SealableNavigableSet<>(backing, sealedSupplier);
        if ("NPE".equals(expected)) {
            assertThrows(NullPointerException.class, () -> set.higher(null), "higher(null) should throw NullPointerException");
            return;
        }
        String result = set.higher("null".equals(input) ? null : input);
        if ("null".equals(expected)) {
            assertNull(result, "higher(" + input + ") should return null");
        } else {
            assertEquals(expected, result, "higher(" + input + ") should return " + expected);
        }
    }

    /* -------------------------------------------------------------
     *  Tests for custom length comparator
     * ------------------------------------------------------------- */
    @Test
    void higherWithLengthComparator() {
        Comparator<String> lengthComparator = Comparator.comparingInt(String::length);
        SealableNavigableSet<String> set = new SealableNavigableSet<>(lengthComparator, sealedSupplier);
        // lengths 1,2,3
        set.addAll(Arrays.asList("a", "bb", "ccc"));
        // "aa" length 2 → next greater length is 3 → "ccc"
        assertEquals("ccc", set.higher("aa"), "higher(\"aa\") should return \"ccc\"");
        // "bbbb" length 4 exceeds all → null
        assertNull(set.higher("bbbb"), "higher(\"bbbb\") should return null");
    }

    /* -------------------------------------------------------------
     *  Type‑mismatch tests
     * ------------------------------------------------------------- */
    @Test
    void higherTypeMismatchIntegerIntoStringSet() {
        SealableNavigableSet<String> set = new SealableNavigableSet<>(sealedSupplier);
        set.addAll(Arrays.asList("A", "B", "C"));
        assertThrows(ClassCastException.class, () -> set.higher((String) (Object) 123), "Passing Integer to a String set should throw ClassCastException");
    }

    @Test
    void higherTypeMismatchBooleanIntoStringSetWithComparator() {
        Comparator<String> comp = Comparator.naturalOrder();
        SealableNavigableSet<String> set = new SealableNavigableSet<>(comp, sealedSupplier);
        set.addAll(Arrays.asList("A", "B", "C"));
        assertThrows(ClassCastException.class, () -> set.higher((String) (Object) true), "Passing Boolean to a String set should throw ClassCastException");
    }

    /* -------------------------------------------------------------
     *  Comparator that throws runtime exceptions
     * ------------------------------------------------------------- */
    @Test
    void higherComparatorThrowsIllegalArgumentException() {
        Comparator<String> badComp = (o1, o2) -> {
            if ("BAD".equals(o1) || "BAD".equals(o2))
                throw new IllegalArgumentException("Bad element encountered");
            return o1.compareTo(o2);
        };
        SealableNavigableSet<String> set = new SealableNavigableSet<>(badComp, sealedSupplier);
        set.addAll(Arrays.asList("GOOD", "BETTER"));
        // Insert the problematic element so that higher() will need to compare it
        set.add("BAD");
        assertThrows(IllegalArgumentException.class, () -> set.higher("BAD"), "Comparator should propagate IllegalArgumentException");
    }

    @Test
    void higherComparatorThrowsRuntimeException() {
        Comparator<String> runtimeComp = (o1, o2) -> {
            if ("trigger".equals(o1) || "trigger".equals(o2))
                throw new RuntimeException("Triggered");
            return o1.compareTo(o2);
        };
        SealableNavigableSet<String> set = new SealableNavigableSet<>(runtimeComp, sealedSupplier);
        set.addAll(Arrays.asList("alpha", "beta", "trigger"));
        assertThrows(RuntimeException.class, () -> set.higher("trigger"), "Comparator should propagate RuntimeException");
    }

    /* -------------------------------------------------------------
     *  Null underlying navSet defensive test (uses reflection)
     * ------------------------------------------------------------- */
    @Test
    void higherWhenUnderlyingNavSetIsNullThrowsNPE() throws Exception {
        // Create a normal set first
        SealableNavigableSet<String> set = new SealableNavigableSet<>(sealedSupplier);
        set.add("anything");
        // Use reflection to null out the private delegate field
        Field navSetField = SealableNavigableSet.class.getDeclaredField("navSet");
        navSetField.setAccessible(true);
        navSetField.set(set, null);
        assertThrows(NullPointerException.class, () -> set.higher("any"), "Calling higher() when the underlying navSet is null should throw NPE");
    }

    /* -------------------------------------------------------------
     *  Additional sanity test: higher after removal of an element
     * ------------------------------------------------------------- */
    @Test
    void higherReflectsCurrentStateAfterRemoval() {
        SealableNavigableSet<String> set = new SealableNavigableSet<>(sealedSupplier);
        set.addAll(Arrays.asList("A", "B", "C"));
        // Remove "C"
        assertTrue(set.remove("C"));
        // Now higher("B") should be null because "C" is gone
        assertNull(set.higher("B"), "After removing \"C\", higher(\"B\") must return null");
    }

    /* -------------------------------------------------------------
     *  Additional sanity test: higher after adding a new greatest element
     * ------------------------------------------------------------- */
    @Test
    void higherAfterAddingNewGreatestElement() {
        SealableNavigableSet<String> set = new SealableNavigableSet<>(sealedSupplier);
        set.addAll(Arrays.asList("A", "B", "C"));
        // new greatest element
        set.add("E");
        assertNull(set.higher("E"), "higher(\"E\") should return null as it is now the greatest");
    }
}
