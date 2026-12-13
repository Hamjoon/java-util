package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class LockingLRUCacheStrategy_hashCode_Test {

    private static final int CAPACITY = 10;

    private LockingLRUCacheStrategy<Integer, String> cache;

    @BeforeEach
    void setupBeforeEach() {
        cache = new LockingLRUCacheStrategy<>(CAPACITY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared between tests to avoid cross‑test contamination
        cache.clear();
    }

    // -------------------------------------------------------------------------
    private static Stream<Arguments> emptyProvider() {
        // placeholder – not used currently
        return Stream.empty();
    }

    /**
     * Verify that an empty cache returns the base hash code value (1) as defined
     * by the implementation.
     */
    @Test
    void hashCode_EmptyCache_ReturnsBaseValue() {
        // loop is never entered, so hashCode stays at 1
        int expected = 1;
        assertEquals(expected, cache.hashCode(), "hashCode of an empty LockingLRUCacheStrategy should be 1");
    }

    /**
     * Verify that a cache containing several entries (including null key/value)
     * produces the same hash code as the algorithm defined in the class.
     */
    @Test
    void hashCode_NonEmptyCache_MatchesManualComputation() {
        // Populate the cache – insertion order is the order used by the internal
        // linked list for the first put of each key.
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(null, "nullKey");
        cache.put(3, null);
        cache.put(4, "four");
        // Manual computation using the same algorithm as LockingLRUCacheStrategy.hashCode()
        int expected = 1;
        List<Map.Entry<Integer, String>> entriesInOrder = new ArrayList<>();
        // The internal order after the above puts is the insertion order because no
        // get() or re‑put of existing keys has been performed.
        entriesInOrder.add(new AbstractMap.SimpleEntry<>(1, "one"));
        entriesInOrder.add(new AbstractMap.SimpleEntry<>(2, "two"));
        entriesInOrder.add(new AbstractMap.SimpleEntry<>(null, "nullKey"));
        entriesInOrder.add(new AbstractMap.SimpleEntry<>(3, null));
        entriesInOrder.add(new AbstractMap.SimpleEntry<>(4, "four"));
        for (Map.Entry<Integer, String> e : entriesInOrder) {
            Object key = e.getKey();
            Object value = e.getValue();
            expected = 31 * expected + (key == null ? 0 : key.hashCode());
            expected = 31 * expected + (value == null ? 0 : value.hashCode());
        }
        assertEquals(expected, cache.hashCode(), "hashCode should match the manually computed value based on cache contents");
    }

    /**
     * Verify that modifying the cache after a hashCode call changes the result.
     */
    @Test
    void hashCode_AfterModification_ChangesValue() {
        cache.put(10, "ten");
        int firstHash = cache.hashCode();
        // add a new entry
        cache.put(20, "twenty");
        int secondHash = cache.hashCode();
        assertNotEquals(firstHash, secondHash, "hashCode should change after the cache content is modified");
    }

    @Test
    void hashCode_SingleEntry_NonNull() {
        // key = 5, value = "a"
        cache.put(5, "a");
        // pre‑calculated in the JSON spec
        int expected = 1213;
        assertEquals(expected, cache.hashCode(), "hashCode with a single non‑null entry should match the expected value");
    }

    @Test
    void hashCode_SingleEntry_NullKey() {
        // key = null, value = "a"
        cache.put(null, "a");
        int expected = 1058;
        assertEquals(expected, cache.hashCode(), "hashCode with a null key should match the expected value");
    }

    @Test
    void hashCode_SingleEntry_NullValue() {
        // key = 5, value = null
        cache.put(5, null);
        int expected = 1116;
        assertEquals(expected, cache.hashCode(), "hashCode with a null value should match the expected value");
    }

    @Test
    void hashCode_MultipleEntries_OrderPreserved() {
        // (5,"a") then (10,"b")
        cache.put(5, "a");
        cache.put(10, "b");
        int expected = 1_166_101;
        assertEquals(expected, cache.hashCode(), "hashCode with multiple entries should respect insertion order");
    }

    @Test
    void hashCode_MultipleEntries_WithNulls() {
        // first (null,null) then (5,"a")
        cache.put(null, null);
        cache.put(5, "a");
        int expected = 923_773;
        assertEquals(expected, cache.hashCode(), "hashCode with null keys/values mixed with normal entries should match expected value");
    }

    @Test
    void hashCode_AfterRemoval_ChangesAccordingly() {
        // initial entries
        cache.put(5, "a");
        cache.put(10, "b");
        // remove the first entry (key 5)
        cache.remove(5);
        int expected = 1_369;
        assertEquals(expected, cache.hashCode(), "hashCode after removal should reflect the remaining entries");
    }

    @Test
    void hashCode_Idempotent_NoChangeBetweenCalls() {
        cache.put(5, "a");
        int first = cache.hashCode();
        int second = cache.hashCode();
        assertEquals(first, second, "hashCode should be deterministic when the cache is not modified");
    }

    @Test
    void hashCode_NullHead_ThrowsNPE() throws Exception {
        // Use reflection to set the private 'head' field to null
        Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
        headField.setAccessible(true);
        headField.set(cache, null);
        assertThrows(NullPointerException.class, cache::hashCode, "Calling hashCode when internal head is null should throw NPE");
    }

    @Test
    void hashCode_NullTail_ThrowsNPE() throws Exception {
        // Use reflection to set the private 'tail' field to null
        Field tailField = LockingLRUCacheStrategy.class.getDeclaredField("tail");
        tailField.setAccessible(true);
        tailField.set(cache, null);
        assertThrows(NullPointerException.class, cache::hashCode, "Calling hashCode when internal tail is null should throw NPE");
    }

    @Test
    void hashCode_KeyHashCodeThrows_PropagatesException() {
        // Create a key whose hashCode() throws RuntimeException
        Object badKey = new Object() {

            @Override
            public int hashCode() {
                throw new RuntimeException("bad key");
            }
        };
        // ensure map is not empty
        cache.put(null, "value");
        // Use raw type to bypass generic compile‑time check
        LockingLRUCacheStrategy rawCache = (LockingLRUCacheStrategy) cache;
        rawCache.put(badKey, "value");
        RuntimeException ex = assertThrows(RuntimeException.class, rawCache::hashCode, "Exception from key.hashCode() should propagate");
        assertEquals("bad key", ex.getMessage());
    }

    @Test
    void hashCode_ValueHashCodeThrows_PropagatesException() {
        // Create a value whose hashCode() throws RuntimeException
        Object badValue = new Object() {

            @Override
            public int hashCode() {
                throw new RuntimeException("bad value");
            }
        };
        // Use raw type to bypass generic compile‑time check
        LockingLRUCacheStrategy rawCache = (LockingLRUCacheStrategy) cache;
        rawCache.put(1, badValue);
        RuntimeException ex = assertThrows(RuntimeException.class, rawCache::hashCode, "Exception from value.hashCode() should propagate");
        assertEquals("bad value", ex.getMessage());
    }
}
