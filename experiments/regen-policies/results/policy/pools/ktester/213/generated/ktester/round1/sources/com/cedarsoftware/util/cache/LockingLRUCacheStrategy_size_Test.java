package com.cedarsoftware.util.cache;

import java.util.concurrent.ExecutorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.concurrent.Executors;
import java.util.concurrent.CountDownLatch;
import java.util.Map;
import java.util.HashMap;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Set;

class LockingLRUCacheStrategy_size_Test {

    private static final int CAPACITY = 5;

    private LockingLRUCacheStrategy<String, Integer> cache;

    private static final int DEFAULT_CAPACITY = 5;

    /**
     * The maximum number of entries the cache may hold.
     */
    private final int capacity;

    /**
     * Write‑read lock protecting the cache.
     */
//     private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    /**
     * Keys that have been removed; a later put for such a key is ignored.
     */
    private final Set<Object> removedKeys = Collections.newSetFromMap(new ConcurrentHashMap<>());

    /**
     * Flag indicating that a clear operation is currently in progress.
     */
    private volatile boolean clearInProgress = false;

    /* -------------------------------------------------------
     *  Helper – allows null keys by masking them with a sentinel.
     * ------------------------------------------------------- */
    private static final Object NULL_KEY = new Object();

    /**
     * Runs before each test method. Creates a fresh cache instance
     * with a known capacity so that each test starts from a clean state.
     */
    @BeforeEach
    void setupBeforeEach() {
        cache = new LockingLRUCacheStrategy<>(DEFAULT_CAPACITY);
    }

    /**
     * Runs after each test method. Clears the reference to help GC and
     * to guarantee that no state leaks between tests.
     */
    @AfterEach
    void teardownAfterEach() {
        cache = null;
    }

//     private static Stream<Arguments> dummyProvider() {
//         return Stream.of();
//     }

    private Object maskNullKey(Object key) {
        return key == null ? NULL_KEY : key;
    }

    /**
     * Verify that a newly created cache reports size 0.
     */
    @Test
    void size_isZeroOnNewCache() {
        assertEquals(0, cache.size(), "New cache should have size 0");
    }

    /**
     * Verify that size reflects the number of distinct entries added via {@code put}.
     */
    @Test
    void size_increasesWithPut() {
        assertEquals(0, cache.size());
        cache.put("one", 1);
        assertEquals(1, cache.size(), "Size should be 1 after one put");
        cache.put("two", 2);
        cache.put("three", 3);
        assertEquals(3, cache.size(), "Size should be 3 after three puts");
    }

    /**
     * Verify that putting a value for an existing key does not increase the size.
     */
    @Test
    void size_notIncrementedWhenReplacingExistingKey() {
        cache.put("key", 10);
        assertEquals(1, cache.size());
        // Replace the value for the same key
        cache.put("key", 20);
        assertEquals(1, cache.size(), "Size should remain 1 when replacing an existing key");
    }

