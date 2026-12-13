package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CompactMapTest {

    /**
     * A CompactMap with a very small compactSize so we can easily trigger the
     * internal state changes (empty → single → array → map).
     */
    private static class SmallCompactMap extends CompactMap<String, String> {
        @Override
        protected int compactSize() { return 3; } // small threshold

        @Override
        protected Map<String, String> getNewMap() {
            // Return a SortedMap to also test copy‑iterator paths
            return new TreeMap<>();
        }

        // expose protected helpers for testing
        public LogicalValueType getLogicalValueTypePublic() {
            return super.getLogicalValueType();
        }
    }

    @Test
    public void testEmptyMapBehavior() {
        SmallCompactMap map = new SmallCompactMap();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertNull(map.get("any"));
        assertFalse(map.containsKey("any"));
        assertFalse(map.containsValue("any"));
        assertEquals(0, map.hashCode());
        assertEquals("{}", map.toString());

        Map<String, String> other = new HashMap<>();
        assertTrue(map.equals(other));
        other.put("a", "b");
        assertFalse(map.equals(other));
    }

    @Test
    public void testSingleEntryWithDefaultKey() {
        SmallCompactMap map = new SmallCompactMap();
        // The default single‑value key is "key"
        assertNull(map.put("key", "value1"));
        assertEquals(1, map.size());
        assertEquals("value1", map.get("key"));
        assertTrue(map.containsKey("key"));
        assertTrue(map.containsValue("value1"));
        assertEquals(CompactMap.LogicalValueType.OBJECT, map.getLogicalValueTypePublic());

        // Overwrite same key
        assertEquals("value1", map.put("key", "value2"));
        assertEquals("value2", map.get("key"));
        assertEquals(CompactMap.LogicalValueType.OBJECT, map.getLogicalValueTypePublic());

        // Remove
        assertEquals("value2", map.remove("key"));
        assertTrue(map.isEmpty());
        assertEquals(CompactMap.LogicalValueType.EMPTY, map.getLogicalValueTypePublic());
    }

    @Test
    public void testSingleEntryWithDifferentKey() {
        SmallCompactMap map = new SmallCompactMap();
        assertNull(map.put("foo", "bar"));
        assertEquals(1, map.size());
        assertEquals("bar", map.get("foo"));
        assertTrue(map.containsKey("foo"));
        assertEquals(CompactMap.LogicalValueType.ENTRY, map.getLogicalValueTypePublic());

        // test CompactMapEntry behavior
        CompactMap<String, String>.CompactMapEntry entry = (CompactMap<String, String>.CompactMapEntry) map.entrySet().iterator().next();
        assertEquals("foo", entry.getKey());
        assertEquals("bar", entry.getValue());

        // setValue should update the map
        entry.setValue("newBar");
        assertEquals("newBar", map.get("foo"));
        assertEquals(CompactMap.LogicalValueType.ENTRY, map.getLogicalValueTypePublic());
    }

    @Test
    public void testTransitionToArrayAndBack() {
        SmallCompactMap map = new SmallCompactMap();
        // start with one entry
        map.put("a", "1");
        assertEquals(CompactMap.LogicalValueType.OBJECT, map.getLogicalValueTypePublic());

        // add second entry → array
        map.put("b", "2");
        assertEquals(2, map.size());
        assertEquals(CompactMap.LogicalValueType.ARRAY, map.getLogicalValueTypePublic());
        assertTrue(map.containsKey("a"));
        assertTrue(map.containsKey("b"));

        // add third entry (still array, because compactSize == 3)
        map.put("c", "3");
        assertEquals(3, map.size());
        assertEquals(CompactMap.LogicalValueType.ARRAY, map.getLogicalValueTypePublic());

        // remove one entry → should shrink back to array of size 2
        assertEquals("2", map.remove("b"));
        assertEquals(2, map.size());
        assertEquals(CompactMap.LogicalValueType.ARRAY, map.getLogicalValueTypePublic());

        // remove another entry → should shrink to single entry (OBJECT)
        assertEquals("1", map.remove("a"));
        assertEquals(1, map.size());
        assertEquals(CompactMap.LogicalValueType.OBJECT, map.getLogicalValueTypePublic());

        // finally remove last entry → empty
        assertEquals("3", map.remove("c"));
        assertTrue(map.isEmpty());
        assertEquals(CompactMap.LogicalValueType.EMPTY, map.getLogicalValueTypePublic());
    }

    @Test
    public void testTransitionToMapAndBack() {
        SmallCompactMap map = new SmallCompactMap();
        // Fill up to compactSize (3) using array representation
        map.put("k1", "v1");
        map.put("k2", "v2");
        map.put("k3", "v3");
        assertEquals(CompactMap.LogicalValueType.ARRAY, map.getLogicalValueTypePublic());

        // Adding the fourth entry forces conversion to a Map (TreeMap)
        map.put("k4", "v4");
        assertEquals(4, map.size());
        assertEquals(CompactMap.LogicalValueType.MAP, map.getLogicalValueTypePublic());

        // Verify map semantics
        assertTrue(map.containsKey("k2"));
        assertEquals("v2", map.get("k2"));

        // Remove entries until size == compactSize (3) → should switch back to array
        assertEquals("v4", map.remove("k4"));
        assertEquals(3, map.size());
        assertEquals(CompactMap.LogicalValueType.ARRAY, map.getLogicalValueTypePublic());

        // Ensure data is still correct after the back‑and‑forth conversion
        assertEquals("v1", map.get("k1"));
        assertEquals("v2", map.get("k2"));
        assertEquals("v3", map.get("k3"));
    }

    @Test
    public void testKeySetIteratorRemoveAndConcurrentModification() {
        SmallCompactMap map = new SmallCompactMap();
        map.put("x", "1");
        map.put("y", "2");
        map.put("z", "3");

        Iterator<String> it = map.keySet().iterator();
        assertTrue(it.hasNext());
        String first = it.next();
        assertNotNull(first);
        it.remove(); // remove via iterator
        assertEquals(2, map.size());
        assertFalse(map.containsKey(first));

        // Verify concurrent modification detection
        Iterator<String> it2 = map.keySet().iterator();
        it2.next();
        map.put("new", "4"); // structural change
        try {
            it2.remove();
            fail("Expected ConcurrentModificationException");
        } catch (ConcurrentModificationException expected) {
            // expected
        }
    }

    @Test
    public void testValuesIterator() {
        SmallCompactMap map = new SmallCompactMap();
        map.put("a", "alpha");
        map.put("b", "beta");
        map.put("c", "gamma");

        Set<String> collected = new HashSet<>();
        for (String v : map.values()) {
            collected.add(v);
        }
        assertEquals(new HashSet<>(Arrays.asList("alpha", "beta", "gamma")), collected);
    }

    @Test
    public void testEntrySetIteratorAndRemove() {
        SmallCompactMap map = new SmallCompactMap();
        map.put("k1", "v1");
        map.put("k2", "v2");
        map.put("k3", "v3");
        map.put("k4", "v4"); // forces map conversion (TreeMap)

        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, String> e = it.next();
            if (e.getKey().equals("k2")) {
                it.remove();
            }
        }
        assertEquals(3, map.size());
        assertFalse(map.containsKey("k2"));
        assertTrue(map.containsKey("k1"));
        assertTrue(map.containsKey("k3"));
        assertTrue(map.containsKey("k4"));
    }

    @Test
    public void testCopyIteratorPath() {
        // Our SmallCompactMap returns a TreeMap, which is a SortedMap.
        // Therefore useCopyIterator() will be true and entrySet().iterator()
        // should be an instance of CopyEntryIterator.
        SmallCompactMap map = new SmallCompactMap();
        map.put("a", "1");
        map.put("b", "2");

        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        assertTrue(it.getClass().getSimpleName().contains("CopyEntryIterator"));
        // iterate and ensure we see both entries
        Set<String> keys = new HashSet<>();
        while (it.hasNext()) {
            Map.Entry<String, String> e = it.next();
            keys.add(e.getKey());
        }
        assertEquals(new HashSet<>(Arrays.asList("a", "b")), keys);
    }

    @Test
    public void testEqualsAndHashCodeAcrossRepresentations() {
        SmallCompactMap map1 = new SmallCompactMap();
        SmallCompactMap map2 = new SmallCompactMap();

        // empty maps are equal
        assertTrue(map1.equals(map2));
        assertEquals(map1.hashCode(), map2.hashCode());

        // add entries to map1 (array representation)
        map1.put("one", "1");
        map1.put("two", "2");

        // map2 using putAll (should also be array)
        Map<String, String> other = new HashMap<>();
        other.put("one", "1");
        other.put("two", "2");
        map2.putAll(other);

        assertTrue(map1.equals(map2));
        assertEquals(map1.hashCode(), map2.hashCode());

        // add a third entry to map1 to stay array, add fourth to force map conversion
        map1.put("three", "3");
        map1.put("four", "4"); // now map
        assertEquals(CompactMap.LogicalValueType.MAP, map1.getLogicalValueTypePublic());

        // map2 still array, they should not be equal
        assertFalse(map1.equals(map2));

        // make map2 also a map via putAll
        map2.put("three", "3");
        map2.put("four", "4");
        assertEquals(CompactMap.LogicalValueType.MAP, map2.getLogicalValueTypePublic());
        assertTrue(map1.equals(map2));
        assertEquals(map1.hashCode(), map2.hashCode());
    }

    @Test
    public void testToStringRepresentation() {
        SmallCompactMap map = new SmallCompactMap();
        assertEquals("{}", map.toString());

        map.put("x", "1");
        assertEquals("{x=1}", map.toString());

        map.put("y", "2");
        // order not guaranteed for array representation, so test contains both pairs
        String s = map.toString();
        assertTrue(s.startsWith("{"));
        assertTrue(s.endsWith("}"));
        assertTrue(s.contains("x=1"));
        assertTrue(s.contains("y=2"));
    }
}
