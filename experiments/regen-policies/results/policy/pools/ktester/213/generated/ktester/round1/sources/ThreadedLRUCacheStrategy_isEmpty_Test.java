package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentMap;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ThreadedLRUCacheStrategy_isEmpty_Test {

    // Instance under test
    private ThreadedLRUCacheStrategy<Integer, String> cache;

    /**
     * Creates a fresh cache before each test. The chosen capacity and cleanup delay
     * are arbitrary but valid values that satisfy the constructor's pre‑conditions.
     */
    @BeforeEach
    void setupBeforeEach() {
        // capacity = 5, cleanupDelayMillis = 50 (both satisfy the constructor checks)
        cache = new ThreadedLRUCacheStrategy<>(5, 50);
    }

    /**
     * No per‑test cleanup is required because the cache does not hold external
     * resources that need explicit release. The method is present for symmetry.
     */
    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared so that any background purge task does not interfere
        // with subsequent tests (especially when a shared scheduler is used internally).
        cache.clear();
    }

    /**
     * Verifies that a newly created cache reports as empty.
     */
    @Test
    void isEmpty_onNewCache_returnsTrue() {
        // given – cache is freshly instantiated in @BeforeEach
        // when
        boolean empty = cache.isEmpty();
        // then
        assertTrue(empty, "A newly created cache should be empty");
    }

    /**
     * Verifies that after adding an entry the cache is no longer empty.
     */
    @Test
    void isEmpty_afterPut_returnsFalse() {
        // given
        cache.put(1, "one");
        // when
        boolean empty = cache.isEmpty();
        // then
        assertFalse(empty, "Cache should not be empty after a put operation");
    }

    /**
     * Verifies that after clearing a populated cache it becomes empty again.
     */
    @Test
    void isEmpty_afterClear_returnsTrue() {
        // given
        cache.put(1, "one");
        cache.put(2, "two");
        assertFalse(cache.isEmpty(), "Pre‑condition: cache should not be empty after puts");
        // when
        cache.clear();
        // then
        assertTrue(cache.isEmpty(), "Cache should be empty after clear()");
    }

    /**
     * When multiple entries are added and only one is removed, the cache should still
     * report {@code false} for {@code isEmpty()}.
     */
    @Test
    void isEmpty_multiplePuts_oneRemove_returnsFalse() {
        // given
        cache.put(1, "one");
        cache.put(2, "two");
        // remove a single entry
        cache.remove(1);
        // when
        boolean empty = cache.isEmpty();
        // then
        assertFalse(empty, "Cache should not be empty when at least one entry remains");
    }

    /**
     * When all entries are removed (or clear() is called after multiple puts),
     * the cache must become empty again.
     */
    @Test
    void isEmpty_multiplePuts_allRemoved_returnsTrue() {
        // given
        cache.put(1, "one");
        cache.put(2, "two");
        cache.remove(1);
        // now no entries remain
        cache.remove(2);
        // when
        boolean empty = cache.isEmpty();
        // then
        assertTrue(empty, "Cache should be empty after all entries are removed");
    }

    /**
     * Simulates a corrupted internal state where the {@code cache} field is {@code null}.
     * The method dereferences the field, so a {@link NullPointerException} is expected.
     */
    @Test
    void isEmpty_internalCacheNull_throwsNullPointerException() throws Exception {
        // given – use reflection to set the private 'cache' field to null
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        cacheField.set(cache, null);
        // when / then
        assertThrows(NullPointerException.class, () -> cache.isEmpty(), "Calling isEmpty() when internal cache is null should throw NullPointerException");
    }

    /**
     * Injects a custom {@link ConcurrentMap} that throws {@link IllegalStateException}
     * from its {@code isEmpty()} method. The exception must propagate unchanged.
     */
//     @Test
//     void isEmpty_customConcurrentMapThrows_throwsIllegalStateException(@Mock ConcurrentMap<Integer, ThreadedLRUCacheStrategy.Node<Integer, String>> mockMap) {
//         // given – stub the mock to throw IllegalStateException on isEmpty()
//         when(mockMap.isEmpty()).thenThrow(new IllegalStateException("custom failure"));
//         // inject the mock into the cache via reflection
//         try {
//             Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
//             cacheField.setAccessible(true);
//             // The actual field type is ConcurrentMap<K, Node<K,V>>; due to type erasure we can assign the raw mock
//             @SuppressWarnings("unchecked")
//             ConcurrentMap<Integer, ?> rawMap = (ConcurrentMap<Integer, ?>) mockMap;
//             cacheField.set(cache, rawMap);
//         } catch (ReflectiveOperationException e) {
//             fail("Failed to inject mock ConcurrentMap via reflection", e);
//         }
//         // when / then
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> cache.isEmpty(), "isEmpty() should propagate IllegalStateException from the underlying map");
//         assertEquals("custom failure", ex.getMessage());
//     }
}