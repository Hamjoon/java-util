import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_hashCode_Test {

//     private TestMap<String, String> map;

    class ZeroHashKey {

        @Override
        public int hashCode() {
            return 0;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof ZeroHashKey;
        }
    }

//     class ZeroHashKey {

        @Override
        public int hashCode() {
            return 0;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof ZeroHashKey;
        }
    }

    /**
     * Simple concrete implementation used for the regular test cases.
     */
//     private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        TestMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }
    }

    /**
     * Subclass that forces {@link #entrySet()} to return {@code null}.
     */
//     private static class NullEntrySetMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        NullEntrySetMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }

//         @Override
//         public Set<Map.Entry<K, V>> entrySet() {
//             // deliberate NPE source
//             return null;
//         }
    }

    /**
     * Subclass that returns a set containing a {@code null} entry.
     */
//     private static class NullEntryInSetMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        NullEntryInSetMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }

//         @Override
//         public Set<Map.Entry<K, V>> entrySet() {
//             // set with a null element
//             return Collections.singleton(null);
//         }
    }

    /**
     * Custom entry that throws from {@code getKey()}.
     */
    private static class BadKeyEntry<K, V> implements Map.Entry<K, V> {

        @Override
        public K getKey() {
            throw new RuntimeException("bad key");
        }

        @Override
        public V getValue() {
            return null;
        }

        @Override
        public V setValue(V value) {
            return null;
        }
    }

    /**
     * Subclass that returns a set containing the BadKeyEntry.
     */
//     private static class BadKeyEntryMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        BadKeyEntryMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }

//         @Override
//         public Set<Map.Entry<K, V>> entrySet() {
//             return Collections.singleton(new BadKeyEntry<>());
//         }
    }

    /**
     * Custom entry that throws from {@code getValue()}.
     */
    private static class BadValueEntry<K, V> implements Map.Entry<K, V> {

        @Override
        public K getKey() {
            return null;
        }

        @Override
        public V getValue() {
            throw new RuntimeException("bad value");
        }

        @Override
        public V setValue(V value) {
            return null;
        }
    }

//     private static class BadValueEntryMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        BadValueEntryMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }

//         @Override
//         public Set<Map.Entry<K, V>> entrySet() {
//             return Collections.singleton(new BadValueEntry<>());
//         }
    }

    /**
     * Key object whose {@code hashCode()} throws.
     */
    private static class BadHashKey {

        @Override
        public int hashCode() {
            throw new RuntimeException("key hash fail");
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof BadHashKey;
        }
    }

    /**
     * Value object whose {@code hashCode()} throws.
     */
    private static class BadHashValue {

        @Override
        public int hashCode() {
            throw new RuntimeException("value hash fail");
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof BadHashValue;
        }
    }

    /**
     * Subclass that returns a mocked Set whose iterator throws {@code ConcurrentModificationException}.
     */
//     private static class ConcurrentModificationMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        private final Set<Map.Entry<K, V>> mockedSet;

        ConcurrentModificationMap(ConcurrentMap<Object, Object> internalMap, Set<Map.Entry<K, V>> mockedSet) {
            super(internalMap);
            this.mockedSet = mockedSet;
        }

//         @Override
//         public Set<Map.Entry<K, V>> entrySet() {
//             return mockedSet;
//         }
    }

