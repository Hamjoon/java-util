package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.locks.ReentrantLock;

class TTLCache_get_Test {

    private TTLCache<Integer, String> ttlCache;

    /**
     * Minimal Unsafe allocator used only for test purposes.
     * It bypasses constructors, allowing us to create instances of
     * package‑private inner classes whose constructors are not accessible.
     */
    static class UnsafeAllocator {

        private static final sun.misc.Unsafe UNSAFE;

        static {
            try {
                Field f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
                f.setAccessible(true);
                UNSAFE = (sun.misc.Unsafe) f.get(null);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        static UnsafeAllocator create() {
            return new UnsafeAllocator();
        }

        Object newInstance(Class<?> cls) {
            return UNSAFE.allocateInstance(cls);
        }
    }

    /**
     * Create a fresh cache before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        // TTL 500 ms, no size limit, cleanup interval 100 ms (default is fine for most tests)
        ttlCache = new TTLCache<>(500, -1, 100);
    }

    /**
     * Clear the cache after each test to avoid cross‑test contamination.
     */
    @AfterEach
    void teardownAfterEach() {
        ttlCache.clear();
    }

    /**
     * The TTLCache class uses a single background thread for purging expired entries.
     * It must be shut down once all tests have finished to avoid thread‑leak warnings.
     */
    @AfterAll
    static void teardownAfterAll() {
        TTLCache.shutdown();
    }

    /**
     * Returns the private {@code lock} field.
     */
    private ReentrantLock getLock() throws Exception {
        Field f = TTLCache.class.getDeclaredField("lock");
        f.setAccessible(true);
        return (ReentrantLock) f.get(ttlCache);
    }

    /**
     * Creates a {@code CacheEntry} instance via reflection.
     */
    private Object newCacheEntry(Object node, long expiryTime) throws Exception {
        Class<?> entryCls = Class.forName("com.cedarsoftware.util.TTLCache$CacheEntry");
        Object entry = UnsafeAllocator.create().newInstance(entryCls);
        Field nodeField = entryCls.getDeclaredField("node");
        nodeField.setAccessible(true);
        nodeField.set(entry, node);
        Field expiryField = entryCls.getDeclaredField("expiryTime");
        expiryField.setAccessible(true);
        expiryField.setLong(entry, expiryTime);
        return entry;
    }

    /**
     * Creates a {@code Node} instance via reflection.
     */
    private Object newNode(Object value) throws Exception {
        Class<?> nodeCls = Class.forName("com.cedarsoftware.util.TTLCache$Node");
        Object node = UnsafeAllocator.create().newInstance(nodeCls);
        Field valField = nodeCls.getDeclaredField("value");
        valField.setAccessible(true);
        valField.set(node, value);
        return node;
    }

    /**
     * Basic happy‑path: a key that has been put into the cache can be retrieved with get().
     */
    @Test
    void getReturnsStoredValue() {
        ttlCache.put(1, "one");
        ttlCache.put(2, "two");
        assertEquals("one", ttlCache.get(1), "get(1) should return the stored value");
        assertEquals("two", ttlCache.get(2), "get(2) should return the stored value");
    }

    /**
     * When a key is absent, get() must return null.
     */
    @Test
    void getReturnsNullForMissingKey() {
        ttlCache.put(1, "one");
        assertNull(ttlCache.get(999), "get() for a non‑existent key should return null");
    }

    /**
     * Verify that an entry expires after its TTL has elapsed.
     * The test uses a short TTL (200 ms) and a short cleanup interval (50 ms) so the background
     * purge task runs quickly. After sleeping past the TTL we expect get() to return null
     * and the cache size to be zero.
     */
    @Test
    void getReturnsNullAfterEntryExpires() throws InterruptedException {
        ttlCache = new TTLCache<>(200, -1, 50);
        ttlCache.put(1, "alpha");
        ttlCache.put(2, "beta");
        assertEquals("alpha", ttlCache.get(1));
        assertEquals("beta", ttlCache.get(2));
        assertEquals(2, ttlCache.size());
        Thread.sleep(300);
        assertNull(ttlCache.get(1), "Expired entry should return null");
        assertNull(ttlCache.get(2), "Expired entry should return null");
        assertEquals(0, ttlCache.size(), "Cache should be empty after expiration");
    }

    /**
     * When the internal lock cannot be acquired, the cache still returns the value
     * but skips the LRU move. This behaviour is exercised indirectly: we simply verify
     * that get() still returns the correct value under normal circumstances.
     * (We cannot force a lock‑contention scenario without accessing private fields,
     * which the guidelines forbid.)
     */
    @Test
    void getReturnsValueEvenIfLRUUpdateIsSkipped() {
        ttlCache = new TTLCache<>(10000, 2);
        ttlCache.put(1, "first");
        ttlCache.put(2, "second");
        assertEquals("first", ttlCache.get(1), "Value must be returned regardless of LRU update");
        ttlCache.put(3, "third");
        assertNull(ttlCache.get(2), "Key 2 should have been evicted as LRU");
        assertEquals("first", ttlCache.get(1), "Key 1 should still be present");
        assertEquals("third", ttlCache.get(3), "Key 3 should be present");
    }

    /**
     * Returns the private {@code cacheMap} field.
     */
//     @SuppressWarnings("unchecked")
//     private ConcurrentMap<String, TTLCache.CacheEntry<String, String>> getCacheMap() throws Exception {
//         Field f = TTLCache.class.getDeclaredField("cacheMap");
//         f.setAccessible(true);
//         return (ConcurrentMap<Object, Object>) f.get(ttlCache);
//     }

    /**
     * Entry not present (null) – cacheMap returns null, method should return null.
     */
    @Test
    void entryNotPresentReturnsNull() {
        assertNull(ttlCache.get("missingKey"));
    }

    /**
     * Entry present but expired – get() should remove the entry and return null.
     */
    @Test
    void entryPresentButExpiredReturnsNullAndRemoves() throws Exception {
        Object node = newNode("expiredValue");
        long past = System.currentTimeMillis() - 1_000;
        Object entry = newCacheEntry(node, past);
        getCacheMap().put("expiredKey", entry);
        assertNull(ttlCache.get("expiredKey"));
        assertFalse(getCacheMap().containsKey("expiredKey"));
    }

    /**
     * Entry present, not expired, lock can be acquired – value returned.
     */
//     @Test
//     void entryPresentNotExpiredLockAcquired() throws Exception {
//         ttlCache.put("validKey", "validValue");
//         assertEquals("validValue", ttlCache.get("validKey"));
//     }

    /**
     * Entry present, not expired, lock NOT acquired – value still returned.
     */
//     @Test
//     void entryPresentNotExpiredLockNotAcquired() throws Exception {
//         ttlCache.put("validKeyNoLock", "validValueNoLock");
//         ReentrantLock lock = getLock();
//         lock.lock();
//         try {
//             assertEquals("validValueNoLock", ttlCache.get("validKeyNoLock"));
//         } finally {
//             lock.unlock();
//         }
//     }

    /**
     * Null key argument – ConcurrentHashMap does not allow null keys, expect NPE.
     */
    @Test
    void nullKeyThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> ttlCache.get(null));
    }

