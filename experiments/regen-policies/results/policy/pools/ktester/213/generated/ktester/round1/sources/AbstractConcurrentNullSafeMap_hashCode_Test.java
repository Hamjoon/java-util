package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Stream;

// Mockito not strictly required but kept from template
@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_hashCode_Test {

    private TestMap<String, String> map;

    /**
     * Simple concrete implementation used only for testing the abstract class.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        TestMap() {
            super(new ConcurrentHashMap<>());
        }

        // expose the protected internal map only for debugging (not used in tests)
        ConcurrentMap<Object, Object> getInternalMap() {
            return internalMap;
        }
    }

    /**
     * Subclass that returns {@code null} from {@code entrySet()} – used to test NPE.
     */
    private static class NullEntrySetMap<K, V> extends TestMap<K, V> {

        @Override
        public Set<Entry<K, V>> entrySet() {
            return null;
        }
    }

    /**
     * Subclass that returns a set containing a single {@code null} entry – used to test NPE.
     */
    private static class NullElementEntrySetMap<K, V> extends TestMap<K, V> {

        @Override
        public Set<Entry<K, V>> entrySet() {
            return Collections.singleton(null);
        }
    }

    /**
     * Subclass that provides an iterator which throws {@code ConcurrentModificationException}.
     */
    private static class CmeEntrySetMap<K, V> extends TestMap<K, V> {

        @Override
        public Set<Entry<K, V>> entrySet() {
            return new AbstractSet<>() {

                @Override
                public Iterator<Entry<K, V>> iterator() {
                    return new Iterator<>() {

                        @Override
                        public boolean hasNext() {
                            return true;
                        }

                        @Override
                        public Entry<K, V> next() {
                            throw new ConcurrentModificationException("simulated CME");
                        }

                        @Override
                        public void remove() {
                        }
                    };
                }

                @Override
                public int size() {
                    return 1;
                }
            };
        }
    }

    /**
     * Object whose {@code hashCode()} deliberately throws a {@code RuntimeException}.
     */
    private static class BadHash {

        private final String name;

        BadHash(String name) {
            this.name = name;
        }

        @Override
        public int hashCode() {
            throw new RuntimeException(name + " hashCode exception");
        }

        @Override
        public boolean equals(Object o) {
            return this == o;
        }
    }

    /**
     * Object with a custom (negative) hash code.
     */
    private static class NegativeHash {

        private final int value;

        NegativeHash(int value) {
            this.value = value;
        }

        @Override
        public int hashCode() {
            return -value;
        }

        @Override
        public boolean equals(Object o) {
            return this == o;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new TestMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to avoid cross‑test contamination
        map.clear();
    }

    @Test
    void hashCode_EmptyMap_ReturnsZero() {
        assertEquals(0, map.hashCode(), "An empty map should produce a hash code of 0 because the loop does not iterate.");
    }

    @Test
    void hashCode_SingleNonNullEntry_ComputedCorrectly() {
        String key = "key";
        String value = "value";
        map.put(key, value);
        int expected = key.hashCode() ^ value.hashCode();
        assertEquals(expected, map.hashCode(), "Hash code should equal keyHash ^ valueHash for a single entry");
    }

    @Test
    void hashCode_NullKey_NonNullValue() {
        String value = "value";
        map.put(null, value);
        // key hash is 0 for null
        int expected = 0 ^ value.hashCode();
        assertEquals(expected, map.hashCode(), "Null key contributes 0 to hash code");
    }

    @Test
    void hashCode_NonNullKey_NullValue() {
        String key = "key";
        map.put(key, null);
        // value hash is 0 for null
        int expected = key.hashCode() ^ 0;
        assertEquals(expected, map.hashCode(), "Null value contributes 0 to hash code");
    }

    @Test
    void hashCode_NullKeyAndNullValue() {
        map.put(null, null);
        assertEquals(0, map.hashCode(), "Both key and value null should contribute 0 to hash code");
    }

    @Test
    void hashCode_MultipleEntries_SummedCorrectly() {
        // entry 1
        // hash = "a".hashCode() ^ "1".hashCode()
        map.put("a", "1");
        // entry 2
        // hash = 0 ^ "nullKey".hashCode()
        map.put(null, "nullKey");
        // entry 3
        // hash = "nullValue".hashCode() ^ 0
        map.put("nullValue", null);
        // entry 4
        // hash = 0
        map.put(null, null);
        int expected = ("a".hashCode() ^ "1".hashCode()) + (0 ^ "nullKey".hashCode()) + ("nullValue".hashCode() ^ 0) + 0;
        assertEquals(expected, map.hashCode(), "Hash code should be the sum of (keyHash ^ valueHash) for all entries");
    }

    @Test
    void hashCode_SingleEntry_NonNullKeyAndValue() {
        // "a".hashCode() = 97, "b".hashCode() = 98, XOR = 3
        map.put("a", "b");
        assertEquals(3, map.hashCode(), "Single entry (\"a\"->\"b\") should yield 97 ^ 98 = 3.");
    }

    @Test
    void hashCode_Entry_NullKey_NonNullValue() {
        // "v".hashCode() = 118
        map.put(null, "v");
        assertEquals(118, map.hashCode(), "Null key contributes 0, so hash should be 0 ^ 118 = 118.");
    }

    @Test
    void hashCode_Entry_NonNullKey_NullValue() {
        // "k".hashCode() = 107
        map.put("k", null);
        assertEquals(107, map.hashCode(), "Null value contributes 0, so hash should be 107 ^ 0 = 107.");
    }

    @Test
    void hashCode_Entry_BothNull() {
        map.put(null, null);
        assertEquals(0, map.hashCode(), "Both key and value null should contribute 0 to the hash code.");
    }

    @Test
    void hashCode_MultipleEntries_AllBranches() {
        // 97 ^ 98 = 3
        map.put("a", "b");
        // 0 ^ 99 = 99
        map.put(null, "c");
        // 100 ^ 0 = 100
        map.put("d", null);
        assertEquals(202, map.hashCode(), "Sum of XORs (3 + 99 + 100) should be 202.");
    }

    @Test
    void hashCode_CollidingHashCodes_DifferentObjects() {
        // "Aa".hashCode() == "BB".hashCode() == 2112
        map.put("Aa", "BB");
        assertEquals(0, map.hashCode(), "Identical hash codes XOR to 0, so overall hash should be 0.");
    }

    @Test
    void hashCode_KeyAndValueSameObject() {
        Integer i = 42;
        // Autoboxing makes both key and value the same Integer instance
        // using strings to store same textual value
        map.put(i.toString(), i.toString());
        // To really test same object, we need a map of Integer->Integer
        TestMap<Integer, Integer> intMap = new TestMap<>();
        intMap.put(i, i);
        assertEquals(0, intMap.hashCode(), "When key and value are the same object, keyHash ^ valueHash == 0.");
    }

    @Test
    void hashCode_CustomObjectWithNegativeHash() {
        // hashCode() = -12345
        NegativeHash key = new NegativeHash(12345);
        // store as string to avoid type mismatch
        map.put(key.toString(), null);
        // Use a map that can hold NegativeHash as key
        TestMap<NegativeHash, String> customMap = new TestMap<>();
        customMap.put(key, null);
        assertEquals(-12345, customMap.hashCode(), "Negative hash code should be propagated unchanged.");
    }

    @Test
    void hashCode_MultipleEntries_VariedXorResults() {
        // 97 ^ 98 = 3
        map.put("a", "b");
        // 99 ^ 100 = 7
        map.put("c", "d");
        assertEquals(10, map.hashCode(), "Sum of 3 and 7 should be 10.");
    }

    @Test
    void hashCode_LargerMap_MixedNullAndNonNull() {
        // 1. ("a","b") 97 ^ 98 = 3
        map.put("a", "b");
        // 2. ("c","d") 99 ^ 100 = 7
        map.put("c", "d");
        // 3. ("e","f") 101 ^ 102 = 3
        map.put("e", "f");
        // 4. ("g","h") 103 ^ 104 = 15
        map.put("g", "h");
        // 5. ("i","j") 105 ^ 106 = 3
        map.put("i", "j");
        // 6. (null,"k") 0 ^ 107 = 107
        map.put(null, "k");
        // 7. ("l",null) 108 ^ 0 = 108
        map.put("l", null);
        assertEquals(246, map.hashCode(), "Sum of all XORs should be 246.");
    }

    @Test
    void hashCode_EntrySetReturnsNull_ThrowsNPE() {
        NullEntrySetMap<String, String> badMap = new NullEntrySetMap<>();
        assertThrows(NullPointerException.class, badMap::hashCode, "If entrySet() returns null, a NullPointerException should be thrown.");
    }

    @Test
    void hashCode_EntrySetContainsNullEntry_ThrowsNPE() {
        NullElementEntrySetMap<String, String> badMap = new NullElementEntrySetMap<>();
        assertThrows(NullPointerException.class, badMap::hashCode, "Iterating over a null entry should cause a NullPointerException.");
    }

    @Test
    void hashCode_KeyHashCodeThrowsException_PropagatesRuntimeException() {
        BadHash badKey = new BadHash("badKey");
        // store as string to avoid type mismatch
        map.put(badKey.toString(), "value");
        // Use a map that can hold BadHash as key
        TestMap<BadHash, String> customMap = new TestMap<>();
        customMap.put(badKey, "value");
        assertThrows(RuntimeException.class, customMap::hashCode, "Exception from key.hashCode() should propagate.");
    }

    @Test
    void hashCode_ValueHashCodeThrowsException_PropagatesRuntimeException() {
        BadHash badValue = new BadHash("badValue");
        // Use a map that can hold BadHash as value
        TestMap<String, BadHash> customMap = new TestMap<>();
        customMap.put("key", badValue);
        assertThrows(RuntimeException.class, customMap::hashCode, "Exception from value.hashCode() should propagate.");
    }

    @Test
    void hashCode_ConcurrentModificationDuringIteration_ThrowsCME() {
        CmeEntrySetMap<String, String> cmeMap = new CmeEntrySetMap<>();
        // The map is empty, but the iterator will throw CME immediately.
        assertThrows(ConcurrentModificationException.class, cmeMap::hashCode, "Concurrent modification during iteration should result in CME.");
    }
}
