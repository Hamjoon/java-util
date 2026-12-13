import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
// import java.util.concurrent.ConcurrentModificationException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CaseInsensitiveMap_hashCode_Test {

//     private CaseInsensitiveMap<String, Integer> map;

    class ConstHash {

        @Override
        public int hashCode() {
            return 42;
        }
    }

//     class ConstHash {

        @Override
        public int hashCode() {
            return 42;
        }
    }

    class OneHash {

        @Override
        public int hashCode() {
            return 1;
        }
    }

    class BadKey {

        @Override
        public int hashCode() {
            throw new RuntimeException("bad key hash");
        }
    }

    class BadValue {

        @Override
        public int hashCode() {
            throw new RuntimeException("bad value hash");
        }
    }

//     class ConstHash {

        @Override
        public int hashCode() {
            return 42;
        }
    }

    /* ---------------------------------------------------------------------- */
    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor which creates an internal LinkedHashMap.
//         map = new CaseInsensitiveMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure each test starts with a clean map.
        if (map != null) {
            map.clear();
        }
    }

    /**
     * Uses reflection to replace the private {@code map} field of a
     * {@link CaseInsensitiveMap} instance with the supplied backing map.
     *
     * @param target
     * 		the CaseInsensitiveMap whose backing map should be replaced
     * @param backing
     * 		the map to inject
     */
//     private static void injectBackingMap(CaseInsensitiveMap<?, ?> target, Map<?, ?> backing) {
//         try {
//             Field f = CaseInsensitiveMap.class.getDeclaredField("map");
//             f.setAccessible(true);
//             f.set(target, backing);
//         } catch (ReflectiveOperationException e) {
//             throw new RuntimeException("Failed to inject backing map via reflection", e);
//         }
//     }

    /**
     * An empty map should have a hash code of 0.
     */
    @Test
    void hashCodeEmptyMap() {
        assertEquals(0, map.hashCode(), "Hash code of an empty map must be 0");
    }

    /**
     * A map with a single non‑null entry should produce the expected hash.
     */
    @Test
    void hashCodeSingleEntry() {
        map.put("Key", 42);
        int expected = "Key".hashCode() ^ Integer.valueOf(42).hashCode();
        assertEquals(expected, map.hashCode(), "Hash code does not match expected value for a single entry");
    }

    /**
     * Entries with null keys and/or null values contribute 0 to the hash sum.
     */
    @Test
    void hashCodeNullKeyAndValue() {
        map.put(null, null);
        map.put("A", null);
        map.put(null, 99);
        // All three entries contribute 0 because either key or value is null.
        assertEquals(0, map.hashCode(), "Hash code should be 0 when all entries contain null keys or values");
    }

    /**
     * Multiple entries should yield a hash code equal to the sum of each key‑hash XOR value‑hash.
     */
    @Test
    void hashCodeMultipleEntries() {
        map.put("One", 1);
        map.put("Two", 2);
        map.put("Three", 3);
        // null value contributes 0 for the value part
        map.put("Four", null);
        // null key contributes 0 for the key part
        map.put(null, 5);
        int expected = 0;
        for (Map.Entry<String, Integer> e : map.entrySet()) {
            Object key = e.getKey();
            Object value = e.getValue();
            int hKey = (key == null) ? 0 : key.hashCode();
            int hValue = (value == null) ? 0 : value.hashCode();
            expected += hKey ^ hValue;
        }
        assertEquals(expected, map.hashCode(), "Hash code does not match the manually calculated sum for multiple entries");
    }

    /**
     * Changing the map after a hash code has been computed should result in a different hash code.
     */
    @Test
    void hashCodeChangesAfterModification() {
        map.put("Alpha", 10);
        int firstHash = map.hashCode();
        // mutate the map
        map.put("Beta", 20);
        int secondHash = map.hashCode();
        assertNotEquals(firstHash, secondHash, "Hash code should change after the map is modified");
    }

    /**
     * Single entry with numeric key/value where expected hash is 30
     * (10 ^ 20 = 30).
     */
//     @Test
//     void hashCodeSingleNumericEntry() {
//         // Directly test with Integer keys to avoid reflection gymnastics.
//         CaseInsensitiveMap<Integer, Integer> intMap = new CaseInsensitiveMap<>();
//         intMap.put(10, 20);
//         // 10 ^ 20 = 30
//         int expected = Integer.valueOf(10).hashCode() ^ Integer.valueOf(20).hashCode();
//         assertEquals(expected, intMap.hashCode(), "Hash code should be 30 for entry 10→20");
//     }

    /**
     * Entry with null key and non‑null value.
     */
