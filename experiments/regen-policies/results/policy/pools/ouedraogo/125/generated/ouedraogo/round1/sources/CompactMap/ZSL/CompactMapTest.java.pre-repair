package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.*;
import java.lang.reflect.*;

public class CompactMapTest {

    /** Helper to invoke protected methods via reflection. */
    private Object invokeProtected(Object target, String methodName, Class<?>... paramTypes) throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target);
    }

    /** Helper to get the current LogicalValueType of a CompactMap. */
    private CompactMap.LogicalValueType getLogicalValueType(CompactMap<?,?> map) throws Exception {
        return (CompactMap.LogicalValueType) invokeProtected(map, "getLogicalValueType");
    }

    @Test
    public void testEmptyMapBasics() {
        CompactMap<String, String> map = new CompactMap<>();
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
        assertFalse(map.containsKey("anything"));
        assertFalse(map.containsValue("value"));
        assertNull(map.get("anything"));
        assertEquals("{}", map.toString()); // MapUtilities.mapToString produces {}
    }

    @Test
    public void testSingleEntryOptimizedStorage() throws Exception {
        CompactMap<String, String> map = new CompactMap<>();
        // default single value key is "id"
        map.put("id", "single");
        assertEquals(1, map.size());
        assertEquals("single", map.get("id"));
        assertTrue(map.containsKey("id"));
        assertTrue(map.containsValue("single"));
        // verify logical type is OBJECT (direct value)
        assertEquals(CompactMap.LogicalValueType.OBJECT, getLogicalValueType(map));

        // add a second entry – should transition to compact array (ARRAY)
        map.put("other", "second");
        assertEquals(2, map.size());
        assertEquals("single", map.get("id"));
        assertEquals("second", map.get("other"));
        assertEquals(CompactMap.LogicalValueType.ARRAY, getLogicalValueType(map));
    }

    @Test
    public void testCompactArrayOperations() throws Exception {
        CompactMap<Integer, String> map = new CompactMap<>();
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");
        map.put(4, "four");

        assertEquals(4, map.size());
        assertTrue(map.containsKey(3));
        assertTrue(map.containsValue("four"));
        assertEquals("two", map.get(2));

        // remove a key and verify size drops
        map.remove(2);
        assertEquals(3, map.size());
        assertFalse(map.containsKey(2));
        assertNull(map.get(2));

        // verify still in ARRAY state (size 3 is still array)
        assertEquals(CompactMap.LogicalValueType.ARRAY, getLogicalValueType(map));
    }

    @Test
    public void testTransitionToBackingMapAndBack() throws Exception {
        // Use a tiny compactSize to force transition quickly
        CompactMap<String, Integer> map = CompactMap.<String, Integer>builder()
                .compactSize(3)          // threshold = 3
                .build();

        // Add 3 entries – still ARRAY
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        assertEquals(3, map.size());
        assertEquals(CompactMap.LogicalValueType.ARRAY, getLogicalValueType(map));

        // Adding 4th entry forces transition to MAP
        map.put("d", 4);
        assertEquals(4, map.size());
        assertEquals(CompactMap.LogicalValueType.MAP, getLogicalValueType(map));

        // Remove entries until size equals compactSize again (3) – should transition back to ARRAY
        map.remove("a");
        assertEquals(3, map.size());
        assertEquals(CompactMap.LogicalValueType.ARRAY, getLogicalValueType(map));
    }

    @Test
    public void testCaseInsensitiveKeys() {
        CompactMap<String, String> map = CompactMap.<String, String>builder()
                .caseSensitive(false)
                .build();

        map.put("Key", "value");
        // Different case should be considered equal
        assertTrue(map.containsKey("key"));
        assertTrue(map.containsKey("KEY"));
        assertEquals("value", map.get("kEy"));
        // Overwrite using different case
        map.put("kEy", "new");
        assertEquals("new", map.get("KEY"));
        assertEquals(1, map.size());
    }

    @Test
    public void testSortedOrderIteration() {
        CompactMap<String, Integer> map = CompactMap.<String, Integer>builder()
                .sortedOrder()
                .build();

        map.put("b", 2);
        map.put("c", 3);
        map.put("a", 1);

        // Keys should be iterated in natural order: a, b, c
        List<String> keys = new ArrayList<>();
        for (String k : map.keySet()) {
            keys.add(k);
        }
        assertThat(keys, contains("a", "b", "c"));

        // Values should correspond to sorted keys
        List<Integer> values = new ArrayList<>();
        for (Integer v : map.values()) {
            values.add(v);
        }
        assertThat(values, contains(1, 2, 3));
    }

    @Test
    public void testIteratorsRemoveAndConcurrentModification() throws Exception {
        CompactMap<String, String> map = new CompactMap<>();
        map.put("x", "1");
        map.put("y", "2");
        map.put("z", "3");

        // Remove via iterator
        Iterator<String> keyIter = map.keySet().iterator();
        assertTrue(keyIter.hasNext());
        String first = keyIter.next();
        keyIter.remove(); // removes the entry for 'first'
        assertEquals(2, map.size());
        assertFalse(map.containsKey(first));

        // Ensure that modifying map after iterator creation causes CME
        Iterator<String> keyIter2 = map.keySet().iterator();
        map.put("new", "4"); // structural change
        try {
            keyIter2.hasNext();
            fail("Expected ConcurrentModificationException");
        } catch (ConcurrentModificationException e) {
            // expected
        }

        // Test entry iterator remove
        Iterator<Map.Entry<String, String>> entryIter = map.entrySet().iterator();
        assertTrue(entryIter.hasNext());
        Map.Entry<String, String> entry = entryIter.next();
        entryIter.remove();
        assertEquals(1, map.size());
        assertFalse(map.containsKey(entry.getKey()));
    }

    @Test
    public void testEqualsAndHashCodeConsistency() {
        CompactMap<String, Integer> map1 = new CompactMap<>();
        map1.put("a", 1);
        map1.put("b", 2);

        Map<String, Integer> map2 = new HashMap<>();
        map2.put("a", 1);
        map2.put("b", 2);

        assertTrue(map1.equals(map2));
        assertTrue(map2.equals(map1));
        assertEquals(map1.hashCode(), map2.hashCode());

        // Different content
        map2.put("c", 3);
        assertFalse(map1.equals(map2));
    }

    @Test
    public void testEntrySetContainsAndRemove() {
        CompactMap<String, String> map = new CompactMap<>();
        map.put("one", "1");
        map.put("two", "2");

        Set<Map.Entry<String, String>> entrySet = map.entrySet();

        // Build an entry that matches an existing mapping
        Map.Entry<String, String> matching = map.new CompactMapEntry("one", "1");
        assertTrue(entrySet.contains(matching));

        // Remove via entrySet.remove
        boolean removed = entrySet.remove(matching);
        assertTrue(removed);
        assertEquals(1, map.size());
        assertFalse(map.containsKey("one"));
    }

    @Test
    public void testValuesCollectionRemoval() {
        CompactMap<String, String> map = new CompactMap<>();
        map.put("a", "alpha");
        map.put("b", "beta");
        map.put("c", "gamma");

        Collection<String> values = map.values();
        assertTrue(values.contains("beta"));
        assertTrue(values.remove("beta"));
        assertEquals(2, map.size());
        assertFalse(map.containsValue("beta"));
        // Removing a non‑existent value returns false
        assertFalse(values.remove("delta"));
    }

    @Test
    public void testPutAllAndClear() {
        Map<String, Integer> source = new HashMap<>();
        source.put("x", 10);
        source.put("y", 20);

        CompactMap<String, Integer> map = new CompactMap<>();
        map.putAll(source);
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(10), map.get("x"));
        assertEquals(Integer.valueOf(20), map.get("y"));

        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertFalse(map.containsKey("x"));
    }

    @Test
    public void testCompactMapEntrySetAndEquality() {
        CompactMap<String, String> map = new CompactMap<>();
        map.put("k", "v");
        Set<Map.Entry<String, String>> es = map.entrySet();

        // The entry set should contain a CompactMapEntry with the same key/value
        Map.Entry<String, String> e = es.iterator().next();
        assertEquals("k", e.getKey());
        assertEquals("v", e.getValue());

        // Changing the value via setValue should propagate to the map
        e.setValue("newV");
        assertEquals("newV", map.get("k"));
        assertEquals(1, map.size());

        // Equality of entries should be case‑sensitive by default
        CompactMap<String, String> map2 = new CompactMap<>();
        map2.put("K", "newV");
        assertFalse(map.equals(map2));
    }

    @Test
    public void testBuilderWithSourceMapAndInsertionOrder() {
        Map<String, Integer> source = new LinkedHashMap<>();
        source.put("first", 1);
        source.put("second", 2);
        source.put("third", 3);

        CompactMap<String, Integer> map = CompactMap.<String, Integer>builder()
                .insertionOrder()
                .sourceMap(source)
                .build();

        // Verify that iteration respects insertion order
        List<String> keys = new ArrayList<>();
        for (String k : map.keySet()) {
            keys.add(k);
        }
        assertThat(keys, contains("first", "second", "third"));
    }

    @Test
    public void testCompactMapComparatorBehaviour() {
        CompactMap.CompactMapComparator cmp = new CompactMap.CompactMapComparator(true, false);
        // case‑insensitive comparison
        assertEquals(0, cmp.compare("ABC", "abc"));
        // reverse order
        CompactMap.CompactMapComparator revCmp = new CompactMap.CompactMapComparator(false, true);
        assertTrue(revCmp.compare("a", "b") > 0);
        // null handling
        assertTrue(cmp.compare(null, "x") > 0);
        assertTrue(cmp.compare("x", null) < 0);
        assertEquals(0, cmp.compare(null, null));
    }
}
