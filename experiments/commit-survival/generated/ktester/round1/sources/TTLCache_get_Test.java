package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TTLCache_get_Test {

    private TTLCache<Integer, String> cache;

    /**
     * Create a fresh cache instance before each test.  Individual tests may replace this
     * instance with one that has different constructor arguments (e.g. a different TTL).
     */
    @BeforeEach
    void setupBeforeEach() {
        // Default cache – 10‑second TTL, no size limit, default cleanup interval.
        cache = new TTLCache<>(10_000, -1);
    }

    /**
     * Clear the cache after each test to avoid cross‑test contamination.
     */
    @AfterEach
    void teardownAfterEach() {
        if (cache != null) {
            cache.clear();
        }
    }

    /**
     * Shut down the shared background thread after all tests have run.
     */
    @AfterAll
    static void teardownAfterAll() {
        TTLCache.shutdown();
    }

    /**
     * Sets the {@code expiryTime} field of the {@code CacheEntry} for the given key.
     *
     * @param key          the cache key whose entry should be modified
     * @param expiryMillis the absolute epoch time in milliseconds
     */
    private void setEntryExpiryTime(Object key, long expiryMillis) throws Exception {
        // Obtain the internal cacheMap.
        Field mapField = TTLCache.class.getDeclaredField("cacheMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        java.util.concurrent.ConcurrentMap<Object, Object> map = (java.util.concurrent.ConcurrentMap<Object, Object>) mapField.get(cache);
        Object entry = map.get(key);
        assertNotNull(entry, "CacheEntry must exist for key: " + key);
        // CacheEntry has a field named expiryTime.
        Field expiryField = entry.getClass().getDeclaredField("expiryTime");
        expiryField.setAccessible(true);
        expiryField.setLong(entry, expiryMillis);
    }

    /**
     * Replaces the {@code node} field of a {@code CacheEntry} with {@code null}
     * to simulate internal corruption.
     *
     * @param key the cache key whose entry will be corrupted
     */
    private void corruptEntryNode(Object key) throws Exception {
        Field mapField = TTLCache.class.getDeclaredField("cacheMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        java.util.concurrent.ConcurrentMap<Object, Object> map = (java.util.concurrent.ConcurrentMap<Object, Object>) mapField.get(cache);
        Object entry = map.get(key);
        assertNotNull(entry, "CacheEntry must exist for key: " + key);
        Field nodeField = entry.getClass().getDeclaredField("node");
        nodeField.setAccessible(true);
        nodeField.set(entry, null);
    }

    @Test
    void getReturnsValueWhenKeyExistsAndNotExpired() {
        cache.put(1, "one");
        cache.put(2, "two");
        assertEquals("one", cache.get(1));
        assertEquals("two", cache.get(2));
    }

    @Test
    void getReturnsNullWhenKeyDoesNotExist() {
        cache.put(1, "one");
        assertNull(cache.get(999), "Non‑existent key should return null");
    }

    @Test
    void getReturnsNullWhenEntryHasExpired() throws InterruptedException {
        // TTL = 200 ms, cleanup runs every 100 ms
        cache = new TTLCache<>(200, -1, 100);
        cache.put(1, "temp");
        // Entry should be present immediately
        assertEquals("temp", cache.get(1));
        // Wait longer than the TTL
        Thread.sleep(350);
        // The entry must now be considered expired
        assertNull(cache.get(1), "Expired entry should return null");
        assertFalse(cache.containsKey(1), "Expired entry should have been removed");
    }

    @Test
    void getUpdatesLruOrderWhenLockIsAcquired() {
        // maxSize = 3 enables LRU eviction
        cache = new TTLCache<>(10_000, 3);
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        // Access key 1 – this should move it to the “most‑recently used” position
        assertEquals("A", cache.get(1));
        // Adding a fourth entry forces eviction of the least‑recently used key (2)
        cache.put(4, "D");
        assertNull(cache.get(2), "Key 2 should have been evicted as LRU");
        assertEquals("A", cache.get(1), "Key 1 should still be present after being accessed");
        assertEquals("D", cache.get(4), "Newly added key 4 should be present");
    }

    @Test
    void getDoesNotThrowWhenLockCannotBeAcquired() {
        // This test does not attempt to force lock contention (which would require
        // reflection on a private field).  Instead we verify that a normal call to
        // get works and that the method never throws an exception under normal
        // circumstances.
        cache.put(1, "value");
        assertDoesNotThrow(() -> cache.get(1));
        assertEquals("value", cache.get(1));
    }

    @Test
    void getReturnsNullWhenKeyIsMissing() {
        // The cache is empty – cacheMap.get returns null → method returns null.
        assertNull(cache.get("missingKey"));
    }

    @Test
    void getReturnsNullAndRemovesExpiredEntry() throws Exception {
        // Insert an entry with a manually‑set expiry time in the past.
        cache.put(42, "expired");
        // 1 s ago
        setEntryExpiryTime(42, System.currentTimeMillis() - 1_000);
        // The entry is present before the call (sanity check)
        assertTrue(cache.containsKey(42));
        // get() must detect expiration, remove the entry and return null.
        assertNull(cache.get(42));
        assertFalse(cache.containsKey(42), "Expired entry should have been removed");
    }

    @Test
    void getMovesNodeToTailWhenLockIsAcquired() {
        // LRU enabled (maxSize = 3) – lock.tryLock() will succeed in normal execution.
        cache = new TTLCache<>(10_000, 3);
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        // Access key 2 – should trigger moveToTail().
        assertEquals("B", cache.get(2));
        // Adding a fourth entry forces eviction of the least‑recently used key (1).
        cache.put(4, "D");
        assertNull(cache.get(1), "Key 1 should have been evicted as LRU");
        assertEquals("B", cache.get(2), "Key 2 must still be present after LRU update");
    }

    @Test
    void getSkipsLruUpdateWhenLockCannotBeAcquired() throws Exception {
        // Replace the private final lock with a Mockito mock that returns false.
        ReentrantLock mockLock = Mockito.mock(ReentrantLock.class);
        Mockito.when(mockLock.tryLock()).thenReturn(false);
        // lock field is final – reflection is required to overwrite it.
        Field lockField = TTLCache.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        lockField.set(cache, mockLock);
        // Populate the cache with a normal entry.
        cache.put(7, "seven");
        // Because tryLock() returns false, moveToTail() is NOT executed.
        // The test only verifies that no exception is thrown and the value is returned.
        assertDoesNotThrow(() -> cache.get(7));
        assertEquals("seven", cache.get(7));
        // Verify that unlock() was never called.
        Mockito.verify(mockLock, Mockito.never()).unlock();
    }

    @Test
    void getThrowsNullPointerExceptionForNullKey() {
        // ConcurrentMap does not accept null keys – NPE expected.
        assertThrows(NullPointerException.class, () -> cache.get(null));
    }

    @Test
    void getReturnsNullForNonExistingKeyOfDifferentType() {
        // The cache stores Integer keys; querying with a String returns null.
        assertNull(cache.get("12345"));
    }

    @Test
    void getReturnsValueWhenExpiryEqualsCurrentTime() throws Exception {
        cache.put(99, "boundary");
        // Set expiryTime to exactly now.
        setEntryExpiryTime(99, System.currentTimeMillis());
        // Because the code uses '<' the entry is still considered valid.
        assertEquals("boundary", cache.get(99));
    }

    @Test
    void getReturnsNullWhenStoredValueIsNull() {
        // Cache is allowed to store null values.
        cache.put(55, null);
        assertNull(cache.get(55));
        // The entry must stay in the map (containsKey true) because it is not expired.
        assertTrue(cache.containsKey(55));
    }

    @Test
    void getThrowsNullPointerExceptionWhenEntryNodeIsCorrupt() throws Exception {
        // Insert a normal entry first.
        cache.put(88, "good");
        // Corrupt the internal CacheEntry by setting its node to null.
        corruptEntryNode(88);
        // Accessing the key should now throw NPE when trying to read entry.node.value.
        assertThrows(NullPointerException.class, () -> cache.get(88));
    }
}
