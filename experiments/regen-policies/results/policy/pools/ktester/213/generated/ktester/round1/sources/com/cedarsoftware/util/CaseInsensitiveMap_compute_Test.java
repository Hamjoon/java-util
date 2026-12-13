package com.cedarsoftware.util;

import java.util.AbstractMap;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

/**
 * Unit tests for {@link CaseInsensitiveMap#compute(Object, BiFunction)}.
 */
@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_compute_Test {

    private CaseInsensitiveMap<String, String> stringMap;
    private CaseInsensitiveMap<Integer, String> intMap;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh maps for each test to avoid cross‑test interference
        stringMap = new CaseInsensitiveMap<>();
        intMap = new CaseInsensitiveMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset static configuration that other tests may rely on
        CaseInsensitiveMap.setMaxCacheLengthString(100);
        // In the minimal test environment we do not need to replace the cache.
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> basicComputeProvider() {
        return Stream.of(
                arguments("Key \"Hello\" is absent", "Hello",
                        (BiFunction<String, String, String>) (k, v) -> v == null ? "World" : v + "!", "World"),
                arguments("Key \"Hello\" now exists with value \"World\"", "Hello",
                        (BiFunction<String, String, String>) (k, v) -> v + "!", "World!"),
                arguments("Remapping function returns null", "Hello",
                        (BiFunction<String, String, String>) (k, v) -> null, null)
        );
    }

    private static Stream<Arguments> caseInsensitivityProvider() {
        return Stream.of(
                arguments("Replace value with different case key", "hello", "HeLLo",
                        (BiFunction<String, String, String>) (k, v) -> "CaseTest", "CaseTest"),
                arguments("Remapping receives original mixed‑case key", "hello", "HELLO",
                        (BiFunction<String, String, String>) (k, v) -> {
                            assertEquals("HELLO", k, "Remapping function must receive the original key");
                            return v;
                        }, "CaseTest")
        );
    }

    private static Stream<Arguments> nonStringKeyProvider() {
        return Stream.of(
                arguments(42, (BiFunction<Object, Object, Object>) (k, v) -> v == null ? 100 : ((Integer) v) + 1, 100),
                arguments(42, (BiFunction<Object, Object, Object>) (k, v) -> ((Integer) v) + 1, 101)
        );
    }

    // ---------- Basic compute behavior ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("basicComputeProvider")
    void compute_BasicBehavior(String description, String key,
                                BiFunction<String, String, String> fn, Object expected) {
        // Setup map according to the description
        if ("Key \"Hello\" now exists with value \"World\"".equals(description)) {
            stringMap.put("Hello", "World");
        } else if ("Remapping function returns null".equals(description)) {
            stringMap.put("Hello", "something");
        }

        if (expected instanceof String) {
            String result = stringMap.compute(key, fn);
            assertEquals(expected, result);
        } else {
            // Expected removal (null return)
            String result = stringMap.compute(key, fn);
            assertNull(result);
            assertFalse(stringMap.containsKey(key));
        }
    }

    // ---------- Case insensitivity ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("caseInsensitivityProvider")
    void compute_CaseInsensitivity(String description, String initialKey,
                                    String computeKey, BiFunction<String, String, String> fn,
                                    String expected) {
        // Insert the initial entry using the provided case
        stringMap.put(initialKey, "CaseTest");
        // Perform compute with the possibly different case
        String result = stringMap.compute(computeKey, fn);
        assertEquals(expected, result);
        // Verify that the stored key retains the case of the *original* insertion
        assertTrue(stringMap.entrySet().stream()
                .anyMatch(e -> initialKey.equals(e.getKey()) && expected.equals(e.getValue())),
                "Original key case should be preserved");
    }

    // ---------- Null handling ----------
    @Test
    void compute_NullKeyThrowsNullPointerException() {
        BiFunction<String, String, String> fn = (k, v) -> "Never";
        assertThrows(NullPointerException.class, () -> stringMap.compute(null, fn));
    }

    @Test
    void compute_NullRemappingFunctionThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> stringMap.compute("nullKey", null));
    }

    // ---------- Non‑String keys ----------
    @ParameterizedTest(name = "{index}: key={0}")
    @MethodSource("nonStringKeyProvider")
    void compute_NonStringKeys(Object key, BiFunction<Object, Object, Object> fn, Object expected) {
        // Use a fresh map with Object keys
        @SuppressWarnings("unchecked")
        CaseInsensitiveMap<Object, Object> map = (CaseInsensitiveMap<Object, Object>) new CaseInsensitiveMap<>();
        Object result = map.compute(key, fn);
        assertEquals(expected, result);
    }

    // ---------- BiFunction receives original key ----------
    @Test
    void compute_BiFunctionReceivesOriginalKey() {
        BiFunction<String, String, String> fn = (k, v) -> {
            assertEquals("MiXeD", k, "The original mixed‑case key must be passed to the remapper");
            return "OK";
        };
        String result = stringMap.compute("MiXeD", fn);
        assertEquals("OK", result);
    }

    // ---------- Exception propagation ----------
    @Test
    void compute_ExceptionFromRemapperPropagatesAndLeavesMapUnchanged() {
        BiFunction<String, String, String> fn = (k, v) -> {
            throw new IllegalStateException("boom");
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> stringMap.compute("exceptionKey", fn));
        assertEquals("boom", ex.getMessage());
        // map must still be empty because the key never existed
        assertFalse(stringMap.containsKey("exceptionKey"));
    }

    // ---------- Unsupported operation backing map ----------