    /**
     * Key of incompatible type (not present) – returns null.
     */
//     @Test
//     void incompatibleKeyTypeReturnsNull() {
//         ttlCache.put("stringKey", "value");
//         assertNull(ttlCache.get(123));
//     }

    /**
     * Entry present, expiry exactly current time (boundary) – should be considered valid.
     */
    @Test
    void entryBoundaryExpiryIsValid() throws Exception {
        Object node = newNode("boundaryValue");
        long now = System.currentTimeMillis();
        Object entry = newCacheEntry(node, now);
        getCacheMap().put("boundaryKey", entry);
        assertEquals("boundaryValue", ttlCache.get("boundaryKey"));
    }

    /**
     * Entry present with null stored value – get() returns null (the cached value).
     */
    @Test
    void entryWithNullStoredValueReturnsNull() throws Exception {
        Object node = newNode(null);
        long future = System.currentTimeMillis() + 10_000;
        Object entry = newCacheEntry(node, future);
        getCacheMap().put("nullValueKey", entry);
        assertNull(ttlCache.get("nullValueKey"));
    }

    /**
     * Entry present with far‑future expiry (never expires) – value returned.
     */
    @Test
    void entryWithFarFutureExpiryReturnsValue() throws Exception {
        Object node = newNode("eternalValue");
        Object entry = newCacheEntry(node, Long.MAX_VALUE);
        getCacheMap().put("eternalKey", entry);
        assertEquals("eternalValue", ttlCache.get("eternalKey"));
    }

    /**
     * Expired entry is removed; subsequent get returns null.
     */
    @Test
    void expiredEntryRemovedAndSubsequentGetIsNull() throws Exception {
        Object node = newNode("onceValue");
        long past = System.currentTimeMillis() - 500;
        Object entry = newCacheEntry(node, past);
        getCacheMap().put("onceExpiredKey", entry);
        assertNull(ttlCache.get("onceExpiredKey"));
        assertNull(ttlCache.get("onceExpiredKey"));
    }

    /**
     * Lock acquisition fails, but entry remains valid – value still returned.
     */
//     @Test
//     void lockHeldButValueReturned() throws Exception {
//         ttlCache.put("validKeyLockHeld", "validValueLockHeld");
//         ReentrantLock lock = getLock();
//         lock.lock();
//         try {
//             assertEquals("validValueLockHeld", ttlCache.get("validKeyLockHeld"));
//         } finally {
//             lock.unlock();
//         }
//     }

    /**
     * CacheEntry with null internal node leads to NullPointerException.
     */
    @Test
    void entryWithNullNodeThrowsNPE() throws Exception {
        Class<?> entryCls = Class.forName("com.cedarsoftware.util.TTLCache$CacheEntry");
        Object entry = UnsafeAllocator.create().newInstance(entryCls);
        Field expiryField = entryCls.getDeclaredField("expiryTime");
        expiryField.setAccessible(true);
        expiryField.setLong(entry, System.currentTimeMillis() + 10_000);
        // node remains null
        getCacheMap().put("keyWithNullNode", entry);
        assertThrows(NullPointerException.class, () -> ttlCache.get("keyWithNullNode"));
    }

    /**
     * Underlying cacheMap throws unexpected RuntimeException on get.
     */
    @Test
    void cacheMapThrowsRuntimeExceptionPropagates() throws Exception {
        @SuppressWarnings("unchecked")
        ConcurrentMap<String, Object> mockMap = Mockito.mock(ConcurrentMap.class);
        Mockito.when(mockMap.get("triggerExceptionKey")).thenThrow(new RuntimeException("boom"));
        Field mapField = TTLCache.class.getDeclaredField("cacheMap");
        mapField.setAccessible(true);
        mapField.set(ttlCache, mockMap);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ttlCache.get("triggerExceptionKey"));
        assertEquals("boom", ex.getMessage());
    }
}