//     @Test
//     void hashCodeNullKeyNonNullValue() {
//         CaseInsensitiveMap<Integer, Integer> m = new CaseInsensitiveMap<>();
//         m.put(null, 5);
//         // 0 ^ 5 = 5
//         int expected = 0 ^ Integer.valueOf(5).hashCode();
//         assertEquals(expected, m.hashCode(), "Hash code should be 5 for null key and value 5");
//     }

    /**
     * Entry with non‑null key and null value.
     */
//     @Test
//     void hashCodeNonNullKeyNullValue() {
//         CaseInsensitiveMap<Integer, Integer> m = new CaseInsensitiveMap<>();
//         m.put(7, null);
//         // 7 ^ 0 = 7
//         int expected = Integer.valueOf(7).hashCode() ^ 0;
//         assertEquals(expected, m.hashCode(), "Hash code should be 7 for key 7 and null value");
//     }

    /**
     * Entry with both key and value null.
     */
//     @Test
//     void hashCodeBothNull() {
//         CaseInsensitiveMap<Integer, Integer> m = new CaseInsensitiveMap<>();
//         m.put(null, null);
//         assertEquals(0, m.hashCode(), "Hash code should be 0 when both key and value are null");
//     }

    /**
     * Multiple mixed entries: {1→2, null→5, 3→null}
     * Expected sum = (1^2) + (0^5) + (3^0) = 3 + 5 + 3 = 11.
     */
//     @Test
//     void hashCodeMixedMultipleEntries() {
//         CaseInsensitiveMap<Integer, Integer> m = new CaseInsensitiveMap<>();
//         m.put(1, 2);
//         m.put(null, 5);
//         m.put(3, null);
//         int expected = ((1 ^ 2) + (0 ^ 5)) + (3 ^ 0);
//         assertEquals(expected, m.hashCode(), "Hash code should be 11 for mixed entries");
//     }

    /**
     * Verify that the algorithm yields the same hash code regardless of the concrete
     * backing map implementation.
     */
//     @Test
//     void hashCodeDifferentBackingMaps() {
//         // 30
//         int expected = Integer.valueOf(10).hashCode() ^ Integer.valueOf(20).hashCode();
//         Map<Integer, Integer> hashMap = new HashMap<>();
//         hashMap.put(10, 20);
//         CaseInsensitiveMap<Integer, Integer> ciHash = new CaseInsensitiveMap<>();
//         injectBackingMap(ciHash, hashMap);
//         assertEquals(expected, ciHash.hashCode(), "HashMap backing should produce 30");
//         Map<Integer, Integer> linked = new LinkedHashMap<>();
//         linked.put(10, 20);
//         CaseInsensitiveMap<Integer, Integer> ciLinked = new CaseInsensitiveMap<>();
//         injectBackingMap(ciLinked, linked);
//         assertEquals(expected, ciLinked.hashCode(), "LinkedHashMap backing should produce 30");
//         Map<Integer, Integer> tree = new TreeMap<>();
//         tree.put(10, 20);
//         CaseInsensitiveMap<Integer, Integer> ciTree = new CaseInsensitiveMap<>();
//         injectBackingMap(ciTree, tree);
//         assertEquals(expected, ciTree.hashCode(), "TreeMap backing should produce 30");
//     }

    /**
     * Two distinct String entries whose hash codes produce 32 each,
     * total expected hash = 64.
     */
//     @Test
//     void hashCodeTwoStringEntries() {
//         CaseInsensitiveMap<String, String> m = new CaseInsensitiveMap<>();
//         m.put("A", "a");
//         m.put("B", "b");
//         int expected = ("A".hashCode() ^ "a".hashCode()) + ("B".hashCode() ^ "b".hashCode());
//         assertEquals(64, expected, "Pre‑calculated expected hash should be 64");
//         assertEquals(expected, m.hashCode(), "Actual hash should match the expected 64");
//     }

    /**
     * Key and value reference the same object – XOR yields 0.
     */
