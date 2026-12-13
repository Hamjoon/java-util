package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

class ThreadedLRUCacheStrategy_clear_Test {

    private ThreadedLRUCacheStrategy<String, String> cache;

    @BeforeEach
    void setupBeforeEach() {
        // capacity = 5, cleanupDelayMillis = 100 (reasonable defaults for the test)
        cache = new ThreadedLRUCacheStrategy<>(5, 100);
        // Populate the cache with a few entries to verify that clear() actually removes them
        cache.put("one", "1");
        cache.put("two", "2");
        cache.put("three", "3");
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure each test leaves the cache in a clean state
        if (cache != null) {
            cache.clear();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared scheduler used by ThreadedLRUCacheStrategy
        ThreadedLRUCacheStrategy.shutdown();
    }

//     private void injectMockMapAndExpectException(Class<? extends Throwable> expected) throws Exception {
//         @SuppressWarnings("unchecked")
//         ConcurrentMap<Object, Object> mockMap = mock(ConcurrentMap.class);
//         // Configure the mock to throw the requested exception when clear() is invoked.
//         doThrow(expected.getDeclaredConstructor(String.class).newInstance("Injected exception")).when(mockMap).clear();
//         // Replace the private field `cache` with the mock.
//         Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
//         cacheField.setAccessible(true);
//         cacheField.set(cache, mockMap);
//         // Verify propagation.
//         assertThrows(expected, () -> cache.clear(), "clear() should propagate " + expected.getSimpleName());
//     }

    @Test
    void testClearEmptiesCache() {
        // Pre‑condition: cache should contain the entries added in setupBeforeEach()
        assertEquals(3, cache.size(), "Cache should contain three entries before clear()");
        assertFalse(cache.isEmpty(), "Cache should not be empty before clear()");
        // Invoke the method under test
        cache.clear();
        // Verify that the cache is now empty
        assertTrue(cache.isEmpty(), "Cache should be empty after clear()");
        assertEquals(0, cache.size(), "Cache size should be zero after clear()");
        // Accessing any previously stored key should now return null
        assertNull(cache.get("one"), "Getting a removed key should return null");
        assertNull(cache.get("two"), "Getting a removed key should return null");
        assertNull(cache.get("three"), "Getting a removed key should return null");
    }

    @Test
    void testClearOnAlreadyEmptyCache() {
        // make it empty first
        cache.clear();
        assertTrue(cache.isEmpty(), "Cache should be empty before second clear()");
        assertDoesNotThrow(() -> cache.clear(), "Calling clear() on an empty cache must not throw");
        assertTrue(cache.isEmpty(), "Cache should remain empty after clear()");
        assertEquals(0, cache.size());
    }

    @Test
    void testPostClearSinglePut() {
        cache.clear();
        assertTrue(cache.isEmpty());
        cache.put("newKey", "newValue");
        assertEquals(1, cache.size());
        assertFalse(cache.isEmpty());
        assertEquals("newValue", cache.get("newKey"));
    }

    @Test
    void testPostClearMultiplePuts() {
        cache.clear();
        assertTrue(cache.isEmpty());
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        cache.put("k3", "v3");
        assertEquals(3, cache.size());
        assertFalse(cache.isEmpty());
        List<String> retrieved = new ArrayList<>();
        retrieved.add(cache.get("k1"));
        retrieved.add(cache.get("k2"));
        retrieved.add(cache.get("k3"));
        assertIterableEquals(List.of("v1", "v2", "v3"), retrieved);
    }

    @Test
    void testConcurrentClears() throws InterruptedException {
        int threadCount = 10;
        ExecutorService exec = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        for (int i = 0; i < threadCount; i++) {
            exec.submit(() -> {
                try {
                    // synchronize start
                    startLatch.await();
                    cache.clear();
                } catch (Exception e) {
                    fail("Exception in concurrent clear thread: " + e);
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // Release all threads at once
        startLatch.countDown();
        // Wait for all to finish
        assertTrue(doneLatch.await(2, TimeUnit.SECONDS), "All clear threads should finish quickly");
        exec.shutdownNow();
        // Verify final state
        assertTrue(cache.isEmpty(), "Cache must be empty after concurrent clears");
        assertEquals(0, cache.size());
    }

    @Test
    void testConcurrentClearsDuringContinuousPuts() throws InterruptedException {
        // Thread that continuously puts entries
        Runnable putter = () -> {
            int i = 0;
            while (!Thread.currentThread().isInterrupted()) {
                cache.put("key-" + i, "value-" + i);
                i++;
                // small pause to avoid starving clear threads
                try {
                    Thread.sleep(1);
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                }
            }
        };
        // Threads that repeatedly call clear()
        Runnable clearer = () -> {
            while (!Thread.currentThread().isInterrupted()) {
                cache.clear();
                try {
                    Thread.sleep(2);
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                }
            }
        };
        ExecutorService exec = Executors.newFixedThreadPool(4);
        Future<?> putFuture = exec.submit(putter);
        List<Future<?>> clearFutures = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            clearFutures.add(exec.submit(clearer));
        }
        // Let the threads run for a short period
        Thread.sleep(200);
        // Stop all threads
        putFuture.cancel(true);
        clearFutures.forEach(f -> f.cancel(true));
        exec.shutdownNow();
        exec.awaitTermination(2, TimeUnit.SECONDS);
        // After the chaos the cache must be empty and no exception should have escaped
        assertTrue(cache.isEmpty(), "Cache should be empty after concurrent clears and puts");
        assertEquals(0, cache.size());
    }

    @Test
    void testClearAfterLargeInsert() {
        // Insert 10 000 distinct entries
        int largeCount = 10_000;
        for (int i = 0; i < largeCount; i++) {
            cache.put("k" + i, "v" + i);
        }
        assertEquals(largeCount, cache.size(), "Cache should contain 10 000 entries before clear()");
        assertFalse(cache.isEmpty());
        cache.clear();
        assertEquals(0, cache.size(), "Cache size must be zero after clear()");
        assertTrue(cache.isEmpty(), "Cache must be empty after clear()");
        assertNull(cache.get("k1234"), "Sample get after clear should return null");
    }

    @Test
    void testClearAfterKeyOverwrites() {
        // start from empty for clarity
        cache.clear();
        cache.put("key", "v1");
        cache.put("key", "v2");
        cache.put("key", "finalValue");
        assertEquals(1, cache.size(), "Only one entry should exist before clear()");
        assertEquals("finalValue", cache.get("key"));
        cache.clear();
        assertEquals(0, cache.size());
        assertTrue(cache.isEmpty());
        assertNull(cache.get("key"));
    }

    @Test
    void testClearWhenInternalMapIsNull() throws Exception {
        // Use reflection to set the private final field `cache` to null.
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        cacheField.set(cache, null);
        // The clear() implementation will dereference the null field and throw NPE.
        assertThrows(NullPointerException.class, () -> cache.clear(), "Calling clear() when internal map is null must throw NPE");
    }

    @Test
    void testClearPropagatesUnsupportedOperationException() throws Exception {
        injectMockMapAndExpectException(UnsupportedOperationException.class);
    }

    @Test
    void testClearPropagatesRuntimeException() throws Exception {
        injectMockMapAndExpectException(RuntimeException.class);
    }

    @Test
    void testClearPropagatesSecurityException() throws Exception {
        injectMockMapAndExpectException(SecurityException.class);
    }

    @Test
    void testClearDuringPotentialBackgroundEviction() {
        // Fill the cache beyond its capacity to trigger eviction in the background.
        for (int i = 0; i < 20; i++) {
            cache.put("k" + i, "v" + i);
        }
        // At this point a scheduled cleanup may be pending; invoke clear().
        assertDoesNotThrow(() -> cache.clear(), "clear() must be safe even if cleanup task runs concurrently");
        assertTrue(cache.isEmpty(), "Cache should be empty after clear()");
    }
}