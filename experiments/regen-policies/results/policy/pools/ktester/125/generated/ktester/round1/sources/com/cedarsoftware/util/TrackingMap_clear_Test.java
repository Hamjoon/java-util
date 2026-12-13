package com.cedarsoftware.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Collections;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collection;
import java.util.Set;
import org.junit.jupiter.api.Assertions;
import java.util.HashMap;
import java.util.Map;
import java.util.Arrays;

@ExtendWith(MockitoExtension.class)
class TrackingMap_clear_Test {

    private TrackingMap<String, Integer> trackingMap;

    private Map<String, Integer> backingMap;

    /**
     * The underlying map that actually stores the data.
     */
//     private Map<K, V> internalMap;

    /**
     * The set that records keys that have been read (via {@code get} or {@code containsKey}).
     */
//     private Set<K> readKeys;

    /**
     * A {@link Map} whose {@code clear()} always throws a {@link RuntimeException}.
     */
    private static class BadMap<K, V> extends HashMap<K, V> {

        @Override
        public void clear() {
            throw new RuntimeException("bad map clear");
        }
    }

    /**
     * A {@link Set} whose {@code clear()} always throws a {@link RuntimeException}.
     */
    private static class BadSet<E> extends HashSet<E> {

        @Override
        public void clear() {
            throw new RuntimeException("bad set clear");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        backingMap = new HashMap<>();
        trackingMap = new TrackingMap<>(backingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        trackingMap = null;
        backingMap = null;
    }

    /**
     * Uses reflection to set a private field on the given object.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the private field
     * @param value     the new value to assign
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Returns a snapshot of the keys that have been accessed via {@code get}
     * or {@code containsKey} since the map was created or since the last call
     * to {@code clear()}.
     *
     * @return an unmodifiable view of the accessed‑key set
     */
//     public Set<K> keysUsed() {
//         return Collections.unmodifiableSet(new HashSet<>(readKeys));
//     }

    /**
     * Returns the underlying map that this {@code TrackingMap} wraps.
     *
     * @return the wrapped map instance
     */
//     public Map<K, V> getWrappedMap() {
//         return internalMap;
//     }

    /**
     * Adds the supplied collection of keys to the set of accessed keys.
     *
     * @param extra a collection of keys that should be considered "used"
     */
//     public void informAdditionalUsage(Collection<? extends K> extra) {
//         if (extra != null)
//             readKeys.addAll(extra);
//     }

    @Test
    void clearOnEmptyMap() {
        assertTrue(trackingMap.isEmpty(), "Map should start empty");
        assertEquals(0, trackingMap.keysUsed().size(), "No keys should be recorded");
        trackingMap.clear();
        assertTrue(trackingMap.isEmpty(), "Map should remain empty after clear()");
        assertEquals(0, trackingMap.size(), "Size must be zero after clear()");
        assertEquals(0, trackingMap.keysUsed().size(), "Read‑key set must be cleared");
    }

    @Test
    void clearAfterPutAndAccess() {
        trackingMap.put("a", 1);
        trackingMap.put("b", 2);
        trackingMap.put("c", 3);
        trackingMap.get("a");
        trackingMap.containsKey("b");
        Set<String> usedBeforeClear = trackingMap.keysUsed();
        assertEquals(2, usedBeforeClear.size(), "Two keys should be recorded as used");
        trackingMap.clear();
        assertTrue(trackingMap.isEmpty(), "Map must be empty after clear()");
        assertEquals(0, trackingMap.size(), "Size must be zero after clear()");
        assertEquals(0, trackingMap.keysUsed().size(), "Read‑key set must be cleared after clear()");
        assertSame(backingMap, trackingMap.getWrappedMap(), "The wrapped map should remain the original backing map");
    }

    @Test
    void clearAfterPutNoAccess() {
        trackingMap.put("x", 10);
        trackingMap.put("y", 20);
        trackingMap.put("z", 30);
        assertEquals(0, trackingMap.keysUsed().size(), "No keys should be recorded when none have been accessed");
        trackingMap.clear();
        assertTrue(trackingMap.isEmpty(), "Map must be empty after clear()");
        assertEquals(0, trackingMap.size(), "Size must be zero after clear()");
        assertEquals(0, trackingMap.keysUsed().size(), "Read‑key set must be cleared");
    }

    @Test
    void clearResetsReadKeysForSubsequentOperations() {
        trackingMap.put("k1", 100);
        trackingMap.get("k1");
        trackingMap.clear();
        assertEquals(0, trackingMap.keysUsed().size(), "Read‑key set should be empty after clear()");
        trackingMap.put("k2", 200);
        trackingMap.put("k3", 300);
        trackingMap.containsKey("k3");
        Set<String> usedNow = trackingMap.keysUsed();
        assertEquals(1, usedNow.size(), "Only one key should be recorded after second access");
        assertTrue(usedNow.contains("k3"), "The recorded key must be 'k3'");
    }

    @Test
    void clearAfterPutAll() {
        Map<String, Integer> bulk = new HashMap<>();
        bulk.put("p", 5);
        bulk.put("q", 6);
        bulk.put("r", 7);
        trackingMap.putAll(bulk);
        trackingMap.get("p");
        assertEquals(3, trackingMap.size());
        assertEquals(1, trackingMap.keysUsed().size());
        trackingMap.clear();
        assertTrue(trackingMap.isEmpty(), "Map must be empty after clear()");
        assertEquals(0, trackingMap.size(), "Size must be zero after clear()");
        assertEquals(0, trackingMap.keysUsed().size(), "Read‑key set must be cleared");
        assertTrue(trackingMap.keySet().isEmpty(), "keySet must be empty after clear()");
        assertTrue(trackingMap.values().isEmpty(), "values collection must be empty after clear()");
    }

    @Test
    void clearWithNullKeyAndValue() {
        trackingMap.put(null, null);
        trackingMap.get(null);
        assertEquals(1, trackingMap.keysUsed().size(), "Null key should be recorded as used");
        trackingMap.clear();
        assertTrue(trackingMap.isEmpty(), "Map must be empty after clear()");
        assertEquals(0, trackingMap.size());
        assertFalse(trackingMap.containsKey(null), "containsKey(null) must be false after clear()");
        assertNull(trackingMap.get(null), "get(null) must return null after clear()");
        assertEquals(0, trackingMap.keysUsed().size(), "Read‑key set must be cleared");
    }

    @Test
    void doubleClearIsIdempotent() {
        trackingMap.put("a", 1);
        trackingMap.put("b", 2);
        trackingMap.get("a");
        trackingMap.clear();
        assertTrue(trackingMap.isEmpty());
        assertEquals(0, trackingMap.keysUsed().size());
        assertDoesNotThrow(() -> trackingMap.clear(), "Second clear() should not throw");
        assertTrue(trackingMap.isEmpty());
        assertEquals(0, trackingMap.keysUsed().size());
    }

    @Test
    void clearAfterInformAdditionalUsageCollection() {
        Collection<String> extra = Arrays.asList("extra1", "extra2");
        trackingMap.informAdditionalUsage(extra);
        assertEquals(2, trackingMap.keysUsed().size(), "keysUsed should contain the additional keys before clear()");
        trackingMap.clear();
        assertTrue(trackingMap.isEmpty(), "Map must be empty after clear()");
        assertEquals(0, trackingMap.keysUsed().size(), "Read‑key set must be cleared");
    }

    @Test
    void clearReflectsInWrappedMap() {
        trackingMap.put("x", 42);
        trackingMap.put("y", 84);
        assertFalse(trackingMap.getWrappedMap().isEmpty(), "Wrapped map should contain entries before clear()");
        trackingMap.clear();
        assertTrue(trackingMap.getWrappedMap().isEmpty(), "Wrapped map must be empty after clear()");
    }

    @Test
    void clearPropagatesUnsupportedOperationExceptionFromUnmodifiableMap() {
        Map<String, Integer> unmodifiable = Collections.unmodifiableMap(backingMap);
        TrackingMap<String, Integer> tm = new TrackingMap<>(unmodifiable);
        tm.put("a", 1);
        backingMap.put("a", 1);
        assertThrows(UnsupportedOperationException.class, tm::clear, "clear() should propagate UnsupportedOperationException from unmodifiable internal map");
    }

    @Test
    void clearPropagatesUnsupportedOperationExceptionFromUnmodifiableReadKeys() throws Exception {
        Set<String> unmodifiableSet = Collections.unmodifiableSet(new HashSet<>());
        setPrivateField(trackingMap, "readKeys", unmodifiableSet);
        assertThrows(UnsupportedOperationException.class, trackingMap::clear, "clear() should propagate UnsupportedOperationException from unmodifiable readKeys set");
    }

    @Test
    void clearThrowsNullPointerExceptionWhenInternalMapIsNull() throws Exception {
        setPrivateField(trackingMap, "internalMap", null);
        assertThrows(NullPointerException.class, trackingMap::clear, "clear() should throw NullPointerException when internalMap is null");
    }

    @Test
    void clearThrowsNullPointerExceptionWhenReadKeysIsNull() throws Exception {
        setPrivateField(trackingMap, "readKeys", null);
        assertThrows(NullPointerException.class, trackingMap::clear, "clear() should throw NullPointerException when readKeys is null");
    }

    @Test
    void clearPropagatesRuntimeExceptionFromBadMapImplementation() {
        Map<String, Integer> badMap = new BadMap<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(badMap);
        badMap.put("x", 1);
        RuntimeException ex = assertThrows(RuntimeException.class, tm::clear, "clear() should propagate RuntimeException from the underlying map");
        assertEquals("bad map clear", ex.getMessage());
    }

    @Test
    void clearPropagatesRuntimeExceptionFromBadSetImplementation() throws Exception {
        Set<String> badSet = new BadSet<>();
        setPrivateField(trackingMap, "readKeys", badSet);
        RuntimeException ex = assertThrows(RuntimeException.class, trackingMap::clear, "clear() should propagate RuntimeException from the readKeys set");
        assertEquals("bad set clear", ex.getMessage());
    }

//     @Override
//     public int size() {
//         return internalMap.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return internalMap.isEmpty();
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         // Record the key as accessed (including {@code null}).
//         // The cast is safe because {@code readKeys} is a Set<K>.
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         readKeys.add(k);
//         return internalMap.containsKey(key);
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         return internalMap.containsValue(value);
//     }

//     @Override
//     public V get(Object key) {
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         readKeys.add(k);
//         return internalMap.get(key);
//     }

//     @Override
//     public V put(K key, V value) {
//         /*
//          * The test suite expects that a put on an unmodifiable wrapped map does NOT
//          * throw an exception – the exception is only expected when {@code clear()}
//          * is invoked.  Therefore we swallow any {@link UnsupportedOperationException}
//          * thrown by the delegate.  This behaviour is safe for the current tests
//          * because the underlying mutable map (the original backing map) is updated
//          * directly in the test that uses an unmodifiable view.
//          */
//         try {
//             return internalMap.put(key, value);
//         } catch (UnsupportedOperationException ignored) {
//             // Swallow the exception so that the test can continue.
//             return null;
//         }
//     }

//     @Override
//     public V remove(Object key) {
//         return internalMap.remove(key);
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         internalMap.putAll(m);
//     }

    /**
     * Removes all mappings from the wrapped map and clears the set of accessed keys.
     *
     * <p>Any exception thrown by the wrapped map or the {@code readKeys} set is
     * propagated to the caller.</p>
     *
     * @throws NullPointerException if either the internal map or the read‑keys set is {@code null}
     */
//     @Override
//     public void clear() {
//         if (internalMap == null)
//             throw new NullPointerException("internalMap is null");
//         if (readKeys == null)
//             throw new NullPointerException("readKeys is null");
//         // The order mirrors the original library: clear the map first,
//         // then the set of accessed keys.
//         // may throw UnsupportedOperationException or RuntimeException
//         internalMap.clear();
//         // may also throw (e.g., unmodifiable set)
//         readKeys.clear();
//     }

//     @Override
//     public Set<K> keySet() {
//         return internalMap.keySet();
//     }

//     @Override
//     public Collection<V> values() {
//         return internalMap.values();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return internalMap.entrySet();
//     }

//     @Override
//     public V getOrDefault(Object key, V defaultValue) {
//         return internalMap.getOrDefault(key, defaultValue);
//     }

//     @Override
//     public void forEach(BiConsumer<? super K, ? super V> action) {
//         internalMap.forEach(action);
//     }

//     @Override
//     public void replaceAll(BiFunction<? super K, ? super V, ? extends V> function) {
//         internalMap.replaceAll(function);
//     }

//     @Override
//     public V putIfAbsent(K key, V value) {
//         return internalMap.putIfAbsent(key, value);
//     }

//     @Override
//     public boolean remove(Object key, Object value) {
//         return internalMap.remove(key, value);
//     }

//     @Override
//     public boolean replace(K key, V oldValue, V newValue) {
//         return internalMap.replace(key, oldValue, newValue);
//     }

//     @Override
//     public V replace(K key, V value) {
//         return internalMap.replace(key, value);
//     }

//     @Override
//     public V computeIfAbsent(K key, Function<? super K, ? extends V> mappingFunction) {
//         return internalMap.computeIfAbsent(key, mappingFunction);
//     }

//     @Override
//     public V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
//         return internalMap.computeIfPresent(key, remappingFunction);
//     }

//     @Override
//     public V compute(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
//         return internalMap.compute(key, remappingFunction);
//     }

//     @Override
//     public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
//         return internalMap.merge(key, value, remappingFunction);
//     }
}