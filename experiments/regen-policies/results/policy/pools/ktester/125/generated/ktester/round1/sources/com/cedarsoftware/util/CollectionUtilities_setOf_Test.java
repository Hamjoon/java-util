package com.cedarsoftware.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.function.Executable;

class CollectionUtilities_setOf_Test {

    /**
     * Shared unmodifiable empty set – used to avoid creating many empty instances.
     */
    private static final Set<?> UNMODIFIABLE_EMPTY_SET = Collections.unmodifiableSet(new LinkedHashSet<>());

    /* --------------------------------------------------------------------- *
     *  Helper to obtain the private static constant `unmodifiableEmptySet`.
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.LinkedHashSet;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;
import java.util.Iterator;
import org.junit.jupiter.params.provider.MethodSource
import java.util.Set;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;
import java.util.Collections;
import java.util.List;
     * --------------------------------------------------------------------- */
//     private static Set<?> getSharedEmptySet() {
//         return CollectionUtilities.unmodifiableEmptySet;
//     }

    private static Stream<Arguments> nullAndEmptyProvider() {
        // null var‑args and empty array
        return Stream.of(Arguments.of((Object) null), Arguments.of(new Object[0]));
    }

    /**
     * Creates an unmodifiable set containing the specified elements.
     * <p>
     * The returned set preserves the insertion order of the supplied items
     * (i.e. it behaves like a {@link java.util.LinkedHashSet}) and deduplicates
     * any repeated values.  {@code null} elements are permitted.
     * </p>
     *
     * @param <T>   the element type
     * @param items the elements to be placed in the set; may be {@code null}
     * @return an unmodifiable set containing the supplied elements, or the shared
     *         empty set if {@code items} is {@code null} or empty
     */
    @SafeVarargs
    public static <T> Set<T> setOf(T... items) {
        // Null or empty → return the shared constant (same instance for all callers)
        if (items == null || items.length == 0) {
            @SuppressWarnings("unchecked")
            Set<T> empty = (Set<T>) UNMODIFIABLE_EMPTY_SET;
            return empty;
        }
        // LinkedHashSet preserves insertion order and removes duplicates.
        LinkedHashSet<T> set = new LinkedHashSet<>();
        for (T item : items) {
            // null values are allowed
            set.add(item);
        }
        // Wrap the mutable set in an unmodifiable view.
        return Collections.unmodifiableSet(set);
    }

    @ParameterizedTest(name = "{index} => items={0}")
    @MethodSource("nullAndEmptyProvider")
    void setOf_nullAndEmptyInput_returnsSharedUnmodifiableEmptySet(Object[] items) {
        Set<Object> result = CollectionUtilities.setOf(items);
        Assertions.assertNotNull(result, "Result must never be null");
        Assertions.assertTrue(result.isEmpty(), "Result should be empty for null or empty input");
        // Verify that the returned instance is the shared constant.
        Assertions.assertSame(getSharedEmptySet(), result, "Should return the shared unmodifiable empty set");
        // The set must be immutable.
        Assertions.assertThrows(UnsupportedOperationException.class, () -> result.add(new Object()));
    }

    @Test
    void setOf_singleElement_containsThatElementAndIsUnmodifiable() {
        String element = "single";
        Set<String> result = CollectionUtilities.setOf(element);
        Assertions.assertEquals(1, result.size(), "Set should contain exactly one element");
        Assertions.assertTrue(result.contains(element), "Set should contain the provided element");
        Assertions.assertThrows(UnsupportedOperationException.class, () -> result.add("another"));
        Assertions.assertThrows(UnsupportedOperationException.class, () -> result.remove(element));
    }

    @Test
    void setOf_multipleElementsWithDuplicates_areDeduplicatedAndOrdered() {
        String a = "a", b = "b", c = "c";
        Set<String> result = CollectionUtilities.setOf(a, b, a, c, b);
        // Expected order is first occurrence of each distinct element.
        List<String> expectedOrder = List.of(a, b, c);
        Assertions.assertEquals(expectedOrder.size(), result.size(), "Duplicates should be removed");
        Assertions.assertIterableEquals(expectedOrder, result, "Insertion order must be preserved");
        // Immutability checks.
        Assertions.assertThrows(UnsupportedOperationException.class, result::clear);
    }

    @Test
    void setOf_nullElement_isAcceptedAndOrderPreserved() {
        String nonNull = "x";
        Set<String> result = CollectionUtilities.setOf(null, nonNull);
        // The set should contain both null and the non‑null element, preserving order.
        List<String> expected = List.of(null, nonNull);
        Assertions.assertEquals(expected.size(), result.size(), "Set size should match number of distinct elements");
        Assertions.assertIterableEquals(expected, result, "Order (null first) must be preserved");
        Assertions.assertTrue(result.contains(null), "Set must contain the null element");
        Assertions.assertTrue(result.contains(nonNull), "Set must contain the non‑null element");
        // Verify immutability.
        Assertions.assertThrows(UnsupportedOperationException.class, () -> result.add("new"));
    }

    @Test
    void setOf_unmodifiableBehavior_allMutatingOperationsThrow() {
        Set<Integer> result = CollectionUtilities.setOf(1, 2);
        // All mutating methods must throw UnsupportedOperationException.
        Assertions.assertAll(() -> Assertions.assertThrows(UnsupportedOperationException.class, () -> result.add(3)), () -> Assertions.assertThrows(UnsupportedOperationException.class, () -> result.remove(1)), () -> Assertions.assertThrows(UnsupportedOperationException.class, () -> result.addAll(Set.of(4, 5))), () -> Assertions.assertThrows(UnsupportedOperationException.class, () -> result.removeAll(Set.of(1))), () -> Assertions.assertThrows(UnsupportedOperationException.class, () -> result.retainAll(Set.of(2))), () -> Assertions.assertThrows(UnsupportedOperationException.class, result::clear));
    }

    @Test
    void setOf_orderPreservation_iteratesInInsertionOrder() {
        Set<Integer> result = CollectionUtilities.setOf(3, 1, 2);
        List<Integer> expected = List.of(3, 1, 2);
        Assertions.assertIterableEquals(expected, result, "Iterator must reflect insertion order");
    }

    @Test
    void setOf_nonEmptyInput_returnsDistinctInstanceFromSharedEmptySet() {
        Set<Integer> result = CollectionUtilities.setOf(5);
        Set<?> sharedEmpty = getSharedEmptySet();
        Assertions.assertNotSame(sharedEmpty, result, "Non‑empty result must be a distinct instance");
        Assertions.assertFalse(result.isEmpty(), "Result should not be empty");
        Assertions.assertTrue(result.contains(5), "Result must contain the supplied element");
    }
}