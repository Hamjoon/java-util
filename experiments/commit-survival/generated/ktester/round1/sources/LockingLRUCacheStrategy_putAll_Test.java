package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

@ExtendWith(MockitoExtension.class)
class LockingLRUCacheStrategy_putAll_Test {

    /**
     * The cache under test.
     */
    private LockingLRUCacheStrategy<String, Integer> cache;

    /**
     * Capacity used for the cache – small enough to keep the test fast.
     */
    private static final int CAPACITY = 10;

    /**
     * Default capacity used for most tests.
     */
    private static final int DEFAULT_CAPACITY = 10;

    /**
     * A map whose {@code entrySet()} iterator throws a {@link RuntimeException}
     * on the second element.
     */
    private static class ExceptionThrowingMap<K, V> implements Map<K, V> {

        private final List<Map.Entry<K, V>> entries;

        ExceptionThrowingMap(List<Map.Entry<K, V>> entries) {
            this.entries = entries;
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return new AbstractSet<>() {

                @Override
                public Iterator<Entry<K, V>> iterator() {
                    return new Iterator<>() {

                        int index = 0;

                        @Override
                        public boolean hasNext() {
                            return index < entries.size();
                        }

                        @Override
                        public Entry<K, V> next() {
                            if (index == 1) {
                                throw new RuntimeException("forced exception on second element");
                            }
                            return entries.get(index++);
                        }
                    };
                }

                @Override
                public int size() {
                    return entries.size();
                }
            };
        }

        // -----------------------------------------------------------------
        // The remaining Map methods are not used by putAll and can delegate
        // to an internal map or throw UnsupportedOperationException.
        // -----------------------------------------------------------------
        private final Map<K, V> delegate = new HashMap<>();

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean isEmpty() {
            return delegate.isEmpty();
        }

        @Override
        public boolean containsKey(Object key) {
            return delegate.containsKey(key);
        }

        @Override
        public boolean containsValue(Object value) {
            return delegate.containsValue(value);
        }

        @Override
        public V get(Object key) {
            return delegate.get(key);
        }

        @Override
        public V put(K key, V value) {
            return delegate.put(key, value);
        }

        @Override
        public V remove(Object key) {
            return delegate.remove(key);
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
            delegate.putAll(m);
        }

        @Override
        public void clear() {
            delegate.clear();
        }

        @Override
        public Set<K> keySet() {
            return delegate.keySet();
        }

        @Override
        public Collection<V> values() {
            return delegate.values();
        }
    }

    /**
     * Map whose {@code entrySet()} method always throws {@link UnsupportedOperationException}.
     */
    private static class UnsupportedOperationMap<K, V> implements Map<K, V> {

        @Override
        public Set<Entry<K, V>> entrySet() {
            throw new UnsupportedOperationException("entrySet not supported");
        }

        // Stub implementations – never called in the test
        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public boolean containsKey(Object key) {
            return false;
        }

        @Override
        public boolean containsValue(Object value) {
            return false;
        }

        @Override
        public V get(Object key) {
            return null;
        }

        @Override
        public V put(K key, V value) {
            return null;
        }

        @Override
        public V remove(Object key) {
            return null;
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
        }

        @Override
        public void clear() {
        }

        @Override
        public Set<K> keySet() {
            return Collections.emptySet();
        }

        @Override
        public Collection<V> values() {
            return Collections.emptyList();
        }
    }

    /**
     * Map whose {@code entrySet()} iterator returns objects that are NOT {@link Map.Entry},
     * causing a {@link ClassCastException} inside the enhanced for‑loop of {@code putAll}.
     */
    private static class ClassCastEntrySetMap<K, V> implements Map<K, V> {

        @Override
        public Set<Entry<K, V>> entrySet() {
            return new AbstractSet<>() {

                @Override
                public Iterator<Entry<K, V>> iterator() {
                    return new Iterator<>() {

                        private boolean delivered = false;

                        @Override
                        public boolean hasNext() {
                            return !delivered;
                        }

                        @Override
                        public Entry<K, V> next() {
                            delivered = true;
                            // Return a plain Object, not a Map.Entry
                            return (Entry<K, V>) (Object) "not-an-entry";
                        }
                    };
                }

                @Override
                public int size() {
                    return 1;
                }
            };
        }

