package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.util.MapUtilities;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
// Allows non‑static @MethodSource methods
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ThreadedLRUCacheStrategy_toString_Test {

    /**
     * Cache instance used in the tests.
     */
    private ThreadedLRUCacheStrategy<String, Integer> cache;

    /**
     * Common configuration for all caches created in this test class.
     */
    private static final int CAPACITY = 5;

    private static final int CLEANUP_DELAY_MILLIS = 100;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh cache for each test to guarantee isolation.
        cache = new ThreadedLRUCacheStrategy<>(CAPACITY, CLEANUP_DELAY_MILLIS);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the cache to release any internal references.
        cache.clear();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared scheduler used by all ThreadedLRUCacheStrategy instances.
        ThreadedLRUCacheStrategy.shutdown();
    }

    /**
     * Provides a variety of simple cache configurations together with the
     * expected {@code toString()} result taken from the JSON test‑case description.
     */
    private static Stream<Arguments> simpleScenarios() {
        return Stream.of(// empty cache
        Arguments.of("empty cache", (Consumer<ThreadedLRUCacheStrategy<String, Integer>>) c -> {
        }, "{}"), // single entry
        Arguments.of("single entry", (Consumer<ThreadedLRUCacheStrategy<String, Integer>>) c -> c.put("one", 1), "{one=1}"), // multiple entries
        Arguments.of("multiple entries", (Consumer<ThreadedLRUCacheStrategy<String, Integer>>) c -> {
            c.put("a", 1);
            c.put("b", 2);
            c.put("c", 3);
        }, "{a=1, b=2, c=3}"), // null key
        Arguments.of("null key", (Consumer<ThreadedLRUCacheStrategy<String, Integer>>) c -> c.put(null, 42), "{null=42}"), // null value
        Arguments.of("null value", (Consumer<ThreadedLRUCacheStrategy<String, Integer>>) c -> c.put("key", null), "{key=null}"), // both null
        Arguments.of("null key and null value", (Consumer<ThreadedLRUCacheStrategy<String, Integer>>) c -> c.put(null, null), "{null=null}"));
    }

    // Non‑static method is allowed because the test class uses @TestInstance(PER_CLASS)
    private Stream<Arguments> advancedScenarios() {
        return Stream.of(// clear after puts
        Arguments.of("clear after two puts", (Consumer<ThreadedLRUCacheStrategy<String, Integer>>) c -> {
            c.put("x", 10);
            c.put("y", 20);
            c.clear();
        }, "{}"), // remove one of two entries
        Arguments.of("remove one entry", (Consumer<ThreadedLRUCacheStrategy<String, Integer>>) c -> {
            c.put("alpha", 1);
            c.put("beta", 2);
            c.remove("alpha");
        }, "{beta=2}"), // putAll with overlapping key
        Arguments.of("putAll with overlapping key", (Consumer<ThreadedLRUCacheStrategy<String, Integer>>) c -> {
            c.put("k1", 100);
            c.put("k2", 200);
            Map<String, Integer> toMerge = new LinkedHashMap<>();
            toMerge.put("k2", 250);
            toMerge.put("k3", 300);
            c.putAll(toMerge);
        }, // use a LinkedHashMap to guarantee iteration order
        "{k1=100, k2=250, k3=300}"), // get updates LRU order
        Arguments.of("access updates LRU order", (Consumer<ThreadedLRUCacheStrategy<String, Integer>>) c -> {
            c.put("a", 1);
            c.put("b", 2);
            c.put("c", 3);
            c.get("b");
        }, // access 'b' – it should become most‑recently used
        "{a=1, c=3, b=2}"), // eviction due to capacity 2
        Arguments.of("eviction with capacity 2", (Consumer<ThreadedLRUCacheStrategy<String, Integer>>) c -> {
            cache = new ThreadedLRUCacheStrategy<>(2, CLEANUP_DELAY_MILLIS);
            cache.put("first", 1);
            cache.put("second", 2);
            cache.put("third", 3);
        }, // replace the shared cache with a tiny one (capacity 2)
        // should evict "first"
        "{second=2, third=3}"));
    }

    @Test
    void toString_ShouldReturnEmptyMapRepresentation_ForEmptyCache() {
        // GIVEN – an empty cache (already created in @BeforeEach)
        // WHEN
        String actual = cache.toString();
        // THEN – the string must match MapUtilities' representation of an empty map.
        String expected = MapUtilities.mapToString(cache);
        assertEquals(expected, actual, "toString() on an empty ThreadedLRUCacheStrategy should match MapUtilities.mapToString()");
    }

    @Test
    void toString_ShouldReturnMapRepresentation_ForPopulatedCache() {
        // GIVEN – a cache with a few entries
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);
        // WHEN
        String actual = cache.toString();
        // THEN – the string must be identical to the one produced by MapUtilities.
        String expected = MapUtilities.mapToString(cache);
        assertEquals(expected, actual, "toString() should delegate to MapUtilities.mapToString(this) and reflect the cache contents");
    }

    @Test
    void toString_ShouldReflectUpdatesToCache() {
        // GIVEN – initial entries
        cache.put("alpha", 10);
        cache.put("beta", 20);
        // WHEN – first snapshot
        String firstSnapshot = cache.toString();
        // AND – modify the cache
        cache.put("gamma", 30);
        cache.remove("alpha");
        // THEN – second snapshot must differ and reflect the new state
        String secondSnapshot = cache.toString();
        assertNotEquals(firstSnapshot, secondSnapshot, "toString() should change after the cache contents are modified");
        String expected = MapUtilities.mapToString(cache);
        assertEquals(expected, secondSnapshot, "After modifications, toString() must still match MapUtilities.mapToString(this)");
    }

    @ParameterizedTest(name = "toString – {0}")
    @MethodSource("simpleScenarios")
    void toString_ShouldMatchExpected_ForSimpleScenarios(String description, Consumer<ThreadedLRUCacheStrategy<String, Integer>> setup, String expectedString) {
        // GIVEN – a cache prepared according to the scenario
        setup.accept(cache);
        // WHEN
        String actual = cache.toString();
        // THEN – the string representation must exactly match the expected JSON string.
        assertEquals(expectedString, actual, () -> "Unexpected toString() for scenario: " + description);
    }

    @ParameterizedTest(name = "toString – {0}")
    @MethodSource("advancedScenarios")
    void toString_ShouldMatchExpected_ForAdvancedScenarios(String description, Consumer<ThreadedLRUCacheStrategy<String, Integer>> operation, String expectedString) {
        // GIVEN – perform the scenario‑specific operations.
        // Note: the last scenario replaces the 'cache' field with a new instance,
        //       therefore we must not re‑assign it after the Consumer runs.
        operation.accept(cache);
        // WHEN
        String actual = cache.toString();
        // THEN – the result must equal the expected JSON string.
        assertEquals(expectedString, actual, () -> "Unexpected toString() for scenario: " + description);
    }
}
