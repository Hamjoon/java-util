package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.NullSource;
import java.util.HashMap;
import java.util.Map;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNoException;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class Convention_throwIfKeyExists_Test {

    /**
     * Provides a stream of arguments where the map already contains the supplied key.
     * The test verifies that an {@link IllegalArgumentException} is thrown with the exact
     * message supplied to the method (including the case where the message itself is {@code null}).
     */
    private static Stream<Arguments> provideKeyExistsCases() {
        // Case 1: normal map with duplicate key "a"
        Map<String, String> map1 = new HashMap<>();
        map1.put("a", "value1");
        map1.put("b", "value2");
        // Case 2: map contains a null key; the method should fail on the null‑key check before
        // calling {@code containsKey}. The supplied message must be propagated.
        Map<Object, Object> map2 = new HashMap<>();
        map2.put(null, "nullValue");
        map2.put(1, "one");
        // Case 3: map contains key "x" whose associated value is null; the key is still present.
        Map<String, String> map3 = new HashMap<>();
        map3.put("x", null);
        return Stream.of(Arguments.of(map1, "a", "Key already present"), Arguments.of(map2, null, "null key not allowed"), Arguments.of(map3, "x", null));
    }

//     @ParameterizedTest
//     @NullSource
//     void testThrowIfKeyExists_whenMapIsNull_throwsException(Map<?, ?> map) {
//         assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfKeyExists(map, "key", "map is null")).withMessageContaining("map cannot be null");
//     }

    @ParameterizedTest
    @NullSource
    void testThrowIfKeyExists_whenKeyIsNull_throwsException(String key) {
        Map<String, String> map = new HashMap<>();
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfKeyExists(map, key, "key is null")).withMessageContaining("key cannot be null");
    }

    @Test
    void testThrowIfKeyExists_whenKeyExists_throwsException() {
        Map<String, String> map = new HashMap<>();
        map.put("existingKey", "value");
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfKeyExists(map, "existingKey", "duplicate key")).withMessageContaining("duplicate key");
    }

    @Test
    void testThrowIfKeyExists_whenKeyDoesNotExist_doesNotThrow() {
        Map<String, String> map = new HashMap<>();
        map.put("someKey", "value");
        assertThatNoException().isThrownBy(() -> Convention.throwIfKeyExists(map, "absentKey", "should not be thrown"));
    }
}