package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.BiFunction;
import java.util.function.Function;

class AbstractConcurrentNullSafeMap_getOrDefault_Test {

    private TestMap<String, String> map;

    private ConcurrentMap<Object, Object> internal;

    /**
     * Simple concrete implementation that delegates to the backing {@code internalMap}.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        TestMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }

        /* --------------------------------------------------------------------- */
        /* Helper methods that expose the protected mask/unmask utilities for   */
        /* test setup.                                                          */
        /* --------------------------------------------------------------------- */
        Object maskKey(K key) {
            return maskNullKey(key);
        }

        Object maskValue(V value) {
            return maskNullValue(value);
        }

        /* --------------------------------------------------------------------- */
        /* Minimal required ConcurrentMap implementation. Only the operations   */
        /* needed by the tests are fully implemented; the rest throw          */
        /* UnsupportedOperationException.                                      */
        /* --------------------------------------------------------------------- */
        @Override
        public int size() {
            return internalMap.size();
        }

        @Override
        public boolean isEmpty() {
            return internalMap.isEmpty();
        }

        @Override
        public boolean containsKey(Object key) {
            return internalMap.containsKey(maskNullKey((K) key));
        }

        @Override
        public boolean containsValue(Object value) {
            return internalMap.containsValue(maskNullValue((V) value));
        }

        @Override
        public V get(Object key) {
            Object v = internalMap.get(maskNullKey((K) key));
            return v != null ? unmaskNullValue(v) : null;
        }

        @Override
        public V put(K key, V value) {
            Object previous = internalMap.put(maskNullKey(key), maskNullValue(value));
            return previous != null ? unmaskNullValue(previous) : null;
        }

        @Override
        public V remove(Object key) {
            Object removed = internalMap.remove(maskNullKey((K) key));
            return removed != null ? unmaskNullValue(removed) : null;
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
            for (Map.Entry<? extends K, ? extends V> e : m.entrySet()) {
                put(e.getKey(), e.getValue());
            }
        }

        @Override
        public void clear() {
            internalMap.clear();
        }

        @Override
        public Set<K> keySet() {
            Set<K> ks = new HashSet<>();
            for (Object k : internalMap.keySet()) {
                ks.add(unmaskNullKey(k));
            }
            return ks;
        }

        @Override
        public Collection<V> values() {
            List<V> vs = new ArrayList<>();
            for (Object v : internalMap.values()) {
                vs.add(unmaskNullValue(v));
            }
            return vs;
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            Set<Entry<K, V>> es = new HashSet<>();
            for (Entry<Object, Object> e : internalMap.entrySet()) {
                K k = unmaskNullKey(e.getKey());
                V v = unmaskNullValue(e.getValue());
                es.add(new AbstractMap.SimpleEntry<>(k, v));
            }
            return es;
        }

        @Override
        public V putIfAbsent(K key, V value) {
            Object prev = internalMap.putIfAbsent(maskNullKey(key), maskNullValue(value));
            return prev != null ? unmaskNullValue(prev) : null;
        }

        @Override
        public boolean remove(Object key, Object value) {
            return internalMap.remove(maskNullKey((K) key), maskNullValue((V) value));
        }

        @Override
        public boolean replace(K key, V oldValue, V newValue) {
            return internalMap.replace(maskNullKey(key), maskNullValue(oldValue), maskNullValue(newValue));
        }

        @Override
        public V replace(K key, V value) {
            Object prev = internalMap.replace(maskNullKey(key), maskNullValue(value));
            return prev != null ? unmaskNullValue(prev) : null;
        }

        @Override
        public V compute(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
            throw new UnsupportedOperationException("Not needed for these tests");
        }

        @Override
        public V computeIfAbsent(K key, Function<? super K, ? extends V> mappingFunction) {
            throw new UnsupportedOperationException("Not needed for these tests");
        }

