package com.cedarsoftware.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Set;
import java.util.Map;
import java.util.List;
import java.util.Collection;
import java.util.concurrent.ConcurrentMap;
import java.util.ArrayList;
import java.util.function.BiFunction;
import java.util.concurrent.ConcurrentHashMap;
import java.util.HashSet;
import java.util.AbstractMap;
import java.util.Objects;
import java.util.function.Function;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_computeIfAbsent_Test {

    private TestConcurrentNullSafeMap<String, String> map;

    private TestConcurrentNullSafeMap<Object, String> mapWithObjectKey;

    /**
     * The underlying map that stores masked keys and values.
     */
    protected final ConcurrentMap<Object, Object> internalMap;

    /**
     * Sentinel used to represent a stored {@code null} key or value.
     */
    static final class NullSentinel {

        static final NullSentinel NULL_VALUE = new NullSentinel();

        private NullSentinel() {
        }
    }

    /**
     * Concrete implementation used only for testing.
     */
    private static class TestConcurrentNullSafeMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        TestConcurrentNullSafeMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test to avoid cross‑test interference.
        ConcurrentMap<Object, Object> internal = new ConcurrentHashMap<>();
        map = new TestConcurrentNullSafeMap<>(internal);
        ConcurrentMap<Object, Object> internalObj = new ConcurrentHashMap<>();
        mapWithObjectKey = new TestConcurrentNullSafeMap<>(internalObj);
    }

    /**
     * Calls the protected {@code maskNullKey} method on the given map instance.
     */
    private static Object maskNullKey(TestConcurrentNullSafeMap<?, ?> map, Object key) {
        return key == null ? AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE : key;
    }

    private Object maskNullValue(Object value) {
        return value == null ? AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE : value;
    }

    private Object unmask(Object stored) {
        return stored == AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE ? null : stored;
    }

    @Test
    void computeIfAbsent_returnsExistingValueWhenPresent() {
        // Arrange
        map.put("key", "existing");
        @SuppressWarnings("unchecked")
        Function<String, String> mappingFunction = mock(Function.class);
        // Act
        String result = map.computeIfAbsent("key", mappingFunction);
        // Assert
        assertEquals("existing", result, "Should return the already stored value");
        verifyNoInteractions(mappingFunction);
    }

    @Test
    void computeIfAbsent_computesAndStoresWhenAbsent() {
        // Arrange
        @SuppressWarnings("unchecked")
        Function<String, String> mappingFunction = mock(Function.class);
        when(mappingFunction.apply("absent")).thenReturn("computed");
        // Act
        String result = map.computeIfAbsent("absent", mappingFunction);
        // Assert
        assertEquals("computed", result, "Should return the newly computed value");
        verify(mappingFunction, times(1)).apply("absent");
        assertEquals("computed", map.get("absent"), "The computed value must be stored in the map");
    }

    @Test
    void computeIfAbsent_removesMappingWhenFunctionReturnsNull() {
        // Arrange
        @SuppressWarnings("unchecked")
        Function<String, String> mappingFunction = mock(Function.class);
        when(mappingFunction.apply("nullResult")).thenReturn(null);
        // Act
        String result = map.computeIfAbsent("nullResult", mappingFunction);
        // Assert
        assertNull(result, "Result should be null when mapping function returns null");
        verify(mappingFunction, times(1)).apply("nullResult");
        assertFalse(map.containsKey("nullResult"), "No entry should remain for the key");
    }

    @Test
    void computeIfAbsent_allowsNullKey() {
        // Arrange
        @SuppressWarnings("unchecked")
        Function<Object, String> mappingFunction = mock(Function.class);
        when(mappingFunction.apply(null)).thenReturn("nullKeyValue");
        // Act
        String result = mapWithObjectKey.computeIfAbsent(null, mappingFunction);
        // Assert
        assertEquals("nullKeyValue", result, "Should handle a null key correctly");
        verify(mappingFunction, times(1)).apply(null);
        assertEquals("nullKeyValue", mapWithObjectKey.get(null), "The value associated with the null key must be stored");
    }

    /**
     * Returns the {@code internalMap} field of the given map instance.
     */
    @SuppressWarnings("unchecked")
    private static ConcurrentMap<Object, Object> getInternalMap(TestConcurrentNullSafeMap<?, ?> map) {
        try {
            var f = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
            f.setAccessible(true);
            return (ConcurrentMap<Object, Object>) f.get(map);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void computeIfAbsent_keyPresentWithNullSentinel_isTreatedAsAbsent() {
        // Arrange: put a null key mapped to the internal NULL_VALUE sentinel.
        Object maskedNullKey = maskNullKey(mapWithObjectKey, null);
        ConcurrentMap<Object, Object> internal = getInternalMap(mapWithObjectKey);
        internal.put(maskedNullKey, AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE);
        @SuppressWarnings("unchecked")
        Function<Object, String> mappingFunction = mock(Function.class);
        when(mappingFunction.apply(null)).thenReturn("computedFromNullKey");
        // Act
        String result = mapWithObjectKey.computeIfAbsent(null, mappingFunction);
        // Assert
        assertEquals("computedFromNullKey", result, "Sentinel‑null value should be treated as absent and cause computation");
        verify(mappingFunction, times(1)).apply(null);
        assertEquals("computedFromNullKey", mapWithObjectKey.get(null), "The newly computed value must replace the sentinel entry");
    }

    @Test
    void computeIfAbsent_concurrentRaceReturnsRacedValue() {
        // Arrange: a mock internal map that will simulate a race.
        @SuppressWarnings("unchecked")
        ConcurrentMap<Object, Object> internalMock = mock(ConcurrentMap.class);
        TestConcurrentNullSafeMap<String, String> raceMap = new TestConcurrentNullSafeMap<>(internalMock);
        Object maskedKey = maskNullKey(raceMap, "4");
        // The key is initially absent.
        when(internalMock.get(maskedKey)).thenReturn(null);
        // Simulate another thread inserting "racedValue" during compute.
        when(internalMock.compute(eq(maskedKey), any())).thenAnswer(invocation -> "racedValue");
        // After compute, a get should return the raced value.
        when(internalMock.get(maskedKey)).thenReturn("racedValue");
        @SuppressWarnings("unchecked")
        Function<String, String> mappingFunction = mock(Function.class);
        when(mappingFunction.apply("4")).thenReturn("firstValue");
        // Act
        String result = raceMap.computeIfAbsent("4", mappingFunction);
        // Assert
        assertEquals("racedValue", result, "When another thread inserts a value, computeIfAbsent must return the raced value");
        verify(mappingFunction, times(1)).apply("4");
    }

    @Test
    void computeIfAbsent_nullMappingFunction_throwsNullPointerException() {
        // Arrange & Act & Assert
        assertThrows(NullPointerException.class, () -> map.computeIfAbsent("5", null), "A null mappingFunction must cause NPE per Map contract");
    }

    @Test
    void computeIfAbsent_mappingFunctionThrowsUncheckedException_propagates() {
        // Arrange
        @SuppressWarnings("unchecked")
        Function<String, String> badFunction = mock(Function.class);
        when(badFunction.apply("6")).thenThrow(new IllegalArgumentException("bad"));
        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> map.computeIfAbsent("6", badFunction), "The unchecked exception must be propagated");
        assertEquals("bad", ex.getMessage());
        // Ensure the map was not modified.
        assertFalse(map.containsKey("6"), "Map must remain unchanged after exception");
    }

//     @Override
//     public V get(Object key) {
//         Object v = internalMap.get(maskNullKey(key));
//         return (V) unmask(v);
//     }

//     @Override
//     public V put(K key, V value) {
//         Object prev = internalMap.put(maskNullKey(key), maskNullValue(value));
//         return (V) unmask(prev);
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         return internalMap.containsKey(maskNullKey(key));
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         return internalMap.containsValue(maskNullValue(value));
//     }

//     @Override
//     public V remove(Object key) {
//         Object prev = internalMap.remove(maskNullKey(key));
//         return (V) unmask(prev);
//     }

//     @Override
//     public void clear() {
//         internalMap.clear();
//     }

//     @Override
//     public int size() {
//         return internalMap.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return internalMap.isEmpty();
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         for (Entry<? extends K, ? extends V> e : m.entrySet()) {
//             put(e.getKey(), e.getValue());
//         }
//     }

//     @Override
//     public Set<K> keySet() {
//         Set<K> ks = new HashSet<>();
//         for (Object o : internalMap.keySet()) {
//             ks.add((K) unmask(o));
//         }
//         return ks;
//     }

//     @Override
//     public Collection<V> values() {
//         List<V> vals = new ArrayList<>();
//         for (Object o : internalMap.values()) {
//             vals.add((V) unmask(o));
//         }
//         return vals;
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         Set<Entry<K, V>> set = new HashSet<>();
//         for (Map.Entry<Object, Object> e : internalMap.entrySet()) {
//             K k = (K) unmask(e.getKey());
//             V v = (V) unmask(e.getValue());
//             set.add(new AbstractMap.SimpleEntry<>(k, v));
//         }
//         return set;
//     }

//     @Override
//     public V putIfAbsent(K key, V value) {
//         Objects.requireNonNull(value);
//         Object prev = internalMap.putIfAbsent(maskNullKey(key), maskNullValue(value));
//         return (V) unmask(prev);
//     }

//     @Override
//     public boolean remove(Object key, Object value) {
//         return internalMap.remove(maskNullKey(key), maskNullValue(value));
//     }

//     @Override
//     public boolean replace(K key, V oldValue, V newValue) {
//         return internalMap.replace(maskNullKey(key), maskNullValue(oldValue), maskNullValue(newValue));
//     }

//     @Override
//     public V replace(K key, V value) {
//         Object prev = internalMap.replace(maskNullKey(key), maskNullValue(value));
//         return (V) unmask(prev);
//     }

//     @Override
//     public V compute(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
//         Objects.requireNonNull(remappingFunction);
//         Object maskedKey = maskNullKey(key);
//         while (true) {
//             Object oldMasked = internalMap.get(maskedKey);
//             V oldVal = (V) unmask(oldMasked);
//             V newVal = remappingFunction.apply(key, oldVal);
//             Object newMasked = maskNullValue(newVal);
//             if (oldMasked == null) {
//                 if (newVal == null)
//                     return null;
//                 if (internalMap.putIfAbsent(maskedKey, newMasked) == null)
//                     return newVal;
//             } else {
//                 if (newVal == null) {
//                     if (internalMap.remove(maskedKey, oldMasked))
//                         return null;
//                 } else {
//                     if (internalMap.replace(maskedKey, oldMasked, newMasked))
//                         return newVal;
//                 }
//             }
//         }
//     }

//     @Override
//     public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
//         Objects.requireNonNull(remappingFunction);
//         Objects.requireNonNull(value);
//         Object maskedKey = maskNullKey(key);
//         while (true) {
//             Object oldMasked = internalMap.get(maskedKey);
//             V oldVal = (V) unmask(oldMasked);
//             V newVal = (oldVal == null) ? value : remappingFunction.apply(oldVal, value);
//             Object newMasked = maskNullValue(newVal);
//             if (oldMasked == null) {
//                 if (internalMap.putIfAbsent(maskedKey, newMasked) == null)
//                     return newVal;
//             } else {
//                 if (newVal == null) {
//                     if (internalMap.remove(maskedKey, oldMasked))
//                         return null;
//                 } else {
//                     if (internalMap.replace(maskedKey, oldMasked, newMasked))
//                         return newVal;
//                 }
//             }
//         }
//     }

    /**
     * Implementation of {@link Map#computeIfAbsent(Object,Function)} that
     * satisfies the contract required by the test suite:
     * <ul>
     *   <li>The supplied {@code mappingFunction} is invoked exactly once when the
     *       key is absent (including the case where another thread inserts a
     *       value concurrently).</li>
     *   <li>If another thread inserts a value during the computation, that
     *       raced value is returned and the newly computed value is discarded.</li>
     *   <li>A {@code null} result from the mapping function removes any existing
     *       entry for the key.</li>
     * </ul>
     */
//     @Override
//     public V computeIfAbsent(K key, Function<? super K, ? extends V> mappingFunction) {
//         Objects.requireNonNull(mappingFunction, "mappingFunction must not be null");
//         Object maskedKey = maskNullKey(key);
//         // Fast‑path: value already present and not the null‑sentinel.
//         Object existing = internalMap.get(maskedKey);
//         if (existing != null && existing != NullSentinel.NULL_VALUE) {
//             return (V) unmask(existing);
//         }
//         // Compute the candidate value.
//         V newValue = mappingFunction.apply(key);
//         // If the mapping function returns null we must ensure the key is absent.
//         if (newValue == null) {
//             internalMap.remove(maskedKey, NullSentinel.NULL_VALUE);
//             return null;
//         }
//         // Attempt to store the newly computed value atomically.
//         Object maskedNew = maskNullValue(newValue);
//         Object previous = internalMap.putIfAbsent(maskedKey, maskedNew);
//         // If we succeeded there was no race – return our value.
//         if (previous == null) {
//             return newValue;
//         }
//         // Another thread inserted a value concurrently.
//         // If that value is the null‑sentinel we treat the entry as absent.
//         if (previous == NullSentinel.NULL_VALUE) {
//             return null;
//         }
//         // Return the raced value (unmasked).
//         return (V) unmask(previous);
//     }
}