//     @Test
//     void hashCodeKeyEqualsValueObject() {
//         Integer same = 42;
//         CaseInsensitiveMap<Integer, Integer> m = new CaseInsensitiveMap<>();
//         m.put(same, same);
//         assertEquals(0, m.hashCode(), "Hash code should be 0 when key and value are the same object");
//     }

    /**
     * Custom objects whose hashCode() always returns 42.
     */
//     @Test
//     void hashCodeCustomObjectsConstantHash() {
//         class ConstHash {
// 
//             @Override
//             public int hashCode() {
//                 return 42;
//             }
//         }
//         ConstHash k1 = new ConstHash();
//         ConstHash v1 = new ConstHash();
//         ConstHash k2 = new ConstHash();
//         ConstHash v2 = new ConstHash();
//         ConstHash k3 = new ConstHash();
//         ConstHash v3 = new ConstHash();
//         CaseInsensitiveMap<ConstHash, ConstHash> m = new CaseInsensitiveMap<>();
//         m.put(k1, v1);
//         m.put(k2, v2);
//         m.put(k3, v3);
//         assertEquals(0, m.hashCode(), "All entries contribute 42^42 = 0, total hash should be 0");
//     }

    /**
     * Case‑insensitive key normalization: second put overwrites the first.
     */
//     @Test
//     void hashCodeCaseInsensitiveNormalization() {
//         CaseInsensitiveMap<String, Integer> ci = new CaseInsensitiveMap<>();
//         ci.put("Key", 1);
//         // should replace the previous entry
//         ci.put("key", 2);
//         int expected = "key".hashCode() ^ Integer.valueOf(2).hashCode();
//         assertEquals(expected, ci.hashCode(), "Hash code should reflect the single entry after case‑insensitive overwrite");
//     }

    /**
     * Negative hashCode handling with Integer.MIN_VALUE.
     */
//     @Test
//     void hashCodeNegativeHashCodeHandling() {
//         CaseInsensitiveMap<Integer, Integer> m = new CaseInsensitiveMap<>();
//         m.put(Integer.MIN_VALUE, 1);
//         // -2147483648 ^ 1 = -2147483647
//         int expected = Integer.MIN_VALUE ^ 1;
//         assertEquals(expected, m.hashCode(), "Hash code should correctly handle negative hash codes");
//     }

    /**
     * Large number of entries (100) each contributing 1, total = 100.
     */
//     @Test
//     void hashCodeLargeNumberOfIdenticalXorContributions() {
//         CaseInsensitiveMap<OneHash, Object> m = new CaseInsensitiveMap<>();
//         for (int i = 0; i < 100; i++) {
//             m.put(new OneHash(), null);
//         }
//         assertEquals(100, m.hashCode(), "100 entries each contributing 1 should result in hash code 100");
//     }

    /**
     * Constructing a CaseInsensitiveMap with a null backing map should throw NPE.
     */
//     @Test
//     void hashCodeNullUnderlyingMap() throws Exception {
//         CaseInsensitiveMap<String, Integer> ci = new CaseInsensitiveMap<>();
//         // Force the private 'map' field to null via reflection.
//         Field f = CaseInsensitiveMap.class.getDeclaredField("map");
//         f.setAccessible(true);
//         f.set(ci, null);
//         assertThrows(NullPointerException.class, ci::hashCode, "Calling hashCode on a map with null backing should throw NPE");
//     }

    /**
     * Entry whose getKey() throws IllegalStateException.
     */
//     @Test
//     void hashCodeEntryGetKeyThrowsException() throws Exception {
//         // Mock Map → Set → Iterator → Entry
//         Map<String, Integer> mockMap = mock(Map.class);
//         Set<Map.Entry<String, Integer>> mockSet = mock(Set.class);
//         Iterator<Map.Entry<String, Integer>> mockIter = mock(Iterator.class);
//         Map.Entry<String, Integer> badEntry = mock(Map.Entry.class);
//         when(badEntry.getKey()).thenThrow(new IllegalStateException("bad key"));
//         when(badEntry.getValue()).thenReturn(1);
//         when(mockIter.hasNext()).thenReturn(true).thenReturn(false);
//         when(mockIter.next()).thenReturn(badEntry);
//         when(mockSet.iterator()).thenReturn(mockIter);
//         when(mockMap.entrySet()).thenReturn(mockSet);
//         CaseInsensitiveMap<String, Integer> ci = new CaseInsensitiveMap<>();
//         injectBackingMap(ci, mockMap);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, ci::hashCode, "Exception from getKey() should propagate");
//         assertEquals("bad key", ex.getMessage());
//     }

    /**
     * Entry whose getValue() throws IllegalArgumentException.
     */
