package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.RejectedExecutionException;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ThreadedLRUCacheStrategy_put_Test {

    /**
     * Cache instance used in the tests.
     */
    private ThreadedLRUCacheStrategy<String, String> cache;

    /**
     * The capacity is deliberately small so that we can trigger the eviction logic
     * with only a few {@code put} calls.
     */
    private static final int CAPACITY = 2;

    /**
     * The cleanup delay is not relevant for the immediate cleanup that {@code put}
     * triggers when the capacity is exceeded, but it must satisfy the constructor’s
     * validation rules.
     */
    private static final int CLEANUP_DELAY_MILLIS = 100;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh cache for every test to avoid cross‑test contamination.
        cache = new ThreadedLRUCacheStrategy<>(CAPACITY, CLEANUP_DELAY_MILLIS);
    }

    @AfterEach
    void teardownAfterEach() {
        if (cache != null) {
            cache.clear();
        }
        // reset the shared scheduler after each test to avoid cross‑test interference
        ThreadedLRUCacheStrategy.shutdown();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared scheduler used by all ThreadedLRUCacheStrategy instances.
        ThreadedLRUCacheStrategy.shutdown();
    }

    /**
     * Creates a fresh cache with the given capacity and populates it with the supplied entries.
     */
    private ThreadedLRUCacheStrategy<Object, Object> createCache(int capacity, List<Map.Entry<Object, Object>> initialEntries) {
        ThreadedLRUCacheStrategy<Object, Object> c = new ThreadedLRUCacheStrategy<>(capacity, CLEANUP_DELAY_MILLIS);
        if (initialEntries != null) {
            for (Map.Entry<Object, Object> e : initialEntries) {
                c.put(e.getKey(), e.getValue());
            }
        }
        return c;
    }

    /**
     * Returns a mutable map entry (used for building initial entry lists).
     */
    private static Map.Entry<Object, Object> entry(Object k, Object v) {
        return new AbstractMap.SimpleEntry<>(k, v);
    }

    /**
     * Uses reflection to replace the private {@code cache} field with the supplied value.
     */
    private void setInternalCache(ThreadedLRUCacheStrategy<?, ?> target, ConcurrentMap<?, ?> newMap) throws Exception {
        Field f = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        f.setAccessible(true);
        f.set(target, newMap);
    }

    /**
     * Retrieves the timestamp of the node that stores the supplied key.
     */
//     private long getNodeTimestamp(Object key) throws Exception {
//         ConcurrentMap<Object, Object> map = getInternalCache(cache);
//         Object node = map.get(key);
//         assertNotNull(node, "Node for key must exist");
//         Field ts = node.getClass().getDeclaredField("timestamp");
//         ts.setAccessible(true);
//         return (long) ts.get(node);
//     }

    private static Stream<Arguments> provideInsertNewKeyWithoutExceedingCapacity() {
        return Stream.of(Arguments.of(5, List.of(entry("X", 100), entry("Y", 200)), "Z", 300));
    }

    @Test
    @DisplayName("put returns null when the key is new and stores the entry")
    void putReturnsNullWhenKeyAbsent() {
        // given
        String key = "A";
        String value = "first";
        // when
        String returned = (String) cache.put(key, value);
        // then
        assertNull(returned, "put should return null for a new key");
        assertEquals(value, cache.get(key), "The value must be stored in the cache");
        assertEquals(1, cache.size(), "Cache size should reflect the inserted entry");
    }

    @Test
    @DisplayName("put returns the previous value when the key already exists")
    void putReturnsOldValueWhenKeyExists() {
        // given
        String key = "B";
        cache.put(key, "old");
        // when
        String returned = (String) cache.put(key, "new");
        // then
        assertEquals("old", returned, "put should return the previous value for an existing key");
        assertEquals("new", cache.get(key), "The value must be updated to the new one");
        assertEquals(1, cache.size(), "Cache size should remain unchanged after replacement");
    }

    @Test
    @DisplayName("put triggers immediate cleanup when capacity is exceeded")
    void putTriggersEvictionWhenCapacityExceeded() throws InterruptedException {
        // given: fill the cache up to its capacity
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        // when: inserting a third entry forces eviction
        cache.put("k3", "v3");
        // The cleanup may run asynchronously; give it a tiny window to finish.
        Thread.sleep(50);
        // then
        assertEquals(CAPACITY, cache.size(), "Cache size must not exceed the configured capacity after eviction");
        // The least‑recently‑used entry (k1) should have been evicted.
        assertNull(cache.get("k1"), "The LRU entry should have been removed");
        assertEquals("v2", cache.get("k2"), "Remaining entries must stay intact");
        assertEquals("v3", cache.get("k3"), "The newly added entry must be present");
    }

    /**
     * Uses reflection to read the private {@code cache} field (for assertions).
     */
