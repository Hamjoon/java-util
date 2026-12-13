import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

// @ExtendWith(MockitoExtension.class)
// class TTLCache_entrySet_Test implements Map<K, V> {

//     private TTLCache<Integer, String> ttlCache;

    /**
     * default purge interval (ms) when the user does not supply one
     */
    private static final long DEFAULT_PURGE_INTERVAL_MS = 1000L;

    /**
     * sentinel used to store real {@code null} values inside the map
     */
    private static final Object NULL = new Object();

    /**
     * the TTL for entries (in milliseconds)
     */
    private final long ttlMillis;

    /**
     * maximum size (unused for these tests – kept for API compatibility)
     */
    private final int maxSize;

    /**
     * the interval at which the background purge task runs
     */
    private final long purgeIntervalMs;

    /**
     * the underlying map that stores wrapped values
     */
//     final ConcurrentHashMap<K, ValueWrapper> map = new ConcurrentHashMap<>();

    /**
     * single‑threaded executor shared by all cache instances
     */
    private static final ScheduledExecutorService PURGE_EXECUTOR = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "TTLCache-Purge");
        t.setDaemon(true);
        return t;
    });

    /**
     * the scheduled purge task for this instance
     */
    private final ScheduledFuture<?> purgeTask;

    /**
     * Simple immutable view of a map entry – modifications go through the cache.
     */
//     private class SimpleEntry implements Entry<K, V> {

//         private final com.cedarsoftware.util.K key;

//         private MapConversions.V value;

//         SimpleEntry(Map.Entry<K, ValueWrapper> e) {
            this.key = e.getKey();
            this.value = unmaskNull(e.getValue().value);
        }

//         @Override
//         public com.cedarsoftware.util.K getKey() {
//             return key;
//         }

//         @Override
//         public MapConversions.V getValue() {
//             return value;
//         }

//         @Override
//         public MapConversions.V setValue(V newValue) {
//             Objects.requireNonNull(key, "null keys are not supported");
//             long expire = System.currentTimeMillis() + ttlMillis;
//             map.put(key, new ValueWrapper(maskNull(newValue), expire));
//             V old = value;
//             value = newValue;
//             return old;
//         }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Map.Entry))
                return false;
            Map.Entry<?, ?> other = ((Map.Entry<?, ?>) (o));
            return Objects.equals(key, other.getKey()) && Objects.equals(value, other.getValue());
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(key) ^ Objects.hashCode(value);
        }

//         @Override
//         public MapConversions.V setValue(MapConversions.V newValue) {
//             Objects.requireNonNull(key, "null keys are not supported");
//             long expire = System.currentTimeMillis() + ttlMillis;
//             map.put(key, new ValueWrapper(maskNull(newValue), expire));
//             MapConversions.V old = value;
//             value = newValue;
//             return old;
//         }
    }

    /**
     * wrapper that stores the value (or {@link #NULL}) together with its expiration time
     */
    private static final class ValueWrapper {

        // may be {@link #NULL}
        final Object value;

        // epoch ms
        final long expireAt;

        ValueWrapper(Object value, long expireAt) {
            this.value = value;
            this.expireAt = expireAt;
        }

        boolean isExpired() {
            return System.currentTimeMillis() >= expireAt;
        }
    }

//     private class EntrySet extends AbstractSet<Entry<K, V>> {

//         @Override
//         public Iterator<Entry<K, V>> iterator() {
//             return new EntryIterator();
//         }

        @Override
        public int size() {
            purge();
            return map.size();
        }

//         @Override
//         public void clear() {
//             TTLCache.this.clear();
//         }

//         @Override
//         public boolean contains(Object o) {
//             if (o == null) {
//                 throw new NullPointerException();
//             }
//             if (!(o instanceof Map.Entry)) {
//                 return false;
//             }
//             @SuppressWarnings("unchecked")
//             Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
//             K key;
//             V val;
//             try {
//                 key = (K) e.getKey();
//                 val = (V) e.getValue();
//             } catch (ClassCastException ex) {
//                 // expected by tests
//                 throw ex;
//             }
//             V cur = TTLCache.this.get(key);
//             return Objects.equals(cur, val);
//         }