        @Override
        public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
            throw new UnsupportedOperationException("Not needed for these tests");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        internal = new ConcurrentHashMap<>();
        map = new TestMap<>(internal);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required.
        map = null;
        internal = null;
    }

    @Test
    void getOrDefault_returnsExistingValue() {
        // given
        map.put("alpha", "A");
        // when
        Object result = map.getOrDefault("alpha", "default");
        // then
        assertEquals("A", result);
    }

    @Test
    void getOrDefault_returnsNullWhenStoredNullValue() {
        // given
        map.put("beta", null);
        // when
        Object result = map.getOrDefault("beta", "default");
        // then
        assertNull(result, "Expected null because the stored value is null, not the default");
    }

    @Test
    void getOrDefault_returnsDefaultWhenKeyAbsent() {
        // given – no entry for "gamma"
        // when
        Object result = map.getOrDefault("gamma", "default");
        // then
        assertEquals("default", result);
    }

    @Test
    void getOrDefault_handlesNullKey() {
        // given
        map.put(null, "nullKeyValue");
        // when
        Object result = map.getOrDefault(null, "default");
        // then
        assertEquals("nullKeyValue", result);
    }

    @Test
    void getOrDefault_returnsDefaultWhenNullKeyAbsent() {
        // given – map is empty, querying null key
        // when
        Object result = map.getOrDefault(null, "default");
        // then
        assertEquals("default", result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getOrDefault_keyPresentNonNullValue() {
        // given
        map.put("existingKey", "value1");
        // when
        Object result = map.getOrDefault("existingKey", "default");
        // then
        assertEquals("value1", result, "Should return the stored non‑null value");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getOrDefault_keyPresentNullValue() {
        // given
        map.put("nullValueKey", null);
        // when
        Object result = map.getOrDefault("nullValueKey", "default");
        // then
        assertNull(result, "Stored null value must be returned, not the default");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getOrDefault_keyAbsentReturnsDefault() {
        // when
        Object result = map.getOrDefault("missingKey", "fallback");
        // then
        assertEquals("fallback", result);
    }

    @Test
    void getOrDefault_keyAbsentReturnsNullDefault() {
        // when
        Object result = map.getOrDefault("missingKey2", null);
        // then
        assertNull(result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getOrDefault_nullKeyPresentNonNullValue() {
        // given
        map.put(null, "nullKeyValue");
        // when
        Object result = map.getOrDefault(null, "defaultForNullKey");
        // then
        assertEquals("nullKeyValue", result);
    }

    @Test
    void getOrDefault_nullKeyPresentNullValue() {
        // given
        map.put(null, null);
        // when
        Object result = map.getOrDefault(null, "defaultForNullKey");
        // then
        assertNull(result, "Null value for null key should be returned");
    }

    @Test
    void getOrDefault_nullKeyAbsentReturnsDefault() {
        // when
        Object result = map.getOrDefault(null, "defaultWhenMissing");
        // then
        assertEquals("defaultWhenMissing", result);
    }

    @Test
    void getOrDefault_nullKeyAbsentReturnsNullDefault() {
        // when
        Object result = map.getOrDefault(null, null);
        // then
        assertNull(result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getOrDefault_invalidKeyTypeThrowsClassCastException() {
        // when / then
        assertThrows(ClassCastException.class, () -> map.getOrDefault(12345, "default"), "A key of the wrong type must cause ClassCastException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getOrDefault_keyPresentValueEqualsDefault() {
        // given
        map.put("dupKey", "valueDup");
        // when
        Object result = map.getOrDefault("dupKey", "valueDup");
        // then
        assertEquals("valueDup", result, "Stored value should be returned even if it equals the default");
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getOrDefault_keyPresentBooleanFalse() {
//         // given
//         map.put("boolKey", Boolean.FALSE);
//         // when
//         Object result = map.getOrDefault("boolKey", Boolean.TRUE);
//         // then
//         assertEquals(Boolean.FALSE, result);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getOrDefault_keyPresentIntegerZero() {
//         // given
//         map.put("zeroKey", 0);
//         // when
//         Object result = map.getOrDefault("zeroKey", 1);
//         // then
//         assertEquals(0, result);
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void getOrDefault_keyPresentEmptyString() {
        // given
        map.put("emptyKey", "");
        // when
        Object result = map.getOrDefault("emptyKey", "nonEmpty");
        // then
        assertEquals("", result);
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getOrDefault_keyPresentMutableObjectReferenceEquality() {
//         // given
//         List<String> storedList = new ArrayList<>(Arrays.asList("a", "b"));
//         map.put("listKey", storedList);
//         // different instance
//         List<String> defaultList = new ArrayList<>();
//         // when
//         Object result = map.getOrDefault("listKey", defaultList);
//         // then
//         assertSame(storedList, result, "The exact stored mutable object must be returned");
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void getOrDefault_keyPresentSubclassValue() {
        // Use a map whose value type is Number to allow different numeric subclasses.
        TestMap<String, Number> numberMap = new TestMap<>(new ConcurrentHashMap<>());
        // stored as Integer
        numberMap.put("numberKey", Integer.valueOf(5));
        // when
        Number result = numberMap.getOrDefault("numberKey", Long.valueOf(10L));
        // then
        assertEquals(Integer.valueOf(5), result, "Stored Integer should be returned even though default is Long");
    }
}