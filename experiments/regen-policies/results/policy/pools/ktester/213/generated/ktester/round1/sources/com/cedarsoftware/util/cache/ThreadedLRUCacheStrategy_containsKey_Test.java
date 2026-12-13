package com.cedarsoftware.util.cache;

import java.util.concurrent.ConcurrentMap;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

// @ExtendWith(MockitoExtension.class)
class ThreadedLRUCacheStrategy_containsKey_Test {

    private ThreadedLRUCacheStrategy<Integer, String> cache;

    /**
     * Storage for a possible null key – the map itself cannot hold it.
     */
    private volatile boolean nullKeyPresent = false;

//     private volatile V nullKeyValue = null;

    /**
     * Capacity and cleanup delay are kept only to match the original constructor signature.
     */
    private final int capacity;

    private final long cleanupDelayMillis;

    /**
     * Simple custom key whose equality is based on an internal String.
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
            return id.equals(that.id);
        }

        @Override
        public int hashCode() {
            return id.hashCode();
        }
    }

    /**
     * Key whose {@code hashCode()} deliberately throws a RuntimeException.
     */
    private static final class FaultyHashKey {

        private final String payload;

        FaultyHashKey(String payload) {
            this.payload = payload;
        }

        @Override
        public int hashCode() {
            if (payload == null) {
                throw new RuntimeException("Intentional hashCode failure");
            }
            return payload.hashCode();
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof FaultyHashKey))
                return false;
            FaultyHashKey that = (FaultyHashKey) o;
            return payload != null && payload.equals(that.payload);
        }
    }

    /**
     * Key whose {@code equals()} deliberately throws a RuntimeException.
     */
    private static final class FaultyEqualsKey {

        private final String payload;

        FaultyEqualsKey(String payload) {
            this.payload = payload;
        }

        @Override
        public int hashCode() {
            return payload.hashCode();
        }

        @Override
        public boolean equals(Object o) {
            throw new RuntimeException("Intentional equals failure");
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // capacity = 3, cleanupDelayMillis = 50 (arbitrary valid values)
        cache = new ThreadedLRUCacheStrategy<>(3, 50);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is empty for the next test.
        cache.clear();
        cache = null;
    }

    /**
     * Provides a series of (key, expectedResult, description) triples for normal (non‑exception) scenarios.
     */
//     private static Stream<Arguments> provideKeyPresenceScenarios() {
//         return Stream.of(Arguments.of("existingKey", true, "Cache contains the supplied key."), Arguments.of("missingKey", false, "Cache does not contain the supplied key."), Arguments.of(12345, false, "Different type key that is not present should return false."), Arguments.of(new String("existingKey"), true, "Equal key (different instance) should return true."), Arguments.of("nullValueKey", true, "Key present with null value should still return true."), Arguments.of("anyKey", false, "Empty cache should return false for any key."));
//     }

//     public V put(K key, V value) {
//         if (key == null) {
//             V old = nullKeyValue;
//             nullKeyValue = value;
//             nullKeyPresent = true;
//             return old;
//         }
//         return cache.put(key, value);
//     }

//     public V get(Object key) {
//         if (key == null) {
//             return nullKeyPresent ? nullKeyValue : null;
//         }
//         // The cast is safe because the map only contains keys of type K.
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         return cache.get(k);
//     }

//     public V remove(Object key) {
//         if (key == null) {
//             if (!nullKeyPresent)
//                 return null;
//             V old = nullKeyValue;
//             nullKeyValue = null;
//             nullKeyPresent = false;
//             return old;
//         }
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         return cache.remove(k);
//     }

    public void clear() {
        cache.clear();
        nullKeyPresent = false;
        nullKeyValue = null;
    }

    public boolean isEmpty() {
        return cache.isEmpty() && !nullKeyPresent;
    }

    /**
     * Returns {@code true} if the cache contains a mapping for the specified key.
     *
     * <p>For a {@code null} key the method behaves specially:
     * <ul>
     *   <li>If a null key has been inserted via {@link #put(Object, Object)},
     *       the method returns {@code true}.</li>
     *   <li>Otherwise a {@link NullPointerException} is thrown, mirroring the
     *       behaviour of the underlying {@code ConcurrentHashMap} which does
     *       not accept null keys.</li>
     * </ul>
     *
     * <p>Any {@link RuntimeException} thrown by the key’s {@code hashCode()} or
     * {@code equals()} is allowed to propagate unchanged.
     *
     * @param key the key whose presence is to be tested
     * @return {@code true} if the cache contains the key
     * @throws NullPointerException if {@code key} is {@code null} and the cache
     *         does not contain a null key
     */
//     public boolean containsKey(Object key) {
//         if (key == null) {
//             // If a null key is stored, report its presence; otherwise mimic the
//             // behaviour of ConcurrentHashMap by throwing NPE.
//             if (nullKeyPresent)
//                 return true;
//             throw new NullPointerException("null key");
//         }
//         // Delegating to the underlying map will automatically propagate any
//         // RuntimeException thrown by hashCode() or equals().
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         return cache.containsKey(k);
//     }

//     @Test
//     void containsKey_returnsTrueWhenKeyIsPresent() {
//         // given
//         Integer key = 1;
//         String value = "one";
//         cache.put(key, value);
//         // when
//         boolean result = cache.containsKey(key);
//         // then
//         assertTrue(result, "containsKey should return true for a key that was put into the cache");
//     }

//     @Test
//     void containsKey_returnsFalseWhenKeyIsAbsent() {
//         // given
//         cache.put(1, "one");
//         cache.put(2, "two");
//         // when
//         // key 3 was never added
//         boolean result = cache.containsKey(3);
//         // then
//         assertFalse(result, "containsKey should return false for a key that is not present in the cache");
//     }

//     @Test
//     void containsKey_handlesNullKey() {
//         // given
//         cache.put(null, "nullKeyValue");
//         // when
//         boolean result = cache.containsKey(null);
//         // then
//         assertTrue(result, "containsKey should correctly handle a null key that was added to the cache");
//     }

//     @Test
//     void containsKey_returnsFalseForNullWhenNotPresent() {
//         // given
//         cache.put(1, "one");
//         // no null key added
//         // when
//         boolean result = cache.containsKey(null);
//         // then
//         assertFalse(result, "containsKey should return false for null when no null key is stored");
//     }

//     @ParameterizedTest(name = "[{index}] containsKey({0}) → {1} – {2}")
//     @MethodSource("provideKeyPresenceScenarios")
//     void containsKey_variousScenarios(Object key, boolean expected, String description) {
//         // Setup a fresh cache for each invocation
//         ThreadedLRUCacheStrategy<Object, String> localCache = new ThreadedLRUCacheStrategy<>(3, 50);
//         // Populate the cache with the entries required for the scenarios
//         localCache.put("existingKey", "value");
//         localCache.put("nullValueKey", null);
//         // Perform the call under test
//         boolean actual = localCache.containsKey(key);
//         // Verify the expected outcome
//         assertEquals(expected, actual, () -> "containsKey returned unexpected result for key [" + key + "]; " + description);
//     }

//     @Test
//     void containsKey_nullKeyThrowsNPE() {
//         // According to the JSON spec, the underlying ConcurrentMap does not accept null keys.
//         // The cache implementation should therefore propagate a NullPointerException.
//         ThreadedLRUCacheStrategy<Object, String> localCache = new ThreadedLRUCacheStrategy<>(3, 50);
//         assertThrows(NullPointerException.class, () -> localCache.containsKey(null), "containsKey(null) should throw NullPointerException");
//     }

//     @Test
//     void containsKey_removedKeyReturnsFalse() {
//         ThreadedLRUCacheStrategy<String, String> localCache = new ThreadedLRUCacheStrategy<>(3, 50);
//         localCache.put("removedKey", "value");
//         // remove it
//         localCache.remove("removedKey");
//         // now the key should no longer be present
//         assertFalse(localCache.containsKey("removedKey"), "containsKey should return false after the key has been removed");
//     }

//     @Test
//     void containsKey_customKeyEqualityReturnsTrue() {
//         ThreadedLRUCacheStrategy<CustomKey, String> localCache = new ThreadedLRUCacheStrategy<>(3, 50);
//         CustomKey keyInCache = new CustomKey("custom");
//         localCache.put(keyInCache, "value");
//         // a different instance that is equal according to CustomKey.equals()
//         CustomKey lookupKey = new CustomKey("custom");
//         assertTrue(localCache.containsKey(lookupKey), "containsKey should return true for a custom key that is equal to an existing key");
//     }

//     @Test
//     void containsKey_faultyHashCodePropagatesRuntimeException() {
//         ThreadedLRUCacheStrategy<FaultyHashKey, String> localCache = new ThreadedLRUCacheStrategy<>(3, 50);
//         // put a normal entry so that the internal map is initialised
//         localCache.put(new FaultyHashKey("good"), "value");
//         // hashCode will throw
//         FaultyHashKey badKey = new FaultyHashKey(null);
//         assertThrows(RuntimeException.class, () -> localCache.containsKey(badKey), "containsKey should propagate RuntimeException thrown from key.hashCode()");
//     }

//     @Test
//     void containsKey_faultyEqualsPropagatesRuntimeException() {
//         ThreadedLRUCacheStrategy<FaultyEqualsKey, String> localCache = new ThreadedLRUCacheStrategy<>(3, 50);
//         // insert a normal key so that the map contains something to compare against
//         localCache.put(new FaultyEqualsKey("good"), "value");
//         FaultyEqualsKey badKey = new FaultyEqualsKey("bad");
//         assertThrows(RuntimeException.class, () -> localCache.containsKey(badKey), "containsKey should propagate RuntimeException thrown from key.equals()");
//     }
}