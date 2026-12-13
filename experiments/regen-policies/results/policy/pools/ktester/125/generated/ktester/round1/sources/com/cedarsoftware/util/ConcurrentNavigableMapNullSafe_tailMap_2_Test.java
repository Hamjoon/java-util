package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ConcurrentNavigableMap;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_tailMap_2_Test {

    /**
     * The map under test – created fresh for each test method.
     */
    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * Map with {@code String} keys – used by the original test cases.
     */
    private ConcurrentNavigableMapNullSafe<String, Integer> stringMap;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a map with a deterministic ordering (natural String order)
        // and a mixture of regular and null keys.
        stringMap = new ConcurrentNavigableMapNullSafe<>();
        stringMap.put("a", 1);
        stringMap.put("b", 2);
        stringMap.put("c", 3);
        // null is considered the greatest key
        stringMap.put(null, 100);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the map is cleared so that each test starts from a clean state.
        stringMap.clear();
    }

    /**
     * Helper that creates a {@code ConcurrentNavigableMapNullSafe<Integer,String>}
     * populated with the supplied entries.
     */
    private ConcurrentNavigableMapNullSafe<Integer, String> createIntegerMap(Map<Integer, String> entries) {
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        entries.forEach(map::put);
        return map;
    }

    private static Stream<Arguments> provideExistingKeyScenarios() {
        Map<Integer, String> data = new LinkedHashMap<>();
        data.put(1, "A");
        data.put(2, "B");
        data.put(3, "C");
        data.put(4, "D");
        return Stream.of(Arguments.of(2, data, List.of(2, 3, 4)));
    }

    @Test
    void tailMap_InclusiveFromExistingKey_ContainsKeyAndHigher() {
        // GIVEN a map with keys "a","b","c",null
        // WHEN we request a tailMap starting at "b"
        ConcurrentNavigableMap<String, Integer> tail = stringMap.tailMap("b");
        // THEN the view must contain "b", "c" and the null key, but not "a"
        assertEquals(3, tail.size(), "Tail map size should be 3");
        assertTrue(tail.containsKey("b"));
        assertTrue(tail.containsKey("c"));
        assertTrue(tail.containsKey(null));
        assertFalse(tail.containsKey("a"));
        // Verify the values are the same as in the original map
        assertEquals(stringMap.get("b"), tail.get("b"));
        assertEquals(stringMap.get("c"), tail.get("c"));
        assertEquals(stringMap.get(null), tail.get(null));
    }

    @Test
    void tailMap_FromKeyGreaterThanAllNonNullKeys_IncludesOnlyNullKey() {
        // GIVEN a map where the greatest non‑null key is "c"
        // WHEN we request a tailMap starting at "d" (which is greater than "c")
        ConcurrentNavigableMap<String, Integer> tail = stringMap.tailMap("d");
        // THEN only the null key should be present because null is treated as the last key
        assertEquals(1, tail.size(), "Tail map should contain only the null entry");
        assertTrue(tail.containsKey(null));
        assertFalse(tail.containsKey("a"));
        assertFalse(tail.containsKey("b"));
        assertFalse(tail.containsKey("c"));
        assertFalse(tail.containsKey("d"));
    }

    @Test
    void tailMap_FromNullKey_ReturnsOnlyNullEntry() {
        // GIVEN a map that already contains a null key
        // WHEN we request a tailMap starting at null
        ConcurrentNavigableMap<String, Integer> tail = stringMap.tailMap(null);
        // THEN the view must contain exactly the null entry
        assertEquals(1, tail.size(), "Tail map from null should contain only the null entry");
        assertTrue(tail.containsKey(null));
        assertEquals(100, tail.get(null));
    }

    @Test
    void tailMap_ViewIsLive_ModificationsReflectInOriginalMap() {
        // GIVEN a tail view starting at "b"
        ConcurrentNavigableMap<String, Integer> tail = stringMap.tailMap("b");
        // WHEN we add a new entry through the view
        tail.put("e", 5);
        // THEN the original map must also contain the new entry
        assertTrue(stringMap.containsKey("e"));
        assertEquals(5, stringMap.get("e"));
        // AND the tail view must reflect the addition
        assertTrue(tail.containsKey("e"));
        assertEquals(5, tail.get("e"));
    }

    @Test
    void tailMap_OriginalMapModificationIsVisibleInView() {
        // GIVEN a tail view starting at "b"
        ConcurrentNavigableMap<String, Integer> tail = stringMap.tailMap("b");
        // WHEN we modify the original map (remove "c")
        stringMap.remove("c");
        // THEN the view must no longer contain "c"
        assertFalse(tail.containsKey("c"));
        assertEquals(2, tail.size(), "Tail view should now contain only 'b' and null");
    }

    @Test
    void tailMap_NullKeyNotPresent_ReturnsEmptyView() {
        // GIVEN a map without a null key
        stringMap.remove(null);
        assertFalse(stringMap.containsKey(null));
        // WHEN we request a tailMap from null
        ConcurrentNavigableMap<String, Integer> tail = stringMap.tailMap(null);
        // THEN the view is empty because there is no null entry and it is the greatest key
        assertTrue(tail.isEmpty(), "Tail map should be empty when null key is absent");
    }

    /**
     * 1. Empty map + null fromKey → empty view.
     */
    @Test
    void tailMap_NullFromKey_OnEmptyMap_ReturnsEmptyView() {
        ConcurrentNavigableMapNullSafe<String, Integer> empty = new ConcurrentNavigableMapNullSafe<>();
        ConcurrentNavigableMap<String, Integer> tail = empty.tailMap(null);
        assertTrue(tail.isEmpty(), "Tail map of an empty map should be empty even when fromKey is null");
    }

    /**
     * 2. Inclusive behaviour with an existing integer key.
     */
    @ParameterizedTest(name = "tailMap({0}) on map {1} expects keys {2}")
    @MethodSource("provideExistingKeyScenarios")
    void tailMap_InclusiveExistingKey_IntegerMap(Integer fromKey, Map<Integer, String> initialData, List<Integer> expectedKeys) {
        ConcurrentNavigableMapNullSafe<Integer, String> map = createIntegerMap(initialData);
        ConcurrentNavigableMap<Integer, String> tail = map.tailMap(fromKey);
        List<Integer> actual = new ArrayList<>(tail.keySet());
        assertEquals(expectedKeys, actual);
    }

    /**
     * 3. fromKey does not exist but lies between existing keys.
     */
    @Test
    void tailMap_NonExistingIntermediateKey_IntegerMap() {
        Map<Integer, String> data = new LinkedHashMap<>();
        data.put(1, "A");
        data.put(3, "B");
        data.put(5, "C");
        ConcurrentNavigableMapNullSafe<Integer, String> map = createIntegerMap(data);
        ConcurrentNavigableMap<Integer, String> tail = map.tailMap(2);
        List<Integer> actual = new ArrayList<>(tail.keySet());
        assertEquals(List.of(3, 5), actual);
    }

    /**
     * 4. fromKey greater than all keys → empty view.
     */
    @Test
    void tailMap_FromKeyGreaterThanAll_IntegerMap() {
        Map<Integer, String> data = new LinkedHashMap<>();
        data.put(1, "A");
        data.put(3, "B");
        data.put(5, "C");
        ConcurrentNavigableMapNullSafe<Integer, String> map = createIntegerMap(data);
        ConcurrentNavigableMap<Integer, String> tail = map.tailMap(10);
        assertTrue(tail.isEmpty(), "Tail map with fromKey larger than any key should be empty");
    }

    /**
     * 5. fromKey lower than all keys → full map.
     */
    @Test
    void tailMap_FromKeyLowerThanAll_IntegerMap() {
        Map<Integer, String> data = new LinkedHashMap<>();
        data.put(1, "A");
        data.put(3, "B");
        data.put(5, "C");
        ConcurrentNavigableMapNullSafe<Integer, String> map = createIntegerMap(data);
        ConcurrentNavigableMap<Integer, String> tail = map.tailMap(-5);
        List<Integer> actual = new ArrayList<>(tail.keySet());
        assertEquals(List.of(1, 3, 5), actual);
    }

    /**
     * 6. View reflects additions performed after the view was obtained.
     */
    @Test
    void tailMap_ViewReflectsSubsequentAdditions() {
        Map<Integer, String> data = new LinkedHashMap<>();
        data.put(1, "A");
        data.put(2, "B");
        data.put(3, "C");
        ConcurrentNavigableMapNullSafe<Integer, String> map = createIntegerMap(data);
        ConcurrentNavigableMap<Integer, String> tail = map.tailMap(2);
        // initial view contains 2 and 3
        assertEquals(List.of(2, 3), new ArrayList<>(tail.keySet()));
        // add a new entry via the original map
        map.put(4, "D");
        assertEquals(List.of(2, 3, 4), new ArrayList<>(tail.keySet()));
    }

    /**
     * 7. View reflects removals performed on the original map.
     */
    @Test
    void tailMap_ViewReflectsRemovals() {
        Map<Integer, String> data = new LinkedHashMap<>();
        data.put(1, "A");
        data.put(2, "B");
        data.put(3, "C");
        data.put(4, "D");
        ConcurrentNavigableMapNullSafe<Integer, String> map = createIntegerMap(data);
        ConcurrentNavigableMap<Integer, String> tail = map.tailMap(2);
        // remove keys 2 and 4 from the original map
        map.remove(2);
        map.remove(4);
        // expected remaining key in the view: only 3
        assertEquals(List.of(3), new ArrayList<>(tail.keySet()));
    }

    /**
     * 8. ClassCastException when the supplied fromKey type does not match the map's key type.
     */
    @Test
    void tailMap_KeyTypeMismatch_ThrowsClassCastException() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "A");
        map.put(2, "B");
        // Force a raw‑type call that passes a String where an Integer is expected
        assertThrows(ClassCastException.class, () -> map.tailMap((Integer) (Object) "stringKey"));
    }

    /**
     * 9. NullPointerException scenario.
     *
     * {@code ConcurrentNavigableMapNullSafe} masks null keys, therefore a
     * {@code NullPointerException} is **not** expected. This test asserts that the
     * call succeeds and returns an empty view when the map does not contain a
     * null entry.
     */
    @Test
    void tailMap_NullKey_NaturalOrdering_NoException() {
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "A");
        map.put(2, "B");
        // No null entry present
        ConcurrentNavigableMap<Integer, String> tail = map.tailMap(null);
        assertTrue(tail.isEmpty(), "When no null entry exists the tailMap(null) should be empty, not throw NPE");
    }
}
