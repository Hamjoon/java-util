package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_toArray_Test {

    private ConcurrentSet<Object> set;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test to guarantee isolation
        set = new ConcurrentSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the set in case a test forgets to do it (defensive)
        set.clear();
    }

    @Test
    void toArrayShouldReturnAllElementsIncludingNull() {
        // given
        set.addAll(Arrays.asList("a", null, "b"));
        // when
        Object[] array = set.toArray();
        // then
        assertEquals(3, array.length, "Array should contain three elements");
        List<Object> asList = Arrays.asList(array);
        assertTrue(asList.contains(null), "Array must contain the null element");
        assertTrue(asList.containsAll(Arrays.asList("a", "b")), "Array must contain 'a' and 'b'");
    }

    @Test
    void toArrayGenericShouldPreserveNullAndType() {
        // given
        set.addAll(Arrays.asList("x", null, "y"));
        // when – generic version with an empty target array
        String[] result = set.toArray(new String[0]);
        // then
        assertEquals(3, result.length, "Resulting generic array should have three elements");
        List<String> asList = Arrays.asList(result);
        assertTrue(asList.contains(null), "Generic array must contain null");
        assertTrue(asList.containsAll(Arrays.asList("x", "y")), "Generic array must contain 'x' and 'y'");
    }

    @Test
    void toArrayOnEmptySetReturnsEmptyArray() {
        // given – an empty set (already created in setup)
        // when
        Object[] empty = set.toArray();
        // then
        assertEquals(0, empty.length, "Empty set should produce an empty array");
    }

    @Test
    void toArrayReturnedArrayIsIndependentFromSet() {
        // given
        set.addAll(Arrays.asList("one", "two"));
        Object[] snapshot = set.toArray();
        // when – mutate the returned array
        snapshot[0] = "changed";
        // then – original set must remain unaffected
        assertTrue(set.contains("one"), "Original set should still contain 'one'");
        assertTrue(set.contains("two"), "Original set should still contain 'two'");
        assertFalse(set.contains("changed"), "Original set must not contain the mutated value");
    }

    @Test
    void toArrayWithPreSizedArrayLargerThanSet() {
        // given
        set.addAll(Arrays.asList(1, 2));
        // larger than needed, pre‑filled with sentinel values
        Integer[] target = new Integer[5];
        // extra element that should be overwritten with null per Set contract
        target[2] = 99;
        // when
        Integer[] result = set.toArray(target);
        // then
        assertSame(target, result, "When the supplied array is large enough, it should be returned");
        assertEquals(5, result.length, "Returned array length should be the original array length");
        List<Integer> asList = Arrays.asList(result);
        assertTrue(asList.subList(0, 2).containsAll(Arrays.asList(1, 2)), "First two positions must hold the set elements");
        assertNull(result[2], "The element following the last set entry must be set to null");
        // Remaining positions are unspecified by the Set contract; we only verify they are not the original sentinel
        assertNull(result[3], "Trailing positions should be null as per Set contract");
        assertNull(result[4], "Trailing positions should be null as per Set contract");
    }

    @Test
    void toArrayWithPreSizedArraySmallerThanSet() {
        // given
        set.addAll(Arrays.asList("a", "b", "c"));
        // smaller than the set size
        String[] small = new String[2];
        // when
        String[] result = set.toArray(small);
        // then
        assertNotSame(small, result, "A new array must be allocated when the supplied one is too small");
        assertEquals(3, result.length, "Resulting array length must match set size");
        List<String> asList = Arrays.asList(result);
        assertTrue(asList.containsAll(Arrays.asList("a", "b", "c")), "All set elements must be present");
    }

    @Test
    void toArrayHandlesNullSentinelConversion() {
        // given – the internal implementation stores null as a sentinel; we verify the conversion
        set.addAll(Collections.singletonList(null));
        // when
        Object[] array = set.toArray();
        // then
        assertEquals(1, array.length, "Array should have a single element");
        assertNull(array[0], "The sentinel should be converted back to null in the returned array");
    }

    @Test
    void toArraySingleElement() {
        // given – a set with exactly one non‑null element
        set.add("alpha");
        // when
        Object[] result = set.toArray();
        // then
        assertEquals(1, result.length, "Array length should be 1 for a single element");
        assertEquals("alpha", result[0], "The sole element must be the one that was added");
    }

    @Test
    void toArrayMultipleElementsWithoutNull() {
        // given – several distinct non‑null elements
        set.addAll(Arrays.asList("beta", "gamma", "delta"));
        // when
        Object[] result = set.toArray();
        // then
        assertEquals(3, result.length, "Array should contain three elements");
        List<Object> asList = Arrays.asList(result);
        // Order is unspecified – we only verify presence of all elements
        assertTrue(asList.containsAll(Arrays.asList("beta", "gamma", "delta")), "Array must contain all inserted elements");
    }

    @Test
    void toArrayCalledTwiceProducesIndependentArrays() {
        // given
        set.addAll(Arrays.asList("x", "y"));
        // when – obtain two arrays sequentially
        Object[] first = set.toArray();
        Object[] second = set.toArray();
        // then – they must be distinct instances
        assertNotSame(first, second, "Two calls to toArray() must return different array objects");
        // Mutating one must not affect the other nor the underlying set
        first[0] = "modified";
        assertFalse(set.contains("modified"), "Modifying the first array must not affect the set");
        assertEquals("x", second[0], "Second array must retain original values");
    }

    @Test
    void toArrayEmptySetRevalidation() {
        // given – after previous tests have run, create a fresh set instance
        ConcurrentSet<Object> freshSet = new ConcurrentSet<>();
        // when
        Object[] result = freshSet.toArray();
        // then
        assertEquals(0, result.length, "A newly created empty set must return an empty array");
    }

    @Test
    void toArrayCorruptedInternalSetThrowsNPE() throws Exception {
        // given – use reflection to corrupt the private backing field 'set'
        Field backingField = ConcurrentSet.class.getDeclaredField("set");
        backingField.setAccessible(true);
        // simulate corruption
        backingField.set(set, null);
        // when / then – invoking toArray() should throw NullPointerException
        assertThrows(NullPointerException.class, () -> set.toArray(), "Calling toArray() when the internal backing set is null must throw NPE");
    }
}
