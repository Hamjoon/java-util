package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import java.util.function.Consumer;

class LockingLRUCacheStrategy_containsKey_Test {

    private static final int CAPACITY = 5;

    private LockingLRUCacheStrategy<Integer, String> cache;

    /**
     * Simple key with proper equals / hashCode based on a String field.
     */
    private static final class CustomKey {

        private final String id;

        CustomKey(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof CustomKey))
                return false;
            CustomKey that = (CustomKey) o;
            return Objects.equals(id, that.id);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }

        @Override
        public String toString() {
            return "CustomKey{" + id + '}';
        }
    }

    /**
     * Key whose hashCode deliberately throws a RuntimeException.
     */
    private static final class BadHashKey {

        @Override
        public int hashCode() {
            throw new RuntimeException("bad hash");
        }

        @Override
        public boolean equals(Object obj) {
            return obj instanceof BadHashKey;
        }
    }

    /**
     * Key whose equals deliberately throws a RuntimeException.
     */
    private static final class BadEqualsKey {

        @Override
        public int hashCode() {
            return 42;
        }

        @Override
        public boolean equals(Object obj) {
            throw new RuntimeException("bad equals");
        }
    }

    /**
     * Key with a recursive hashCode implementation that leads to StackOverflowError.
     */
    private static final class SelfReferencingKey {

        @Override
        public int hashCode() {
            // Recursive call without a base case.
            return this.hashCode();
        }

        @Override
        public boolean equals(Object obj) {
            return obj instanceof SelfReferencingKey;
        }
    }

    /**
     * Utility holder to allow the lambda in the capacity‑eviction test to replace the
     * {@code cache} field of the test instance. JUnit creates a new test instance per
     * method, so we store a reference to the current instance in a thread‑local.
     */
    private static class TestInfoHolder {

        static final ThreadLocal<LockingLRUCacheStrategy_containsKey_Test> INSTANCE = new ThreadLocal<>();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Register this test instance for the lambda that needs to replace the cache.
        TestInfoHolder.INSTANCE.set(this);
        // Create a fresh cache for each test to guarantee isolation.
        cache = new LockingLRUCacheStrategy<>(CAPACITY);
        // Populate the cache with a few entries.
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
        // Also add a null key/value pair to verify null handling.
        cache.put(null, null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the cache and release the reference.
        if (cache != null) {
            cache.clear();
            cache = null;
        }
        TestInfoHolder.INSTANCE.remove();
    }

    private static Stream<Arguments> normalCaseProvider() {
        return Stream.of(// Key "apple" was previously put into the cache; should return true.
        Arguments.of("apple", true, "Key \"apple\" should be found after being put", (Consumer<LockingLRUCacheStrategy<?, ?>>) c -> ((LockingLRUCacheStrategy) c).put("apple", "red")), // Key "banana" was never added; should return false.
        Arguments.of("banana", false, "Key \"banana\" was never added", (Consumer<LockingLRUCacheStrategy<?, ?>>) c -> {
        }), // Null key after clear should be false.
        Arguments.of(null, false, "Null key should be absent after clear", (Consumer<LockingLRUCacheStrategy<?, ?>>) LockingLRUCacheStrategy_containsKey_Test::clearCache), // Different type (Integer) that was never added; should return false.
        Arguments.of(12345, false, "Integer key of different type not added", (Consumer<LockingLRUCacheStrategy<?, ?>>) c -> {
        }), // Key "orange" with a null value; should return true.
        Arguments.of("orange", true, "Key \"orange\" present with null value", (Consumer<LockingLRUCacheStrategy<?, ?>>) c -> ((LockingLRUCacheStrategy) c).put("orange", null)), // Key "grape" added then removed; should return false.
        Arguments.of("grape", false, "Key \"grape\" removed after being added", (Consumer<LockingLRUCacheStrategy<?, ?>>) c -> {
            ((LockingLRUCacheStrategy) c).put("grape", "purple");
            ((LockingLRUCacheStrategy) c).remove("grape");
        }), // Empty cache (no puts performed); should return false for any key.
        Arguments.of("kiwi", false, "Cache is empty, key should be absent", (Consumer<LockingLRUCacheStrategy<?, ?>>) c -> {
            ((LockingLRUCacheStrategy) c).clear();
        }), // putAll with {"pear":1, "plum":2}; "pear" should be present.
        Arguments.of("pear", true, "Key \"pear\" present after putAll", (Consumer<LockingLRUCacheStrategy<?, ?>>) c -> {
            Map<String, Integer> m = new HashMap<>();
            m.put("pear", 1);
            m.put("plum", 2);
            ((LockingLRUCacheStrategy<String, Integer>) c).putAll(m);
        }), // putAll that overwrites existing "plum"; still present.
        Arguments.of("plum", true, "Key \"plum\" present after putAll overwrite", (Consumer<LockingLRUCacheStrategy<?, ?>>) c -> {
            ((LockingLRUCacheStrategy<String, Integer>) c).put("plum", 99);
            Map<String, Integer> m = new HashMap<>();
            m.put("plum", 2);
            ((LockingLRUCacheStrategy<String, Integer>) c).putAll(m);
        }), // Capacity eviction test: capacity 2, insert three items, first should be evicted.
        Arguments.of("mango", false, "Key \"mango\" evicted after exceeding capacity", (Consumer<LockingLRUCacheStrategy<?, ?>>) c -> {
            LockingLRUCacheStrategy<String, String> smallCache = new LockingLRUCacheStrategy<>(2);
            smallCache.put("mango", "sweet");
            smallCache.put("papaya", "tropical");
            smallCache.put("lychee", "delicate");
            TestInfoHolder.INSTANCE.get().cache = (LockingLRUCacheStrategy<Integer, String>) (LockingLRUCacheStrategy) smallCache;
        }), // Custom key with proper equals/hashCode; containsKey should succeed with equal instance.
        Arguments.of(new CustomKey("alpha"), true, "CustomKey with equal instance should be found", (Consumer<LockingLRUCacheStrategy<?, ?>>) c -> {
            ((LockingLRUCacheStrategy<CustomKey, String>) c).put(new CustomKey("alpha"), "value");
        }));
    }

    /**
     * Helper to clear the cache – used as a method reference in the parameter source.
     */
    private static void clearCache(LockingLRUCacheStrategy<?, ?> c) {
        c.clear();
    }

    @Test
    void containsKey_returnsTrueForExistingKey() {
        // given – cache already contains keys 1, 2, 3 and null
        // when
        boolean result = cache.containsKey(2);
        // then
        assertTrue(result, "containsKey should return true for a key that is present");
    }

    @Test
    void containsKey_returnsFalseForMissingKey() {
        // given – cache does not contain key 99
        // when
        boolean result = cache.containsKey(99);
        // then
        assertFalse(result, "containsKey should return false for a key that is absent");
    }

    @Test
    void containsKey_handlesNullKeyCorrectly() {
        // given – cache contains a null key (added in setup)
        // when
        boolean result = cache.containsKey(null);
        // then
        assertTrue(result, "containsKey should correctly handle a null key");
    }

    @Test
    void containsKey_reflectsRemoval() {
        // given – remove an existing key
        cache.remove(1);
        assertFalse(cache.containsKey(1), "Pre‑condition: key 1 should have been removed");
        // when
        boolean result = cache.containsKey(1);
        // then
        assertFalse(result, "containsKey should return false after the key has been removed");
    }

    @ParameterizedTest(name = "{index} ⇒ {2}")
    @MethodSource("normalCaseProvider")
    void containsKey_normalCases(Object key, boolean expected, String description, Consumer<LockingLRUCacheStrategy<?, ?>> setup) {
        // Apply additional per‑case setup (e.g., put extra entries, clear cache, etc.)
        setup.accept(cache);
        // when
        boolean actual = cache.containsKey(key);
        // then
        assertEquals(expected, actual, description);
    }

    @Test
    void containsKey_propagatesRuntimeExceptionFromBadHashKey() {
        BadHashKey key = new BadHashKey();
        // No need to put the key; the exception occurs during hashCode evaluation.
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> cache.containsKey(key), "containsKey should propagate RuntimeException from key.hashCode()");
        assertEquals("bad hash", thrown.getMessage());
    }

    @Test
    void containsKey_propagatesRuntimeExceptionFromBadEqualsKey() {
        BadEqualsKey key = new BadEqualsKey();
        // Insert a dummy entry so that equals gets called during lookup.
        ((LockingLRUCacheStrategy) cache).put(key, "dummy");
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> cache.containsKey(key), "containsKey should propagate RuntimeException from key.equals()");
        assertEquals("bad equals", thrown.getMessage());
    }

    @Test
    void containsKey_propagatesStackOverflowErrorFromSelfReferencingKey() {
        SelfReferencingKey key = new SelfReferencingKey();
        // The exception is thrown while computing hashCode.
        assertThrows(StackOverflowError.class, () -> cache.containsKey(key), "containsKey should propagate StackOverflowError from recursive hashCode");
    }
}
