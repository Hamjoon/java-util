package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Convention_throwIfKeyExists_Test {

    /**
     * Simple key class where equality is based on the {@code id} field.
     */
    private static final class CustomKey {

        private final String id;

        CustomKey(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof CustomKey))
                return false;
            CustomKey that = (CustomKey) o;
            return Objects.equals(id, that.id);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }

        @Override
        public String toString() {
            return "CustomKey{id='" + id + "'}";
        }
    }

    @ParameterizedTest
    @NullSource
    void testThrowIfKeyExists_whenMapIsNull_throwsException(Map<?, ?> map) {
        // Cast to raw Map to satisfy generic signature of Convention.throwIfKeyExists
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfKeyExists((Map) map, "anyKey", "myMessage")).withMessageContaining("map cannot be null");
    }

    @ParameterizedTest
    @NullSource
    void testThrowIfKeyExists_whenKeyIsNull_throwsException(String key) {
        Map<String, String> map = new HashMap<>();
        map.put("present", "value");
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfKeyExists(map, key, "myMessage")).withMessageContaining("key cannot be null");
    }

    @Test
    void testThrowIfKeyExists_whenKeyExists_throwsException() {
        Map<String, String> map = new HashMap<>();
        map.put("existingKey", "someValue");
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfKeyExists(map, "existingKey", "duplicate key")).withMessageContaining("duplicate key");
    }

    @Test
    void testThrowIfKeyExists_whenKeyDoesNotExist_doesNotThrow() {
        Map<String, String> map = new HashMap<>();
        map.put("otherKey", "value");
        assertThatNoException().isThrownBy(() -> Convention.throwIfKeyExists(map, "missingKey", "should not be used"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void testThrowIfKeyExists_whenMessageIsNullOrEmpty(String message) {
        Map<String, String> map = new HashMap<>();
        map.put("k", "v");
        // ensure the key exists
        map.put("k", "v");
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfKeyExists(map, "k", message)).withMessageContaining(message == null ? "null" : message);
    }

    @Test
    void testThrowIfKeyExists_unmodifiableMap_keyExists_throws() {
        Map<String, String> base = new HashMap<>();
        base.put("dup", "v1");
        Map<String, String> map = Collections.unmodifiableMap(base);
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfKeyExists(map, "dup", "Exists in unmodifiable map")).withMessageContaining("Exists in unmodifiable map");
    }

    @Test
    void testThrowIfKeyExists_unmodifiableMap_keyMissing_noThrow() {
        Map<String, String> base = new HashMap<>();
        base.put("a", "1");
        base.put("b", "2");
        Map<String, String> map = Collections.unmodifiableMap(base);
        assertThatNoException().isThrownBy(() -> Convention.throwIfKeyExists(map, "c", "Irrelevant"));
    }

    @Test
    void testThrowIfKeyExists_concurrentHashMap_keyExists_throws() {
        ConcurrentMap<String, String> map = new ConcurrentHashMap<>();
        map.put("key1", "val1");
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfKeyExists(map, "key1", "Concurrent map duplicate")).withMessageContaining("Concurrent map duplicate");
    }

    @Test
    void testThrowIfKeyExists_concurrentHashMap_keyMissing_noThrow() {
        ConcurrentMap<String, String> map = new ConcurrentHashMap<>();
        map.put("alpha", "a");
        map.put("beta", "b");
        assertThatNoException().isThrownBy(() -> Convention.throwIfKeyExists(map, "gamma", "Concurrent map missing"));
    }

    @Test
    void testThrowIfKeyExists_treeMap_caseInsensitive_keyExists_throws() {
        // TreeMap with a case‑insensitive comparator
        TreeMap<String, String> map = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        map.put("CaseInsensitive", "value");
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfKeyExists(map, "caseinsensitive", "Case‑insensitive map duplicate")).withMessageContaining("Case‑insensitive map duplicate");
    }

    @Test
    void testThrowIfKeyExists_treeMap_caseSensitive_keyMissing_noThrow() {
        // Default comparator → case‑sensitive
        TreeMap<String, String> map = new TreeMap<>();
        map.put("CaseSensitive", "value");
        assertThatNoException().isThrownBy(() -> Convention.throwIfKeyExists(map, "casesensitive", "Case‑sensitive map missing"));
    }

    @Test
    void testThrowIfKeyExists_customKey_equalInstances_throws() {
        Map<CustomKey, String> map = new HashMap<>();
        map.put(new CustomKey("customKey"), "value");
        // Different instance but same logical id → equals() returns true
        CustomKey lookupKey = new CustomKey("customKey");
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> Convention.throwIfKeyExists(map, lookupKey, "Custom key duplicate")).withMessageContaining("Custom key duplicate");
    }

    @Test
    void testThrowIfKeyExists_customKey_unequalInstances_noThrow() {
        Map<CustomKey, String> map = new HashMap<>();
        map.put(new CustomKey("customKey"), "value");
        // Different logical id → not equal
        CustomKey lookupKey = new CustomKey("different");
        assertThatNoException().isThrownBy(() -> Convention.throwIfKeyExists(map, lookupKey, "Custom key not present"));
    }

    @Test
    void testThrowIfKeyExists_mapContainsKeyThrows_propagatesIllegalStateException() {
        @SuppressWarnings("unchecked")
        Map<String, String> mockMap = mock(Map.class);
        when(mockMap.containsKey(anyString())).thenThrow(new IllegalStateException("containsKey not allowed"));
        // The null‑checks succeed because the map and key are non‑null.
        assertThatExceptionOfType(IllegalStateException.class).isThrownBy(() -> Convention.throwIfKeyExists(mockMap, "anyKey", "should not matter")).withMessageContaining("containsKey not allowed");
    }

    @Test
    void testThrowIfKeyExists_mapContainsKeyThrows_propagatesClassCastException() {
        @SuppressWarnings("unchecked")
        Map // raw type to avoid generic compile‑time mismatch
        rawMockMap = mock(Map.class);
        when(rawMockMap.containsKey(any())).thenThrow(new ClassCastException("key type mismatch"));
        // The key type mismatch is simulated by the mock.
        assertThatExceptionOfType(ClassCastException.class).isThrownBy(() -> Convention.throwIfKeyExists(rawMockMap, 12345, "irrelevant")).withMessageContaining("key type mismatch");
    }
}
