package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class ThreadedLRUCacheStrategy_containsValue_Test {

    private ThreadedLRUCacheStrategy<Integer, String> cache;

    /**
     * Creates a fresh cache instance for each test.  The capacity and cleanup delay are
     * deliberately small so the background purge task does not interfere with the
     * deterministic behaviour we are testing.
     */
    @BeforeEach
    void setupBeforeEach() {
        // capacity 5, cleanup delay 50 ms – small enough not to interfere with tests
        cache = new ThreadedLRUCacheStrategy<>(5, 50);
        cache.clear();
        // Common fixture for the parameterised tests that need a non‑empty cache.
        cache.put(1, "apple");
        // <-- value that the parameterised tests expect to be present
//         cache.put(2, 42);
        cache.put(3, "banana");
    }

    /**
     * Clears the cache after each test to avoid cross‑test contamination.
     */
    @AfterEach
    void teardownAfterEach() {
        if (cache != null) {
            cache.clear();
        }
    }

    /**
     * Shuts down the shared scheduler once all tests have finished.  This prevents
     * stray threads from keeping the JVM alive after the test suite completes.
     */
    @AfterAll
    static void teardownAfterAll() {
        ThreadedLRUCacheStrategy.shutdown();
    }

    private static Stream<Arguments> matchingNonNullProvider() {
        // Values that are present in the cache populated by @BeforeEach
        return Stream.of(Arguments.of("apple", true), Arguments.of(42, true));
    }

    private static Stream<Arguments> nonMatchingProvider() {
        return Stream.of(Arguments.of("orange", false), Arguments.of(100, false));
    }

    private static Stream<Arguments> emptyCacheProvider() {
        return Stream.of(Arguments.of("any", false), Arguments.of(null, false));
    }

    private static Stream<Arguments> objectsEqualsProvider() {
        // Different instances but equal according to Objects.equals()
        return Stream.of(Arguments.of(new String("apple"), true), Arguments.of(Integer.valueOf(42), true));
    }

    @Test
    void containsValue_returnsTrueWhenValueIsPresent() {
        // given – additional entries for this specific test
        cache.put(4, "one");
        cache.put(5, "two");
        cache.put(6, "three");
        // when
        boolean result = cache.containsValue("two");
        // then
        assertTrue(result, "containsValue should return true for an existing value");
    }

    @Test
    void containsValue_returnsFalseWhenValueIsAbsent() {
        // given
        cache.put(10, "ten");
        cache.put(20, "twenty");
        // when
        boolean result = cache.containsValue("thirty");
        // then
        assertFalse(result, "containsValue should return false when the value is not in the cache");
    }

    @Test
    void containsValue_handlesNullValueCorrectly() {
        // given
        cache.put(100, null);
        cache.put(200, "non-null");
        // when
        boolean containsNull = cache.containsValue(null);
        boolean containsNonNull = cache.containsValue("non-null");
        boolean containsMissing = cache.containsValue("missing");
        // then
        assertTrue(containsNull, "containsValue should return true for a stored null value");
        assertTrue(containsNonNull, "containsValue should return true for a stored non‑null value");
        assertFalse(containsMissing, "containsValue should return false for a value not present");
    }

    @Test
    void containsValue_returnsFalseOnEmptyCache() {
        // given – clear the fixture set up by @BeforeEach
        cache.clear();
        // when
        boolean result = cache.containsValue("anything");
        // then
        assertFalse(result, "containsValue should return false when the cache is empty");
    }

    // ---------- matching non‑null value ----------
    @ParameterizedTest(name = "{index} => value={0}, expected={1}")
    @MethodSource("matchingNonNullProvider")
    void containsValue_matchingNonNull(Object value, boolean expected) {
        // cache is pre‑populated by @BeforeEach
        boolean actual = cache.containsValue(value);
        assertEquals(expected, actual, "Expected containsValue(" + value + ") to be " + expected);
    }

    // ---------- non‑matching value ----------
    @ParameterizedTest(name = "{index} => value={0}, expected={1}")
    @MethodSource("nonMatchingProvider")
    void containsValue_nonMatching(Object value, boolean expected) {
        boolean actual = cache.containsValue(value);
        assertEquals(expected, actual, "Expected containsValue(" + value + ") to be " + expected);
    }

    // ---------- matching null value ----------
    @Test
    void containsValue_matchingNull() {
        // given
        cache.put(5, null);
        // when
        boolean actual = cache.containsValue(null);
        // then
        assertTrue(actual, "containsValue should return true when a stored value is null");
    }

    // ---------- empty cache ----------
    @ParameterizedTest(name = "{index} => value={0}, expected={1}")
    @MethodSource("emptyCacheProvider")
    void containsValue_emptyCache(Object value, boolean expected) {
        // ensure the cache is empty
        cache.clear();
        boolean actual = cache.containsValue(value);
        assertEquals(expected, actual, "Expected containsValue(" + value + ") on empty cache to be " + expected);
    }

    // ---------- multiple matching values ----------
    @Test
    void containsValue_multipleMatchingValues() {
        // given – three entries with the same value "duplicate"
        cache.put(1, "duplicate");
        cache.put(2, "duplicate");
        cache.put(3, "duplicate");
        // when
        boolean actual = cache.containsValue("duplicate");
        // then
        assertTrue(actual, "containsValue should return true when the value appears multiple times");
    }

    // ---------- equality via Objects.equals ----------
    @ParameterizedTest(name = "{index} => value={0}, expected={1}")
    @MethodSource("objectsEqualsProvider")
    void containsValue_objectsEquals(Object value, boolean expected) {
        boolean actual = cache.containsValue(value);
        assertEquals(expected, actual, "Expected containsValue(" + value + ") to be " + expected + " using Objects.equals");
    }
}