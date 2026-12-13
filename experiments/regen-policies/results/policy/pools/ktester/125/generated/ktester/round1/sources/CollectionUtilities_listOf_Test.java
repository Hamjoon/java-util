package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigInteger;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CollectionUtilities_listOf_Test {

    private static Stream<Arguments> nonEmptyInputProvider() {
        return Stream.of(Arguments.of(new String[] { "a", "b", "c" }, List.of("a", "b", "c")), Arguments.of(new Integer[] { 1, 2, 3, 4, 5 }, List.of(1, 2, 3, 4, 5)), Arguments.of(new Object[] { null, "x", null }, List.of(null, "x", null)), Arguments.of(new String[] { "dup", "dup", "dup" }, List.of("dup", "dup", "dup")), Arguments.of(new Boolean[] { true, false, true }, List.of(Boolean.TRUE, Boolean.FALSE, Boolean.TRUE)));
    }

    @Test
    void listOf_WithNullArray_ReturnsSharedEmptyUnmodifiableList() {
        List<String> result = CollectionUtilities.listOf((String[]) null);
        assertNotNull(result, "Result should never be null");
        assertTrue(result.isEmpty(), "Result should be empty");
        assertThrows(UnsupportedOperationException.class, () -> result.add("x"), "Result list must be unmodifiable");
    }

    @Test
    void listOf_WithNoElements_ReturnsSameSharedEmptyListInstance() {
        List<Integer> first = CollectionUtilities.listOf();
        List<Integer> second = CollectionUtilities.listOf();
        assertSame(first, second, "Empty calls should return the same shared instance");
        assertTrue(first.isEmpty(), "Returned list should be empty");
        assertThrows(UnsupportedOperationException.class, () -> first.add(1));
    }

    @Test
    void listOf_WithElements_ReturnsImmutableListContainingAllElementsInOrder() {
        List<String> result = CollectionUtilities.listOf("A", "B", "C");
        assertEquals(3, result.size(), "List size should match number of supplied items");
        assertEquals(Arrays.asList("A", "B", "C"), result, "List contents should preserve order");
        assertThrows(UnsupportedOperationException.class, () -> result.add("D"));
    }

    @Test
    void listOf_ModifyingOriginalArrayDoesNotAffectReturnedList() {
        String[] source = { "mutable", "array" };
        List<String> result = CollectionUtilities.listOf(source);
        // Mutate the source array after the call
        source[0] = "changed";
        source[1] = "values";
        // The returned list must still reflect the original values
        assertEquals(List.of("mutable", "array"), result, "Returned list must be independent of the source array");
    }

    @Test
    void listOf_NullAndEmptyReturnSameInstance() {
        List<Object> fromNull = CollectionUtilities.listOf((Object[]) null);
        List<Object> fromEmpty = CollectionUtilities.listOf();
        assertSame(fromNull, fromEmpty, "null and empty var‑args must yield the same shared instance");
    }

    @ParameterizedTest(name = "listOf with items {0} should return immutable list {1}")
    @MethodSource("nonEmptyInputProvider")
    void listOf_WithElements_ReturnsImmutableList(Object[] items, List<?> expected) {
        //noinspection unchecked
        List<Object> result = CollectionUtilities.listOf(items);
        assertEquals(expected.size(), result.size(), "Size mismatch");
        assertEquals(expected, result, "Content/order mismatch");
        assertThrows(UnsupportedOperationException.class, () -> result.add("new"), "List must be immutable");
    }

    @Test
    void listOf_LargeInput_OrderPreservedAndImmutable() {
        Integer[] large = new Integer[100];
        for (int i = 0; i < large.length; i++) {
            large[i] = i;
        }
        List<Integer> result = CollectionUtilities.listOf(large);
        assertEquals(100, result.size(), "Expected 100 elements");
        for (int i = 0; i < 100; i++) {
            assertEquals(i, result.get(i), "Element at index " + i + " is out of order");
        }
        assertThrows(UnsupportedOperationException.class, () -> result.remove(0));
    }

    @Test
    void listOf_WithBigInteger_SubclassInferenceWorks() {
        BigInteger bi1 = new BigInteger("12345678901234567890");
        BigInteger bi2 = new BigInteger("98765432109876543210");
        List<BigInteger> result = CollectionUtilities.listOf(bi1, bi2);
        assertEquals(List.of(bi1, bi2), result, "BigInteger elements must be preserved in order");
        // Verify compile‑time type inference (the list is indeed List<BigInteger>)
        assertTrue(result.get(0) instanceof BigInteger);
        assertThrows(UnsupportedOperationException.class, () -> result.clear());
    }

    @Test
    void listOf_IteratorRemoveThrowsUnsupportedOperationException() {
        List<String> result = CollectionUtilities.listOf("iter", "test");
        Iterator<String> it = result.iterator();
        assertTrue(it.hasNext(), "Iterator should have elements");
        // advance once
        it.next();
        assertThrows(UnsupportedOperationException.class, it::remove, "Iterator.remove() must throw UnsupportedOperationException");
    }

    @Test
    void listOf_ToArrayReturnsCorrectArray() {
        Boolean[] input = { true, false, true };
        List<Boolean> result = CollectionUtilities.listOf(input);
        Object[] array = result.toArray();
        assertArrayEquals(new Object[] { Boolean.TRUE, Boolean.FALSE, Boolean.TRUE }, array, "toArray() must return an array with the same elements and order");
    }

    @Test
    void listOf_SingleNullElement_ReturnsListWithOneNull() {
        List<Object> result = CollectionUtilities.listOf((Object) null);
        assertEquals(1, result.size(), "List size should be 1");
        assertNull(result.get(0), "The sole element must be null");
        assertThrows(UnsupportedOperationException.class, () -> result.add("x"));
    }

    @Test
    void listOf_DuplicateElementsPreserved() {
        List<String> result = CollectionUtilities.listOf("dup", "dup", "dup");
        assertEquals(List.of("dup", "dup", "dup"), result, "All duplicate occurrences must be retained in order");
        assertThrows(UnsupportedOperationException.class, () -> result.remove(0));
    }
}