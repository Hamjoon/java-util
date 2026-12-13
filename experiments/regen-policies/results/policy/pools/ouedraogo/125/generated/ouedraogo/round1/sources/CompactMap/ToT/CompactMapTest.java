package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CompactMapTest {

    private static final String SINGLE_KEY = "id";

    /** Helper to read the private `val` field via reflection. */
    private Object getInternalVal(CompactMap<?, ?> map) throws Exception {
        java.lang.reflect.Field f = CompactMap.class.getDeclaredField("val");
        f.setAccessible(true);
        return f.get(map);
    }

    /** Helper to create a map with a tiny compactSize to force transitions quickly. */
    private CompactMap<String, Integer> tinyCompactMap() {
        return CompactMap.<String, Integer>builder()
                .compactSize(2)          // transition after 2 entries
                .build();
    }

    /** 1. Verify default empty map behavior. */
    @Test
    public void testEmptyMapBasics() {
        CompactMap<String, Integer> map = new CompactMap<>();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertNull(map.get("anything"));
        assertFalse(map.containsKey("anything"));
        assertFalse(map.containsValue(123));
        assertEquals("{}", map.toString());
    }

    /** 2. Verify optimized single‑value storage for the default single key. */
    @Test
    public void testSingleValueOptimizedStorage() throws Exception {
        CompactMap<String, String> map = new CompactMap<>();
        // Use the default single value key ("id")
        map.put(SINGLE_KEY, "single");
        assertEquals(1, map.size());
        assertFalse(map.isEmpty());
        assertEquals("single", map.get(SINGLE_KEY));
        assertTrue(map.containsKey(SINGLE_KEY));
        assertTrue(map.containsValue("single"));
        // Internal representation should be the raw value, not an entry object
        Object internal = getInternalVal(map);
        assertTrue(internal instanceof String);
        assertEquals("single", internal);
        // EntrySet must contain a CompactMapEntry with correct hashCode
        Set<Map.Entry<String, String>> entries = map.entrySet();
        assertEquals(1, entries.size());
        Map.Entry<String, String> entry = entries.iterator().next();
        assertTrue(entry instanceof CompactMap.CompactMapEntry);
        assertEquals(SINGLE_KEY, entry.getKey());
        assertEquals("single", entry.getValue());
        // hashCode must match entry's hashCode
        int expectedHash = entry.hashCode();
        assertEquals(expectedHash, map.hashCode());
    }

    /** 3. Transition from single entry to compact array when a second entry is added. */
    @Test
    public void testSingleToArrayTransition() throws Exception {
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put(SINGLE_KEY, 1);
        map.put("second", 2);
        assertEquals(2, map.size());
        assertTrue(map.containsKey(SINGLE_KEY));
        assertTrue(map.containsKey("second"));
        // Internal representation should now be an Object[]
        Object internal = getInternalVal(map);
        assertTrue(internal instanceof Object[]);
        Object[] arr = (Object[]) internal;
        // Verify array contains both pairs (order may be insertion order)
        List<Object> list = Arrays.asList(arr);
        assertThat(list, hasItems(SINGLE_KEY, 1, "second", 2));
    }

    /** 4. Transition from compact array to backing map when size exceeds compactSize. */
    @Test
    public void testArrayToMapTransition() throws Exception {
        CompactMap<String, Integer> map = tinyCompactMap(); // compactSize = 2
        map.put("a", 1);
        map.put("b", 2); // still array
        Object internal = getInternalVal(map);
        assertTrue(internal instanceof Object[]);
        // Adding third entry forces transition to Map
        map.put("c", 3);
        internal = getInternalVal(map);
        assertTrue(internal instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Integer> backing = (Map<String, Integer>) internal;
        assertEquals(3, backing.size());
        assertTrue(backing.containsKey("c"));
    }

    /** 5. Case‑insensitive key handling via builder. */
    @Test
    public void testCaseInsensitiveKeys() {
        CompactMap<String, String> map = CompactMap.<String, String>builder()
                .caseSensitive(false)
                .build();
        map.put("Key", "value1");
        // Different case should be considered the same key
        assertEquals("value1", map.get("key"));
        assertTrue(map.containsKey("KEY"));
        // Overwrite with different case
        map.put("kEy", "value2");
        assertEquals(1, map.size());
        assertEquals("value2", map.get("KEY"));
    }

    /** 6. Sorted ordering – keys must be returned in natural order. */
    @Test
    public void testSortedOrdering() {
        CompactMap<Integer, String> map = CompactMap.<Integer, String>builder()
                .sortedOrder()
                .compactSize(5) // keep in array for easier inspection
                .build();
        map.put(30, "thirty");
        map.put(10, "ten");
        map.put(20, "twenty");
        // Verify iteration order of keys is sorted
        Iterator<Integer> it = map.keySet().iterator();
        assertEquals(Integer.valueOf(10), it.next());
        assertEquals(Integer.valueOf(20), it.next());
        assertEquals(Integer.valueOf(30), it.next());
        // Verify entrySet order as well
        Iterator<Map.Entry<Integer, String>> eit = map.entrySet().iterator();
        assertEquals(Integer.valueOf(10), eit.next().getKey());
        assertEquals(Integer.valueOf(20), eit.next().getKey());
        assertEquals(Integer.valueOf(30), eit.next().getKey());
    }

    /** 7. Reverse ordering – keys are returned in descending order. */
    @Test
    public void testReverseOrdering() {
        CompactMap<Integer, String> map = CompactMap.<Integer, String>builder()
                .reverseOrder()
                .compactSize(5)
                .build();
        map.put(1, "one");
        map.put(3, "three");
        map.put(2, "two");
        Iterator<Integer> it = map.keySet().iterator();
        assertEquals(Integer.valueOf(3), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(1), it.next());
    }

    /** 8. Insertion ordering – iteration respects insertion sequence. */
    @Test
    public void testInsertionOrdering() {
        CompactMap<String, Integer> map = CompactMap.<String, Integer>builder()
                .insertionOrder()
                .compactSize(5)
                .build();
        map.put("first", 1);
        map.put("second", 2);
        map.put("third", 3);
        Iterator<String> it = map.keySet().iterator();
        assertEquals("first", it.next());
        assertEquals("second", it.next());
        assertEquals("third", it.next());
    }

    /** 9. Removing one entry from a two‑element array should transition back to single entry. */
    @Test
    public void testRemovalFromArrayToSingle() throws Exception {
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        // Ensure we are in ARRAY state
        assertTrue(getInternalVal(map) instanceof Object[]);
        // Remove one key
        Integer removed = map.remove("a");
        assertEquals(Integer.valueOf(1), removed);
        assertEquals(1, map.size());
        // Now should be SINGLE state (either OBJECT or ENTRY)
        Object internal = getInternalVal(map);
        assertFalse(internal instanceof Object[]);
        assertFalse(internal instanceof Map);
        // The remaining key/value should be accessible
        assertEquals(Integer.valueOf(2), map.get("b"));
    }

    /** 10. Removing from a map back to array when size reaches compactSize. */
    @Test
    public void testRemovalFromMapToArray() throws Exception {
        CompactMap<String, Integer> map = tinyCompactMap(); // compactSize = 2
        map.put("x", 1);
        map.put("y", 2);
        map.put("z", 3); // now in MAP state
        assertTrue(getInternalVal(map) instanceof Map);
        // Remove one entry; size becomes 2 which equals compactSize, should transition to ARRAY
        map.remove("z");
        assertEquals(2, map.size());
        Object internal = getInternalVal(map);
        assertTrue(internal instanceof Object[]);
        // Verify remaining entries are correct
        assertEquals(Integer.valueOf(1), map.get("x"));
        assertEquals(Integer.valueOf(2), map.get("y"));
    }

    /** 11. Equality and hashCode against a standard HashMap. */
    @Test
    public void testEqualsAndHashCode() {
        Map<String, Integer> std = new HashMap<>();
        std.put("one", 1);
        std.put("two", 2);
        CompactMap<String, Integer> cmap = new CompactMap<>();
        cmap.put("one", 1);
        cmap.put("two", 2);
        assertTrue(cmap.equals(std));
        assertTrue(std.equals(cmap));
        assertEquals(std.hashCode(), cmap.hashCode());
        // Changing cmap should break equality
        cmap.put("three", 3);
        assertFalse(cmap.equals(std));
    }

    /** 12. Iterator fail‑fast behavior. */
    @Test(expected = ConcurrentModificationException.class)
    public void testIteratorFailFast() {
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        Iterator<String> it = map.keySet().iterator();
        assertTrue(it.hasNext());
        map.put("c", 3); // structural modification
        it.next(); // should throw CME
    }

    /** 13. CompactMapComparator respects case‑insensitivity and reverse flag. */
    @Test
    public void testCompactMapComparator() {
        CompactMap.CompactMapComparator ci = new CompactMap.CompactMapComparator(true, false);
        // Case‑insensitive comparison
        assertEquals(0, ci.compare("abc", "ABC"));
        assertTrue(ci.compare("a", "b") < 0);
        // Reverse flag
        CompactMap.CompactMapComparator rev = new CompactMap.CompactMapComparator(false, true);
        assertTrue(rev.compare(5, 3) < 0); // reverse of natural order
        // Null handling (nulls always last)
        assertTrue(ci.compare(null, "x") > 0);
        assertTrue(ci.compare("x", null) < 0);
        assertEquals(0, ci.compare(null, null));
    }

    /** 14. Verify that putAll respects compactSize and transitions correctly. */
    @Test
    public void testPutAllTransitions() throws Exception {
        CompactMap<String, Integer> map = tinyCompactMap(); // compactSize = 2
        Map<String, Integer> source = new LinkedHashMap<>();
        source.put("a", 1);
        source.put("b", 2);
        source.put("c", 3);
        map.putAll(source);
        // After putAll we should be in MAP state because size > compactSize
        Object internal = getInternalVal(map);
        assertTrue(internal instanceof Map);
        assertEquals(3, map.size());
        // Order should be insertion order because underlying map is LinkedHashMap (default for insertion)
        Iterator<String> it = map.keySet().iterator();
        assertEquals("a", it.next());
        assertEquals("b", it.next());
        assertEquals("c", it.next());
    }

    /** 15. Verify that removing a non‑existent key returns null and does not change size. */
    @Test
    public void testRemoveNonExistentKey() {
        CompactMap<String, String> map = new CompactMap<>();
        map.put("k1", "v1");
        int before = map.size();
        assertNull(map.remove("missing"));
        assertEquals(before, map.size());
    }

    /** 16. Verify that clear resets the map to EMPTY state. */
    @Test
    public void testClearResetsToEmpty() throws Exception {
        CompactMap<String, String> map = new CompactMap<>();
        map.put("x", "y");
        map.put("a", "b");
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertTrue(getInternalVal(map) == CompactMap.EMPTY_MAP);
    }

    /** 17. Verify entrySet.contains works with equivalent Map.Entry objects. */
    @Test
    public void testEntrySetContains() {
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        Map.Entry<String, Integer> entry = new AbstractMap.SimpleEntry<>("one", 1);
        assertTrue(map.entrySet().contains(entry));
        // Different value should not be contained
        Map.Entry<String, Integer> diff = new AbstractMap.SimpleEntry<>("one", 2);
        assertFalse(map.entrySet().contains(diff));
    }

    /** 18. Verify that retainAll on entrySet removes only matching entries. */
    @Test
    public void testEntrySetRetainAll() {
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        Set<Map.Entry<String, Integer>> retain = new HashSet<>();
        retain.add(new AbstractMap.SimpleEntry<>("b", 2));
        retain.add(new AbstractMap.SimpleEntry<>("c", 99)); // mismatched value
        map.entrySet().retainAll(retain);
        assertEquals(1, map.size());
        assertTrue(map.containsKey("b"));
        assertFalse(map.containsKey("a"));
        assertFalse(map.containsKey("c"));
    }

    /** 19. Verify CompactKeyIterator, CompactValueIterator, and CompactEntryIterator work across states. */
    @Test
    public void testAllIteratorsAcrossStates() throws Exception {
        // Start empty
        CompactMap<String, Integer> map = new CompactMap<>();
        assertFalse(new CompactMap.CompactKeyIterator().hasNext());
        // Single entry
        map.put(SINGLE_KEY, 42);
        Iterator<String> keyIt = map.keySet().iterator();
        Iterator<Integer> valIt = map.values().iterator();
        Iterator<Map.Entry<String, Integer>> entryIt = map.entrySet().iterator();
        assertTrue(keyIt.hasNext());
        assertEquals(SINGLE_KEY, keyIt.next());
        assertTrue(valIt.hasNext());
        assertEquals(Integer.valueOf(42), valIt.next());
        assertTrue(entryIt.hasNext());
        Map.Entry<String, Integer> e = entryIt.next();
        assertEquals(SINGLE_KEY, e.getKey());
        assertEquals(Integer.valueOf(42), e.getValue());
        // Transition to array
        map.put("second", 2);
        keyIt = map.keySet().iterator();
        List<String> keys = new ArrayList<>();
        while (keyIt.hasNext()) keys.add(keyIt.next());
        assertThat(keys, containsInAnyOrder(SINGLE_KEY, "second"));
        // Transition to map
        map = tinyCompactMap();
        map.put("x", 1);
        map.put("y", 2);
        map.put("z", 3); // now MAP state
        keyIt = map.keySet().iterator();
        keys.clear();
        while (keyIt.hasNext()) keys.add(keyIt.next());
        assertThat(keys, containsInAnyOrder("x", "y", "z"));
    }

    /** 20. Verify that builder with sourceMap copies entries correctly. */
    @Test
    public void testBuilderSourceMap() {
        Map<String, Integer> src = new LinkedHashMap<>();
        src.put("one", 1);
        src.put("two", 2);
        CompactMap<String, Integer> map = CompactMap.<String, Integer>builder()
                .sourceMap(src)
                .build();
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        // Ensure insertion order is preserved because source is a LinkedHashMap
        Iterator<String> it = map.keySet().iterator();
        assertEquals("one", it.next());
        assertEquals("two", it.next());
    }
}