//     @SuppressWarnings("unchecked")
//     private <K, V> ConcurrentMap<K, ThreadedLRUCacheStrategy.Node<K, V>> getInternalCache(ThreadedLRUCacheStrategy<K, V> target) throws Exception {
//         Field f = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
//         f.setAccessible(true);
//         return (ConcurrentMap<Object, Object>) f.get(target);
//     }

//     @Test
//     @DisplayName("Replace existing key (oldNode != null) – returns previous value and updates timestamp")
//     void replaceExistingKey_updatesValueAndTimestamp() throws Exception {
//         // given
//         cache = createCache(3, List.of(entry("A", 1), entry("B", 2)));
//         long oldTimestamp = getNodeTimestamp("A");
//         // when
//         Object returned = cache.put("A", 10);
//         // then
//         assertEquals(1, returned, "Should return the previous value");
//         assertEquals(10, cache.get("A"), "New value must be stored");
//         long newTimestamp = getNodeTimestamp("A");
//         assertTrue(newTimestamp > oldTimestamp, "Timestamp must be newer after replacement");
//         assertEquals(2, cache.size(), "Cache size stays unchanged");
//     }

//     @Test
//     @DisplayName("Insert new key without exceeding capacity – no cleanup triggered")
//     void insertNewKey_withoutExceedingCapacity() {
//         // given
//         cache = createCache(5, List.of(entry("X", 100), entry("Y", 200)));
//         // when
//         Object returned = cache.put("Z", 300);
//         // then
//         assertNull(returned, "Should return null for a new key");
//         assertEquals(3, cache.size(), "Cache size should increase");
//         assertEquals(300, cache.get("Z"));
//         // No direct way to verify that scheduleImmediateCleanup was NOT called,
//         // but size staying within capacity proves no eviction happened.
//         assertEquals(3, cache.size());
//     }

//     @Test
//     @DisplayName("Insert new key that exceeds capacity – cleanup is performed")
//     void insertNewKey_exceedsCapacity_triggersCleanup() throws InterruptedException {
//         // given
//         cache = createCache(2, List.of(entry("K1", "V1"), entry("K2", "V2")));
//         // when
//         cache.put("K3", "V3");
//         // give the asynchronous cleanup a moment
//         Thread.sleep(50);
//         // then
//         assertEquals(2, cache.size(), "Cache size must not exceed capacity after cleanup");
//         assertNull(cache.get("K1"), "Least‑recently‑used entry should be evicted");
//         assertEquals("V2", cache.get("K2"));
//         assertEquals("V3", cache.get("K3"));
//     }

//     @Test
//     @DisplayName("Insert null key – entry stored, no cleanup")
//     void insertNullKey_storedCorrectly() {
//         cache = createCache(4, Collections.emptyList());
//         Object returned = cache.put(null, "someValue");
//         assertNull(returned);
//         assertEquals("someValue", cache.get(null));
//         assertEquals(1, cache.size());
//     }

//     @Test
//     @DisplayName("Insert null value – entry stored, no cleanup")
//     void insertNullValue_storedCorrectly() {
//         cache = createCache(4, Collections.emptyList());
//         Object returned = cache.put("someKey", null);
//         assertNull(returned);
//         assertNull(cache.get("someKey"));
//         assertEquals(1, cache.size());
//     }

//     @Test
//     @DisplayName("Insert into cache with capacity zero – cleanup invoked")
//     void capacityZero_triggersCleanup() throws InterruptedException {
//         cache = createCache(0, Collections.emptyList());
//         cache.put("first", 123);
//         // give cleanup a chance to run
//         Thread.sleep(50);
//         // After cleanup the size should be 0 because capacity is zero
//         assertEquals(0, cache.size(), "Cache should be empty after cleanup when capacity is zero");
//     }

//     @Test
//     @DisplayName("Capacity zero with existing entry – adding another triggers cleanup")
//     void capacityZero_withExistingEntry_triggersCleanup() throws InterruptedException {
//         cache = createCache(0, List.of(entry("existing", "old")));
//         cache.put("newKey", "newVal");
//         Thread.sleep(50);
//         assertEquals(0, cache.size(), "Cache should be empty after cleanup");
//     }

//     @Test
//     @DisplayName("Replace null key entry – returns previous value, updates timestamp, no cleanup")
//     void replaceNullKeyEntry_updatesValueAndTimestamp() throws Exception {
//         cache = createCache(5, List.of(entry(null, "firstValue")));
//         long oldTs = getNodeTimestamp(null);
//         Object returned = cache.put(null, "secondValue");
//         assertEquals("firstValue", returned);
//         assertEquals("secondValue", cache.get(null));
//         assertEquals(1, cache.size());
//         long newTs = getNodeTimestamp(null);
//         assertTrue(newTs > oldTs, "Timestamp for null key must be newer after replacement");
//     }

