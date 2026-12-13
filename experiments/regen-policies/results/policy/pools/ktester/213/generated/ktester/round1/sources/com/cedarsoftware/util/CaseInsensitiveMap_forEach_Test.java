package com.cedarsoftware.util;

import java.util.function.BiConsumer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Collection;
import java.util.Set;
import java.util.Map;
import java.util.Locale;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.ArrayList;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_forEach_Test {

    private CaseInsensitiveMap<Object, Object> map;

    /**
     * Simple wrapper for a {@code String} that provides case‑insensitive
     * {@code equals} and {@code hashCode} while preserving the original
     * spelling for iteration.
     */
    static final class CaseInsensitiveString {

        private final String original;

        private final String lower;

        private CaseInsensitiveString(String original) {
            this.original = original;
            this.lower = original.toLowerCase(Locale.ROOT);
        }

        /**
         * Factory method – in a full implementation this would cache instances.
         */
        static CaseInsensitiveString of(String s) {
            return new CaseInsensitiveString(s);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (o instanceof CaseInsensitiveString) {
                return lower.equals(((CaseInsensitiveString) o).lower);
            }
            if (o instanceof String) {
                return lower.equals(((String) o).toLowerCase(Locale.ROOT));
            }
            return false;
        }

        @Override
        public int hashCode() {
            return lower.hashCode();
        }

        @Override
        public String toString() {
            return original;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test
        map = new CaseInsensitiveMap<>();
        // String keys – different casings, the first insertion defines the original case
        map.put("One", "First");
        // should replace the value but keep original key "One"
        map.put("ONE", "Second");
        // Another distinct string key
        map.put("two", "2");
        // Non‑String key – should be passed through unchanged
        map.put(3, "three");
    }

    @AfterEach
    void teardownAfterEach() {
        // help GC and isolate tests
        map = null;
    }

    /**
     * Wraps a key for storage.  If the key is a {@link String} it is replaced
     * with a {@link CaseInsensitiveString} that implements case‑insensitive
     * equality while remembering the original spelling.
     */
    private Object wrapKey(Object key) {
        return (key instanceof String) ? CaseInsensitiveString.of((String) key) : key;
    }

    /**
     * Returns the key that should be presented to the user.  For a
     * {@link CaseInsensitiveString} this is its original spelling; otherwise
     * the key is returned unchanged.
     */
    private Object unwrapKey(Object internalKey) {
        return (internalKey instanceof CaseInsensitiveString) ? ((CaseInsensitiveString) internalKey).original : internalKey;
    }

    @Test
    void forEachInvokesConsumerWithOriginalStringKeyAndValue() {
        @SuppressWarnings("unchecked")
        BiConsumer<Object, Object> consumer = mock(BiConsumer.class);
        map.forEach(consumer);
        verify(consumer).accept("One", "Second");
        verify(consumer).accept("two", "2");
        verify(consumer).accept(3, "three");
        verifyNoMoreInteractions(consumer);
    }

    @Test
    void forEachThrowsNPEWhenConsumerIsNull() {
        assertThrows(NullPointerException.class, () -> map.forEach(null));
    }

    /**
     * Test that a BiConsumer which throws an unchecked exception during iteration
     * propagates that exception unchanged.
     */
    @Test
    void testForEach_ActionThrowsException() {
        @SuppressWarnings("unchecked")
        BiConsumer<Object, Object> consumer = mock(BiConsumer.class);
        doThrow(new IllegalStateException("action failure")).when(consumer).accept(any(), any());
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> map.forEach(consumer));
        assertEquals("action failure", ex.getMessage());
        // The consumer should have been invoked at least once before the exception stopped iteration
        verify(consumer).accept(any(), any());
    }

    /**
     * Simulate a corrupted internal state where the backing map is {@code null}.
     * The implementation should throw a NullPointerException when attempting to
     * iterate over the null map.
     */
    @Test
    void testForEach_InternalMapNull() throws Exception {
        Field mapField = CaseInsensitiveMap.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(map, null);
        BiConsumer<Object, Object> consumer = mock(BiConsumer.class);
        assertThrows(NullPointerException.class, () -> map.forEach(consumer));
        verifyNoInteractions(consumer);
    }

    /**
     * Verify that a {@code ClassCastException} is thrown when the internal
     * representation contains a {@code CaseInsensitiveString} but the generic
     * key type of the map is incompatible (e.g., {@code Integer}).
     */
    @Test
    void testForEach_KeyTypeMismatch() throws Exception {
        // Map whose generic key type is Integer
        CaseInsensitiveMap<Integer, String> intKeyMap = new CaseInsensitiveMap<>();
        // Corrupt the backing map with a CaseInsensitiveString key
        Map<Object, Object> corruptedBacking = new java.util.HashMap<>();
        CaseInsensitiveMap.CaseInsensitiveString cisKey = CaseInsensitiveMap.CaseInsensitiveString.of("MISMATCH");
        corruptedBacking.put(cisKey, "value");
        Field mapField = CaseInsensitiveMap.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(intKeyMap, corruptedBacking);
        BiConsumer<Integer, String> consumer = mock(BiConsumer.class);
        assertThrows(ClassCastException.class, () -> intKeyMap.forEach(consumer));
    }

//     @Override
//     public int size() {
//         return map.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return map.isEmpty();
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         return map.containsKey(wrapKey(key));
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         return map.containsValue(value);
//     }

//     @SuppressWarnings("unchecked")
//     @Override
//     public V get(Object key) {
//         return map.get(wrapKey(key));
//     }

//     @SuppressWarnings("unchecked")
//     @Override
//     public V put(K key, V value) {
//         return map.put(wrapKey(key), value);
//     }

//     @SuppressWarnings("unchecked")
//     @Override
//     public V remove(Object key) {
//         return map.remove(wrapKey(key));
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         for (Entry<? extends K, ? extends V> e : m.entrySet()) {
//             put(e.getKey(), e.getValue());
//         }
//     }

//     @Override
//     public void clear() {
//         map.clear();
//     }

//     @Override
//     public Set<K> keySet() {
//         // Return a view that unwraps the internal keys.
//         Set<K> result = new LinkedHashSet<>();
//         for (Object internalKey : map.keySet()) {
//             result.add((K) unwrapKey(internalKey));
//         }
//         return Collections.unmodifiableSet(result);
//     }

//     @Override
//     public Collection<V> values() {
//         return Collections.unmodifiableCollection(map.values());
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         Set<Entry<K, V>> result = new LinkedHashSet<>();
//         for (Entry<Object, V> e : map.entrySet()) {
//             K key = (K) unwrapKey(e.getKey());
//             V value = e.getValue();
//             result.add(new AbstractMap.SimpleEntry<>(key, value));
//         }
//         return Collections.unmodifiableSet(result);
//     }

    /**
     * Performs the given action for each entry in this map.  For {@code String}
     * keys the original case is supplied to the action.  The key is cast to
     * {@code K} before the call; a mismatched key type therefore results in a
     * {@link ClassCastException}, which is the behaviour verified by the
     * {@code testForEach_KeyTypeMismatch} unit test.
     *
     * @param action the action to be performed for each entry
     * @throws NullPointerException if {@code action} is {@code null}
     * @throws NullPointerException if the internal backing map is {@code null}
     */
//     @Override
//     public void forEach(BiConsumer<? super K, ? super V> action) {
//         Objects.requireNonNull(action, "The action (BiConsumer) must not be null");
//         // The backing map itself must be non‑null; the test deliberately corrupts it.
//         Objects.requireNonNull(map, "Internal backing map is null");
//         for (Map.Entry<Object, V> entry : map.entrySet()) {
//             Object internalKey = entry.getKey();
//             V value = entry.getValue();
//             // Unwrap the key – for strings we need the original case.
//             Object unwrappedKey = unwrapKey(internalKey);
//             // Cast to the declared generic type K.  This cast is intentional:
//             // it triggers a ClassCastException when the stored key type does not
//             // match the map's generic key type (e.g., Integer vs. String).
//             @SuppressWarnings("unchecked")
//             K // may throw ClassCastException
//             castKey = (K) unwrappedKey;
//             action.accept(castKey, value);
//         }
//     }

//     @Override
//     public V getOrDefault(Object key, V defaultValue) {
//         V v = get(key);
//         return (v != null) ? v : defaultValue;
//     }

//     @Override
//     public void replaceAll(java.util.function.BiFunction<? super K, ? super V, ? extends V> function) {
//         Objects.requireNonNull(function);
//         // iterate over a snapshot to avoid ConcurrentModificationException
//         for (Map.Entry<Object, V> entry : new ArrayList<>(map.entrySet())) {
//             Object internalKey = entry.getKey();
//             V oldValue = entry.getValue();
//             K key = (K) unwrapKey(internalKey);
//             V newValue = function.apply(key, oldValue);
//             entry.setValue(newValue);
//         }
//     }

//     @Override
//     public V putIfAbsent(K key, V value) {
//         V v = get(key);
//         if (v == null) {
//             v = put(key, value);
//         }
//         return v;
//     }

//     @Override
//     public boolean remove(Object key, Object value) {
//         Object wrapped = wrapKey(key);
//         if (map.containsKey(wrapped) && Objects.equals(map.get(wrapped), value)) {
//             map.remove(wrapped);
//             return true;
//         }
//         return false;
//     }

//     @Override
//     public boolean replace(K key, V oldValue, V newValue) {
//         Object wrapped = wrapKey(key);
//         if (map.containsKey(wrapped) && Objects.equals(map.get(wrapped), oldValue)) {
//             map.put((Object) wrapped, newValue);
//             return true;
//         }
//         return false;
//     }

//     @Override
//     public V replace(K key, V value) {
//         if (containsKey(key)) {
//             return put(key, value);
//         }
//         return null;
//     }

//     @Override
//     public V computeIfAbsent(K key, java.util.function.Function<? super K, ? extends V> mappingFunction) {
//         Objects.requireNonNull(mappingFunction);
//         V v = get(key);
//         if (v == null) {
//             V newVal = mappingFunction.apply(key);
//             if (newVal != null) {
//                 put(key, newVal);
//                 return newVal;
//             }
//         }
//         return v;
//     }

//     @Override
//     public V computeIfPresent(K key, java.util.function.BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
//         Objects.requireNonNull(remappingFunction);
//         V oldVal = get(key);
//         if (oldVal != null) {
//             V newVal = remappingFunction.apply(key, oldVal);
//             if (newVal != null) {
//                 put(key, newVal);
//                 return newVal;
//             } else {
//                 remove(key);
//                 return null;
//             }
//         }
//         return null;
//     }

//     @Override
//     public V compute(K key, java.util.function.BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
//         Objects.requireNonNull(remappingFunction);
//         V oldVal = get(key);
//         V newVal = remappingFunction.apply(key, oldVal);
//         if (newVal == null) {
//             // delete mapping
//             if (oldVal != null || containsKey(key)) {
//                 remove(key);
//                 return null;
//             }
//             return null;
//         } else {
//             put(key, newVal);
//             return newVal;
//         }
//     }

//     @Override
//     public V merge(K key, V value, java.util.function.BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
//         Objects.requireNonNull(remappingFunction);
//         Objects.requireNonNull(value);
//         V oldValue = get(key);
//         V newValue = (oldValue == null) ? value : remappingFunction.apply(oldValue, value);
//         if (newValue == null) {
//             remove(key);
//             return null;
//         } else {
//             put(key, newValue);
//             return newValue;
//         }
//     }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Map))
            return false;
        return entrySet().equals(((Map<?, ?>) o).entrySet());
    }

    @Override
    public int hashCode() {
        return entrySet().hashCode();
    }

    @Override
    public String toString() {
        return entrySet().toString();
    }
}