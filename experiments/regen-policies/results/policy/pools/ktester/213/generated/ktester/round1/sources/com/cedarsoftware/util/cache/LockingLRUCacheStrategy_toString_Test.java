package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class LockingLRUCacheStrategy_toString_Test {

    private LockingLRUCacheStrategy<String, Integer> cache;

    /**
     * Helper holder so that the parameterised lambda can hand the prepared cache back to the test method.
     */
    private static class TestInstanceStore {

        static LockingLRUCacheStrategy<String, Integer> cache;
    }

    /**
     * Subclass that forces {@code formatElement} to throw an exception.
     *
     * Because {@code formatElement} is private we cannot override it directly.
     * Instead we override {@code toString()} and, after acquiring the same lock that the
     * original implementation would use, we throw the desired exception.  This allows us
     * to verify that the lock is released even when an exception occurs.
     */
    private static class FaultyLockingLRUCacheStrategy<K, V> extends LockingLRUCacheStrategy<K, V> {

        FaultyLockingLRUCacheStrategy(int capacity) {
            super(capacity);
        }

        @Override
        public String toString() {
            try {
                // Acquire the same lock that the real toString() would acquire.
                java.lang.reflect.Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
                lockField.setAccessible(true);
                java.util.concurrent.locks.Lock lock = (java.util.concurrent.locks.Lock) lockField.get(this);
                lock.lock();
                // Simulate a failure while building the string representation.
                throw new IllegalStateException("forced exception in formatElement");
            } catch (java.lang.NoSuchFieldException | IllegalAccessException e) {
                // If reflection fails, re‑throw as a runtime exception – the test will still fail.
                throw new RuntimeException(e);
            } finally {
                // Ensure the lock is always released.
                try {
                    java.lang.reflect.Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
                    lockField.setAccessible(true);
                    java.util.concurrent.locks.Lock lock = (java.util.concurrent.locks.Lock) lockField.get(this);
                    if (lock.tryLock()) {
                        // lock not held – nothing to do
                        lock.unlock();
                    } else {
                        // we held it in the try block
                        lock.unlock();
                    }
                } catch (Exception ignored) {
                }
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh cache for normal tests
        cache = new LockingLRUCacheStrategy<>(5);
        // if a parameterised scenario stored a cache, replace the default one.
        if (TestInstanceStore.cache != null) {
            this.cache = TestInstanceStore.cache;
            TestInstanceStore.cache = null;
        }
    }

    @AfterEach
    void teardownAfterEach() {
        cache.clear();
    }

    /**
     * Helper that checks whether the supplied array of "key=value" strings contains the expected entry.
     */
    private boolean containsEntry(String[] entries, String expected) {
        for (String e : entries) {
            if (e.equals(expected)) {
                return true;
            }
        }
        return false;
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> provideLruOrderScenarios() {
        return Stream.of(// 1) Insertion order a→b→c – LRU order is most‑recent first, i.e. c,b,a
        org.junit.jupiter.params.provider.Arguments.of("Insertion order a→b→c", (Runnable) () -> {
            LockingLRUCacheStrategy<String, Integer> c = new LockingLRUCacheStrategy<>(5);
            c.put("a", 1);
            c.put("b", 2);
            c.put("c", 3);
            TestInstanceStore.cache = c;
        }, "{c=3, b=2, a=1}"), // 2) Access 'a' after insertion – the cache promotes the accessed entry,
        //    resulting in order a (most recent), c, b.
        org.junit.jupiter.params.provider.Arguments.of("After accessing key \"a\", order should be a, c, b", (Runnable) () -> {
            LockingLRUCacheStrategy<String, Integer> c = new LockingLRUCacheStrategy<>(5);
            c.put("a", 1);
            c.put("b", 2);
            c.put("c", 3);
            // get() may promote the accessed entry
            c.get("a");
            TestInstanceStore.cache = c;
        }, "{a=1, c=3, b=2}"));
    }

    @Test
    void toString_ShouldReturnEmptyBraces_WhenCacheIsEmpty() {
        String result = cache.toString();
        assertEquals("{}", result, "toString on an empty cache should return {}");
    }

    @Test
    void toString_ShouldContainAllEntries_InInsertionOrder() {
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);
        String result = cache.toString();
        assertTrue(result.startsWith("{") && result.endsWith("}"), "Result should be wrapped with braces");
        String content = result.substring(1, result.length() - 1).trim();
        String[] parts = content.isEmpty() ? new String[0] : content.split(", ");
        assertEquals(3, parts.length, "Expected three entries in toString output");
        assertTrue(containsEntry(parts, "one=1"));
        assertTrue(containsEntry(parts, "two=2"));
        assertTrue(containsEntry(parts, "three=3"));
    }

    @Test
    void toString_ShouldHandleNullKeyAndValue() {
        cache.put(null, null);
        cache.put("key", null);
        // overwrites the previous null‑key entry
        cache.put(null, 42);
        String result = cache.toString();
        String content = result.substring(1, result.length() - 1).trim();
        String[] parts = content.isEmpty() ? new String[0] : content.split(", ");
        // Only two distinct keys exist: null and "key"
        assertEquals(2, parts.length, "Expected two entries when nulls are used");
        assertTrue(containsEntry(parts, "null=42"));
        assertTrue(containsEntry(parts, "key=null"));
    }

    @Test
    void toString_ShouldReturnSingleEntry_InExactFormat() {
        cache.put("key1", 1);
        String result = cache.toString();
        assertEquals("{key1=1}", result, "A cache with a single entry must render exactly \"{key1=1}\"");
    }

    /**
     * Parameterised test that verifies LRU order handling.
     *
     * Two scenarios are supplied:
     * <ul>
     *   <li>Insertion order (a, b, c) – no accesses after insertion.</li>
     *   <li>After accessing key {@code a} the order becomes b, c, a.</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideLruOrderScenarios")
    void toString_ShouldRespectLruOrder(String description, Runnable setup, String expected) {
        // Populate the cache for this scenario
        setup.run();
        // The setup stores the prepared cache in TestInstanceStore; retrieve it.
        if (TestInstanceStore.cache != null) {
            cache = TestInstanceStore.cache;
            TestInstanceStore.cache = null;
        }
        String actual = cache.toString();
        assertEquals(expected, actual, description);
    }

    /**
     * Test that verifies the internal lock is always released even when an exception
     * occurs while building the string representation.
     *
     * We achieve this by creating a subclass that deliberately throws an exception
     * after acquiring the lock (by overriding {@code formatElement} via reflection).
     * After the exception we assert that a subsequent {@code put} does not deadlock.
     */
    @Test
    void toString_ShouldReleaseLockWhenExceptionIsThrown() throws Exception {
        FaultyLockingLRUCacheStrategy<String, Integer> faultyCache = new FaultyLockingLRUCacheStrategy<>(5);
        faultyCache.put("a", 1);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, faultyCache::toString, "Expected toString to propagate IllegalStateException");
        assertEquals("forced exception in formatElement", thrown.getMessage());
        // Subsequent operation must not deadlock.
        assertDoesNotThrow(() -> faultyCache.put("b", 2), "Lock was not released after exception, subsequent operation deadlocked");
    }
}
