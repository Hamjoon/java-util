package com.cedarsoftware.util;

// @ExtendWith(MockitoExtension.class)
// class TrackingMap_keysUsed_Test implements Map<K, V> {

    /**
     *  The TrackingMap instance used in each test.
     * import java.util.Collection;
     * import static com.cedarsoftware.util.convert.MapConversions.V;
     * import org.junit.jupiter.api.BeforeEach;
     * import java.util.Iterator;
     * import org.junit.jupiter.api.Test;
     * import java.util.HashSet;
     * import java.util.Arrays;
     * import java.util.Set;
     * import org.junit.jupiter.api.*;
     * import java.util.Map;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import java.util.HashMap;
     * import java.util.AbstractSet;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import org.junit.jupiter.api.AfterEach;
     */
    private TrackingMap<String, String> trackingMap;

    /**
     * A simple backing map – using HashMap keeps the test self‑contained.
     */
//     private Map<String, String> backingMap;

    /**
     * The underlying map that actually stores the data.
     */
//     private final Map<K, V> backing;

    /**
     * Set of keys that have been accessed via {@code get} or {@code containsKey}.
     */
//     private final Set<K> readKeys = new HashSet<>();

    /* ---------------------------------------------------------------------- */
//     private static class ReadOnlyAddSet<E> extends AbstractSet<E> {

//         private final Set<E> delegate;

//         ReadOnlyAddSet(Set<E> delegate) {
            this.delegate = delegate;
        }

//         @Override
//         public Iterator<E> iterator() {
//             return delegate.iterator();
//         }

//         @Override
//         public int size() {
//             return delegate.size();
//         }

//         @Override
//         public boolean contains(Object o) {
//             return delegate.contains(o);
//         }

//         @Override
//         public boolean remove(Object o) {
//             return delegate.remove(o);
//         }

//         @Override
//         public void clear() {
//             delegate.clear();
//         }

//         @Override
//         public boolean add(E e) {
//             throw new UnsupportedOperationException("add() not supported on keysUsed() view");
//         }

//         @Override
//         public boolean addAll(Collection<? extends E> c) {
//             throw new UnsupportedOperationException("addAll() not supported on keysUsed() view");
//         }
    }

//     @BeforeEach
    void setupBeforeEach() {
//         backingMap = new HashMap<>();
        trackingMap = new TrackingMap<>(backingMap);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear references – helps the garbage collector and isolates tests.
        trackingMap = null;
        backingMap = null;
    }

    /**
     * Returns a live view of the keys that have been accessed. The view allows
     * removal operations (including {@code clear}) but does **not** allow addition
     * of new keys – any {@code add} or {@code addAll} call will throw
     * {@link UnsupportedOperationException}.
     *
     * @return a Set view of accessed keys
     */
//     public Set<K> keysUsed() {
//         return new ReadOnlyAddSet<>(readKeys);
//     }

    /**
     * Adds all keys from the supplied collection to the tracking set.
     *
     * @param additional collection of keys to be marked as accessed
     */
//     public void informAdditionalUsage(Collection<K> additional) {
//         if (additional != null) {
//             readKeys.addAll(additional);
//         }
//     }

    /**
     * Merges the accessed‑key set from another {@code TrackingMap} into this one.
     *
     * @param other another TrackingMap whose accessed keys should be added
     */
//     public void informAdditionalUsage(TrackingMap<K, V> other) {
//         if (other != null) {
//             readKeys.addAll(other.readKeys);
//         }
//     }

    /**
     * keysUsed() should be empty for a freshly created TrackingMap.
     */
//     @Test
//     void keysUsedInitiallyEmpty() {
//         Set<String> used = trackingMap.keysUsed();
//         assertNotNull(used, "keysUsed() must never return null");
//         assertTrue(used.isEmpty(), "A new TrackingMap should have no used keys");
//     }

    /**
     * Accessing an existing key via get() records that key.
     */
//     @Test
//     void keysUsedAfterGetExistingKey() {
//         backingMap.put("alpha", "A");
//         backingMap.put("beta", "B");
//         // Access one key
//         assertEquals("A", trackingMap.get("alpha"));
//         Set<String> used = trackingMap.keysUsed();
//         assertEquals(1, used.size(), "Only the accessed key should be recorded");
//         assertTrue(used.contains("alpha"), "The accessed key must be present in keysUsed()");
//     }

    /**
     * Accessing an existing key via containsKey() records that key.
     */
