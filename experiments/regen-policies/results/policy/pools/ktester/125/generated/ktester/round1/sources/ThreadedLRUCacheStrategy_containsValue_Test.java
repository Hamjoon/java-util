package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Stream;
import java.util.function.Consumer;

@ExtendWith(MockitoExtension.class)
class ThreadedLRUCacheStrategy_containsValue_Test {

    /**
     * Cache instance used in each test.
     */
    private ThreadedLRUCacheStrategy<String, String> cache;

    /**
     * Common capacity for the cache used in tests.
     */
    private static final int CAPACITY = 3;

    /**
     * Short cleanup delay to avoid long waits during test execution.
     */
    private static final int CLEANUP_DELAY_MILLIS = 50;

    /**
     * Default small capacity – sufficient for the majority of tests.
     */
    private static final int SMALL_CAPACITY = 3;

    /**
     * Simple value object with proper {@code equals}/{@code hashCode}.
     */
    private static final class CustomKey {

        private final int id;

        CustomKey(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof CustomKey) && ((CustomKey) o).id == this.id;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(id);
        }

        @Override
        public String toString() {
            return "CustomKey{" + id + '}';
        }
    }

    /**
     * Value whose {@code equals} method always throws an {@link IllegalStateException}.
     */
    private static final class BadEquals {

        @Override
        public boolean equals(Object obj) {
            throw new IllegalStateException("BadEquals.equals invoked");
        }

        @Override
        public int hashCode() {
            return 0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The generic type is <String, Object> because some tests store non‑String values.
        cache = new ThreadedLRUCacheStrategy<>(SMALL_CAPACITY, CLEANUP_DELAY_MILLIS);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared so that subsequent tests start from a clean state.
        if (cache != null) {
            cache.clear();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared scheduler used by all ThreadedLRUCacheStrategy instances.
        ThreadedLRUCacheStrategy.shutdown();
        // Give the scheduler a moment to terminate cleanly.
        try {
            TimeUnit.MILLISECONDS.sleep(10);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }

    private static Stream<Arguments> basicContainsValueProvider() {
        return Stream.of(// empty cache – should return false for any value
        Arguments.of("When the cache is empty, containsValue should return false for any searched value.", (Consumer<ThreadedLRUCacheStrategy<String, Object>>) c -> {
        }, /* no entries */
        "any", false), // single entry with value "apple"
        Arguments.of("Cache contains a single entry with value \"apple\"; searching for \"apple\" should return true.", (Consumer<ThreadedLRUCacheStrategy<String, Object>>) c -> c.put("k1", "apple"), "apple", true), // multiple entries, none matching "banana"
        Arguments.of("Cache holds several entries (\"apple\", \"cherry\", \"date\") none of which match \"banana\"; should return false.", (Consumer<ThreadedLRUCacheStrategy<String, Object>>) c -> {
            c.put("k1", "apple");
            c.put("k2", "cherry");
            c.put("k3", "date");
        }, "banana", false), // multiple entries, one matches "cherry"
        Arguments.of("Cache holds multiple entries and one of them has value \"cherry\"; containsValue should return true.", (Consumer<ThreadedLRUCacheStrategy<String, Object>>) c -> {
            c.put("k1", "apple");
            c.put("k2", "cherry");
            c.put("k3", "date");
        }, "cherry", true), // cache contains a null value
        Arguments.of("Cache contains an entry with a null value; searching for null should return true.", (Consumer<ThreadedLRUCacheStrategy<String, Object>>) c -> {
            c.put("nullKey", null);
            c.put("other", "value");
        }, null, true), // cache contains null value but query is non‑null
        Arguments.of("Cache contains a null value entry but the searched value is non‑null; should return false.", (Consumer<ThreadedLRUCacheStrategy<String, Object>>) c -> {
            c.put("nullKey", null);
            c.put("other", "value");
        }, "nonNull", false));
    }

    private static Stream<Arguments> additionalContainsValueProvider() {
        return Stream.of(// duplicate values under different keys
        Arguments.of("Cache contains two different keys mapping to the same value \"dup\"; should return true.", (Consumer<ThreadedLRUCacheStrategy<String, Object>>) c -> {
            c.put("k1", "dup");
            c.put("k2", "dup");
        }, "dup", true), // different String instances with same content
        Arguments.of("Cache stores a new String instance new String(\"test\"); containsValue should consider it equal.", (Consumer<ThreadedLRUCacheStrategy<String, Object>>) c -> c.put("k", new String("test")), "test", true), // type mismatch: Integer stored, String queried
        Arguments.of("Cache holds an Integer value 10. Searching for a String \"10\" should return false.", (Consumer<ThreadedLRUCacheStrategy<String, Object>>) c -> c.put("k", 10), "10", false), // custom object with proper equals
        Arguments.of("Cache contains a custom object instance (new CustomKey(5)) as value. Searching with another instance having the same logical state should return true.", (Consumer<ThreadedLRUCacheStrategy<String, Object>>) c -> c.put("k", new CustomKey(5)), new CustomKey(5), true), // entry added then removed before query
        Arguments.of("A key/value pair (\"k\", \"temp\") is added then removed; containsValue should return false.", (Consumer<ThreadedLRUCacheStrategy<String, Object>>) c -> {
            c.put("k", "temp");
            c.remove("k");
        }, "temp", false), // large cache – highest existing value
        Arguments.of("Cache is filled with 5,000 entries (\"0\"..\"4999\"); searching for \"4999\" should return true.", (Consumer<ThreadedLRUCacheStrategy<String, Object>>) c -> {
            ThreadedLRUCacheStrategy<String, Object> largeCache = new ThreadedLRUCacheStrategy<>(6000, CLEANUP_DELAY_MILLIS);
            for (int i = 0; i < 5000; i++) {
                largeCache.put("k" + i, String.valueOf(i));
            }
            replaceCacheInstance(c, largeCache);
        }, "4999", true), // large cache – non‑existent value
        Arguments.of("Using the same large cache (5,000 entries), searching for a non‑existent value \"5000\" should return false.", (Consumer<ThreadedLRUCacheStrategy<String, Object>>) c -> {
            ThreadedLRUCacheStrategy<String, Object> largeCache = new ThreadedLRUCacheStrategy<>(6000, CLEANUP_DELAY_MILLIS);
            for (int i = 0; i < 5000; i++) {
                largeCache.put("k" + i, String.valueOf(i));
            }
            replaceCacheInstance(c, largeCache);
        }, "5000", false));
    }

    /**
     * Helper that swaps the internal {@code cache} field of the test instance with another instance.
     */
    private static void replaceCacheInstance(ThreadedLRUCacheStrategy<String, Object> target, ThreadedLRUCacheStrategy<String, Object> replacement) {
        try {
            Field f = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
            f.setAccessible(true);
            f.set(target, getInternalConcurrentMap(replacement));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<Arguments> exceptionContainsValueProvider() {
        return Stream.of(// internal cache field set to null
        Arguments.of("Internal cache field is set to null via reflection; calling containsValue should throw NPE.", (Consumer<ThreadedLRUCacheStrategy<String, Object>>) ThreadedLRUCacheStrategy_containsValue_Test::nullifyCacheField, "any", NullPointerException.class), // null Node entry inside the map
        Arguments.of("Cache contains a null Node entry (inserted via reflection); iteration reaches the null node and dereferencing node.value causes NPE.", (Consumer<ThreadedLRUCacheStrategy<String, Object>>) ThreadedLRUCacheStrategy_containsValue_Test::insertNullNode, "any", NullPointerException.class), // searched value throws IllegalStateException from its equals()
        Arguments.of("The searched value's equals method throws IllegalStateException; Objects.equals propagates the exception.", (Consumer<ThreadedLRUCacheStrategy<String, Object>>) c -> {
        }, /* no corruption */
        new BadEquals(), IllegalStateException.class), // entry's value throws IllegalStateException from its equals()
        Arguments.of("A cache entry holds a value whose equals method throws IllegalStateException; Objects.equals propagates the exception.", (Consumer<ThreadedLRUCacheStrategy<String, Object>>) c -> c.put("k", new BadEquals()), "any", IllegalStateException.class));
    }

    /**
     * Sets the private {@code cache} field of the supplied instance to {@code null}.
     */
    private static void nullifyCacheField(ThreadedLRUCacheStrategy<String, Object> instance) {
        try {
            Field f = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
            f.setAccessible(true);
            f.set(instance, null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Inserts a {@code null} node into the internal map to trigger NPE during iteration.
     */
    private static void insertNullNode(ThreadedLRUCacheStrategy<String, Object> instance) {
        try {
            Field f = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            ConcurrentMap<String, ?> map = (ConcurrentMap<String, ?>) f.get(instance);
            // Directly put a null value for a key – the map permits null values because the
            // implementation uses a custom ConcurrentHashMap that is null‑safe.
            map.put("nullNodeKey", null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void containsValue_returnsTrueWhenValueExists() {
        // given
        cache.put("key1", "value1");
        cache.put("key2", "value2");
        // when
        boolean result = cache.containsValue("value1");
        // then
        assertTrue(result, "containsValue should return true for an existing value");
    }

    @Test
    void containsValue_returnsFalseWhenValueDoesNotExist() {
        // given
        cache.put("key1", "value1");
        cache.put("key2", "value2");
        // when
        boolean result = cache.containsValue("missing");
        // then
        assertFalse(result, "containsValue should return false when the value is not present");
    }

    @Test
    void containsValue_handlesNullValueCorrectly() {
        // given
        cache.put("nullKey", null);
        cache.put("someKey", "someValue");
        // when
        boolean containsNull = cache.containsValue(null);
        boolean containsNonNull = cache.containsValue("someValue");
        // then
        assertTrue(containsNull, "containsValue should return true for a stored null value");
        assertTrue(containsNonNull, "containsValue should return true for a stored non‑null value");
    }

    @Test
    void containsValue_returnsFalseAfterEntryRemoved() {
        // given
        cache.put("key1", "value1");
        cache.put("key2", "value2");
        // remove the entry that holds "value1"
        cache.remove("key1");
        // when
        boolean stillPresent = cache.containsValue("value1");
        boolean otherPresent = cache.containsValue("value2");
        // then
        assertFalse(stillPresent, "containsValue should return false after the entry is removed");
        assertTrue(otherPresent, "containsValue should still return true for values that remain");
    }

    /* -------------------------------------------------------------
     *  Group 1 – basic containsValue scenarios
     * ------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("basicContainsValueProvider")
//     void containsValue_basicScenarios(String description, Consumer<ThreadedLRUCacheStrategy<String, Object>> setup, Object query, boolean expected) {
//         // given
//         setup.accept(cache);
//         // when
//         boolean result = cache.containsValue(query);
//         // then
//         assertEquals(expected, result, description);
//     }

    /* -------------------------------------------------------------
     *  Group 2 – additional edge‑case scenarios
     * ------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("additionalContainsValueProvider")
//     void containsValue_additionalScenarios(String description, Consumer<ThreadedLRUCacheStrategy<String, Object>> setup, Object query, boolean expected) {
//         // given
//         setup.accept(cache);
//         // when
//         boolean result = cache.containsValue(query);
//         // then
//         assertEquals(expected, result, description);
//     }

    /**
     * Extracts the internal ConcurrentMap from a given cache instance via reflection.
     */
    @SuppressWarnings("unchecked")
    private static ConcurrentMap<String, ?> getInternalConcurrentMap(ThreadedLRUCacheStrategy<?, ?> cacheInstance) {
        try {
            Field f = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
            f.setAccessible(true);
            return (ConcurrentMap<String, ?>) f.get(cacheInstance);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* -------------------------------------------------------------
     *  Group 3 – exception scenarios (reflection‑based corruption)
     * ------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("exceptionContainsValueProvider")
//     void containsValue_exceptionScenarios(String description, Consumer<ThreadedLRUCacheStrategy<String, Object>> corrupt, Object query, Class<? extends Throwable> expectedException) {
//         // given – corrupt internal state
//         corrupt.accept(cache);
//         // when / then
//         assertThrows(expectedException, () -> cache.containsValue(query), description);
//     }
}