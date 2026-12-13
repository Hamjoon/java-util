package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class CompactMap_entrySet_Test {

    /**
     * The map instance used in each test.
     */
    private CompactMap<String, Integer> map;

    /**
     * Subclass that forces {@code useCopyIterator()} to return {@code true}.
     */
    private static class CopyIteratorMap extends CompactMap<String, String> {

        @Override
        protected boolean useCopyIterator() {
            return true;
        }
    }

    /**
     * Subclass that forces {@code useCopyIterator()} to return {@code false}.
     */
    private static class CompactIteratorMap extends CompactMap<String, String> {

        @Override
        protected boolean useCopyIterator() {
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // A fresh map for every test ensures isolation.
        map = new CompactMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the map – not strictly required but makes intent clear.
        map.clear();
    }

    private static Stream<Arguments> provideContainsCases() {
        return Stream.of(// Map contains key "a" with non‑null value "value"
        Arguments.of(Map.of("a", "value"), new AbstractMap.SimpleEntry<>("a", "value"), true), // Same key, different value
        Arguments.of(Map.of("a", "value"), new AbstractMap.SimpleEntry<>("a", "other"), false), // Key with null value
        Arguments.of(Map.of("b", null), new AbstractMap.SimpleEntry<>("b", null), true), // Key with null value but entry has non‑null value
        Arguments.of(Map.of("b", null), new AbstractMap.SimpleEntry<>("b", "notNull"), false), // Missing key
        Arguments.of(Map.of("c", "something"), new AbstractMap.SimpleEntry<>("c2", "any"), false), // Non‑Entry object
        Arguments.of(Map.of("x", "y"), "just a string", false));
    }

    private static Stream<Arguments> provideRemoveCases() {
        return Stream.of(// Non‑Entry object
        Arguments.of(Map.of("x", "y"), "not an entry", false), // Existing key – should remove and return true
        Arguments.of(Map.of("x", "y"), new AbstractMap.SimpleEntry<>("x", "y"), true), // Missing key – should return false, map unchanged
        Arguments.of(Map.of("a", "1"), new AbstractMap.SimpleEntry<>("missing", "value"), false));
    }

    private static Stream<Arguments> provideRemoveAllCases() {
        return Stream.of(// One existing entry + one non‑existing → size changes → true
        Arguments.of(Map.of("a", "value", "b", "other"), List.of(new AbstractMap.SimpleEntry<>("a", "value"), new AbstractMap.SimpleEntry<>("missing", "v")), true), // Empty collection → no change → false
        Arguments.of(Map.of("x", "1"), Collections.emptyList(), false));
    }

    private static Stream<Arguments> provideRetainAllCases() {
        return Stream.of(// Subset of map entries → one entry removed → true
        Arguments.of(Map.of("a", "value", "b", null, "c", "extra"), List.of(new AbstractMap.SimpleEntry<>("a", "value"), new AbstractMap.SimpleEntry<>("b", null)), true), // Same key, different value → entry removed → true
        Arguments.of(Map.of("a", "value", "b", null), List.of(new AbstractMap.SimpleEntry<>("a", "different"), new AbstractMap.SimpleEntry<>("b", null)), true), // Collection contains all current entries (plus a non‑existent) → no change → false
        Arguments.of(Map.of("a", "value", "b", null), List.of(new AbstractMap.SimpleEntry<>("a", "value"), new AbstractMap.SimpleEntry<>("b", null), new AbstractMap.SimpleEntry<>("c", "extra")), false));
    }

//     @Test
//     void entrySetReflectsMapSizeAndContents() {
//         map.put("one", "1");
//         map.put("two", "2");
//         map.put("three", "3");
//         Set<Map.Entry<String, String>> entrySet = map.entrySet();
//         // size must match map.size()
//         assertEquals(map.size(), entrySet.size(), "entrySet size should mirror map size");
//         // iterator must return all entries
//         Iterator<Map.Entry<String, String>> it = entrySet.iterator();
//         int count = 0;
//         while (it.hasNext()) {
//             Map.Entry<String, String> e = it.next();
//             assertEquals(map.get(e.getKey()), e.getValue(), "Iterator entry value must match map value for key " + e.getKey());
//             count++;
//         }
//         assertEquals(3, count, "Iterator should have visited exactly three entries");
//     }

//     @Test
//     void entrySetContainsWorksForExistingAndMissingEntries() {
//         map.put("alpha", "10");
//         map.put("beta", "20");
//         Set<Map.Entry<String, String>> entrySet = map.entrySet();
//         // Existing entry – should be true
//         Map.Entry<String, String> present = new AbstractMap.SimpleEntry<>("alpha", "10");
//         assertTrue(entrySet.contains(present), "entrySet should contain an entry that is present in the map");
//         // Wrong value – should be false
//         Map.Entry<String, String> wrongValue = new AbstractMap.SimpleEntry<>("alpha", "99");
//         assertFalse(entrySet.contains(wrongValue), "entrySet should not contain an entry with mismatching value");
//         // Missing key – should be false
//         Map.Entry<String, String> missing = new AbstractMap.SimpleEntry<>("gamma", "30");
//         assertFalse(entrySet.contains(missing), "entrySet should not contain a completely missing entry");
//         // Non‑Entry object – should be false
//         assertFalse(entrySet.contains("not an entry"), "entrySet.contains must return false for non‑Entry objects");
//     }

//     @Test
//     void entrySetRemoveDeletesEntryFromMap() {
//         map.put("k1", "100");
//         map.put("k2", "200");
//         Set<Map.Entry<String, String>> entrySet = map.entrySet();
//         // Remove an existing entry via the view
//         Map.Entry<String, String> toRemove = new AbstractMap.SimpleEntry<>("k1", "100");
//         assertTrue(entrySet.remove(toRemove), "remove should return true when an entry is removed");
//         // Verify map no longer contains the key
//         assertFalse(map.containsKey("k1"));
//         assertEquals(1, map.size());
//         // Attempt to remove a non‑existent entry – should return false
//         Map.Entry<String, String> notThere = new AbstractMap.SimpleEntry<>("k3", "300");
//         assertFalse(entrySet.remove(notThere), "remove should return false when entry is not present");
//     }

//     @Test
//     void entrySetRemoveAllRemovesMultipleEntries() {
//         map.put("a", "1");
//         map.put("b", "2");
//         map.put("c", "3");
//         map.put("d", "4");
//         Set<Map.Entry<String, String>> entrySet = map.entrySet();
//         Collection<Map.Entry<String, String>> toRemove = List.of(new AbstractMap.SimpleEntry<>("a", "1"), new AbstractMap.SimpleEntry<>("c", "3"), // should be ignored
//         new AbstractMap.SimpleEntry<>("non‑existent", "99"));
//         assertTrue(entrySet.removeAll(toRemove), "removeAll should report that the set changed");
//         // Verify only the expected keys remain
//         assertFalse(map.containsKey("a"));
//         assertFalse(map.containsKey("c"));
//         assertTrue(map.containsKey("b"));
//         assertTrue(map.containsKey("d"));
//         assertEquals(2, map.size());
//     }

//     @Test
//     void entrySetRetainAllKeepsOnlySpecifiedEntries() {
//         map.put("x", "10");
//         map.put("y", "20");
//         map.put("z", "30");
//         map.put("w", "40");
//         Set<Map.Entry<String, String>> entrySet = map.entrySet();
//         Collection<Map.Entry<String, String>> toRetain = List.of(new AbstractMap.SimpleEntry<>("y", "20"), new AbstractMap.SimpleEntry<>("z", "30"), // Same key but different value – should cause removal of the original entry
//         new AbstractMap.SimpleEntry<>("w", "999"));
//         assertTrue(entrySet.retainAll(toRetain), "retainAll should report that the set changed");
//         // Expected state after retainAll:
//         // - "y" with correct value stays
//         // - "z" with correct value stays
//         // - "w" is removed because the value does not match
//         // - "x" is removed because it was not in the collection
//         assertTrue(map.containsKey("y"));
//         assertEquals("20", map.get("y"));
//         assertTrue(map.containsKey("z"));
//         assertEquals("30", map.get("z"));
//         assertFalse(map.containsKey("w"));
//         assertFalse(map.containsKey("x"));
//         assertEquals(2, map.size());
//     }

//     @Test
//     void entrySetOnEmptyMapBehavesCorrectly() {
//         assertTrue(map.isEmpty(), "Map should start empty");
//         Set<Map.Entry<String, String>> entrySet = map.entrySet();
//         assertEquals(0, entrySet.size(), "entrySet size must be zero for an empty map");
//         assertFalse(entrySet.iterator().hasNext(), "Iterator should have no elements for an empty map");
//         assertFalse(entrySet.contains(new AbstractMap.SimpleEntry<>("any", "1")), "contains must be false for any entry when map is empty");
//         assertFalse(entrySet.remove(new AbstractMap.SimpleEntry<>("any", "1")), "remove must be false for any entry when map is empty");
//     }

    @Test
    void iteratorCopyReturnsCopyEntryIterator() {
        CompactMap<String, String> copyMap = new CopyIteratorMap();
        copyMap.put("a", "1");
        copyMap.put("b", "2");
        Iterator<Map.Entry<String, String>> it = copyMap.entrySet().iterator();
        // The concrete iterator class is package‑private; we verify by name.
        assertTrue(it.getClass().getSimpleName().contains("CopyEntryIterator"), "Iterator should be an instance of CopyEntryIterator when useCopyIterator() is true");
    }

    @Test
    void iteratorCompactReturnsCompactEntryIterator() {
        CompactMap<String, String> compactMap = new CompactIteratorMap();
        compactMap.put("a", "1");
        compactMap.put("b", "2");
        Iterator<Map.Entry<String, String>> it = compactMap.entrySet().iterator();
        assertTrue(it.getClass().getSimpleName().contains("CompactEntryIterator"), "Iterator should be an instance of CompactEntryIterator when useCopyIterator() is false");
    }

//     @ParameterizedTest(name = "{index}: contains({1}) → {2}")
//     @MethodSource("provideContainsCases")
//     void entrySetContainsVariousScenarios(Map<String, String> initialData, Object query, boolean expected) {
//         // Populate the map with the supplied initial data
//         initialData.forEach(map::put);
//         Set<Map.Entry<String, String>> entrySet = map.entrySet();
//         boolean result = entrySet.contains(query);
//         assertEquals(expected, result, "contains() returned unexpected result");
//     }

//     @ParameterizedTest(name = "{index}: remove({1}) → {2}")
//     @MethodSource("provideRemoveCases")
//     void entrySetRemoveVariousScenarios(Map<String, String> initialData, Object toRemove, boolean expected) {
//         initialData.forEach(map::put);
//         int sizeBefore = map.size();
//         boolean result = map.entrySet().remove(toRemove);
//         assertEquals(expected, result, "remove() returned unexpected result");
//         // Verify size change semantics
//         if (expected) {
//             assertEquals(sizeBefore - 1, map.size(), "Map size should have decreased by one");
//         } else {
//             assertEquals(sizeBefore, map.size(), "Map size should be unchanged");
//         }
//     }

//     @ParameterizedTest(name = "{index}: removeAll({1}) → {2}")
//     @MethodSource("provideRemoveAllCases")
//     void entrySetRemoveAllVariousScenarios(Map<String, String> initialData, Collection<Map.Entry<String, String>> toRemove, boolean expected) {
//         initialData.forEach(map::put);
//         int sizeBefore = map.size();
//         boolean changed = map.entrySet().removeAll(toRemove);
//         assertEquals(expected, changed, "removeAll() returned unexpected result");
//         // Verify size change
//         if (expected) {
//             assertTrue(map.size() < sizeBefore, "Map size should have decreased");
//         } else {
//             assertEquals(sizeBefore, map.size(), "Map size should be unchanged");
//         }
//     }

//     @ParameterizedTest(name = "{index}: retainAll({1}) → {2}")
//     @MethodSource("provideRetainAllCases")
//     void entrySetRetainAllVariousScenarios(Map<String, String> initialData, Collection<Map.Entry<String, String>> toRetain, boolean expected) {
//         initialData.forEach(map::put);
//         int sizeBefore = map.size();
//         boolean changed = map.entrySet().retainAll(toRetain);
//         assertEquals(expected, changed, "retainAll() returned unexpected result");
//         // Verify size semantics
//         if (expected) {
//             assertTrue(map.size() < sizeBefore, "Map size should have decreased");
//         } else {
//             assertEquals(sizeBefore, map.size(), "Map size should be unchanged");
//         }
//     }

//     @Test
//     void entrySetSizeReflectsMapSizeAfterPuts() {
//         map.put("one", "1");
//         map.put("two", "2");
//         map.put("three", "3");
//         assertEquals(3, map.entrySet().size(), "entrySet().size() should equal the number of entries put into the map");
//     }

//     @Test
//     void entrySetClearEmptiesMap() {
//         map.put("a", "1");
//         map.put("b", "2");
//         map.put("c", "3");
//         // Clear via the view
//         map.entrySet().clear();
//         assertTrue(map.isEmpty(), "Map should be empty after entrySet().clear()");
//         assertEquals(0, map.entrySet().size(), "entrySet size must be zero after clear");
//     }

//     @Test
//     void iteratorNextOnEmptyMapThrowsNoSuchElementException() {
//         // Ensure the map is empty
//         assertTrue(map.isEmpty());
//         Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
//         assertFalse(it.hasNext(), "Iterator should report no next element for an empty map");
//         assertThrows(NoSuchElementException.class, it::next, "Calling next() on an empty iterator must throw NoSuchElementException");
//     }
}