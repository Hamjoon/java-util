package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.*;

@ExtendWith(MockitoExtension.class)
class CompactMap_entrySet_Test {

    private CompactMap<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        map = new CompactMap<String, Integer>() {

            @Override
            protected int compactSize() {
                return 3;
            }

            @Override
            protected Map<String, Integer> getNewMap() {
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        map = null;
    }

    private static Stream<Arguments> removeBugProvider() {
        return Stream.of(Arguments.of("Existing entry – remove succeeds", Map.of("k1", 1, "k2", 2), new AbstractMap.SimpleEntry<>("k1", 1), true, true), Arguments.of("Non‑existent entry – returns false", Map.of("a", 1, "b", 2), new AbstractMap.SimpleEntry<>("c", 3), false, false));
    }

    private static Stream<Arguments> removeAllProvider() {
        return Stream.of(Arguments.of("Remove a mix of present and absent entries", Map.of("k1", 1, "k2", 2, "k3", 3), List.of(new AbstractMap.SimpleEntry<>("k1", 1), new AbstractMap.SimpleEntry<>("k3", 3), new AbstractMap.SimpleEntry<>("kX", 99))), Arguments.of("Remove when collection is empty", Map.of("a", 10, "b", 20), Collections.emptyList()));
    }

    private static Stream<Arguments> retainAllProvider() {
        return Stream.of(Arguments.of("Subset of entries – change expected", Map.of("one", 1, "two", 2, "three", 3), List.of(new AbstractMap.SimpleEntry<>("one", 1), new AbstractMap.SimpleEntry<>("three", 3))), Arguments.of("Exact match – no change", Map.of("alpha", 10, "beta", 20), List.of(new AbstractMap.SimpleEntry<>("alpha", 10), new AbstractMap.SimpleEntry<>("beta", 20))), Arguments.of("Mismatching value – entry removed", Map.of("k", 1, "m", 2), List.of(new AbstractMap.SimpleEntry<>("k", 99), new AbstractMap.SimpleEntry<>("m", 2))), Arguments.of("Collection without entries – no change", Map.of("a", 10, "b", 20), List.of("string", 123)), Arguments.of("Null element ignored – no change", Map.of("x", 10, "y", 20), List.of(null, new AbstractMap.SimpleEntry<>("x", 10))));
    }

    private static Stream<Arguments> iteratorEdgeProvider() {
        return Stream.of(Arguments.of("NoSuchElementException after exhausting iterator", Map.of("one", 1), List.of("next"), NoSuchElementException.class), Arguments.of("IllegalStateException when remove() called before next()", Map.of("a", 1, "b", 2), Collections.emptyList(), IllegalStateException.class), Arguments.of("Remove after next() – size should be 1, remaining key 'k2'", Map.of("k1", 1, "k2", 2), List.of("next", "remove"), Map.of("k2", 2)));
    }

    private static Stream<Arguments> containsEdgeProvider() {
        Map<String, Integer> mapWithNull = new HashMap<>();
        mapWithNull.put("nullKey", null);
        return Stream.of(Arguments.of("Null key – map does not treat null as present", mapWithNull, new AbstractMap.SimpleEntry<>(null, null), false), Arguments.of("Existing key with null value – should return true", mapWithNull, new AbstractMap.SimpleEntry<>("nullKey", null), true), Arguments.of("Key present but value differs – false", Map.of("k", 1), new AbstractMap.SimpleEntry<>("k", 2), false));
    }

    private static Stream<Arguments> removeEdgeProvider() {
        return Stream.of(Arguments.of("Remove non‑existent entry – returns false, map unchanged", Map.of("a", 1, "b", 2), new AbstractMap.SimpleEntry<>("c", 3), false, Map.of("a", 1, "b", 2)), Arguments.of("Remove null entry – returns false, map unchanged", Map.of("x", 1), null, false, Map.of("x", 1)));
    }

    private static Stream<Arguments> sizeAndIteratorProvider() {
        return Stream.of(Arguments.of("Empty map – size 0", Collections.emptyMap(), 0, Collections.emptyList()), Arguments.of("Map with four entries – size 4", Map.of("a", 1, "b", 2, "c", 3, "d", 4), 4, List.of(new AbstractMap.SimpleEntry<>("a", 1), new AbstractMap.SimpleEntry<>("b", 2), new AbstractMap.SimpleEntry<>("c", 3), new AbstractMap.SimpleEntry<>("d", 4))), Arguments.of("After put – size changes from 1 to 2", Map.of("x", 1), 2, List.of(new AbstractMap.SimpleEntry<>("x", 1), new AbstractMap.SimpleEntry<>("new", 2))));
    }

    private static Stream<Arguments> containsProvider() {
        Map<String, Integer> mapWithNull = new HashMap<>();
        mapWithNull.put("key1", null);
        mapWithNull.put("key2", 2);
        return Stream.of(Arguments.of("Map contains entry (non‑null value)", Map.of("apple", 10, "banana", 20), new AbstractMap.SimpleEntry<>("apple", 10), true), Arguments.of("Entry with null value matches map null", mapWithNull, new AbstractMap.SimpleEntry<>("key1", null), true), Arguments.of("Key exists with null but entry value non‑null – false", Map.of("x", null), new AbstractMap.SimpleEntry<>("x", 5), false), Arguments.of("Parameter not a Map.Entry – false", Map.of("alpha", 1), null, false), Arguments.of("Key not present – false", Map.of("present", 5), new AbstractMap.SimpleEntry<>("missing", 99), false));
    }

    @Test
    void testEntrySetSizeAndContains() {
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();
        assertEquals(3, entrySet.size(), "entrySet size must reflect map size");
        Map.Entry<String, Integer> present = new AbstractMap.SimpleEntry<>("b", 2);
        assertTrue(entrySet.contains(present), "entrySet should contain existing entry");
        Map.Entry<String, Integer> wrongValue = new AbstractMap.SimpleEntry<>("b", 99);
        assertFalse(entrySet.contains(wrongValue), "entrySet must not match entry with different value");
        Map.Entry<String, Integer> missing = new AbstractMap.SimpleEntry<>("z", 0);
        assertFalse(entrySet.contains(missing), "entrySet must not contain unknown key");
    }

    @Test
    void testEntrySetRemove() {
        map.put("x", 10);
        map.put("y", 20);
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();
        Map.Entry<String, Integer> toRemove = new AbstractMap.SimpleEntry<>("x", 10);
        assertTrue(entrySet.remove(toRemove), "remove should succeed for existing entry");
        assertFalse(map.containsKey("x"));
        assertEquals(1, map.size());
        assertFalse(entrySet.remove("not an entry"));
        assertEquals(1, map.size());
    }

    @Test
    void testEntrySetRemoveAll() {
        map.put("k1", 1);
        map.put("k2", 2);
        map.put("k3", 3);
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();
        Collection<Map.Entry<String, Integer>> toRemove = List.of(new AbstractMap.SimpleEntry<>("k1", 1), new AbstractMap.SimpleEntry<>("k3", 3), new AbstractMap.SimpleEntry<>("k2", 99));
        entrySet.removeAll(toRemove);
        assertFalse(map.containsKey("k1"));
        assertFalse(map.containsKey("k3"));
        assertTrue(map.containsKey("k2"));
        assertEquals(1, map.size());
    }

    @Test
    void testEntrySetRetainAll() {
        map.put("a", 10);
        map.put("b", 20);
        map.put("c", 30);
        map.put("d", 40);
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();
        Collection<Map.Entry<String, Integer>> toRetain = List.of(new AbstractMap.SimpleEntry<>("a", 10), new AbstractMap.SimpleEntry<>("c", 30), new AbstractMap.SimpleEntry<>("b", 999));
        assertTrue(entrySet.retainAll(toRetain), "retainAll must report a change");
        assertTrue(map.containsKey("a"));
        assertTrue(map.containsKey("c"));
        assertFalse(map.containsKey("b"));
        assertFalse(map.containsKey("d"));
        assertEquals(2, map.size());
    }

    @Test
    void testEntrySetClear() {
        map.put("one", 1);
        map.put("two", 2);
        assertFalse(map.isEmpty());
        map.entrySet().clear();
        assertTrue(map.isEmpty(), "clear via entrySet must empty the map");
        assertEquals(0, map.size());
    }

    @Test
    void testIteratorRemove() {
        map.put("alpha", 100);
        map.put("beta", 200);
        map.put("gamma", 300);
        Iterator<Map.Entry<String, Integer>> it = map.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            if ("beta".equals(e.getKey())) {
                it.remove();
            }
        }
        assertFalse(map.containsKey("beta"));
        assertEquals(2, map.size());
        assertTrue(map.containsKey("alpha"));
        assertTrue(map.containsKey("gamma"));
    }

