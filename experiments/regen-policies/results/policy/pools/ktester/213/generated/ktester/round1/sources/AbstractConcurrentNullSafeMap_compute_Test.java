package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.BiFunction;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_compute_Test {

    private TestMap<String, String> map;

    /**
     * Concrete implementation used only for testing the abstract class.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        TestMap() {
            super(new ConcurrentHashMap<>());
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new TestMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to avoid cross‑test contamination.
        map.clear();
    }

    private static Stream<Arguments> branchCoverageProvider() {
        return Stream.of(// 1. Non‑null key absent, remap returns non‑null
        Arguments.of("alpha", (BiFunction<String, String, String>) (k, old) -> "new-" + k, "new-alpha", null, "Non‑null key absent, remap returns a value"), // 2. Non‑null key absent, remap returns null
        Arguments.of("beta", (BiFunction<String, String, String>) (k, old) -> null, null, null, "Non‑null key absent, remap returns null"), // 3. Key present with null value, remap returns non‑null ("first")
        Arguments.of("gamma", (BiFunction<String, String, String>) (k, old) -> old == null ? "first" : old + "+" + k, "first", // prepopulate with null value
        null, "Key present with null value, remap produces non‑null"), // 4. Key present with non‑null value, remap returns null (removal)
        Arguments.of("gamma", (BiFunction<String, String, String>) (k, old) -> null, null, // prepopulate with a non‑null value
        "old", "Key present, remap returns null causing removal"), // 5. Null key absent, remap returns non‑null
        Arguments.of(null, (BiFunction<String, String, String>) (k, old) -> "nullKeyValue", "nullKeyValue", null, "Null key absent, remap returns a value"), // 6. Null key absent, remap returns null
        Arguments.of(null, (BiFunction<String, String, String>) (k, old) -> null, null, null, "Null key absent, remap returns null"), // 7. Key absent, remap explicitly returns null even when old is null
        Arguments.of("delta", (BiFunction<String, String, String>) (k, old) -> old == null ? null : old, null, null, "Key absent, remap explicitly returns null"), // 8. Key absent, remap returns initial non‑null value
        Arguments.of("epsilon", (BiFunction<String, String, String>) (k, old) -> old == null ? "init" : old, "init", null, "Key absent, remap returns initial non‑null value"));
    }

    @Test
    void computeAddsNewEntryWhenKeyAbsent() {
        // given
        BiFunction<String, String, String> remap = (k, v) -> "computed-" + k;
        // when
        String result = map.compute("key1", remap);
        // then
        assertEquals("computed-key1", result);
        assertEquals("computed-key1", map.get("key1"));
    }

    @Test
    void computeReplacesExistingValue() {
        // given
        map.put("key2", "oldValue");
        BiFunction<String, String, String> remap = (k, v) -> v + "-updated";
        // when
        String result = map.compute("key2", remap);
        // then
        assertEquals("oldValue-updated", result);
        assertEquals("oldValue-updated", map.get("key2"));
    }

    @Test
    void computeRemovesEntryWhenRemapReturnsNull() {
        // given
        map.put("key3", "toBeRemoved");
        BiFunction<String, String, String> remap = (k, v) -> null;
        // when
        String result = map.compute("key3", remap);
        // then
        assertNull(result);
        assertFalse(map.containsKey("key3"));
    }

    @Test
    void computeHandlesNullKeyAndNullValue() {
        // given
        map.put(null, null);
        BiFunction<String, String, String> remap = (k, v) -> {
            // k is null because the original key was null
            // v is null because the original value was null
            return (k == null && v == null) ? "replaced" : null;
        };
        // when
        String result = map.compute(null, remap);
        // then
        assertEquals("replaced", result);
        assertEquals("replaced", map.get(null));
    }

    @Test
    void computeWithNullKeyAddsEntryWhenAbsent() {
        // given
        BiFunction<String, String, String> remap = (k, v) -> "valueForNullKey";
        // when
        String result = map.compute(null, remap);
        // then
        assertEquals("valueForNullKey", result);
        assertEquals("valueForNullKey", map.get(null));
    }

    @ParameterizedTest(name = "[{index}] key={0}, expected={2}")
    @MethodSource("branchCoverageProvider")
    void computeBranchCoverage(Object key, BiFunction<String, String, String> remappingFunction, String expectedResult, String prepopulateValue, String description) {
        // Pre‑populate the map if a value is supplied (including null)
        if (prepopulateValue != null) {
            @SuppressWarnings("unchecked")
            String k = (String) key;
            map.put(k, prepopulateValue);
        } else if (prepopulateValue == null && key != null) {
            // explicit null value entry
            @SuppressWarnings("unchecked")
            String k = (String) key;
            map.put(k, null);
        }
        // when
        String result = map.compute((String) key, remappingFunction);
        // then
        assertEquals(expectedResult, result, description);
        if (expectedResult == null) {
            assertFalse(map.containsKey(key), description);
        } else {
            assertEquals(expectedResult, map.get(key), description);
        }
    }

    @Test
    void computeExistingKeyUnchanged() {
        // given
        map.put("zeta", "oldZeta");
        // return unchanged
        BiFunction<String, String, String> remap = (k, old) -> old;
        // when
        String result = map.compute("zeta", remap);
        // then
        assertEquals("oldZeta", result);
        assertEquals("oldZeta", map.get("zeta"));
    }

    @Test
    void computeExistingKeyReplaced() {
        // given
        map.put("eta", "oldEta");
        BiFunction<String, String, String> remap = (k, old) -> "newEta";
        // when
        String result = map.compute("eta", remap);
        // then
        assertEquals("newEta", result);
        assertEquals("newEta", map.get("eta"));
    }

    @Test
    void computeExistingNullValueReplaced() {
        // given
        map.put("theta", null);
        BiFunction<String, String, String> remap = (k, old) -> old == null ? "filled" : old;
        // when
        String result = map.compute("theta", remap);
        // then
        assertEquals("filled", result);
        assertEquals("filled", map.get("theta"));
    }

    @Test
    void computeNullKeyAlreadyPresentUnchanged() {
        // given
        map.put(null, "nullKeyOld");
        // return the existing value
        BiFunction<String, String, String> remap = (k, old) -> old;
        // when
        String result = map.compute(null, remap);
        // then
        assertEquals("nullKeyOld", result);
        assertEquals("nullKeyOld", map.get(null));
    }

    @Test
    void computeRemapFunctionThrowsException() {
        // given
        map.put("iota", "present");
        BiFunction<String, String, String> exploding = (k, old) -> {
            throw new RuntimeException("boom");
        };
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> map.compute("iota", exploding), "Exception should propagate");
        assertEquals("boom", ex.getMessage());
        // map must remain unchanged
        assertEquals("present", map.get("iota"));
    }

    @Test
    void computeNullRemappingFunctionThrowsNPE() {
        // given
        map.put("kappa", "value");
        // when / then
        assertThrows(NullPointerException.class, () -> map.compute("kappa", null), "Passing null remappingFunction must throw NPE");
    }

    @Test
    void computeRemovesExistingEntryWhenRemapReturnsNull() {
        // given
        map.put("lambda", "toBeRemoved");
        BiFunction<String, String, String> remap = (k, old) -> null;
        // when
        String result = map.compute("lambda", remap);
        // then
        assertNull(result);
        assertFalse(map.containsKey("lambda"));
    }

    @Test
    void computeKeyTypeMismatchThrowsClassCastException() throws Exception {
        // Insert an entry with an incompatible key type directly into the internal map.
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentMap<Object, Object> internal = (ConcurrentMap<Object, Object>) internalMapField.get(map);
        // Use Integer as the stored key (sentinel handling is not applied here)
        internal.put(12345, "someValue");
        // Now invoke compute with a String key – unmasking the stored Integer should cause CCE.
        BiFunction<String, String, String> remap = (k, old) -> "newValue";
        assertThrows(ClassCastException.class, () -> map.compute("validKey", remap), "Mismatched key type should cause ClassCastException");
    }
}
