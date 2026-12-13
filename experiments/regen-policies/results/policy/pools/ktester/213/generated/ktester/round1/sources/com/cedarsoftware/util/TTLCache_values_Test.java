package com.cedarsoftware.util;

import org.junit.jupiter.api.*;

import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class) // No mocks are actually needed, but kept from the template
class TTLCache_values_Test{

    private TTLCache<Integer, String> ttlCache;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources to initialise besides the cache shutdown hook,
        // which will be called in teardownAfterAll().
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a long TTL so that entries do not expire during the test execution.
        ttlCache = new TTLCache<>(10_000, -1);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared between tests to avoid cross‑test contamination.
        if (ttlCache != null) {
            ttlCache.clear();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the background purge thread used by TTLCache.
        TTLCache.shutdown();
    }

    @Test
    void valuesReturnsAllCurrentValues() {
        ttlCache.put(1, "one");
        ttlCache.put(2, "two");
        ttlCache.put(3, "three");

        Collection<String> values = ttlCache.values();

        // The returned collection should contain exactly the three values we inserted.
        assertEquals(3, values.size(), "Expected three values in the collection");
        assertTrue(values.containsAll(List.of("one", "two", "three")),
                "Collection should contain all inserted values");
    }

    @Test
    void valuesReflectsRemoval() {
        ttlCache.put(10, "ten");
        ttlCache.put(20, "twenty");

        // Remove one entry and then query values.
        ttlCache.remove(10);

        Collection<String> values = ttlCache.values();

        assertEquals(1, values.size(), "Only one value should remain after removal");
        assertTrue(values.contains("twenty"));
        assertFalse(values.contains("ten"));
    }

    @Test
    void valuesOnEmptyCacheReturnsEmptyCollection() {
        assertTrue(ttlCache.isEmpty(), "Cache should start empty");
        Collection<String> values = ttlCache.values();
        assertNotNull(values, "values() must never return null");
        assertTrue(values.isEmpty(), "values() should be empty for an empty cache");
    }

    @Test
    void valuesReturnedIsIndependentOfCache() {
        ttlCache.put(5, "five");
        ttlCache.put(6, "six");

        Collection<String> values = ttlCache.values();

        // Modify the returned collection – this must not affect the cache itself.
        if (values instanceof java.util.List) {
            ((java.util.List<String>) values).clear();
        }

        // The cache should still contain its entries.
        assertEquals(2, ttlCache.size(), "Cache size must remain unchanged after mutating the returned collection");
        assertTrue(ttlCache.containsKey(5));
        assertTrue(ttlCache.containsKey(6));
    }
}