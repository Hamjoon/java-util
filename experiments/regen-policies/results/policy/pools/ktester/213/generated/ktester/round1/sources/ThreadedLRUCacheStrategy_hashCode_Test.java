package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentMap;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ThreadedLRUCacheStrategy_hashCode_Test {

    /**
     * Instance under test – a small cache so the background purge task does not interfere.
     */
    private ThreadedLRUCacheStrategy<String, String> cache;

    /**
     * Key whose {@code hashCode()} deliberately throws {@link IllegalStateException}.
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
     * Value whose {@code hashCode()} deliberately throws {@link RuntimeException}.
     */
    private static final class BadValue {

        @Override
        public int hashCode() {
            throw new RuntimeException("BadValue hashCode failure");
        }

        @Override
        public boolean equals(Object o) {
            return this == o;
        }
    }

    /**
     * Key with a fixed {@code hashCode()} value (used for deterministic testing).
     */
    private static final class FixedHashKey {

        private final int fixed;

        FixedHashKey(int fixed) {
            this.fixed = fixed;
        }

        @Override
        public int hashCode() {
            return fixed;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof FixedHashKey && ((FixedHashKey) o).fixed == fixed;
        }
    }

    /**
     * Value with a fixed (possibly negative) {@code hashCode()} value.
     */
    private static final class FixedHashValue {

        private final int fixed;

        FixedHashValue(int fixed) {
            this.fixed = fixed;
        }

        @Override
        public int hashCode() {
            return fixed;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof FixedHashValue && ((FixedHashValue) o).fixed == fixed;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // capacity = 10, cleanupDelay = 100 ms (both valid arguments)
        cache = new ThreadedLRUCacheStrategy<>(10, 100);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is emptied so a subsequent test starts from a clean state.
        if (cache != null) {
            cache.clear();
        }
    }

    @Test
    void hashCode_ofEmptyCache_isOne() {
        int hc = cache.hashCode();
        assertEquals(1, hc, "hashCode of an empty ThreadedLRUCacheStrategy should be 1");
    }

    @Test
    void hashCode_changesWhenEntriesAreAdded() {
        cache.put("k1", "v1");
        int hcAfterOne = cache.hashCode();
        cache.put("k2", "v2");
        int hcAfterTwo = cache.hashCode();
        assertNotEquals(hcAfterOne, hcAfterTwo, "hashCode should change when a new entry is added to the cache");
        assertEquals(hcAfterTwo, cache.hashCode(), "hashCode must be stable while the cache content does not change");
    }

    @Test
    void hashCode_considersNullKeysAndValues() {
        cache.put(null, "value");
        cache.put("key", null);
        cache.put(null, null);
        int hc = cache.hashCode();
        assertTrue(hc != 0, "hashCode should handle null keys/values without resulting in 0");
    }

//     @Test
//     void hashCode_singleNonNullEntry() {
//         cache.put(1, 2);
//         assertEquals(994, cache.hashCode(), "Expected hash 994 for a single entry (1,2)");
//     }

//     @Test
//     void hashCode_singleEntry_NullKey() {
//         cache.put(null, 2);
//         assertEquals(963, cache.hashCode(), "Expected hash 963 for entry (null,2)");
//     }

//     @Test
//     void hashCode_singleEntry_NullValue() {
//         cache.put(1, null);
//         assertEquals(992, cache.hashCode(), "Expected hash 992 for entry (1,null)");
//     }

    @Test
    void hashCode_singleEntry_BothNull() {
        cache.put(null, null);
        assertEquals(961, cache.hashCode(), "Expected hash 961 for entry (null,null)");
    }

//     @Test
//     void hashCode_twoEntries_InsertionOrderMatters() {
//         cache.put(1, 2);
//         cache.put(3, 4);
//         assertEquals(955331, cache.hashCode(), "Hash for entries (1,2) then (3,4) should be 955331");
//     }

//     @Test
//     void hashCode_twoEntries_ReverseOrderDiffers() {
//         cache.put(3, 4);
//         cache.put(1, 2);
//         assertNotEquals(955331, cache.hashCode(), "Reverse insertion order must produce a different hash");
//     }

//     @Test
//     void hashCode_threeMixedNullEntries() {
//         cache.put(null, null);
//         cache.put(5, null);
//         cache.put(null, 7);
//         assertEquals(887652643, cache.hashCode(), "Expected hash 887652643 for mixed null entries");
//     }

//     @Test
//     void hashCode_duplicateKeyOverwrites() {
//         cache.put(1, 2);
//         // overwrite
//         cache.put(1, 3);
//         assertEquals(995, cache.hashCode(), "After overwriting key 1, hash should correspond to single entry (1,3)");
//     }

//     @Test
//     void hashCode_customObjectsWithFixedHashCodes() {
//         cache.put(new FixedHashKey(42), new FixedHashValue(-1));
//         assertEquals(2262, cache.hashCode(), "Custom objects with hashCodes 42 and -1 should yield hash 2262");
//     }

//     @Test
//     void hashCode_tenSequentialEntries_OverflowHandled() {
//         for (int i = 1; i <= 10; i++) {
//             cache.put(i, i);
//         }
//         assertEquals(2046448737, cache.hashCode(), "Hash for entries (i,i) i=1..10 must match expected overflow value");
//     }

//     @Test
//     void hashCode_twoEntries_StableAcrossCalls() {
//         cache.put(2, 3);
//         cache.put(4, 5);
//         int first = cache.hashCode();
//         int second = cache.hashCode();
//         assertEquals(986115, first, "First computation should be 986115");
//         assertEquals(first, second, "Subsequent calls must return the same hash");
//     }

    @Test
    void hashCode_nullInternalCache_throwsNPE() throws Exception {
        Field f = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        f.setAccessible(true);
        f.set(cache, null);
        assertThrows(NullPointerException.class, cache::hashCode, "Calling hashCode when internal cache is null should throw NPE");
    }

//     @Test
//     void hashCode_nodeKeyThrowsException_propagates() {
//         BadKey badKey = new BadKey();
//         cache.put(badKey, "value");
//         assertThrows(IllegalStateException.class, cache::hashCode, "Exception from key.hashCode() must propagate unchanged");
//     }

//     @Test
//     void hashCode_nodeValueThrowsException_propagates() {
//         BadValue badValue = new BadValue();
//         cache.put("key", badValue);
//         assertThrows(RuntimeException.class, cache::hashCode, "Exception from value.hashCode() must propagate unchanged");
//     }

//     @Test
//     void hashCode_nullNodeInCache_throwsNPE(@Mock ConcurrentMap<Object, ThreadedLRUCacheStrategy.Node<Object, Object>> mockMap) {
//         // Simulate a map whose values() collection contains a null element.
//         Collection<Object> coll = new ArrayList<>();
//         coll.add(null);
//         when(mockMap.values()).thenReturn(coll);
//         // Replace the internal cache with the mocked map.
//         try {
//             Field f = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
//             f.setAccessible(true);
//             f.set(cache, mockMap);
//         } catch (Exception e) {
//             fail("Reflection setup failed: " + e);
//         }
//         assertThrows(NullPointerException.class, cache::hashCode, "Iterating over a null node should cause NPE");
//     }
}