//     class ZeroHashKey {

        @Override
        public int hashCode() {
            return 0;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof ZeroHashKey;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a fresh internal ConcurrentHashMap for each test to avoid cross‑test contamination.
        ConcurrentMap<Object, Object> internal = new ConcurrentHashMap<>();
        map = new TestMap<>(internal);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to be safe, though a new instance is created for each test.
        map.clear();
    }

    @Test
    void hashCode_EmptyMap_ReturnsZero() {
        assertEquals(0, map.hashCode(), "hashCode of an empty map should be 0");
    }

    @Test
    void hashCode_SingleEntry_NonNullKeyAndValue() {
        // hash 97
        String key = "a";
        // hash 98
        String value = "b";
        map.put(key, value);
        // 97 ^ 98 = 3
        int expected = key.hashCode() ^ value.hashCode();
        assertEquals(expected, map.hashCode(), "hashCode should equal keyHash ^ valueHash for a single entry");
    }

    @Test
    void hashCode_SingleEntry_NullKey_NonNullValue() {
        String value = "value";
        map.put(null, value);
        // key hash is 0 for null
        int expected = 0 ^ value.hashCode();
        assertEquals(expected, map.hashCode(), "hashCode should treat null key as 0");
    }

    @Test
    void hashCode_SingleEntry_NonNullKey_NullValue() {
        String key = "key";
        map.put(key, null);
        // value hash is 0 for null
        int expected = key.hashCode() ^ 0;
        assertEquals(expected, map.hashCode(), "hashCode should treat null value as 0");
    }

    @Test
    void hashCode_SingleEntry_BothNull() {
        map.put(null, null);
        assertEquals(0, map.hashCode(), "hashCode should be 0 when both key and value are null");
    }

    @Test
    void hashCode_MultipleEntries_SumOfIndividualHashes() {
        // Entry 1: "a" -> "1"
        map.put("a", "1");
        // Entry 2: null -> "b"
        map.put(null, "b");
        // Entry 3: "c" -> null
        map.put("c", null);
        // Entry 4: null -> null (contributes 0)
        map.put(null, null);
        int expected = 0;
        // entry 1
        expected += "a".hashCode() ^ "1".hashCode();
        // entry 2
        expected += 0 ^ "b".hashCode();
        // entry 3
        expected += "c".hashCode() ^ 0;
        // entry 4 adds 0, no effect
        assertEquals(expected, map.hashCode(), "hashCode should be the sum of (keyHash ^ valueHash) for all entries");
    }

    @Test
    void hashCode_ThreeEntries_SameXorResult_OverflowBehaviour() {
        // Create three entries that each produce Integer.MAX_VALUE (0x7fffffff) as XOR.
        // Use custom key objects with hashCode() == 0 and value = Integer.MAX_VALUE.
        class ZeroHashKey {

            @Override
            public int hashCode() {
                return 0;
            }

            @Override
            public boolean equals(Object o) {
                return o instanceof ZeroHashKey;
            }
        }
        ZeroHashKey k1 = new ZeroHashKey();
        ZeroHashKey k2 = new ZeroHashKey();
        ZeroHashKey k3 = new ZeroHashKey();
        map.put(k1, Integer.MAX_VALUE);
        map.put(k2, Integer.MAX_VALUE);
        map.put(k3, Integer.MAX_VALUE);
        // Each contribution = 0 ^ Integer.MAX_VALUE = Integer.MAX_VALUE.
        // Sum = 3 * Integer.MAX_VALUE = 0x7fffffff * 3 = 0x17fffffffd,
        // which overflows to 0x7ffffffd = 2147483645.
        int expected = 2147483645;
        assertEquals(expected, map.hashCode(), "Overflow should wrap according to 32‑bit signed int arithmetic");
    }

    @Test
    void hashCode_SingleEntry_KeyMinusTwo_ValueThree() {
        // hash -2
        Integer key = -2;
        // hash 3
        Integer value = 3;
        map.put(key, value);
        // -2 ^ 3 = -3
        assertEquals(-3, map.hashCode(), "XOR of -2 and 3 should be -3");
    }

    @Test
    void hashCode_SingleEntry_KeyMaxValue_ValueMinusOne() {
        // 2147483647
        Integer key = Integer.MAX_VALUE;
        // -1 (0xffffffff)
        Integer value = -1;
        map.put(key, value);
        // 0x7fffffff ^ 0xffffffff = 0x80000000 = Integer.MIN_VALUE
        assertEquals(Integer.MIN_VALUE, map.hashCode(), "XOR of MAX_VALUE and -1 should be Integer.MIN_VALUE");
    }

//     @Test
//     void hashCode_entrySetReturnsNull_throwsNullPointerException() {
//         NullEntrySetMap<String, String> faulty = new NullEntrySetMap<>(new ConcurrentHashMap<>());
//         assertThrows(NullPointerException.class, faulty::hashCode, "hashCode should throw NPE when entrySet() returns null");
//     }

//     @Test
//     void hashCode_entrySetContainsNullEntry_throwsNullPointerException() {
//         NullEntryInSetMap<String, String> faulty = new NullEntryInSetMap<>(new ConcurrentHashMap<>());
//         assertThrows(NullPointerException.class, faulty::hashCode, "hashCode should throw NPE when an entry in the set is null");
//     }

//     @Test
//     void hashCode_entryGetKeyThrows_throwsRuntimeException() {
//         BadKeyEntryMap<String, String> faulty = new BadKeyEntryMap<>(new ConcurrentHashMap<>());
//         RuntimeException ex = assertThrows(RuntimeException.class, faulty::hashCode);
//         assertEquals("bad key", ex.getMessage());
//     }

//     @Test
//     void hashCode_entryGetValueThrows_throwsRuntimeException() {
//         BadValueEntryMap<String, String> faulty = new BadValueEntryMap<>(new ConcurrentHashMap<>());
//         RuntimeException ex = assertThrows(RuntimeException.class, faulty::hashCode);
//         assertEquals("bad value", ex.getMessage());
//     }

    @Test
    void hashCode_keyHashCodeThrows_throwsRuntimeException() {
        BadHashKey badKey = new BadHashKey();
        map.put(badKey, "value");
        RuntimeException ex = assertThrows(RuntimeException.class, map::hashCode);
        assertEquals("key hash fail", ex.getMessage());
    }

    @Test
    void hashCode_valueHashCodeThrows_throwsRuntimeException() {
        BadHashValue badValue = new BadHashValue();
        map.put("key", badValue);
        RuntimeException ex = assertThrows(RuntimeException.class, map::hashCode);
        assertEquals("value hash fail", ex.getMessage());
    }

//     @Test
//     void hashCode_concurrentModificationDuringIteration_throwsConcurrentModificationException() {
//         // Mock Set and Iterator
//         @SuppressWarnings("unchecked")
//         Set<Map.Entry<String, String>> mockSet = mock(Set.class);
//         Iterator<Map.Entry<String, String>> mockIter = mock(Iterator.class);
//         when(mockSet.iterator()).thenReturn(mockIter);
//         // First call to hasNext returns true, then iterator.next() throws CME.
//         when(mockIter.hasNext()).thenReturn(true);
//         when(mockIter.next()).thenThrow(new ConcurrentModificationException("modification detected"));
//         ConcurrentModificationMap<String, String> faulty = new ConcurrentModificationMap<>(new ConcurrentHashMap<>(), mockSet);
//         assertThrows(ConcurrentModificationException.class, faulty::hashCode, "hashCode should propagate ConcurrentModificationException from the iterator");
//     }
}