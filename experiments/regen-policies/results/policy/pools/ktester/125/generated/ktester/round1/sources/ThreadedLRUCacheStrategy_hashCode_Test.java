package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Stream;

class ThreadedLRUCacheStrategy_hashCode_Test {

    /**
     * Cache instance used in the tests.
     */
    private ThreadedLRUCacheStrategy<String, String> cache;

    /**
     * Parameter holder for the normal (non‑exceptional) test cases.
     */
    private static class NormalCase {

        final String description;

        // in the order they will be put()
        final List<Map.Entry<Object, Object>> entries;

        final int expectedHash;

        NormalCase(String description, List<Map.Entry<Object, Object>> entries, int expectedHash) {
            this.description = description;
            this.entries = entries;
            this.expectedHash = expectedHash;
        }
    }

    /**
     * Simple dummy object whose hashCode is the supplied id.
     */
    private static class Dummy {

        private final int id;

        Dummy(int id) {
            this.id = id;
        }

        @Override
        public int hashCode() {
            return id;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof Dummy) && ((Dummy) o).id == this.id;
        }
    }

    /**
     * Object whose hashCode deliberately throws an IllegalStateException.
     */
    private static class BadHashObject {

        @Override
        public int hashCode() {
            throw new IllegalStateException("BadHashObject hashCode failure");
        }

        @Override
        public boolean equals(Object o) {
            return this == o;
        }
    }

    /**
     * Create a fresh cache before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        // capacity = 10, cleanup delay = 100 ms – values are arbitrary but valid.
        cache = new ThreadedLRUCacheStrategy<>(10, 100);
    }

    /**
     * Clear the cache after each test to avoid cross‑test contamination.
     */
    @AfterEach
    void teardownAfterEach() {
        if (cache != null) {
            try {
                cache.clear();
            } catch (NullPointerException ignored) {
                // The cache's internal map was deliberately nulled for a test;
                // ignore the NPE so the test framework can continue.
            }
        }
    }

    /**
     * Shut down the shared scheduler once all tests have finished.
     */
    @AfterAll
    static void teardownAfterAll() {
        ThreadedLRUCacheStrategy.shutdown();
    }

    /**
     * Supplies the normal test cases defined in the JSON specification.
     */
    private static Stream<NormalCase> normalCasesProvider() {
        return Stream.of(// 1. Empty cache – expected 1
        new NormalCase("Empty cache – no entries have been put; hashCode should return the initial value 1.", Collections.emptyList(), 1), // 2. Single entry (Integer 42 -> "foo")
        new NormalCase("Single entry with non‑null key (Integer 42) and non‑null value (String \"foo\").", Collections.singletonList(new AbstractMap.SimpleEntry<>(42, "foo")), ((31 * 1 + 42) * 31 + "foo".hashCode())), // 3. Single entry (null key -> "bar")
        new NormalCase("Single entry where the key is null and the value is a non‑null String \"bar\".", Collections.singletonList(new AbstractMap.SimpleEntry<>(null, "bar")), ((31 * 1 + 0) * 31 + "bar".hashCode())), // 4. Single entry (Integer 7 -> null value)
        new NormalCase("Single entry with a non‑null key (Integer 7) and a null value.", Collections.singletonList(new AbstractMap.SimpleEntry<>(7, null)), ((31 * 1 + 7) * 31 + 0)), // 5. Single entry (null key -> null value)
        new NormalCase("Single entry where both key and value are null.", Collections.singletonList(new AbstractMap.SimpleEntry<>(null, null)), ((31 * 1 + 0) * 31 + 0)), // 6. Duplicate key replacement (5 -> 10, then 5 -> 10 again)
        new NormalCase("Duplicate key replacement: put key 5 with value 10 twice; final cache contains a single entry.", Arrays.asList(new AbstractMap.SimpleEntry<>(5, 10), new AbstractMap.SimpleEntry<>(5, 10)), ((31 * 1 + 5) * 31 + 10)), // 7. Custom objects with overridden hashCode
        new NormalCase("Entry using custom objects with overridden hashCode (Dummy with id 3 and 4).", Collections.singletonList(new AbstractMap.SimpleEntry<>(new Dummy(3), new Dummy(4))), ((31 * 1 + new Dummy(3).hashCode()) * 31 + new Dummy(4).hashCode())));
    }

    /**
     * An empty cache should return the seed value 1.
     */
    @Test
    void hashCodeEmptyCache() {
        assertEquals(1, cache.hashCode(), "hashCode of an empty ThreadedLRUCacheStrategy should be 1");
    }

    /**
     * Changing the contents of the cache must affect the hash code.
     */
    @Test
    void hashCodeChangesAfterModification() {
        cache.put("x", "1");
        int hashAfterFirstPut = cache.hashCode();
        cache.put("y", "2");
        int hashAfterSecondPut = cache.hashCode();
        assertNotEquals(hashAfterFirstPut, hashAfterSecondPut, "hashCode must change when new entries are added");
        cache.remove("x");
        int hashAfterRemove = cache.hashCode();
        assertNotEquals(hashAfterSecondPut, hashAfterRemove, "hashCode must change when entries are removed");
    }

    @Test
    void hashCode_NullInternalCache_throwsNullPointerException() throws Exception {
        // Use reflection to set the private 'cache' field to null.
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        cacheField.set(cache, null);
        assertThrows(NullPointerException.class, cache::hashCode, "When the internal cache field is null, hashCode() should throw NullPointerException");
    }

    @Test
    void hashCode_NullNodeInValues_throwsNullPointerException() throws Exception {
        // Mock a ConcurrentMap whose values() collection contains a single null element.
        @SuppressWarnings("unchecked")
        ConcurrentMap mockMap = Mockito.mock(ConcurrentMap.class);
        Mockito.when(mockMap.values()).thenReturn(Collections.singletonList(null));
        // Inject the mock via reflection.
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        cacheField.set(cache, mockMap);
        assertThrows(NullPointerException.class, cache::hashCode, "Iterating over a null Node should cause NullPointerException");
    }
}
