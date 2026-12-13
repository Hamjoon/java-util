package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.assertj.core.api.Assertions;
import java.util.HashMap;
import java.util.Map;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNoException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@ExtendWith(MockitoExtension.class)
class Convention_throwIfKeyExists_Test {

    /**
     * A reusable map instance for the tests that need a non‑null map.
     */
    private Map<String, String> map;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map before each test to avoid cross‑test contamination.
        map = new HashMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map reference – helps the GC and makes the intent explicit.
        map.clear();
        map = null;
    }

    private static Stream<Arguments> nullArgumentProvider() {
        return Stream.of(// map is null
        Arguments.of(null, "anyKey", "should not matter", "map cannot be null"), // key is null
        Arguments.of(new HashMap<String, Object>(), null, "should not matter", "key cannot be null"));
    }

    private static Stream<Arguments> keyExistenceProvider() {
        return Stream.of(// Simple duplicate key
        Arguments.of(mapOf(entry("a", 1)), "a", "duplicate key", "duplicate key"), // Key present with a null value
        Arguments.of(mapOf(entry("b", null)), "b", "null value present", "null value present"), // Message itself is null
        Arguments.of(mapOf(entry("x", 10), entry("y", 20)), "y", null, null), // Empty string message
        Arguments.of(mapOf(entry("alpha", "A")), "alpha", "", ""));
    }

    private static Stream<Arguments> noExceptionProvider() {
        return Stream.of(// Key absent in a map with a single entry
        Arguments.of(mapOf(entry("a", 1)), "b", "should not be used"), // Empty map
        Arguments.of(new HashMap<String, Object>(), "anyKey", "irrelevant"), // Larger map, key missing
        Arguments.of(mapOf(entry("1", "one"), entry("2", "two")), "3", "key missing"));
    }

    private static <K, V> Map<K, V> mapOf(Map.Entry<K, V>... entries) {
        Map<K, V> map = new HashMap<>();
        for (Map.Entry<K, V> e : entries) {
            map.put(e.getKey(), e.getValue());
        }
        return map;
    }

    private static <K, V> Map.Entry<K, V> entry(K key, V value) {
        return new Map.Entry<>() {

            @Override
            public K getKey() {
                return key;
            }

            @Override
            public V getValue() {
                return value;
            }

            @Override
            public V setValue(V v) {
                throw new UnsupportedOperationException();
            }
        };
    }

    @Test
    void whenMapIsNull_thenThrowIllegalArgumentException() {
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfKeyExists(null, "anyKey", "map cannot be null")).withMessageContaining("map cannot be null");
    }

    @Test
    void whenKeyIsNull_thenThrowIllegalArgumentException() {
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfKeyExists(map, null, "key cannot be null")).withMessageContaining("key cannot be null");
    }

//     @Test
//     void whenKeyAlreadyExists_thenThrowIllegalArgumentExceptionWithCustomMessage() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Convention.throwIfKeyExists(testMap, key, message));
//         // The expected message may be null – AssertJ handles that correctly.
//         assertThat(ex.getMessage()).isEqualTo(expectedMessage);
//     }

    @Test
    void whenKeyDoesNotExist_thenNoExceptionIsThrown() {
        assertThatNoException().isThrownBy(() -> Convention.throwIfKeyExists(map, "absentKey", "should not matter"));
    }

    /**
     * Null argument validation – the method should delegate to {@code throwIfNull}
     * and raise an {@link IllegalArgumentException} with the appropriate message.
     */
    @ParameterizedTest(name = "[{index}] map={0}, key={1}, message={2}")
    @MethodSource("nullArgumentProvider")
    void whenNullArgument_thenThrowIllegalArgumentException(Map<String, Object> testMap, String key, String message, String expectedMessage) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Convention.throwIfKeyExists(testMap, key, message));
        assertThat(ex.getMessage()).isEqualTo(expectedMessage);
    }

    /**
     * No‑exception validation – when the map does not contain the supplied key,
     * the method should complete silently.
     */
    @ParameterizedTest(name = "[{index}] map={0}, key={1}, message={2}")
    @MethodSource("noExceptionProvider")
    void whenKeyAbsent_thenNoExceptionIsThrown(Map<String, Object> testMap, String key, String message) {
        assertDoesNotThrow(() -> Convention.throwIfKeyExists(testMap, key, message));
    }
}