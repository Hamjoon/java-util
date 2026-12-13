package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class TTLCache_hashCode_Test {

    private TTLCache<Integer, String> ttlCache;

    /**
     * Key whose {@code hashCode()} returns a fixed negative value.
     */
    private static final class NegativeHashKey {

        @Override
        public int hashCode() {
            return -12_345;
        }

        @Override
        public boolean equals(Object o) {
            return this == o;
        }
    }

    /**
     * Object whose {@code hashCode()} returns 0.
     */
    private static final class ZeroHash {

        @Override
        public int hashCode() {
            return 0;
        }

        @Override
        public boolean equals(Object o) {
            return this == o;
        }
    }

    /**
     * Key that throws a {@code RuntimeException} when {@code hashCode()} is invoked.
     */
    private static final class BadHashKey {

        @Override
        public int hashCode() {
            throw new RuntimeException("bad key");
        }

        @Override
        public boolean equals(Object o) {
            return this == o;
        }
    }

    /**
     * Value that throws a {@code RuntimeException} when {@code hashCode()} is invoked.
     */
    private static final class BadHashValue {

        @Override
        public int hashCode() {
            throw new RuntimeException("bad value");
        }

        @Override
        public boolean equals(Object o) {
            return this == o;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a generous TTL so that entries do not expire during the test
        ttlCache = new TTLCache<>(60_000, -1);
    }

    @AfterEach
    void teardownAfterEach() {
        if (ttlCache != null) {
            ttlCache.clear();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared background purge thread used by TTLCache
        TTLCache.shutdown();
    }

    @Test
    void testHashCodeEmptyCache() {
        // An empty cache should return the seed value defined in the method (1)
        assertEquals(1, ttlCache.hashCode(), "hashCode of an empty TTLCache should be 1");
    }

//     @Test
//     void testHashCodeWithEntriesMatchesManualCalculation() {
//         ttlCache.put(1, "A");
//         ttlCache.put(2, "B");
//         ttlCache.put(3, "C");
//         // Manual calculation using the same algorithm as TTLCache.hashCode()
//         int expected = 1;
//         for (Map.Entry<Object, Object> e : ttlCache.entrySet()) {
//             Object key = e.getKey();
//             Object value = e.getValue();
//             expected = 31 * expected + (key == null ? 0 : key.hashCode());
//             expected = 31 * expected + (value == null ? 0 : value.hashCode());
//         }
//         assertEquals(expected, ttlCache.hashCode(), "hashCode should match manual calculation over the entry set");
//     }

    @Test
    void testHashCodeChangesWhenCacheIsModified() {
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        int hashBefore = ttlCache.hashCode();
        // Add a new entry – hash must change
        ttlCache.put(3, "C");
        int hashAfterAdd = ttlCache.hashCode();
        assertNotEquals(hashBefore, hashAfterAdd, "hashCode must change after adding a new entry");
        // Remove an entry – hash must change again
        ttlCache.remove(1);
        int hashAfterRemove = ttlCache.hashCode();
        assertNotEquals(hashAfterAdd, hashAfterRemove, "hashCode must change after removing an entry");
    }

//     @Test
//     void testHashCodeConsidersNullKeyAndNullValue() {
//         ttlCache.put(null, "nullKey");
//         ttlCache.put(4, null);
//         ttlCache.put(5, "value");
//         // Manual calculation that mirrors the implementation
//         int expected = 1;
//         for (Map.Entry<Object, Object> e : ttlCache.entrySet()) {
//             Object key = e.getKey();
//             Object value = e.getValue();
//             expected = 31 * expected + (key == null ? 0 : key.hashCode());
//             expected = 31 * expected + (value == null ? 0 : value.hashCode());
//         }
//         assertEquals(expected, ttlCache.hashCode(), "hashCode must correctly handle null keys and null values");
//     }

//     @Test
//     void testHashCodeSingleEntry() {
//         // key "a", value "b"
//         ttlCache.put("a", "b");
//         // pre‑calculated value
//         int expected = 4066;
//         assertEquals(expected, ttlCache.hashCode(), "hashCode with a single entry (\"a\",\"b\") should be 4066");
//     }

//     @Test
//     void testHashCodeTwoEntriesSequential() {
//         ttlCache.put("a", "b");
//         ttlCache.put("c", "d");
//         int expected = 3_910_595;
//         assertEquals(expected, ttlCache.hashCode(), "hashCode with entries (\"a\",\"b\"), (\"c\",\"d\") should be 3910595");
//     }

    @Test
    void testHashCodeNullKey() {
        ttlCache.put(null, "v");
        // 31*1 + 0 -> 31 ; 31*31 + 118 = 1079
        int expected = 1_079;
        assertEquals(expected, ttlCache.hashCode(), "hashCode with null key and value \"v\" should be 1079");
    }

//     @Test
//     void testHashCodeNullValue() {
//         ttlCache.put("k", null);
//         // key hash 107
//         int expected = 4_278;
//         assertEquals(expected, ttlCache.hashCode(), "hashCode with key \"k\" and null value should be 4278");
//     }

    @Test
    void testHashCodeBothNull() {
        ttlCache.put(null, null);
        // 31*31
        int expected = 961;
        assertEquals(expected, ttlCache.hashCode(), "hashCode with both key and value null should be 961");
    }

//     @Test
//     void testHashCodeThreeEntriesOverflow() {
//         ttlCache.put("x", "y");
//         ttlCache.put("y", "z");
//         ttlCache.put("z", "x");
//         int expected = 1_408_402_837;
//         assertEquals(expected, ttlCache.hashCode(), "hashCode with three entries (\"x\",\"y\"), (\"y\",\"z\"), (\"z\",\"x\") should match expected overflow handling");
//     }

//     @Test
//     void testHashCodeDuplicateEntries() {
//         ttlCache.put("a", "a");
//         // duplicate key/value pair added again
//         ttlCache.put("a", "a");
//         int expected = 3_909_569;
//         assertEquals(expected, ttlCache.hashCode(), "hashCode with duplicate entry (\"a\",\"a\") twice should be 3909569");
//     }

//     @Test
//     void testHashCodeInsertionOrderMatters_FirstAB() {
//         ttlCache.put("a", "a");
//         ttlCache.put("b", "b");
//         int expected = 3_909_601;
//         assertEquals(expected, ttlCache.hashCode(), "hashCode with insertion order (\"a\",\"a\"), (\"b\",\"b\") should be 3909601");
//     }

//     @Test
//     void testHashCodeInsertionOrderMatters_FirstBA() {
//         ttlCache.put("b", "b");
//         ttlCache.put("a", "a");
//         int expected = 3_940_321;
//         assertEquals(expected, ttlCache.hashCode(), "hashCode with insertion order (\"b\",\"b\"), (\"a\",\"a\") should be 3940321");
//     }

//     @Test
//     void testHashCodeCustomNegativeKeyHash() {
//         ttlCache.put(new NegativeHashKey(), "v");
//         int expected = -381_616;
//         assertEquals(expected, ttlCache.hashCode(), "hashCode with a key returning negative hashCode should be -381616");
//     }

//     @Test
//     void testHashCodeZeroHashObjects() {
//         ttlCache.put(new ZeroHash(), new ZeroHash());
//         // same as both null case
//         int expected = 961;
//         assertEquals(expected, ttlCache.hashCode(), "hashCode with key/value objects that return 0 should be 961");
//     }

    @Test
    void testHashCodeThrowsWhenHeadIsNull() throws Exception {
        // Break internal 'head' reference via reflection
        Field headField = TTLCache.class.getDeclaredField("head");
        headField.setAccessible(true);
        headField.set(ttlCache, null);
        assertThrows(NullPointerException.class, ttlCache::hashCode, "hashCode should throw NPE when internal head is null");
    }

    @Test
    void testHashCodeThrowsWhenTailIsNull() throws Exception {
        // Break internal 'tail' reference via reflection
        Field tailField = TTLCache.class.getDeclaredField("tail");
        tailField.setAccessible(true);
        tailField.set(ttlCache, null);
        assertThrows(NullPointerException.class, ttlCache::hashCode, "hashCode should throw NPE when internal tail is null");
    }

//     @Test
//     void testHashCodePropagatesRuntimeExceptionFromKey() {
//         ttlCache.put(new BadHashKey(), "good");
//         RuntimeException ex = assertThrows(RuntimeException.class, ttlCache::hashCode, "hashCode should propagate RuntimeException thrown by key.hashCode()");
//         assertEquals("bad key", ex.getMessage());
//     }

//     @Test
//     void testHashCodePropagatesRuntimeExceptionFromValue() {
//         ttlCache.put("good", new BadHashValue());
//         RuntimeException ex = assertThrows(RuntimeException.class, ttlCache::hashCode, "hashCode should propagate RuntimeException thrown by value.hashCode()");
//         assertEquals("bad value", ex.getMessage());
//     }
}