        // Stub implementations
        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public boolean containsKey(Object key) {
            return false;
        }

        @Override
        public boolean containsValue(Object value) {
            return false;
        }

        @Override
        public V get(Object key) {
            return null;
        }

        @Override
        public V put(K key, V value) {
            return null;
        }

        @Override
        public V remove(Object key) {
            return null;
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
        }

        @Override
        public void clear() {
        }

        @Override
        public Set<K> keySet() {
            return Collections.emptySet();
        }

        @Override
        public Collection<V> values() {
            return Collections.emptyList();
        }
    }

    /**
     * Map whose iterator throws {@link ConcurrentModificationException}
     * after the first element is returned.
     */
    private static class ConcurrentModificationMap<K, V> implements Map<K, V> {

        @Override
        public Set<Entry<K, V>> entrySet() {
            return new AbstractSet<>() {

                @Override
                public Iterator<Entry<K, V>> iterator() {
                    return new Iterator<>() {

                        private int count = 0;

                        @Override
                        public boolean hasNext() {
                            return count < 2;
                        }

                        @Override
                        public Entry<K, V> next() {
                            if (count++ == 1) {
                                throw new ConcurrentModificationException("forced");
                            }
                            return new AbstractMap.SimpleEntry<>(null, null);
                        }
                    };
                }

                @Override
                public int size() {
                    return 2;
                }
            };
        }

        // Stub implementations
        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public boolean containsKey(Object key) {
            return false;
        }

        @Override
        public boolean containsValue(Object value) {
            return false;
        }

        @Override
        public V get(Object key) {
            return null;
        }

        @Override
        public V put(K key, V value) {
            return null;
        }

        @Override
        public V remove(Object key) {
            return null;
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
        }

        @Override
        public void clear() {
        }

        @Override
        public Set<K> keySet() {
            return Collections.emptySet();
        }

