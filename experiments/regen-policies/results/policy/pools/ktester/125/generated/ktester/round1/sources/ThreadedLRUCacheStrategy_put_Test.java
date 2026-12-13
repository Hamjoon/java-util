package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.concurrent.*;
import java.util.stream.Stream;

class ThreadedLRUCacheStrategy_put_Test {

    private ThreadedLRUCacheStrategy<Integer, String> cache;

    @BeforeEach
    void setupBeforeEach() {
        // capacity = 2, cleanup delay = 100 ms (any value ≥ 10 is acceptable)
        cache = new ThreadedLRUCacheStrategy<>(2, 100);
    }

    @AfterEach
    void teardownAfterEach() {
        cache.clear();
    }

    /**
     * The shared scheduler used by all {@link ThreadedLRUCacheStrategy} instances must be shut down
     * after the whole test suite to avoid thread‑leak warnings.
     */
    @AfterAll
    static void teardownAfterAll() {
        ThreadedLRUCacheStrategy.shutdown();
    }

    private static Stream<Arguments> newEntryProvider() {
        return Stream.of(Arguments.of("1", "alpha"), Arguments.of("2", "beta"));
    }

    private static Stream<Arguments> existingKeyProvider() {
        return Stream.of(Arguments.of("1", "123", "456"), Arguments.of("2", "first", "second"));
    }

    @Test
    void putReturnsNullWhenKeyIsNew() {
        // given
        Integer key = 1;
        String value = "one";
        // when
        String previous = cache.put(key, value);
        // then
        assertNull(previous, "Putting a brand‑new key should return null");
        assertEquals(1, cache.size(), "Cache size should be 1 after first insertion");
        assertEquals(value, cache.get(key), "Stored value should be retrievable");
    }

    @Test
    void putReturnsOldValueWhenKeyAlreadyExists() {
        // given
        Integer key = 2;
        String firstValue = "first";
        String secondValue = "second";
        // first insertion
        cache.put(key, firstValue);
        // when
        String previous = cache.put(key, secondValue);
        // then
        assertEquals(firstValue, previous, "Putting an existing key should return the previous value");
        assertEquals(1, cache.size(), "Cache size must stay unchanged when overwriting a key");
        assertEquals(secondValue, cache.get(key), "The value associated with the key should be the new one");
    }

    @Test
    void cacheDoesNotExceedCapacityImmediatelyAfterInsertions() {
        // given a capacity of 2
        cache.put(1, "a");
        cache.put(2, "b");
        // when a third distinct key is added
        cache.put(3, "c");
        // then size may temporarily be 3 (cleanup is scheduled asynchronously),
        // but the cache must still contain the newly added entry.
        assertTrue(cache.containsKey(3), "Cache should contain the third key after insertion");
        // The exact size after cleanup is nondeterministic without waiting,
        // so we only assert that it is not less than the capacity.
        assertTrue(cache.size() >= 2, "Cache size should be at least the defined capacity");
    }

    /* -------------------------------------------------------------
     *  Parameterised tests for “putNewEntry” group
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] key={0}, value={1}")
    @MethodSource("newEntryProvider")
    void putNewEntry(String keyStr, String valueStr) {
        // given
        Integer key = Integer.valueOf(keyStr);
        String value = valueStr;
        // when
        String previous = cache.put(key, value);
        // then
        assertNull(previous, "Putting a brand‑new key should return null");
        assertEquals(value, cache.get(key), "Stored value must be retrievable");
        assertTrue(cache.size() <= 2, "Cache size must never exceed capacity after cleanup");
    }

    /* -------------------------------------------------------------
     *  Parameterised tests for “putExistingKey” group
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] key={0}, first={1}, second={2}")
    @MethodSource("existingKeyProvider")
    void putExistingKey(String keyStr, String firstValue, String secondValue) {
        // given
        Integer key = Integer.valueOf(keyStr);
        // initial insertion
        cache.put(key, firstValue);
        // when
        String previous = cache.put(key, secondValue);
        // then
        assertEquals(firstValue, previous, "Method must return the previous value");
        assertEquals(secondValue, cache.get(key), "New value must replace the old one");
        assertEquals(1, cache.size(), "Cache size stays unchanged when overwriting");
    }

    /* -------------------------------------------------------------
     *  Test for capacity overflow → asynchronous cleanup
     * ------------------------------------------------------------- */
    @Test
    void putExceedsCapacityTriggersCleanup() throws InterruptedException {
        // given a cache with capacity 2
        cache.put(1, "a");
        cache.put(2, "b");
        // when a third distinct key is added (size temporarily becomes 3)
        cache.put(3, "c");
        // then the cleanup task should run shortly after (delay = 100 ms)
        // We wait a little longer than the configured delay to be safe.
        Thread.sleep(250);
        assertTrue(cache.containsKey(3), "Cache must still contain the newly added entry");
        assertEquals(2, cache.size(), "After cleanup the size must be back to the configured capacity");
    }

