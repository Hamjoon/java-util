package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CompactMapTest {

    /** Simple subclass that allows us to control compactSize and expose protected helpers. */
    private static class TestCompactMap extends CompactMap<String, String> {
        private final int customCompactSize;
        private final boolean copyIter;

        TestCompactMap() {
            this(3, false);
        }

        TestCompactMap(int compactSize, boolean copyIter) {
            super();
            this.customCompactSize = compactSize;
            this.copyIter = copyIter;
        }

        @Override
        protected int compactSize() {
            return customCompactSize;
        }

        @Override
        protected boolean useCopyIterator() {
            return copyIter;
        }

        public LogicalValueType logicalValueType() {
            return super.getLogicalValueType();
        }

        public int computeKeyHashCodePublic(Object key) {
            return super.computeKeyHashCode(key);
        }

        public int computeValueHashCodePublic(Object value) {
            return super.computeValueHashCode(value);
        }
    }

    /** Helper to fill the map with a given number of entries. */
    private static void fill(TestCompactMap map, int count) {
        for (int i = 0; i < count; i++) {
            map.put("k" + i, "v" + i);
        }
    }

    @Test
    public void testEmptyMap() {
        TestCompactMap map = new TestCompactMap();
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
        assertNull(map.get("any"));
        assertFalse(map.containsKey("any"));
        assertFalse(map.containsValue("any"));
        assertEquals("{}", map.toString());
        assertEquals(CompactMap.LogicalValueType.EMPTY, map.logicalValueType());
    }

    @Test
    public void testSingleEntrySameKey() {
        TestCompactMap map = new TestCompactMap();
        map.put("key", "singleValue");
        assertEquals(1, map.size());
        assertEquals("singleValue", map.get("key"));
        assertTrue(map.containsKey("key"));
        assertTrue(map.containsValue("singleValue"));
        assertEquals(CompactMap.LogicalValueType.OBJECT, map.logicalValueType());

        // overwrite same key
        String old = map.put("key", "newValue");
        assertEquals("singleValue", old);
        assertEquals("newValue", map.get("key"));
    }

    @Test
    public void testSingleEntryDifferentKey() {
        TestCompactMap map = new TestCompactMap();
        map.put("a", "alpha");
        assertEquals(1, map.size());
        assertEquals("alpha", map.get("a"));
        assertTrue(map.containsKey("a"));
        assertEquals(CompactMap.LogicalValueType.ENTRY, map.logicalValueType());

        // overwrite same key
        String old = map.put("a", "beta");
        assertEquals("alpha", old);
        assertEquals("beta", map.get("a"));
    }

    @Test
    public void testArrayTransition() {
        TestCompactMap map = new TestCompactMap(3, false); // compactSize = 3
        map.put("a", "1");
        map.put("b", "2"); // should trigger array (size == 2)
        assertEquals(2, map.size());
        assertEquals(CompactMap.LogicalValueType.ARRAY, map.logicalValueType());

        // verify both entries are present
        assertEquals("1", map.get("a"));
        assertEquals("2", map.get("b"));
    }

    @Test
    public void testMapTransition() {
        TestCompactMap map = new TestCompactMap(3, false); // compactSize = 3
        // Fill up to compactSize (3 entries) -> still ARRAY
        fill(map, 3);
        assertEquals(3, map.size());
        assertEquals(CompactMap.LogicalValueType.ARRAY, map.logicalValueType());

        // Adding fourth entry should switch to MAP
        map.put("k3", "v3");
        assertEquals(4, map.size());
        assertEquals(CompactMap.LogicalValueType.MAP, map.logicalValueType());

        // Verify all entries
        for (int i = 0; i < 4; i++) {
            assertEquals("v" + i, map.get("k" + i));
        }
    }

    @Test
    public void testRemoveArrayToSingle() {
        TestCompactMap map = new TestCompactMap(3, false);
        map.put("a", "1");
        map.put("b", "2"); // ARRAY with 2 entries
        assertEquals(CompactMap.LogicalValueType.ARRAY, map.logicalValueType());

        // Remove one entry; should shrink back to SINGLE (ENTRY)
        String removed = map.remove("a");
        assertEquals("1", removed);
        assertEquals(1, map.size());
        assertEquals(CompactMap.LogicalValueType.ENTRY, map.logicalValueType());
        assertEquals("2", map.get("b"));
    }

    @Test
    public void testRemoveMapToArray() {
        TestCompactMap map = new TestCompactMap(3, false);
        fill(map, 4); // triggers MAP
        assertEquals(CompactMap.LogicalValueType.MAP, map.logicalValueType());

        // Remove one entry; still MAP because size > compactSize (3)
        map.remove("k0");
        assertEquals(3, map.size());
        assertEquals(CompactMap.LogicalValueType.MAP, map.logicalValueType());

        // Remove another entry; now size == compactSize (3) -> should convert to ARRAY
        map.remove("k1");
        assertEquals(2, map.size());
        assertEquals(CompactMap.LogicalValueType.ARRAY, map.logicalValueType());
    }

    @Test
    public void testKeyIteratorRemove() {
        TestCompactMap map = new TestCompactMap(3, false);
        map.put("x", "X");
        map.put("y", "Y");
        Iterator<String> it = map.keySet().iterator();
        assertTrue(it.hasNext());
        assertEquals("x", it.next());
        it.remove(); // remove "x"
        assertFalse(map.containsKey("x"));
        assertEquals(1, map.size());
        assertTrue(map.containsKey("y"));
    }

    @Test(expected = ConcurrentModificationException.class)
    public void testIteratorConcurrentModification() {
        TestCompactMap map = new TestCompactMap(3, false);
        map.put("a", "1");
        map.put("b", "2");
        Iterator<String> it = map.keySet().iterator();
        assertTrue(it.hasNext());
        map.put("c", "3"); // structural change after iterator creation
        it.next(); // should throw CME
    }

    @Test
    public void testCopyIteratorRemove() {
        // Force copy iterator usage
        TestCompactMap map = new TestCompactMap(3, true);
        map.put("p", "P");
        map.put("q", "Q");
        Iterator<String> it = map.keySet().iterator(); // will be CopyKeyIterator
        assertTrue(it.hasNext());
        assertEquals("p", it.next());
        it.remove(); // remove via copy iterator
        assertFalse(map.containsKey("p"));
        assertEquals(1, map.size());
    }

    @Test
    public void testCompactMapEntryEqualsAndHashCode() {
        TestCompactMap map = new TestCompactMap();
        map.put("a", "alpha");
        // Retrieve entry via entrySet
        Map.Entry<String, String> entry = map.entrySet().iterator().next();
        assertTrue(entry instanceof CompactMap.CompactMapEntry);
        CompactMap.CompactMapEntry cmEntry = (CompactMap.CompactMapEntry) entry;

        // Equality with another entry having same key/value
        Map.Entry<String, String> other = new AbstractMap.SimpleEntry<>("a", "alpha");
        assertTrue(cmEntry.equals(other));
        assertEquals(cmEntry.hashCode(), other.hashCode());

        // Different key
        Map.Entry<String, String> diffKey = new AbstractMap.SimpleEntry<>("b", "alpha");
        assertFalse(cmEntry.equals(diffKey));

        // Different value
        Map.Entry<String, String> diffVal = new AbstractMap.SimpleEntry<>("a", "beta");
        assertFalse(cmEntry.equals(diffVal));
    }

    @Test
    public void testMapEqualsAndHashCode() {
        TestCompactMap map1 = new TestCompactMap(3, false);
        TestCompactMap map2 = new TestCompactMap(3, false);
        map1.put("k1", "v1");
        map1.put("k2", "v2");
        map2.put("k2", "v2");
        map2.put("k1", "v1");
        assertTrue(map1.equals(map2));
        assertEquals(map1.hashCode(), map2.hashCode());

        // Different content
        map2.put("k3", "v3");
        assertFalse(map1.equals(map2));
    }

    @Test
    public void testToStringFormatting() {
        TestCompactMap map = new TestCompactMap();
        assertEquals("{}", map.toString());

        map.put("key", "value");
        assertEquals("{key=value}", map.toString());

        map.put("a", "1");
        // Order is not guaranteed for map > compactSize, but for size 2 (array) it should follow insertion order
        assertEquals("{key=value, a=1}", map.toString());
    }

    @Test
    public void testComputeKeyAndValueHashCode() {
        TestCompactMap map = new TestCompactMap();
        // String key (case-sensitive)
        int h1 = map.computeKeyHashCodePublic("test");
        assertEquals("test".hashCode(), h1);

        // Null key
        assertEquals(0, map.computeKeyHashCodePublic(null));

        // Key equal to map itself
        assertEquals(37, map.computeKeyHashCodePublic(map));

        // Value null
        assertEquals(0, map.computeValueHashCodePublic(null));

        // Value equal to map itself
        assertEquals(17, map.computeValueHashCodePublic(map));
    }

    @Test
    public void testCopyIteratorsFunctionality() {
        TestCompactMap map = new TestCompactMap(3, true);
        map.put("c1", "v1");
        map.put("c2", "v2");

        // CopyKeyIterator
        Iterator<String> keyIt = map.keySet().iterator();
        Set<String> seenKeys = new HashSet<>();
        while (keyIt.hasNext()) {
            seenKeys.add(keyIt.next());
        }
        assertEquals(new HashSet<>(Arrays.asList("c1", "c2")), seenKeys);

        // CopyValueIterator
        Iterator<String> valIt = map.values().iterator();
        Set<String> seenVals = new HashSet<>();
        while (valIt.hasNext()) {
            seenVals.add(valIt.next());
        }
        assertEquals(new HashSet<>(Arrays.asList("v1", "v2")), seenVals);

        // CopyEntryIterator
        Iterator<Map.Entry<String, String>> entryIt = map.entrySet().iterator();
        Map<String, String> collected = new HashMap<>();
        while (entryIt.hasNext()) {
            Map.Entry<String, String> e = entryIt.next();
            collected.put(e.getKey(), e.getValue());
        }
        assertEquals(map, collected);
    }
}
