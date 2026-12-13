package com.cedarsoftware.util;

import java.util.Map;
import java.util.NavigableMap;
import java.util.function.Supplier;
import java.util.Collection;
import java.util.NavigableSet;
import java.util.Set;
import java.util.SortedMap;
import java.util.SortedSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_pollLastEntry_Test {

    private NavigableMap<String, Integer> backingMap;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

//     private final NavigableMap<K, V> navMap;

    @BeforeEach
    void setupBeforeEach() {
        sealed = false;
        sealedSupplier = () -> sealed;
        // The library’s default mutable backing map implementation.
        backingMap = new ConcurrentNavigableMapNullSafe<>();
        backingMap.put("a", 1);
        backingMap.put("b", 2);
        backingMap.put("c", 3);
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
    }

    @AfterEach
    void teardownAfterEach() {
        backingMap = null;
        sealableMap = null;
    }

    /* -----------------------------------------------------------
     *  Helper – throws when the map is sealed
     * ----------------------------------------------------------- */
    private void throwIfSealed() {
        if (sealedSupplier != null && Boolean.TRUE.equals(sealedSupplier.get())) {
            throw new IllegalStateException("Map is sealed");
        }
    }

    @Test
    void pollLastEntry_Unsealed_ReturnsAndRemovesLastEntry() {
        assertFalse(sealedSupplier.get(), "Map should start unsealed.");
        assertEquals(3, sealableMap.size());
        Map.Entry<String, Integer> last = sealableMap.pollLastEntry();
        assertNotNull(last, "pollLastEntry should return the last entry when map is non‑empty");
        assertEquals("c", last.getKey());
        assertEquals(Integer.valueOf(3), last.getValue());
        assertEquals(2, sealableMap.size());
        assertFalse(sealableMap.containsKey("c"));
        assertNull(sealableMap.get("c"));
    }

    @Test
    void pollLastEntry_UnsealedOnEmptyMap_ReturnsNull() {
        sealableMap.clear();
        assertTrue(sealableMap.isEmpty(), "Map should be empty after clear");
        Map.Entry<String, Integer> result = sealableMap.pollLastEntry();
        assertNull(result, "pollLastEntry should return null when the map is empty");
    }

    @Test
    void pollLastEntry_Sealed_ThrowsUnsupportedOperationException() {
        sealed = true;
        assertTrue(sealedSupplier.get(), "Map should be sealed");
        assertThrows(UnsupportedOperationException.class, () -> sealableMap.pollLastEntry(), "pollLastEntry must throw when the map is sealed");
    }

    @Test
    void pollLastEntry_UnsealedMultipleCalls_UpdatesLastEntryEachTime() {
        Map.Entry<String, Integer> first = sealableMap.pollLastEntry();
        assertEquals("c", first.getKey());
        Map.Entry<String, Integer> second = sealableMap.pollLastEntry();
        assertEquals("b", second.getKey());
        Map.Entry<String, Integer> third = sealableMap.pollLastEntry();
        assertEquals("a", third.getKey());
        assertTrue(sealableMap.isEmpty());
    }

    /**
     * When the map is sealed, pollLastEntry() must throw an IllegalStateException
     * (as defined by throwIfSealed()) and must not delegate to the underlying map.
     */
    @Test
    void pollLastEntry_Sealed_ThrowsIllegalStateException() {
        sealed = true;
        assertTrue(sealedSupplier.get(), "Map should be sealed");
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> sealableMap.pollLastEntry(), "pollLastEntry must throw when the map is sealed");
        assertEquals("Map is sealed", ex.getMessage());
    }

    /**
     * When the underlying NavigableMap is unmodifiable and throws
     * UnsupportedOperationException, the exception should propagate.
     */
//     @Test
//     void pollLastEntry_UnderlyingMapUnsupportedOperation_PropagatesException(@Mock NavigableMap<String, Integer> mockMap) {
//         when(mockMap.pollLastEntry()).thenThrow(new UnsupportedOperationException("Operation not supported on the underlying map"));
//         sealed = false;
//         SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(mockMap, sealedSupplier);
//         UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, map::pollLastEntry, "pollLastEntry should propagate UnsupportedOperationException from the delegate");
//         assertEquals("Operation not supported on the underlying map", ex.getMessage());
//         verify(mockMap, times(1)).pollLastEntry();
//     }

    /* -----------------------------------------------------------
     *  Mutating operations – all delegate to throwIfSealed()
     * ----------------------------------------------------------- */
