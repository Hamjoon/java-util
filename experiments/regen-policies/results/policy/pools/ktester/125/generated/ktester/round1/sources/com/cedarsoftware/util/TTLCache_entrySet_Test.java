package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.condition.EnabledIf;

@ExtendWith(MockitoExtension.class)
class TTLCache_entrySet_Test {

    /**
     * Cache used for most tests – a long TTL so entries do not expire during the test.
     */
    private TTLCache<Integer, String> cache;

    /**
     * Cache used for expiration‑related tests – short TTL and a short cleanup interval.
     */
    private TTLCache<Integer, String> expiringCache;

    @BeforeEach
    void setupBeforeEach() {
        // A “stable” cache – TTL far larger than the test execution time.
        cache = new TTLCache<>(60_000L, -1, 30_000L);
        // Cache that will expire entries quickly; used only in the expiration test.
        expiringCache = new TTLCache<>(200L, -1, 50L);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the caches so that a subsequent test starts with a clean state.
        if (cache != null) {
            cache.clear();
        }
        if (expiringCache != null) {
            expiringCache.clear();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared background thread used by TTLCache.
        TTLCache.shutdown();
    }

    /**
     * Supplies the description and assertion for each basic‑property case.
     */
    private static Stream<Arguments> basicPropertiesProvider() {
        return Stream.of(// 1. entrySet() must never return null.
        Arguments.of("non‑null Set instance", (Runnable) () -> {
            TTLCache<Integer, String> c = new TTLCache<>(60_000L, -1, 30_000L);
            Set<Map.Entry<Integer, String>> set = c.entrySet();
            assertNotNull(set, "entrySet() should never return null");
        }), // 2. Empty cache → size == 0.
        Arguments.of("size == 0 for empty cache", (Runnable) () -> {
            TTLCache<Integer, String> c = new TTLCache<>(60_000L, -1, 30_000L);
            assertEquals(0, c.entrySet().size(), "entrySet size must be 0 when the cache is empty");
        }), // 3. iterator().hasNext() == false for empty cache.
        Arguments.of("iterator().hasNext() == false for empty cache", (Runnable) () -> {
            TTLCache<Integer, String> c = new TTLCache<>(60_000L, -1, 30_000L);
            Iterator<Map.Entry<Integer, String>> it = c.entrySet().iterator();
            assertFalse(it.hasNext(), "Iterator over an empty entrySet should report hasNext() == false");
        }));
    }

    @Test
    void entrySetReflectsCurrentContents() {
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        // The set should contain exactly the three entries we added.
        assertEquals(3, entrySet.size(), "entrySet size must match number of entries");
        assertTrue(entrySet.contains(Map.entry(1, "A")));
        assertTrue(entrySet.contains(Map.entry(2, "B")));
        assertTrue(entrySet.contains(Map.entry(3, "C")));
    }

    @Test
    void entrySetIsLiveAfterPut() {
        cache.put(1, "A");
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        assertEquals(1, entrySet.size());
        // Add another mapping after we have obtained the view.
        cache.put(2, "B");
        assertEquals(2, entrySet.size(), "entrySet must reflect new entries added after creation");
        assertTrue(entrySet.contains(Map.entry(2, "B")));
    }

    @Test
    void entrySetIteratorTraversesAllEntries() {
        cache.put(10, "X");
        cache.put(20, "Y");
        cache.put(30, "Z");
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        Iterator<Map.Entry<Integer, String>> it = entrySet.iterator();
        // Collect entries while iterating.
        int count = 0;
        while (it.hasNext()) {
            Map.Entry<Integer, String> e = it.next();
            assertNotNull(e.getKey());
            assertNotNull(e.getValue());
            count++;
        }
        assertEquals(3, count, "Iterator must visit exactly three entries");
    }

    @Test
    void entrySetIteratorRemoveUpdatesCache() {
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        Iterator<Map.Entry<Integer, String>> it = cache.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, String> e = it.next();
            if (e.getKey().equals(2)) {
                // remove via iterator
                it.remove();
            }
        }
        // After removal, the underlying cache must no longer contain the entry.
        assertEquals(2, cache.size());
        assertNull(cache.get(2), "Key 2 should have been removed via entrySet iterator");
        assertTrue(cache.containsKey(1));
        assertTrue(cache.containsKey(3));
    }

    @Test
    void entrySetRemoveAllClearsCache() {
        cache.put(5, "V");
        cache.put(6, "W");
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        entrySet.clear();
        assertTrue(cache.isEmpty(), "Clearing the entrySet must clear the underlying cache");
        assertEquals(0, cache.size());
    }

