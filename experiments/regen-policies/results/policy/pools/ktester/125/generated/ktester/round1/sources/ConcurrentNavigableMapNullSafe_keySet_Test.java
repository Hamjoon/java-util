package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.concurrent.ConcurrentNavigableMap;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;

// Mockito is not used but kept to match the template
@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_keySet_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to help GC; not strictly required
        map.clear();
    }

    /**
     * Uses reflection to replace the {@code internalMap} field of a {@link ConcurrentNavigableMapNullSafe}
     * instance. This is required for the custom‑comparator test because the public API does not expose a
     * constructor that accepts a comparator.
     *
     * @param target the map whose internal map should be replaced
     * @param newMap the new {@link ConcurrentSkipListMap} instance (with the desired comparator)
     * @throws Exception if reflection fails
     */
    private static void setInternalMap(ConcurrentNavigableMapNullSafe<?, ?> target, ConcurrentSkipListMap<?, ?> newMap) throws Exception {
        Field f = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        f.setAccessible(true);
        f.set(target, newMap);
    }

    /**
     * Verify that an empty map returns an empty NavigableSet.
     */
    @Test
    void keySetEmptyMap() {
        NavigableSet<String> ks = map.keySet();
        assertNotNull(ks, "keySet() must never return null");
        assertTrue(ks.isEmpty(), "keySet of an empty map should be empty");
        assertEquals(0, ks.size(), "Size of keySet should be 0 for empty map");
    }

    /**
     * Verify that keySet contains all inserted keys, respects ordering,
     * and places a null key last (as defined by the class contract).
     */
    @Test
    void keySetContainsAllKeysAndOrdering() {
        // Insert keys in a non‑sorted order, including a null key
        map.put("b", 2);
        map.put("a", 1);
        map.put("c", 3);
        map.put(null, 99);
        NavigableSet<String> ks = map.keySet();
        // The set must contain exactly the four keys
        assertEquals(4, ks.size(), "keySet size should match number of distinct keys");
        assertTrue(ks.contains("a"));
        assertTrue(ks.contains("b"));
        assertTrue(ks.contains("c"));
        assertTrue(ks.contains(null));
        // Verify natural ordering for non‑null keys: a < b < c
        assertEquals("a", ks.first(), "first() should be the smallest non‑null key");
        // The null key is considered greater than any non‑null key
        assertEquals("c", ks.lower(null), "null is considered greater than any non‑null key");
        // The last key according to the contract is null
        assertNull(ks.last(), "last() should be null because null keys are ordered last");
    }

    /**
     * Ensure that the view returned by keySet is live: removing an element
     * from the set removes the corresponding entry from the map.
     */
    @Test
    void keySetIsLiveView() {
        map.put("x", 10);
        map.put("y", 20);
        map.put(null, 30);
        NavigableSet<String> ks = map.keySet();
        // Remove a non‑null key via the set
        assertTrue(ks.remove("x"));
        assertFalse(map.containsKey("x"));
        assertEquals(2, map.size());
        // Remove the null key via the set
        assertTrue(ks.remove(null));
        assertFalse(map.containsKey(null));
        assertEquals(1, map.size());
        // The remaining key should be "y"
        assertTrue(ks.contains("y"));
        assertFalse(ks.contains("x"));
        assertFalse(ks.contains(null));
    }

    /**
     * Verify that navigational operations on the returned set behave as expected.
     */
    @Test
    void keySetNavigationalOperations() {
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);
        map.put(null, 99);
        NavigableSet<String> ks = map.keySet();
        // higher, lower, ceiling, floor relative to a given key
        assertEquals("beta", ks.higher("alpha"));
        assertEquals("alpha", ks.lower("beta"));
        assertEquals("beta", ks.ceiling("beta"));
        assertEquals("alpha", ks.floor("beta"));
        // For the null key, higher should be null (nothing greater), lower should be the greatest non‑null key
        assertNull(ks.higher(null), "No key should be higher than null");
        assertEquals("gamma", ks.lower(null), "The greatest non‑null key should be lower than null");
    }

    /**
     * Confirm that modifications to the map are reflected in the previously obtained keySet view.
     */
    @Test
    void keySetReflectsMapChanges() {
        NavigableSet<String> ks = map.keySet();
        // Initially empty
        assertTrue(ks.isEmpty());
        // Add entries after obtaining the view
        map.put("one", 1);
        map.put(null, 2);
        // The view should now contain the new keys
        assertEquals(2, ks.size());
        assertTrue(ks.contains("one"));
        assertTrue(ks.contains(null));
    }

    /**
     * When the map is constructed with a custom comparator, the keySet view must preserve that ordering.
     */
    @Test
    void keySetWithCustomComparator() throws Exception {
        // Create a map instance and replace its internal ConcurrentSkipListMap with one that uses a reverse order comparator.
        ConcurrentNavigableMapNullSafe<String, Integer> customMap = new ConcurrentNavigableMapNullSafe<>();
        setInternalMap(customMap, new ConcurrentSkipListMap<>(Comparator.reverseOrder()));
        // Populate the map
        customMap.put("apple", 1);
        customMap.put("banana", 2);
        customMap.put("cherry", 3);
        NavigableSet<String> ks = customMap.keySet();
        // Expected order is reverse lexical: cherry, banana, apple
        List<String> expected = Arrays.asList("cherry", "banana", "apple");
        List<String> actual = new ArrayList<>();
        ks.forEach(actual::add);
        assertEquals(expected, actual, "keySet iterator must respect the custom comparator ordering");
    }

    /**
     * The {@link NavigableSet} view of a map is not a mutable set for adding elements; attempting to add a key should raise {@link UnsupportedOperationException}.
     */
    @Test
    void keySetUnsupportedAddOperation() {
        map.put("existing", 1);
        NavigableSet<String> ks = map.keySet();
        assertThrows(UnsupportedOperationException.class, () -> ks.add("newKey"), "Adding directly to the keySet view must throw UnsupportedOperationException");
    }

    /**
     * Removing an element via the iterator's {@code remove()} method must delete the corresponding entry from the underlying map.
     */
    @Test
    void keySetIteratorRemoveReflectsMap() {
        map.put("apple", 1);
        map.put("banana", 2);
        map.put("cherry", 3);
        NavigableSet<String> ks = map.keySet();
        int originalSize = ks.size();
        Iterator<String> it = ks.iterator();
        assertTrue(it.hasNext());
        assertEquals("apple", it.next(), "First element according to natural ordering should be 'apple'");
        // Remove via iterator
        it.remove();
        assertFalse(map.containsKey("apple"), "Map must no longer contain the removed key");
        assertEquals(originalSize - 1, ks.size(), "keySet size must shrink after iterator removal");
        assertFalse(ks.contains("apple"), "keySet must no longer contain the removed key");
    }
}
