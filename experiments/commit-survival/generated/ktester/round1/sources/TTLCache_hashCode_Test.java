package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.LinkedHashMap;

@ExtendWith(MockitoExtension.class)
class TTLCache_hashCode_Test {

    /**
     * Cache used for the majority of tests – a long TTL so entries do not expire unintentionally.
     */
    private TTLCache<Integer, String> ttlCache;

    /**
     * Helper class whose hashCode deliberately throws IllegalStateException.
     */
    private static final class BadKey {

        @Override
        public int hashCode() {
            throw new IllegalStateException("BadKey hashCode failure");
        }

        @Override
        public boolean equals(Object o) {
            return this == o;
        }
    }

    /**
     * Helper class whose hashCode deliberately throws RuntimeException.
     */
    private static final class BadValue {

        @Override
        public int hashCode() {
            throw new RuntimeException("BadValue hashCode boom");
        }

        @Override
        public boolean equals(Object o) {
            return this == o;
        }
    }

    /**
     * Runs before each test method.
     */
    @BeforeEach
    void setupBeforeEach() {
        // 10‑second TTL, no size limit – enough time for the test to execute without expiration.
        ttlCache = new TTLCache<>(10_000L, -1);
    }

    /**
     * Runs after each test method.
     */
    @AfterEach
    void teardownAfterEach() {
        if (ttlCache != null) {
            // Ensure the cache is empty for the next test.
            ttlCache.clear();
        }
    }