//     @Test
//     @DisplayName("Insert new key when cache already exceeds capacity – cleanup invoked")
//     void insertWhenAlreadyOverCapacity_triggersCleanup() throws InterruptedException {
//         cache = createCache(2, List.of(entry("A", 1), entry("B", 2), entry("C", 3)));
//         // cache size is already 3 (> capacity)
//         cache.put("D", 4);
//         Thread.sleep(50);
//         assertEquals(2, cache.size(), "After cleanup size must be reduced to capacity");
//         // The exact entries remaining are LRU‑dependent; we only assert size.
//     }

//     @Test
//     @DisplayName("Insert after clear – no cleanup triggered")
//     void insertAfterClear_noCleanup() {
//         cache = createCache(3, List.of(entry("X", "xVal"), entry("Y", "yVal")));
//         cache.clear();
//         assertEquals(0, cache.size());
//         Object returned = cache.put("Z", "zVal");
//         assertNull(returned);
//         assertEquals(1, cache.size());
//         assertEquals("zVal", cache.get("Z"));
//     }

//     @Test
//     @DisplayName("Insert with custom object key/value – works like normal insertion")
//     void insertCustomObjectKeyAndValue() {
//         // custom key
//         Map<String, String> customKey = new HashMap<>();
//         customKey.put("customKey", "obj1");
//         // custom value
//         Map<String, List<Integer>> customValue = new HashMap<>();
//         customValue.put("list", Arrays.asList(1, 2, 3));
//         cache = createCache(4, Collections.emptyList());
//         Object returned = cache.put(customKey, customValue);
//         assertNull(returned);
//         assertEquals(customValue, cache.get(customKey));
//         assertEquals(1, cache.size());
//     }

//     @Test
//     @DisplayName("Cleanup after executor shutdown – RejectedExecutionException is thrown")
//     void shutdownBeforePut_causesRejectedExecutionException() {
//         cache = createCache(1, List.of(entry("existing", "val1")));
//         // Shut down the shared scheduler
//         ThreadedLRUCacheStrategy.shutdown();
//         // The next put exceeds capacity, causing scheduleImmediateCleanup() to try to submit a task.
//         assertThrows(RejectedExecutionException.class, () -> cache.put("newKey", "newVal"));
//     }

//     @Test
//     @DisplayName("Null internal cache map leads to NullPointerException")
//     void nullInternalCache_throwsNPE() throws Exception {
//         cache = createCache(2, Collections.emptyList());
//         // replace the internal map with null via reflection
//         setInternalCache(cache, null);
//         assertThrows(NullPointerException.class, () -> cache.put("A", 100));
//     }

    @Test
    @DisplayName("Negative capacity causes IllegalArgumentException on construction")
    void negativeCapacity_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new ThreadedLRUCacheStrategy<>(-5, CLEANUP_DELAY_MILLIS));
    }

//     @Test
//     @DisplayName("ConcurrentMap.put throws ClassCastException for incompatible key type")
//     void concurrentMapPut_incompatibleKey_throwsClassCastException(@Mock ConcurrentMap<Object, ThreadedLRUCacheStrategy.Node<Object, Object>> mockMap) throws Exception {
//         // Configure the mock to throw ClassCastException when put is called with an Integer key
//         doThrow(ClassCastException.class).when(mockMap).put(eq(12345), any());
//         // Create a cache instance and inject the mock map
//         cache = new ThreadedLRUCacheStrategy<>(3, CLEANUP_DELAY_MILLIS);
//         setInternalCache(cache, mockMap);
//         // Attempt to put an Integer key – should propagate the ClassCastException
//         assertThrows(ClassCastException.class, () -> cache.put(12345, "stringValue"));
//     }

//     @ParameterizedTest(name = "capacity={0}, initialSize={1}, key={2}, value={3}")
//     @MethodSource("provideInsertNewKeyWithoutExceedingCapacity")
//     @DisplayName("Parameterized: Insert new key without exceeding capacity")
//     void paramInsertNewKeyWithoutExceedingCapacity(int capacity, List<Map.Entry<Object, Object>> initial, Object key, Object value) {
//         cache = createCache(capacity, initial);
//         Object ret = cache.put(key, value);
//         assertNull(ret);
//         assertEquals(initial.size() + 1, cache.size());
//         assertEquals(value, cache.get(key));
//     }
}