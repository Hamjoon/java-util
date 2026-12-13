package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class CaseInsensitiveMap_entrySet_Test {

    private CaseInsensitiveMap<String, Integer> map;

    private Set<Map.Entry<String, Integer>> entrySet;

    @BeforeEach
    void setupBeforeEach() {
        map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("Two", 2);
        map.put("Three", 3);
        entrySet = map.entrySet();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear map to avoid side‑effects between tests
        map.clear();
    }

    private static Stream<Arguments> provideContainsCases() {
        return Stream.of(// non‑Map.Entry object
        Arguments.of(new Object(), false, "Non‑Entry object should return false"), // matching key/value
        Arguments.of(new AbstractMap.SimpleEntry<>("key1", "value1"), true, "Existing key with matching value should return true"), // existing key, different value
        Arguments.of(new AbstractMap.SimpleEntry<>("key1", "differentValue"), false, "Existing key with mismatching value should return false"), // non‑existing key
        Arguments.of(new AbstractMap.SimpleEntry<>("nonExisting", "value"), false, "Non‑existing key should return false"));
    }

    private static Stream<Arguments> provideRemoveCases() {
        return Stream.of(// non‑Map.Entry object
        Arguments.of(new Object(), false, "Removing non‑Entry should return false"), // existing key (value ignored by remove)
        Arguments.of(new AbstractMap.SimpleEntry<>("key2", "value2"), true, "Removing existing key should succeed and return true"), // non‑existing key
        Arguments.of(new AbstractMap.SimpleEntry<>("nonExisting", "any"), false, "Removing non‑existing key should return false"));
    }

    private static Stream<Arguments> provideRemoveAllCases() {
        return Stream.of(// collection contains at least one matching entry
        Arguments.of(Arrays.asList(new AbstractMap.SimpleEntry<>("key1", "value1"), new AbstractMap.SimpleEntry<>("key3", "value3")), true, "removeAll should remove matching entries and return true"), // empty collection
        Arguments.of(Collections.emptyList(), false, "removeAll on empty collection should return false"), // collection with non‑Entry objects
        Arguments.of(Arrays.asList("justAString", 123), false, "removeAll should ignore non‑Entry objects and return false"));
    }

    private static Stream<Arguments> provideRetainAllCases() {
        return Stream.of(// subset matches exactly – no change
        Arguments.of(Arrays.asList(new AbstractMap.SimpleEntry<>("key1", "value1")), false, "retainAll with exact subset should make no changes"), // matching key, different value – original removed
        Arguments.of(Arrays.asList(new AbstractMap.SimpleEntry<>("key2", "differentValue")), true, "retainAll with matching key but different value should remove original"), // collection exactly matches map – no change
        Arguments.of(Arrays.asList(new AbstractMap.SimpleEntry<>("key1", "value1"), new AbstractMap.SimpleEntry<>("key2", "value2")), false, "retainAll with exact map content should return false"), // empty collection – all entries removed
        Arguments.of(Collections.emptyList(), true, "retainAll with empty collection should clear the map"));
    }

    @Test
    void entrySetSizeAndIsEmpty() {
        assertEquals(3, entrySet.size(), "entrySet size should reflect map size");
        assertFalse(entrySet.isEmpty(), "entrySet should not be empty");
        map.clear();
        assertTrue(entrySet.isEmpty(), "entrySet should be empty after map.clear()");
        assertEquals(0, entrySet.size(), "entrySet size should be zero after clear");
    }

    @Test
    void entrySetContainsWithOriginalAndDifferentCaseKey() {
        Map.Entry<String, Object> entry = new AbstractMap.SimpleEntry<>("One", 1);
        assertTrue(entrySet.contains(entry), "entrySet should contain entry with original case");
        // Different case for the key – containsKey is case‑insensitive
        Map.Entry<String, Object> entryDiffCase = new AbstractMap.SimpleEntry<>("ONE", 1);
        assertTrue(entrySet.contains(entryDiffCase), "entrySet should contain entry when key case differs");
    }

    @Test
    void entrySetRemoveRemovesCorrespondingMapEntry() {
        Map.Entry<String, Object> toRemove = new AbstractMap.SimpleEntry<>("Two", 2);
        assertTrue(entrySet.remove(toRemove), "remove should return true for existing entry");
        assertFalse(map.containsKey("Two"), "Map should no longer contain the removed key");
        assertEquals(2, entrySet.size(), "entrySet size should decrease after removal");
    }

    @Test
    void entrySetRemoveAllRemovesMultipleEntries() {
        Collection<Map.Entry<String, Object>> toRemove = new ArrayList<>();
        // different case
        toRemove.add(new AbstractMap.SimpleEntry<>("ONE", 1));
        // different case
        toRemove.add(new AbstractMap.SimpleEntry<>("three", 3));
        assertTrue(entrySet.removeAll(toRemove), "removeAll should report changes");
        assertFalse(map.containsKey("One"));
        assertFalse(map.containsKey("Three"));
        assertTrue(map.containsKey("Two"));
        assertEquals(1, entrySet.size(), "Only one entry should remain");
    }

    @Test
    void entrySetRetainAllKeepsOnlySpecifiedEntries() {
        Collection<Map.Entry<String, Object>> toRetain = new ArrayList<>();
        // Keep only entry with key "two" (different case) and matching value
        toRetain.add(new AbstractMap.SimpleEntry<>("TWO", 2));
        // Adding a non‑matching entry should be ignored by retainAll
        toRetain.add(new AbstractMap.SimpleEntry<>("Four", 4));
        assertTrue(entrySet.retainAll(toRetain), "retainAll should report changes");
        assertEquals(1, entrySet.size(), "Only one entry should be retained");
        assertTrue(map.containsKey("Two"));
        assertFalse(map.containsKey("One"));
        assertFalse(map.containsKey("Three"));
    }

//     @Test
//     void iteratorReturnsEntriesWithOriginalKeyCaseAndSupportsRemove() {
//         Iterator<Map.Entry<String, Object>> it = entrySet.iterator();
//         // Collect keys as seen through the iterator
//         List<String> observedKeys = new ArrayList<>();
//         while (it.hasNext()) {
//             Map.Entry<String, Object> e = it.next();
//             // should be the original case
//             observedKeys.add(e.getKey());
//             if ("Two".equals(e.getKey())) {
//                 // remove via iterator
//                 it.remove();
//             }
//         }
//         // Verify original case is preserved
//         assertTrue(observedKeys.containsAll(Arrays.asList("One", "Two", "Three")), "Iterator should expose original key case");
//         // Verify that the removal via iterator affected the map
//         assertFalse(map.containsKey("Two"));
//         assertEquals(2, map.size());
//     }

//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("provideContainsCases")
//     void entrySet_contains(Object entryObj, boolean expected, String description) {
//         // Setup a map with a single known entry
//         map.clear();
//         map.put("key1", "value1");
//         entrySet = map.entrySet();
//         boolean result = entrySet.contains(entryObj);
//         assertEquals(expected, result, description);
//     }

//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("provideRemoveCases")
//     void entrySet_remove(Object entryObj, boolean expected, String description) {
//         map.clear();
//         map.put("key2", "value2");
//         entrySet = map.entrySet();
//         boolean result = entrySet.remove(entryObj);
//         assertEquals(expected, result, description);
//         // verify map size when removal succeeded
//         if (expected) {
//             assertFalse(map.containsKey("key2"));
//             assertEquals(0, map.size());
//         } else {
//             assertTrue(map.containsKey("key2"));
//             assertEquals(1, map.size());
//         }
//     }

//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("provideRemoveAllCases")
//     void entrySet_removeAll(Collection<?> collection, boolean expected, String description) {
//         map.clear();
//         map.put("key1", "value1");
//         map.put("key2", "value2");
//         entrySet = map.entrySet();
//         boolean result = entrySet.removeAll(collection);
//         assertEquals(expected, result, description);
//         // post‑condition checks
//         if (expected) {
//             assertFalse(map.containsKey("key1"));
//             assertTrue(map.containsKey("key2"));
//         } else {
//             assertTrue(map.containsKey("key1"));
//             assertTrue(map.containsKey("key2"));
//         }
//     }

//     @Test
//     void entrySet_removeAll_nullCollection_throwsNPE() {
//         map.clear();
//         map.put("a", "b");
//         entrySet = map.entrySet();
//         assertThrows(NullPointerException.class, () -> entrySet.removeAll(null), "removeAll(null) must throw NullPointerException");
//     }

//     @Test
//     void entrySet_removeAll_mixedDuplicates() {
//         map.clear();
//         map.put("key1", "value1");
//         map.put("key2", "value2");
//         entrySet = map.entrySet();
//         Collection<?> collection = Arrays.asList(new AbstractMap.SimpleEntry<>("key1", "value1"), new AbstractMap.SimpleEntry<>("key1", "value1"), "notAnEntry");
//         boolean result = entrySet.removeAll(collection);
//         assertTrue(result, "removeAll should return true when at least one entry is removed");
//         assertFalse(map.containsKey("key1"));
//         assertTrue(map.containsKey("key2"));
//     }

//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("provideRetainAllCases")
//     void entrySet_retainAll(Collection<Map.Entry<String, String>> collection, boolean expected, String description) {
//         map.clear();
//         map.put("key1", "value1");
//         map.put("key2", "value2");
//         // entrySet works with generic types; we need a raw view for the test
//         @SuppressWarnings("unchecked")
//         Set entrySetRaw = map.entrySet();
//         boolean result = entrySetRaw.retainAll(collection);
//         assertEquals(expected, result, description);
//         if (expected) {
//             // compute expected remaining keys
//             Set<String> expectedKeys = new HashSet<>();
//             for (Map.Entry<String, String> e : collection) {
//                 if (map.containsKey(e.getKey()) && Objects.equals(map.get(e.getKey()), e.getValue())) {
//                     expectedKeys.add(e.getKey());
//                 }
//             }
//             assertEquals(expectedKeys.size(), map.size(), "Map size should match number of retained entries");
//         }
//     }

//     @Test
//     void entrySet_retainAll_nullCollection_throwsNPE() {
//         map.clear();
//         map.put("a", "b");
//         entrySet = map.entrySet();
//         assertThrows(NullPointerException.class, () -> entrySet.retainAll(null), "retainAll(null) must throw NullPointerException");
//     }

//     @Test
//     void entrySet_retainAll_caseInsensitive() {
//         map.clear();
//         map.put("key1", "value1");
//         entrySet = map.entrySet();
//         Collection<Map.Entry<String, String>> collection = Arrays.asList(new AbstractMap.SimpleEntry<>("KEY1", "value1"));
//         boolean result = entrySet.retainAll(collection);
//         assertFalse(result, "retainAll with same key/value (different case) should make no changes");
//         assertEquals(1, map.size());
//     }

//     @Test
//     void entrySet_retainAll_caseInsensitiveDifferentValue() {
//         map.clear();
//         map.put("key2", "value2");
//         entrySet = map.entrySet();
//         Collection<Map.Entry<String, String>> collection = Arrays.asList(new AbstractMap.SimpleEntry<>("KeY2", "differentValue"));
//         boolean result = entrySet.retainAll(collection);
//         assertTrue(result, "retainAll with matching key but different value should remove entry");
//         assertTrue(map.isEmpty());
//     }

//     @Test
//     void entrySet_retainAll_nullValues() {
//         // map with a null key/value
//         map.clear();
//         map.put(null, "NullValue");
//         entrySet = map.entrySet();
//         // same null key/value – no change
//         Collection<Map.Entry<String, String>> same = Arrays.asList(new AbstractMap.SimpleEntry<>(null, "NullValue"));
//         assertFalse(entrySet.retainAll(same), "retainAll with identical null entry should return false");
//         assertEquals(1, map.size());
//         // different value – entry removed
//         Collection<Map.Entry<String, String>> different = Arrays.asList(new AbstractMap.SimpleEntry<>(null, "Other"));
//         assertTrue(entrySet.retainAll(different), "retainAll with null key but different value should remove entry");
//         assertTrue(map.isEmpty());
//     }

//     @Test
//     void entrySet_iterator_hasNextOnEmptyMap_returnsFalse() {
//         map.clear();
//         entrySet = map.entrySet();
//         Iterator<Map.Entry<String, Object>> it = entrySet.iterator();
//         assertFalse(it.hasNext(), "Iterator over empty map should report hasNext() == false");
//     }

//     @Test
//     void entrySet_iterator_removeBeforeNext_throwsIllegalStateException() {
//         map.clear();
//         map.put("a", 1);
//         entrySet = map.entrySet();
//         Iterator<Map.Entry<String, Object>> it = entrySet.iterator();
//         assertThrows(IllegalStateException.class, it::remove, "Calling remove() before next() must throw IllegalStateException");
//     }

//     @Test
//     void entrySet_iterator_removeTwice_throwsIllegalStateException() {
//         map.clear();
//         map.put("a", 1);
//         map.put("b", 2);
//         entrySet = map.entrySet();
//         Iterator<Map.Entry<String, Object>> it = entrySet.iterator();
//         // first element removal – should succeed
//         assertTrue(it.hasNext());
//         it.next();
//         it.remove();
//         // second removal without next – should fail
//         assertThrows(IllegalStateException.class, it::remove, "Second remove() without intervening next() must throw IllegalStateException");
//     }

//     @Test
//     void entrySet_iterator_nextOnEmpty_throwsNoSuchElementException() {
//         map.clear();
//         entrySet = map.entrySet();
//         Iterator<Map.Entry<String, Object>> it = entrySet.iterator();
//         assertThrows(NoSuchElementException.class, it::next, "Calling next() on an empty iterator should throw NoSuchElementException");
//     }

//     @Test
//     void entrySet_iterator_concurrentModification_throwsCME() {
//         map.clear();
//         map.put("a", 1);
//         entrySet = map.entrySet();
//         Iterator<Map.Entry<String, Object>> it = entrySet.iterator();
//         // modify map directly after iterator creation
//         map.put("b", 2);
//         assertThrows(ConcurrentModificationException.class, it::next, "Iterator should detect concurrent modification and throw CME");
//     }

    @Test
    void entrySet_sizeAfterAddingEntry_reflectsNewSize() {
        // initial size is 3 from @BeforeEach
        map.put("Four", 4);
        assertEquals(4, map.entrySet().size(), "Size should reflect added entry");
    }

    @Test
    void entrySet_sizeAfterRemovingViaMap_reflectsReducedSize() {
        map.remove("One");
        assertEquals(2, map.entrySet().size(), "Size should reflect removal via map.remove()");
    }

    @Test
    void entrySet_clearEffect_clearsUnderlyingMap() {
        map.entrySet().clear();
        assertTrue(map.isEmpty(), "Map should be empty after entrySet().clear()");
        assertEquals(0, map.size(), "Map size should be zero after clear");
    }
}