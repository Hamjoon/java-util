package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Field;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Stream;

class TTLCache_containsValue_Test {

    private TTLCache<Integer, String> ttlCache;

    @BeforeEach
    void setupBeforeEach() {
        // TTL of 500 ms, no size limit, cleanup every 200 ms.
        ttlCache = new TTLCache<>(500L, -1, 200L);
    }

    @AfterEach
    void teardownAfterEach() {
        if (ttlCache != null) {
            ttlCache.clear();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared purge‑thread used by all TTLCache instances.
        TTLCache.shutdown();
    }

    private static Stream<Arguments> provideContainsValueCases() {
        return Stream.of(// 1. Empty cache – any value should return false.
        Arguments.of("Cache is empty; containsValue should return false for any queried value.", "any", false, (Consumer<TTLCache<Integer, String>>) cache -> {
        }), // 2. Single entry – exact match.
        Arguments.of("Cache contains a single entry (key=1, value=\"apple\"). containsValue(\"apple\") must return true.", "apple", true, (Consumer<TTLCache<Integer, String>>) cache -> cache.put(1, "apple")), // 3. Multiple entries – value present.
        Arguments.of("Cache has multiple entries (\"apple\", \"banana\", \"cherry\"). Querying for \"banana\" should return true.", "banana", true, (Consumer<TTLCache<Integer, String>>) cache -> {
            cache.put(1, "apple");
            cache.put(2, "banana");
            cache.put(3, "cherry");
        }), // 4. Multiple entries – value absent.
        Arguments.of("Cache contains entries with values \"apple\", \"banana\", \"cherry\". Querying for a non‑existent value \"durian\" must return false.", "durian", false, (Consumer<TTLCache<Integer, String>>) cache -> {
            cache.put(1, "apple");
            cache.put(2, "banana");
            cache.put(3, "cherry");
        }), // 5. Null value present.
        Arguments.of("Cache holds an entry whose value is null. containsValue(null) should return true because Objects.equals(null, null) is true.", null, true, (Consumer<TTLCache<Integer, String>>) cache -> {
            cache.put(1, null);
            cache.put(2, "NotNull");
        }), // 6. Null query with only non‑null values.
        Arguments.of("Cache holds only non‑null values (e.g., \"apple\"). Querying with null must return false.", null, false, (Consumer<TTLCache<Integer, String>>) cache -> cache.put(1, "apple")), // 7. Different String instance with same content.
        Arguments.of("Cache contains a value \"apple\" stored as a String. Passing a different String instance with the same content tests that Objects.equals is used, so the result must be true.", new String("apple"), true, (Consumer<TTLCache<Integer, String>>) cache -> cache.put(1, "apple")), // 8. Object with same hashCode but not equal.
        Arguments.of("Cache contains a value that is a String \"apple\". Passing an Object instance with the same hashCode but not equal should return false, confirming the equality check is not based on hashCode.", new Object() {

            @Override
            public int hashCode() {
                return "apple".hashCode();
            }
        }, false, (Consumer<TTLCache<Integer, String>>) cache -> cache.put(1, "apple")));
    }

    private static Stream<Arguments> provideDuplicateValueCases() {
        return Stream.of(Arguments.of("Cache contains multiple entries with the same value \"duplicate\" (e.g., keys 1 and 2). containsValue should return true even if the value appears more than once.", "duplicate", true, (Consumer<TTLCache<Integer, String>>) cache -> {
            cache.put(1, "duplicate");
            cache.put(2, "duplicate");
        }));
    }

    @Test
    void containsValueReturnsTrueWhenValueIsPresent() {
        ttlCache.put(1, "Alpha");
        ttlCache.put(2, "Beta");
        ttlCache.put(3, "Gamma");
        assertTrue(ttlCache.containsValue("Alpha"));
        assertTrue(ttlCache.containsValue("Beta"));
        assertTrue(ttlCache.containsValue("Gamma"));
    }

    @Test
    void containsValueReturnsFalseWhenValueIsAbsent() {
        ttlCache.put(1, "Alpha");
        ttlCache.put(2, "Beta");
        assertFalse(ttlCache.containsValue("Gamma"));
        assertFalse(ttlCache.containsValue(null));
    }

    @Test
    void containsValueHandlesNullValue() {
        ttlCache.put(1, null);
        ttlCache.put(2, "NotNull");
        assertTrue(ttlCache.containsValue(null));
        assertFalse(ttlCache.containsValue("Missing"));
    }

    @Test
    void containsValueReturnsFalseAfterEntryExpires() throws InterruptedException {
        ttlCache.put(1, "Transient");
        // Entry should be present immediately.
        assertTrue(ttlCache.containsValue("Transient"));
        // Wait longer than the TTL (500 ms) plus a small buffer.
        Thread.sleep(800L);
        // The background purge task should have removed the entry.
        assertFalse(ttlCache.containsValue("Transient"));
        assertEquals(0, ttlCache.size());
    }

    /**
     * Parameterized test covering the main “containsValue” group.
     * Each argument supplies:
     *   - a description (useful when a test fails)
     *   - the value to query
     *   - the expected boolean result
     *   - a Consumer that populates the cache before the query.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideContainsValueCases")
    void containsValueParameterized(String description, Object queryValue, boolean expectedResult, Consumer<TTLCache<Integer, String>> cachePopulator) {
        // Arrange: fill the cache according to the test case.
        cachePopulator.accept(ttlCache);
        // Act: invoke the method under test.
        boolean actual = ttlCache.containsValue(queryValue);
        // Assert: result matches expectation.
        assertEquals(expectedResult, actual, () -> "Failed case: " + description + " – expected " + expectedResult + " but got " + actual);
    }

    /**
     * Parameterized test for the “duplicate values” group.
     * Ensures that the method returns true even when the same value appears multiple times.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideDuplicateValueCases")
    void containsValueDuplicateValues(String description, Object queryValue, boolean expectedResult, Consumer<TTLCache<Integer, String>> cachePopulator) {
        cachePopulator.accept(ttlCache);
        assertEquals(expectedResult, ttlCache.containsValue(queryValue), () -> "Failed duplicate‑value case: " + description);
    }

    /**
     * Test that simulates a corrupted TTLCache where the internal cacheMap is null.
     * The method should throw a NullPointerException when it tries to iterate over the map.
     */
    @Test
    void containsValueThrowsWhenCacheMapIsNull() throws Exception {
        // Arrange: force the private field `cacheMap` to be null via reflection.
        Field mapField = TTLCache.class.getDeclaredField("cacheMap");
        mapField.setAccessible(true);
        mapField.set(ttlCache, null);
        // Act & Assert: calling containsValue must result in NPE.
        assertThrows(NullPointerException.class, () -> ttlCache.containsValue("any"), "Expected NullPointerException when internal cacheMap is null");
    }
}