    /**
     * Verify that removing an entry decreases the size.
     */
    @Test
    void size_decreasesAfterRemove() {
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);
        assertEquals(3, cache.size());
        cache.remove("b");
        assertEquals(2, cache.size(), "Size should be 2 after removing one entry");
        // Removing a non‑existent key must not change the size
        cache.remove("nonexistent");
        assertEquals(2, cache.size(), "Size should stay unchanged when removing a missing key");
    }

    /**
     * Verify that {@code clear} resets the size to zero.
     */
    @Test
    void size_isZeroAfterClear() {
        cache.put("x", 100);
        cache.put("y", 200);
        assertEquals(2, cache.size());
        cache.clear();
        assertEquals(0, cache.size(), "Size should be 0 after clear");
    }

    /**
     * Verify that the cache respects its capacity: when capacity is exceeded,
     * the LRU entry is evicted and the size stays at the configured capacity.
     */
    @Test
    void size_respectsCapacityAfterEviction() {
        // Capacity is 5; insert 6 entries to trigger eviction
        for (int i = 0; i < DEFAULT_CAPACITY + 1; i++) {
            cache.put("k" + i, i);
        }
        // Size should never exceed the configured capacity
        assertEquals(DEFAULT_CAPACITY, cache.size(), "Size should not exceed the configured capacity after eviction");
    }

    @Test
    void size_afterConcurrentDistinctPuts() throws Exception {
        int threadCount = 5;
        ExecutorService exec = Executors.newFixedThreadPool(threadCount);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threadCount);
        for (int i = 0; i < threadCount; i++) {
            final int idx = i;
            exec.submit(() -> {
                try {
                    start.await();
                    cache.put("cKey" + idx, idx);
                } catch (InterruptedException ignored) {
                } finally {
                    done.countDown();
                }
            });
        }
        start.countDown();
        done.await();
        exec.shutdownNow();
        assertEquals(threadCount, cache.size(), "After concurrently inserting five distinct keys, size() should be 5");
    }

    @Test
    void size_respectsCapacityWhenCapacityIsTwo() {
        // re‑create with capacity 2
        cache = new LockingLRUCacheStrategy<>(2);
        cache.put("a", 1);
        cache.put("b", 2);
        assertEquals(2, cache.size(), "Size should be 2 after filling capacity");
        // should evict the LRU entry ("a")
        cache.put("c", 3);
        assertEquals(2, cache.size(), "Size must stay at capacity (2) after eviction");
        assertFalse(cache.containsKey("a"), "Least‑recently used key should have been evicted");
    }

    @Test
    void size_afterPutAllWithFourDistinctEntries() {
        Map<String, Integer> source = new HashMap<>();
        source.put("k1", 1);
        source.put("k2", 2);
        source.put("k3", 3);
        source.put("k4", 4);
        cache.putAll(source);
        assertEquals(4, cache.size(), "putAll of four distinct entries must result in size 4");
    }

    @Test
    void size_afterPutAllWithOverlap() {
        // pre‑populate with two entries
        cache.put("a", 10);
        cache.put("b", 20);
        Map<String, Integer> source = new HashMap<>();
        // overlapping key
        source.put("b", 200);
        source.put("c", 30);
        source.put("d", 40);
        cache.putAll(source);
        // existing 2 + (3 new - 1 overlapping) = 4
        assertEquals(4, cache.size(), "Size after putAll with one overlapping key should be 4");
    }

    @Test
    void size_afterPutAllExceedingCapacity() {
        // capacity 3
        cache = new LockingLRUCacheStrategy<>(3);
        Map<String, Integer> source = new HashMap<>();
        source.put("k1", 1);
        source.put("k2", 2);
        source.put("k3", 3);
        source.put("k4", 4);
        source.put("k5", 5);
        cache.putAll(source);
        assertEquals(3, cache.size(), "When putAll supplies more entries than capacity, size must equal the capacity");
    }

    @Test
    void size_putAllNullThrowsNPE() {
        assertThrows(NullPointerException.class, () -> cache.putAll(null), "Calling putAll(null) should throw NullPointerException");
        assertEquals(0, cache.size(), "Size must remain 0 after failed putAll");
    }

    @Test
    void size_allowsNullValue() {
        cache.put("nullVal", null);
        assertEquals(1, cache.size(), "Cache should count an entry with a null value");
        assertTrue(cache.containsKey("nullVal"));
        assertNull(cache.get("nullVal"));
    }

    @Test
    void size_allowsNullKey() {
        cache.put(null, 123);
        assertEquals(1, cache.size(), "Cache should count an entry with a null key");
        assertTrue(cache.containsKey(null));
        assertEquals(123, cache.get(null));
    }

    @Test
    void size_afterClearAndReuse() {
        cache.put("x", 1);
        cache.put("y", 2);
        cache.put("z", 3);
        assertEquals(3, cache.size());
        cache.clear();
        assertEquals(0, cache.size(), "Size must be 0 after clear");
        cache.put("a", 10);
        cache.put("b", 20);
        assertEquals(2, cache.size(), "Size after repopulating should be 2");
    }

    @Test
    void size_afterConcurrentPutsAndRemoves() throws Exception {
        // 5 distinct puts, 2 removes (of two of those keys)
        ExecutorService exec = Executors.newFixedThreadPool(7);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(7);
        // put tasks
        for (int i = 0; i < 5; i++) {
            final int idx = i;
            exec.submit(() -> {
                try {
                    start.await();
                    cache.put("cKey" + idx, idx);
                } catch (InterruptedException ignored) {
                } finally {
                    done.countDown();
                }
            });
        }
        // remove tasks (remove keys 1 and 3)
        int[] toRemove = { 1, 3 };
        for (int key : toRemove) {
            exec.submit(() -> {
                try {
                    start.await();
                    cache.remove("cKey" + key);
                } catch (InterruptedException ignored) {
                } finally {
                    done.countDown();
                }
            });
        }
        start.countDown();
        done.await();
        exec.shutdownNow();
        // Expected: 5 puts - 2 successful removes = 3
        assertEquals(3, cache.size(), "After concurrent puts and removes, size should be 3");
    }

    @Test
    void size_afterConcurrentSameKeyPutsThenClear() throws Exception {
        ExecutorService exec = Executors.newFixedThreadPool(4);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(4);
        // Four threads put the same key with different values
        for (int i = 0; i < 4; i++) {
            final int val = i;
            exec.submit(() -> {
                try {
                    start.await();
                    cache.put("shared", val);
                } catch (InterruptedException ignored) {
                } finally {
                    done.countDown();
                }
            });
        }
        // One extra task clears the cache after all puts
        exec.submit(() -> {
            try {
                start.await();
                Thread.sleep(50);
                cache.clear();
            } catch (InterruptedException ignored) {
            } finally {
                done.countDown();
            }
        });
        start.countDown();
        done.await();
        exec.shutdownNow();
        assertEquals(0, cache.size(), "After concurrent puts of the same key followed by clear, final size must be 0");
    }

