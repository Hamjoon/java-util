package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class LockingLRUCacheStrategy_containsKey_Test {

    private LockingLRUCacheStrategy<String, Integer> cache;

    /**
     * Simple key with custom equals based on an id field.
     */
    private static final class CustomKey {

        private final int id;

        CustomKey(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof CustomKey) && ((CustomKey) o).id == this.id;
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
     * Two distinct objects that deliberately return the same hash code.
     */
    private static final class CollidingKey {

        private final String name;

        CollidingKey(String name) {
            this.name = name;
        }

        @Override
        public int hashCode() {
            // constant hash to force collision
            return 42;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof CollidingKey) && ((CollidingKey) o).name.equals(this.name);
        }

        @Override
        public String toString() {
            return "CollidingKey{" + name + '}';
        }
    }

    /**
     * Key whose hashCode() throws an exception.
     */
    private static final class BadHashKey {

        @Override
        public int hashCode() {
            throw new IllegalStateException("Bad hash!");
        }

        @Override
        public boolean equals(Object o) {
            return false;
        }
    }

    /**
     * Key whose equals() throws an exception.
     */
    private static final class BadEqualsKey {

        @Override
        public int hashCode() {
            return 1;
        }

        @Override
        public boolean equals(Object o) {
            throw new IllegalArgumentException("Bad equals!");
        }
    }

    /**
     * Mutable key whose hashCode/equals depend on mutable state.
     */
    private static final class MutableKey {

        private int id;

        MutableKey(int id) {
            this.id = id;
        }

        void setId(int newId) {
            this.id = newId;
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof MutableKey) && ((MutableKey) o).id == this.id;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a cache with a modest capacity – the exact number is irrelevant for containsKey tests
        cache = new LockingLRUCacheStrategy<>(10);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared between tests to avoid cross‑test contamination
        cache.clear();
    }

    /* -------------------------------------------------------------
     *  Basic functionality – parameterized
     * ------------------------------------------------------------- */
    private static Stream<Arguments> basicCases() {
        return Stream.of(Arguments.of("alpha", true, "After inserting a mapping for key \"alpha\", containsKey should return true."), Arguments.of("beta", false, "When the cache does not contain a mapping for key \"beta\", containsKey should return false."));
    }

    @Test
    void containsKey_returnsTrueWhenKeyIsPresent() {
        // given
        String key = "alpha";
        Integer value = 1;
        cache.put(key, value);
        // when
        boolean result = cache.containsKey(key);
        // then
        assertTrue(result, "containsKey should return true for a key that was put into the cache");
    }

    @Test
    void containsKey_returnsFalseWhenKeyIsAbsent() {
        // given
        String existingKey = "beta";
        cache.put(existingKey, 2);
        String missingKey = "gamma";
        // when
        boolean result = cache.containsKey(missingKey);
        // then
        assertFalse(result, "containsKey should return false for a key that has never been added");
    }

    @Test
    void containsKey_returnsTrueForNullKeyWhenNullWasAdded() {
        // given
        Integer value = 99;
        cache.put(null, value);
        // when
        boolean result = cache.containsKey(null);
        // then
        assertTrue(result, "containsKey should correctly handle a null key that was added");
    }

    @Test
    void containsKey_returnsFalseForNullKeyWhenNullWasNotAdded() {
        // given
        // No null key added
        // when
        boolean result = cache.containsKey(null);
        // then
        assertFalse(result, "containsKey should return false for a null key that was not added");
    }

    @Test
    void containsKey_returnsFalseAfterKeyRemoved() {
        // given
        String key = "delta";
        cache.put(key, 4);
        assertTrue(cache.containsKey(key), "Pre‑condition: key must be present before removal");
        // when
        cache.remove(key);
        boolean result = cache.containsKey(key);
        // then
        assertFalse(result, "containsKey should return false after the key has been removed");
    }

    @Test
    void containsKey_behavesCorrectlyWhenCacheIsAtCapacity() {
        // given
        int capacity = 3;
        cache = new LockingLRUCacheStrategy<>(capacity);
        cache.put("k1", 1);
        cache.put("k2", 2);
        cache.put("k3", 3);
        // Adding a fourth entry forces an eviction of the least‑recently‑used entry
        cache.put("k4", 4);
        // when
        // expected to be evicted
        boolean containsK1 = cache.containsKey("k1");
        // just inserted
        boolean containsK4 = cache.containsKey("k4");
        // then
        assertFalse(containsK1, "The oldest entry should have been evicted when capacity was exceeded");
        assertTrue(containsK4, "The most recently added entry must be present");
    }

    @ParameterizedTest(name = "[{index}] key={0} expected={1}")
    @MethodSource("basicCases")
    void containsKey_basicFunctionality(String key, boolean expected, String description) {
        if (expected) {
            cache.put(key, 1);
        }
        boolean result = cache.containsKey(key);
        assertEquals(expected, result, description);
    }

    /* -------------------------------------------------------------
     *  Key removal effect
     * ------------------------------------------------------------- */
    @Test
    void containsKey_afterRemoval() {
        String key = "gamma";
        cache.put(key, 3);
        cache.remove(key);
        assertFalse(cache.containsKey(key), "Insert a mapping for \"gamma\", then remove it; subsequent containsKey(\"gamma\") must return false.");
    }

    /* -------------------------------------------------------------
     *  Null key handling
     * ------------------------------------------------------------- */
    @Test
    void containsKey_nullKeyWhenNotAdded() {
        // ConcurrentHashMapNullSafe permits null keys, but we verify the contract
        assertFalse(cache.containsKey(null), "containsKey(null) should safely return false when null key was not added.");
    }

    @Test
    void containsKey_nullKeyWhenAdded() {
        cache.put(null, 99);
        assertTrue(cache.containsKey(null), "containsKey(null) should return true after a null key has been added.");
    }

    /* -------------------------------------------------------------
     *  Different object type as key
     * ------------------------------------------------------------- */
    @Test
    void containsKey_differentObjectType() {
        Integer intKey = 12345;
        assertFalse(cache.containsKey(intKey), "When a key of a different type (Integer) that was never added is queried, containsKey should return false.");
    }

    /* -------------------------------------------------------------
     *  Concurrent access (thread‑safety hint)
     * ------------------------------------------------------------- */
    @Test
    void containsKey_concurrentPuts() throws Exception {
        String key = "delta";
        int threadCount = 5;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    startLatch.await();
                    cache.put(key, 42);
                } catch (InterruptedException ignored) {
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // release all threads
        startLatch.countDown();
        doneLatch.await();
        executor.shutdownNow();
        assertTrue(cache.containsKey(key), "Even under concurrent puts, once a key \"delta\" is present, containsKey must reliably return true.");
    }

    /* -------------------------------------------------------------
     *  LRU eviction behavior
     * ------------------------------------------------------------- */
    @Test
    void containsKey_lruEviction() {
        // capacity 2 -> after inserting three distinct keys, the first is evicted
        cache = new LockingLRUCacheStrategy<>(2);
        cache.put("key1", 1);
        cache.put("key2", 2);
        // triggers eviction of "key1"
        cache.put("key3", 3);
        assertFalse(cache.containsKey("key1"), "\"key1\" should have been evicted (capacity 2).");
        assertTrue(cache.containsKey("key2"), "\"key2\" should remain in the cache.");
        assertTrue(cache.containsKey("key3"), "\"key3\" should remain in the cache.");
    }

    /* -------------------------------------------------------------
     *  Clear operation effect
     * ------------------------------------------------------------- */
    @Test
    void containsKey_afterClear() {
        cache.put("alpha", 1);
        cache.clear();
        assertFalse(cache.containsKey("alpha"), "After clear(), containsKey should return false for any previously present key.");
    }

    /* -------------------------------------------------------------
     *  PutAll operation effect
     * ------------------------------------------------------------- */
    @Test
    void containsKey_afterPutAll() {
        Map<String, Integer> source = new HashMap<>();
        source.put("zeta", 42);
        cache.putAll(source);
        assertTrue(cache.containsKey("zeta"), "After putAll, containsKey should return true for newly added keys.");
    }

    /* -------------------------------------------------------------
     *  Reinsertion after removal
     * ------------------------------------------------------------- */
    @Test
    void containsKey_reinsertionAfterRemoval() {
        String key = "theta";
        cache.put(key, 5);
        cache.remove(key);
        cache.put(key, 6);
        assertTrue(cache.containsKey(key), "After reinserting a previously removed key, containsKey should return true.");
    }

    /* -------------------------------------------------------------
     *  Key with equal but distinct instance
     * ------------------------------------------------------------- */
    @Test
    void containsKey_equalButDistinctInstance() {
        CustomKey k1 = new CustomKey(5);
        // equals() returns true
        CustomKey k2 = new CustomKey(5);
        // store using its toString as key for simplicity
        cache.put(k1.toString(), 10);
        // Directly put using the actual object as key (LockingLRUCacheStrategy is generic, so we need a cache of CustomKey)
        LockingLRUCacheStrategy<CustomKey, Integer> customCache = new LockingLRUCacheStrategy<>(10);
        customCache.put(k1, 10);
        assertTrue(customCache.containsKey(k2), "containsKey must return true when queried with a different instance that is equal.");
    }

    /* -------------------------------------------------------------
     *  Hash collision keys
     * ------------------------------------------------------------- */
    @Test
    void containsKey_hashCollisionBeforeSecondInsert() {
        CollidingKey a = new CollidingKey("A");
        // same hashCode as a
        CollidingKey b = new CollidingKey("B");
        assertEquals(a.hashCode(), b.hashCode(), "Pre‑condition: both keys must have identical hashCode.");
        // using toString as actual map key for simplicity
        cache.put(a.toString(), 1);
        // Use a cache that stores CollidingKey objects directly
        LockingLRUCacheStrategy<CollidingKey, Integer> collCache = new LockingLRUCacheStrategy<>(10);
        collCache.put(a, 1);
        assertFalse(collCache.containsKey(b), "Only \"A\" inserted; containsKey(\"B\") must be false despite hash collision.");
    }

    @Test
    void containsKey_hashCollisionAfterSecondInsert() {
        CollidingKey a = new CollidingKey("A");
        // same hashCode as a
        CollidingKey b = new CollidingKey("B");
        LockingLRUCacheStrategy<CollidingKey, Integer> collCache = new LockingLRUCacheStrategy<>(10);
        collCache.put(a, 1);
        collCache.put(b, 2);
        assertTrue(collCache.containsKey(a), "After inserting both colliding keys, containsKey should be true for \"A\".");
        assertTrue(collCache.containsKey(b), "After inserting both colliding keys, containsKey should be true for \"B\".");
    }

    /* -------------------------------------------------------------
     *  Mutable key after mutation
     * ------------------------------------------------------------- */
    @Test
    void containsKey_mutableKeyAfterMutation() {
        MutableKey mutable = new MutableKey(1);
        LockingLRUCacheStrategy<MutableKey, Integer> mutableCache = new LockingLRUCacheStrategy<>(10);
        mutableCache.put(mutable, 100);
        // Mutate internal state that influences equals/hashCode
        mutable.setId(2);
        assertFalse(mutableCache.containsKey(mutable), "After mutating the key's state, containsKey should return false because the map can no longer locate the entry.");
    }

    /* -------------------------------------------------------------
     *  Removal of non‑existent key effect
     * ------------------------------------------------------------- */
    @Test
    void containsKey_removeNonExistentKey() {
        assertFalse(cache.containsKey("nonexistent"), "Pre‑condition: key must not exist.");
        // should be a no‑op and not throw
        cache.remove("nonexistent");
        assertFalse(cache.containsKey("nonexistent"), "After attempting to remove a non‑existent key, containsKey must still return false.");
    }

    /* -------------------------------------------------------------
     *  HashCode exception propagation
     * ------------------------------------------------------------- */
    @Test
    void containsKey_hashCodeExceptionPropagation() {
        BadHashKey badKey = new BadHashKey();
        // No entry is added; we just call containsKey which will invoke hashCode()
        assertThrows(IllegalStateException.class, () -> cache.containsKey(badKey), "A key whose hashCode() throws should cause containsKey to propagate the exception.");
    }

    /* -------------------------------------------------------------
     *  Equals exception propagation
     * ------------------------------------------------------------- */
    @Test
    void containsKey_equalsExceptionPropagation() {
        // Insert a normal key first
        String normalKey = "normal";
        cache.put(normalKey, 1);
        BadEqualsKey badEqualsKey = new BadEqualsKey();
        // When containsKey compares badEqualsKey with existing entry, equals throws
        assertThrows(IllegalArgumentException.class, () -> cache.containsKey(badEqualsKey), "containsKey must propagate exceptions thrown from equals().");
    }

    /* -------------------------------------------------------------
     *  Cache internal null reference (reflection hack)
     * ------------------------------------------------------------- */
    @Test
    void containsKey_internalCacheNullPointer() throws Exception {
        // Use reflection to set the private 'cache' field to null
        Field cacheField = LockingLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        cacheField.set(cache, null);
        assertThrows(NullPointerException.class, () -> cache.containsKey("anyKey"), "If the internal cache field is null, containsKey should throw NullPointerException.");
    }
}