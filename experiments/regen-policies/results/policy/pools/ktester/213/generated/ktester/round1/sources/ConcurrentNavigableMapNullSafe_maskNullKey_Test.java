package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_maskNullKey_Test {

    private TestMap map;

    private TestMap stringMap;

    private GenericTestMap genericMap;

    /**
     * Simple concrete subclass that makes {@code maskNullKey} publicly accessible.
     */
    private static final class TestMap extends ConcurrentNavigableMapNullSafe<String, Integer> {

        /**
         * Expose the protected method for test purposes.
         */
        Object mask(Object key) {
            // The generic type is erased at runtime, so we can safely forward the call.
            return super.maskNullKey((String) key);
        }

        /**
         * Expose the protected {@code unmaskNullKey} to verify the round‑trip.
         */
        String unmask(Object masked) {
            return super.unmaskNullKey(masked);
        }
    }

    /**
     * Concrete subclass that works with any {@code Object} key (used for generic non‑null tests).
     */
    private static final class GenericTestMap extends ConcurrentNavigableMapNullSafe<Object, Integer> {

        Object mask(Object key) {
            return super.maskNullKey(key);
        }

        Object unmask(Object masked) {
            return super.unmaskNullKey(masked);
        }
    }

    /**
     * Simple POJO used to verify that object identity is preserved.
     */
    private static final class CustomPojo {

        final int id;

        final String name;

        CustomPojo(int id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise all map instances used by the tests.
        // used by tests that reference the 'map' field
        map = new TestMap();
        // used by tests that need a String‑key map
        stringMap = new TestMap();
        // used by tests that need an Object‑key map
        genericMap = new GenericTestMap();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        map = null;
        stringMap = null;
        genericMap = null;
    }

    /**
     * Provides a mixture of non‑null keys of various types.
     *
     * <p>Each argument is a pair {@code (key, description)}; the test asserts that
     * {@code mask} returns the *exact same* instance (identity preservation).</p>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> nonNullKeyProvider() {
        return Stream.of(arguments("exampleKey", "String key"), arguments(Integer.valueOf(42), "Integer key"), arguments(Map.of("customObject", "value"), "Map key"), arguments(Boolean.TRUE, "Boolean key"), arguments(Double.valueOf(3.14), "Double key"), arguments(Long.valueOf(1234567890123L), "Long key"), arguments(new int[] { 1, 2, 3 }, "int[] key"), arguments(new CustomPojo(1, "objA"), "Custom POJO key"));
    }

    @Test
    @DisplayName("maskNullKey returns the original key when it is non‑null")
    void testMaskNonNullKey() {
        String key = "myKey";
        Object masked = map.mask(key);
        // The method should return the same object (by identity) for non‑null keys.
        assertSame(key, masked, "Non‑null key should be returned unchanged");
    }

    @Test
    @DisplayName("maskNullKey returns a sentinel object for a null key")
    void testMaskNullKey() {
        Object masked = map.mask(null);
        assertNotNull(masked, "Sentinel for null key must not be null");
        // The sentinel is a String that starts with the prefix "null_".
        assertTrue(masked instanceof String, "Sentinel should be a String");
        assertTrue(((String) masked).startsWith("null_"), "Sentinel string should start with the expected prefix");
    }

    @Test
    @DisplayName("maskNullKey + unmaskNullKey round‑trip yields null")
    void testMaskAndUnmaskRoundTrip() {
        Object masked = stringMap.mask(null);
        String unmasked = stringMap.unmask(masked);
        assertNull(unmasked, "Unmasking the sentinel for a null key must produce null");
    }

    @Test
    @DisplayName("unmaskNullKey returns the original key for non‑null values")
    void testUnmaskNonNullKey() {
        String key = "anotherKey";
        // For a non‑null key the mask method returns the key itself,
        // so unmask should also return the original key.
        Object masked = map.mask(key);
        String unmasked = map.unmask(masked);
        assertSame(key, unmasked, "Unmasking a non‑null key should return the original key");
    }

    @ParameterizedTest(name = "[{index}] mask({1}) returns the same instance")
    @MethodSource("nonNullKeyProvider")
    @DisplayName("maskNullKey returns the original object for any non‑null key")
    void testMaskNonNullVariousKeys(Object key, String description) {
        Object masked = genericMap.mask(key);
        assertSame(key, masked, () -> "Non‑null " + description + " should be returned unchanged (by identity)");
    }

    @Test
    @DisplayName("maskNullKey returns the identical sentinel on repeated null inputs")
    void testSentinelConsistencyAcrossCalls() {
        Object first = stringMap.mask(null);
        Object second = stringMap.mask(null);
        assertSame(first, second, "Repeated masking of null must return the identical sentinel instance");
    }

    @Test
    @DisplayName("maskNullKey does not replace a non‑null string that starts with \"null_\"")
    void testSentinelCollisionAvoidance() {
        String trickyKey = "null_abcdef12345";
        Object masked = stringMap.mask(trickyKey);
        assertSame(trickyKey, masked, "A non‑null string beginning with the sentinel prefix must be returned unchanged");
    }

    @Test
    @DisplayName("maskNullKey correctly handles an int[] key (reference preservation)")
    void testArrayKeyHandling() {
        int[] arrayKey = new int[] { 1, 2, 3 };
        Object masked = genericMap.mask(arrayKey);
        assertSame(arrayKey, masked, "Array keys must be returned unchanged, preserving the original reference");
    }

    @Test
    @DisplayName("maskNullKey preserves identity of a custom POJO key")
    void testCustomObjectIdentityPreservation() {
        CustomPojo pojo = new CustomPojo(1, "objA");
        Object masked = genericMap.mask(pojo);
        assertSame(pojo, masked, "Custom POJO keys must be returned unchanged, confirming no copy is made");
    }
}
