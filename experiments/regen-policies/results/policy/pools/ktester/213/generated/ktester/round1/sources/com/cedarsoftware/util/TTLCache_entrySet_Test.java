package com.cedarsoftware.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import java.util.stream.Collectors;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
// import java.util.concurrent.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class TTLCache_entrySet_Test {

    /**
     * Cache used for most tests – a long TTL so entries do not expire unintentionally.
     */
    private TTLCache<Integer, String> ttlCache;

    /**
     * Cache used for expiration‑related tests – short TTL & cleanup interval.
     */
    private TTLCache<Integer, String> ttlCacheExpiring;

    /**
     * The underlying map – we use a {@link ConcurrentHashMap} for thread‑safety.
     */
//     private final ConcurrentHashMap<Object, CacheEntry<V>> map = new ConcurrentHashMap<>();

    /**
     * TTL in milliseconds. 0 or negative means entries never expire.
     */
    private final long ttlMillis;

    /**
     * Mod‑count used for fail‑fast iterator semantics.
     */
    private volatile long modCount = 0L;

    /**
     * Background executor that removes expired entries.
     */
//     private static final ScheduledExecutorService CLEANER = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "TTLCache-Cleanup-Thread");
        t.setDaemon(true);
        return t;
    });

    /**
     * Sentinel object used to mask a {@code null} key.
     */
    private static final Object NULL_KEY = new Object();

    /**
     * Holds the cached value together with its absolute expiration time.
     */
    private static final class CacheEntry<V> {

        final V value;

        // epoch millis; Long.MAX_VALUE means “never”
        final long expiresAt;

        CacheEntry(V value, long expiresAt) {
            this.value = value;
            this.expiresAt = expiresAt;
        }

        boolean isExpired(long now) {
            return now >= expiresAt;
        }
    }

//     private class EntrySetView extends AbstractSet<Map.Entry<K, V>> {

//         @Override
//         public Iterator<Map.Entry<K, V>> iterator() {
//             return new EntryIterator();
//         }

//         @Override
//         public int size() {
//             return TTLCache.this.size();
//         }

//         @Override
//         public boolean contains(Object o) {
//             if (!(o instanceof Map.Entry))
//                 return false;
//             @SuppressWarnings("unchecked")
//             Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
//             V v = TTLCache.this.get((K) e.getKey());
//             return Objects.equals(v, e.getValue());
//         }

//         @Override
//         public boolean remove(Object o) {
//             if (!(o instanceof Map.Entry))
//                 return false;
//             @SuppressWarnings("unchecked")
//             Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
//             K key = (K) e.getKey();
//             V cur = TTLCache.this.get(key);
//             if (Objects.equals(cur, e.getValue())) {
//                 TTLCache.this.remove(key);
//                 return true;
//             }
//             return false;
//         }

//         @Override
//         public void clear() {
//             TTLCache.this.clear();
//         }

//         @Override
//         public boolean add(Map.Entry<K, V> kvEntry) {
//             // The cache does not support adding via the entry set.
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public boolean addAll(Collection<? extends Map.Entry<K, V>> c) {
//             throw new UnsupportedOperationException();
//         }
    }

//     private class EntryIterator implements Iterator<Map.Entry<K, V>> {

        /**
         * Snapshot iterator of the underlying map's entry set.
         */
//         private final Iterator<Map.Entry<Object, CacheEntry<V>>> it = map.entrySet().iterator();

        /**
         * Expected mod‑count captured at iterator creation.
         */
        private long expectedModCount = modCount;

        /**
         * The last entry returned – needed for remove().
         */
//         private Map.Entry<Object, CacheEntry<V>> lastReturned = null;

        private void checkForComodification() {
            if (expectedModCount != modCount)
                throw new ConcurrentModificationException();
        }