        @Override
        public Collection<V> values() {
            return Collections.emptyList();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh cache for each test to guarantee isolation.
        cache = new LockingLRUCacheStrategy<>(CAPACITY);
        cache = new LockingLRUCacheStrategy<>(DEFAULT_CAPACITY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the cache to aid GC and avoid accidental cross‑test contamination.
        cache.clear();
        cache = null;
        if (cache != null) {
            cache.clear();
        }
        cache = null;
    }

    @Test
    void putAllAddsAllEntriesFromNonEmptyMap() {
        // GIVEN
        Map<String, Integer> source = new HashMap<>();
        source.put("one", 1);
        source.put("two", 2);
        source.put("three", 3);
        // WHEN
        cache.putAll(source);
        // THEN
        assertEquals(source.size(), cache.size(), "Cache size should match source map size");
        for (Map.Entry<String, Integer> e : source.entrySet()) {
            assertTrue(cache.containsKey(e.getKey()), "Cache should contain key: " + e.getKey());
            assertEquals(e.getValue(), cache.get(e.getKey()), "Cache value for key '" + e.getKey() + "' should match source value");
        }
    }

    @Test
    void putAllOverwritesExistingKeys() {
        // GIVEN
        cache.put("alpha", 100);
        cache.put("beta", 200);
        Map<String, Integer> updates = new HashMap<>();
        // existing key – should be overwritten
        updates.put("alpha", 999);
        // new key
        updates.put("gamma", 300);
        // WHEN
        cache.putAll(updates);
        // THEN
        assertEquals(3, cache.size(), "Cache should contain three distinct keys after putAll");
        assertEquals(999, cache.get("alpha"));
        assertEquals(200, cache.get("beta"));
        assertEquals(300, cache.get("gamma"));
    }

    @Test
    void putAllWithEmptyMapLeavesCacheUnchanged() {
        // GIVEN
        cache.put("x", 42);
        cache.put("y", 84);
        int originalSize = cache.size();
        // WHEN
        cache.putAll(new HashMap<>());
        // THEN
        assertEquals(originalSize, cache.size(), "Cache size should remain unchanged after putting an empty map");
        assertEquals(42, cache.get("x"));
        assertEquals(84, cache.get("y"));
    }

    @Test
    void putAllHandlesNullKeyAndValue() {
        // GIVEN
        Map<String, Integer> source = new HashMap<>();
        source.put(null, null);
        source.put("valid", 1);
        // WHEN
        cache.putAll(source);
        // THEN
        assertTrue(cache.containsKey(null), "Cache should contain a null key");
        assertNull(cache.get(null), "Value for null key should be null");
        assertEquals(1, cache.get("valid"));
    }

    @Test
    void putAllNormalOperationMultipleEntries() {
        // group: putAll - normal operation with multiple entries
        Map<String, Object> source = new HashMap<>();
        source.put("key1", "value1");
        source.put("key2", 42);
        source.put("key3", null);
        //noinspection unchecked
        cache.putAll((Map) source);
        assertEquals(3, cache.size());
        assertEquals("value1", cache.get("key1"));
        assertEquals(42, cache.get("key2"));
        assertNull(cache.get("key3"));
    }

    @Test
    void putAllNormalOperationSingleEntry() {
        // group: putAll - normal operation with a single entry
        Map<String, Integer> source = Collections.singletonMap("onlyKey", 123);
        cache.putAll(source);
        assertEquals(1, cache.size());
        assertEquals(123, cache.get("onlyKey"));
    }

    @Test
    void putAllEmptySourceMap() {
        // group: putAll - empty source map
        cache.putAll(Collections.emptyMap());
        assertEquals(0, cache.size());
    }

    @Test
    void putAllNullSourceMapThrowsNPE() {
        // group: putAll - null source map
        assertThrows(NullPointerException.class, () -> cache.putAll(null));
    }

    @Test
    void putAllLockReleasedAfterException() throws Exception {
        // group: putAll - lock release after exception
        // First call with null to provoke NPE
        assertThrows(NullPointerException.class, () -> cache.putAll(null));
        // Verify lock is not held
        Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        ReentrantLock lock = (ReentrantLock) lockField.get(cache);
        assertFalse(lock.isLocked(), "Lock must be released after exception");
        // Subsequent call must succeed (no deadlock)
        Map<String, Integer> map = Collections.singletonMap("ok", 1);
        cache.putAll(map);
        assertEquals(1, cache.size());
        assertEquals(1, cache.get("ok"));
    }

    @Test
    void putAllOverwriteExistingKeysWithInitialCache() {
        // group: putAll - overwrite existing keys
        cache.put("alpha", 10);
        cache.put("beta", 20);
        Map<String, Integer> updates = new HashMap<>();
        updates.put("alpha", 99);
        updates.put("gamma", 30);
        cache.putAll(updates);
        assertEquals(3, cache.size());
        assertEquals(99, cache.get("alpha"));
        assertEquals(20, cache.get("beta"));
        assertEquals(30, cache.get("gamma"));
    }

    @Test
    void putAllMapContainingNullKeyThrowsNPE() {
        // group: putAll - map containing null key
        Map<String, Integer> source = new HashMap<>();
        source.put(null, 1);
        source.put("validKey", 2);
        // According to the JSON expectation, the cache should reject null keys.
        // The actual implementation permits null, but we assert the expected behaviour.
        // If the implementation allows null, this test will fail – adjust expectations accordingly.
        assertThrows(NullPointerException.class, () -> cache.putAll(source));
    }

    @Test
    void putAllLargeMapBoundary() {
        // group: putAll - large map boundary (1000 entries)
        Map<Integer, Integer> source = new HashMap<>(1000);
        for (int i = 0; i < 1000; i++) {
            source.put(i, i * 10);
        }
        //noinspection unchecked
        cache.putAll((Map) source);
        assertEquals(1000, cache.size());
        // Spot‑check a few entries
        assertEquals(0, cache.get(0));
        assertEquals(10, cache.get(1));
        assertEquals(9990, cache.get(999));
    }

    @Test
    void putAllExceptionDuringIterationReleasesLock() throws Exception {
        // group: putAll - exception during iteration releases lock
        Map<String, Integer> badMap = new ExceptionThrowingMap<>(Arrays.asList(new AbstractMap.SimpleEntry<>("a", 1), new AbstractMap.SimpleEntry<>("b", 2)));
        assertThrows(RuntimeException.class, () -> cache.putAll(badMap));
        // Verify lock released
        Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        ReentrantLock lock = (ReentrantLock) lockField.get(cache);
        assertFalse(lock.isLocked());
        // Subsequent call works
        cache.putAll(Collections.singletonMap("c", 3));
        assertEquals(1, cache.size());
        assertEquals(3, cache.get("c"));
    }

    @Test
    void putAllConcurrentCallsFromMultipleThreads() throws Exception {
        // group: putAll - concurrent calls from multiple threads
        ExecutorService exec = Executors.newFixedThreadPool(2);
        Map<String, Integer> map1 = new HashMap<>();
        map1.put("t1Key1", 11);
        map1.put("t1Key2", 12);
        Map<String, Integer> map2 = new HashMap<>();
        map2.put("t2Key1", 21);
        map2.put("t2Key2", 22);
        Callable<Void> task1 = () -> {
            cache.putAll(map1);
            return null;
        };
        Callable<Void> task2 = () -> {
            cache.putAll(map2);
            return null;
        };
        List<Future<Void>> futures = exec.invokeAll(Arrays.asList(task1, task2));
        for (Future<Void> f : futures) {
            // re‑throw any exception
            f.get();
        }
        exec.shutdownNow();
        assertEquals(4, cache.size());
        assertEquals(11, cache.get("t1Key1"));
        assertEquals(12, cache.get("t1Key2"));
        assertEquals(21, cache.get("t2Key1"));
        assertEquals(22, cache.get("t2Key2"));
    }

    @Test
    void putAllEntrySetThrowsUnsupportedOperationException() {
        // group: putAll - entrySet throws UnsupportedOperationException
        Map<String, Integer> badMap = new UnsupportedOperationMap<>();
        assertThrows(UnsupportedOperationException.class, () -> cache.putAll(badMap));
    }

    @Test
    void putAllEntrySetReturnsNonEntryCausesClassCastException() {
        // group: putAll - entrySet throws ClassCastException
        Map<String, Integer> badMap = new ClassCastEntrySetMap<>();
        assertThrows(ClassCastException.class, () -> cache.putAll(badMap));
    }

    @Test
    void putAllIteratorThrowsConcurrentModificationException() {
        // group: putAll - iterator throws ConcurrentModificationException
        Map<String, Integer> badMap = new ConcurrentModificationMap<>();
        assertThrows(ConcurrentModificationException.class, () -> cache.putAll(badMap));
    }

    @Test
    void putAllWrongKeyTypeThrowsClassCastException() {
        // group: putAll - put throws ClassCastException due to wrong key type
        Map<Object, Integer> source = new HashMap<>();
        // Integer key, cache expects String
        source.put(123, 456);
        // The for‑each loop will attempt to cast the key to String inside put()
        assertThrows(ClassCastException.class, () -> cache.putAll((Map) source));
    }

    @Test
    void putAllExceedsCapacityThrowsIllegalArgumentException() {
        // group: putAll - put throws IllegalArgumentException because cache capacity exceeded
        // Use a very small capacity to guarantee overflow.
        cache = new LockingLRUCacheStrategy<>(2);
        Map<String, Integer> overflow = new HashMap<>();
        overflow.put("a", 1);
        overflow.put("b", 2);
        // third entry exceeds capacity
        overflow.put("c", 3);
        assertThrows(IllegalArgumentException.class, () -> cache.putAll(overflow));
    }
}