//     @Override
//     public Map.Entry<K, V> pollFirstEntry() {
//         throwIfSealed();
//         return navMap.pollFirstEntry();
//     }

//     @Override
//     public Map.Entry<K, V> pollLastEntry() {
//         throwIfSealed();
//         return navMap.pollLastEntry();
//     }

//     @Override
//     public V put(K key, V value) {
//         throwIfSealed();
//         return navMap.put(key, value);
//     }

//     @Override
//     public V remove(Object key) {
//         throwIfSealed();
//         return navMap.remove(key);
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         throwIfSealed();
//         navMap.putAll(m);
//     }

//     @Override
//     public void clear() {
//         throwIfSealed();
//         navMap.clear();
//     }

    // -----------------------------------------------------------
//     @Override
//     public Comparator<? super K> comparator() {
//         return navMap.comparator();
//     }

//     @Override
//     public K firstKey() {
//         return navMap.firstKey();
//     }

//     @Override
//     public K lastKey() {
//         return navMap.lastKey();
//     }

//     @Override
//     public Set<K> keySet() {
//         return navMap.keySet();
//     }

//     @Override
//     public Collection<V> values() {
//         return navMap.values();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return navMap.entrySet();
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         return navMap.containsKey(key);
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         return navMap.containsValue(value);
//     }

//     @Override
//     public V get(Object key) {
//         return navMap.get(key);
//     }

//     @Override
//     public int size() {
//         return navMap.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return navMap.isEmpty();
//     }

//     @Override
//     public K lowerKey(K key) {
//         return navMap.lowerKey(key);
//     }

//     @Override
//     public K floorKey(K key) {
//         return navMap.floorKey(key);
//     }

//     @Override
//     public K ceilingKey(K key) {
//         return navMap.ceilingKey(key);
//     }

//     @Override
//     public K higherKey(K key) {
//         return navMap.higherKey(key);
//     }

//     @Override
//     public Entry<K, V> lowerEntry(K key) {
//         return navMap.lowerEntry(key);
//     }

//     @Override
//     public Entry<K, V> floorEntry(K key) {
//         return navMap.floorEntry(key);
//     }

//     @Override
//     public Entry<K, V> ceilingEntry(K key) {
//         return navMap.ceilingEntry(key);
//     }

//     @Override
//     public Entry<K, V> higherEntry(K key) {
//         return navMap.higherEntry(key);
//     }

//     @Override
//     public Entry<K, V> firstEntry() {
//         return navMap.firstEntry();
//     }

//     @Override
//     public Entry<K, V> lastEntry() {
//         return navMap.lastEntry();
//     }

//     @Override
//     public NavigableMap<K, V> descendingMap() {
//         return navMap.descendingMap();
//     }

//     @Override
//     public NavigableSet<K> navigableKeySet() {
//         return navMap.navigableKeySet();
//     }

//     @Override
//     public NavigableSet<K> descendingKeySet() {
//         return navMap.descendingKeySet();
//     }

//     @Override
//     public NavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//         return navMap.subMap(fromKey, fromInclusive, toKey, toInclusive);
//     }

//     @Override
//     public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//         return navMap.headMap(toKey, inclusive);
//     }

//     @Override
//     public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//         return navMap.tailMap(fromKey, inclusive);
//     }

//     @Override
//     public SortedMap<K, V> subMap(K fromKey, K toKey) {
//         return navMap.subMap(fromKey, toKey);
//     }

//     @Override
//     public SortedMap<K, V> headMap(K toKey) {
//         return navMap.headMap(toKey);
//     }

//     @Override
//     public SortedMap<K, V> tailMap(K fromKey) {
//         return navMap.tailMap(fromKey);
//     }

//     @Override
//     public SortedSet<K> keySet() {
//         return navMap.keySet();
//     }

    // -----------------------------------------------------------
    @Override
    public boolean equals(Object o) {
        return navMap.equals(o);
    }

    @Override
    public int hashCode() {
        return navMap.hashCode();
    }

    @Override
    public String toString() {
        return navMap.toString();
    }
}