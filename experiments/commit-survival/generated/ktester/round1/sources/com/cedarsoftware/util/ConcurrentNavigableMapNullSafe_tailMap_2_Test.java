package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.NavigableMap;
import java.util.concurrent.ConcurrentNavigableMap;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Comparator;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_tailMap_2_Test {

    /**
     * The map under test – a fresh instance for each test method.
     */
    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * Populate the map with a deterministic set of keys (including a null key).
     */
    @BeforeEach
    void setupBeforeEach() {
        map = new ConcurrentNavigableMapNullSafe<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // null is treated as the greatest key
        map.put(null, 99);
    }

    @AfterEach
    void teardownAfterEach() {
        map = null;
    }

    /**
     * Helper method that creates a fresh {@code ConcurrentNavigableMapNullSafe}
     * populated with integer keys 2‑4 and corresponding string values.
     */
    private ConcurrentNavigableMapNullSafe<Integer, String> createIntegerMap() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(2, "b");
        intMap.put(3, "c");
        intMap.put(4, "d");
        return intMap;
    }

    @Test
    void tailMapFromMiddleKey_Inclusive() {
        // GIVEN a map with keys a, b, c, null (null is the greatest key)
        // WHEN we request a tail map starting at "b"
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap("b");
        // THEN the view must contain "b", "c" and the null key, in that order
        assertEquals(3, tail.size(), "Tail map should contain three entries");
        assertTrue(tail.containsKey("b"));
        assertTrue(tail.containsKey("c"));
        assertTrue(tail.containsKey(null));
        // Verify ordering – the first key of the tail map should be "b"
        assertEquals("b", tail.keySet().iterator().next());
        // The last key of the tail map should be null (greatest)
        assertNull(tail.descendingKeySet().iterator().next());
        // Modifications through the view must affect the original map
        tail.put("d", 4);
        assertEquals(4, map.get("d"));
        assertTrue(map.containsKey("d"));
        assertEquals(5, map.size());
    }

    @Test
    void tailMapFromFirstKey_Inclusive() {
        // WHEN we request a tail map starting at the smallest key "a"
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap("a");
        // THEN the view must contain all entries (including null)
        assertEquals(4, tail.size());
        assertTrue(tail.containsKey("a"));
        assertTrue(tail.containsKey("b"));
        assertTrue(tail.containsKey("c"));
        assertTrue(tail.containsKey(null));
        // The first key of the tail map should be "a"
        assertEquals("a", tail.keySet().iterator().next());
    }

    @Test
    void tailMapFromNullKey_Inclusive() {
        // WHEN we request a tail map starting at the null key
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap(null);
        // THEN only the null entry should be present because null is the greatest key
        assertEquals(1, tail.size(), "Only the null key should be in the tail map");
        assertTrue(tail.containsKey(null));
        // firstKey() returns null because the key itself is null
        assertNull(tail.keySet().iterator().next());
        assertNull(tail.descendingKeySet().iterator().next());
        // Removing via the view must remove from the original map
        Integer removed = tail.remove(null);
        assertEquals(99, removed);
        assertFalse(map.containsKey(null));
        assertEquals(3, map.size());
    }

    @Test
    void tailMapWithNonExistingKey_ReturnsEmptyOrFullView() {
        // GIVEN a key that is greater than any existing non‑null key but less than null
        // (e.g., "d" which is after "c" alphabetically)
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap("d");
        // THEN the view should contain only the null key because null is considered greater
        assertEquals(1, tail.size());
        assertTrue(tail.containsKey(null));
        assertNull(tail.keySet().iterator().next());
        // If we request a key that is larger than null (impossible), the view should be empty.
        // The API does not allow a key greater than null, so we simulate by using a custom comparator.
        // This test verifies that the implementation does not throw and simply returns an empty map.
        ConcurrentNavigableMapNullSafe<String, Integer> customMap = new ConcurrentNavigableMapNullSafe<>(Comparator.naturalOrder());
        customMap.put("x", 10);
        // null is still greatest, so tailMap("z") will contain only null (which we haven't added)
        ConcurrentNavigableMap<String, Integer> emptyTail = customMap.tailMap("z");
        assertTrue(emptyTail.isEmpty(), "Tail map should be empty when no keys are >= the fromKey");
    }

    @Test
    void tailMapIsLiveView_ModificationsReflectBothWays() {
        // WHEN we obtain a tail map starting at "b"
        NavigableMap<String, Integer> tail = map.tailMap("b");
        // AND we remove an entry via the original map
        map.remove("c");
        assertFalse(tail.containsKey("c"));
        assertEquals(2, tail.size());
        // AND we add a new entry via the tail view
        tail.put("e", 5);
        assertEquals(5, map.get("e"));
        assertTrue(map.containsKey("e"));
    }

    @Test
    void tailMap_NullKey_ThrowsNullPointerException() {
        // The map with Integer keys does not accept null as a key.
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = createIntegerMap();
        assertThrows(NullPointerException.class, () -> intMap.tailMap(null), "Calling tailMap(null) should throw NullPointerException");
    }

    @Test
    void tailMap_WrongKeyType_ThrowsClassCastException() {
        // Map expects Integer keys; providing a String should fail during comparison.
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = createIntegerMap();
        // Use a raw type cast to bypass compile‑time generic checking so the
        // ClassCastException is triggered at runtime.
        assertThrows(ClassCastException.class, () -> ((ConcurrentNavigableMap) intMap).tailMap("invalidKey"), "Supplying a String key to an Integer‑key map must throw ClassCastException");
    }

    @Test
    void tailMap_NullKey_ReturnsEmptyView() {
        // The map with Integer keys does not contain a null entry.
        // Requesting a tail map from null should simply return an empty view
        // (null is treated as the greatest key, but it is not present).
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = createIntegerMap();
        ConcurrentNavigableMap<Integer, String> tail = intMap.tailMap(null);
        assertTrue(tail.isEmpty(), "Tail map from null on a map without a null key should be empty");
    }

    @Test
    void tailMap_WrongKeyType_ThrowsClassCastExceptionOnOperation() {
        // Map expects Integer keys; providing a String should fail during a comparison
        // when an operation that requires ordering is performed.
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = createIntegerMap();
        // Obtain the view (no exception yet)
        ConcurrentNavigableMap<Integer, String> tail = ((ConcurrentNavigableMap) intMap).tailMap("invalidKey");
        // Any ordering operation (e.g., firstKey) should now throw ClassCastException
        assertThrows(ClassCastException.class, tail::firstKey, "Supplying a String key to an Integer‑key map must throw ClassCastException when accessed");
    }
}
