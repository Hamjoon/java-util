package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class CompactCIHashMap_isCaseInsensitive_Test {

    private CompactCIHashMap<String, Integer> mapUnderTest;

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor; the map does not need any pre‑populated data
        // for the isCaseInsensitive() behaviour.
        mapUnderTest = new CompactCIHashMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required but keeps the pattern consistent.
        mapUnderTest = null;
    }

    /**
     * Supplies map instances with different generic type arguments.
     *
     * @return a stream of {@link Arguments} where each argument consists of a
     *         description string and a freshly constructed {@link CompactCIHashMap}
     *         with the indicated generic parameters.
     */
    private static Stream<Arguments> provideGenericMaps() {
        return Stream.of(// CompactCIHashMap<String, Integer>
        Arguments.of("CompactCIHashMap<String, Integer> should report isCaseInsensitive() == true", new CompactCIHashMap<String, Integer>()), // CompactCIHashMap<Object, Object>
        Arguments.of("CompactCIHashMap<Object, Object> should report isCaseInsensitive() == true", new CompactCIHashMap<Object, Object>()), // CompactCIHashMap<Void, String> – Void cannot be instantiated as a key,
        // but we only need the map instance itself for this test.
        Arguments.of("CompactCIHashMap<Void, String> should report isCaseInsensitive() == true", new CompactCIHashMap<Void, String>()));
    }

    @Test
    @DisplayName("isCaseInsensitive() should always return true")
    void testIsCaseInsensitiveReturnsTrue() {
        // GIVEN: a freshly created CompactCIHashMap (already prepared in @BeforeEach)
        // WHEN: we query its case‑sensitivity flag
        boolean result = mapUnderTest.isCaseInsensitive();
        // THEN: the result must be true, as defined by the implementation.
        assertTrue(result, "CompactCIHashMap.isCaseInsensitive() should return true");
    }

    @Test
    @DisplayName("isCaseInsensitive() should remain true after adding entries")
    void testIsCaseInsensitiveRemainsTrueAfterPut() {
        // GIVEN: a map with some entries
        mapUnderTest.put("KeyOne", 1);
        mapUnderTest.put("KEYTWO", 2);
        // WHEN: we query the flag again
        boolean result = mapUnderTest.isCaseInsensitive();
        // THEN: it must still be true
        assertTrue(result, "CompactCIHashMap.isCaseInsensitive() should remain true after modifications");
    }

    @Test
    @DisplayName("isCaseInsensitive() should be true for a map constructed from another map")
    void testIsCaseInsensitiveWithCopyConstructor() {
        // GIVEN: an existing map with entries
        Map<String, Integer> source = new HashMap<>();
        source.put("Alpha", 10);
        source.put("Beta", 20);
        // WHEN: we create a CompactCIHashMap from the source map
        CompactCIHashMap<String, Integer> copyMap = new CompactCIHashMap<>(source);
        boolean result = copyMap.isCaseInsensitive();
        // THEN: the flag must be true
        assertTrue(result, "CompactCIHashMap created from another map should report isCaseInsensitive() == true");
    }

    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("provideGenericMaps")
    @DisplayName("isCaseInsensitive() should always return true regardless of generic type parameters")
    void testIsCaseInsensitiveWithVariousGenericTypes(String description, CompactCIHashMap<?, ?> map) {
        // WHEN: we query the case‑insensitivity flag on the supplied map instance
        boolean result = map.isCaseInsensitive();
        // THEN: it must be true for every generic variation
        assertTrue(result, description);
    }
}
