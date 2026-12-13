package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.BiFunction;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_compute_Test {

    private ConcurrentMap<Object, Object> internalMap;

    private AbstractConcurrentNullSafeMap<String, String> map;

    /**
     * concrete implementation used only for testing
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        TestMap(ConcurrentMap<Object, Object> internal) {
            super(internal);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        internalMap = new ConcurrentHashMap<>();
        map = new TestMap<>(internalMap);
    }

    @AfterEach
    void teardownAfterEach() {
        internalMap.clear();
    }

    private static Stream<Arguments> branchCoverageProvider() {
        return Stream.of(// key present, remap returns non‑null
        Arguments.of("alpha", (BiFunction<String, String, String>) (k, v) -> v + "_updated", "alpha_updated"), // key present, remap returns null → removal
        Arguments.of("beta", (BiFunction<String, String, String>) (k, v) -> null, null), // key absent, remap returns non‑null → addition
        Arguments.of("gamma", (BiFunction<String, String, String>) (k, v) -> "generated", "generated"), // key absent, remap returns null → no entry
        Arguments.of("delta", (BiFunction<String, String, String>) (k, v) -> null, null), // null key, absent, remap returns non‑null → addition
        Arguments.of(null, (BiFunction<String, String, String>) (k, v) -> (v == null ? "first" : v + "_again"), "first"), // null key, absent, remap returns null → no entry
        Arguments.of(null, (BiFunction<String, String, String>) (k, v) -> null, null), // null key, present, remap returns non‑null → update
        Arguments.of(null, (BiFunction<String, String, String>) (k, v) -> v + "_updated", "nullKey_updated"));
    }

    private static Stream<Arguments> identityMappingProvider() {
        return Stream.of(Arguments.of("zeta", "original"), Arguments.of(null, "nullStored"));
    }

    @Test
    void compute_ReplacesExistingValue() {
        // given
        map.put("key", "old");
        BiFunction<String, String, String> remap = (k, v) -> "new";
        // when
        String result = map.compute("key", remap);
        // then
        assertEquals("new", result);
        assertEquals("new", map.get("key"));
    }

    @Test
    void compute_AddsMissingKey() {
        // given
        BiFunction<String, String, String> remap = (k, v) -> "added";
        // when
        String result = map.compute("missing", remap);
        // then
        assertEquals("added", result);
        assertEquals("added", map.get("missing"));
    }

    @Test
    void compute_RemappingFunctionReturnsNull_RemovesEntry() {
        // given
        map.put("toRemove", "value");
        BiFunction<String, String, String> remap = (k, v) -> null;
        // when
        String result = map.compute("toRemove", remap);
        // then
        assertNull(result);
        assertFalse(map.containsKey("toRemove"));
    }

    @Test
    void compute_AllowsNullKey() {
        // given
        BiFunction<String, String, String> remap = (k, v) -> "nullKeyValue";
        // when
        String result = map.compute(null, remap);
        // then
        assertEquals("nullKeyValue", result);
        assertEquals("nullKeyValue", map.get(null));
    }

    @Test
    void compute_AllowsNullKeyAndRemapReturnsNull() {
        // given
        map.put(null, "present");
        BiFunction<String, String, String> remap = (k, v) -> null;
        // when
        String result = map.compute(null, remap);
        // then
        assertNull(result);
        assertFalse(map.containsKey(null));
    }

    @ParameterizedTest(name = "{index}: compute({0}, remap) → {2}")
    @MethodSource("branchCoverageProvider")
    void compute_BranchCoverage(String key, BiFunction<String, String, String> remap, String expected) {
        // Prepare initial state when required
        if ("alpha".equals(key)) {
            map.put("alpha", "alpha");
        } else if ("beta".equals(key)) {
            map.put("beta", "beta");
        } else if ("delta".equals(key)) {
            // delta is absent – nothing to do
        } else if ("gamma".equals(key)) {
            // gamma is absent – nothing to do
        } else if (key == null) {
            // Cases with null key may need a pre‑existing entry
            if ("nullKey_updated".equals(expected)) {
                map.put(null, "nullKey");
            } else if ("nullStored".equals(expected)) {
                map.put(null, "nullStored");
            }
        }
        // Execute
        String result = map.compute(key, remap);
        // Verify result
        assertEquals(expected, result, "Result of compute does not match expectation");
        // Verify map state where appropriate
        if (expected == null) {
            assertFalse(map.containsKey(key), "Key should have been removed when result is null");
        } else {
            assertEquals(expected, map.get(key), "Map should contain the new value");
        }
    }

    @Test
    void compute_RemappingFunctionThrowsUncheckedException_Propagates() {
        // given
        map.put("epsilon", "value");
        BiFunction<String, String, String> remap = (k, v) -> {
            throw new IllegalStateException("remap failure");
        };
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> map.compute("epsilon", remap));
        assertEquals("remap failure", ex.getMessage());
        // map must stay unchanged
        assertEquals("value", map.get("epsilon"));
    }

    @Test
    void compute_RemappingFunctionThrowsNullPointerException_Propagates() {
        // given
        map.put(null, "present");
        BiFunction<String, String, String> remap = (k, v) -> {
            if (k == null) {
                throw new NullPointerException("key null");
            }
            return v;
        };
        // when / then
        NullPointerException ex = assertThrows(NullPointerException.class, () -> map.compute(null, remap));
        assertEquals("key null", ex.getMessage());
        // map unchanged
        assertEquals("present", map.get(null));
    }

    @ParameterizedTest(name = "{index}: compute identity on key={0}")
    @MethodSource("identityMappingProvider")
    void compute_IdentityMapping(String key, String initialValue) {
        // arrange
        map.put(key, initialValue);
        BiFunction<String, String, String> identity = (k, v) -> v;
        // act
        String result = map.compute(key, identity);
        // assert
        assertEquals(initialValue, result);
        assertEquals(initialValue, map.get(key));
    }

    @Test
    void compute_ReplacesStoredNullValue_WithNonNull() {
        // given a key with a null value (stored via put)
        map.put("theta", null);
        BiFunction<String, String, String> remap = (k, v) -> (v == null ? "replaced" : v);
        // when
        String result = map.compute("theta", remap);
        // then
        assertEquals("replaced", result);
        assertEquals("replaced", map.get("theta"));
    }

    @Test
    void compute_StoredNullValue_RemappingReturnsNull_LeavesNoEntry() {
        // given a key with a null value
        map.put("iota", null);
        BiFunction<String, String, String> remap = (k, v) -> null;
        // when
        String result = map.compute("iota", remap);
        // then
        assertNull(result);
        assertFalse(map.containsKey("iota"));
    }

    @Test
    void compute_UnmaskedParametersPassedToRemappingFunction_NonNullKey() {
        map.put("kappa", "old");
        BiFunction<String, String, String> remap = (k, v) -> {
            assertEquals("kappa", k, "Key passed to function should be unmasked");
            assertEquals("old", v, "Old value passed to function should be unmasked");
            return "new";
        };
        String result = map.compute("kappa", remap);
        assertEquals("new", result);
        assertEquals("new", map.get("kappa"));
    }

    @Test
    void compute_UnmaskedParametersPassedToRemappingFunction_NullKeyAndValue() {
        // No prior entry for null key → old value is null
        BiFunction<String, String, String> remap = (k, v) -> {
            assertNull(k, "Key should be null when external key is null");
            assertNull(v, "Value should be null when no mapping exists");
            return "first";
        };
        String result = map.compute(null, remap);
        assertEquals("first", result);
        assertEquals("first", map.get(null));
    }

    @ParameterizedTest(name = "{index}: compute throws NPE when remap is null (key={0})")
    @ValueSource(strings = { "omega", "" })
    void compute_NullRemappingFunction_NonNullKey_ThrowsNPE(String key) {
        // key may be any non‑null string; we also test empty string for variety
        assertThrows(NullPointerException.class, () -> map.compute(key, null), "Expected NullPointerException when remappingFunction is null");
        // map must stay unchanged
        assertFalse(map.containsKey(key));
    }

    @Test
    void compute_NullRemappingFunction_NullKey_ThrowsNPE() {
        assertThrows(NullPointerException.class, () -> map.compute(null, null), "Expected NullPointerException when both key and remappingFunction are null");
        assertFalse(map.containsKey(null));
    }
}
