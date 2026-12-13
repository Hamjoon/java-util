package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_hashCode_Test {

    private ConcurrentSet<Integer> intSet;

    private ConcurrentSet<String> stringSet;

    /**
     * Simple class whose {@code hashCode()} returns a predefined (possibly negative) value.
     */
    private static final class NegHash {

        private final int value;

        NegHash(int value) {
            this.value = value;
        }

        @Override
        public int hashCode() {
            return value;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof NegHash && ((NegHash) o).value == value;
        }
    }

    /**
     * Class that throws a {@link RuntimeException} when {@code hashCode()} is invoked.
     */
    private static final class ThrowingHash {

        @Override
        public int hashCode() {
            throw new RuntimeException("Intentional exception from hashCode");
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof ThrowingHash;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        intSet = new ConcurrentSet<>();
        stringSet = new ConcurrentSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly necessary but keeps the template tidy.
        intSet = null;
        stringSet = null;
    }

    static Stream<Arguments> emptySetProvider() {
        return Stream.of(arguments(Collections.emptyList(), 0));
    }

    static Stream<Arguments> singleElementProvider() {
        return Stream.of(// Integer 5 → hashCode 5
        arguments(Arrays.asList(5), 5), // String "test" → pre‑computed hashCode
        arguments(Arrays.asList("test"), "test".hashCode()));
    }

    static Stream<Arguments> multipleDistinctProvider() {
        return Stream.of(// Integers 1,2,3 → sum = 6
        arguments(Arrays.asList(1, 2, 3), 1 + 2 + 3), // Strings "a","b","c" → 97+98+99 = 294
        arguments(Arrays.asList("a", "b", "c"), "a".hashCode() + "b".hashCode() + "c".hashCode()));
    }

    static Stream<Arguments> duplicateHandlingProvider() {
        return Stream.of(// [5,5] → only one distinct element
        arguments(Arrays.asList(5, 5), 5), // ["dup","dup","unique"] → dup + unique
        arguments(Arrays.asList("dup", "dup", "unique"), "dup".hashCode() + "unique".hashCode()));
    }

    static Stream<Arguments> nullElementsProvider() {
        return Stream.of(// [null] → 0
        arguments(Arrays.asList((Object) null), 0), // [null,10] → 10
        arguments(Arrays.asList(null, 10), 10));
    }

    static Stream<Arguments> overflowProvider() {
        return Stream.of(// Integer.MAX_VALUE + 1 → overflow to Integer.MIN_VALUE
        arguments(Arrays.asList(Integer.MAX_VALUE, 1), Integer.MIN_VALUE), // 2147483640 + 10 → overflow to -2147483646
        arguments(Arrays.asList(2147483640, 10), -2147483646));
    }

    static Stream<Arguments> negativeHashProvider() {
        return Stream.of(// Single NegHash(-5)
        arguments(Arrays.asList(new NegHash(-5)), -5), // Two NegHash objects: -5 + -10 = -15
        arguments(Arrays.asList(new NegHash(-5), new NegHash(-10)), -15));
    }

    static Stream<Arguments> exceptionProvider() {
        return Stream.of(// Single ThrowingHash instance
        arguments(Arrays.asList(new ThrowingHash()), RuntimeException.class), // Mixed collection where one element throws
        arguments(Arrays.asList(1, new ThrowingHash(), 2), RuntimeException.class));
    }

    @Test
    void hashCodeEmptySet_isZero() {
        assertEquals(0, intSet.hashCode(), "hashCode of an empty ConcurrentSet must be 0");
    }

    @Test
    void hashCodeWithNonNullElements_isSumOfElementHashCodes() {
        // 1,2,3 are distinct
        intSet.addAll(Arrays.asList(1, 2, 3));
        int expected = Integer.valueOf(1).hashCode() + Integer.valueOf(2).hashCode() + Integer.valueOf(3).hashCode();
        assertEquals(expected, intSet.hashCode(), "hashCode should be the sum of the hash codes of the contained items");
    }

    @Test
    void hashCodeIgnoresNullElements() {
        // The set implementation treats null specially, but hashCode adds 0 for null.
        stringSet.addAll(Arrays.asList("a", null, "b"));
        // null contributes 0
        int expected = "a".hashCode() + "b".hashCode();
        assertEquals(expected, stringSet.hashCode(), "null elements must contribute 0 to the hashCode sum");
    }

    @Test
    void hashCodeIsOrderIndependent() {
        // Build two sets with the same elements added in different orders.
        ConcurrentSet<Integer> setA = new ConcurrentSet<>();
        ConcurrentSet<Integer> setB = new ConcurrentSet<>();
        setA.addAll(Arrays.asList(5, 1, 3));
        setB.addAll(Arrays.asList(3, 5, 1));
        assertEquals(setA.hashCode(), setB.hashCode(), "hashCode must be independent of insertion order because it sums hash codes");
    }

    @Test
    void hashCodeReflectsMutations() {
        intSet.add(10);
        int initialHash = intSet.hashCode();
        intSet.add(20);
        int afterAddHash = intSet.hashCode();
        assertEquals(initialHash + Integer.valueOf(20).hashCode(), afterAddHash, "Adding an element must increase the hashCode by that element's hashCode");
        intSet.remove(10);
        int afterRemoveHash = intSet.hashCode();
        assertEquals(afterAddHash - Integer.valueOf(10).hashCode(), afterRemoveHash, "Removing an element must decrease the hashCode by that element's hashCode");
    }

    @Test
    void hashCodeMatchesJavaSetImplementationForSameElements() {
        // Use a regular HashSet as a reference – its hashCode also sums element hash codes.
        Set<Integer> reference = new HashSet<>(Arrays.asList(7, 8, 9));
        intSet.addAll(reference);
        assertEquals(reference.hashCode(), intSet.hashCode(), "ConcurrentSet.hashCode should produce the same result as java.util.HashSet.hashCode for identical contents");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[Empty Set] {index}")
    @MethodSource("emptySetProvider")
    void hashCode_EmptySet(List<Object> initialElements, int expected) {
        ConcurrentSet<Object> set = new ConcurrentSet<>();
        // No elements to add – the list is guaranteed to be empty.
        assertEquals(expected, set.hashCode(), "Empty set must produce hashCode 0");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[Single Element] {index}")
    @MethodSource("singleElementProvider")
    void hashCode_SingleElement(List<Object> initialElements, int expected) {
        ConcurrentSet<Object> set = new ConcurrentSet<>();
        initialElements.forEach(set::add);
        assertEquals(expected, set.hashCode(), "Hash code of a set with a single element should equal that element's hashCode");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[Multiple Distinct] {index}")
    @MethodSource("multipleDistinctProvider")
    void hashCode_MultipleDistinctElements(List<Object> initialElements, int expected) {
        ConcurrentSet<Object> set = new ConcurrentSet<>();
        initialElements.forEach(set::add);
        assertEquals(expected, set.hashCode(), "Hash code must be the sum of the distinct elements' hash codes");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[Duplicate Handling] {index}")
    @MethodSource("duplicateHandlingProvider")
    void hashCode_DuplicateHandling(List<Object> initialElements, int expected) {
        ConcurrentSet<Object> set = new ConcurrentSet<>();
        initialElements.forEach(set::add);
        assertEquals(expected, set.hashCode(), "Duplicates must not affect the resulting hashCode");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[Null Elements] {index}")
    @MethodSource("nullElementsProvider")
    void hashCode_NullElements(List<Object> initialElements, int expected) {
        ConcurrentSet<Object> set = new ConcurrentSet<>();
        initialElements.forEach(set::add);
        assertEquals(expected, set.hashCode(), "Null elements must contribute 0 to the hash sum");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[Overflow Handling] {index}")
    @MethodSource("overflowProvider")
    void hashCode_OverflowHandling(List<Object> initialElements, int expected) {
        ConcurrentSet<Object> set = new ConcurrentSet<>();
        initialElements.forEach(set::add);
        assertEquals(expected, set.hashCode(), "Hash code must follow Java's 32‑bit signed int overflow semantics");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[Negative HashCodes] {index}")
    @MethodSource("negativeHashProvider")
    void hashCode_NegativeHashCodes(List<Object> initialElements, int expected) {
        ConcurrentSet<Object> set = new ConcurrentSet<>();
        initialElements.forEach(set::add);
        assertEquals(expected, set.hashCode(), "Hash codes that are negative must be summed directly");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[Exception Propagation] {index}")
    @MethodSource("exceptionProvider")
    void hashCode_ElementHashCodeException(List<Object> initialElements, Class<? extends Throwable> expectedException) {
        ConcurrentSet<Object> set = new ConcurrentSet<>();
        initialElements.forEach(set::add);
        assertThrows(expectedException, set::hashCode, "hashCode() must propagate exceptions thrown by element.hashCode()");
    }
}
