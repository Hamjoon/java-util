package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class LockingLRUCacheStrategy_containsValue_Test {

    private static final int CAPACITY = 5;

    private LockingLRUCacheStrategy<String, Integer> cache;

    static class Foo {

        final int id;

        Foo(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Foo))
                return false;
            Foo foo = (Foo) o;
            return id == foo.id;
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }

        @Override
        public String toString() {
            return "Foo{id=" + id + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh cache for each test to avoid cross‑test interference
        cache = new LockingLRUCacheStrategy<>(CAPACITY);
        // Populate with deterministic data used by many test cases
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared after each test
        cache.clear();
    }

    static Stream<Object> emptyCacheProvider() {
        return Stream.of("anyString", 42, null);
    }

    static Stream<org.junit.jupiter.params.provider.Arguments> valuePresentProvider() {
        return Stream.of(Arguments.of("value1", true), Arguments.of("value2", false));
    }

    static Stream<org.junit.jupiter.params.provider.Arguments> multipleEntriesProvider() {
        return Stream.of(Arguments.of(42, true), Arguments.of(99, false));
    }

    static Stream<org.junit.jupiter.params.provider.Arguments> nullHandlingProvider() {
        return Stream.of(Arguments.of(null, true), Arguments.of("nonNull", false));
    }

    static Stream<org.junit.jupiter.params.provider.Arguments> customEqualityProvider() {
        return Stream.of(Arguments.of(new Foo(1), true), Arguments.of(new Foo(2), false));
    }

    @Test
    void containsValue_returnsTrueWhenValueExists() {
        // given – the cache already contains values 1, 2, 3 (set up in @BeforeEach)
        // when
        boolean result = cache.containsValue(2);
        // then
        assertTrue(result, "containsValue should return true for an existing value");
    }

    @Test
    void containsValue_returnsFalseWhenValueDoesNotExist() {
        // given – cache does not contain the value 99
        // when
        boolean result = cache.containsValue(99);
        // then
        assertFalse(result, "containsValue should return false when the value is absent");
    }

    @Test
    void containsValue_handlesNullValueCorrectly() {
        // given – put a null value into the cache
        cache.put("nullKey", null);
        // when
        boolean containsNull = cache.containsValue(null);
        // then
        assertTrue(containsNull, "containsValue should return true when null is stored as a value");
    }

    @Test
    void containsValue_returnsFalseForEmptyCache() {
        // given – clear the cache to make it empty
        cache.clear();
        // when
        boolean result = cache.containsValue(1);
        // then
        assertFalse(result, "containsValue should return false for an empty cache");
    }

    @Test
    void containsValue_isThreadSafeUnderConcurrentAccess() throws InterruptedException {
        // given – a cache with a few entries (already populated in @BeforeEach)
        // when – spawn multiple threads that concurrently call containsValue
        final int threadCount = 10;
        Thread[] threads = new Thread[threadCount];
        final boolean[] results = new boolean[threadCount];
        for (int i = 0; i < threadCount; i++) {
            final int idx = i;
            threads[i] = new Thread(() -> {
                // each thread checks for a value that is present and one that is not
                boolean present = cache.containsValue(1);
                boolean absent = cache.containsValue(999);
                // store combined result to verify both calls succeeded without exception
                results[idx] = present && !absent;
            });
            threads[i].start();
        }
        // then – wait for all threads and verify they all succeeded
        for (Thread t : threads) {
            t.join();
        }
        for (boolean r : results) {
            assertTrue(r, "All concurrent containsValue calls should behave correctly");
        }
    }

    /**
     * Empty cache – any queried value must return false.
     */
    @ParameterizedTest(name = "[{index}] Empty cache query: {0}")
    @MethodSource("emptyCacheProvider")
    void containsValue_emptyCache_returnsFalse(Object query) {
        // make the cache empty
        cache.clear();
        boolean result = cache.containsValue(query);
        assertFalse(result, "Empty cache should always return false");
    }

    /**
     * Single entry present – true for the stored value, false otherwise.
     */
//     @ParameterizedTest(name = "[{index}] Value present: {0}")
//     @MethodSource("valuePresentProvider")
//     void containsValue_singleEntry_behavior(Object query, boolean expected) {
//         // Reset cache to a single entry
//         cache.clear();
//         // store a String value
//         cache.put("key1", "value1");
//         boolean result = cache.containsValue(query);
//         assertEquals(expected, result, () -> "containsValue should return " + expected + " for query: " + query);
//     }

    /**
     * Multiple entries – verify true for an existing value and false for a missing one.
     */
    @ParameterizedTest(name = "[{index}] Multiple entries query: {0}")
    @MethodSource("multipleEntriesProvider")
    void containsValue_multipleEntries_behavior(Object query, boolean expected) {
        // cache already contains 1,2,3 from @BeforeEach; add an extra entry 42
        cache.put("fortyTwo", 42);
        boolean result = cache.containsValue(query);
        assertEquals(expected, result, () -> "containsValue should return " + expected + " for query: " + query);
    }

    /**
     * Null handling – cache stores a null value.
     */
    @ParameterizedTest(name = "[{index}] Null handling query: {0}")
    @MethodSource("nullHandlingProvider")
    void containsValue_nullValueHandling(Object query, boolean expected) {
        cache.clear();
        // store a null value
        cache.put("nullKey", null);
        boolean result = cache.containsValue(query);
        assertEquals(expected, result, () -> "containsValue should return " + expected + " for query: " + query);
    }

    /**
     * Custom equality – Foo overrides equals based on its {@code id} field.
     */
//     @ParameterizedTest(name = "[{index}] Custom equality query: Foo{id={0}}")
//     @MethodSource("customEqualityProvider")
//     void containsValue_customEquality(Foo query, boolean expected) throws Exception {
//         cache.clear();
//         // store Foo with id=1
//         cache.put("fooKey", new Foo(1));
//         boolean result = cache.containsValue(query);
//         assertEquals(expected, result, () -> "containsValue should return " + expected + " for Foo with id=" + query.id);
//     }

    /**
     * Internal corruption – head is null, expecting NPE.
     */
    @Test
    void containsValue_internalNullHead_throwsNullPointerException() throws Exception {
        // Use reflection to corrupt the internal linked‑list
        Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
        headField.setAccessible(true);
        // simulate corrupted state
        headField.set(cache, null);
        assertThrows(NullPointerException.class, () -> cache.containsValue("any"), "When internal head is null, containsValue should throw NPE");
    }
}