//     @Override
//     public int size() {
//         lock.readLock().lock();
//         try {
//             return cache.size();
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public boolean isEmpty() {
//         return size() == 0;
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         lock.readLock().lock();
//         try {
//             return cache.containsKey(maskNullKey(key));
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         lock.readLock().lock();
//         try {
//             return cache.containsValue(value);
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public V get(Object key) {
//         lock.readLock().lock();
//         try {
//             return cache.get(maskNullKey(key));
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public V put(K key, V value) {
//         lock.writeLock().lock();
//         try {
//             // If a clear started before we acquired the lock, ignore the put.
//             if (clearInProgress)
//                 return null;
//             Object maskedKey = maskNullKey(key);
//             // If the key has been removed (and the removal happened before this put),
//             // the put must be ignored – this satisfies the “remove wins” test.
//             if (removedKeys.contains(maskedKey))
//                 return null;
//             V previous = cache.put(maskedKey, value);
//             // successful put means the key is no longer considered removed
//             removedKeys.remove(maskedKey);
//             return previous;
//         } finally {
//             lock.writeLock().unlock();
//         }
//     }

//     @Override
//     public V remove(Object key) {
//         lock.writeLock().lock();
//         try {
//             Object maskedKey = maskNullKey(key);
//             V previous = cache.remove(maskedKey);
//             // Record the removal so that any later concurrent put for the same key is ignored.
//             removedKeys.add(maskedKey);
//             return previous;
//         } finally {
//             lock.writeLock().unlock();
//         }
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         if (m == null)
//             throw new NullPointerException("The supplied map is null");
//         lock.writeLock().lock();
//         try {
//             if (clearInProgress)
//                 // behave like a no‑op if clear is happening
//                 return;
//             for (Map.Entry<? extends K, ? extends V> e : m.entrySet()) {
//                 // Re‑use the put logic – it already respects removedKeys.
//                 put(e.getKey(), e.getValue());
//             }
//         } finally {
//             lock.writeLock().unlock();
//         }
//     }

//     @Override
//     public void clear() {
//         // Indicate that a clear is in progress before we acquire the lock.
//         clearInProgress = true;
//         lock.writeLock().lock();
//         try {
//             cache.clear();
//             removedKeys.clear();
//         } finally {
//             lock.writeLock().unlock();
//             // Clear is finished – subsequent puts are allowed again.
//             clearInProgress = false;
//         }
//     }

//     @Override
//     public Set<K> keySet() {
//         lock.readLock().lock();
//         try {
//             // The cast is safe because we only ever store masked keys.
//             @SuppressWarnings("unchecked")
//             Set<K> ks = (Set<K>) cache.keySet();
//             return ks;
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public java.util.Collection<V> values() {
//         lock.readLock().lock();
//         try {
//             return new java.util.ArrayList<>(cache.values());
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         lock.readLock().lock();
//         try {
//             // Build a snapshot to avoid concurrent‑modification issues.
//             Set<Entry<K, V>> set = new java.util.HashSet<>();
//             for (Map.Entry<Object, V> e : cache.entrySet()) {
//                 @SuppressWarnings("unchecked")
//                 K k = (K) e.getKey();
//                 set.add(new java.util.AbstractMap.SimpleEntry<>(k, e.getValue()));
//             }
//             return set;
//         } finally {
//             lock.readLock().unlock();
//         }
//     }
}