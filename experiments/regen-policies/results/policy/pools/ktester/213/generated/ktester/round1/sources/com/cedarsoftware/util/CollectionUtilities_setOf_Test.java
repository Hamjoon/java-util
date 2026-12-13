package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CollectionUtilities_setOf_Test {

    private static class BadHash {

        @Override
        public int hashCode() {
            throw new IllegalStateException("Bad hashCode");
        }

        @Override
        public boolean equals(Object obj) {
            return this == obj;
        }
    }

    private static class BadEquals {

        @Override
        public int hashCode() {
            return 42;
        }

        @Override
        public boolean equals(Object obj) {
            throw new IllegalArgumentException("Bad equals");
        }
    }

    private static Stream<Arguments> distinctElementsProvider() {
        return Stream.of(Arguments.of(new Integer[] { 1, 2, 3, 4, 5 }, List.of(1, 2, 3, 4, 5)), Arguments.of(new String[] { "a", "b", "c" }, List.of("a", "b", "c")));
    }

    private static Stream<Arguments> duplicateElementsProvider() {
        return Stream.of(Arguments.of(new Integer[] { 1, 2, 2, 3, 1 }, Set.of(1, 2, 3)), Arguments.of(new String[] { "x", "y", "x", "z", "y" }, Set.of("x", "y", "z")));
    }

    private static Stream<Arguments> nullElementProvider() {
        return Stream.of(Arguments.of(new Object[] { null, "beta", null }, List.of(null, "beta")));
    }

    private static Stream<Arguments> orderPreservationProvider() {
        return Stream.of(Arguments.of(new String[] { "b", "a", "c", "b" }, List.of("b", "a", "c")));
    }

    private static Stream<Arguments> largeNumberProvider() {
        Integer[] many = new Integer[100];
        for (int i = 0; i < many.length; i++) many[i] = i;
        return Stream.of(Arguments.of(many, List.of(many)));
    }

    @Test
    @DisplayName("setOf(null) returns an immutable empty set")
    void setOf_NullInput_ReturnsEmptyUnmodifiableSet() {
        Set<Object> result = CollectionUtilities.setOf((Object[]) null);
        assertNotNull(result, "Result should never be null");
        assertTrue(result.isEmpty(), "Resulting set must be empty");
        assertThrows(UnsupportedOperationException.class, () -> result.add(new Object()), "Returned set must be unmodifiable");
    }

    @Test
    @DisplayName("setOf() with zero arguments returns an immutable empty set")
    void setOf_EmptyArray_ReturnsEmptyUnmodifiableSet() {
        Set<String> result = CollectionUtilities.setOf();
        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> result.add("test"));
    }

    @Test
    @DisplayName("setOf(single element) returns an immutable set containing that element")
    void setOf_SingleElement_ReturnsSingletonSet() {
        String element = "alpha";
        Set<String> result = CollectionUtilities.setOf(element);
        assertEquals(1, result.size());
        assertTrue(result.contains(element));
        assertThrows(UnsupportedOperationException.class, () -> result.remove(element));
    }

    @Test
    @DisplayName("setOf(multiple distinct elements) preserves insertion order")
    void setOf_MultipleElements_PreservesInsertionOrder() {
        String a = "a";
        String b = "b";
        String c = "c";
        Set<String> result = CollectionUtilities.setOf(a, b, c);
        assertEquals(3, result.size());
        assertTrue(result.containsAll(Set.of(a, b, c)));
        Iterator<String> it = result.iterator();
        assertEquals(a, it.next());
        assertEquals(b, it.next());
        assertEquals(c, it.next());
    }

    @Test
    @DisplayName("setOf(duplicate elements) eliminates duplicates")
    void setOf_DuplicateElements_EliminatesDuplicates() {
        Set<Integer> result = CollectionUtilities.setOf(1, 2, 2, 3, 1);
        assertEquals(3, result.size(), "Duplicates should be removed");
        assertTrue(result.containsAll(Set.of(1, 2, 3)));
    }

    @Test
    @DisplayName("Returned set is unmodifiable – any mutating operation throws")
    void setOf_ReturnedSetIsUnmodifiable() {
        Set<String> result = CollectionUtilities.setOf("x", "y");
        assertThrows(UnsupportedOperationException.class, () -> result.add("z"));
        assertThrows(UnsupportedOperationException.class, () -> result.clear());
        assertThrows(UnsupportedOperationException.class, () -> result.remove("x"));
    }

    @Test
    @DisplayName("setOf(null) returns shared immutable empty set")
    void setOf_NullInput_ReturnsSharedEmptySet() {
        Set<Object> result = CollectionUtilities.setOf((Object[]) null);
        assertNotNull(result, "Result must never be null");
        assertTrue(result.isEmpty(), "Result must be empty");
        assertThrows(UnsupportedOperationException.class, () -> result.add(new Object()));
        // Store the instance for later comparison
        Set<Object> second = CollectionUtilities.setOf();
        assertSame(result, second, "Null and empty var‑args should return the same shared instance");
    }

    @Test
    @DisplayName("setOf() with zero arguments returns shared immutable empty set")
    void setOf_EmptyArray_ReturnsSharedEmptySet() {
        Set<String> result = CollectionUtilities.setOf();
        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> result.add("test"));
        // Compare with the instance returned for null input
        Set<String> fromNull = CollectionUtilities.setOf((String[]) null);
        assertSame(result, fromNull, "Empty var‑args and null var‑args must return the same instance");
    }

    @ParameterizedTest(name = "[{index}] distinct elements {0}")
    @MethodSource("distinctElementsProvider")
    @DisplayName("setOf(multiple distinct elements) preserves insertion order")
    void setOf_MultipleDistinctElements_PreservesOrder(Object[] items, List<?> expectedOrder) {
        @SuppressWarnings("unchecked")
        Set<Object> result = CollectionUtilities.setOf(items);
        assertEquals(expectedOrder.size(), result.size());
        assertTrue(result.containsAll(expectedOrder));
        // Verify iteration order matches first‑appearance order
        Iterator<Object> it = result.iterator();
        for (Object expected : expectedOrder) {
            assertEquals(expected, it.next());
        }
    }

    @ParameterizedTest(name = "[{index}] null element handling")
    @MethodSource("nullElementProvider")
    @DisplayName("setOf(array containing null) includes a single null entry")
    void setOf_NullElementInsideArray_IncludesNullOnce(Object[] items, List<?> expectedOrder) {
        @SuppressWarnings("unchecked")
        Set<Object> result = CollectionUtilities.setOf(items);
        assertEquals(expectedOrder.size(), result.size());
        assertTrue(result.containsAll(expectedOrder));
        // Ensure null appears only once
        long nullCount = result.stream().filter(Objects::isNull).count();
        assertEquals(1L, nullCount, "Null should appear exactly once");
    }

    @ParameterizedTest(name = "[{index}] order preservation")
    @MethodSource("orderPreservationProvider")
    @DisplayName("setOf(preserves first‑appearance order)")
    void setOf_OrderPreservation(Object[] items, List<?> expectedOrder) {
        @SuppressWarnings("unchecked")
        Set<Object> result = CollectionUtilities.setOf(items);
        Iterator<Object> it = result.iterator();
        for (Object expected : expectedOrder) {
            assertEquals(expected, it.next());
        }
    }

    @ParameterizedTest(name = "[{index}] large number of elements")
    @MethodSource("largeNumberProvider")
    @DisplayName("setOf(large array) handles many elements correctly")
    void setOf_LargeNumberOfElements(Integer[] items, List<Integer> expectedOrder) {
        Set<Integer> result = CollectionUtilities.setOf(items);
        assertEquals(100, result.size());
        // Verify order
        Iterator<Integer> it = result.iterator();
        for (int i = 0; i < expectedOrder.size(); i++) {
            assertEquals(i, it.next());
        }
    }

    @Test
    @DisplayName("Two successive non‑empty calls return different Set instances")
    void setOf_DistinctInstancesForDifferentCalls() {
        Set<String> first = CollectionUtilities.setOf("same");
        Set<String> second = CollectionUtilities.setOf("same");
        assertNotSame(first, second, "Each non‑empty call must create a new Set instance");
        assertEquals(first, second, "Content of the two sets must be equal");
    }

    @Test
    @DisplayName("setOf(element with failing hashCode) propagates exception")
    void setOf_ElementWithBadHash_ThrowsRuntimeException() {
        BadHash bad = new BadHash();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> CollectionUtilities.setOf(bad), "Exception from hashCode should propagate");
        assertEquals("Bad hashCode", ex.getMessage());
    }

    @Test
    @DisplayName("setOf(element with failing equals) propagates exception")
    void setOf_ElementWithBadEquals_ThrowsRuntimeException() {
        BadEquals bad = new BadEquals();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> CollectionUtilities.setOf(bad, bad), "Exception from equals should propagate");
        assertEquals("Bad equals", ex.getMessage());
    }
}