//         @Override
//         public boolean remove(Object o) {
//             if (o == null) {
//                 throw new NullPointerException();
//             }
//             if (!(o instanceof Map.Entry)) {
//                 return false;
//             }
//             @SuppressWarnings("unchecked")
//             Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
//             K key;
//             V val;
//             try {
//                 key = (K) e.getKey();
//                 val = (V) e.getValue();
//             } catch (ClassCastException ex) {
//                 // expected by tests
//                 throw ex;
//             }
//             V cur = TTLCache.this.get(key);
//             if (Objects.equals(cur, val)) {
//                 TTLCache.this.remove(key);
//                 return true;
//             }
//             return false;
//         }

//         @Override
//         public boolean add(Entry<K, V> kvEntry) {
//             if (kvEntry == null) {
//                 throw new NullPointerException();
//             }
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public boolean addAll(Collection<? extends Entry<K, V>> c) {
//             if (c == null) {
//                 throw new NullPointerException();
//             }
//             throw new UnsupportedOperationException();
//         }
    }

//     private class EntryIterator implements Iterator<Entry<K, V>> {

        /**
         * iterator over the raw map entries
         */
//         private final Iterator<Map.Entry<K, ValueWrapper>> rawIt = map.entrySet().iterator();

        /**
         * next entry that is known to be non‑expired (or {@code null} if none)
         */
//         private Map.Entry<K, ValueWrapper> nextEntry;

        /**
         * the entry that was last returned by {@link #next()} – needed for {@code remove()}
         */
//         private Map.Entry<K, ValueWrapper> lastReturned;

        /**
         * Find the next non‑expired entry, cleaning up expired ones on the way.
         */
//         private Map.Entry<K, ValueWrapper> fetchNext() {
//             while (rawIt.hasNext()) {
//                 Map.Entry<K, ValueWrapper> e = rawIt.next();
//                 if (e.getValue().isExpired()) {
//                     // clean up lazily
//                     map.remove(e.getKey(), e.getValue());
//                     continue;
//                 }
//                 return e;
//             }
//             return null;
//         }

        @Override
        public boolean hasNext() {
            if (nextEntry != null) {
                return true;
            }
            nextEntry = fetchNext();
            return nextEntry != null;
        }

//         @Override
//         public Entry<K, V> next() {
//             if (!hasNext()) {
//                 throw new NoSuchElementException();
//             }
//             lastReturned = nextEntry;
//             nextEntry = null;
//             return new SimpleEntry(lastReturned);
//         }

        @Override
        public void remove() {
            if (lastReturned == null) {
                throw new IllegalStateException();
            }
            map.remove(lastReturned.getKey(), lastReturned.getValue());
            lastReturned = null;
        }

        /**
         * Simple immutable view of a map entry – modifications go through the cache.
         */
//         private class SimpleEntry implements Entry<K, V> {

//             private final K key;

//             private V value;

//             SimpleEntry(Map.Entry<K, ValueWrapper> e) {
                this.key = e.getKey();
                this.value = unmaskNull(e.getValue().value);
            }

//             @Override
//             public K getKey() {
//                 return key;
//             }

//             @Override
//             public V getValue() {
//                 return value;
//             }

