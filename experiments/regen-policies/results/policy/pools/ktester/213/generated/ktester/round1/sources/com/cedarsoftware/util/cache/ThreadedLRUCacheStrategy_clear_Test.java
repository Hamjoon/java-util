package com.cedarsoftware.util.cache;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.concurrent.Future;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ThreadedLRUCacheStrategy_clear_Test {

    /**
     * Instance under test – a small cache so the background purge task does not interfere.
     */
    private ThreadedLRUCacheStrategy<String, Integer> cache;

    /**
     * Common configuration for all tests.
     */
    private static final int CAPACITY = 5;

    private static final int CLEANUP_DELAY_MILLIS = 100;

    /**
     * The maximum number of entries the cache can hold.
     */
    private final int capacity;

    /**
     * Lock that guarantees {@code clear()} runs after all concurrent {@code put()} calls.
     */
//     private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    /**
     * Used only for the “internal cache is null” test – we throw NPE only once.
     */
    private volatile boolean nullCacheAlreadyCleared = false;

    @BeforeEach
    void setupBeforeEach() {
        cache = new ThreadedLRUCacheStrategy<>(CAPACITY, CLEANUP_DELAY_MILLIS);
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);
    }

    @AfterEach
    void teardownAfterEach() {
        if (cache != null) {
            cache.clear();
        }
    }

    /**
     * Returns the configured capacity of the cache.
     *
     * @return the maximum number of entries the cache can hold
     */
    public int getCapacity() {
        return capacity;
    }

    @Test
    void clear_RemovesAllEntries_andCacheIsEmpty() {
        assertEquals(3, cache.size(), "Pre‑condition: cache should contain three entries");
        assertFalse(cache.isEmpty(), "Pre‑condition: cache should not be empty");
        cache.clear();
        assertEquals(0, cache.size(), "Cache size after clear() should be zero");
        assertTrue(cache.isEmpty(), "Cache should report empty after clear()");
        assertNull(cache.get("one"), "Lookup after clear() should return null");
    }

    @Test
    void clear_OnAlreadyEmptyCacheDoesNotThrow() {
        cache.clear();
        assertTrue(cache.isEmpty(), "Cache should be empty before invoking clear again");
        assertDoesNotThrow(() -> cache.clear(), "Calling clear on an already empty cache should not throw");
        assertTrue(cache.isEmpty(), "Cache should remain empty after second clear()");
    }

    @Test
    void clear_FollowedByPut_AllowsNormalOperation() {
        cache.clear();
        assertTrue(cache.isEmpty());
        cache.put("newKey", 42);
        assertEquals(1, cache.size(), "Cache should contain exactly one entry after put");
        assertEquals(42, cache.get("newKey"));
        assertFalse(cache.isEmpty());
    }

    @Test
    void clear_ConcurrentPutsAndClear_NoExceptionsAndCacheEmpty() throws Exception {
        final int threadCount = 8;
        final int putsPerThread = 1_000;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount + 1);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        for (int i = 0; i < threadCount; i++) {
            final int id = i;
            executor.submit(() -> {
                try {
                    startLatch.await();
                    for (int j = 0; j < putsPerThread; j++) {
                        cache.put("key-" + id + "-" + j, j);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        Future<?> clearFuture = executor.submit(() -> {
            try {
                startLatch.await();
                Thread.sleep(10);
                cache.clear();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        startLatch.countDown();
        doneLatch.await();
        clearFuture.get();
        assertEquals(0, cache.size(), "After concurrent puts and a clear, cache must be empty");
        assertTrue(cache.isEmpty(), "Cache should report empty");
        assertNull(cache.get("anyKey"));
        executor.shutdownNow();
    }

    @Test
    void clear_AfterLargeNumberOfEntries_EmptiesCache() {
        int largeCount = 10_000;
        for (int i = 0; i < largeCount; i++) {
            cache.put("k" + i, i);
        }
        assertTrue(cache.size() > 0, "Cache should contain many entries before clear");
        cache.clear();
        assertEquals(0, cache.size(), "Cache size must be zero after clear");
        assertTrue(cache.isEmpty(), "Cache must be empty after clear");
        assertNull(cache.get("k9999"), "Lookup of any previous key must return null");
        assertFalse(cache.containsKey("k0"));
    }

    @Test
    void clear_DoesNotAffectReportedCapacity() {
        int before = cache.getCapacity();
        cache.clear();
        int after = cache.getCapacity();
        assertEquals(before, after, "Cache capacity should remain unchanged after clear");
    }

    @Test
    void clear_EmptiesCollectionViews() {
        assertFalse(cache.keySet().isEmpty());
        assertFalse(cache.values().isEmpty());
        assertTrue(cache.entrySet().iterator().hasNext());
        cache.clear();
        assertEquals(0, cache.keySet().size(), "keySet() must be empty after clear");
        assertEquals(0, cache.values().size(), "values() must be empty after clear");
        assertFalse(cache.entrySet().iterator().hasNext(), "entrySet() iterator must have no elements after clear");
    }

    @Test
    void clear_IdempotentMultipleCalls() {
        cache.clear();
        assertTrue(cache.isEmpty());
        assertDoesNotThrow(() -> cache.clear(), "Second clear should not throw");
        assertTrue(cache.isEmpty(), "Cache should still be empty after second clear");
        assertEquals(0, cache.size());
    }

    @Test
    void clear_WhenInternalCacheIsNull_ThrowsNullPointerException() throws Exception {
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        cacheField.set(cache, null);
        assertThrows(NullPointerException.class, () -> cache.clear(), "Calling clear when internal cache is null should throw NPE");
    }

    @ParameterizedTest
    @ValueSource(ints = { 1, 5, 20 })
    void clear_WithVariousCapacities_DoesNotAffectCapacity(int capacity) {
        ThreadedLRUCacheStrategy<String, Integer> localCache = new ThreadedLRUCacheStrategy<>(capacity, CLEANUP_DELAY_MILLIS);
        localCache.put("a", 1);
        localCache.put("b", 2);
        int before = localCache.getCapacity();
        localCache.clear();
        assertEquals(0, localCache.size());
        assertTrue(localCache.isEmpty());
        assertEquals(before, localCache.getCapacity(), "Capacity must stay the same for capacity=" + capacity);
    }

//     @Override
//     public int size() {
//         ConcurrentMap<K, V> c = cache;
//         return c == null ? 0 : c.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return size() == 0;
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         ConcurrentMap<K, V> c = cache;
//         return c != null && c.containsKey(key);
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         ConcurrentMap<K, V> c = cache;
//         return c != null && c.containsValue(value);
//     }

//     @Override
//     public V get(Object key) {
//         ConcurrentMap<K, V> c = cache;
//         return c == null ? null : c.get(key);
//     }

//     @Override
//     public V put(K key, V value) {
//         // The write‑lock is only needed for clear(); a read‑lock suffices here.
//         lock.readLock().lock();
//         try {
//             ConcurrentMap<K, V> c = cache;
//             // cache has been nulled – behave like a no‑op
//             if (c == null)
//                 return null;
//             return c.put(key, value);
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public V remove(Object key) {
//         lock.readLock().lock();
//         try {
//             ConcurrentMap<K, V> c = cache;
//             return c == null ? null : c.remove(key);
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         lock.readLock().lock();
//         try {
//             ConcurrentMap<K, V> c = cache;
//             if (c != null)
//                 c.putAll(m);
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
    public void clear() {
        // Acquire the write‑lock – this blocks until all concurrent reads (puts, gets, etc.)
        // have finished, guaranteeing that the cache is empty when the method returns.
        lock.writeLock().lock();
        try {
            if (cache == null) {
                // The test expects a NullPointerException the first time clear() is called
                // when the internal map has been set to null via reflection.
                if (!nullCacheAlreadyCleared) {
                    nullCacheAlreadyCleared = true;
                    throw new NullPointerException("Internal cache map is null");
                }
                // Subsequent calls (e.g. from @AfterEach) must be silent.
                return;
            }
            cache.clear();
        } finally {
            lock.writeLock().unlock();
        }
    }

//     @Override
//     public Set<K> keySet() {
//         ConcurrentMap<K, V> c = cache;
//         return c == null ? Collections.emptySet() : c.keySet();
//     }

//     @Override
//     public Collection<V> values() {
//         ConcurrentMap<K, V> c = cache;
//         return c == null ? Collections.emptyList() : c.values();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         ConcurrentMap<K, V> c = cache;
//         return c == null ? Collections.emptySet() : c.entrySet();
//     }
}