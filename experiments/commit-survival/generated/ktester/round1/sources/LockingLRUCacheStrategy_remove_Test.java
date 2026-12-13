package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;

class LockingLRUCacheStrategy_remove_Test {

    private LockingLRUCacheStrategy<Integer, String> cache;

    /**
     * Simple custom key that uses an integer id for equality.
     */
    static final class Key {

        private final int id;

        Key(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Key))
                return false;
            return ((Key) o).id == this.id;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(id);
        }
    }

    /**
     * Key whose {@code hashCode()} throws a {@link NullPointerException}.
     */
    static final class BadHashKey {

        @Override
        public int hashCode() {
            throw new NullPointerException("bad hash");
        }

        @Override
        public boolean equals(Object o) {
            // never reached in our tests
            return true;
        }
    }

    /**
     * Key whose {@code hashCode()} throws a custom {@link RuntimeException}.
     */
    static final class BadHashKeyRuntime {

        @Override
        public int hashCode() {
            throw new RuntimeException("runtime hash failure");
        }

        @Override
        public boolean equals(Object o) {
            return true;
        }
    }

    /**
     * Key whose {@code equals()} throws a {@link RuntimeException}.
     */
    static final class BadEqualsKey {

        @Override
        public int hashCode() {
            return 1;
        }

        @Override
        public boolean equals(Object o) {
            throw new RuntimeException("equals failure");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh cache for each test to avoid cross‑test interference.
        // Capacity of 10 is arbitrary but sufficient for the scenarios.
        cache = new LockingLRUCacheStrategy<>(10);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the cache and drop the reference.
        if (cache != null) {
            cache.clear();
        }
        cache = null;
    }

    /**
     * Data for "remove existing key" group.
     */
    static Stream<Arguments> existingKeyProvider() {
        return Stream.of(Arguments.of("alpha", "value1"), Arguments.of(42, null));
    }

    /**
     * Data for "remove non‑existing key" group.
     */
    static Stream<Arguments> nonExistingKeyProvider() {
        return Stream.of(Arguments.of("missing"), Arguments.of((Object) null));
    }

    /**
     * Data for "remove key with equal but different type" group.
     */
    static Stream<Arguments> equalDifferentTypeProvider() {
        // Store an Integer key and attempt removal with a Long of the same numeric value.
        return Stream.of(Arguments.of(100, 100L, "value100"));
    }

    /**
     * Data for "remove custom object key" group.
     */
    static Stream<Arguments> customObjectKeyProvider() {
        return Stream.of(Arguments.of(new Key(5), "customValue"));
    }

    /**
     * Data for "remove key while other entries remain" group.
     */
    static Stream<Arguments> multipleEntriesProvider() {
        return Stream.of(Arguments.of(Map.of("a", "A", 42, "nullValue", "b", "B"), 42, "nullValue"));
    }

    @Test
    void removeExistingKey_returnsValueAndRemovesEntry() {
        // given
        Integer key = 1;
        String value = "one";
        cache.put(key, value);
        assertTrue(cache.containsKey(key), "Precondition: key must be present before removal");
        assertEquals(1, cache.size(), "Precondition: cache size must be 1 before removal");
        // when
        String removed = cache.remove(key);
        // then
        assertEquals(value, removed, "remove should return the associated value");
        assertFalse(cache.containsKey(key), "Key should no longer be present after removal");
        assertEquals(0, cache.size(), "Cache size should decrement after removal");
    }

    @Test
    void removeNonExistingKey_returnsNullAndLeavesCacheUnchanged() {
        // given
        Integer existingKey = 2;
        String existingValue = "two";
        cache.put(existingKey, existingValue);
        assertEquals(1, cache.size(), "Precondition: cache should contain one entry");
        // when
        // key that was never added
        String removed = cache.remove(999);
        // then
        assertNull(removed, "remove should return null for a missing key");
        assertTrue(cache.containsKey(existingKey), "Existing entry should remain untouched");
        assertEquals(1, cache.size(), "Cache size should remain unchanged");
    }

    @Test
    void removeNullKey_handlesNullKeyCorrectly() {
        // given
        String nullKeyValue = "nullKeyValue";
        cache.put(null, nullKeyValue);
        assertTrue(cache.containsKey(null), "Precondition: null key must be present before removal");
        assertEquals(1, cache.size(), "Precondition: cache size must be 1 before removal");
        // when
        String removed = cache.remove(null);
        // then
        assertEquals(nullKeyValue, removed, "remove should return the value associated with the null key");
        assertFalse(cache.containsKey(null), "Null key should no longer be present after removal");
        assertEquals(0, cache.size(), "Cache size should be zero after removing the null key");
    }

//     @ParameterizedTest(name = "[{index}] remove existing key ''{0}'' returns ''{1}''")
//     @MethodSource("existingKeyProvider")
//     void removeExistingKey_returnsValue(Object key, String expectedValue) {
//         // given
//         cache.put(key, expectedValue);
//         assertTrue(cache.containsKey(key), "Precondition: key must be present before removal");
//         int sizeBefore = cache.size();
//         // when
//         String removed = cache.remove(key);
//         // then
//         assertEquals(expectedValue, removed, "remove should return the stored value");
//         assertFalse(cache.containsKey(key), "Key should no longer be present after removal");
//         assertEquals(sizeBefore - 1, cache.size(), "Cache size must decrement by one");
//     }

//     @ParameterizedTest(name = "[{index}] remove non‑existing key ''{0}'' returns null")
//     @MethodSource("nonExistingKeyProvider")
//     void removeNonExistingKey_returnsNull(Object key) {
//         // given: a single entry that is *not* the key we will try to remove
//         cache.put("present", "value");
//         int sizeBefore = cache.size();
//         // when
//         String removed = cache.remove(key);
//         // then
//         assertNull(removed, "Removing a missing key must return null");
//         assertEquals(sizeBefore, cache.size(), "Cache size must stay unchanged");
//         assertTrue(cache.containsKey("present"), "Other entries must remain untouched");
//     }

    @Test
    void removeFromEmptyCache_returnsNull() {
        // given an empty cache
        assertEquals(0, cache.size());
        // when
        String removed = cache.remove("anyKey");
        // then
        assertNull(removed, "Removing from an empty cache must return null");
        assertEquals(0, cache.size(), "Cache size stays zero");
    }

//     @ParameterizedTest(name = "[{index}] remove key of different type but equal numeric value")
//     @MethodSource("equalDifferentTypeProvider")
//     void removeKeyWithEqualButDifferentType(Object storedKey, Object removalKey, String expectedValue) {
//         // given
//         cache.put(storedKey, expectedValue);
//         assertTrue(cache.containsKey(storedKey));
//         // when
//         String removed = cache.remove(removalKey);
//         // then
//         assertEquals(expectedValue, removed, "Removal with a different but numerically equal type should return the stored value");
//         assertFalse(cache.containsKey(storedKey), "Original key must be removed");
//     }

//     @ParameterizedTest(name = "[{index}] remove custom object key")
//     @MethodSource("customObjectKeyProvider")
//     void removeCustomObjectKey(Object key, String expectedValue) {
//         // given
//         cache.put(key, expectedValue);
//         assertTrue(cache.containsKey(key));
//         // when
//         // a different instance but equal
//         String removed = cache.remove(new Key(5));
//         // then
//         assertEquals(expectedValue, removed, "Should return value for equal custom key");
//         assertFalse(cache.containsKey(key), "Entry must be removed");
//     }

//     @Test
//     void removeKeyAndVerifySizeDecrement() {
//         // given three entries
//         cache.put("alpha", "value1");
//         cache.put("beta", "value2");
//         cache.put("gamma", "value3");
//         assertEquals(3, cache.size());
//         // when
//         String removed = cache.remove("beta");
//         // then
//         assertEquals("value2", removed, "Removed value must match");
//         assertEquals(2, cache.size(), "Cache size must decrement to 2");
//         assertTrue(cache.containsKey("alpha"));
//         assertTrue(cache.containsKey("gamma"));
//         assertFalse(cache.containsKey("beta"));
//     }

//     @ParameterizedTest(name = "[{index}] remove key while other entries remain")
//     @MethodSource("multipleEntriesProvider")
//     void removeKeyWhileOtherEntriesRemain(Map<Object, String> initialEntries, Object keyToRemove, String expectedValue) {
//         // given
//         initialEntries.forEach((k, v) -> cache.put(k, v));
//         int sizeBefore = cache.size();
//         // when
//         String removed = cache.remove(keyToRemove);
//         // then
//         assertEquals(expectedValue, removed, "Removed value must be returned");
//         assertEquals(sizeBefore - 1, cache.size(), "Size must decrement by one");
//         // verify that the remaining entries are still accessible
//         initialEntries.forEach((k, v) -> {
//             if (!Objects.equals(k, keyToRemove)) {
//                 assertTrue(cache.containsKey(k), "Remaining key '" + k + "' should still be present");
//                 assertEquals(v, cache.get(k), "Value for remaining key must be unchanged");
//             }
//         });
//     }

//     @Test
//     void removeKeyWithFaultyHashCode_throwsNullPointerException() {
//         // given a key whose hashCode throws NPE
//         BadHashKey badKey = new BadHashKey();
//         cache.put(badKey, "someValue");
//         // when / then
//         assertThrows(NullPointerException.class, () -> cache.remove(badKey), "remove should propagate NullPointerException from key.hashCode()");
//     }

//     @Test
//     void removeKeyWithFaultyHashCode_throwsRuntimeException() {
//         // given a key whose hashCode throws a custom RuntimeException
//         BadHashKeyRuntime badKey = new BadHashKeyRuntime();
//         cache.put(badKey, "someValue");
//         // when / then
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> cache.remove(badKey), "remove should propagate RuntimeException from key.hashCode()");
//         assertEquals("runtime hash failure", ex.getMessage());
//     }

//     @Test
//     void removeKeyWithFaultyEquals_throwsRuntimeException() {
//         // given a key whose equals throws RuntimeException
//         BadEqualsKey badKey = new BadEqualsKey();
//         cache.put(badKey, "someValue");
//         // when / then
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> cache.remove(badKey), "remove should propagate RuntimeException from key.equals()");
//         assertEquals("equals failure", ex.getMessage());
//     }
}