    @Test
    void testIteratorNoSuchElementException() {
        map.put("x", 1);
        Iterator<Map.Entry<String, Integer>> it = map.entrySet().iterator();
        assertTrue(it.hasNext());
        it.next();
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next, "Calling next() when no elements remain must throw NoSuchElementException");
    }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("removeBugProvider")
//     void testEntrySetRemoveBug(String description, Map<String, String> initial, AbstractMap.SimpleEntry<String, String> entry, boolean expectedReturn, boolean expectKeyRemoved) {
//         initial.forEach(map::put);
//         Set<Map.Entry<String, Integer>> entrySet = map.entrySet();
//         boolean result = entrySet.remove(entry);
//         assertEquals(expectedReturn, result, "remove() should return " + expectedReturn + " – " + description);
//         assertEquals(expectKeyRemoved, !map.containsKey(entry.getKey()), "Key presence after remove() does not match expectation – " + description);
//     }

    @Test
    void testRemoveAllNullCollectionThrowsNPE() {
        map.put("a", 1);
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();
        assertThrows(NullPointerException.class, () -> entrySet.removeAll(null), "removeAll(null) must throw NullPointerException");
    }

    @Test
    void testRetainAllNullCollectionThrowsNPE() {
        map.put("x", 10);
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();
        assertThrows(NullPointerException.class, () -> entrySet.retainAll(null), "retainAll(null) must throw NullPointerException");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("iteratorEdgeProvider")
    void testIteratorEdgeCases(String description, Map<String, Integer> initial, List<String> actions, Object expected) {
        initial.forEach(map::put);
        Iterator<Map.Entry<String, Integer>> it = map.entrySet().iterator();
        String removedKey = null;
        for (String action : actions) {
            switch(action) {
                case "next":
                    Map.Entry<String, Integer> e = it.next();
                    removedKey = e.getKey();
                    break;
                case "remove":
                    it.remove();
                    break;
                case "modify":
                    map.put("newKey", 999);
                    break;
                default:
                    fail("Unsupported action: " + action);
            }
        }
        if (expected instanceof Class) {
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> excClass = (Class<? extends Throwable>) expected;
            Throwable thrown = (excClass == IllegalStateException.class) ? assertThrows(excClass, it::remove, description) : assertThrows(excClass, it::next, description);
            assertTrue(excClass.isInstance(thrown), description);
        } else if (expected instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Integer> expectedMap = (Map<String, Integer>) expected;
            assertEquals(expectedMap, map, description);
        } else if (expected instanceof Integer) {
            assertEquals(((Integer) expected).intValue(), map.size(), description);
        }
    }

    @Test
    void testIteratorConcurrentModification() {
        map.put("k1", 1);
        map.put("k2", 2);
        map.put("k3", 3);
        Iterator<Map.Entry<String, Integer>> it = map.entrySet().iterator();
        it.next();
        map.put("k4", 4);
        assertThrows(ConcurrentModificationException.class, it::next, "Iterator must throw ConcurrentModificationException after underlying map modification");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("containsEdgeProvider")
    void testEntrySetContainsEdge(String description, Map<String, Integer> initial, Map.Entry<String, Integer> entry, boolean expected) {
        initial.forEach(map::put);
        boolean result = map.entrySet().contains(entry);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("removeEdgeProvider")
    void testEntrySetRemoveEdge(String description, Map<String, Integer> initial, Map.Entry<String, Integer> entry, boolean expectedReturn, Map<String, Integer> expectedMap) {
        initial.forEach(map::put);
        boolean result = map.entrySet().remove(entry);
        assertEquals(expectedReturn, result, description);
        assertEquals(expectedMap, map, "Map state after remove – " + description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("sizeAndIteratorProvider")
    void testSizeAndIterator(String description, Map<String, Integer> initial, int expectedSize, List<Map.Entry<String, Integer>> expectedEntries) {
        initial.forEach(map::put);
        for (Map.Entry<String, Integer> e : expectedEntries) {
            map.put(e.getKey(), e.getValue());
        }
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();
        assertEquals(expectedSize, entrySet.size(), "size check – " + description);
        List<Map.Entry<String, Integer>> actual = new ArrayList<>();
        entrySet.iterator().forEachRemaining(actual::add);
        assertTrue(actual.containsAll(expectedEntries) && expectedEntries.containsAll(actual), "iterator must return exactly the expected entries – " + description);
    }

    @Test
    void testSizeAfterAdditionalPut() {
        map.put("x", 1);
        map.put("new", 2);
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();
        assertEquals(2, entrySet.size(), "size after additional put should be 2");
        List<Map.Entry<String, Integer>> expected = List.of(new AbstractMap.SimpleEntry<>("x", 1), new AbstractMap.SimpleEntry<>("new", 2));
        List<Map.Entry<String, Integer>> actual = new ArrayList<>();
        entrySet.iterator().forEachRemaining(actual::add);
        assertTrue(actual.containsAll(expected) && expected.containsAll(actual));
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("containsProvider")
    void testEntrySetContains(String description, Map<String, Integer> initial, Map.Entry<String, Integer> entry, boolean expected) {
        initial.forEach(map::put);
        boolean result = map.entrySet().contains(entry);
        assertEquals(expected, result, description);
    }

    @Test
    void testContainsWithNonEntryObject() {
        map.put("alpha", 1);
        assertFalse(map.entrySet().contains("notAnEntry"), "contains() must return false when argument is not a Map.Entry");
    }
}