//     @Test
//     void keysUsedAfterContainsKeyExisting() {
//         backingMap.put("x", "X");
//         backingMap.put("y", "Y");
//         assertTrue(trackingMap.containsKey("y"));
//         Set<String> used = trackingMap.keysUsed();
//         assertEquals(1, used.size());
//         assertTrue(used.contains("y"));
//     }

    /**
     * Accessing a non‑existent key via get() still records the key.
     */
//     @Test
//     void keysUsedAfterGetNonExistentKey() {
//         backingMap.put("one", "1");
//         // This key does not exist in the map
//         assertNull(trackingMap.get("missing"));
//         Set<String> used = trackingMap.keysUsed();
//         assertEquals(1, used.size(), "Non‑existent key should still be tracked");
//         assertTrue(used.contains("missing"));
//     }

    /**
     * Accessing a non‑existent key via containsKey() still records the key.
     */
//     @Test
//     void keysUsedAfterContainsKeyNonExistent() {
//         backingMap.put("a", "A");
//         assertFalse(trackingMap.containsKey("z"));
//         Set<String> used = trackingMap.keysUsed();
//         assertEquals(1, used.size());
//         assertTrue(used.contains("z"));
//     }

    /**
     * Repeated accesses of the same key must not create duplicate entries.
     */
//     @Test
//     void keysUsedDeduplicatesMultipleAccesses() {
//         backingMap.put("dup", "value");
//         // Access the same key three times
//         trackingMap.get("dup");
//         trackingMap.get("dup");
//         trackingMap.containsKey("dup");
//         Set<String> used = trackingMap.keysUsed();
//         assertEquals(1, used.size(), "Duplicate accesses should not increase set size");
//         assertTrue(used.contains("dup"));
//     }

    /**
     * Accessing a key whose value is null still counts as an access.
     */
//     @Test
//     void keysUsedCountsNullValueAccess() {
//         backingMap.put("nullKey", null);
//         assertNull(trackingMap.get("nullKey"));
//         Set<String> used = trackingMap.keysUsed();
//         assertEquals(1, used.size());
//         assertTrue(used.contains("nullKey"));
//     }

    /**
     * The set returned by keysUsed() is live – modifications affect the internal tracking set.
     */
//     @Test
//     void keysUsedReturnedSetIsLive() {
//         backingMap.put("live", "value");
//         trackingMap.get("live");
//         Set<String> used = trackingMap.keysUsed();
//         assertTrue(used.contains("live"));
//         // Remove the entry from the returned set
//         used.clear();
//         // The internal tracking set should now be empty as well
//         assertTrue(trackingMap.keysUsed().isEmpty(), "Clearing the returned set should clear the internal tracking set");
//     }

    /**
     * Multiple distinct reads (including a missing key) accumulate correctly.
     */
//     @Test
//     void keysUsedMultipleDistinctReads() {
//         // put x=10, y=20
//         backingMap.put("x", "10");
//         backingMap.put("y", "20");
//         // read x via get, y via containsKey, z via get (missing)
//         assertEquals("10", trackingMap.get("x"));
//         assertTrue(trackingMap.containsKey("y"));
//         // missing key
//         assertNull(trackingMap.get("z"));
//         Set<String> used = trackingMap.keysUsed();
//         Set<String> expected = new HashSet<>(Arrays.asList("x", "y", "z"));
//         assertEquals(expected, used, "The read‑keys set must contain x, y and z (order irrelevant)");
//     }

    /**
     * Removing an element from the set returned by keysUsed() affects the internal state.
     */
//     @Test
//     void keysUsedSetReflectsSubsequentModification() {
//         backingMap.put("k1", "100");
//         trackingMap.get("k1");
//         // Remove via the returned set
//         Set<String> used = trackingMap.keysUsed();
//         used.remove("k1");
//         assertTrue(trackingMap.keysUsed().isEmpty(), "After removal from the returned set, the internal tracking set must be empty");
//     }

    /**
     * If the implementation returns a defensive copy, attempts to modify it must fail.
     */
//     @Test
//     void keysUsedReturnedSetIsDefensiveCopy() {
//         backingMap.put("immutable", "999");
//         trackingMap.get("immutable");
//         Set<String> used = trackingMap.keysUsed();
//         // The contract states that the set may be immutable; we assert that mutating it throws.
//         assertThrows(UnsupportedOperationException.class, () -> used.add("another"), "Modifying the returned set should throw UnsupportedOperationException");
//     }

    /**
     * Putting entries without any read operation leaves the read‑keys set empty.
     */