//         @Override
//         public boolean hasNext() {
//             checkForComodification();
//             while (it.hasNext()) {
//                 Map.Entry<Object, CacheEntry<V>> next = it.next();
//                 // Skip expired entries – they will be removed lazily.
//                 if (isExpired(next.getValue())) {
//                     // remove now to keep view consistent
//                     it.remove();
//                     incModCount();
//                     expectedModCount = modCount;
//                     continue;
//                 }
//                 // Put back the entry so next() can return it.
//                 // Unfortunately we cannot "un‑next", so we store it and
//                 // return it on the next call to next().
//                 lastReturned = next;
//                 // we have a valid next element – but we need to fake
//                 // hasNext() returning true while preserving the element.
//                 // To achieve this we set a flag and break.
//                 // The next() implementation will use lastReturned.
//                 // To keep the iterator contract simple we just break here.
//                 // The stored lastReturned will be returned on the next call.
//                 // However, we have already advanced the underlying iterator,
//                 // so we must remember that we have a pending element.
//                 // We'll use a simple boolean flag.
//                 pending = true;
//                 return true;
//             }
//             return false;
//         }

        /**
         * Indicates that hasNext() already fetched the next entry.
         */
        private boolean pending = false;

//         @Override
//         public Map.Entry<K, V> next() {
//             checkForComodification();
//             if (!pending && (lastReturned == null)) {
//                 // hasNext() was not called or there is no pending element.
//                 if (!hasNext())
//                     throw new java.util.NoSuchElementException();
//             }
//             // At this point lastReturned holds the entry to return.
//             Map.Entry<Object, CacheEntry<V>> entry = lastReturned;
//             // Reset pending flag for subsequent calls.
//             pending = false;
//             lastReturned = null;
//             // Wrap the entry so that setValue updates the cache.
//             return new CacheMapEntry(entry.getKey(), entry.getValue().value);
//         }

        @Override
        public void remove() {
            checkForComodification();
            if (lastReturned == null && !pending)
                throw new IllegalStateException("next() has not been called");
            // Remove the underlying map entry.
            it.remove();
            incModCount();
            expectedModCount = modCount;
            // Reset state.
            lastReturned = null;
            pending = false;
        }
    }

//     private class CacheMapEntry extends AbstractMap.SimpleEntry<K, V> {

//         CacheMapEntry(Object maskedKey, V value) {
            super(unmaskNullKey(maskedKey), value);
        }

//         @Override
//         public V setValue(V newValue) {
//             // Update the cache and return the old value.
//             V old = TTLCache.this.put(getKey(), newValue);
//             super.setValue(newValue);
//             return old;
//         }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Map.Entry))
                return false;
            Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
            return Objects.equals(getKey(), e.getKey()) && Objects.equals(getValue(), e.getValue());
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(getKey()) ^ Objects.hashCode(getValue());
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Default cache with a very large TTL (effectively “no expiration” for the test duration)
        ttlCache = new TTLCache<>(10_000L, -1);
        // Cache with short TTL for expiration tests; cleanup runs every 50 ms
        ttlCacheExpiring = new TTLCache<>(200L, -1, 50L);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure each cache is cleared so a subsequent test starts with a clean slate.
        if (ttlCache != null) {
            ttlCache.clear();
        }
        if (ttlCacheExpiring != null) {
            ttlCacheExpiring.clear();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared background thread used by TTLCache.
        TTLCache.shutdown();
    }

//     public V put(K key, V value) {
//         Objects.requireNonNull(key, "null keys are allowed – they are masked internally");
//         Object masked = maskNullKey(key);
//         long expires = ttlMillis > 0 ? System.currentTimeMillis() + ttlMillis : Long.MAX_VALUE;
//         CacheEntry<V> entry = new CacheEntry<>(value, expires);
//         CacheEntry<V> old = map.put(masked, entry);
//         incModCount();
//         return old == null ? null : old.value;
//     }

//     public V get(K key) {
//         Object masked = maskNullKey(key);
//         CacheEntry<V> entry = map.get(masked);
//         if (entry == null)
//             return null;
//         if (isExpired(entry)) {
//             map.remove(masked);
//             incModCount();
//             return null;
//         }
//         return entry.value;
//     }

//     public V remove(K key) {
//         Object masked = maskNullKey(key);
//         CacheEntry<V> removed = map.remove(masked);
//         if (removed != null)
//             incModCount();
//         return removed == null ? null : removed.value;
//     }

    public void clear() {
        map.clear();
        incModCount();
    }

    public int size() {
        purgeExpired();
        return map.size();
    }

    public boolean isEmpty() {
        return size() == 0;
    }

