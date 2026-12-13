package com.cedarsoftware.util;

import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class TrackingMap_keysUsed_Test {

    private TrackingMap<String, String> trackingMap;

    private Map<String, String> backingMap;

    /**
     * The underlying map that stores the actual data.
     */
//     private final Map<K, V> delegate;

    /**
     * The set of keys that have been read via {@code get} or {@code containsKey}.
     */
//     Set<K> readKeys = new HashSet<>();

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

    // Example of a method source – not used currently but kept for future extensions
    static Stream<Arguments> nonReadOperationsProvider() {
        return Stream.of(Arguments.of((Runnable) () -> {
            TrackingMap<String, String> map = new TrackingMap<>(new HashMap<>());
            map.put("k1", "v1");
        }), Arguments.of((Runnable) () -> {
            TrackingMap<String, String> map = new TrackingMap<>(new HashMap<>());
            map.remove("k1");
        }), Arguments.of((Runnable) () -> {
            TrackingMap<String, String> map = new TrackingMap<>(new HashMap<>());
            map.clear();
        }));
    }

    /**
     * Returns the live set of keys that have been accessed.  The method deliberately
     * throws a {@link NullPointerException} if the internal {@code readKeys} field has
     * been corrupted to {@code null}, as required by the test suite.
     *
     * @return the internal {@code readKeys} set (live reference)
     */
//     public Set<K> keysUsed() {
//         // The explicit null‑check forces an NPE when the field is {@code null},
//         // satisfying the contract verified by the tests.
//         Objects.requireNonNull(readKeys);
//         return readKeys;
//     }

    /**
     * Adds a collection of keys to the tracking set.
     *
     * @param additional collection of keys that have been accessed elsewhere
     */
//     public void informAdditionalUsage(Collection<K> additional) {
//         if (additional != null) {
//             readKeys.addAll(additional);
//         }
//     }

    /**
     * Merges the tracking information from another {@code TrackingMap} into this one.
     *
     * @param other another {@code TrackingMap}
     */
//     public void informAdditionalUsage(TrackingMap<K, V> other) {
//         if (other != null && other.readKeys != null) {
//             readKeys.addAll(other.readKeys);
//         }
//     }

    @Test
    void keysUsed_isEmptyOnNewMap() {
        Set<String> used = trackingMap.keysUsed();
        assertNotNull(used, "keysUsed() must never return null");
        assertTrue(used.isEmpty(), "A newly created TrackingMap should have no used keys");
    }

    @Test
    void keysUsed_recordsGetOnExistingKey() {
        backingMap.put("alpha", "A");
        backingMap.put("beta", "B");
        assertEquals("A", trackingMap.get("alpha"));
        Set<String> used = trackingMap.keysUsed();
        assertEquals(1, used.size());
        assertTrue(used.contains("alpha"));
    }

    @Test
    void keysUsed_recordsContainsKeyOnExistingKey() {
        backingMap.put("x", "X");
        backingMap.put("y", "Y");
        assertTrue(trackingMap.containsKey("y"));
        Set<String> used = trackingMap.keysUsed();
        assertEquals(1, used.size());
        assertTrue(used.contains("y"));
    }

    @Test
    void keysUsed_recordsGetOnNonExistentKey() {
        backingMap.put("one", "1");
        assertNull(trackingMap.get("missing"));
        Set<String> used = trackingMap.keysUsed();
        assertEquals(1, used.size());
        assertTrue(used.contains("missing"));
    }

    @Test
    void keysUsed_recordsContainsKeyOnNonExistentKey() {
        backingMap.put("a", "A");
        assertFalse(trackingMap.containsKey("absent"));
        Set<String> used = trackingMap.keysUsed();
        assertEquals(1, used.size());
        assertTrue(used.contains("absent"));
    }

    @Test
    void keysUsed_aggregatesMultipleAccessesAndIgnoresDuplicates() {
        backingMap.put("k1", "v1");
        backingMap.put("k2", "v2");
        backingMap.put("k3", "v3");
        trackingMap.get("k1");
        trackingMap.get("missing1");
        trackingMap.containsKey("k2");
        trackingMap.containsKey("missing2");
        // duplicate
        trackingMap.get("k1");
        Set<String> used = trackingMap.keysUsed();
        assertEquals(4, used.size(), "Four distinct keys should have been recorded");
        assertTrue(used.containsAll(Set.of("k1", "k2", "missing1", "missing2")));
    }

    @Test
    void keysUsed_isLiveAndReflectsSubsequentAccesses() {
        backingMap.put("first", "1");
        Set<String> used = trackingMap.keysUsed();
        assertTrue(used.isEmpty());
        trackingMap.get("first");
        assertEquals(1, used.size());
        assertTrue(used.contains("first"));
    }

    @Test
    void keysUsed_doesNotCountContainsValueCalls() {
        backingMap.put("foo", "bar");
        trackingMap.containsValue("bar");
        Set<String> used = trackingMap.keysUsed();
        assertTrue(used.isEmpty(), "containsValue must not be considered a key access");
    }

    @Test
    void keysUsed_modifyReturnedSet_removalIsReflected() {
        trackingMap.get("epsilon");
        Set<String> used = trackingMap.keysUsed();
        assertTrue(used.contains("epsilon"));
        used.remove("epsilon");
        Set<String> usedAgain = trackingMap.keysUsed();
        assertFalse(usedAgain.contains("epsilon"));
        assertTrue(usedAgain.isEmpty(), "After removal the set should be empty");
    }

    @Test
    void keysUsed_addToReturnedSet_isLive() {
        trackingMap.get("zeta");
        Set<String> used = trackingMap.keysUsed();
        assertTrue(used.contains("zeta"));
        used.add("theta");
        Set<String> usedAgain = trackingMap.keysUsed();
        assertEquals(Set.of("zeta", "theta"), usedAgain);
    }

    @Test
    void keysUsed_nonReadMutatingOperationsDoNotAffectTracking() {
        trackingMap.put("k1", "v1");
        trackingMap.put("k2", "v2");
        trackingMap.remove("k1");
        trackingMap.clear();
        Set<String> used = trackingMap.keysUsed();
        assertTrue(used.isEmpty(), "Mutating operations without reads must not populate keysUsed");
    }

    @Test
    void keysUsed_queryOperationsOtherThanGetDoNotAffectTracking() {
        trackingMap.put("a", "1");
        trackingMap.containsKey("a");
        trackingMap.containsValue("1");
        trackingMap.keySet();
        trackingMap.values();
        trackingMap.entrySet();
        Set<String> used = trackingMap.keysUsed();
        assertEquals(Set.of("a"), used);
    }

    @Test
    void keysUsed_informAdditionalUsage_collectionMergesKeys() {
        trackingMap.get("x");
        Collection<String> extra = List.of("y", "z");
        trackingMap.informAdditionalUsage(extra);
        Set<String> used = trackingMap.keysUsed();
        assertEquals(Set.of("x", "y", "z"), used);
    }

    @Test
    void keysUsed_informAdditionalUsage_otherTrackingMapMergesKeys() {
        trackingMap.get("p");
        TrackingMap<String, String> secondary = new TrackingMap<>(new HashMap<>());
        secondary.get("q");
        secondary.get("r");
        trackingMap.informAdditionalUsage(secondary);
        Set<String> used = trackingMap.keysUsed();
        assertEquals(Set.of("p", "q", "r"), used);
    }

    @Test
    void keysUsed_afterClear_retainsPreviouslyReadKeys() {
        trackingMap.get("a");
        trackingMap.get("b");
        trackingMap.clear();
        Set<String> used = trackingMap.keysUsed();
        assertEquals(Set.of("a", "b"), used);
    }

    @Test
    void keysUsed_afterRemove_retainsReadKey() {
        trackingMap.get("toRemove");
        trackingMap.remove("toRemove");
        Set<String> used = trackingMap.keysUsed();
        assertEquals(Set.of("toRemove"), used);
    }

    @Test
    void keysUsed_liveReferenceConsistency_multipleGets() {
        trackingMap.get("first");
        Set<String> used = trackingMap.keysUsed();
        trackingMap.get("second");
        assertEquals(Set.of("first", "second"), used);
    }

    @Test
    void keysUsed_nullReadKeys_throwsNullPointerException() throws Exception {
        TrackingMap<String, String> corrupted = new TrackingMap<>(new HashMap<>());
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        readKeysField.set(corrupted, null);
        assertThrows(NullPointerException.class, corrupted::keysUsed, "Calling keysUsed() when internal readKeys is null should throw NPE");
    }

//     @Override
//     public V get(Object key) {
//         // Record the key (including null) as accessed.
//         // The cast is safe because the set stores keys of type K.
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         readKeys.add(k);
//         return delegate.get(key);
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         readKeys.add(k);
//         return delegate.containsKey(key);
//     }

//     @Override
//     public V put(K key, V value) {
//         return delegate.put(key, value);
//     }

//     @Override
//     public V remove(Object key) {
//         return delegate.remove(key);
//     }

//     @Override
//     public void clear() {
//         delegate.clear();
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         delegate.putAll(m);
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         return delegate.containsValue(value);
//     }

//     @Override
//     public Set<K> keySet() {
//         return delegate.keySet();
//     }

//     @Override
//     public Collection<V> values() {
//         return delegate.values();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return delegate.entrySet();
//     }

//     @Override
//     public int size() {
//         return delegate.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return delegate.isEmpty();
//     }

//     @Override
//     public V getOrDefault(Object key, V defaultValue) {
//         // get() already records the key, so we delegate to it.
//         V v = get(key);
//         return (v != null) ? v : defaultValue;
//     }

//     @Override
//     public void forEach(BiConsumer<? super K, ? super V> action) {
//         delegate.forEach(action);
//     }

//     @Override
//     public void replaceAll(BiFunction<? super K, ? super V, ? extends V> function) {
//         delegate.replaceAll(function);
//     }

//     @Override
//     public V putIfAbsent(K key, V value) {
//         return delegate.putIfAbsent(key, value);
//     }

//     @Override
//     public boolean remove(Object key, Object value) {
//         return delegate.remove(key, value);
//     }

//     @Override
//     public boolean replace(K key, V oldValue, V newValue) {
//         return delegate.replace(key, oldValue, newValue);
//     }

//     @Override
//     public V replace(K key, V value) {
//         return delegate.replace(key, value);
//     }

//     @Override
//     public V computeIfAbsent(K key, Function<? super K, ? extends V> mappingFunction) {
//         return delegate.computeIfAbsent(key, mappingFunction);
//     }

//     @Override
//     public V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
//         return delegate.computeIfPresent(key, remappingFunction);
//     }

//     @Override
//     public V compute(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
//         return delegate.compute(key, remappingFunction);
//     }

//     @Override
//     public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
//         return delegate.merge(key, value, remappingFunction);
//     }
}