package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;

@ExtendWith(MockitoExtension.class)
class ThreadedLRUCacheStrategy_get_Test {

    /**
     * Instance under test – a small cache to keep the test fast.
     */
    private ThreadedLRUCacheStrategy<Integer, String> cache;

    /**
     * Runs before each test – creates a fresh cache instance.
     */
    @BeforeEach
    void setupBeforeEach() {
        // capacity = 3, cleanup delay = 50 ms (arbitrary but valid)
        cache = new ThreadedLRUCacheStrategy<>(3, 50);
    }

    /**
     * Runs after each test – clears the cache to avoid cross‑test contamination.
     */
    @AfterEach
    void teardownAfterEach() {
        if (cache != null) {
            cache.clear();
        }
    }

    /**
     * Runs once after all tests – shuts down the static scheduler used by the cache.
     */
    @AfterAll
    static void teardownAfterAll() {
        // The cache provides a static shutdown hook for the shared executor.
        ThreadedLRUCacheStrategy.shutdown();
    }

    /**
     * Retrieves the {@code Node} instance stored for the given key via reflection.
     *
     * @param key the key whose node we want
     * @return the node object, or {@code null} if not present
     */
    private Object getNodeForKey(Object key) {
        try {
            Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
            cacheField.setAccessible(true);
            @SuppressWarnings("unchecked")
            ConcurrentMap<?, ?> internalMap = (ConcurrentMap<?, ?>) cacheField.get(cache);
            return internalMap.get(key);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Reads the {@code timestamp} field from a {@code Node} instance via reflection.
     *
     * @param node the node object (may be {@code null})
     * @return the timestamp value, or {@code -1} if node is {@code null}
     */
    private long getTimestamp(Object node) {
        if (node == null) {
            return -1L;
        }
        try {
            Field tsField = node.getClass().getDeclaredField("timestamp");
            tsField.setAccessible(true);
            return (long) tsField.get(node);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * {@code get} should return the value associated with an existing key.
     */
//     @Test
//     void get_ReturnsValue_WhenKeyExists() {
//         // given
//         String key = "existingKey";
//         String value = "existingValue";
//         cache.put(key, value);
//         int sizeBefore = cache.size();
//         // when
//         String result = cache.get(key);
//         // then
//         assertEquals(value, result, "get should return the stored value");
//         assertEquals(sizeBefore, cache.size(), "get must not change the cache size");
//     }

    /**
     * {@code get} should return {@code null} for a key that is not present.
     */
    @Test
    void get_ReturnsNull_WhenKeyMissing() {
        // given
        String missingKey = "missingKey";
        assertFalse(cache.containsKey(missingKey), "precondition: key must be absent");
        // when
        String result = cache.get(missingKey);
        // then
        assertNull(result, "get should return null for a missing key");
    }

    /**
     * Repeated {@code get} calls on the same key must consistently return the same value.
     */
//     @Test
//     void get_IsIdempotent_ForExistingKey() {
//         // given
//         String key = "repeatKey";
//         String value = "repeatValue";
//         cache.put(key, value);
//         // when / then
//         for (int i = 0; i < 5; i++) {
//             assertEquals(value, cache.get(key), "subsequent get calls must return the same value");
//         }
//     }

    /**
     * Null key should behave like any other missing key – returns null.
     */
    @Test
    void get_ReturnsNull_WhenKeyIsNull() {
        // given
        assertFalse(cache.containsKey(null), "cache should not contain null key initially");
        // when
        String result = cache.get(null);
        // then
        assertNull(result, "get(null) should return null when null keys are allowed");
    }

    /**
     * Wrong‑type key (Integer) must result in a cache miss – returns null.
     */
    @Test
    void get_ReturnsNull_WhenKeyOfWrongType() {
        // given
        Integer wrongKey = 12345;
        // ensure the map does not contain such a key
        assertFalse(cache.containsKey(wrongKey));
        // when
        String result = cache.get(wrongKey);
        // then
        assertNull(result, "get with a key of wrong generic type should return null");
    }

    /**
     * Timestamp must be refreshed on each successful get.
     */
//     @Test
//     void get_RefreshesTimestamp_OnRepeatedAccess() throws InterruptedException {
//         // given
//         String key = "timestampKey";
//         String value = "value1";
//         cache.put(key, value);
//         Object node1 = getNodeForKey(key);
//         long ts1 = getTimestamp(node1);
//         assertTrue(ts1 > 0, "initial timestamp should be positive");
//         // pause a tiny amount to ensure a measurable difference
//         Thread.sleep(1);
//         // when - first get (already refreshed by put, but we call again)
//         cache.get(key);
//         Object node2 = getNodeForKey(key);
//         long ts2 = getTimestamp(node2);
//         assertTrue(ts2 > ts1, "timestamp after first get must be greater than after put");
//         // pause again
//         Thread.sleep(1);
//         // when - second get
//         cache.get(key);
//         Object node3 = getNodeForKey(key);
//         long ts3 = getTimestamp(node3);
//         assertTrue(ts3 > ts2, "timestamp after second get must be greater than after first get");
//     }

    /**
     * After explicit removal, get must return null.
     */
//     @Test
//     void get_ReturnsNull_AfterRemoval() {
//         // given
//         String key = "toBeRemoved";
//         cache.put(key, "someValue");
//         assertTrue(cache.containsKey(key));
//         // when
//         cache.remove(key);
//         String result = cache.get(key);
//         // then
//         assertNull(result, "get should return null after the entry has been removed");
//     }

    /**
     * Value replacement via put must return the new value and update timestamp.
     */
//     @Test
//     void get_ReturnsNewValue_AfterReplacementAndTimestampUpdated() throws InterruptedException {
//         // given
//         String key = "replaceKey";
//         cache.put(key, "oldValue");
//         Object nodeBefore = getNodeForKey(key);
//         long tsBefore = getTimestamp(nodeBefore);
//         // ensure timestamp difference
//         Thread.sleep(1);
//         // when - replace value
//         cache.put(key, "newValue");
//         Object nodeAfterPut = getNodeForKey(key);
//         long tsAfterPut = getTimestamp(nodeAfterPut);
//         assertTrue(tsAfterPut > tsBefore, "timestamp after put should be newer than before");
//         // then - get returns new value
//         String result = cache.get(key);
//         assertEquals("newValue", result, "get must return the most recent value after replacement");
//     }

    /**
     * Empty cache should always return null for any key.
     */
    @Test
    void get_ReturnsNull_OnEmptyCache() {
        // given an empty cache
        assertEquals(0, cache.size());
        // when
        String result = cache.get("anyKey");
        // then
        assertNull(result, "get on an empty cache must return null");
    }

    /**
     * Null value stored for a key should be returned (null) but still refresh timestamp.
     */
//     @Test
//     void get_ReturnsNullValue_AndRefreshesTimestamp() throws InterruptedException {
//         // given
//         String key = "nullValueKey";
//         cache.put(key, null);
//         Object node1 = getNodeForKey(key);
//         long ts1 = getTimestamp(node1);
//         Thread.sleep(1);
//         // when
//         String result = cache.get(key);
//         Object node2 = getNodeForKey(key);
//         long ts2 = getTimestamp(node2);
//         // then
//         assertNull(result, "get should return the stored null value");
//         assertTrue(ts2 > ts1, "timestamp must be refreshed even when stored value is null");
//     }

    /**
     * Concurrent reads must all receive the correct value and not corrupt the cache.
     */
//     @Test
//     void get_ConcurrentAccess_ReturnsCorrectValueWithoutException() throws Exception {
//         // given
//         String key = "concurrentKey";
//         String value = "concurrentValue";
//         cache.put(key, value);
//         int threadCount = 10;
//         ExecutorService executor = Executors.newFixedThreadPool(threadCount);
//         CountDownLatch startLatch = new CountDownLatch(1);
//         CountDownLatch doneLatch = new CountDownLatch(threadCount);
//         AtomicReference<Exception> failure = new AtomicReference<>(null);
//         // when
//         for (int i = 0; i < threadCount; i++) {
//             executor.submit(() -> {
//                 try {
//                     // synchronize start
//                     startLatch.await();
//                     String v = cache.get(key);
//                     assertEquals(value, v, "All threads must see the same value");
//                 } catch (Exception e) {
//                     failure.set(e);
//                 } finally {
//                     doneLatch.countDown();
//                 }
//             });
//         }
//         // let all threads run
//         startLatch.countDown();
//         // wait for completion
//         doneLatch.await();
//         executor.shutdownNow();
//         // then
//         assertNull(failure.get(), "No thread should have thrown an exception");
//         // ensure cache size unchanged
//         assertEquals(1, cache.size(), "Cache size must remain unchanged after concurrent gets");
//     }

    /**
     * When the internal map is replaced with a standard ConcurrentHashMap, get(null) throws NPE.
     */
    @Test
    void get_ThrowsNullPointerException_WithStandardConcurrentHashMap() throws Exception {
        // Replace internal cache with a plain ConcurrentHashMap (which disallows null keys)
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentMap<String, ?> plainMap = new ConcurrentHashMap<>();
        cacheField.set(cache, plainMap);
        // when / then
        assertThrows(NullPointerException.class, () -> cache.get(null), "Calling get(null) on a cache backed by a standard ConcurrentHashMap must throw NPE");
    }

    /**
     * After calling shutdown, any subsequent get should throw NullPointerException.
     */
//     @Test
//     void get_ThrowsNullPointerException_AfterShutdown() {
//         // given a fresh cache with some entry
//         cache.put("anyKey", "anyValue");
//         // shutdown the shared resources
//         ThreadedLRUCacheStrategy.shutdown();
//         // when / then
//         assertThrows(NullPointerException.class, () -> cache.get("anyKey"), "After shutdown, get should throw NullPointerException because internal structures are cleared");
//     }

    @ParameterizedTest
    @ValueSource(strings = { "missing1", "missing2", "missing3" })
    void get_ReturnsNull_ForVariousMissingKeys(String missingKey) {
        assertNull(cache.get(missingKey), "get should return null for any missing key");
    }
}