    @Test
    @EnabledIf("com.cedarsoftware.util.TestUtil#isReleaseMode")
    void entrySetDoesNotExposeExpiredEntries() throws InterruptedException {
        // Populate the cache with a very short TTL.
        expiringCache.put(1, "A");
        expiringCache.put(2, "B");
        expiringCache.put(3, "C");
        // Ensure the entries are present initially.
        assertEquals(3, expiringCache.size());
        // Wait long enough for the TTL to elapse and the background purge task to run.
        // > ttl (200 ms) and > cleanup interval (50 ms)
        Thread.sleep(350);
        // The entrySet view must be empty because all entries have expired.
        Set<Map.Entry<Integer, String>> entrySet = expiringCache.entrySet();
        assertTrue(entrySet.isEmpty(), "Expired entries must not appear in entrySet");
        assertEquals(0, expiringCache.size(), "Cache size must be zero after expiration");
    }

    /**
     * Basic sanity checks for a freshly created cache.
     *
     * <p>All cases are supplied via {@link #basicPropertiesProvider()}.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("basicPropertiesProvider")
    void entrySetBasicProperties(String description, Runnable assertion) {
        // The cache is freshly created in {@code @BeforeEach}, so it is empty.
        assertion.run();
    }

    /**
     * Verify that a live view obtained before modifications reflects those changes.
     */
    @Test
    void entrySetLiveViewReflectsRemovalViaMap() {
        // Populate cache with two entries.
        cache.put(10, "Ten");
        cache.put(20, "Twenty");
        // Obtain the view *before* removal.
        Set<Map.Entry<Integer, String>> view = cache.entrySet();
        assertEquals(2, view.size(), "Pre‑condition: view must contain two entries");
        // Remove one entry directly via the map API.
        cache.remove(10);
        // The view should now have size 1 and no longer contain the removed entry.
        assertEquals(1, view.size(), "entrySet view must shrink after map.remove()");
        assertFalse(view.contains(Map.entry(10, "Ten")), "Removed entry must no longer be present in the entrySet view");
        assertTrue(view.contains(Map.entry(20, "Twenty")), "Remaining entry must still be present in the entrySet view");
    }

    /**
     * After obtaining an {@code entrySet}, adding a new mapping should be visible via
     * {@code contains(...)} on the same view.
     */
    @Test
    void entrySetLiveViewContainsNewlyAddedEntry() {
        // Obtain a view from an empty cache.
        Set<Map.Entry<Integer, String>> view = cache.entrySet();
        assertTrue(view.isEmpty(), "Initial view should be empty");
        // Add a new entry via the map.
        cache.put(99, "Ninety‑Nine");
        // The view must now contain the newly added entry.
        assertEquals(1, view.size(), "View size must reflect the newly added entry");
        assertTrue(view.contains(Map.entry(99, "Ninety‑Nine")), "entrySet view must contain the entry added after the view was obtained");
    }

    /**
     * Parameterised test for the scenario where an {@code entrySet} is obtained,
     * then a single entry is added. This mirrors the JSON case
     * “size == 1 after put when entrySet was obtained earlier”.
     */
    @Test
    void entrySetSizeAfterPutWhenObtainedEarlier() {
        // Obtain the view while the cache is empty.
        Set<Map.Entry<Integer, String>> view = cache.entrySet();
        assertEquals(0, view.size());
        // Add one entry.
        cache.put(1, "One");
        // The view must now report size 1.
        assertEquals(1, view.size(), "entrySet size must be 1 after a put operation performed after view acquisition");
    }

    /**
     * Parameterised test for the scenario where an {@code entrySet} is obtained,
     * then an entry is removed via {@code map.remove}. This mirrors the JSON case
     * “size == 0 after remove when entrySet was obtained earlier”.
     */
    @Test
    void entrySetSizeAfterRemoveWhenObtainedEarlier() {
        // Populate with two entries.
        cache.put(1, "One");
        cache.put(2, "Two");
        // Obtain the view.
        Set<Map.Entry<Integer, String>> view = cache.entrySet();
        assertEquals(2, view.size());
        // Remove one key via the map API.
        cache.remove(1);
        // The view should now have size 1.
        assertEquals(1, view.size(), "entrySet size must reflect removal performed via map.remove after view acquisition");
    }

    /**
     * Verify that {@code entrySet().contains(...)} works for a newly added entry
     * after the view has been retrieved. This directly corresponds to the JSON case
     * “contains(entry) returns true for a newly added entry after entrySet was retrieved”.
     */
    @Test
    void entrySetContainsNewEntryAfterRetrieval() {
        // Retrieve the view from an empty cache.
        Set<Map.Entry<Integer, String>> view = cache.entrySet();
        // Add a new mapping.
        cache.put(42, "Answer");
        // Verify that the view now reports the presence of the new entry.
        assertTrue(view.contains(Map.entry(42, "Answer")), "entrySet view must contain the entry added after the view was retrieved");
    }
}