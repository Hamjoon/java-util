package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class ThreadedLRUCacheStrategy_isEmpty_Test {

    private ThreadedLRUCacheStrategy<String, String> cache;

    /**
     * Create a fresh cache instance before each test. The capacity and cleanup delay are
     * chosen so that the scheduled purge task will never fire during the test execution.
     */
    @BeforeEach
    void setupBeforeEach() {
        // capacity = 10, cleanupDelayMillis = 10 (minimum allowed values)
        cache = new ThreadedLRUCacheStrategy<>(10, 10);
    }

    /**
     * Ensure the cache reference is cleared after each test.
     */
    @AfterEach
    void teardownAfterEach() {
        if (cache != null) {
            cache.clear();
            cache = null;
        }
    }

    /**
     * Shut down the shared scheduler used by all {@link ThreadedLRUCacheStrategy} instances.
     */
    @AfterAll
    static void teardownAfterAll() {
        ThreadedLRUCacheStrategy.shutdown();
    }

    @Test
    void isEmpty_ShouldReturnTrue_WhenCacheIsNew() {
        // given: a freshly created cache (setup in @BeforeEach)
        // when
        boolean empty = cache.isEmpty();
        // then
        assertTrue(empty, "A newly created cache must be empty");
    }

    @Test
    void isEmpty_ShouldReturnFalse_AfterPuttingAnEntry() {
        // given
        cache.put("key1", "value1");
        // when
        boolean empty = cache.isEmpty();
        // then
        assertFalse(empty, "Cache should not be empty after a put operation");
    }

    @Test
    void isEmpty_ShouldReturnTrue_AfterClear() {
        // given
        cache.put("key1", "value1");
        cache.put("key2", "value2");
        assertFalse(cache.isEmpty(), "Pre‑condition: cache must be non‑empty before clear");
        // when
        cache.clear();
        // then
        assertTrue(cache.isEmpty(), "Cache should be empty after clear()");
    }

    @Test
    void isEmpty_ShouldReturnTrue_AfterRemovingLastEntry() {
        // given
        cache.put("onlyKey", "onlyValue");
        assertFalse(cache.isEmpty(), "Pre‑condition: cache must be non‑empty before remove");
        // when
        cache.remove("onlyKey");
        // then
        assertTrue(cache.isEmpty(), "Cache should be empty after removing the last entry");
    }

    @Test
    void isEmpty_ShouldThrowNullPointerException_WhenInternalCacheIsNull() throws Exception {
        // given: force the private 'cache' field to be null via reflection
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        cacheField.set(cache, null);
        // when / then: invoking isEmpty() should result in NPE
        assertThrows(NullPointerException.class, () -> cache.isEmpty(), "Calling isEmpty() when internal cache is null must throw NullPointerException");
    }
}
