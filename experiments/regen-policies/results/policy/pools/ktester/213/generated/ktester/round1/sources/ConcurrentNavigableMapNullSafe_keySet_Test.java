package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.concurrent.ConcurrentNavigableMap;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_keySet_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test to guarantee isolation.
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map in case a test leaves entries behind.
        map.clear();
    }

    @Test
    void keySetIsEmptyWhenMapIsEmpty() {
        // GIVEN an empty map
        // WHEN we obtain its key set
        NavigableSet<String> keys = map.keySet();
        // THEN the set should be empty and have size 0
        assertNotNull(keys, "keySet() must never return null");
        assertTrue(keys.isEmpty(), "keySet of an empty map should be empty");
        assertEquals(0, keys.size());
    }

    @Test
    void keySetContainsAllInsertedKeysIncludingNull() {
        // GIVEN a map with several entries, one of which has a null key
        map.put("apple", 1);
        map.put("banana", 2);
        map.put(null, 99);
        map.put("cherry", 3);
        // WHEN we retrieve the key set
        NavigableSet<String> keys = map.keySet();
        // THEN it must contain exactly the inserted keys
        assertEquals(4, keys.size(), "keySet should contain four distinct keys");
        assertTrue(keys.contains("apple"));
        assertTrue(keys.contains("banana"));
        assertTrue(keys.contains("cherry"));
        assertTrue(keys.contains(null));
        // AND the natural ordering must place the null key last (ascending view)
        Iterator<String> iterator = keys.iterator();
        assertEquals("apple", iterator.next());
        assertEquals("banana", iterator.next());
        assertEquals("cherry", iterator.next());
        assertNull(iterator.next(), "In the ascending view null is considered the greatest key");
    }

    @Test
    void keySetIsLiveViewReflectingMapChanges() {
        // GIVEN a map with a few entries
        map.put("x", 10);
        map.put("y", 20);
        map.put(null, 30);
        NavigableSet<String> keys = map.keySet();
        // WHEN we add a new entry directly to the map
        map.put("z", 40);
        // THEN the key set must reflect the new key
        assertTrue(keys.contains("z"));
        assertEquals(4, keys.size());
        // WHEN we remove a key via the key set's iterator
        Iterator<String> it = keys.iterator();
        while (it.hasNext()) {
            String k = it.next();
            if ("y".equals(k)) {
                // remove via the live view
                it.remove();
                break;
            }
        }
        // THEN the map must no longer contain that entry
        assertNull(map.get("y"));
        assertEquals(3, map.size());
        assertFalse(keys.contains("y"));
    }

    @Test
    void keySetSupportsStandardNavigableSetOperations() {
        // GIVEN a map populated with several keys (including null)
        map.put("a", 1);
        map.put("c", 3);
        map.put("b", 2);
        map.put(null, 0);
        NavigableSet<String> keys = map.keySet();
        // WHEN we query lower / higher relative to a specific key
        assertEquals("a", keys.lower("b"));
        assertEquals("c", keys.higher("b"));
        assertEquals("b", keys.ceiling("b"));
        assertEquals("b", keys.floor("b"));
        // WHEN we request the first and last keys
        assertEquals("a", keys.first(), "null is considered last, so first should be the smallest non‑null key");
        assertNull(keys.last(), "null key should be reported as the last element");
    }

    @Test
    void keySetNullHandlingOrdersNullLast() {
        // GIVEN a map with a null key and a regular key
        map.put(null, 1);
        map.put("zebra", 2);
        NavigableSet<String> keys = map.keySet();
        // THEN the set size is 2 and null is the last element in ascending order
        assertEquals(2, keys.size());
        assertTrue(keys.contains(null));
        assertTrue(keys.contains("zebra"));
        assertEquals("zebra", keys.first(), "With null considered greatest, the first element should be the non‑null key");
        assertNull(keys.last(), "Null should appear as the last element");
    }

    @Test
    void keySetWithCustomComparatorRespectsOrder() {
        // GIVEN a map constructed with a reverse‑order comparator
        Comparator<String> reverse = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<String, Integer> reverseMap = new ConcurrentNavigableMapNullSafe<>(reverse);
        reverseMap.put("a", 1);
        reverseMap.put("b", 2);
        reverseMap.put("c", 3);
        NavigableSet<String> keys = reverseMap.keySet();
        // THEN the keys are ordered according to the comparator (c, b, a)
        List<String> expected = Arrays.asList("c", "b", "a");
        assertEquals(expected, new ArrayList<>(keys), "The NavigableSet must follow the supplied reverse comparator");
        assertEquals("c", keys.first());
        assertEquals("a", keys.last());
    }

    @Test
    void keySetLiveViewAfterMapMutation() {
        // GIVEN a map with a single entry and its keySet view
        map.put("alpha", 1);
        NavigableSet<String> keys = map.keySet();
        // THEN initially the set contains only "alpha"
        assertEquals(1, keys.size());
        assertTrue(keys.contains("alpha"));
        // WHEN a new entry is added to the map
        map.put("beta", 2);
        // THEN the set reflects the addition
        assertEquals(2, keys.size());
        assertTrue(keys.contains("beta"));
        // WHEN the original entry is removed from the map
        map.remove("alpha");
        // THEN the set no longer contains "alpha"
        assertEquals(1, keys.size());
        assertFalse(keys.contains("alpha"));
        assertTrue(keys.contains("beta"));
    }

    @Test
    void keySetIteratorRemoveReflectsMap() {
        // GIVEN a map with three entries
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        NavigableSet<String> keys = map.keySet();
        // WHEN we iterate and remove "two" via the iterator
        Iterator<String> it = keys.iterator();
        while (it.hasNext()) {
            String k = it.next();
            if ("two".equals(k)) {
                it.remove();
                break;
            }
        }
        // THEN the underlying map no longer contains the entry
        assertEquals(2, map.size());
        assertNull(map.get("two"));
        assertFalse(keys.contains("two"));
    }

    @Test
    void keySetReturnedSetIsReadOnlyForAddOperations() {
        NavigableSet<String> keys = map.keySet();
        // Adding a single element must throw UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, () -> keys.add("newKey"));
        // Adding a collection must also throw
        assertThrows(UnsupportedOperationException.class, () -> keys.addAll(Collections.singleton("anotherKey")));
    }

    @Test
    void keySetReturnedSetDoesNotSupportPollOperations() {
        NavigableSet<String> keys = map.keySet();
        // pollFirst and pollLast are mutating; they must throw
        assertThrows(UnsupportedOperationException.class, keys::pollFirst);
        assertThrows(UnsupportedOperationException.class, keys::pollLast);
    }

    @Test
    void keySetUnsupportedBulkOperations() {
        NavigableSet<String> keys = map.keySet();
        // clear()
        assertThrows(UnsupportedOperationException.class, keys::clear);
        // retainAll(...)
        assertThrows(UnsupportedOperationException.class, () -> keys.retainAll(Collections.singleton("any")));
        // removeAll(...)
        assertThrows(UnsupportedOperationException.class, () -> keys.removeAll(Collections.singleton("any")));
    }
}