//     @Test
//     void compute_WithUnmodifiableBackingMapThrowsUnsupportedOperationException() {
//         Map<String, String> source = Collections.unmodifiableMap(new HashMap<>());
//         CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(source);
//         BiFunction<String, String, String> fn = (k, v) -> "newValue";
//         assertThrows(UnsupportedOperationException.class, () -> map.compute("testKey", fn));
//     }

    // ---------- Null value not allowed backing map ----------
    @Test
    void compute_NullValueReturnedOnConcurrentHashMapBackedMapThrowsNPE() {
        // ConcurrentHashMap does not permit null values
        Map<String, String> source = new ConcurrentHashMap<>();
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(source);
        // attempts to store null
        BiFunction<String, String, String> fn = (k, v) -> null;
        assertThrows(NullPointerException.class, () -> map.compute("nullValueKey", fn));
    }

    // ---------- ClassCastException with incompatible key type ----------
    @Test
    void compute_IncompatibleKeyTypeCausesClassCastException() {
        // TreeMap will try to compare keys; we first insert a String key
        Map<Object, String> source = new TreeMap<>();
        source.put("aString", "value");
        CaseInsensitiveMap<Object, String> map = new CaseInsensitiveMap<>(source);
        BiFunction<Object, String, String> fn = (k, v) -> "valueForInt";
        // Trying to compute with an Integer key forces TreeMap to compare Integer with String
        assertThrows(ClassCastException.class, () -> map.compute(42, fn));
    }

    // ---------- Additional compute scenarios ----------
    @Test
    void compute_ReplacesExistingValueAndPreservesOriginalKeyCase() {
        // given
        stringMap.put("KeyOne", "Value1");
        BiFunction<String, String, String> remapper = (k, v) -> k + ":" + v;
        // when
        String newValue = stringMap.compute("keyone", remapper);
        // then
        assertEquals("KeyOne:Value1", newValue);
        assertEquals("KeyOne:Value1", stringMap.get("KeyOne"));
        assertEquals("KeyOne:Value1", stringMap.get("KEYONE"));
        assertTrue(stringMap.entrySet().stream()
                .anyMatch(e -> "KeyOne".equals(e.getKey()) && "KeyOne:Value1".equals(e.getValue())),
                "Original key case should be preserved in the entry set");
    }

    @Test
    void compute_AddsAbsentKeyUsingRemappingFunction() {
        // given
        stringMap.put("Existing", "E");
        BiFunction<String, String, String> remapper = (k, v) -> "new-" + k;
        // when
        String newValue = stringMap.compute("AbsentKey", remapper);
        // then
        assertEquals("new-AbsentKey", newValue);
        assertEquals("new-AbsentKey", stringMap.get("absentkey"));
        assertEquals("new-AbsentKey", stringMap.get("AbsentKey"));
        assertTrue(stringMap.entrySet().stream()
                .anyMatch(e -> "AbsentKey".equals(e.getKey()) && "new-AbsentKey".equals(e.getValue())),
                "Key case used in compute should be the one stored");
    }

    @Test
    void compute_WithNonStringKeyBehavesLikeRegularMap() {
        // given
        intMap.put(1, "one");
        BiFunction<Integer, String, String> remapper = (k, v) -> v + k;
        // when
        String newValue = intMap.compute(1, remapper);
        // then
        assertEquals("one1", newValue);
        assertEquals("one1", intMap.get(1));
    }

    @Test
    void compute_PropagatesExceptionFromRemappingFunction() {
        // given
        stringMap.put("any", "value");
        BiFunction<String, String, String> throwing = (k, v) -> {
            throw new IllegalStateException("boom");
        };
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> stringMap.compute("any", throwing));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void compute_AllowsNullKeyWhenBackingMapSupportsIt() {
        // given
        stringMap.put(null, "nullVal");
        BiFunction<String, String, String> remapper = (k, v) -> v + "X";
        // when
        String newValue = stringMap.compute(null, remapper);
        // then
        assertEquals("nullValX", newValue);
        assertEquals("nullValX", stringMap.get(null));
    }
}