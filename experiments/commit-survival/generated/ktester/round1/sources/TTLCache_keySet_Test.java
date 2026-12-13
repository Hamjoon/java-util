package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class TTLCache_keySet_Test {

    private TTLCache<Integer, String> ttlCache;

    /* --------------------------------------------------------------------- */
    private static abstract class UnsafeAllocator {

        abstract Object newInstance(Class<?> c) throws Exception;

        static UnsafeAllocator create() {
            // Try using sun.misc.Unsafe if available
            try {
                final Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
                final Field f = unsafeClass.getDeclaredField("theUnsafe");
                f.setAccessible(true);
                final Object unsafe = f.get(null);
                final java.lang.reflect.Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
                return new UnsafeAllocator() {

                    @Override
                    Object newInstance(Class<?> c) throws Exception {
                        return allocateInstance.invoke(unsafe, c);
                    }
                };
            } catch (Exception ignored) {
                // Fallback – use reflection to call the default constructor (may fail if none)
                return new UnsafeAllocator() {

                    @Override
                    Object newInstance(Class<?> c) throws Exception {
                        java.lang.reflect.Constructor<?> cons = c.getDeclaredConstructor();
                        cons.setAccessible(true);
                        return cons.newInstance();
                    }
                };
            }
        }
    }

    /**
     * Create a fresh cache for each test. The TTL is long enough that entries
     * do not expire unintentionally during the normal tests.
     */
    @BeforeEach
    void setupBeforeEach() {
        // 10‑second TTL, no size limit, 5‑second cleanup
        ttlCache = new TTLCache<>(10_000L, -1, 5_000L);
    }

    /**
     * Clear the cache after each test so that no state leaks between tests.
     */
    @AfterEach
    void teardownAfterEach() {
        if (ttlCache != null) {
            ttlCache.clear();
        }
    }

    /**
     * Shut down the shared purge thread once all tests have finished.
     */
    @AfterAll
    static void teardownAfterAll() {
        TTLCache.shutdown();
    }

    private static Stream<Arguments> keySetScenarios() {
        return Stream.of(// Empty cache
        Arguments.of("Empty cache", Collections.emptySet()), // Single entry
        Arguments.of("Single entry", Collections.singleton("alpha")), // Multiple entries
        Arguments.of("Multiple entries", new HashSet<>(Arrays.asList("one", "two", "three"))), // Duplicate key insertion – only one key should appear
        Arguments.of("Duplicate key insertion", Collections.singleton("dup")), // Removal of entry – only 'keep' should remain
        Arguments.of("Removal of entry", Collections.singleton("keep")), // Clear after entries – empty set again
        Arguments.of("Clear after entries", Collections.emptySet()), // Large number of entries – k0..k9
        Arguments.of("Large number of entries", new HashSet<>(Arrays.asList("k0", "k1", "k2", "k3", "k4", "k5", "k6", "k7", "k8", "k9"))));
    }

    @Test
    void keySetReturnsAllInsertedKeys() {
        // given
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        ttlCache.put(3, "C");
        // when
        Set<Integer> keys = ttlCache.keySet();
        // then
        Set<Integer> expected = new HashSet<>(Arrays.asList(1, 2, 3));
        assertEquals(expected, keys, "keySet should contain exactly the inserted keys");
    }

    @Test
    void keySetReflectsRemovedEntries() {
        // given
        ttlCache.put(10, "X");
        ttlCache.put(20, "Y");
        ttlCache.put(30, "Z");
        // when
        ttlCache.remove(20);
        Set<Integer> keys = ttlCache.keySet();
        // then
        Set<Integer> expected = new HashSet<>(Arrays.asList(10, 30));
        assertEquals(expected, keys, "keySet should not contain a key that has been removed");
    }

    @Test
    void keySetIsEmptyAfterAllEntriesExpire() throws InterruptedException {
        // Use a short TTL to let entries expire quickly
        TTLCache<Integer, String> shortTtlCache = new TTLCache<>(200L, -1, 100L);
        shortTtlCache.put(5, "E");
        shortTtlCache.put(6, "F");
        // Ensure the entries are present initially
        assertEquals(2, shortTtlCache.size());
        assertTrue(shortTtlCache.containsKey(5));
        assertTrue(shortTtlCache.containsKey(6));
        // Wait longer than the TTL so the purge task can remove them
        Thread.sleep(350L);
        // when
        Set<Integer> keys = shortTtlCache.keySet();
        // then
        assertTrue(keys.isEmpty(), "keySet should be empty after all entries have expired");
        assertEquals(0, shortTtlCache.size(), "Cache size should be zero after expiration");
        // clean up the short‑lived cache
        shortTtlCache.clear();
    }

    @Test
    void keySetIsIndependentCopy() {
        // given
        ttlCache.put(100, "Alpha");
        ttlCache.put(200, "Beta");
        // when
        Set<Integer> keys = ttlCache.keySet();
        // attempt to modify the returned set
        keys.remove(100);
        keys.add(999);
        // then
        // The cache itself must remain unchanged
        assertTrue(ttlCache.containsKey(100), "Original cache must still contain key 100");
        assertTrue(ttlCache.containsKey(200), "Original cache must still contain key 200");
        assertFalse(ttlCache.containsKey(999), "Original cache must not contain a key that was only added to the returned set");
        assertEquals(2, ttlCache.size(), "Cache size must remain unchanged after mutating the returned set");
    }

    @Test
    void keySetOnEmptyCacheReturnsEmptySet() {
        // given – a freshly created cache with no entries
        // when
        Set<Integer> keys = ttlCache.keySet();
        // then
        assertNotNull(keys, "keySet should never return null");
        assertTrue(keys.isEmpty(), "keySet of an empty cache should be empty");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("keySetScenarios")
    void keySetParameterized(String group, Set<String> expected) throws Exception {
        // The cache under test is generic; we use String keys for all groups except the
        // "Empty cache" which needs no preparation.
        TTLCache<String, Integer> cache = new TTLCache<>(10_000L, -1, 5_000L);
        switch(group) {
            case "Empty cache":
                // nothing to insert
                break;
            case "Single entry":
                cache.put("alpha", 1);
                break;
            case "Multiple entries":
                cache.put("one", 1);
                cache.put("two", 2);
                cache.put("three", 3);
                break;
            case "Duplicate key insertion":
                cache.put("dup", 1);
                // second put overwrites the first
                cache.put("dup", 2);
                break;
            case "Removal of entry":
                cache.put("remove", 1);
                cache.put("keep", 2);
                cache.remove("remove");
                break;
            case "Clear after entries":
                cache.put("a", 1);
                cache.put("b", 2);
                cache.put("c", 3);
                cache.clear();
                break;
            case "Large number of entries":
                for (int i = 0; i < 10; i++) {
                    cache.put("k" + i, i);
                }
                break;
            default:
                fail("Unexpected test group: " + group);
        }
        Set<String> actual = cache.keySet();
        assertEquals(expected, actual, "keySet for group '" + group + "' does not match expectation");
    }

    @Test
    void keySetContainsNullKeyWhenSupported() {
        TTLCache<String, Integer> cache = new TTLCache<>(10_000L, -1, 5_000L);
        // The underlying implementation uses a sentinel, so a null key should be accepted.
        cache.put(null, 42);
        cache.put("present", 1);
        Set<String> keys = cache.keySet();
        assertTrue(keys.contains(null), "keySet should contain null when a null key is inserted");
        assertTrue(keys.contains("present"));
        assertEquals(2, keys.size());
    }

    @Test
    void putNullKeyThrowsWhenNotSupported() {
        // Some ConcurrentMap implementations reject null keys. The TTLCache
        // constructor uses a map that *does* allow null keys, but we still
        // verify the contract by expecting a NullPointerException if the
        // map does not accept null.
        TTLCache<String, Integer> cache = new TTLCache<>(10_000L, -1, 5_000L);
        assertThrows(NullPointerException.class, () -> cache.put(null, 1), "Putting a null key should throw NullPointerException if the underlying map disallows it");
    }

    @Test
    void keySetThrowsWhenCacheEntryIsNull() throws Exception {
        // Replace the internal map with a mock that returns a collection containing a null entry.
        @SuppressWarnings("unchecked")
        ConcurrentMap mockMap = Mockito.mock(ConcurrentMap.class);
        Collection<Object> values = Collections.singletonList(null);
        Mockito.when(mockMap.values()).thenReturn(values);
        // Inject the mock into the cache via reflection.
        Field mapField = TTLCache.class.getDeclaredField("cacheMap");
        mapField.setAccessible(true);
        mapField.set(ttlCache, mockMap);
        // The call should now hit a null entry and throw NPE.
        assertThrows(NullPointerException.class, ttlCache::keySet, "Iterating over a null CacheEntry should result in NullPointerException");
    }

    @Test
    void keySetThrowsWhenCacheEntryNodeIsNull() throws Exception {
        // Create a real CacheEntry instance but set its node field to null via reflection.
        // The CacheEntry class is package‑private static, so we need to locate it reflectively.
        Class<?> entryClass = Class.forName("com.cedarsoftware.util.TTLCache$CacheEntry");
        // use an unsafe allocator to bypass constructor
        Object entryInstance = UnsafeAllocator.create().newInstance(entryClass);
        // Set the 'node' field to null.
        Field nodeField = entryClass.getDeclaredField("node");
        nodeField.setAccessible(true);
        nodeField.set(entryInstance, null);
        // Mock the internal map to return a collection containing this malformed entry.
        @SuppressWarnings("unchecked")
        ConcurrentMap mockMap = Mockito.mock(ConcurrentMap.class);
        Collection<Object> values = Collections.singletonList(entryInstance);
        Mockito.when(mockMap.values()).thenReturn(values);
        // Inject the mock map.
        Field mapField = TTLCache.class.getDeclaredField("cacheMap");
        mapField.setAccessible(true);
        mapField.set(ttlCache, mockMap);
        // Expect NPE when keySet accesses entry.node.key.
        assertThrows(NullPointerException.class, ttlCache::keySet, "A CacheEntry with a null node should cause NullPointerException in keySet()");
    }
}