    /**
     * Runs once after all tests have finished.
     */
    @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared background purge thread used by TTLCache.
        TTLCache.shutdown();
    }

    @Test
    void hashCodeMatchesManualComputation() {
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        ttlCache.put(3, "C");
        // Manual computation using the same algorithm as TTLCache.hashCode()
        int expected = 1;
        for (Map.Entry<Integer, String> e : ttlCache.entrySet()) {
            Object key = e.getKey();
            Object value = e.getValue();
            expected = 31 * expected + (key == null ? 0 : key.hashCode());
            expected = 31 * expected + (value == null ? 0 : value.hashCode());
        }
        assertEquals(expected, ttlCache.hashCode(), "TTLCache.hashCode() should produce the same result as a manual iteration over entrySet()");
    }

    @Test
    void hashCodeIsStableWhenCacheUnchanged() {
        ttlCache.put(10, "X");
        ttlCache.put(20, "Y");
        int first = ttlCache.hashCode();
        int second = ttlCache.hashCode();
        assertEquals(first, second, "Calling hashCode() repeatedly without modification must return the same value");
    }

    @Test
    void hashCodeChangesAfterAddingEntry() {
        ttlCache.put(1, "A");
        int before = ttlCache.hashCode();
        ttlCache.put(2, "B");
        int after = ttlCache.hashCode();
        assertNotEquals(before, after, "hashCode() must change after a new entry is added");
    }

    @Test
    void hashCodeChangesAfterRemovingEntry() {
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        int before = ttlCache.hashCode();
        ttlCache.remove(1);
        int after = ttlCache.hashCode();
        assertNotEquals(before, after, "hashCode() must change after an entry is removed");
    }

    @Test
    void hashCodeReflectsExpiration() throws InterruptedException {
        // Very short TTL so the entry will expire during the test.
        TTLCache<Integer, String> shortCache = new TTLCache<>(200L, -1, 50L);
        shortCache.put(1, "expire");
        // should include the entry
        int hashBefore = shortCache.hashCode();
        // Wait longer than the TTL + cleanup interval.
        TimeUnit.MILLISECONDS.sleep(300L);
        // entry should have been purged
        int hashAfter = shortCache.hashCode();
        // When the cache is empty, the algorithm returns the initial value 1.
        assertEquals(1, hashAfter, "After expiration the cache is empty, so hashCode() should be 1");
        assertNotEquals(hashBefore, hashAfter, "hashCode() must change after entries expire and are removed from the cache");
        // cleanup for this local instance
        shortCache.clear();
    }

    @Test
    void hashCodeHandlesNullKeyAndValue() {
        ttlCache.put(null, null);
        ttlCache.put(1, null);
        ttlCache.put(null, "value");
        int expected = 1;
        for (Map.Entry<Integer, String> e : ttlCache.entrySet()) {
            Object key = e.getKey();
            Object value = e.getValue();
            expected = 31 * expected + (key == null ? 0 : key.hashCode());
            expected = 31 * expected + (value == null ? 0 : value.hashCode());
        }
        assertEquals(expected, ttlCache.hashCode(), "hashCode() must correctly handle null keys and values");
    }

    @Test
    void hashCodeEmptyCache() {
        // No entries added.
        assertEquals(1, ttlCache.hashCode(), "Empty cache should return the initial hash value 1");
    }

    @Test
    void hashCodeSingleEntryNonNull() {
        TTLCache<String, String> cache = new TTLCache<>(10_000L, -1);
        cache.put("a", "b");
        int expected = (31 * 1 + "a".hashCode()) * 31 + "b".hashCode();
        assertEquals(4066, expected, "Pre‑computed expected value sanity check");
        assertEquals(expected, cache.hashCode(), "Single non‑null entry hashCode must match manual calculation");
    }

    @Test
    void hashCodeTwoEntriesInOrder() {
        TTLCache<String, String> cache = new TTLCache<>(10_000L, -1);
        cache.put("a", "b");
        cache.put("c", "d");
        int expected = 1;
        expected = 31 * expected + "a".hashCode();
        expected = 31 * expected + "b".hashCode();
        expected = 31 * expected + "c".hashCode();
        expected = 31 * expected + "d".hashCode();
        assertEquals(3910595, expected, "Sanity check of expected value");
        assertEquals(expected, cache.hashCode(), "Two entries should produce the documented hash value");
    }

    @Test
    void hashCodeSingleEntryNullKey() {
        TTLCache<String, String> cache = new TTLCache<>(10_000L, -1);
        cache.put(null, "b");
        // 1059
        int expected = (31 * 1 + 0) * 31 + "b".hashCode();
        assertEquals(1059, expected, "Sanity check of expected value");
        assertEquals(expected, cache.hashCode(), "Null key should contribute 0 to the hash");
    }

    @Test
    void hashCodeSingleEntryNullValue() {
        TTLCache<String, String> cache = new TTLCache<>(10_000L, -1);
        cache.put("a", null);
        // 3968
        int expected = (31 * 1 + "a".hashCode()) * 31 + 0;
        assertEquals(3968, expected, "Sanity check of expected value");
        assertEquals(expected, cache.hashCode(), "Null value should contribute 0 to the hash");
    }

    @Test
    void hashCodeSingleEntryBothNull() {
        TTLCache<String, String> cache = new TTLCache<>(10_000L, -1);
        cache.put(null, null);
        // 961
        int expected = (31 * 1 + 0) * 31 + 0;
        assertEquals(961, expected, "Sanity check of expected value");
        assertEquals(expected, cache.hashCode(), "Both key and value null should produce hash 961");
    }

    @Test
    void hashCodeClearResets() {
        TTLCache<String, String> cache = new TTLCache<>(10_000L, -1);
        cache.put("x", "y");
        cache.put("y", "z");
        cache.clear();
        assertEquals(1, cache.hashCode(), "After clear the cache is empty, hashCode must be reset to 1");
    }

    @Test
    void hashCodeThreeEntriesOverflow() {
        TTLCache<String, String> cache = new TTLCache<>(10_000L, -1);
        cache.put("a", "b");
        cache.put("c", "d");
        cache.put("e", "f");
        int expected = 1;
        expected = 31 * expected + "a".hashCode();
        expected = 31 * expected + "b".hashCode();
        expected = 31 * expected + "c".hashCode();
        expected = 31 * expected + "d".hashCode();
        expected = 31 * expected + "e".hashCode();
        // overflow to -536882268
        expected = 31 * expected + "f".hashCode();
        assertEquals(-536882268, expected, "Sanity check of overflowed expected value");
        assertEquals(expected, cache.hashCode(), "Three entries should overflow to the documented negative hash");
    }

    @Test
    void hashCodeOverwriteExistingKey() {
        TTLCache<String, String> cache = new TTLCache<>(10_000L, -1);
        cache.put("a", "b");
        // overwrite
        cache.put("a", "c");
        // 4067
        int expected = (31 * 1 + "a".hashCode()) * 31 + "c".hashCode();
        assertEquals(4067, expected, "Sanity check of expected value");
        assertEquals(expected, cache.hashCode(), "Overwriting a key must reflect only the latest value in the hash");
    }

    @Test
    void hashCodeRemovalOfEntry() {
        TTLCache<String, String> cache = new TTLCache<>(10_000L, -1);
        cache.put("a", "b");
        cache.put("c", "d");
        cache.remove("a");
        // 4130
        int expected = (31 * 1 + "c".hashCode()) * 31 + "d".hashCode();
        assertEquals(4130, expected, "Sanity check of expected value");
        assertEquals(expected, cache.hashCode(), "After removal only remaining entries should contribute to the hash");
    }

    @Test
    void hashCodePutAllWithNulls() {
        TTLCache<String, String> cache = new TTLCache<>(10_000L, -1);
        Map<String, String> src = new LinkedHashMap<>();
        src.put(null, "x");
        src.put("y", null);
        src.put("z", "w");
        cache.putAll(src);
        int expected = 1;
        // null key
        expected = 31 * expected + 0;
        // value "x"
        expected = 31 * expected + "x".hashCode();
        // key "y"
        expected = 31 * expected + "y".hashCode();
        // null value
        expected = 31 * expected + 0;
        // key "z"
        expected = 31 * expected + "z".hashCode();
        // value "w"
        expected = 31 * expected + "w".hashCode();
        assertEquals(1001934813, expected, "Sanity check of expected value");
        assertEquals(expected, cache.hashCode(), "putAll with null keys/values must follow the same algorithm");
    }

    @Test
    void hashCodeClearThenAddNewEntry() {
        TTLCache<String, String> cache = new TTLCache<>(10_000L, -1);
        cache.put("any", "thing");
        cache.clear();
        cache.put("k", "v");
        // 4396
        int expected = (31 * 1 + "k".hashCode()) * 31 + "v".hashCode();
        assertEquals(4396, expected, "Sanity check of expected value");
        assertEquals(expected, cache.hashCode(), "Hash must be recomputed after a clear followed by a new entry");
    }

    @Test
    void hashCodeFiveEntriesOverflowTest() {
        TTLCache<String, String> cache = new TTLCache<>(10_000L, -1);
        cache.put("a", "b");
        cache.put("c", "d");
        cache.put("e", "f");
        cache.put("g", "h");
        cache.put("i", "j");
        int expected = 1;
        for (String key : new String[] { "a", "c", "e", "g", "i" }) {
            // b,d,f,h,j
            String value = String.valueOf((char) (key.charAt(0) + 1));
            expected = 31 * expected + key.hashCode();
            expected = 31 * expected + value.hashCode();
        }
        // Expected overflowed result per specification
        assertEquals(1863698278, expected, "Sanity check of expected overflowed value");
        assertEquals(expected, cache.hashCode(), "Five entries should produce the documented overflowed hash");
    }

    @Test
    void hashCodeNullHeadThrowsNPE() throws Exception {
        TTLCache<String, String> cache = new TTLCache<>(10_000L, -1);
        // ensure internal structures are initialized
        cache.put("a", "b");
        // Use reflection to set the private 'head' field to null.
        Field headField = TTLCache.class.getDeclaredField("head");
        headField.setAccessible(true);
        headField.set(cache, null);
        assertThrows(NullPointerException.class, cache::hashCode, "When head is null, hashCode() should throw NullPointerException");
    }

    @Test
    void hashCodeNullTailThrowsNPE() throws Exception {
        TTLCache<String, String> cache = new TTLCache<>(10_000L, -1);
        // initialize head and tail
        cache.put("a", "b");
        // Set 'tail' to null while keeping 'head' intact.
        Field tailField = TTLCache.class.getDeclaredField("tail");
        tailField.setAccessible(true);
        tailField.set(cache, null);
        assertThrows(NullPointerException.class, cache::hashCode, "When tail is null, hashCode() should eventually dereference a null node and throw NPE");
    }

    @Test
    void hashCodeKeyHashCodeExceptionPropagates() {
        TTLCache<BadKey, String> cache = new TTLCache<>(10_000L, -1);
        cache.put(new BadKey(), "value");
        IllegalStateException ex = assertThrows(IllegalStateException.class, cache::hashCode, "Exception from key.hashCode() must propagate");
        assertEquals("BadKey hashCode failure", ex.getMessage());
    }

    @Test
    void hashCodeValueHashCodeExceptionPropagates() {
        TTLCache<String, BadValue> cache = new TTLCache<>(10_000L, -1);
        cache.put("key", new BadValue());
        RuntimeException ex = assertThrows(RuntimeException.class, cache::hashCode, "Exception from value.hashCode() must propagate");
        assertEquals("BadValue hashCode boom", ex.getMessage());
    }
}