//     @Test
//     void hashCodeEntryGetValueThrowsException() throws Exception {
//         Map<String, Integer> mockMap = mock(Map.class);
//         Set<Map.Entry<String, Integer>> mockSet = mock(Set.class);
//         Iterator<Map.Entry<String, Integer>> mockIter = mock(Iterator.class);
//         Map.Entry<String, Integer> badEntry = mock(Map.Entry.class);
//         when(badEntry.getKey()).thenReturn("key");
//         when(badEntry.getValue()).thenThrow(new IllegalArgumentException("bad value"));
//         when(mockIter.hasNext()).thenReturn(true).thenReturn(false);
//         when(mockIter.next()).thenReturn(badEntry);
//         when(mockSet.iterator()).thenReturn(mockIter);
//         when(mockMap.entrySet()).thenReturn(mockSet);
//         CaseInsensitiveMap<String, Integer> ci = new CaseInsensitiveMap<>();
//         injectBackingMap(ci, mockMap);
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, ci::hashCode, "Exception from getValue() should propagate");
//         assertEquals("bad value", ex.getMessage());
//     }

    /**
     * Key object whose hashCode() throws RuntimeException.
     */
//     @Test
//     void hashCodeKeyHashCodeThrowsException() {
//         BadKey badKey = new BadKey();
//         CaseInsensitiveMap<BadKey, Integer> ci = new CaseInsensitiveMap<>();
//         ci.put(badKey, 1);
//         RuntimeException ex = assertThrows(RuntimeException.class, ci::hashCode, "RuntimeException from key.hashCode() should propagate");
//         assertEquals("bad key hash", ex.getMessage());
//     }

    /**
     * Value object whose hashCode() throws RuntimeException.
     */
//     @Test
//     void hashCodeValueHashCodeThrowsException() {
//         BadValue badValue = new BadValue();
//         CaseInsensitiveMap<Integer, BadValue> ci = new CaseInsensitiveMap<>();
//         ci.put(1, badValue);
//         RuntimeException ex = assertThrows(RuntimeException.class, ci::hashCode, "RuntimeException from value.hashCode() should propagate");
//         assertEquals("bad value hash", ex.getMessage());
//     }

    /**
     * Simulate ConcurrentModificationException by using a non‑concurrent map
     * and modifying it from another thread while hashCode() is executing.
     * The test forces the iterator to throw CME.
     */
//     @Test
//     void hashCodeConcurrentModificationDuringIteration() throws Exception {
//         // Build a real map with a few entries.
//         Map<Integer, Integer> realMap = new HashMap<>();
//         for (int i = 0; i < 5; i++) {
//             realMap.put(i, i);
//         }
//         // Spy on the entrySet to replace its iterator.
//         Set<Map.Entry<Integer, Integer>> spySet = spy(realMap.entrySet());
//         Iterator<Map.Entry<Integer, Integer>> realIter = realMap.entrySet().iterator();
//         // Iterator that throws CME after the first element.
//         Iterator<Map.Entry<Integer, Integer>> throwingIter = new Iterator<>() {
// 
//             private int count = 0;
// 
//             private final Iterator<Map.Entry<Integer, Integer>> delegate = realIter;
// 
//             @Override
//             public boolean hasNext() {
//                 return delegate.hasNext();
//             }
// 
//             @Override
//             public Map.Entry<Integer, Integer> next() {
//                 if ((count++) > 0) {
//                     throw new ConcurrentModificationException("simulated");
//                 }
//                 return delegate.next();
//             }
//         };
//         when(spySet.iterator()).thenReturn(throwingIter);
//         // Create a proxy map that returns the spied entrySet.
//         Map<Integer, Integer> proxyMap = mock(Map.class);
//         when(proxyMap.entrySet()).thenReturn(spySet);
//         CaseInsensitiveMap<Integer, Integer> ci = new CaseInsensitiveMap<>();
//         injectBackingMap(ci, proxyMap);
//         assertThrows(ConcurrentModificationException.class, ci::hashCode, "Concurrent modification should result in CME");
//     }
}