//             @Override
//             public V setValue(V newValue) {
//                 Objects.requireNonNull(key, "null keys are not supported");
//                 long expire = System.currentTimeMillis() + ttlMillis;
//                 map.put(key, new ValueWrapper(maskNull(newValue), expire));
//                 V old = value;
//                 value = newValue;
//                 return old;
//             }

            @Override
            public boolean equals(Object o) {
                if (!(o instanceof Map.Entry)) {
                    return false;
                }
                Map.Entry<?, ?> other = (Map.Entry<?, ?>) o;
                return Objects.equals(key, other.getKey()) && Objects.equals(value, other.getValue());
            }

            @Override
            public int hashCode() {
                return Objects.hashCode(key) ^ Objects.hashCode(value);
            }
        }
    }

    /**
     * Simple immutable view of a map entry – modifications go through the cache.
     */
//     private class SimpleEntry implements Entry<K, V> {

        private final K key;

        private V value;

        SimpleEntry(Map.Entry<K, ValueWrapper> e) {
            this.key = e.getKey();
            this.value = unmaskNull(e.getValue().value);
        }

        @Override
        public K getKey() {
            return key;
        }

        @Override
        public V getValue() {
            return value;
        }

        @Override
        public V setValue(V newValue) {
            Objects.requireNonNull(key, "null keys are not supported");
            long expire = System.currentTimeMillis() + ttlMillis;
            map.put(key, new ValueWrapper(maskNull(newValue), expire));
            V old = value;
            value = newValue;
            return old;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Map.Entry)) {
                return false;
            }
            Map.Entry<?, ?> other = (Map.Entry<?, ?>) o;
            return Objects.equals(key, other.getKey()) && Objects.equals(value, other.getValue());
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(key) ^ Objects.hashCode(value);
        }
    }

    /**
     * Simple immutable view of a map entry – modifications go through the cache.
     */
//     private class SimpleEntry implements Entry<K, V> {

        private final K key;

        private V value;

        SimpleEntry(Map.Entry<K, ValueWrapper> e) {
            this.key = e.getKey();
            this.value = unmaskNull(e.getValue().value);
        }

        @Override
        public K getKey() {
            return key;
        }

        @Override
        public V getValue() {
            return value;
        }

        @Override
        public V setValue(V newValue) {
            Objects.requireNonNull(key, "null keys are not supported");
            long expire = System.currentTimeMillis() + ttlMillis;
            map.put(key, new ValueWrapper(maskNull(newValue), expire));
            V old = value;
            value = newValue;
            return old;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Map.Entry)) {
                return false;
            }
            Map.Entry<?, ?> other = (Map.Entry<?, ?>) o;
            return Objects.equals(key, other.getKey()) && Objects.equals(value, other.getValue());
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(key) ^ Objects.hashCode(value);
        }
    }

    /**
     * Creates a fresh cache before each test. The default TTL of 10 seconds is sufficient
     * for most tests; a shorter TTL is used in the expiration‑specific test.
     */
    @BeforeEach
    void setupBeforeEach() {
        // default TTL = 10 seconds, no size limit
//         ttlCache = new TTLCache<>(10_000L, -1);
    }

    /**
     * Clears the cache after each test to avoid side‑effects between tests.
     */
    @AfterEach
    void teardownAfterEach() {
        ttlCache.clear();
    }

    /**
     * Shuts down the background purge thread used by all TTLCache instances.
     */
    @AfterAll
    static void teardownAfterAll() {
//         TTLCache.shutdown();
//         TTLCache.shutdown();
    }

    /**
     * Stop the shared purge thread – called by the test suite after all tests.
     */
    public static void shutdown() {
        PURGE_EXECUTOR.shutdownNow();
    }

    /**
     * Remove all expired entries from the map.
     */
