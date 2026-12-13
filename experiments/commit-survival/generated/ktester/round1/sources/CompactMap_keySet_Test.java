package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class CompactMap_keySet_Test {

    /**
     * The map instance used in the tests.
     */
    private CompactMap<String, Integer> map;

    /**
     * Populate the map with a predictable set of entries before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        map.put("four", 4);
    }

    /**
     * Clear the map after each test – not strictly required because a new map is created,
     * but it demonstrates proper teardown practice.
     */
    @AfterEach
    void teardownAfterEach() {
        map.clear();
    }

    /**
     * Helper to expose the iterator class name for assertions.
     */
    private static String iteratorClassName(Iterator<?> it) {
        return it.getClass().getSimpleName();
    }

    @Test
    void keySetSizeAndContainsReflectMapState() {
        // given
        Set<String> keySet = map.keySet();
        // then
        assertEquals(map.size(), keySet.size(), "keySet().size() should match map.size()");
        assertTrue(keySet.contains("one"));
        assertTrue(keySet.contains("two"));
        assertFalse(keySet.contains("missing"));
    }

    @Test
    void keySetIteratorTraversesAllKeys() {
        // given
        Set<String> keySet = map.keySet();
        // when
        Iterator<String> it = keySet.iterator();
        Set<String> iterated = new HashSet<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }
        // then
        assertEquals(new HashSet<>(Arrays.asList("one", "two", "three", "four")), iterated, "Iterator should return exactly the map's keys");
    }

    @Test
    void keySetRemoveUpdatesMap() {
        // given
        Set<String> keySet = map.keySet();
        int originalSize = map.size();
        // when
        boolean removed = keySet.remove("two");
        // then
        assertTrue(removed, "remove(Object) should return true when the key existed");
        assertEquals(originalSize - 1, map.size(), "Map size should decrease after removal via keySet");
        assertFalse(map.containsKey("two"));
        assertFalse(keySet.contains("two"));
    }

    @Test
    void keySetRemoveAllRemovesMultipleKeys() {
        // given
        Set<String> keySet = map.keySet();
        Collection<String> toRemove = Arrays.asList("one", "three", "nonexistent");
        // when
        boolean changed = keySet.removeAll(toRemove);
        // then
        assertTrue(changed, "removeAll should return true when at least one key is removed");
        assertEquals(2, map.size());
        assertFalse(map.containsKey("one"));
        assertFalse(map.containsKey("three"));
        assertTrue(map.containsKey("two"));
        assertTrue(map.containsKey("four"));
    }

    @Test
    void keySetRetainAllKeepsOnlySpecifiedKeys() {
        // given
        Set<String> keySet = map.keySet();
        Collection<String> toRetain = Arrays.asList("two", "four", "extra");
        // when
        boolean changed = keySet.retainAll(toRetain);
        // then
        assertTrue(changed, "retainAll should return true when the set is reduced");
        assertEquals(2, map.size());
        assertTrue(map.containsKey("two"));
        assertTrue(map.containsKey("four"));
        assertFalse(map.containsKey("one"));
        assertFalse(map.containsKey("three"));
    }

    @Test
    void keySetClearEmptiesMap() {
        // given
        Set<String> keySet = map.keySet();
        // when
        keySet.clear();
        // then
        assertTrue(map.isEmpty(), "Map should be empty after keySet.clear()");
        assertEquals(0, keySet.size(), "keySet size should be zero after clear");
    }

    @Test
    void iteratorSelectionWhenUseCopyIteratorTrue() {
        // Subclass CompactMap to force useCopyIterator() == true
        CompactMap<String, Integer> copyIterMap = new CompactMap<String, Integer>() {

            @Override
            protected boolean useCopyIterator() {
                return true;
            }
        };
        copyIterMap.put("a", 1);
        copyIterMap.put("b", 2);
        Iterator<String> it = copyIterMap.keySet().iterator();
        assertTrue(iteratorClassName(it).contains("CopyKeyIterator"), "Iterator should be an instance of CopyKeyIterator when useCopyIterator() returns true");
    }

    @Test
    void iteratorSelectionWhenUseCopyIteratorFalse() {
        // Subclass CompactMap to force useCopyIterator() == false
        CompactMap<String, Integer> compactIterMap = new CompactMap<String, Integer>() {

            @Override
            protected boolean useCopyIterator() {
                return false;
            }
        };
        compactIterMap.put("x", 10);
        compactIterMap.put("y", 20);
        Iterator<String> it = compactIterMap.keySet().iterator();
        assertTrue(iteratorClassName(it).contains("CompactKeyIterator"), "Iterator should be an instance of CompactKeyIterator when useCopyIterator() returns false");
    }

    @Test
    void sizeWhenMapIsEmpty() {
        map.clear();
        Set<String> keySet = map.keySet();
        assertEquals(0, keySet.size(), "keySet().size() should be 0 for an empty map");
    }

    @Test
    void sizeWhenMapHasThreeEntries() {
        map.clear();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        Set<String> keySet = map.keySet();
        assertEquals(3, keySet.size(), "keySet().size() should reflect the number of entries (3)");
    }

    @Test
    void containsExistingKey() {
        Set<String> keySet = map.keySet();
        assertTrue(keySet.contains("three"), "contains(existingKey) must return true");
    }

    @Test
    void containsMissingKey() {
        Set<String> keySet = map.keySet();
        assertFalse(keySet.contains("missing"), "contains(missingKey) must return false");
    }

    @Test
    void containsNullWhenNoNullKey() {
        Set<String> keySet = map.keySet();
        assertFalse(keySet.contains(null), "contains(null) should be false when map has no null key");
    }

    @Test
    void removeExistingKeyReturnsTrueAndDecreasesSize() {
        Set<String> keySet = map.keySet();
        int before = map.size();
        boolean result = keySet.remove("one");
        assertTrue(result, "remove(existingKey) should return true");
        assertEquals(before - 1, map.size(), "size should decrease after successful removal");
    }

    @Test
    void removeMissingKeyReturnsFalseAndSizeUnchanged() {
        Set<String> keySet = map.keySet();
        int before = map.size();
        boolean result = keySet.remove("missing");
        assertFalse(result, "remove(missingKey) should return false");
        assertEquals(before, map.size(), "size must remain unchanged when key is absent");
    }

    @Test
    void removeNullKeyWhenPresent() {
        map.put(null, 99);
        Set<String> keySet = map.keySet();
        int before = map.size();
        boolean result = keySet.remove(null);
        assertTrue(result, "remove(null) should return true when null key is present");
        assertEquals(before - 1, map.size(), "size should decrease after removing null key");
        assertFalse(map.containsKey(null));
    }

    @Test
    void removeNullKeyWhenAbsentReturnsFalse() {
        Set<String> keySet = map.keySet();
        int before = map.size();
        boolean result = keySet.remove(null);
        assertFalse(result, "remove(null) should return false when null key is absent");
        assertEquals(before, map.size(), "size must stay the same when null key is not present");
    }

    @Test
    void removeAllWithAtLeastOnePresentKeyReturnsTrue() {
        Set<String> keySet = map.keySet();
        Collection<String> toRemove = Arrays.asList("two", "nonexistent");
        boolean changed = keySet.removeAll(toRemove);
        assertTrue(changed, "removeAll should return true when at least one key is removed");
        assertFalse(map.containsKey("two"));
        assertEquals(3, map.size());
    }

    @Test
    void removeAllWithNoMatchingKeysReturnsFalse() {
        Set<String> keySet = map.keySet();
        Collection<String> toRemove = Arrays.asList("alpha", "beta");
        boolean changed = keySet.removeAll(toRemove);
        assertFalse(changed, "removeAll should return false when no keys are removed");
        assertEquals(4, map.size());
    }

    @Test
    void removeAllAllKeysEmptiesMap() {
        Set<String> keySet = map.keySet();
        Collection<String> allKeys = Arrays.asList("one", "two", "three", "four");
        boolean changed = keySet.removeAll(allKeys);
        assertTrue(changed, "removeAll of all existing keys should return true");
        assertTrue(map.isEmpty(), "Map should be empty after removing all keys");
    }

    @Test
    void retainAllRemovesSomeKeysReturnsTrue() {
        Set<String> keySet = map.keySet();
        Collection<String> retain = Arrays.asList("two", "four");
        boolean changed = keySet.retainAll(retain);
        assertTrue(changed, "retainAll should return true when the set is reduced");
        assertEquals(2, map.size());
        assertTrue(map.containsKey("two"));
        assertTrue(map.containsKey("four"));
    }

    @Test
    void retainAllWithExactSameKeysReturnsFalse() {
        Set<String> keySet = map.keySet();
        Collection<String> retain = Arrays.asList("one", "two", "three", "four");
        boolean changed = keySet.retainAll(retain);
        assertFalse(changed, "retainAll should return false when no elements are removed");
        assertEquals(4, map.size());
    }

    @Test
    void retainAllWithEmptyCollectionEmptiesMap() {
        Set<String> keySet = map.keySet();
        boolean changed = keySet.retainAll(Collections.emptyList());
        assertTrue(changed, "retainAll with empty collection should return true");
        assertTrue(map.isEmpty(), "Map should be empty after retaining nothing");
    }

    @Test
    void viewConsistencyKeySetReflectsDirectMapModification() {
        // Directly add a new entry to the map
        map.put("newKey", 42);
        Set<String> keySet = map.keySet();
        assertTrue(keySet.contains("newKey"), "keySet should reflect a key added directly to the map");
    }

    @Test
    void viewConsistencyMapReflectsKeySetRemoval() {
        Set<String> keySet = map.keySet();
        keySet.remove("three");
        assertNull(map.get("three"), "Map.get should return null after the key is removed via keySet");
    }

    @Test
    void viewConsistencyIteratorTraversesCurrentKeysRegardlessOfIteratorImplementation() {
        // Force both iterator implementations and ensure they both see the same keys
        CompactMap<String, Integer> copyIterMap = new CompactMap<String, Integer>() {

            @Override
            protected boolean useCopyIterator() {
                return true;
            }
        };
        copyIterMap.putAll(map);
        Set<String> ksCopy = copyIterMap.keySet();
        CompactMap<String, Integer> compactIterMap = new CompactMap<String, Integer>() {

            @Override
            protected boolean useCopyIterator() {
                return false;
            }
        };
        compactIterMap.putAll(map);
        Set<String> ksCompact = compactIterMap.keySet();
        Set<String> expected = new HashSet<>(Arrays.asList("one", "two", "three", "four"));
        Set<String> fromCopy = new HashSet<>();
        ksCopy.iterator().forEachRemaining(fromCopy::add);
        Set<String> fromCompact = new HashSet<>();
        ksCompact.iterator().forEachRemaining(fromCompact::add);
        assertEquals(expected, fromCopy, "Iterator from CopyKeyIterator must return all current keys");
        assertEquals(expected, fromCompact, "Iterator from CompactKeyIterator must return all current keys");
    }
}