//     @Test
//     void keysUsedAfterOnlyPuts() {
//         backingMap.put("a", "1");
//         backingMap.put("b", "2");
//         // No read operations
//         Set<String> used = trackingMap.keysUsed();
//         assertTrue(used.isEmpty(), "Read‑keys set must be empty when only puts are performed");
//     }

    /**
     * Reading a null key (allowed by HashMap) records a null entry in the read‑keys set.
     */
//     @Test
//     void keysUsedNullKeyRead() {
//         // HashMap permits a single null key
//         backingMap.put(null, "42");
//         assertEquals("42", trackingMap.get(null));
//         Set<String> used = trackingMap.keysUsed();
//         assertEquals(1, used.size(), "Read‑keys set should contain exactly one element");
//         assertTrue(used.contains(null), "The null key must be present in the read‑keys set");
//     }

    /**
     * containsValue does NOT affect the read‑keys set.
     */
//     @Test
//     void keysUsedUnaffectedByContainsValue() {
//         backingMap.put("c", "3");
//         assertTrue(trackingMap.containsValue("3"));
//         Set<String> used = trackingMap.keysUsed();
//         assertTrue(used.isEmpty(), "containsValue must not register any key reads");
//     }

    /**
     * informAdditionalUsage(Collection) adds all supplied keys to the read‑keys set.
     */
//     @Test
//     void keysUsedAfterInformAdditionalUsageCollection() {
//         Collection<String> extra = Arrays.asList("x", "y", "z");
//         trackingMap.informAdditionalUsage(extra);
//         Set<String> used = trackingMap.keysUsed();
//         Set<String> expected = new HashSet<>(extra);
//         assertEquals(expected, used, "All keys supplied via informAdditionalUsage(Collection) must be recorded");
//     }

    /**
     * informAdditionalUsage(TrackingMap) merges the secondary map's read‑keys set.
     */
//     @Test
//     void keysUsedAfterInformAdditionalUsageFromAnotherMap() {
//         // secondary map reads key "p"
//         Map<String, String> secondaryBacking = new HashMap<>();
//         secondaryBacking.put("p", "5");
//         TrackingMap<String, String> secondary = new TrackingMap<>(secondaryBacking);
//         assertEquals("5", secondary.get("p"));
//         // primary map informs usage from secondary
//         trackingMap.informAdditionalUsage(secondary);
//         Set<String> used = trackingMap.keysUsed();
//         assertEquals(Set.of("p"), used, "Primary map must contain the key read by the secondary map");
//     }

    /**
     * clear() resets both the backing map and the read‑keys set.
     */
//     @Test
//     void keysUsedAfterClearResetsReadSet() {
//         backingMap.put("k", "9");
//         trackingMap.get("k");
//         assertFalse(trackingMap.keysUsed().isEmpty(), "Pre‑condition: read‑keys set should contain 'k'");
//         // also clears the underlying map
//         trackingMap.clear();
//         Set<String> used = trackingMap.keysUsed();
//         assertTrue(used.isEmpty(), "After clear(), the read‑keys set must be empty");
//     }

    /**
     * remove() does not erase a previously recorded read‑key.
     */
//     @Test
//     void keysUsedAfterRemoveKeepsPreviousRead() {
//         backingMap.put("rem", "77");
//         // records the read
//         trackingMap.get("rem");
//         assertTrue(trackingMap.keysUsed().contains("rem"));
//         // Now remove the entry from the map
//         trackingMap.remove("rem");
//         Set<String> used = trackingMap.keysUsed();
//         assertEquals(Set.of("rem"), used, "Removing an entry must not delete its key from the read‑keys tracking set");
//     }

    @Override
    public int size() {
        return backing.size();
    }

    @Override
    public boolean isEmpty() {
        return backing.isEmpty();
    }

    @Override
    public boolean containsKey(Object key) {
        @SuppressWarnings("unchecked")
        K k = (K) key;
        readKeys.add(k);
        return backing.containsKey(key);
    }

    @Override
    public boolean containsValue(Object value) {
        // Accessing a value does NOT count as a key read.
        return backing.containsValue(value);
    }

//     @Override
//     public V get(Object key) {
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         readKeys.add(k);
//         return backing.get(key);
//     }

//     @Override
//     public V put(K key, V value) {
//         return backing.put(key, value);
//     }

    /**
     * Removal must NOT delete the key from the read‑keys set.
     */
//     @Override
//     public V remove(Object key) {
//         return backing.remove(key);
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         backing.putAll(m);
//     }

    @Override
    public void clear() {
        backing.clear();
        readKeys.clear();
    }

//     @Override
//     public Set<K> keySet() {
//         return backing.keySet();
//     }

//     @Override
//     public Collection<V> values() {
//         return backing.values();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return backing.entrySet();
//     }
}