package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;

class AbstractConcurrentNullSafeMap_compute_Test {

    private TestMap<String, Integer> map;

    /**
     * Concrete implementation used for the normal tests.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        TestMap() {
            super(new ConcurrentHashMap<>());
        }
    }

    /**
     * Subclass that allows injection of a mocked {@code internalMap}.
     */
    private static class TestMapWithMock<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        TestMapWithMock(ConcurrentMap<Object, Object> mockMap) {
            super(mockMap);
        }
    }

    /**
     * Subclass that overrides {@code maskNullKey} to throw for a special key.
     */
    private static class TestMapMaskThrows<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        TestMapMaskThrows() {
            super(new ConcurrentHashMap<>());
        }

        @Override
        protected Object maskNullKey(K key) {
            if ("badKey".equals(key)) {
                throw new IllegalArgumentException("bad key");
            }
            return super.maskNullKey(key);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new TestMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the map is cleared between tests – helps detect accidental state leakage.
        map.clear();
    }

    private static Stream<Arguments> existingNonNullProvider() {
        return Stream.of(Arguments.of("alpha", "alpha_updated"));
    }

    private static Stream<Arguments> absentKeyCreatesProvider() {
        return Stream.of(Arguments.of("beta", "beta_created"));
    }

    private static Stream<Arguments> remapReturnsNullProvider() {
        return Stream.of(// existing entry
        Arguments.of("gamma", true), // absent entry
        Arguments.of("delta", false));
    }

//     @Test
//     void computeReplacesExistingValue() {
//         map.put("a", "1");
//         String result = map.compute("a", (k, v) -> v + "_new");
//         assertEquals("1_new", result);
//         assertEquals("1_new", map.get("a"));
//     }

//     @Test
//     void computeAddsMissingEntry() {
//         // key "c" is not present; the remapping function should receive null as the old value.
//         String result = map.compute("c", (k, v) -> (v == null) ? "10" : v);
//         assertEquals("10", result);
//         assertTrue(map.containsKey("c"));
//         assertEquals("10", map.get("c"));
//     }

//     @Test
//     void computeWithNullKey() {
//         map.put(null, "42");
//         String result = map.compute(null, (k, v) -> v + "_inc");
//         assertEquals("42_inc", result);
//         assertEquals("42_inc", map.get(null));
//     }

//     @Test
//     void computeRemappingReturnsNullRemovesEntry() {
//         map.put("b", "5");
//         String result = map.compute("b", (k, v) -> null);
//         assertNull(result);
//         assertFalse(map.containsKey("b"));
//         assertNull(map.get("b"));
//     }

//     @Test
//     void computeReceivesUnmaskedKeyAndValue() {
//         map.put("x", "100");
//         map.compute("x", (k, v) -> {
//             // Verify that the key and value received are the original (unmasked) ones.
//             assertEquals("x", k);
//             assertEquals("100", v);
//             return "80";
//         });
//         assertEquals("80", map.get("x"));
//     }

//     @Test
//     void computeWithNullValueAndNullKey() {
//         map.put(null, null);
//         String result = map.compute(null, (k, v) -> (v == null) ? "7" : v);
//         assertEquals("7", result);
//         assertEquals("7", map.get(null));
//     }

    /**
     * Group: Compute with existing non‑null value
     */
//     @ParameterizedTest(name = "{index}: key={0}, expected={1}")
//     @MethodSource("existingNonNullProvider")
//     void computeExistingNonNullValue(String key, String expected) {
//         // initial value equals the key string
//         map.put(key, key);
//         String result = map.compute(key, (k, v) -> v + "_updated");
//         assertEquals(expected, result);
//         assertEquals(expected, map.get(key));
//     }

    /**
     * Group: Compute with absent key (mapping function creates value)
     */
//     @ParameterizedTest(name = "{index}: key={0}, expected={1}")
//     @MethodSource("absentKeyCreatesProvider")
//     void computeAbsentKeyCreatesValue(String key, String expected) {
//         assertFalse(map.containsKey(key));
//         String result = map.compute(key, (k, v) -> k + "_created");
//         assertEquals(expected, result);
//         assertTrue(map.containsKey(key));
//         assertEquals(expected, map.get(key));
//     }

    /**
     * Group: Compute with null key (null is masked internally)
     */
//     @Test
//     void computeNullKeyMasksInternally() {
//         String result = map.compute(null, (k, v) -> "nullKeyValue");
//         assertEquals("nullKeyValue", result);
//         assertTrue(map.containsKey(null));
//         assertEquals("nullKeyValue", map.get(null));
//     }

    /**
     * Group: Compute when remapping function returns null (removes entry)
     */
//     @ParameterizedTest(name = "{index}: key={0}, present={1}")
//     @MethodSource("remapReturnsNullProvider")
//     void computeRemapReturnsNullRemovesEntry(String key, boolean initiallyPresent) {
//         if (initiallyPresent) {
//             map.put(key, "some");
//         }
//         String result = map.compute(key, (k, v) -> null);
//         assertNull(result);
//         assertFalse(map.containsKey(key));
//     }

    /**
     * Group: Compute with existing null value (masked null inside map)
     */
