package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_maskNullKey_Test {

    private TestableConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * Simple subclass that makes {@code maskNullKey} public for testing purposes.
     */
    private static class TestableConcurrentNavigableMapNullSafe<K, V> extends ConcurrentNavigableMapNullSafe<K, V> {

        TestableConcurrentNavigableMapNullSafe() {
            super();
        }

        /**
         * Expose the protected method so the test can call it directly.
         */
        @Override
        public Object maskNullKey(K key) {
            return super.maskNullKey(key);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new TestableConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to avoid cross‑test contamination.
        map.clear();
    }

    /* --------------------------------------------------------------
     *  Parameterized tests for non‑null keys – they must be returned
     *  unchanged (reference equality).
     * -------------------------------------------------------------- */
    private static Stream<Arguments> nonNullKeyProvider() {
        return Stream.of(Arguments.of(42, "Integer key should be returned unchanged"), Arguments.of("null_foobar", "String that starts with \"null_\" must not be treated as null"), Arguments.of(Boolean.TRUE, "Boolean true must be returned unchanged"), Arguments.of(new Object(), "Arbitrary object must be returned unchanged"), Arguments.of(new int[] { 1, 2 }, "int[] array must be returned unchanged"));
    }

    @Test
    void maskNullKey_returnsSentinelForNullKey() {
        // Act
        Object masked = map.maskNullKey(null);
        // Assert
        assertNotNull(masked, "The masked value for a null key should not be null");
        assertTrue(masked instanceof String, "The sentinel used for a null key should be a String");
        // The sentinel must be different from any normal key value.
        assertNotEquals("null", masked, "The sentinel should be a unique string, not the literal \"null\"");
    }

    @Test
    void maskNullKey_returnsSameObjectForNonNullKey() {
        // Arrange
        String key = "regularKey";
        // Act
        Object masked = map.maskNullKey(key);
        // Assert
        assertSame(key, masked, "For a non‑null key the maskNullKey method should return the original key instance");
    }

    @Test
    void mapHandlesNullKeyUsingMasking() {
        // Put a null key via the public API – this internally uses maskNullKey.
        map.put(null, 42);
        assertEquals(42, map.get(null), "Value associated with a null key should be retrievable");
        // Verify that the internal sentinel does not appear as a normal key.
        // The sentinel always starts with "null_", so a plain "null_" should never be a user key.
        assertFalse(map.containsKey("null_"), "Sentinel string should not be exposed as a regular key");
    }

    @Test
    void mapHandlesNonNullKeyWithoutMasking() {
        map.put("alpha", 1);
        assertEquals(1, map.get("alpha"));
        assertTrue(map.containsKey("alpha"));
    }

//     @ParameterizedTest(name = "[{index}] {1}")
//     @MethodSource("nonNullKeyProvider")
//     void maskNullKey_returnsSameInstanceForVariousNonNullKeys(Object key, String description) {
//         // Act
//         Object masked = map.maskNullKey(key);
//         // Assert
//         assertSame(key, masked, "maskNullKey should return the exact same instance for non‑null keys: " + description);
//     }

    /* --------------------------------------------------------------
     *  Tests that focus on the sentinel produced for null keys.
     * -------------------------------------------------------------- */
    @Test
    void maskNullKey_sentinelIsStringWithExpectedPrefix() {
        Object sentinel = map.maskNullKey(null);
        assertTrue(sentinel instanceof String, "Sentinel must be a String");
        String s = (String) sentinel;
        assertTrue(s.startsWith("null_"), "Sentinel string should start with the prefix \"null_\"");
        // The sentinel should be non‑empty beyond the prefix.
        assertTrue(s.length() > "null_".length(), "Sentinel should contain a UUID suffix after the prefix");
    }

    @Test
    void maskNullKey_multipleNullCallsReturnSameSentinelInstance() {
        Object first = map.maskNullKey(null);
        Object second = map.maskNullKey(null);
        assertSame(first, second, "Two consecutive calls with null must return the identical sentinel instance");
    }

    @Test
    void maskNullKey_sentinelIsStaticAcrossMapInstances() {
        TestableConcurrentNavigableMapNullSafe<String, Integer> map2 = new TestableConcurrentNavigableMapNullSafe<>();
        Object sentinel1 = map.maskNullKey(null);
        Object sentinel2 = map2.maskNullKey(null);
        assertSame(sentinel1, sentinel2, "Sentinel must be the same (static) object for all map instances");
    }

    @Test
    void maskNullKey_nullCallsInterleavedWithNonNullCallsReturnSameSentinel() {
        Object firstNull = map.maskNullKey(null);
        // Interleaved non‑null call
        Object nonNull = map.maskNullKey("intermediate");
        assertSame("intermediate", nonNull, "Non‑null key should be returned unchanged");
        // Second null call
        Object secondNull = map.maskNullKey(null);
        assertSame(firstNull, secondNull, "Sentinel must be identical regardless of intervening non‑null calls");
    }
}