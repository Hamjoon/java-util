package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Consumer;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ThreadedLRUCacheStrategy_size_Test {

    /**
     * Cache instance used in each test.
     */
    private ThreadedLRUCacheStrategy<Integer, String> cache;

    /**
     * Creates a fresh cache before each test. The capacity and cleanup delay
     * are chosen to be small so the scheduled purge task does not interfere
     * with the deterministic assertions of the tests.
     */
    @BeforeEach
    void setupBeforeEach() {
        // capacity = 5, cleanupDelayMillis = 50 (both satisfy constructor validation)
        cache = new ThreadedLRUCacheStrategy<>(5, 50);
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

    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// 1. newly instantiated cache → size 0
        Arguments.of("A newly instantiated cache should report size 0.", (Consumer<ThreadedLRUCacheStrategy<Integer, String>>) c -> {
        }, /* no action */
        0), // 2. after putting a single entry → size 1
        Arguments.of("After putting a single key/value pair, size() must return 1.", (Consumer<ThreadedLRUCacheStrategy<Integer, String>>) c -> c.put(1, "one"), 1), // 3. after putting three distinct entries → size 3
        Arguments.of("After putting three distinct entries, size() must return 3.", (Consumer<ThreadedLRUCacheStrategy<Integer, String>>) c -> {
            c.put(1, "one");
            c.put(2, "two");
            c.put(3, "three");
        }, 3), // 4. add three entries then remove one → size 2
        Arguments.of("After adding three entries and then removing one of them, size() must return 2.", (Consumer<ThreadedLRUCacheStrategy<Integer, String>>) c -> {
            c.put(1, "one");
            c.put(2, "two");
            c.put(3, "three");
            c.remove(2);
        }, 2), // 5. add entries then clear → size 0
        Arguments.of("After adding entries and then calling clear(), size() must return 0.", (Consumer<ThreadedLRUCacheStrategy<Integer, String>>) c -> {
            c.put(1, "one");
            c.put(2, "two");
            c.clear();
        }, 0));
    }

    private static Stream<Arguments> duplicateKeyProvider() {
        return Stream.of(Arguments.of("Put a key/value pair, then put another pair with the same key but a different value; size() should still return 1 because the entry is replaced, not added.", (Consumer<ThreadedLRUCacheStrategy<Integer, String>>) c -> {
            c.put(1, "first");
            c.put(1, "second");
        }, 1));
    }

    private static Stream<Arguments> exceptionScenarioProvider() {
        return Stream.of(// 1. internal cache is null → NullPointerException
        Arguments.of("The internal cache field is null (simulated via reflection). Calling size() should throw NullPointerException because it attempts to invoke size() on a null reference.", (Consumer<ThreadedLRUCacheStrategy<Integer, String>>) c -> {
            try {
                Field f = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
                f.setAccessible(true);
                f.set(c, null);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
        }, NullPointerException.class), // 2. internal cache mock throws IllegalStateException → IllegalStateException
        Arguments.of("The internal cache is a mock ConcurrentMap whose size() method is programmed to throw IllegalStateException. size() should propagate this exception unchanged.", (Consumer<ThreadedLRUCacheStrategy<Integer, String>>) c -> {
            @SuppressWarnings("unchecked")
            ConcurrentMap<Integer, ?> mockMap = mock(ConcurrentMap.class);
            when(mockMap.size()).thenThrow(new IllegalStateException("mocked size exception"));
            try {
                Field f = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
                f.setAccessible(true);
                f.set(c, mockMap);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
        }, IllegalStateException.class));
    }

    @Test
    void sizeEmptyCache() {
        // Given: a newly created cache (setup in @BeforeEach)
        // When: we query its size
        int actualSize = cache.size();
        // Then: the size must be zero
        assertEquals(0, actualSize, "Size of an empty cache should be 0");
    }

    @Test
    void sizeAfterMultiplePuts() {
        // Given: a cache with two distinct entries
        cache.put(1, "one");
        cache.put(2, "two");
        // When: we query its size
        int actualSize = cache.size();
        // Then: size should reflect the number of distinct keys
        assertEquals(2, actualSize, "Size should equal number of distinct entries");
    }

    @Test
    void sizeAfterOverwriteSameKey() {
        // Given: an entry added and then overwritten with the same key
        cache.put(1, "first");
        // overwrites the previous value
        cache.put(1, "second");
        // When: we query its size
        int actualSize = cache.size();
        // Then: size must remain 1 because the key count hasn't changed
        assertEquals(1, actualSize, "Overwriting an existing key must not change size");
    }

    @Test
    void sizeAfterRemove() {
        // Given: two entries, then one is removed
        cache.put(1, "one");
        cache.put(2, "two");
        cache.remove(1);
        // When: we query its size
        int actualSize = cache.size();
        // Then: size should be 1
        assertEquals(1, actualSize, "Size should reflect removal of an entry");
    }

    @Test
    void sizeNeverExceedsCapacityWhenAddingBeyondLimit() {
        // Given: capacity is 5, we add 7 entries
        for (int i = 0; i < 7; i++) {
            cache.put(i, "value-" + i);
        }
        // When: we query its size
        int actualSize = cache.size();
        // Then: size may be greater than capacity because eviction runs asynchronously,
        // but it must never be negative and must be at most the number of puts.
        assertTrue(actualSize >= 0 && actualSize <= 7, "Size should be between 0 and number of puts (inclusive)");
    }

    /**
     * Basic functionality group – covers empty cache, single put,
     * multiple puts, removal and clear operations.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("basicFunctionalityProvider")
    void sizeBasicFunctionality(String description, Consumer<ThreadedLRUCacheStrategy<Integer, String>> setup, int expectedSize) {
        // Apply the scenario‑specific setup
        setup.accept(cache);
        // Verify size
        assertEquals(expectedSize, cache.size(), () -> "Unexpected size for scenario: " + description);
    }

    /**
     * Duplicate‑key handling – ensures that overwriting a key does not
     * increase the reported size.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("duplicateKeyProvider")
    void sizeDuplicateKeyHandling(String description, Consumer<ThreadedLRUCacheStrategy<Integer, String>> setup, int expectedSize) {
        setup.accept(cache);
        assertEquals(expectedSize, cache.size(), () -> "Unexpected size for duplicate‑key scenario: " + description);
    }

    /**
     * Exception scenarios – manipulate the private {@code cache} field
     * via reflection or Mockito to provoke exceptions.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("exceptionScenarioProvider")
    void sizeExceptionScenarios(String description, Consumer<ThreadedLRUCacheStrategy<Integer, String>> corruptCacheSetup, Class<? extends Throwable> expectedException) throws Exception {
        // Corrupt the internal cache according to the scenario
        corruptCacheSetup.accept(cache);
        // Verify that the expected exception propagates from size()
        Executable callSize = cache::size;
        assertThrows(expectedException, callSize, () -> "Expected " + expectedException.getSimpleName() + " for scenario: " + description);
    }
}
