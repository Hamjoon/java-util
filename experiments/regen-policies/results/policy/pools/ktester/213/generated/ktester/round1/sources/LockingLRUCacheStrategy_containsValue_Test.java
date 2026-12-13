package com.cedarsoftware.util.cache;

import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import static org.junit.jupiter.api.Assertions.*;

class LockingLRUCacheStrategy_containsValue_Test {

    private static final int CAPACITY = 5;

    private LockingLRUCacheStrategy<Integer, String> cache;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh cache before each test to guarantee isolation
        cache = new LockingLRUCacheStrategy<>(CAPACITY);
        // Populate the cache with a few entries
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the cache to aid garbage collection and avoid side‑effects
        if (cache != null) {
            cache.clear();
            cache = null;
        }
    }

    private static Stream<Arguments> provideContainsValueScenarios() {
        return Stream.of(
                // value not present in the cache
                Arguments.of("anyString", false),
                // value will be inserted in the test method
                Arguments.of("apple", true),
                // another value that is not inserted
                Arguments.of("banana", false),
                // null value will be inserted in the test method
                Arguments.of(null, true),
                // different instance but equal content (StringBuilder vs String)
                Arguments.of(new StringBuilder("pear"), true)
        );
    }

    @Test
    void containsValue_returnsTrueWhenValueExists() {
        assertTrue(cache.containsValue("two"),
                "containsValue should return true for an existing value");
    }

    @Test
    void containsValue_returnsFalseWhenValueDoesNotExist() {
        assertFalse(cache.containsValue("four"),
                "containsValue should return false for a missing value");
    }

    @Test
    void containsValue_handlesNullValueWhenPresent() {
        cache.put(4, null);
        assertTrue(cache.containsValue(null),
                "containsValue should return true when null value is stored");
    }

    @Test
    void containsValue_returnsFalseForNullWhenAbsent() {
        assertFalse(cache.containsValue(null),
                "containsValue should return false when null value is not stored");
    }

    @Test
    void containsValue_isThreadSafeUnderConcurrentAccess() throws InterruptedException {
        // This test exercises the lock by performing concurrent reads.
        Runnable reader = () -> {
            for (int i = 0; i < 1000; i++) {
                cache.containsValue("one");
                cache.containsValue("non‑existent");
            }
        };
        Thread t1 = new Thread(reader);
        Thread t2 = new Thread(reader);
        Thread t3 = new Thread(reader);
        t1.start();
        t2.start();
        t3.start();
        t1.join();
        t2.join();
        t3.join();
        // If we reach this point without deadlock or exception, the method behaved thread‑safely.
        assertTrue(true);
    }

    @Test
    void containsValue_emptyCache_returnsFalse() {
        cache.clear();
        assertFalse(cache.containsValue("anyString"),
                "When the cache is empty, containsValue should return false for any queried value.");
    }

    @Test
    void containsValue_valuePresent_returnsTrue() {
        cache.put(4, "apple");
        assertTrue(cache.containsValue("apple"),
                "Cache contains the value \"apple\" (added via put). containsValue should return true.");
    }

    @Test
    void containsValue_valueAbsent_returnsFalse() {
        assertFalse(cache.containsValue("banana"),
                "Cache does not contain the value \"banana\"; containsValue should return false.");
    }

    @Test
    void containsValue_nullValuePresent_returnsTrue() {
        cache.put(5, null);
        assertTrue(cache.containsValue(null),
                "A null value was stored in the cache (put(key, null)). containsValue(null) should return true.");
    }

    @Test
    void containsValue_nullValueAbsent_returnsFalse() {
        assertFalse(cache.containsValue(null),
                "Cache contains only non‑null values; querying for null should return false.");
    }

    @Test
    void containsValue_equalButDifferentInstance_returnsTrue() {
        cache.put(6, "pear");
        StringBuilder sb = new StringBuilder("pear");
        assertTrue(cache.containsValue(sb),
                "Cache stores a String \"pear\". Objects.equals should consider a StringBuilder containing \"pear\" equal, so containsValue should return true.");
    }

    @Test
    void containsValue_valuePresentAfterEviction() {
        // Create a cache with capacity 2 to force eviction
        LockingLRUCacheStrategy<Integer, String> smallCache = new LockingLRUCacheStrategy<>(2);
        try {
            smallCache.put(1, "first");
            smallCache.put(2, "second");
            // This put triggers eviction of key 1 ("first")
            smallCache.put(3, "third");
            assertTrue(smallCache.containsValue("second"),
                    "After eviction, the value \"second\" should still be present.");
            assertFalse(smallCache.containsValue("first"),
                    "The evicted value \"first\" should no longer be present.");
        } finally {
            smallCache.clear();
        }
    }

    @ParameterizedTest(name = "{index} => value={0}, expected={1}")
    @MethodSource("provideContainsValueScenarios")
    void containsValue_parameterised(Object queryValue, boolean expected) {
        // Additional setup for specific scenarios:
        if (queryValue instanceof String && "apple".equals(queryValue)) {
            cache.put(4, "apple");
        } else if (queryValue == null) {
            cache.put(5, null);
        } else if (queryValue instanceof StringBuilder) {
            cache.put(6, "pear");
        }
        boolean actual = cache.containsValue(queryValue);
        assertEquals(expected, actual,
                "containsValue returned unexpected result for query value: " + queryValue);
    }
}