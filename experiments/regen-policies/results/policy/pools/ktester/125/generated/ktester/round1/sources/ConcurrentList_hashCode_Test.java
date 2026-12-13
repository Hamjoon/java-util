package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_hashCode_Test {

    private List<Integer> emptyList;

    private List<Integer> populatedList;

    /**
     * Dummy element with a deterministic hashCode based on an internal value.
     */
    private static final class Dummy {

        private final int value;

        Dummy(int value) {
            this.value = value;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(value);
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof Dummy) && ((Dummy) o).value == this.value;
        }
    }

    /**
     * List that throws a RuntimeException when hashCode() is invoked.
     */
    private static class FaultyList<E> extends ArrayList<E> {

        @Override
        public int hashCode() {
            throw new RuntimeException("Deliberate exception from FaultyList");
        }
    }

    /**
     * List that overrides hashCode() to always return a constant (42).
     */
    private static class ConstantHashList<E> extends ArrayList<E> {

        @Override
        public int hashCode() {
            return 42;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh instances for each test
        emptyList = new ConcurrentList<>();
        populatedList = new ConcurrentList<>();
        populatedList.add(10);
        populatedList.add(20);
        populatedList.add(30);
    }

    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// empty list – ArrayList's hashCode for an empty list is 1
        Arguments.of("Empty underlying list", new ArrayList<>(), 1), // list with several non‑null elements
        Arguments.of("List with non‑null elements", Arrays.asList("alpha", "beta", "gamma"), List.of("alpha", "beta", "gamma").hashCode()), // list containing a null element
        Arguments.of("List containing null", Arrays.asList("foo", null, "bar"), List.of("foo", null, "bar").hashCode()), // underlying list that throws an exception in hashCode()
        Arguments.of("Faulty underlying list", new FaultyList<>(), RuntimeException.class), // null underlying list (constructor with null)
        Arguments.of("Null underlying list", null, NullPointerException.class));
    }

    @Test
    void hashCodeEmptyListMatchesUnderlying() {
        // Underlying list used by ConcurrentList when constructed with no‑arg ctor
        List<Integer> backing = new ArrayList<>();
        int expected = backing.hashCode();
        int actual = emptyList.hashCode();
        assertEquals(expected, actual, "hashCode of an empty ConcurrentList should match the hashCode of an empty backing list");
    }

    @Test
    void hashCodeWithElementsMatchesUnderlying() {
        // Build a plain ArrayList with the same elements
        List<Integer> backing = new ArrayList<>();
        backing.add(10);
        backing.add(20);
        backing.add(30);
        int expected = backing.hashCode();
        int actual = populatedList.hashCode();
        assertEquals(expected, actual, "hashCode should delegate to the backing list's hashCode for a populated list");
    }

    @Test
    void hashCodeChangesWhenListIsModified() {
        int hashBefore = populatedList.hashCode();
        // modify the list
        populatedList.add(40);
        int hashAfterAdd = populatedList.hashCode();
        assertNotEquals(hashBefore, hashAfterAdd, "hashCode should change after adding an element");
        // remove an element
        populatedList.remove(Integer.valueOf(20));
        int hashAfterRemove = populatedList.hashCode();
        assertNotEquals(hashAfterAdd, hashAfterRemove, "hashCode should change after removing an element");
    }

    @Test
    void hashCodeConsistentAcrossEqualLists() {
        List<Integer> listA = new ConcurrentList<>();
        List<Integer> listB = new ConcurrentList<>();
        listA.addAll(List.of(1, 2, 3));
        listB.addAll(List.of(1, 2, 3));
        assertEquals(listA.hashCode(), listB.hashCode(), "Two ConcurrentLists with equal contents should have identical hashCodes");
    }

    @Test
    void hashCodeDelegatesToWrappedList() {
        // Use a concrete list that we can query directly to ensure delegation
        List<Integer> backing = new ArrayList<>();
        backing.add(5);
        backing.add(15);
        backing.add(25);
        // Wrap the existing list
        List<Integer> wrapped = new ConcurrentList<>(backing);
        // The hashCode of the wrapper should be exactly the same as the backing list's hashCode
        assertEquals(backing.hashCode(), wrapped.hashCode(), "When wrapping an existing list, hashCode should be delegated to the wrapped list");
    }

    /* --------------------------------------------------------------
     *  Basic functionality – delegation to the backing list
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("basicFunctionalityProvider")
    void hashCodeBasicFunctionality(String description, List<?> underlying, Object expected) {
        // Wrap the supplied underlying list (or create a new ConcurrentList when null)
        List<?> concurrent;
        if (underlying == null) {
            // Construct with a null delegate to test NPE later
            concurrent = new ConcurrentList<>(null);
        } else {
            concurrent = new ConcurrentList<>(underlying);
        }
        if (expected instanceof Class && ((Class<?>) expected).isAssignableFrom(RuntimeException.class)) {
            // Expect an exception from the delegate's hashCode()
            assertThrows(RuntimeException.class, concurrent::hashCode, "Expected RuntimeException to be propagated from the underlying list");
        } else if (expected instanceof Class && ((Class<?>) expected).isAssignableFrom(NullPointerException.class)) {
            // Expect NPE when delegate is null
            assertThrows(NullPointerException.class, concurrent::hashCode, "Expected NullPointerException when underlying list is null");
        } else {
            int expectedHash = (int) expected;
            int actualHash = concurrent.hashCode();
            assertEquals(expectedHash, actualHash, "hashCode should match the delegate list's hashCode");
        }
    }

    /* --------------------------------------------------------------
     *  Consistency without mutation
     * -------------------------------------------------------------- */
    @Test
    void hashCodeConsistentWhenUnchanged() {
        List<String> backing = Arrays.asList("x", "y", "z");
        List<String> concurrent = new ConcurrentList<>(backing);
        int first = concurrent.hashCode();
        int second = concurrent.hashCode();
        assertEquals(first, second, "Calling hashCode() twice without mutation must return the same value");
    }

    /* --------------------------------------------------------------
     *  After modifications – add
     * -------------------------------------------------------------- */
    @Test
    void hashCodeChangesAfterAdd() {
        List<Integer> backing = new ArrayList<>(Arrays.asList(1, 2, 3));
        ConcurrentList<Integer> concurrent = new ConcurrentList<>(backing);
        int before = concurrent.hashCode();
        // add an element via the ConcurrentList (delegates to backing)
        concurrent.add(4);
        int after = concurrent.hashCode();
        assertNotEquals(before, after, "hashCode must change after adding an element");
        assertEquals(backing.hashCode(), after, "hashCode after add must match the backing list's hashCode");
    }

    /* --------------------------------------------------------------
     *  After modifications – remove
     * -------------------------------------------------------------- */
    @Test
    void hashCodeChangesAfterRemove() {
        List<String> backing = new ArrayList<>(Arrays.asList("a", "b", "c", "d"));
        ConcurrentList<String> concurrent = new ConcurrentList<>(backing);
        int before = concurrent.hashCode();
        // remove an element
        concurrent.remove("c");
        int after = concurrent.hashCode();
        assertNotEquals(before, after, "hashCode must change after removing an element");
        assertEquals(backing.hashCode(), after, "hashCode after remove must match the backing list's hashCode");
    }

    /* --------------------------------------------------------------
     *  Custom element hashCode (Dummy objects)
     * -------------------------------------------------------------- */
    @Test
    void hashCodeWithCustomElementHashCodes() {
        Dummy d1 = new Dummy(5);
        Dummy d2 = new Dummy(10);
        // duplicate hash value
        Dummy d3 = new Dummy(5);
        List<Dummy> backing = List.of(d1, d2, d3);
        ConcurrentList<Dummy> concurrent = new ConcurrentList<>(backing);
        assertEquals(backing.hashCode(), concurrent.hashCode(), "Elements with custom hashCode must be incorporated correctly");
    }

    /* --------------------------------------------------------------
     *  Large list (1000 integers)
     * -------------------------------------------------------------- */
    @Test
    void hashCodeLargeList() {
        List<Integer> backing = IntStream.range(0, 1000).boxed().collect(Collectors.toList());
        ConcurrentList<Integer> concurrent = new ConcurrentList<>(backing);
        assertEquals(backing.hashCode(), concurrent.hashCode(), "Large list hashCode should match the delegate's hashCode");
    }

    /* --------------------------------------------------------------
     *  Underlying list overrides hashCode (constant value)
     * -------------------------------------------------------------- */
    @Test
    void hashCodeUnderlyingConstantHashList() {
        ConstantHashList<Integer> backing = new ConstantHashList<>();
        backing.addAll(Arrays.asList(1, 2, 3));
        ConcurrentList<Integer> concurrent = new ConcurrentList<>(backing);
        assertEquals(42, concurrent.hashCode(), "ConcurrentList should return the constant hashCode provided by the delegate");
    }

    /* --------------------------------------------------------------
     *  Empty list after clear
     * -------------------------------------------------------------- */
    @Test
    void hashCodeAfterClearBecomesEmptyHash() {
        List<String> backing = new ArrayList<>(Arrays.asList("temp1", "temp2"));
        ConcurrentList<String> concurrent = new ConcurrentList<>(backing);
        // ensure non‑empty before clear
        assertNotEquals(1, concurrent.hashCode());
        // clear via the ConcurrentList (delegates to backing)
        concurrent.clear();
        assertEquals(1, concurrent.hashCode(), "After clearing, hashCode should equal that of an empty list (1)");
    }
}