//     @Test
//     void computeExistingNullValueCreatesFirst() {
//         // logical null value
//         map.put("epsilon", null);
//         String result = map.compute("epsilon", (k, v) -> (v == null ? "first" : v + "_again"));
//         assertEquals("first", result);
//         assertEquals("first", map.get("epsilon"));
//     }

    /**
     * Group: Compute when remapping function throws an exception
     */
//     @Test
//     void computeRemapThrowsException() {
//         map.put("zeta", "old");
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> map.compute("zeta", (k, v) -> {
//             throw new RuntimeException("boom");
//         }));
//         assertEquals("boom", ex.getMessage());
//         // original entry must stay untouched
//         assertEquals("old", map.get("zeta"));
//     }

    /**
     * Group: Compute with key that maps to a non‑null value but remapping returns same value
     */
//     @Test
//     void computeReturnsSameValueNoChange() {
//         map.put("theta", "original");
//         String result = map.compute("theta", (k, v) -> v);
//         assertEquals("original", result);
//         assertEquals("original", map.get("theta"));
//     }

    /**
     * Group: Compute with existing null value and remapping returns null (removes entry)
     */
//     @Test
//     void computeExistingNullValueRemapNullRemoves() {
//         map.put("zeta", null);
//         String result = map.compute("zeta", (k, v) -> null);
//         assertNull(result);
//         assertFalse(map.containsKey("zeta"));
//     }

    /**
     * Group: Compute with existing null key and updates value
     */
//     @Test
//     void computeExistingNullKeyUpdatesValue() {
//         map.put(null, "initial");
//         String result = map.compute(null, (k, v) -> "updatedNullKey");
//         assertEquals("updatedNullKey", result);
//         assertEquals("updatedNullKey", map.get(null));
//     }

    /**
     * Group: Compute with existing null key and remapping returns null (removes entry)
     */
//     @Test
//     void computeExistingNullKeyRemapNullRemoves() {
//         map.put(null, "toBeRemoved");
//         String result = map.compute(null, (k, v) -> null);
//         assertNull(result);
//         assertFalse(map.containsKey(null));
//     }

    /**
     * Group: Compute with null remappingFunction (should throw NullPointerException)
     */
//     @Test
//     void computeNullRemappingFunctionThrowsNPE() {
//         map.put("omega", "value");
//         assertThrows(NullPointerException.class, () -> map.compute("omega", null));
//         // map must stay unchanged
//         assertEquals("value", map.get("omega"));
//     }

    /**
     * Group: Compute with internalMap null (should throw NullPointerException)
     */
    @Test
    void computeWithNullInternalMapThrowsNPE() throws Exception {
        // Subclass that sets internalMap to null via reflection after construction
        TestMap<String, String> brokenMap = new TestMap<>() {

            {
                java.lang.reflect.Field f = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
                f.setAccessible(true);
                f.set(this, null);
            }
        };
        assertThrows(NullPointerException.class, () -> brokenMap.compute("anyKey", (k, v) -> "value"));
    }

    /**
     * Group: Compute when internalMap.compute throws UnsupportedOperationException
     */
//     @Test
//     void computeInternalMapThrowsUnsupportedOperationException() {
//         @SuppressWarnings("unchecked")
//         ConcurrentMap<Object, Object> mockMap = mock(ConcurrentMap.class);
//         when(mockMap.compute(any(), any())).thenThrow(new UnsupportedOperationException("unsupported"));
//         TestMapWithMock<String, String> mapWithMock = new TestMapWithMock<>(mockMap);
//         assertThrows(UnsupportedOperationException.class, () -> mapWithMock.compute("trigger", (k, v) -> "value"));
//     }

    /**
     * Group: Compute when maskNullKey throws IllegalArgumentException for special key
     */
    @Test
    void computeMaskNullKeyThrowsIllegalArgumentException() {
        TestMapMaskThrows<String, String> specialMap = new TestMapMaskThrows<>();
        assertThrows(IllegalArgumentException.class, () -> specialMap.compute("badKey", (k, v) -> "value"));
    }

    /**
     * Group: Compute when unmaskNullKey throws ClassCastException due to unexpected key type
     */
//     @Test
//     void computeUnmaskNullKeyThrowsClassCastException() throws Exception {
//         // Create a normal map and inject a wrong‑type key directly into internalMap
//         TestMap<String, String> trickyMap = new TestMap<>();
//         java.lang.reflect.Field f = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
//         f.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         ConcurrentMap<Object, Object> internal = (ConcurrentMap<Object, Object>) f.get(trickyMap);
//         // Insert an entry whose key is an Integer (should be a masked sentinel)
//         internal.put(42, "someValue");
//         // Mock compute to invoke the lambda with the Integer key, causing ClassCastException
//         @SuppressWarnings("unchecked")
//         ConcurrentMap<Object, Object> mockMap = mock(ConcurrentMap.class);
//         when(mockMap.compute(any(), any())).thenAnswer(invocation -> {
//             BiFunction<Object, Object, Object> bi = invocation.getArgument(1);
//             // Pass an Integer as the key to the lambda
//             return bi.apply(42, "someValue");
//         });
//         // Use the mock as the backing map
//         TestMapWithMock<String, String> mapWithMock = new TestMapWithMock<>(mockMap);
//         assertThrows(ClassCastException.class, () -> mapWithMock.compute("someKey", (k, v) -> "value"));
//     }
}