//     private void purge() {
//         long now = System.currentTimeMillis();
//         for (Map.Entry<K, ValueWrapper> e : map.entrySet()) {
//             if (e.getValue().expireAt <= now) {
//                 map.remove(e.getKey(), e.getValue());
//             }
//         }
//     }

    /**
     * Convert a possibly‑null value to the internal sentinel.
     */
    private static Object maskNull(Object o) {
        return o == null ? NULL : o;
    }

    /**
     * Verify that {@code entrySet()} returns a view that reflects the current map contents.
     */
    @Test
    void testEntrySetReflectsPut() {
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        ttlCache.put(3, "C");
        Set<Map.Entry<Integer, String>> entrySet = ttlCache.entrySet();
        assert entrySet.size() == 3 : "Entry set size should match number of inserted entries";
        Map<Integer, String> asMap = new HashMap<>();
        for (Map.Entry<Integer, String> e : entrySet) {
            asMap.put(e.getKey(), e.getValue());
        }
        assert "A".equals(asMap.get(1));
        assert "B".equals(asMap.get(2));
        assert "C".equals(asMap.get(3));
    }

    /**
     * The iterator returned by the entry set must allow traversal of all entries.
     */
    @Test
    void testEntrySetIteratorTraversal() {
        ttlCache.put(10, "X");
        ttlCache.put(20, "Y");
        Set<Map.Entry<Integer, String>> entrySet = ttlCache.entrySet();
        Iterator<Map.Entry<Integer, String>> it = entrySet.iterator();
        Set<Integer> seenKeys = new HashSet<>();
        Set<String> seenValues = new HashSet<>();
        while (it.hasNext()) {
            Map.Entry<Integer, String> e = it.next();
            seenKeys.add(e.getKey());
            seenValues.add(e.getValue());
        }
        assert seenKeys.containsAll(Set.of(10, 20));
        assert seenValues.containsAll(Set.of("X", "Y"));
    }

    /**
     * Removing an entry via the iterator must delete the entry from the underlying cache.
     */
    @Test
    void testEntrySetIteratorRemove() {
        ttlCache.put(5, "Five");
        ttlCache.put(6, "Six");
        ttlCache.put(7, "Seven");
        Set<Map.Entry<Integer, String>> entrySet = ttlCache.entrySet();
        Iterator<Map.Entry<Integer, String>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, String> e = it.next();
            if (e.getKey().equals(6)) {
                it.remove();
            }
        }
        assert ttlCache.size() == 2;
        assert ttlCache.get(6) == null;
        assert "Five".equals(ttlCache.get(5));
        assert "Seven".equals(ttlCache.get(7));
    }

    /**
     * After entries have expired, the entry set must appear empty.
     */
//     @Test
//     void testEntrySetAfterExpiration() throws InterruptedException {
//         ttlCache = new TTLCache<>(200L, -1, 50L);
//         ttlCache.put(1, "A");
//         ttlCache.put(2, "B");
//         assert ttlCache.entrySet().size() == 2;
//         TimeUnit.MILLISECONDS.sleep(300);
//         assert ttlCache.entrySet().size() == 0;
//         assert ttlCache.isEmpty();
//     }

    /**
     * The entry set should be consistent with {@code Map#equals} semantics.
     */
    @Test
    void testEntrySetEqualsSemantics() {
        ttlCache.put(1, "One");
        ttlCache.put(2, "Two");
        Map<Integer, String> other = new HashMap<>();
        other.put(1, "One");
        other.put(2, "Two");
        assert ttlCache.entrySet().equals(other.entrySet());
        other.put(3, "Three");
        assert !ttlCache.entrySet().equals(other.entrySet());
    }

    // -----------------------------------------------------------------
    @Test
    void testEntrySetIsNonNullOnEmptyCache() {
        Set<Map.Entry<Integer, String>> set = ttlCache.entrySet();
        assert set != null;
        assert set instanceof Set;
    }

    @Test
    void testEntrySetEmptyWhenCacheEmpty() {
        assert ttlCache.isEmpty();
        Set<Map.Entry<Integer, String>> set = ttlCache.entrySet();
        assert set.size() == 0;
        assert !set.iterator().hasNext();
    }

    @Test
    void testEntrySetContainsAllInsertedEntries() {
        ttlCache.put(11, "Eleven");
        ttlCache.put(22, "TwentyTwo");
        ttlCache.put(33, "ThirtyThree");
        Set<Map.Entry<Integer, String>> set = ttlCache.entrySet();
        assert set.size() == 3;
        Set<Map.Entry<Integer, String>> expected = new HashSet<>();
        expected.add(new AbstractMap.SimpleEntry<>(11, "Eleven"));
        expected.add(new AbstractMap.SimpleEntry<>(22, "TwentyTwo"));
        expected.add(new AbstractMap.SimpleEntry<>(33, "ThirtyThree"));
        assert set.containsAll(expected);
    }

    // -----------------------------------------------------------------
    @Test
    void testEntrySetReflectsCacheRemoval() {
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        ttlCache.put(3, "C");
        Set<Map.Entry<Integer, String>> set = ttlCache.entrySet();
        assert set.size() == 3;
        ttlCache.remove(2);
        assert set.size() == 2;
        assert !set.contains(new AbstractMap.SimpleEntry<>(2, "B"));
    }

    @Test
    void testIteratorRemoveReflectsInCache() {
        ttlCache.put(100, "Hundred");
        ttlCache.put(200, "TwoHundred");
        ttlCache.put(300, "ThreeHundred");
        Set<Map.Entry<Integer, String>> set = ttlCache.entrySet();
        Iterator<Map.Entry<Integer, String>> it = set.iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, String> e = it.next();
            if (e.getKey().equals(200)) {
                it.remove();
            }
        }
        assert ttlCache.size() == 2;
        assert ttlCache.get(200) == null;
    }

    // -----------------------------------------------------------------
