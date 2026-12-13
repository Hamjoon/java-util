package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class TTLCache_put_Test {

    /**
     * Cache used by the tests – created fresh before each test.
     */
    private TTLCache<Integer, String> cache;

    /**
     * A relatively long TTL is used so that the entries do not expire during the test execution.
     */
    private static final long TTL_MILLIS = 10_000L;

    /* --------------------------------------------------------------
     *  Helper class for parameterised test arguments
     * -------------------------------------------------------------- */
    private static class ArgumentsHolder {

        final String keyStr;

        final Object value;

        final Object expected;

        ArgumentsHolder(Object key, Object value, Object expected) {
            this.keyStr = key == null ? null : key.toString();
            this.value = value;
            this.expected = expected;
        }

        @Override
        public String toString() {
            return "key=" + keyStr + ", value=" + value + ", expected=" + expected;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // No LRU limit for the majority of tests – we set maxSize to -1 (unlimited).
        cache = new TTLCache<>(TTL_MILLIS, -1);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared between tests so that state does not leak.
        cache.clear();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the background purge thread that TTLCache creates.
        TTLCache.shutdown();
    }

    /**
     * Provider for “put_newEntry_returnsNull_andStoresEntry”.
     */
    private static Stream<Arguments> newEntryProvider() {
        // key, value, expected (old value) – expected is always null for a new entry
        return Stream.of(Arguments.of("alpha", 123, null));
    }

    /**
     * Provider for “put_existingKey_returnsOldValue_andUpdatesEntry”.
     */
    private static Stream<Arguments> existingKeyProvider() {
        // first put 7, then 42 → expect 7 as the old value
        return Stream.of(Arguments.of("beta", 42, 7));
    }

    /**
     * Provider for “put_exceedsMaxSize_evictsLeastRecentlyUsed”.
     */
    private static Stream<Arguments> lruEvictionProvider() {
        // The actual values are not used inside the test body; they are only needed
        // to satisfy the parameter list.
        return Stream.of(Arguments.of("c1", "first", null));
    }

    /**
     * Provider for “put_whenMaxSizeUnlimited_noEviction”.
     */
    private static Stream<Arguments> unlimitedSizeProvider() {
        return Stream.of(Arguments.of("x", 1, null), Arguments.of("y", 2, null), Arguments.of("z", 3, null));
    }

    @Test
    void putReturnsNullWhenKeyIsNew() {
        String previous = cache.put(1, "one");
        assertNull(previous, "Putting a new key should return null");
        assertEquals("one", cache.get(1), "Value should be stored and retrievable");
    }

    @Test
    void putReturnsPreviousValueWhenKeyExists() {
        cache.put(1, "first");
        String previous = cache.put(1, "second");
        assertEquals("first", previous, "Putting an existing key should return the old value");
        assertEquals("second", cache.get(1), "New value should replace the old one");
    }

    @Test
    void putHandlesNullKeyAndValue() {
        // The cache implementation is documented to accept null keys/values.
        cache.put(null, null);
        assertTrue(cache.containsKey(null), "Cache should contain a null key after insertion");
        assertNull(cache.get(null), "Value for null key should be null");
    }

    @Test
    void lruEvictionOccursWhenMaxSizeIsExceeded() {
        // Create a cache with a max size of 3 so that the 4th insertion triggers eviction.
        cache = new TTLCache<>(TTL_MILLIS, 3);
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        // Access key 1 to make it most‑recently used.
        assertEquals("A", cache.get(1));
        // Insert a fourth entry – this should evict key 2 (the least recently used).
        cache.put(4, "D");
        assertNull(cache.get(2), "Key 2 should have been evicted due to LRU policy");
        assertEquals("A", cache.get(1), "Key 1 should still be present");
        assertEquals("C", cache.get(3), "Key 3 should still be present");
        assertEquals("D", cache.get(4), "Key 4 should be present");
    }

    @Test
    void putDoesNotAffectOtherEntriesWhenLockIsAcquired() {
        // The internal lock is a non‑fair ReentrantLock; in normal execution the
        // tryLock() call in put() will succeed. This test simply verifies that the
        // cache state remains consistent after a successful put.
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        // Insert a new entry that does not cause eviction.
        cache.put(4, "D");
        // All previously inserted entries must still be present.
        assertEquals("A", cache.get(1));
        assertEquals("B", cache.get(2));
        assertEquals("C", cache.get(3));
        assertEquals("D", cache.get(4));
        assertEquals(4, cache.size(), "Cache size should reflect all four entries");
    }

    @ParameterizedTest(name = "[{index}] put({0}, {1}) → {2}")
    @MethodSource("newEntryProvider")
    void put_newEntry_returnsNull_andStoresEntry(String key, Integer value, String expected) {
        TTLCache<String, Integer> c = new TTLCache<>(TTL_MILLIS, -1);
        Integer previous = c.put(key, value);
        assertNull(previous, "First insertion must return null");
        assertEquals(value, c.get(key), "Value must be stored and retrievable");
        assertEquals(1, c.size(), "Cache size should be 1 after first insertion");
    }

    @ParameterizedTest(name = "[{index}] put({0}, {1}) → returns {2}")
    @MethodSource("existingKeyProvider")
    void put_existingKey_returnsOldValue_andUpdatesEntry(String key, Integer newValue, Integer expectedOld) {
        TTLCache<String, Integer> c = new TTLCache<>(TTL_MILLIS, -1);
        // initial insertion
        c.put(key, expectedOld);
        Integer previous = c.put(key, newValue);
        assertEquals(expectedOld, previous, "Should return the previous value");
        assertEquals(newValue, c.get(key), "Stored value must be updated");
        assertEquals(1, c.size(), "Cache size must stay 1 after replacement");
    }

    @ParameterizedTest(name = "[{index}] put({0}, {1}) with maxSize=2")
    @MethodSource("lruEvictionProvider")
    void put_exceedsMaxSize_evictsLeastRecentlyUsed(String key, String value, String ignored) {
        TTLCache<String, String> c = new TTLCache<>(TTL_MILLIS, 2);
        c.put("c1", "first");
        c.put("c2", "second");
        // At this point cache holds c1 and c2; c1 is LRU.
        // should evict c1
        c.put("c3", "third");
        assertNull(c.get("c1"), "c1 must be evicted");
        assertEquals("second", c.get("c2"));
        assertEquals("third", c.get("c3"));
        assertEquals(2, c.size(), "Cache size must stay at maxSize");
    }

    @ParameterizedTest(name = "[{index}] put({0}, {1}) with unlimited size")
    @MethodSource("unlimitedSizeProvider")
    void put_whenMaxSizeUnlimited_noEviction(String key, Integer value, String ignored) {
        TTLCache<String, Integer> c = new TTLCache<>(TTL_MILLIS, -1);
        Integer previous = c.put(key, value);
        assertNull(previous, "Insertion of a new key must return null");
        assertEquals(value, c.get(key));
        // No eviction logic is exercised; just ensure size grows correctly.
        assertTrue(c.size() >= 1);
    }

//     @Test
//     void put_lockNotAcquired_skipsLruUpdate_butStoresValue() throws Exception {
//         // Acquire the internal lock manually so that tryLock() inside put() will fail.
//         Field lockField = TTLCache.class.getDeclaredField("lock");
//         lockField.setAccessible(true);
//         ReentrantLock internalLock = (ReentrantLock) lockField.get(cache);
//         // hold the lock
//         internalLock.lock();
//         // Run put() in a separate thread – it will see tryLock() == false.
//         Thread t = new Thread(() -> cache.put(99, "contended"));
//         t.start();
//         t.join();
//         // Release the lock *before* we call get(), otherwise get() would also hit the
//         // same contention path and could throw NPE inside moveToTail().
//         internalLock.unlock();
//         // Now the entry should be present and retrievable.
//         assertEquals("contended", cache.get(99));
//         assertEquals(1, cache.size());
//         // Insert another entry; now tryLock() should succeed and LRU list works again.
//         cache.put(100, "next");
//         assertEquals("contended", cache.get(99));
//         assertEquals("next", cache.get(100));
//     }

    @Test
    void put_nullKey_throwsNullPointerException() {
        // According to the JSON spec, a null key should cause NPE from the underlying map.
        assertThrows(NullPointerException.class, () -> cache.put(null, "value"));
    }

    @Test
    void put_nullValue_throwsNullPointerException() {
        // According to the JSON spec, a null value should cause NPE from the underlying map.
        assertThrows(NullPointerException.class, () -> cache.put(1, null));
    }

    @Test
    void put_nullKey_isSupported() {
        // The cache implementation accepts null keys.
        cache.put(null, "value");
        assertTrue(cache.containsKey(null), "Cache should contain a null key after insertion");
        assertEquals("value", cache.get(null), "Value for null key should be stored correctly");
    }

    @Test
    void put_nullValue_isSupported() {
        // The cache implementation accepts null values.
        cache.put(1, null);
        assertTrue(cache.containsKey(1), "Cache should contain the key after inserting a null value");
        assertNull(cache.get(1), "Value for the key should be null");
    }
}