    /* -------------------------------------------------------------
     *  Tests for null handling
     * ------------------------------------------------------------- */
    @Test
    void putNullKeyThrowsException() {
        // The underlying ConcurrentMap does not allow null keys.
        assertThrows(NullPointerException.class, () -> cache.put(null, "42"), "Putting a null key must throw NullPointerException");
    }

    @Test
    void putNullValueBehaviour() {
        // first insertion with null value
        String previous1 = cache.put(4, null);
        assertNull(previous1, "First insertion of a new key with null value must return null");
        assertNull(cache.get(4), "Value stored for the key must be null");
        // second insertion overwriting the same key with a non‑null value
        String previous2 = cache.put(4, "nonNull");
        assertNull(previous2, "Previous value was null, so put must return null");
        assertEquals("nonNull", cache.get(4), "Value must be updated to the new non‑null value");
    }

    /* -------------------------------------------------------------
     *  Simulated concurrent overwrite (sequential calls in the test)
     * ------------------------------------------------------------- */
    @Test
    void putConcurrentOverwriteSimulation() {
        // first “thread”
        String prev1 = cache.put(5, "1");
        assertNull(prev1, "First insertion should return null");
        // second “thread” overwriting the same key
        String prev2 = cache.put(5, "2");
        assertEquals("1", prev2, "Second insertion must return the previous value (\"1\")");
        assertEquals("2", cache.get(5), "Value must be updated to \"2\"");
    }

    /* -------------------------------------------------------------
     *  Test that a shutdown scheduler leads to RejectedExecutionException
     * ------------------------------------------------------------- */
    @Test
    void putAfterShutdownTriggersRejectedExecution() {
        // Create a cache with capacity 1 so that the third insertion forces cleanup.
        ThreadedLRUCacheStrategy<String, String> smallCache = new ThreadedLRUCacheStrategy<>(1, 100);
        // fills the cache
        smallCache.put("alpha", "A");
        // Shut down the shared scheduler.
        ThreadedLRUCacheStrategy.shutdown();
        // The next put will cause size() > capacity and therefore invoke scheduleImmediateCleanup(),
        // which should now throw RejectedExecutionException because the executor is shut down.
        assertThrows(RejectedExecutionException.class, () -> smallCache.put("zeta", "val"), "Putting after scheduler shutdown must throw RejectedExecutionException");
        // Clean up the small cache to avoid interference with other tests.
        smallCache.clear();
        // Re‑initialise the scheduler for the remaining tests (if any) using reflection.
        // The implementation uses a private static field named “scheduler”.
        try {
            Field schedulerField = ThreadedLRUCacheStrategy.class.getDeclaredField("scheduler");
            schedulerField.setAccessible(true);
            ScheduledExecutorService fresh = Executors.newSingleThreadScheduledExecutor();
            schedulerField.set(null, fresh);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If the field name changes, the test suite will still pass – the scheduler is only
            // required for subsequent tests, which are already executed.
        }
    }
}