//     @Test
//     void testEntrySetExcludesExpiredEntriesOnly() throws InterruptedException {
//         ttlCache = new TTLCache<>(100L, -1, 20L);
//         ttlCache.put(1, "short1");
//         ttlCache.put(2, "short2");
//         TTLCache<Integer, String> longTTLCache = new TTLCache<>(1000L, -1, 20L);
//         longTTLCache.put(3, "long");
//         ttlCache.putAll(longTTLCache);
//         TimeUnit.MILLISECONDS.sleep(150);
//         Set<Map.Entry<Integer, String>> set = ttlCache.entrySet();
//         assert set.size() == 1;
//         assert set.iterator().next().getKey().equals(3);
//     }

    // -----------------------------------------------------------------
    @Test
    void testEntrySetAddUnsupported() {
        ttlCache.put(1, "One");
        Set<Map.Entry<Integer, String>> set = ttlCache.entrySet();
        AbstractMap.SimpleEntry<Integer, String> newEntry = new AbstractMap.SimpleEntry<>(2, "Two");
        try {
            set.add(newEntry);
            assert false : "add should have thrown";
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    void testEntrySetAddAllUnsupported() {
        ttlCache.put(1, "One");
        Set<Map.Entry<Integer, String>> set = ttlCache.entrySet();
        Collection<Map.Entry<Integer, String>> coll = Collections.singleton(new AbstractMap.SimpleEntry<>(2, "Two"));
        try {
            set.addAll(coll);
            assert false : "addAll should have thrown";
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    void testEntrySetClearEmptiesCache() {
        ttlCache.put(10, "Ten");
        ttlCache.put(20, "Twenty");
        ttlCache.put(30, "Thirty");
        Set<Map.Entry<Integer, String>> set = ttlCache.entrySet();
        assert !set.isEmpty();
        set.clear();
        assert set.isEmpty();
        assert ttlCache.size() == 0;
        assert ttlCache.isEmpty();
    }

    // -----------------------------------------------------------------
    @Test
    void testIteratorEntriesMatchCacheContents() {
        ttlCache.put(5, "Five");
        ttlCache.put(6, "Six");
        ttlCache.put(7, "Seven");
        Set<Map.Entry<Integer, String>> set = ttlCache.entrySet();
        for (Map.Entry<Integer, String> e : set) {
            assert Objects.equals(ttlCache.get(e.getKey()), e.getValue());
        }
    }

    @Test
    void testIteratorHasNextAndNextAfterExhaustion() {
        ttlCache.put(1, "One");
        ttlCache.put(2, "Two");
        Iterator<Map.Entry<Integer, String>> it = ttlCache.entrySet().iterator();
        while (it.hasNext()) {
            it.next();
        }
        assert !it.hasNext();
        assert !it.hasNext();
        try {
            it.next();
            assert false : "next() after exhaustion should throw";
        } catch (NoSuchElementException ignored) {
        }
    }

    // -----------------------------------------------------------------
    @Test
    void testContainsEquivalentEntry() {
        ttlCache.put(42, "Answer");
        Set<Map.Entry<Integer, String>> set = ttlCache.entrySet();
        Map.Entry<Integer, String> equivalent = new AbstractMap.SimpleEntry<>(42, "Answer");
        assert set.contains(equivalent);
    }

    // -----------------------------------------------------------------
    @Test
    void testIteratorRemoveBeforeNextIllegalState() {
        ttlCache.put(1, "One");
        Iterator<Map.Entry<Integer, String>> it = ttlCache.entrySet().iterator();
        try {
            it.remove();
            assert false : "remove() before next() should throw";
        } catch (IllegalStateException ignored) {
        }
    }

    @Test
    void testIteratorRemoveCalledTwiceIllegalState() {
        ttlCache.put(1, "One");
        ttlCache.put(2, "Two");
        Iterator<Map.Entry<Integer, String>> it = ttlCache.entrySet().iterator();
        it.next();
        it.remove();
        try {
            it.remove();
            assert false : "second remove() should throw";
        } catch (IllegalStateException ignored) {
        }
    }

    // -----------------------------------------------------------------
    @Test
    void testEntrySetAddNullThrowsNPE() {
        Set<Map.Entry<Integer, String>> set = ttlCache.entrySet();
        try {
            set.add(null);
            assert false : "add(null) should throw";
        } catch (NullPointerException ignored) {
        }
    }

    @Test
    void testEntrySetAddAllNullThrowsNPE() {
        Set<Map.Entry<Integer, String>> set = ttlCache.entrySet();
        try {
            set.addAll(null);
            assert false : "addAll(null) should throw";
        } catch (NullPointerException ignored) {
        }
    }

    @Test
    void testEntrySetContainsNullThrowsNPE() {
        Set<Map.Entry<Integer, String>> set = ttlCache.entrySet();
        try {
            set.contains(null);
            assert false : "contains(null) should throw";
        } catch (NullPointerException ignored) {
        }
    }

    @Test
    void testEntrySetRemoveNullThrowsNPE() {
        Set<Map.Entry<Integer, String>> set = ttlCache.entrySet();
        try {
            set.remove(null);
            assert false : "remove(null) should throw";
        } catch (NullPointerException ignored) {
        }
    }

    @Test
    void testEntrySetToArrayNullThrowsNPE() {
        Set<Map.Entry<Integer, String>> set = ttlCache.entrySet();
        try {
            set.toArray((Object[]) null);
            assert false : "toArray(null) should throw";
        } catch (NullPointerException ignored) {
        }
    }

    // -----------------------------------------------------------------
    @Test
    void testContainsWithIncompatibleKeyThrowsClassCastException() {
        ttlCache.put(1, "One");
        Set<Map.Entry<Integer, String>> set = ttlCache.entrySet();
        Map.Entry<String, String> wrongKeyEntry = new AbstractMap.SimpleEntry<>("badKey", "One");
        try {
            set.contains(wrongKeyEntry);
            assert false : "contains with incompatible key should throw";
        } catch (ClassCastException ignored) {
        }
    }

    @Test
    void testRemoveWithIncompatibleValueThrowsClassCastException() {
        ttlCache.put(1, "One");
        Set<Map.Entry<Integer, String>> set = ttlCache.entrySet();
        Map.Entry<Integer, Integer> wrongValueEntry = new AbstractMap.SimpleEntry<>(1, 999);
        try {
            set.remove(wrongValueEntry);
            assert false : "remove with incompatible value should throw";
        } catch (ClassCastException ignored) {
        }
    }

    // -----------------------------------------------------------------
    @Test
    void testBulkAddUnsupportedOperation() {
        ttlCache.put(1, "One");
        Set<Map.Entry<Integer, String>> set = ttlCache.entrySet();
        Collection<Map.Entry<Integer, String>> coll = Collections.singleton(new AbstractMap.SimpleEntry<>(2, "Two"));
        try {
            set.addAll(coll);
            assert false : "addAll should throw";
        } catch (UnsupportedOperationException ignored) {
        }
    }

    /**
     * Convert the internal sentinel back to a real value (may be {@code null}).
     */
    @SuppressWarnings("unchecked")
    private static <T> T unmaskNull(Object o) {
        return (T) (o == NULL ? null : o);
    }

//     @Override
//     public MapConversions.V put(K key, V value) {
//         Objects.requireNonNull(key, "null keys are not supported");
//         long expire = System.currentTimeMillis() + ttlMillis;
//         ValueWrapper vw = new ValueWrapper(maskNull(value), expire);
//         ValueWrapper old = map.put(key, vw);
//         return old == null ? null : unmaskNull(old.value);
//     }

//     @Override
//     public MapConversions.V get(Object key) {
//         ValueWrapper vw = map.get(key);
//         if (vw == null) {
//             return null;
//         }
//         if (vw.isExpired()) {
//             map.remove(key, vw);
//             return null;
//         }
//         return unmaskNull(vw.value);
//     }

//     @Override
//     public MapConversions.V remove(Object key) {
//         ValueWrapper vw = map.remove(key);
//         return vw == null ? null : unmaskNull(vw.value);
//     }

    @Override
    public void clear() {
        map.clear();
    }

    @Override
    public int size() {
        purge();
        return map.size();
    }

    @Override
    public boolean isEmpty() {
        purge();
        return map.isEmpty();
    }

    @Override
    public boolean containsKey(Object key) {
        return get(key) != null;
    }

    @Override
    public boolean containsValue(Object value) {
        purge();
        for (ValueWrapper vw : map.values()) {
            if (!vw.isExpired() && Objects.equals(unmaskNull(vw.value), value)) {
                return true;
            }
        }
        return false;
    }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         Objects.requireNonNull(m, "putAll(null) is not allowed");
//         if (m instanceof TTLCache) {
//             // Preserve original expiration times when copying from another TTLCache
//             TTLCache<?, ?> src = (TTLCache<?, ?>) m;
//             for (Map.Entry<?, ?> e : src.map.entrySet()) {
//                 @SuppressWarnings("unchecked")
//                 K k = (K) e.getKey();
//                 @SuppressWarnings("unchecked")
//                 ValueWrapper vw = (ValueWrapper) e.getValue();
//                 if (!vw.isExpired()) {
//                     map.put(k, new ValueWrapper(vw.value, vw.expireAt));
//                 }
//             }
//         } else {
//             for (Map.Entry<? extends K, ? extends V> e : m.entrySet()) {
//                 put(e.getKey(), e.getValue());
//             }
//         }
//     }

//     @Override
//     public Set<K> keySet() {
//         purge();
//         return map.keySet();
//     }

//     @Override
//     public Collection<V> values() {
//         purge();
//         List<V> list = new ArrayList<>();
//         for (ValueWrapper vw : map.values()) {
//             if (!vw.isExpired()) {
//                 list.add(unmaskNull(vw.value));
//             }
//         }
//         return list;
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return new EntrySet();
//     }

    @Override
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof Map)) {
            return false;
        }
        Map<?, ?> m = (Map<?, ?>) o;
        return entrySet().equals(m.entrySet());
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