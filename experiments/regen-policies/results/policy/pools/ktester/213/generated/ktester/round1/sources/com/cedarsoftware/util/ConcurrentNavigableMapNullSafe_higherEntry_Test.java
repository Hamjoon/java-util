package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ConcurrentNavigableMap;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_higherEntry_Test {

    /**
     * The map under test – created fresh for each test method.
     */
    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * Simple holder for expected entry data used by parameterised tests.
     */
    private static final class ExpectedEntry<K, V> {

        final K key;

        final V value;

        ExpectedEntry(K key, V value) {
            this.key = key;
            this.value = value;
        }

        @Override
        public String toString() {
            return "ExpectedEntry{key=" + key + ", value=" + value + '}';
        }
    }

    /**
     * Dummy key class used for the “custom comparator that only accepts a specific class”
     * scenario.
     */
    private static final class MyKey {

        final int id;

        MyKey(int id) {
            this.id = id;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor (which creates an internal ConcurrentSkipListMap).
        map = new ConcurrentNavigableMapNullSafe();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to help the GC and to guarantee no cross‑test contamination.
        if (map != null) {
            map.clear();
            map = null;
        }
    }

    /**
     * Data for the “higherEntry Tests” group (normal and empty‑map cases).
     */
    private static Stream<Arguments> normalHigherEntryProvider() {
        return Stream.of(// key == null → first real entry (key 1)
        Arguments.of(null, new ExpectedEntry<>(1, "a")), // key == 1 → higher entry is key 2
        Arguments.of(1, new ExpectedEntry<>(2, "b")), // key == 2 → no higher entry (null)
        Arguments.of(2, null), // key == 5 on empty map → null
        Arguments.of(5, null));
    }

    /**
     * Data for the “higherEntry Edge Cases” group.
     */
    private static Stream<Arguments> edgeHigherEntryProvider() {
        return Stream.of(// key less than smallest key
        Arguments.of(0, new ExpectedEntry<>(1, "a")), // negative keys scenario
        Arguments.of(-10, new ExpectedEntry<>(-5, "neg5")));
    }

    /**
     * Data for the “higherEntry with Custom Comparator” group.
     */
    private static Stream<Arguments> customComparatorProvider() {
        return Stream.of(Arguments.of(2, new ExpectedEntry<>(3, "c")));
    }

    /**
     * Data for the “higherEntry with Null Value” group.
     */
    private static Stream<Arguments> nullValueProvider() {
        return Stream.of(Arguments.of(0, new ExpectedEntry<>(1, null)), Arguments.of(1, new ExpectedEntry<>(2, "b")));
    }

    /**
     * Reflectively sets the {@code internalMap} field of {@link AbstractConcurrentNullSafeMap}
     * (the superclass of {@link ConcurrentNavigableMapNullSafe}) to the supplied object.
     *
     * @param target the map instance whose internal map is to be replaced
     * @param newMap the new map (may be {@code null})
     */
    private static void setInternalMap(ConcurrentNavigableMapNullSafe<?, ?> target, Object newMap) throws Exception {
        Field f = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        f.setAccessible(true);
        f.set(target, newMap);
    }

    @Test
    void higherEntry_normalKeys() {
        // GIVEN a map with three ordered keys
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // WHEN we ask for the entry higher than "a"
        Map.Entry<String, Integer> entryAB = map.higherEntry("a");
        // THEN the entry should be ("b", 2)
        assertNotNull(entryAB, "higherEntry(\"a\") must not be null");
        assertEquals("b", entryAB.getKey());
        assertEquals(2, entryAB.getValue());
        // WHEN we ask for the entry higher than "b"
        Map.Entry<String, Integer> entryBC = map.higherEntry("b");
        // THEN the entry should be ("c", 3)
        assertNotNull(entryBC);
        assertEquals("c", entryBC.getKey());
        assertEquals(3, entryBC.getValue());
        // WHEN we ask for the entry higher than the greatest key "c"
        Map.Entry<String, Integer> entryAfterC = map.higherEntry("c");
        // THEN there is no higher entry
        assertNull(entryAfterC, "higherEntry(\"c\") should be null because \"c\" is the greatest key");
    }

    @Test
    void higherEntry_nullKeyIsLast() {
        // GIVEN a map that contains a regular key and a null key
        map.put("x", 10);
        // null is treated as the greatest key
        map.put(null, 99);
        // WHEN we request the entry higher than the regular key "x"
        Map.Entry<String, Integer> entry = map.higherEntry("x");
        // THEN the entry should be the null‑key entry
        assertNotNull(entry, "higherEntry(\"x\") must return the null‑key entry");
        assertNull(entry.getKey(), "The key of the returned entry must be null");
        assertEquals(99, entry.getValue());
        // WHEN we request the entry higher than null (null is already the greatest)
        Map.Entry<String, Integer> afterNull = map.higherEntry(null);
        // THEN there is no higher entry
        assertNull(afterNull, "higherEntry(null) should be null because null is considered the last key");
    }

    @Test
    void higherEntry_emptyMap() {
        // GIVEN an empty map
        assertTrue(map.isEmpty());
        // WHEN we ask for any higher entry
        Map.Entry<String, Integer> result = map.higherEntry("anyKey");
        // THEN the result is null
        assertNull(result);
    }

    @Test
    void higherEntry_keyNotPresentButWithinRange() {
        // GIVEN a map with keys "a" and "c"
        map.put("a", 1);
        map.put("c", 3);
        // WHEN we ask for the entry higher than a missing key "b"
        Map.Entry<String, Integer> entry = map.higherEntry("b");
        // THEN the entry should be the one with key "c"
        assertNotNull(entry);
        assertEquals("c", entry.getKey());
        assertEquals(3, entry.getValue());
    }

//     @ParameterizedTest(name = "[{index}] higherEntry({0}) → {1}")
//     @MethodSource("normalHigherEntryProvider")
//     void higherEntry_normalCases(Integer key, ExpectedEntry<Integer, String> expected) throws Exception {
//         // Arrange – populate map according to the test description
//         if (expected != null || key != null) {
//             // map contains (1→"a", 2→"b") unless we are testing the empty‑map case (key 5)
//             map.put(1, "a");
//             map.put(2, "b");
//         }
//         // Act
//         Map.Entry<Integer, String> result = map.higherEntry(key);
//         // Assert
//         if (expected == null) {
//             assertNull(result, () -> "higherEntry(" + key + ") should be null");
//         } else {
//             assertNotNull(result);
//             assertEquals(expected.key, result.getKey());
//             assertEquals(expected.value, result.getValue());
//         }
//     }

//     @ParameterizedTest(name = "[{index}] higherEntry({0}) → {1}")
//     @MethodSource("edgeHigherEntryProvider")
//     void higherEntry_edgeCases(Integer key, ExpectedEntry<Integer, String> expected) {
//         // Arrange – map specific to this group
//         map.clear();
//         map.put(1, "a");
//         map.put(2, "b");
//         map.put(-5, "neg5");
//         map.put(0, "zero");
//         // Act
//         Map.Entry<Integer, String> result = map.higherEntry(key);
//         // Assert
//         assertNotNull(result);
//         assertEquals(expected.key, result.getKey());
//         assertEquals(expected.value, result.getValue());
//     }

//     @ParameterizedTest(name = "customComparator higherEntry({0}) → {1}")
//     @MethodSource("customComparatorProvider")
//     void higherEntry_customComparator(Integer key, ExpectedEntry<Integer, String> expected) throws Exception {
//         // Build a map that uses a reverse‑order comparator.
//         // We cannot use a public constructor (not shown), so we replace the internal map via reflection.
//         ConcurrentSkipListMap<Integer, String> reverseMap = new ConcurrentSkipListMap<>(Comparator.reverseOrder());
//         reverseMap.put(1, "a");
//         reverseMap.put(2, "b");
//         reverseMap.put(3, "c");
//         setInternalMap(map, reverseMap);
//         // Act
//         Map.Entry<Integer, String> result = map.higherEntry(key);
//         // Assert – in reverse order “higher” means a larger key according to the comparator
//         assertNotNull(result);
//         assertEquals(expected.key, result.getKey());
//         assertEquals(expected.value, result.getValue());
//     }

//     @ParameterizedTest(name = "nullValue higherEntry({0}) → {1}")
//     @MethodSource("nullValueProvider")
//     void higherEntry_nullValue(Integer key, ExpectedEntry<Integer, String> expected) {
//         map.clear();
//         map.put(1, null);
//         map.put(2, "b");
//         Map.Entry<Integer, String> result = map.higherEntry(key);
//         assertNotNull(result);
//         assertEquals(expected.key, result.getKey());
//         assertEquals(expected.value, result.getValue());
//     }

//     @Test
//     void higherEntry_internalMapIsNull_throwsNPE() throws Exception {
//         // Force internalMap to null via reflection
//         setInternalMap(map, null);
//         // Act & Assert
//         assertThrows(NullPointerException.class, () -> map.higherEntry(1));
//     }

//     @Test
//     void higherEntry_internalMapWrongType_throwsClassCastException() throws Exception {
//         // Replace internalMap with a plain HashMap (not a ConcurrentSkipListMap)
//         setInternalMap(map, new HashMap<>());
//         // Act & Assert
//         assertThrows(ClassCastException.class, () -> map.higherEntry(1));
//     }

//     @Test
//     void higherEntry_wrongKeyType_throwsClassCastException() {
//         // Map expects Integer keys (natural ordering)
//         map.put(1, "one");
//         map.put(2, "two");
//         // Supplying a String should cause ConcurrentSkipListMap to attempt an illegal comparison
//         assertThrows(ClassCastException.class, () -> map.higherEntry("stringKey"));
//     }

//     @Test
//     void higherEntry_customComparatorRejectsKey_throwsClassCastException() throws Exception {
//         // Comparator that only accepts MyKey instances
//         Comparator<Object> myKeyComparator = (o1, o2) -> {
//             if (!(o1 instanceof MyKey) || !(o2 instanceof MyKey)) {
//                 throw new ClassCastException("Only MyKey instances are supported");
//             }
//             return ((MyKey) o1).id - ((MyKey) o2).id;
//         };
//         ConcurrentSkipListMap<Object, String> customMap = new ConcurrentSkipListMap<>(myKeyComparator);
//         customMap.put(new MyKey(1), "one");
//         customMap.put(new MyKey(2), "two");
//         setInternalMap(map, customMap);
//         // Supplying an Integer key should trigger the comparator's ClassCastException
//         assertThrows(ClassCastException.class, () -> map.higherEntry(1));
//     }

//     @Test
//     void higherEntry_customComparatorThrowsRuntimeException_propagates() throws Exception {
//         // Comparator that deliberately throws a RuntimeException
//         Comparator<Integer> explodingComparator = (a, b) -> {
//             throw new RuntimeException("boom!");
//         };
//         ConcurrentSkipListMap<Integer, String> explodingMap = new ConcurrentSkipListMap<>(explodingComparator);
//         explodingMap.put(1, "a");
//         explodingMap.put(2, "b");
//         setInternalMap(map, explodingMap);
//         // The RuntimeException should bubble up unchanged
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> map.higherEntry(1));
//         assertEquals("boom!", ex.getMessage());
//     }
}