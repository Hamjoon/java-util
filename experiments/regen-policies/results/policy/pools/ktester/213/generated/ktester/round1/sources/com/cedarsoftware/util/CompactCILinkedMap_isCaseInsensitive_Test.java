package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class CompactCILinkedMap_isCaseInsensitive_Test {

    /**
     * Simple concrete subclass that makes the protected method public CompactCILinkedMap_isCaseInsensitive_Testtesting.
     */
    private static class TestableCompactCILinkedMap<K, V> extends CompactCILinkedMap<K, V> {

        public boolean callIsCaseInsensitive() {
            return super.isCaseInsensitive();
        }
    }

    /**
     * Supplies a stream of test arguments: a description and a map instance
     * with various generic type parameters.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> mapProvider() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of("CompactCILinkedMap<String, Integer>", new TestableCompactCILinkedMap<String, Integer>()), org.junit.jupiter.params.provider.Arguments.of("CompactCILinkedMap<Integer, String>", new TestableCompactCILinkedMap<Integer, String>()), org.junit.jupiter.params.provider.Arguments.of("CompactCILinkedMap<Object, Object> (custom objects)", new TestableCompactCILinkedMap<Object, Object>()));
    }

    @Test
    void isCaseInsensitive_returnsTrue() {
        // GIVEN: a fresh instance of the testable map
        TestableCompactCILinkedMap<String, Integer> map = new TestableCompactCILinkedMap<>();
        // WHEN: the protected method is invoked via the public wrapper
        boolean result = map.callIsCaseInsensitive();
        // THEN: the method must return true
        assertTrue(result, "CompactCILinkedMap.isCaseInsensitive() should return true");
    }

    /**
     * Parameterized test that creates maps with different generic type arguments.
     * All instances must return {@code true} from {@code isCaseInsensitive()}.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("mapProvider")
    void isCaseInsensitive_multipleInstances(String description, TestableCompactCILinkedMap<?, ?> map) {
        // WHEN: invoking the exposed method
        boolean result = map.callIsCaseInsensitive();
        // THEN: it must always be true regardless of key/value types
        assertTrue(result, "Expected true for isCaseInsensitive() on " + description);
    }
}
