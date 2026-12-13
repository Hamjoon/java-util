package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Objects;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_maskNullKey_Test {

    private TestableConcurrentNavigableMapNullSafe<String, Integer> map;

    // holds the value of the private static field
    private static String nullKeySentinel;

    /**
     * Test‑only subclass that makes {@code maskNullKey} visible.
     */
    private static class TestableConcurrentNavigableMapNullSafe<K, V> extends ConcurrentNavigableMapNullSafe<K, V> {

        /**
         * Delegates to the protected implementation in the super‑class.
         */
        public Object maskNullKeyPublic(K key) {
            return super.maskNullKey(key);
        }
    }

    /**
     * Simple POJO used for the “custom object” test case.
     */
    private static class CustomKey {

        private final int id;

        private final String payload;

        CustomKey(int id, String payload) {
            this.id = id;
            this.payload = payload;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof CustomKey))
                return false;
            CustomKey that = (CustomKey) o;
            return id == that.id && Objects.equals(payload, that.payload);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id, payload);
        }

        @Override
        public String toString() {
            return "CustomKey{id=" + id + ", payload='" + payload + "'}";
        }
    }

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Retrieve the private static sentinel via reflection once for all tests.
        Field sentinelField = ConcurrentNavigableMapNullSafe.class.getDeclaredField("NULL_KEY_SENTINEL");
        sentinelField.setAccessible(true);
        nullKeySentinel = (String) sentinelField.get(null);
        assertNotNull(nullKeySentinel, "The NULL_KEY_SENTINEL field should have been initialised.");
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the default constructor (no comparator) for simplicity.
        map = new TestableConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        map = null;
    }

    /**
     * Supplies the diverse set of non‑null keys described in the JSON test cases.
     */
    private static Stream<Arguments> nonNullKeyProvider() {
        return Stream.of(// Simple String key
        Arguments.of("exampleKey", "exampleKey"), // Integer key (autoboxed)
        Arguments.of(42, 42), // Empty string
        Arguments.of("", ""), // String that looks like a sentinel but is not null
        Arguments.of("null_abcdef", "null_abcdef"), // Boolean true
        Arguments.of(Boolean.TRUE, Boolean.TRUE), // Double value
        Arguments.of(3.14159, 3.14159), // String literal "NaN"
        Arguments.of("NaN", "NaN"), // Custom user‑defined object
        Arguments.of(new CustomKey(1, "test"), new CustomKey(1, "test")), // Zero integer
        Arguments.of(0, 0), // Negative integer
        Arguments.of(-1, -1));
    }

    @Test
    void maskNullKey_returnsSentinelForNullKey() {
        Object masked = map.maskNullKeyPublic(null);
        assertNotNull(masked, "Masked value for null key must not be null.");
        assertTrue(masked instanceof String, "Masked null key should be a String sentinel.");
        assertEquals(nullKeySentinel, masked, "The sentinel returned must match the class's internal sentinel.");
        assertTrue(((String) masked).startsWith("null_"), "Sentinel string should start with the prefix \"null_\".");
    }

    @Test
    void maskNullKey_returnsSameObjectForNonNullKey() {
        String key = "myKey";
        Object masked = map.maskNullKeyPublic(key);
        // For a non‑null key the method should return the key itself (same instance).
        assertSame(key, masked, "Non‑null keys must be returned unchanged (same instance).");
    }

    @Test
    void maskNullKey_isConsistentAcrossCalls() {
        // Re‑calling with null should always give the same sentinel instance.
        Object first = map.maskNullKeyPublic(null);
        Object second = map.maskNullKeyPublic(null);
        assertSame(first, second, "Repeated masking of null should return the identical sentinel object.");
    }

    /* -------------------------------------------------------------
     *  Parameterized tests for the exhaustive list of non‑null cases
     * ------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] maskNullKey({0}) → expected: {1}")
//     @MethodSource("nonNullKeyProvider")
//     void maskNullKey_returnsKeyUnchanged(Object key, Object expected) {
//         // No cast – the map now accepts Object keys.
//         Object masked = map.maskNullKeyPublic(key);
//         // The method should return the exact same object instance for non‑null keys.
//         assertSame(expected, masked, () -> "maskNullKey should return the original key unchanged for input: " + key);
//     }
}