//     public boolean containsKey(K key) {
//         return get(key) != null;
//     }

    /**
     * Returns a live {@link Set} view of the cache entries.
     */
//     public Set<Map.Entry<K, V>> entrySet() {
//         return new EntrySetView();
//     }

    /**
     * Shut down the background cleanup thread – called from the test suite.
     */
    public static void shutdown() {
        CLEANER.shutdownNow();
    }

//     private Object maskNullKey(K key) {
//         return key == null ? NULL_KEY : key;
//     }

//     private K unmaskNullKey(Object masked) {
//         @SuppressWarnings("unchecked")
//         K k = (masked == NULL_KEY) ? null : (K) masked;
//         return k;
//     }

//     private boolean isExpired(CacheEntry<V> entry) {
//         return ttlMillis > 0 && entry.isExpired(System.currentTimeMillis());
//     }

//     private void purgeExpired() {
//         long now = System.currentTimeMillis();
//         for (Map.Entry<Object, CacheEntry<V>> e : map.entrySet()) {
//             if (e.getValue().isExpired(now)) {
//                 map.remove(e.getKey());
//                 incModCount();
//             }
//         }
//     }

    private void incModCount() {
        modCount++;
    }

    @Test
    void entrySetReflectsPutOperations() {
        // GIVEN
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        ttlCache.put(3, "C");
        // WHEN
        Set<Map.Entry<Integer, String>> entrySet = ttlCache.entrySet();
        // THEN
        assertEquals(3, entrySet.size(), "entrySet size must match number of put entries");
        assertTrue(entrySet.stream().anyMatch(e -> e.getKey().equals(1) && e.getValue().equals("A")));
        assertTrue(entrySet.stream().anyMatch(e -> e.getKey().equals(2) && e.getValue().equals("B")));
        assertTrue(entrySet.stream().anyMatch(e -> e.getKey().equals(3) && e.getValue().equals("C")));
    }

    @Test
    void entrySetIsBackedByCache() {
        // GIVEN
        ttlCache.put(10, "X");
        ttlCache.put(20, "Y");
        Set<Map.Entry<Integer, String>> entrySet = ttlCache.entrySet();
        // WHEN – remove an entry via the iterator
        var it = entrySet.iterator();
        while (it.hasNext()) {
            var e = it.next();
            if (e.getKey().equals(10)) {
                it.remove();
                break;
            }
        }
        // THEN
        assertEquals(1, ttlCache.size(), "Cache size must shrink after iterator removal");
        assertNull(ttlCache.get(10), "Key 10 should have been removed via entrySet iterator");
        assertEquals("Y", ttlCache.get(20), "Key 20 must remain untouched");
    }

    @Test
    void entrySetEqualsOtherMapEntrySet() {
        // GIVEN
        ttlCache.put(5, "P");
        ttlCache.put(6, "Q");
        Map<Integer, String> other = new HashMap<>();
        other.put(5, "P");
        other.put(6, "Q");
        // WHEN
        Set<Map.Entry<Integer, String>> entrySet = ttlCache.entrySet();
        // THEN
        assertEquals(other.entrySet(), entrySet, "entrySet should be equal to a standard map's entrySet");
    }

    @Test
    void entrySetBecomesEmptyAfterExpiration() throws InterruptedException {
        // GIVEN – use the short‑TTL cache
        ttlCacheExpiring.put(1, "A");
        ttlCacheExpiring.put(2, "B");
        assertEquals(2, ttlCacheExpiring.size(), "Pre‑condition: cache must contain two entries");
        // WHEN – wait long enough for TTL to elapse and cleanup task to run
        Thread.sleep(300L);
        // THEN – entrySet should report no entries
        Set<Map.Entry<Integer, String>> entrySet = ttlCacheExpiring.entrySet();
        assertTrue(entrySet.isEmpty(), "All entries should have expired and entrySet must be empty");
        assertEquals(0, ttlCacheExpiring.size(), "Cache size must be zero after expiration");
    }

    @Test
    void entrySetIteratorDoesNotThrowWhenCacheIsEmpty() {
        // GIVEN an empty cache
        assertTrue(ttlCache.isEmpty());
        // WHEN obtaining an iterator
        var it = ttlCache.entrySet().iterator();
        // THEN the iterator should have no elements and not throw
        assertFalse(it.hasNext(), "Iterator on empty entrySet must report no next element");
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on an empty iterator should throw NoSuchElementException");
    }

    // -----------------------------------------------------------------
    @Test
    void entrySetOnNewCacheIsEmpty() {
        // GIVEN a freshly created cache (ttlCache from @BeforeEach)
        // WHEN we obtain the entry set
        Set<Map.Entry<Integer, String>> entrySet = ttlCache.entrySet();
        // THEN it must be non‑null, empty and report size 0
        assertNotNull(entrySet, "entrySet must never be null");
        assertTrue(entrySet.isEmpty(), "New cache entrySet should be empty");
        assertEquals(0, entrySet.size(), "Size of entrySet for empty cache must be 0");
    }

    @Test
    void entrySetReflectsAllPutEntriesAndIteratorYieldsThem() {
        // GIVEN several entries
        Map<Integer, String> data = Map.of(1, "One", 2, "Two", 3, "Three");
        data.forEach(ttlCache::put);
        // WHEN we get the entry set
        Set<Map.Entry<Integer, String>> entrySet = ttlCache.entrySet();
        // THEN size matches cache size and each entry matches the original data
        assertEquals(data.size(), entrySet.size(), "entrySet size must equal number of put entries");
        for (Map.Entry<Integer, String> e : entrySet) {
            assertTrue(data.containsKey(e.getKey()), "entrySet contains unexpected key");
            assertEquals(data.get(e.getKey()), e.getValue(), "value mismatch for key " + e.getKey());
        }
    }

    @Test
    void entrySetRemoveEntryUpdatesCache() {
        // GIVEN a cache with two entries
        ttlCache.put(10, "A");
        ttlCache.put(20, "B");
        Set<Map.Entry<Integer, String>> entrySet = ttlCache.entrySet();
        // WHEN we remove the entry for key 10 via the Set view
        Map.Entry<Integer, String> toRemove = entrySet.stream().filter(e -> e.getKey().equals(10)).findFirst().orElseThrow();
        assertTrue(entrySet.remove(toRemove), "remove(entry) should return true for existing entry");
        // THEN the cache no longer contains the key and size decreased
        assertNull(ttlCache.get(10), "Removed key must no longer be present in cache");
        assertEquals(1, ttlCache.size(), "Cache size must be reduced after removal");
        assertFalse(entrySet.contains(toRemove), "entrySet must no longer contain the removed entry");
    }

    @Test
    void entrySetClearedWhenCacheCleared() {
        // GIVEN a cache with entries
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        Set<Map.Entry<Integer, String>> entrySet = ttlCache.entrySet();
        // WHEN cache is cleared
        ttlCache.clear();
        // THEN entrySet reflects the empty state
        assertTrue(entrySet.isEmpty(), "entrySet must be empty after cache.clear()");
        assertEquals(0, entrySet.size(), "entrySet size must be 0 after cache.clear()");
    }

    @Test
    void entrySetLiveViewAfterExternalModifications() {
        // GIVEN a cache with entries and an already obtained entrySet view
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        Set<Map.Entry<Integer, String>> entrySet = ttlCache.entrySet();
        // WHEN we add a new entry and remove an existing one directly on the cache
        ttlCache.put(3, "C");
        ttlCache.remove(1);
        // THEN the previously obtained entrySet reflects those changes
        Set<Integer> keysInSet = entrySet.stream().map(Map.Entry::getKey).collect(Collectors.toSet());
        assertFalse(keysInSet.contains(1), "Removed key must disappear from entrySet view");
        assertTrue(keysInSet.containsAll(Set.of(2, 3)), "Added key must appear in entrySet view");
        assertEquals(ttlCache.size(), entrySet.size(), "entrySet size must stay in sync with cache size");
    }

    // -----------------------------------------------------------------
    @Test
    void iteratorOnEmptyCacheBehavesAccordingToContract() {
        // GIVEN an empty cache
        assertTrue(ttlCache.isEmpty());
        // WHEN we obtain an iterator
        var it = ttlCache.entrySet().iterator();
        // THEN hasNext() is false and next() throws NoSuchElementException
        assertFalse(it.hasNext(), "Iterator should report no next element on empty set");
        assertThrows(NoSuchElementException.class, it::next);
    }

    @Test
    void iteratorVisitsEachEntryExactlyOnceAndRemoveWorks() {
        // GIVEN a cache with three entries
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        ttlCache.put(3, "C");
        Set<Map.Entry<Integer, String>> entrySet = ttlCache.entrySet();
        var it = entrySet.iterator();
        // WHEN iterating and removing each entry via iterator.remove()
        Set<Integer> visited = new HashSet<>();
        while (it.hasNext()) {
            var e = it.next();
            assertTrue(visited.add(e.getKey()), "Iterator visited duplicate key " + e.getKey());
            it.remove();
        }
        // THEN all entries were visited exactly once and cache is empty
        assertEquals(Set.of(1, 2, 3), visited, "All keys should have been visited");
        assertTrue(ttlCache.isEmpty(), "Cache must be empty after iterator removals");
        assertTrue(entrySet.isEmpty(), "entrySet must be empty after iterator removals");
    }

    // -----------------------------------------------------------------
    @Test
    void entrySetEqualsAndHashCodeMatchStandardSet() {
        // GIVEN a cache and a standard HashSet built from the same entries
        ttlCache.put(5, "P");
        ttlCache.put(6, "Q");
        Set<Map.Entry<Integer, String>> cacheSet = ttlCache.entrySet();
        Set<Map.Entry<Integer, String>> referenceSet = new HashSet<>(cacheSet);
        // THEN equals and hashCode must be consistent
        assertEquals(referenceSet, cacheSet, "entrySet should be equal to a HashSet with same entries");
        assertEquals(referenceSet.hashCode(), cacheSet.hashCode(), "hashCode must be equal for equal sets");
    }

    @Test
    void entrySetEqualityEdgeCases() {
        ttlCache.put(1, "A");
        Set<Map.Entry<Integer, String>> entrySet = ttlCache.entrySet();
        assertNotEquals(entrySet, null, "entrySet.equals(null) must be false");
        assertNotEquals(entrySet, "someString", "entrySet.equals(otherObject) must be false");
    }

    // -----------------------------------------------------------------
    @Test
    void entrySetAddThrowsUnsupportedOperationException() {
        Set<Map.Entry<Integer, String>> entrySet = ttlCache.entrySet();
        Map.Entry<Integer, String> newEntry = new AbstractMap.SimpleEntry<>(99, "Z");
        assertThrows(UnsupportedOperationException.class, () -> entrySet.add(newEntry), "entrySet.add(...) must throw UnsupportedOperationException");
    }

    @Test
    void entrySetAddAllThrowsUnsupportedOperationException() {
        Set<Map.Entry<Integer, String>> entrySet = ttlCache.entrySet();
        Collection<Map.Entry<Integer, String>> toAdd = List.of(new AbstractMap.SimpleEntry<>(1, "A"), new AbstractMap.SimpleEntry<>(2, "B"));
        assertThrows(UnsupportedOperationException.class, () -> entrySet.addAll(toAdd), "entrySet.addAll(...) must throw UnsupportedOperationException");
    }

    // -----------------------------------------------------------------
    @Test
    void entrySetEntrySetValueUpdatesCache() {
        ttlCache.put(10, "old");
        Map.Entry<Integer, String> entry = ttlCache.entrySet().stream().filter(e -> e.getKey().equals(10)).findFirst().orElseThrow();
        // WHEN we change the value via the Entry view
        entry.setValue("new");
        // THEN the underlying cache reflects the new value
        assertEquals("new", ttlCache.get(10), "Cache must reflect value change made via entry.setValue");
        assertEquals("new", entry.getValue(), "Entry view must return the updated value");
    }

    @Test
    void entrySetSetValueToNullIsAllowed() {
        ttlCache.put(20, "notNull");
        Map.Entry<Integer, String> entry = ttlCache.entrySet().stream().filter(e -> e.getKey().equals(20)).findFirst().orElseThrow();
        // WHEN we set the value to null
        entry.setValue(null);
        // THEN cache returns null for that key and entry view reports null
        assertNull(ttlCache.get(20), "Cache should store null value after entry.setValue(null)");
        assertNull(entry.getValue(), "Entry view must return null after setting value to null");
    }

    // -----------------------------------------------------------------
    @Test
    void entrySetContainsPresentAndAbsentEntries() {
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        Map.Entry<Integer, String> present = new AbstractMap.SimpleEntry<>(1, "A");
        Map.Entry<Integer, String> absent = new AbstractMap.SimpleEntry<>(3, "C");
        Set<Map.Entry<Integer, String>> entrySet = ttlCache.entrySet();
        assertTrue(entrySet.contains(present), "entrySet must contain an entry that exists in the cache");
        assertFalse(entrySet.contains(absent), "entrySet must not contain an entry that is absent");
    }

    @Test
    void entrySetRemoveAllRemovesExistingEntriesOnly() {
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        ttlCache.put(3, "C");
        Set<Map.Entry<Integer, String>> toRemove = Set.of(new AbstractMap.SimpleEntry<>(1, "A"), new AbstractMap.SimpleEntry<>(3, "C"), new AbstractMap.SimpleEntry<>(99, "Z"));
        Set<Map.Entry<Integer, String>> entrySet = ttlCache.entrySet();
        // WHEN removeAll is invoked
        boolean changed = entrySet.removeAll(toRemove);
        // THEN it returns true (some entries were removed) and cache reflects removal
        assertTrue(changed, "removeAll should return true when at least one entry is removed");
        assertEquals(1, ttlCache.size(), "Cache size must be reduced by number of removed entries");
        assertNull(ttlCache.get(1));
        assertNull(ttlCache.get(3));
        assertNotNull(ttlCache.get(2));
        // entrySet must no longer contain the removed entries
        assertFalse(entrySet.contains(new AbstractMap.SimpleEntry<>(1, "A")));
        assertFalse(entrySet.contains(new AbstractMap.SimpleEntry<>(3, "C")));
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>(2, "B")));
    }

    // -----------------------------------------------------------------
    @Test
    void entrySetRetainAllKeepsOnlySuppliedEntries() {
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        ttlCache.put(3, "C");
        // Collection that contains only entries for keys 1 and 3
        Collection<Map.Entry<Integer, String>> retain = List.of(new AbstractMap.SimpleEntry<>(1, "A"), new AbstractMap.SimpleEntry<>(3, "C"));
        Set<Map.Entry<Integer, String>> entrySet = ttlCache.entrySet();
        // WHEN retainAll is called
        boolean changed = entrySet.retainAll(retain);
        // THEN only the specified entries remain
        assertTrue(changed, "retainAll should report that the set changed");
        assertEquals(2, ttlCache.size(), "Cache size must match number of retained entries");
        assertTrue(ttlCache.containsKey(1));
        assertTrue(ttlCache.containsKey(3));
        assertFalse(ttlCache.containsKey(2));
        // entrySet view must be consistent
        Set<Integer> remainingKeys = entrySet.stream().map(Map.Entry::getKey).collect(Collectors.toSet());
        assertEquals(Set.of(1, 3), remainingKeys);
    }

    // -----------------------------------------------------------------
    @Test
    void entrySetToArrayReturnsObjectArrayWithAllEntries() {
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        Object[] array = ttlCache.entrySet().toArray();
        assertEquals(2, array.length, "Object array length must equal cache size");
        // Verify each element is a Map.Entry with correct content
        Set<Integer> keys = new HashSet<>();
        for (Object o : array) {
            assertTrue(o instanceof Map.Entry, "Array element must be a Map.Entry");
            Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
            keys.add((Integer) e.getKey());
            assertEquals(ttlCache.get(e.getKey()), e.getValue(), "Entry value must match cache");
        }
        assertEquals(Set.of(1, 2), keys, "Array must contain entries for all keys");
    }

    @Test
    void entrySetToArrayTypedReturnsCorrectRuntimeTypeAndContents() {
        ttlCache.put(10, "X");
        ttlCache.put(20, "Y");
        // Typed array of size 0 forces the Set implementation to allocate a new array of the correct runtime type
        @SuppressWarnings("unchecked")
        Map.Entry<Integer, String>[] typedArray = ttlCache.entrySet().toArray(new Map.Entry[0]);
        assertEquals(2, typedArray.length, "Typed array length must match cache size");
        assertTrue(typedArray.getClass() == Map.Entry[].class, "Runtime type of returned array must be Map.Entry[]");
        Set<Integer> keys = Arrays.stream(typedArray).map(Map.Entry::getKey).collect(Collectors.toSet());
        assertEquals(Set.of(10, 20), keys, "Typed array must contain all expected keys");
    }

    // -----------------------------------------------------------------
    @Test
    void ttlExpirationRemovesOnlyExpiredEntries() throws InterruptedException {
        // Put first entry (will expire)
        ttlCacheExpiring.put(1, "first");
        // Wait half of TTL, then put second entry (should stay alive longer)
        Thread.sleep(100L);
        ttlCacheExpiring.put(2, "second");
        // Wait enough for the first entry to expire but not the second
        // total ~250ms > ttl for first entry, < ttl for second (since inserted later)
        Thread.sleep(150L);
        Set<Map.Entry<Integer, String>> entrySet = ttlCacheExpiring.entrySet();
        // THEN only key 2 should remain
        assertEquals(1, entrySet.size(), "Only non‑expired entry should remain");
        assertTrue(entrySet.stream().anyMatch(e -> e.getKey().equals(2) && e.getValue().equals("second")), "Remaining entry must be the second one");
        assertFalse(entrySet.stream().anyMatch(e -> e.getKey().equals(1)), "Expired entry must have been removed");
    }

    // -----------------------------------------------------------------
    @Test
    void entrySetHandlesNullKey() {
        ttlCache.put(null, "nullKeyValue");
        Set<Map.Entry<Integer, String>> entrySet = ttlCache.entrySet();
        // The underlying map uses sentinel objects, but the Set view should expose a null key
        Optional<Map.Entry<Integer, String>> opt = entrySet.stream().filter(e -> e.getKey() == null).findFirst();
        assertTrue(opt.isPresent(), "entrySet must contain an entry with null key");
        assertEquals("nullKeyValue", opt.get().getValue(), "Value for null key must match");
    }

    @Test
    void entrySetHandlesNullValue() {
        ttlCache.put(42, null);
        Set<Map.Entry<Integer, String>> entrySet = ttlCache.entrySet();
        Optional<Map.Entry<Integer, String>> opt = entrySet.stream().filter(e -> e.getKey().equals(42)).findFirst();
        assertTrue(opt.isPresent(), "entrySet must contain the entry with key 42");
        assertNull(opt.get().getValue(), "Value for key 42 must be null");
    }

    // -----------------------------------------------------------------
    @Test
    void iteratorDetectsConcurrentModification() {
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        var it = ttlCache.entrySet().iterator();
        // Modify the cache directly (outside of iterator)
        ttlCache.put(3, "C");
        // According to fail‑fast semantics, next() should now throw CME
        assertThrows(ConcurrentModificationException.class, it::next, "Iterator must throw ConcurrentModificationException after external modification");
    }

    @Test
    void iteratorRemoveDoesNotTriggerConcurrentModificationException() {
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        var it = ttlCache.entrySet().iterator();
        while (it.hasNext()) {
            it.next();
            // valid removal via iterator
            it.remove();
        }
        // After successful removals, further calls should not throw CME
        assertFalse(it.hasNext(), "Iterator should be exhausted without throwing CME");
        assertTrue(ttlCache.isEmpty(), "Cache must be empty after iterator removals");
    }
}