package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.Lock;

@ExtendWith(MockitoExtension.class)
class LockingLRUCacheStrategy_values_Test {

    private LockingLRUCacheStrategy<Integer, String> cache;

    @BeforeEach
    void setupBeforeEach() {
        // default capacity – individual tests can replace the instance if they need a different size
        cache = new LockingLRUCacheStrategy<>(3);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the cache to ensure isolation between tests
        cache.clear();
    }

    @Test
    void valuesReturnsAllValuesInInsertionOrder() {
        // given
        cache.put(1, "a");
        cache.put(2, "b");
        cache.put(3, "c");
        // when
        Collection<String> values = cache.values();
        // then
        assertEquals(3, values.size(), "values() should report the correct size");
        // Verify iteration order matches insertion order
        Iterator<String> it = values.iterator();
        assertEquals("a", it.next());
        assertEquals("b", it.next());
        assertEquals("c", it.next());
        assertFalse(it.hasNext(), "No more elements should be present");
    }

    @Test
    void valuesReflectsEvictionWhenCapacityIsExceeded() {
        // given a cache with capacity 2
        cache = new LockingLRUCacheStrategy<>(2);
        cache.put(1, "first");
        cache.put(2, "second");
        // this put should cause eviction of the least‑recently‑used entry ("first")
        cache.put(3, "third");
        // when
        Collection<String> values = cache.values();
        // then
        assertEquals(2, values.size(), "Cache should contain only two elements after eviction");
        // order: LRU -> MRU
        List<String> expected = List.of("second", "third");
        assertIterableEquals(expected, values, "values() should reflect the current cache contents in order");
    }

    @Test
    void valuesDoesNotModifyCacheState() {
        // given
        cache.put(10, "x");
        cache.put(20, "y");
        // when
        Collection<String> firstCall = cache.values();
        Collection<String> secondCall = cache.values();
        // then
        assertEquals(firstCall, secondCall, "Repeated calls to values() must return equal collections");
        assertEquals(2, cache.size(), "Cache size must remain unchanged after calling values()");
    }

    @Test
    void emptyCacheReturnsEmptyCollection() {
        // Cache is freshly created and contains no entries
        Collection<String> values = cache.values();
        assertTrue(values.isEmpty(), "When the cache is empty, values() should return an empty collection");
    }

    @Test
    void singleEntryReturnsExactlyThatValue() {
        cache.put(100, "single");
        Collection<String> values = cache.values();
        assertEquals(1, values.size());
        assertEquals("single", values.iterator().next());
    }

    @Test
    void multipleEntriesPreserveInsertionOrder() {
        cache.put(1, "x");
        cache.put(2, "y");
        cache.put(3, "z");
        Collection<String> values = cache.values();
        List<String> expected = List.of("x", "y", "z");
        assertIterableEquals(expected, values);
    }

    @Test
    void lockIsReleasedEvenIfExceptionWouldOccur() throws Exception {
        // Use reflection to obtain the private lock field
        Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        Lock internalLock = (Lock) lockField.get(cache);
        // Call values() – it should acquire and then release the lock
        cache.values();
        // After values() returns, we must be able to acquire the lock again
        assertTrue(internalLock.tryLock(), "Lock should be free after values() completes");
        // Clean up: unlock the lock we just acquired for the assertion
        internalLock.unlock();
    }

    @Test
    void returnedCollectionIsIndependentFromCache() {
        cache.put(1, "one");
        cache.put(2, "two");
        Collection<String> values = cache.values();
        // Attempt to modify the returned collection
        assertThrows(UnsupportedOperationException.class, () -> {
            // The collection returned by values() is from a freshly created LinkedHashMap,
            // but the Map's values view is not modifiable (remove not supported)
            values.remove("one");
        });
        // Ensure cache state is unchanged
        assertEquals(2, cache.size());
    }

    @Test
    void nullValueEntryIsReturned() {
        cache.put(42, null);
        Collection<String> values = cache.values();
        assertEquals(1, values.size());
        assertTrue(values.contains(null), "Collection should contain the null value");
    }

    @Test
    void overwriteExistingKeyUpdatesValuePreservingOrder() {
        cache.put(5, "first");
        // overwrite same key
        cache.put(5, "second");
        Collection<String> values = cache.values();
        assertEquals(1, values.size());
        assertEquals("second", values.iterator().next(), "Value should be updated to the latest one");
    }

    @Test
    void evictionOrderAfterCapacityExceeded() {
        cache = new LockingLRUCacheStrategy<>(3);
        cache.put(1, "10");
        cache.put(2, "20");
        cache.put(3, "30");
        // should evict key 1
        cache.put(4, "40");
        Collection<String> values = cache.values();
        List<String> expected = List.of("20", "30", "40");
        assertIterableEquals(expected, values);
    }

    @Test
    void snapshotIsolationAfterCacheMutation() {
        cache.put(1, "x");
        cache.put(2, "y");
        Collection<String> snapshot = cache.values();
        // Mutate the cache after obtaining the snapshot
        cache.put(3, "z");
        // Snapshot must remain unchanged
        List<String> expected = List.of("x", "y");
        assertIterableEquals(expected, snapshot);
        // Ensure cache now contains three entries
        assertEquals(3, cache.size());
    }

    @Test
    void removalImpactOnValuesCollection() {
        cache.put(1, "100");
        cache.put(2, "200");
        cache.remove(1);
        Collection<String> values = cache.values();
        assertEquals(1, values.size());
        assertEquals("200", values.iterator().next());
    }

    @Test
    void concurrentCallsToValuesDoNotDeadlockAndReturnSameSnapshot() throws Exception {
        // Populate cache
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
        List<String> expected = List.of("one", "two", "three");
        int threadCount = 5;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        List<Collection<String>> results = Collections.synchronizedList(new ArrayList<>());
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    // wait for all threads to be ready
                    startLatch.await();
                    Collection<String> vals = cache.values();
                    results.add(vals);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // Release all threads simultaneously
        startLatch.countDown();
        // Wait for completion (with timeout to detect deadlock)
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "Threads should finish without deadlock");
        // Verify each thread received the same snapshot
        for (Collection<String> col : results) {
            assertIterableEquals(expected, col);
        }
        executor.shutdownNow();
    }

    @Test
    void nullHeadReferenceThrowsNullPointerException() throws Exception {
        // Populate cache with at least one entry
        cache.put(1, "value");
        // Use reflection to set the private 'head' field to null
        Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
        headField.setAccessible(true);
        headField.set(cache, null);
        // Expect NPE when values() tries to dereference head.next
        assertThrows(NullPointerException.class, () -> cache.values(), "When internal head is null, values() should throw NullPointerException");
    }
}
