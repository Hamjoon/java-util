package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_put_Test {

    /**
     * Map used for the String‑key tests (default backing LinkedHashMap).
     */
    private CaseInsensitiveMap<String, String> stringMap;

    /**
     *  Map used for the non‑String‑key tests.
     * import java.util.Collection;
     * import java.util.Map;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import java.util.AbstractMap;
     * import org.junit.jupiter.params.provider.Arguments;
     * import org.junit.jupiter.api.Test;
     * import java.util.Hashtable;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import static com.cedarsoftware.util.convert.MapConversions.V;
     * import org.junit.jupiter.api.*;
     * import java.util.stream.Stream;
     * import java.util.Collections;
     * import org.junit.jupiter.params.provider.MethodSource
     * import java.util.Locale;
     * import org.junit.jupiter.api.AfterEach;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import java.util.concurrent.ConcurrentHashMap;
     * import org.junit.jupiter.api.BeforeEach;
     * import java.util.Set;
     * import java.util.HashMap;
     * import org.junit.jupiter.params.provider.MethodSource;
     * import java.lang.reflect.Field;
     */
    private CaseInsensitiveMap<Object, String> mixedMap;

    /**
     * Primary map that stores the original keys (preserving case) and associated values.
     * This map is the one that may be swapped out in the tests via reflection.
     */
//     protected Map<K, V> map;

    /**
     * Auxiliary map that maps a lower‑cased {@link String} key to the original key
     * object stored in {@link #map}.  It is only used for {@link String} keys.
     */
//     private final Map<String, K> ciKeyMap = new HashMap<>();

    /* --------------------------------------------------------------------- */
    public static class LRUCache<K, V> {

        public enum StrategyType {

            THREADED
        }

        public LRUCache(int capacity, StrategyType strategy) {
            /* no‑op */
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instances for every test – guarantees isolation.
        stringMap = new CaseInsensitiveMap<>();
        mixedMap = new CaseInsensitiveMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the static cache to its default values so that other test classes are not affected.
        CaseInsensitiveMap.setMaxCacheLengthString(100);
        // If the library provides an LRUCache class you can reset it here.
        // CaseInsensitiveMap.replaceCache(new LRUCache<>(5000, LRUCache.StrategyType.THREADED));
    }

    /**
     * Provides test data for normal {@code put} operations.
     *
     * Each argument consists of:
     * <ul>
     *   <li>the map instance to use (String‑key map or mixed map)</li>
     *   <li>key to put (may be null)</li>
     *   <li>value to put (may be null)</li>
     *   <li>expected return value from {@code put}</li>
     *   <li>description for readability</li>
     * </ul>
     */
    private static Stream<Arguments> normalPutProvider() {
        return Stream.of(Arguments.of("stringMap", null, "nullKeyValue", null, "Putting a null key should store the entry under a null key and return null on first insertion."), Arguments.of("stringMap", "Test", "first", null, "First insertion of a String key – no previous mapping, returns null."), Arguments.of("stringMap", "TEST", "second", "first", "Inserting a key that differs only in case – returns previous value \"first\"."), Arguments.of("mixedMap", 42, "answer", null, "Putting a non‑String Integer key – returns null because key was absent."), Arguments.of("mixedMap", 42, "newAnswer", "answer", "Replacing the value for an existing Integer key – returns previous value."), Arguments.of("stringMap", "", "empty", null, "First insertion with an empty string key – returns null."), Arguments.of("stringMap", "", "second", "empty", "Second insertion with same empty string key – returns previous value."), Arguments.of("stringMap", "MixedCase", "mixed", null, "First insertion of a mixed‑case string key – returns null."), Arguments.of("stringMap", "mixedcase", "newMixed", "mixed", "Inserting a key that differs only in case – returns previous value."), Arguments.of("mixedMap", true, "bool", null, "First insertion with a Boolean key – returns null."), Arguments.of("mixedMap", true, "bool2", "bool", "Replacing the value for an existing Boolean key – returns previous value."), Arguments.of("stringMap", "NullValueKey", null, null, "Putting a key with a null value for the first time – returns null."), Arguments.of("stringMap", "NullValueKey", "nowNotNull", null, "Replacing a previously stored null value – returns null because previous value was null."), Arguments.of("stringMap", null, null, null, "First insertion where both key and value are null – returns null."), Arguments.of("stringMap", null, "again", null, "Replacing the value for an existing null key – previous value was null, so returns null."));
    }

    /**
     * Helper that injects a custom backing {@code Map} into a {@link CaseInsensitiveMap}
     * instance via reflection.
     */
    private static void setBackingMap(CaseInsensitiveMap<?, ?> target, Map<?, ?> backing) {
        try {
            Field f = CaseInsensitiveMap.class.getDeclaredField("map");
            f.setAccessible(true);
            f.set(target, backing);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to set backing map via reflection", e);
        }
    }

    /**
     * Copies all entries from {@code source} into {@code dest}, wrapping {@link String}
     * keys as required for case‑insensitive handling.  This implementation simply
     * iterates over the source map and uses {@link #put(Object, Object)} which already
     * performs the necessary conversion.
     */
//     protected Map<K, V> copy(Map<? extends K, ? extends V> source, Map<K, V> dest) {
//         for (Map.Entry<? extends K, ? extends V> e : source.entrySet()) {
//             dest.put(e.getKey(), e.getValue());
//         }
//         return dest;
//     }

    /**
     * Stub used by the test suite to reset the (unused) cache length.
     */
    public static void setMaxCacheLengthString(int max) {
        // No caching is performed in this simplified implementation.
    }

    /**
     * Stub used by the test suite to replace the (unused) cache implementation.
     */
    public static void replaceCache(LRUCache<?, ?> cache) {
        // No caching is performed in this simplified implementation.
    }

    @Test
    void put_ShouldStoreValueAndBeCaseInsensitive_ForStringKeys() {
        // given
        String keyUpper = "TeStKeY";
        String keyLower = "testkey";
        // when
        String previous = stringMap.put(keyUpper, "first");
        String replaced = stringMap.put(keyLower, "second");
        // then
        assertNull(previous);
        assertEquals("first", replaced);
        assertEquals("second", stringMap.get(keyUpper));
        assertEquals("second", stringMap.get(keyLower));
    }

    @Test
    void put_ShouldPreserveOriginalKeyCase_InEntrySet() {
        stringMap.put("MiXeD", "value1");
        Map.Entry<String, String> entry = stringMap.entrySet().iterator().next();
        assertEquals("MiXeD", entry.getKey());
        assertEquals("value1", entry.getValue());
    }

    @Test
    void put_ShouldHandleNonStringKeys_Normally() {
        Object intKey = 42;
        Object objKey = new Object();
        mixedMap.put(intKey, "intValue");
        mixedMap.put(objKey, "objValue");
        assertEquals("intValue", mixedMap.get(intKey));
        assertEquals("objValue", mixedMap.get(objKey));
        assertNull(mixedMap.get("42"));
    }

    @Test
    void put_ShouldAllowNullKey() {
        String previous = stringMap.put(null, "nullValue");
        String retrieved = stringMap.get(null);
        assertNull(previous);
        assertEquals("nullValue", retrieved);
    }

    @Test
    void put_ShouldReturnPreviousValue_ForExistingKey() {
        stringMap.put("Key", "first");
        String previous = stringMap.put("Key", "second");
        assertEquals("first", previous);
        assertEquals("second", stringMap.get("key"));
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("normalPutProvider")
    void put_NormalBehaviour(String mapIdentifier, Object key, String value, String expectedReturn, String _desc) {
        @SuppressWarnings("unchecked")
        Map<Object, String> map = "stringMap".equals(mapIdentifier) ? (Map) stringMap : (Map) mixedMap;
        String actualReturn = map.put(key, value);
        assertEquals(expectedReturn, actualReturn, "Returned value from put() does not match expectation.");
        if (key instanceof String) {
            assertEquals(value, map.get(((String) key).toUpperCase()));
            assertEquals(value, map.get(((String) key).toLowerCase()));
        } else {
            assertEquals(value, map.get(key));
        }
    }

    @Test
    void put_ShouldThrow_NullPointerException_WhenBackingMapIsHashtable_AndKeyIsNull() {
        CaseInsensitiveMap<Object, String> map = new CaseInsensitiveMap<>();
        setBackingMap(map, new Hashtable<>());
        assertThrows(NullPointerException.class, () -> map.put(null, "any"));
    }

    @Test
    void put_ShouldThrow_NullPointerException_WhenBackingMapIsConcurrentHashMap_AndValueIsNull() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        setBackingMap(map, new ConcurrentHashMap<>());
        assertThrows(NullPointerException.class, () -> map.put("someKey", null));
    }

    @Test
    void put_ShouldThrow_UnsupportedOperationException_WhenBackingMapIsUnmodifiable() {
        Map<String, String> source = new HashMap<>();
        source.put("a", "1");
        Map<String, String> unmodifiable = Collections.unmodifiableMap(source);
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        setBackingMap(map, unmodifiable);
        assertThrows(UnsupportedOperationException.class, () -> map.put("immutableKey", "value"));
    }

    @Test
    void put_ShouldThrow_ClassCastException_WhenGenericTypeIsString_ButNonStringKeyProvided() {
        @SuppressWarnings("unchecked")
        CaseInsensitiveMap<String, String> map = (CaseInsensitiveMap<String, String>) (CaseInsensitiveMap) new CaseInsensitiveMap<>();
        assertThrows(ClassCastException.class, () -> map.put((String) (Object) 12345, "value"));
    }

//     @Override
//     public V put(K key, V value) {
//         // Null keys are stored directly – the underlying map decides whether that is allowed.
//         if (key == null) {
//             return map.put(null, value);
//         }
//         // String keys need case‑insensitive handling.
//         if (key instanceof String) {
//             String lowered = ((String) key).toLowerCase(Locale.ROOT);
//             K existingKey = ciKeyMap.get(lowered);
//             // Existing entry – replace the value (and possibly the original key case).
//             if (existingKey != null) {
//                 V previous = map.get(existingKey);
//                 // If the case of the key has changed we must remove the old entry
//                 // and insert a new one with the new case.
//                 if (!existingKey.equals(key)) {
//                     map.remove(existingKey);
//                     map.put(key, value);
//                 } else {
//                     map.put(key, value);
//                 }
//                 // Update the lookup map so that future look‑ups use the new key object.
//                 ciKeyMap.put(lowered, key);
//                 return previous;
//             } else // first insertion for this lower‑cased key
//             {
//                 ciKeyMap.put(lowered, key);
//                 return map.put(key, value);
//             }
//         }
//         // Non‑String keys are stored unchanged.
//         return map.put(key, value);
//     }

//     @Override
//     public V get(Object key) {
//         if (key == null) {
//             return map.get(null);
//         }
//         if (key instanceof String) {
//             String lowered = ((String) key).toLowerCase(Locale.ROOT);
//             K originalKey = ciKeyMap.get(lowered);
//             return (originalKey == null) ? null : map.get(originalKey);
//         }
//         return map.get(key);
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         if (key == null) {
//             return map.containsKey(null);
//         }
//         if (key instanceof String) {
//             String lowered = ((String) key).toLowerCase(Locale.ROOT);
//             return ciKeyMap.containsKey(lowered);
//         }
//         return map.containsKey(key);
//     }

//     @Override
//     public V remove(Object key) {
//         if (key == null) {
//             return map.remove(null);
//         }
//         if (key instanceof String) {
//             String lowered = ((String) key).toLowerCase(Locale.ROOT);
//             K originalKey = ciKeyMap.remove(lowered);
//             return (originalKey == null) ? null : map.remove(originalKey);
//         }
//         return map.remove(key);
//     }

//     @Override
//     public void clear() {
//         map.clear();
//         ciKeyMap.clear();
//     }

//     @Override
//     public int size() {
//         return map.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return map.isEmpty();
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         return map.containsValue(value);
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         // The underlying map already stores the original key objects, so we can
//         // simply delegate to it.
//         return map.entrySet();
//     }

//     @Override
//     public Set<K> keySet() {
//         return map.keySet();
//     }

//     @Override
//     public Collection<V> values() {
//         return map.values();
//     }
}