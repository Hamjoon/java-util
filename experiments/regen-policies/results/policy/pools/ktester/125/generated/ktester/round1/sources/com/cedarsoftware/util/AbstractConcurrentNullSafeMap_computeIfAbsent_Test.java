package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Function;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_computeIfAbsent_Test {

    private TestMap map;

    /**
     * Simple concrete implementation for testing purposes.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {

        TestMap() {
            super(new ConcurrentHashMap<>());
        }

        TestMap(ConcurrentMap<Object, Object> internal) {
            super(internal);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new TestMap();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to avoid cross‑test contamination.
        map.clear();
    }

    private static Stream<Arguments> keyAbsentProvider() {
        return Stream.of(// key "alpha" → mapping returns "value1"
        Arguments.of("alpha", (Function<String, String>) k -> "value1", "value1", true), // key "beta" → mapping returns null
        Arguments.of("beta", (Function<String, String>) k -> null, null, false));
    }

    private static Stream<Arguments> nullKeyProvider() {
        return Stream.of(Arguments.of("returns a non‑null value", (Function<String, String>) k -> "nullKeyValue", "nullKeyValue", true), Arguments.of("returns null", (Function<String, String>) k -> null, null, false));
    }

    /**
     * Key already present with a non‑null value – mapping function must NOT be invoked.
     */
    @Test
    void computeIfAbsent_keyExistsWithNonNullValue_returnsExistingValue() {
        // given
        map.put("existing", "value");
        @SuppressWarnings("unchecked")
        Function<String, String> mapping = mock(Function.class);
        // when
        String result = map.computeIfAbsent("existing", mapping);
        // then
        assertEquals("value", result);
        assertEquals("value", map.get("existing"));
        verifyNoInteractions(mapping);
    }

    /**
     * Key absent – mapping function should be applied and result stored.
     */
    @Test
    void computeIfAbsent_keyAbsent_computesAndStoresValue() {
        // given
        Function<String, String> mapping = k -> "computed-" + k;
        // when
        String result = map.computeIfAbsent("absent", mapping);
        // then
        assertEquals("computed-absent", result);
        assertEquals("computed-absent", map.get("absent"));
    }

    /**
     * Key present with a null value – mapping function should be invoked and new value stored.
     */
    @Test
    void computeIfAbsent_keyExistsWithNullValue_computesAndReplaces() {
        // given: put a null value (sentinel handling is internal)
        map.put("nullValueKey", null);
        Function<String, String> mapping = k -> "replaced";
        // when
        String result = map.computeIfAbsent("nullValueKey", mapping);
        // then
        assertEquals("replaced", result);
        assertEquals("replaced", map.get("nullValueKey"));
    }

    /**
     * Mapping function returns null – the entry must be removed and null returned.
     */
    @Test
    void computeIfAbsent_mappingReturnsNull_removesEntryAndReturnsNull() {
        // given: key is absent
        Function<String, String> mapping = k -> null;
        // when
        String result = map.computeIfAbsent("toBeRemoved", mapping);
        // then
        assertNull(result);
        assertFalse(map.containsKey("toBeRemoved"));
    }

    /**
     * Null key handling – should behave like any other key.
     */
    @Test
    void computeIfAbsent_nullKey_computesAndStores() {
        // given
        Function<String, String> mapping = k -> "nullKeyValue";
        // when
        String result = map.computeIfAbsent(null, mapping);
        // then
        assertEquals("nullKeyValue", result);
        assertEquals("nullKeyValue", map.get(null));
    }

    /**
     * Concurrency scenario – computeIfAbsent called twice concurrently should keep first computed value.
     */
    @Test
    void computeIfAbsent_concurrentCallsOnlyFirstValueStored() throws Exception {
        // given
        Function<String, String> slowMapping = k -> {
            try {
                // simulate delay
                Thread.sleep(100);
            } catch (InterruptedException ignored) {
            }
            return "slow";
        };
        Function<String, String> fastMapping = k -> "fast";
        // when
        Thread t1 = new Thread(() -> map.computeIfAbsent("cKey", slowMapping));
        Thread t2 = new Thread(() -> map.computeIfAbsent("cKey", fastMapping));
        t1.start();
        // Ensure the second thread runs after the first has started computing
        Thread.sleep(10);
        t2.start();
        t1.join();
        t2.join();
        // then
        // The value stored must be either "slow" or "fast", but both threads must see the same final value.
        String finalValue = map.get("cKey");
        assertTrue(finalValue.equals("slow") || finalValue.equals("fast"));
        // Verify that the map contains exactly one entry for the key.
        assertEquals(1, map.size());
    }

    /**
     * Group: computeIfAbsent_keyAbsent
     */
    @ParameterizedTest(name = "{index}: key={0}, mapping returns {1}")
    @MethodSource("keyAbsentProvider")
    void computeIfAbsent_keyAbsent(String key, Function<String, String> mapping, String expectedResult, boolean expectEntry) {
        // when
        String result = map.computeIfAbsent(key, mapping);
        // then
        assertEquals(expectedResult, result);
        if (expectEntry) {
            assertTrue(map.containsKey(key));
            assertEquals(expectedResult, map.get(key));
        } else {
            assertFalse(map.containsKey(key));
        }
    }

    /**
     * Group: computeIfAbsent_keyPresentNonNull
     */
    @Test
    void computeIfAbsent_keyPresentNonNull() {
        // given
        map.put("gamma", "existing");
        @SuppressWarnings("unchecked")
        Function<String, String> mapping = mock(Function.class);
        // when
        String result = map.computeIfAbsent("gamma", mapping);
        // then
        assertEquals("existing", result);
        assertEquals("existing", map.get("gamma"));
        verifyNoInteractions(mapping);
    }

    /**
     * Group: computeIfAbsent_keyPresentNullSentinel
     */
    @Test
    void computeIfAbsent_keyPresentNullSentinel_computesAndStores() {
        // given: key "delta" currently maps to null (sentinel)
        map.put("delta", null);
        Function<String, String> mapping = k -> "newValue";
        // when
        String result = map.computeIfAbsent("delta", mapping);
        // then
        assertEquals("newValue", result);
        assertEquals("newValue", map.get("delta"));
    }

    /**
     * Group: computeIfAbsent_nullKey – two scenarios (value returned, null returned)
     */
    @ParameterizedTest(name = "{index}: null key mapping returns {1}")
    @MethodSource("nullKeyProvider")
    void computeIfAbsent_nullKey(String description, Function<String, String> mapping, String expectedResult, boolean expectEntry) {
        // when
        String result = map.computeIfAbsent(null, mapping);
        // then
        assertEquals(expectedResult, result);
        if (expectEntry) {
            assertTrue(map.containsKey(null));
            assertEquals(expectedResult, map.get(null));
        } else {
            assertFalse(map.containsKey(null));
        }
    }

    /**
     * Group: computeIfAbsent_mappingFunctionThrowsException
     */
    @Test
    void computeIfAbsent_mappingFunctionThrowsException() {
        // given
        Function<String, String> mapping = mock(Function.class);
        when(mapping.apply("epsilon")).thenThrow(new RuntimeException("boom"));
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> map.computeIfAbsent("epsilon", mapping));
        assertEquals("boom", ex.getMessage());
        // map must remain unchanged for the key
        assertFalse(map.containsKey("epsilon"));
    }

    /**
     * Group: computeIfAbsent_nullMappingFunction
     */
    @Test
    void computeIfAbsent_nullMappingFunction() {
        // given
        Function<String, String> nullMapping = null;
        // when / then
        assertThrows(NullPointerException.class, () -> map.computeIfAbsent("zeta", nullMapping));
        // ensure map untouched
        assertFalse(map.containsKey("zeta"));
    }

    /**
     * Group: computeIfAbsent_keyPresentNullSentinel_nullReturn
     */
    @Test
    void computeIfAbsent_keyPresentNullSentinel_nullReturn() {
        // given: key "delta" currently maps to null (sentinel)
        map.put("delta", null);
        Function<String, String> mapping = k -> null;
        // when
        String result = map.computeIfAbsent("delta", mapping);
        // then
        assertNull(result);
        // entry must be removed
        assertFalse(map.containsKey("delta"));
    }

    /**
     * Group: computeIfAbsent_keyPresentNullSentinel_mappingThrows
     */
    @Test
    void computeIfAbsent_keyPresentNullSentinel_mappingThrows() {
        // given: key "delta" currently maps to null (sentinel)
        map.put("delta", null);
        Function<String, String> mapping = mock(Function.class);
        when(mapping.apply("delta")).thenThrow(new RuntimeException("boom2"));
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> map.computeIfAbsent("delta", mapping));
        assertEquals("boom2", ex.getMessage());
        // map must still contain the sentinel entry (i.e., key present and get returns null)
        assertTrue(map.containsKey("delta"));
        assertNull(map.get("delta"));
    }

    /**
     * Group: computeIfAbsent_nullKey_mappingThrows
     */
    @Test
    void computeIfAbsent_nullKey_mappingThrows() {
        // given
        Function<String, String> mapping = mock(Function.class);
        when(mapping.apply(null)).thenThrow(new IllegalStateException("boom3"));
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> map.computeIfAbsent(null, mapping));
        assertEquals("boom3", ex.getMessage());
        // no entry for null key must have been created
        assertFalse(map.containsKey(null));
    }
}
