package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_equals_Test {

    private ConcurrentSet<Integer> concurrentSet;

    @BeforeEach
    void setupBeforeEach() {
        concurrentSet = new ConcurrentSet<>();
    }

    static Stream<Set<Integer>> emptySetProvider() {
        return Stream.of(new HashSet<>(), new TreeSet<>(), Collections.emptySet());
    }

    @Test
    void equalsSameInstanceReturnsTrue() {
        assertTrue(concurrentSet.equals(concurrentSet), "A set must be equal to itself");
    }

    @Test
    void equalsWithNullReturnsFalse() {
        assertFalse(concurrentSet.equals(null), "A set must not be equal to null");
    }

    @Test
    void equalsWithNonSetObjectReturnsFalse() {
        assertFalse(concurrentSet.equals("not a set"), "A set must not be equal to an object that is not a Set");
    }

    @Test
    void equalsWithDifferentSizeReturnsFalse() {
        concurrentSet.addAll(Arrays.asList(1, 2, 3));
        Set<Integer> other = new HashSet<>(Arrays.asList(1, 2));
        assertFalse(concurrentSet.equals(other), "Sets with different sizes must not be equal");
    }

    @Test
    void equalsWithSameElementsReturnsTrue() {
        concurrentSet.addAll(Arrays.asList(1, 2, 3));
        Set<Integer> other = new HashSet<>(Arrays.asList(3, 2, 1));
        assertTrue(concurrentSet.equals(other), "Sets containing the same elements must be equal");
    }

    @Test
    void equalsWhenOtherMissingElementReturnsFalse() {
        concurrentSet.addAll(Arrays.asList(1, 2, 3));
        // missing 3
        Set<Integer> other = new HashSet<>(Arrays.asList(1, 2));
        assertFalse(concurrentSet.equals(other), "If the other set does not contain an element from this set, equality must be false");
    }

    @Test
    void equalsHandlesNullElementsCorrectly() {
        concurrentSet.addAll(Arrays.asList(1, null, 3));
        Set<Object> other = new HashSet<>(Arrays.asList(null, 3, 1));
        assertTrue(concurrentSet.equals(other), "Sets that both contain null and the same non‑null elements must be equal");
    }

    @Test
    void equalsWhenOtherContainsNullButThisDoesNotReturnsFalse() {
        concurrentSet.addAll(Arrays.asList(1, 2, 3));
        Set<Object> other = new HashSet<>(Arrays.asList(1, 2, null));
        assertFalse(concurrentSet.equals(other), "If one set contains null and the other does not, equality must be false");
    }

    @Test
    void equalsWhenOtherContainsNullAndThisDoesReturnsFalse() {
        concurrentSet.addAll(Arrays.asList(1, null, 3));
        Set<Object> other = new HashSet<>(Arrays.asList(1, 3, 4));
        assertFalse(concurrentSet.equals(other), "If the other set lacks the null element present in this set, equality must be false");
    }

    @Test
    void equalsWhenOtherContainsThrowsExceptionReturnsFalse(@Mock Set<Integer> mockOther) {
        // Arrange: same size, but contains() throws NPE for any element
        concurrentSet.addAll(Arrays.asList(1, 2));
        when(mockOther.size()).thenReturn(2);
        when(mockOther.contains(any())).thenThrow(new NullPointerException());
        // Act & Assert
        assertFalse(concurrentSet.equals(mockOther), "If other.contains throws an exception, equals must return false");
    }

    @Test
    void equalsWhenOtherContainsThrowsClassCastExceptionReturnsFalse(@Mock Set<Integer> mockOther) {
        // Arrange: same size, but contains() throws ClassCastException
        concurrentSet.addAll(Arrays.asList(1, 2));
        when(mockOther.size()).thenReturn(2);
        when(mockOther.contains(any())).thenThrow(new ClassCastException());
        // Act & Assert
        assertFalse(concurrentSet.equals(mockOther), "If other.contains throws a ClassCastException, equals must return false");
    }

    /**
     * Two empty sets (the ConcurrentSet under test and any other Set implementation)
     * must be considered equal.
     */
    @ParameterizedTest(name = "empty set comparison with {0}")
    @MethodSource("emptySetProvider")
    void equalsEmptySets_ReturnsTrue(Set<Integer> other) {
        // both sets are empty at this point
        assertTrue(concurrentSet.equals(other), "Two empty sets must be equal");
    }

    /**
     * When both sets contain exactly one {@code null} element and have the same size,
     * {@code equals} should return {@code true}.
     */
    @Test
    void equalsBothContainOnlyNull_ReturnsTrue() {
        concurrentSet.add(null);
        Set<Object> other = new HashSet<>(Collections.singletonList(null));
        assertTrue(concurrentSet.equals(other), "Both sets contain only null and have the same size, therefore they must be equal");
    }

    /**
     * Verify that a {@code ConcurrentSet} with elements [1,2,3] is equal to a
     * {@code HashSet} with the same elements, demonstrating that concrete
     * implementations do not affect equality.
     */
    @Test
    void equalsSameElementsDifferentImplementations_ReturnsTrue() {
        concurrentSet.addAll(Arrays.asList(1, 2, 3));
        Set<Integer> other = new HashSet<>(Arrays.asList(3, 2, 1));
        assertTrue(concurrentSet.equals(other), "Sets with the same elements must be equal regardless of their concrete classes");
    }

    /**
     * When the other set has the same size but is missing an element,
     * {@code equals} must return {@code false}.
     */
    @Test
    void equalsSameSizeMissingElement_ReturnsFalse() {
        concurrentSet.addAll(Arrays.asList(1, 2, 3));
        // other set has same size (3) but lacks element 2
        Set<Integer> other = new HashSet<>(Arrays.asList(1, 3, 4));
        assertFalse(concurrentSet.equals(other), "Same size but missing element should cause equality to be false");
    }

    /**
     * A {@code TreeSet} that throws {@code ClassCastException} during {@code contains}
     * (because it mixes incomparable types) must cause {@code equals} to return {@code false}.
     */
//     @Test
//     void equalsOtherSetThrowsClassCastException_ReturnsFalse() {
//         // Mix Integer and String in the ConcurrentSet – allowed now that the generic type is Object
//         concurrentSet.addAll(Arrays.asList(1, "a"));
//         // Simulate a Set that throws ClassCastException on contains()
//         @SuppressWarnings("unchecked")
//         Set<Object> mockOther = mock(Set.class);
//         when(mockOther.size()).thenReturn(2);
//         when(mockOther.contains(any())).thenThrow(new ClassCastException());
//         assertFalse(concurrentSet.equals(mockOther), "If the other Set throws ClassCastException during contains, equals must return false");
//     }

    /**
     * Both sets contain a single {@code null} element and are otherwise empty.
     * Equality must be {@code true}.
     */
    @Test
    void equalsBothContainNullSingleElement_ReturnsTrue() {
        concurrentSet.add(null);
        Set<Object> other = new HashSet<>(Collections.singletonList(null));
        assertTrue(concurrentSet.equals(other), "Both sets contain a single null element, therefore they must be equal");
    }

    /**
     * The ConcurrentSet contains {@code null} while the other set does not.
     * Equality must be {@code false}.
     */
    @Test
    void equalsThisContainsNullOtherDoesNot_ReturnsFalse() {
        concurrentSet.add(null);
        // empty set
        Set<Object> other = new HashSet<>();
        assertFalse(concurrentSet.equals(other), "If this set contains null but the other does not, equality must be false");
    }
}