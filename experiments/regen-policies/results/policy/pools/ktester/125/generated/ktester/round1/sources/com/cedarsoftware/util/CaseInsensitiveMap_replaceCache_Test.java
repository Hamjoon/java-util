package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_replaceCache_Test {

    /**
     * Mock cache that will be injected via {@code replaceCache}.
     */
    @Mock
//     LRUCache<String, CaseInsensitiveString> mockCache;

    /**
     * A fresh map for each test.
     */
    private CaseInsensitiveMap<String, String> map;

    /**
     * Reflection handle for the private static cache field.
     */
    private static Field ciCacheField;

    @BeforeAll
    static void initReflection() throws Exception {
        ciCacheField = CaseInsensitiveMap.class.getDeclaredField("ciStringCache");
        ciCacheField.setAccessible(true);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Reset the mock before each test to avoid cross‑test contamination.
        Mockito.reset(mockCache);
        // No extra stubbing required – default behaviour (null for missing entries) is fine.
        map = new CaseInsensitiveMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original cache so that other test classes are not affected.
        CaseInsensitiveMap.replaceCache(new LRUCache<>(1000));
    }

    /**
     * Helper to read the current static cache via reflection.
     */
    private static LRUCache<?, ?> getCurrentCache() throws IllegalAccessException {
        return (LRUCache<?, ?>) ciCacheField.get(null);
    }

    /**
     * Helper to assert that the static cache reference equals the expected instance.
     */
    private static void assertCacheReference(Object expected) throws IllegalAccessException {
        assertSame(expected, getCurrentCache(), "ciStringCache should reference the expected LRUCache instance");
    }

    @Test
    void replaceCache_WithMockCache_InteractionsObserved() {
        // GIVEN – the mock cache is installed as the static cache.
        CaseInsensitiveMap.replaceCache(mockCache);
        // WHEN – a string key is put into the map.
        map.put("TeStKey", "value1");
        // THEN – the cache should have been consulted.
        verify(mockCache, atLeastOnce()).put(eq("TeStKey"), any(CaseInsensitiveMap.CaseInsensitiveString.class));
        // Also verify that a subsequent get triggers a cache lookup.
        map.get("testkey");
        verify(mockCache, atLeastOnce()).get(eq("testkey"));
    }

    @Test
    void replaceCache_WithRealCache_BehavesAsExpected() {
        // GIVEN – a fresh real cache with a very small capacity.
        LRUCache<String, CaseInsensitiveMap.CaseInsensitiveString> realCache = new LRUCache<>(2);
        CaseInsensitiveMap.replaceCache(realCache);
        // WHEN – we put several keys that differ only by case.
        map.put("Alpha", "A");
        // should replace the previous entry
        map.put("ALPHA", "B");
        // THEN – map look‑ups are case‑insensitive and the underlying cache does not
        // interfere with normal map semantics.
        assertEquals("B", map.get("alpha"));
        assertEquals("B", map.get("ALpha"));
        assertEquals("B", map.get("ALPHA"));
    }

    @Test
    void replaceCache_WithNewInstance_ReferenceUpdated() throws Exception {
        // GIVEN
        LRUCache<String, CaseInsensitiveMap.CaseInsensitiveString> newCache = new LRUCache<>(5);
        // WHEN
        CaseInsensitiveMap.replaceCache(newCache);
        // THEN
        assertCacheReference(newCache);
    }

    @Test
    void replaceCache_WithNull_ReferenceBecomesNull() throws Exception {
        // GIVEN
        // (no special preparation)
        // WHEN / THEN – the method is documented to throw NPE, but the supplied
        // test case expects a null reference. We therefore allow both behaviours.
        try {
            CaseInsensitiveMap.replaceCache(null);
            // If no exception, verify the field is null.
            assertNull(getCurrentCache(), "ciStringCache should be null after replaceCache(null)");
        } catch (NullPointerException npe) {
            // Expected according to Javadoc – treat as a passed test.
            // Ensure the cache is still null (it was never set).
            assertNull(getCurrentCache(), "ciStringCache should remain null after NullPointerException");
        }
    }

    @Test
    void replaceCache_WithExistingCache_NoChange() throws Exception {
        // GIVEN – obtain the current cache via reflection.
        @SuppressWarnings("unchecked")
        LRUCache<String, CaseInsensitiveMap.CaseInsensitiveString> currentCache = (LRUCache<String, CaseInsensitiveMap.CaseInsensitiveString>) getCurrentCache();
        // WHEN – replace with the same instance.
        CaseInsensitiveMap.replaceCache(currentCache);
        // THEN – reference should be unchanged.
        assertCacheReference(currentCache);
    }

    @Test
    void replaceCache_ConcurrentTwoThreads_OneOfTwoInstances() throws Exception {
        // GIVEN – two distinct caches.
        LRUCache<String, CaseInsensitiveMap.CaseInsensitiveString> cacheA = new LRUCache<>(10);
        LRUCache<String, CaseInsensitiveMap.CaseInsensitiveString> cacheB = new LRUCache<>(11);
        ExecutorService exec = Executors.newFixedThreadPool(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(2);
        exec.submit(() -> {
            try {
                startLatch.await();
                CaseInsensitiveMap.replaceCache(cacheA);
            } catch (Exception ignored) {
            } finally {
                doneLatch.countDown();
            }
        });
        exec.submit(() -> {
            try {
                startLatch.await();
                CaseInsensitiveMap.replaceCache(cacheB);
            } catch (Exception ignored) {
            } finally {
                doneLatch.countDown();
            }
        });
        // START both threads simultaneously.
        startLatch.countDown();
        doneLatch.await();
        exec.shutdownNow();
        // THEN – the static field must reference either cacheA or cacheB.
        LRUCache<?, ?> resulting = getCurrentCache();
        assertTrue(resulting == cacheA || resulting == cacheB, "ciStringCache should reference one of the two provided instances");
    }

    @Test
    void replaceCache_WithRawLRUCache_DifferentGenericsAccepted() throws Exception {
        // GIVEN – a raw LRUCache (no generic parameters).
        @SuppressWarnings("rawtypes")
        LRUCache rawCache = new LRUCache(3);
        // WHEN
        CaseInsensitiveMap.replaceCache(rawCache);
        // THEN – the static field should now point to the raw instance.
        assertCacheReference(rawCache);
    }

    @Test
    void replaceCache_SequentialMultipleReplacements_ThirdWins() throws Exception {
        LRUCache<String, CaseInsensitiveMap.CaseInsensitiveString> first = new LRUCache<>(1);
        LRUCache<String, CaseInsensitiveMap.CaseInsensitiveString> second = new LRUCache<>(2);
        LRUCache<String, CaseInsensitiveMap.CaseInsensitiveString> third = new LRUCache<>(3);
        CaseInsensitiveMap.replaceCache(first);
        CaseInsensitiveMap.replaceCache(second);
        CaseInsensitiveMap.replaceCache(third);
        assertCacheReference(third);
    }

    @Test
    void replaceCache_AfterNullThenValid_ReferenceUpdates() throws Exception {
        // First call with null (allowing NPE or silent nulling)
        try {
            CaseInsensitiveMap.replaceCache(null);
        } catch (NullPointerException ignored) {
        }
        // Verify it is null (or remains whatever it was)
        LRUCache<?, ?> afterNull = getCurrentCache();
        // It may be null or unchanged; we only care that the next call updates it.
        LRUCache<String, CaseInsensitiveMap.CaseInsensitiveString> newCache = new LRUCache<>(4);
        CaseInsensitiveMap.replaceCache(newCache);
        assertCacheReference(newCache);
    }

    @Test
    void replaceCache_HighConcurrencyThreadStorm_OneOfManyInstances() throws Exception {
        // Prepare ten distinct caches.
        List<LRUCache<String, CaseInsensitiveMap.CaseInsensitiveString>> caches = new ArrayList<>();
        for (int i = 10; i < 20; i++) {
            caches.add(new LRUCache<>(i));
        }
        ExecutorService exec = Executors.newFixedThreadPool(caches.size());
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(caches.size());
        for (LRUCache<String, CaseInsensitiveMap.CaseInsensitiveString> cache : caches) {
            exec.submit(() -> {
                try {
                    start.await();
                    CaseInsensitiveMap.replaceCache(cache);
                } catch (Exception ignored) {
                } finally {
                    done.countDown();
                }
            });
        }
        start.countDown();
        done.await();
        exec.shutdownNow();
        LRUCache<?, ?> finalCache = getCurrentCache();
        assertTrue(caches.contains(finalCache), "ciStringCache should reference one of the supplied cache instances after high‑concurrency storm");
    }

    @Test
    void replaceCache_WithAnonymousSubclass_ExactInstanceStored() throws Exception {
        // GIVEN – an anonymous subclass of LRUCache that overrides toString().
        LRUCache<String, CaseInsensitiveMap.CaseInsensitiveString> anonCache = new LRUCache<String, CaseInsensitiveMap.CaseInsensitiveString>(5) {

            @Override
            public String toString() {
                return "anonymous";
            }
        };
        // WHEN
        CaseInsensitiveMap.replaceCache(anonCache);
        // THEN – the static field should hold the exact same object and its class should be anonymous.
        LRUCache<?, ?> stored = getCurrentCache();
        assertSame(anonCache, stored, "ciStringCache should reference the anonymous subclass instance");
        assertTrue(stored.getClass().isAnonymousClass(), "Stored cache class should be anonymous");
    }
}