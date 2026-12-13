package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.CompactMap.Builder;
import com.cedarsoftware.util.CompactMap.CompactMapEntry;
import com.cedarsoftware.util.CompactMap.CompactMapComparator;
import com.cedarsoftware.util.CompactMap.LogicalValueType;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class CompactMapTest {

    /* -------------------------------------------------------------
     * Helper to build a CompactMap with a small compactSize so we
     * can trigger state transitions quickly.
     * ------------------------------------------------------------- */
    private <K, V> CompactMap<K, V> buildMap(int compactSize,
                                            boolean caseSensitive,
                                            String ordering,
                                            Class<? extends Map> mapType) {
        Builder<K, V> b = CompactMap.builder()
                .compactSize(compactSize)
                .caseSensitive(caseSensitive)
                .mapType(mapType);
        switch (ordering) {
            case CompactMap.SORTED:
                b.sortedOrder();
                break;
            case CompactMap.REVERSE:
                b.reverseOrder();
                break;
            case CompactMap.INSERTION:
                b.insertionOrder();
                break;
            default:
                b.noOrder();
        }
        return b.build();
    }

    /* -------------------------------------------------------------
     * 1. Empty map basic properties
     * ------------------------------------------------------------- */
    @Test
    public void testEmptyMap() {
        CompactMap<String, Integer> map = new CompactMap<>();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertNull(map.get("any"));
        assertFalse(map.containsKey("any"));
        assertFalse(map.containsValue(42));
        assertEquals(LogicalValueType.EMPTY, map.getLogicalValueType());
        assertEquals(Collections.emptyMap(), map.getConfig());
    }

    /* -------------------------------------------------------------
     * 2. Single entry stored as optimized OBJECT (key = singleValueKey)
     * ------------------------------------------------------------- */
    @Test
    public void testSingleObjectStorage() {
        CompactMap<String, String> map = new CompactMap<>();
        // default singleValueKey is "id"
        map.put("id", "theValue");
        assertEquals(1, map.size());
        assertEquals("theValue", map.get("id"));
        assertTrue(map.containsKey("id"));
        assertTrue(map.containsValue("theValue"));
        assertEquals(LogicalValueType.OBJECT, map.getLogicalValueType());

        // replace the value, ensure the same storage type remains OBJECT
        map.put("id", "newValue");
        assertEquals("newValue", map.get("id"));
        assertEquals(LogicalValueType.OBJECT, map.getLogicalValueType());
    }

    /* -------------------------------------------------------------
     * 3. Single entry stored as ENTRY (key != singleValueKey)
     * ------------------------------------------------------------- */
    @Test
    public void testSingleEntryStorage() {
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("foo", 123);
        assertEquals(1, map.size());
        assertEquals(Integer.valueOf(123), map.get("foo"));
        assertTrue(map.containsKey("foo"));
        assertEquals(LogicalValueType.ENTRY, map.getLogicalValueType());

        // verify entry semantics via entrySet
        Set<Map.Entry<String, Integer>> es = map.entrySet();
        assertEquals(1, es.size());
        Map.Entry<String, Integer> e = es.iterator().next();
        assertEquals("foo", e.getKey());
        assertEquals(Integer.valueOf(123), e.getValue());

        // test setValue updates the map
        Integer old = e.setValue(456);
        assertEquals(Integer.valueOf(123), old);
        assertEquals(Integer.valueOf(456), map.get("foo"));
    }

    /* -------------------------------------------------------------
     * 4. Transition from ENTRY to ARRAY when a second entry is added
     * ------------------------------------------------------------- */
    @Test
    public void testTransitionToArray() {
        CompactMap<String, String> map = new CompactMap<>();
        map.put("foo", "bar");            // ENTRY state
        map.put("baz", "qux");            // should become ARRAY
        assertEquals(2, map.size());
        assertEquals(LogicalValueType.ARRAY, map.getLogicalValueType());
        assertEquals("bar", map.get("foo"));
        assertEquals("qux", map.get("baz"));
    }

    /* -------------------------------------------------------------
     * 5. Sorted order, case‑insensitive, compactSize=5
     * ------------------------------------------------------------- */
    @Test
    public void testSortedCaseInsensitive() {
        CompactMap<String, Integer> map = buildMap(5, false, CompactMap.SORTED, HashMap.class);
        map.put("b", 2);
        map.put("A", 1);
        map.put("c", 3);

        // Keys should be sorted ignoring case: A, b, c
        List<String> keys = new ArrayList<>(map.keySet());
        assertEquals(Arrays.asList("A", "b", "c"), keys);

        // Verify comparator works directly
        CompactMapComparator comp = new CompactMapComparator(true, false);
        assertTrue(comp.compare("a", "B") < 0);
        assertTrue(comp.compare("Z", "z") == 0);
    }

    /* -------------------------------------------------------------
     * 6. Reverse order (sorted descending)
     * ------------------------------------------------------------- */
    @Test
    public void testReverseOrder() {
        CompactMap<String, Integer> map = buildMap(5, true, CompactMap.REVERSE, HashMap.class);
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        List<String> keys = new ArrayList<>(map.keySet());
        assertEquals(Arrays.asList("c", "b", "a"), keys);
    }

    /* -------------------------------------------------------------
     * 7. Insertion order
     * ------------------------------------------------------------- */
    @Test
    public void testInsertionOrder() {
        CompactMap<String, Integer> map = buildMap(5, true, CompactMap.INSERTION, HashMap.class);
        map.put("first", 1);
        map.put("second", 2);
        map.put("third", 3);

        List<String> keys = new ArrayList<>(map.keySet());
        assertEquals(Arrays.asList("first", "second", "third"), keys);
    }

    /* -------------------------------------------------------------
     * 8. Removal from ARRAY back to single entry (OBJECT)
     * ------------------------------------------------------------- */
    @Test
    public void testArrayToSingleObjectAfterRemove() {
        CompactMap<String, String> map = new CompactMap<>();
        map.put("id", "one");   // OBJECT
        map.put("other", "two"); // ARRAY (size=2)
        assertEquals(LogicalValueType.ARRAY, map.getLogicalValueType());

        // Remove the non‑single key entry
        map.remove("other");
        assertEquals(1, map.size());
        assertEquals(LogicalValueType.OBJECT, map.getLogicalValueType());
        assertEquals("one", map.get("id"));
    }

    /* -------------------------------------------------------------
     * 9. Transition from MAP back to ARRAY when size == compactSize
     * ------------------------------------------------------------- */
    @Test
    public void testMapToArrayTransition() {
        // compactSize = 3, after 4 entries we are in MAP state
        CompactMap<String, Integer> map = buildMap(3, true, CompactMap.UNORDERED, HashMap.class);
        map.put("k1", 1);
        map.put("k2", 2);
        map.put("k3", 3);
        map.put("k4", 4); // should have switched to MAP
        assertEquals(LogicalValueType.MAP, map.getLogicalValueType());

        // Remove one entry; size becomes 3 == compactSize, should revert to ARRAY
        map.remove("k4");
        assertEquals(3, map.size());
        assertEquals(LogicalValueType.ARRAY, map.getLogicalValueType());

        // Verify contents are still correct
        assertEquals(Integer.valueOf(1), map.get("k1"));
        assertEquals(Integer.valueOf(2), map.get("k2"));
        assertEquals(Integer.valueOf(3), map.get("k3"));
    }

    /* -------------------------------------------------------------
     * 10. Iterator behavior (keys, values, entries) and concurrent modification
     * ------------------------------------------------------------- */
    @Test
    public void testIteratorsAndConcurrentModification() {
        CompactMap<String, Integer> map = buildMap(5, true, CompactMap.INSERTION, HashMap.class);
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // --- Key iterator ---
        Iterator<String> keyIter = map.keySet().iterator();
        assertTrue(keyIter.hasNext());
        assertEquals("a", keyIter.next());
        keyIter.remove(); // remove "a"
        assertEquals(2, map.size());
        assertFalse(map.containsKey("a"));

        // --- Value iterator ---
        Iterator<Integer> valIter = map.values().iterator();
        List<Integer> vals = new ArrayList<>();
        while (valIter.hasNext()) {
            vals.add(valIter.next());
        }
        Collections.sort(vals);
        assertEquals(Arrays.asList(2, 3), vals);

        // --- Entry iterator with concurrent modification detection ---
        Iterator<Map.Entry<String, Integer>> entryIter = map.entrySet().iterator();
        assertTrue(entryIter.hasNext());
        entryIter.next(); // advance to first entry

        // modify map directly
        map.put("d", 4);
        try {
            entryIter.next(); // should detect modification
            fail("Expected ConcurrentModificationException");
        } catch (ConcurrentModificationException ignored) {
        }
    }

    /* -------------------------------------------------------------
     * 11. equals() and hashCode() consistency with standard maps
     * ------------------------------------------------------------- */
    @Test
    public void testEqualsAndHashCode() {
        CompactMap<String, Integer> cMap = new CompactMap<>();
        cMap.put("x", 10);
        cMap.put("y", 20);

        Map<String, Integer> stdMap = new HashMap<>();
        stdMap.put("x", 10);
        stdMap.put("y", 20);

        assertEquals(stdMap, cMap);
        assertEquals(cMap, stdMap);
        assertEquals(stdMap.hashCode(), cMap.hashCode());

        // change one value
        cMap.put("y", 30);
        assertNotEquals(stdMap, cMap);
    }

    /* -------------------------------------------------------------
     * 12. getConfig returns expected defaults
     * ------------------------------------------------------------- */
    @Test
    public void testDefaultConfig() {
        CompactMap<String, String> map = new CompactMap<>();
        Map<String, Object> cfg = map.getConfig();

        assertEquals(CompactMap.DEFAULT_COMPACT_SIZE, cfg.get(CompactMap.COMPACT_SIZE));
        assertTrue((Boolean) cfg.get(CompactMap.CASE_SENSITIVE));
        assertEquals(CompactMap.UNORDERED, cfg.get(CompactMap.ORDERING));
        assertEquals(CompactMap.DEFAULT_SINGLE_KEY, cfg.get(CompactMap.SINGLE_KEY));
        assertEquals(CompactMap.DEFAULT_MAP_TYPE, cfg.get(CompactMap.MAP_TYPE));
    }

    /* -------------------------------------------------------------
     * 13. withConfig creates a new map with same entries and altered config
     * ------------------------------------------------------------- */
    @Test
    public void testWithConfigChangesMapType() {
        CompactMap<String, Integer> original = buildMap(5, true, CompactMap.UNORDERED, HashMap.class);
        original.put("a", 1);
        original.put("b", 2);

        Map<String, Object> newCfg = new HashMap<>(original.getConfig());
        newCfg.put(CompactMap.MAP_TYPE, LinkedHashMap.class);
        newCfg.put(CompactMap.ORDERING, CompactMap.INSERTION);

        CompactMap<String, Integer> copied = original.withConfig(newCfg);
        assertEquals(2, copied.size());
        assertEquals(Integer.valueOf(1), copied.get("a"));
        assertEquals(Integer.valueOf(2), copied.get("b"));
        assertEquals(LinkedHashMap.class, copied.getNewMap().getClass());
    }

    /* -------------------------------------------------------------
     * 14. CompactMapComparator corner cases (nulls, reverse, case‑insensitivity)
     * ------------------------------------------------------------- */
    @Test
    public void testCompactMapComparator() {
        CompactMapComparator comp = new CompactMapComparator(false, false);
        // null handling
        assertTrue(comp.compare(null, "a") > 0);
        assertTrue(comp.compare("a", null) < 0);
        assertEquals(0, comp.compare(null, null));

        // normal Comparable
        assertTrue(comp.compare(1, 2) < 0);
        assertTrue(comp.compare(2, 1) > 0);

        // reverse order
        CompactMapComparator rev = new CompactMapComparator(false, true);
        assertTrue(rev.compare(1, 2) > 0);
        assertTrue(rev.compare(2, 1) < 0);

        // case‑insensitive
        CompactMapComparator ci = new CompactMapComparator(true, false);
        assertEquals(0, ci.compare("abc", "ABC"));
        assertTrue(ci.compare("a", "B") < 0);
    }
}
