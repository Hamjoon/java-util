package com.cedarsoftware.util;

import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class CompactMapTest {

    /** Simple subclass exposing protected members for testing */
    private static class TestCompactMap<K, V> extends CompactMap<K, V> {
        private final int cs;
        private final Map<K, V> newMap;

        TestCompactMap(int compactSize) {
            this.cs = compactSize;
            this.newMap = null;
        }

        TestCompactMap(int compactSize, Map<K, V> map) {
            this.cs = compactSize;
            this.newMap = map;
        }

        @Override
        protected int compactSize() { return cs; }

        @Override
        protected Map<K, V> getNewMap() {
            if (newMap != null) return newMap;
            return super.getNewMap();
        }

        /** expose logical value type for assertions */
        public LogicalValueType logicalValueType() {
            return super.getLogicalValueType();
        }
    }

    /** Subclass that forces a SortedMap (TreeMap) to trigger copy‑iterator usage */
    private static class SortedCompactMap<K, V> extends CompactMap<K, V> {
        @Override
        protected Map<K, V> getNewMap() {
            return new TreeMap<>();
        }
    }

    @Test
    public void testEmptyMapBehavior() {
        CompactMap<String, String> map = new CompactMap<>();
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
        assertNull(map.get("anything"));
        assertFalse(map.containsKey("anything"));
        assertFalse(map.containsValue("anything"));
        assertEquals("{}", map.toString());
    }

    @Test
    public void testSingleEntryUsingSingleValueKey() {
        CompactMap<String, String> map = new CompactMap<>();
        // default single value key is "key"
        map.put("key", "value");
        assertEquals(1, map.size());
        assertEquals("value", map.get("key"));
        assertTrue(map.containsKey("key"));
        assertTrue(map.containsValue("value"));
        assertEquals(CompactMap.LogicalValueType.OBJECT, ((TestCompactMap<String, String>) map).logicalValueType());
    }

    @Test
    public void testSingleEntryOtherKeyCreatesEntry() {
        CompactMap<String, String> map = new CompactMap<>();
        map.put("other", "v");
        assertEquals(1, map.size());
        assertEquals("v", map.get("other"));
        assertTrue(map.containsKey("other"));
        assertTrue(map.containsValue("v"));
        assertEquals(CompactMap.LogicalValueType.ENTRY, ((TestCompactMap<String, String>) map).logicalValueType());
    }

    @Test
    public void testTwoEntriesBecomeArray() {
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("b"));
        assertEquals(CompactMap.LogicalValueType.ARRAY, ((TestCompactMap<String, Integer>) map).logicalValueType());
    }

    @Test
    public void testTransitionToMapWhenExceedCompactSize() {
        // compactSize set to 2, so third entry forces map transition
        TestCompactMap<String, Integer> map = new TestCompactMap<>(2);
        map.put("a", 1);
        map.put("b", 2);
        assertEquals(CompactMap.LogicalValueType.ARRAY, map.logicalValueType());
        map.put("c", 3); // should switch to MAP
        assertEquals(3, map.size());
        assertEquals(CompactMap.LogicalValueType.MAP, map.logicalValueType());
        assertEquals(Integer.valueOf(3), map.get("c"));
    }

    @Test
    public void testRemoveFromArrayShrinksCorrectly() {
        TestCompactMap<String, Integer> map = new TestCompactMap<>(5);
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        assertEquals(CompactMap.LogicalValueType.ARRAY, map.logicalValueType());

        // remove middle entry
        Integer removed = map.remove("b");
        assertEquals(Integer.valueOf(2), removed);
        assertEquals(2, map.size());
        assertTrue(map.containsKey("a"));
        assertTrue(map.containsKey("c"));
        assertFalse(map.containsKey("b"));
        // still ARRAY because size >=2
        assertEquals(CompactMap.LogicalValueType.ARRAY, map.logicalValueType());

        // remove one more to get to single entry
        map.remove("c");
        assertEquals(1, map.size());
        // single entry may be OBJECT or ENTRY depending on key
        assertTrue(map.logicalValueType() == CompactMap.LogicalValueType.OBJECT ||
                   map.logicalValueType() == CompactMap.LogicalValueType.ENTRY);
    }

    @Test
    public void testRemoveFromMapBackToArray() {
        // compactSize=2, transition to MAP at 3 entries, then back to ARRAY at size==2
        TestCompactMap<Integer, String> map = new TestCompactMap<>(2);
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three"); // now MAP
        assertEquals(CompactMap.LogicalValueType.MAP, map.logicalValueType());

        // remove one entry, size becomes 2 -> should switch back to ARRAY
        map.remove(3);
        assertEquals(2, map.size());
        assertEquals(CompactMap.LogicalValueType.ARRAY, map.logicalValueType());
        assertEquals("one", map.get(1));
        assertEquals("two", map.get(2));
    }

    @Test
    public void testPutAllBehavior() {
        TestCompactMap<String, Integer> map = new TestCompactMap<>(3);
        Map<String, Integer> source = new HashMap<>();
        source.put("x", 10);
        source.put("y", 20);
        source.put("z", 30);
        map.putAll(source);
        assertEquals(3, map.size());
        assertTrue(map.containsKey("x"));
        assertTrue(map.containsKey("y"));
        assertTrue(map.containsKey("z"));
        // now add one more to exceed compactSize (3) -> should become MAP
        map.put("w", 40);
        assertEquals(CompactMap.LogicalValueType.MAP, map.logicalValueType());
    }

    @Test
    public void testKeySetIteratorAndRemove() {
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        Iterator<String> it = map.keySet().iterator();
        Set<String> seen = new HashSet<>();
        while (it.hasNext()) {
            String key = it.next();
            seen.add(key);
            if ("b".equals(key)) {
                it.remove(); // remove via iterator
            }
        }
        assertEquals(2, map.size());
        assertFalse(map.containsKey("b"));
        assertTrue(seen.containsAll(Arrays.asList("a", "b", "c")));
    }

    @Test
    public void testValuesIteratorAndRemove() {
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        Iterator<Integer> it = map.values().iterator();
        int sum = 0;
        while (it.hasNext()) {
            Integer v = it.next();
            sum += v;
            if (v == 2) it.remove();
        }
        assertEquals(4, sum); // 1+2+3
        assertEquals(2, map.size());
        assertFalse(map.containsValue(2));
    }

    @Test
    public void testEntrySetIteratorAndRemove() {
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        Iterator<Map.Entry<String, Integer>> it = map.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            if (e.getKey().equals("c")) {
                it.remove();
            }
        }
        assertEquals(2, map.size());
        assertFalse(map.containsKey("c"));
    }

    @Test(expected = IllegalStateException.class)
    public void testIteratorRemoveBeforeNextThrows() {
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        Iterator<String> it = map.keySet().iterator();
        it.remove(); // should throw IllegalStateException
    }

    @Test(expected = ConcurrentModificationException.class)
    public void testIteratorDetectsConcurrentModification() {
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        Iterator<String> it = map.keySet().iterator();
        map.put("c", 3); // modify after iterator creation
        it.next(); // should detect concurrent modification
    }

    @Test
    public void testEqualsAndHashCodeAgainstStandardMap() {
        CompactMap<String, Integer> cm = new CompactMap<>();
        Map<String, Integer> hm = new HashMap<>();
        cm.put("x", 100);
        cm.put("y", 200);
        hm.put("x", 100);
        hm.put("y", 200);
        assertTrue(cm.equals(hm));
        assertTrue(hm.equals(cm));
        assertEquals(cm.hashCode(), hm.hashCode());
    }

    @Test
    public void testToStringFormatting() {
        CompactMap<String, Integer> map = new CompactMap<>();
        assertEquals("{}", map.toString());
        map.put("a", 1);
        assertEquals("{a=1}", map.toString());
        map.put("b", 2);
        String s = map.toString();
        // order not guaranteed for HashMap, just verify both entries appear
        assertTrue(s.startsWith("{"));
        assertTrue(s.endsWith("}"));
        assertTrue(s.contains("a=1"));
        assertTrue(s.contains("b=2"));
    }

    @Test
    public void testCompactMapEntrySetValuePropagation() {
        CompactMap<String, String> map = new CompactMap<>();
        map.put("k1", "v1");
        Map.Entry<String, String> entry = map.entrySet().iterator().next();
        assertEquals("v1", entry.getValue());
        entry.setValue("v2");
        assertEquals("v2", map.get("k1"));
    }

    @Test
    public void testCopyIteratorWhenUsingSortedMap() {
        SortedCompactMap<Integer, String> map = new SortedCompactMap<>();
        map.put(3, "c");
        map.put(1, "a");
        map.put(2, "b");

        // Because getNewMap returns a TreeMap, useCopyIterator() is true,
        // so entrySet().iterator() returns a CopyEntryIterator (snapshot)
        Iterator<Map.Entry<Integer, String>> it = map.entrySet().iterator();

        // Modify map after iterator creation
        map.put(4, "d");

        // Snapshot should not see the new entry
        List<Integer> keys = new ArrayList<>();
        while (it.hasNext()) {
            keys.add(it.next().getKey());
        }
        Collections.sort(keys);
        assertEquals(Arrays.asList(1, 2, 3), keys);
    }

    @Test
    public void testCaseInsensitiveKeyComparison() {
        // Subclass that enables case‑insensitivity
        CompactMap<String, Integer> map = new CompactMap<String, Integer>() {
            @Override
            protected boolean isCaseInsensitive() { return true; }
        };
        map.put("Key", 1);
        assertTrue(map.containsKey("key"));
        assertEquals(Integer.valueOf(1), map.get("kEy"));
        // verify hash code uses case‑insensitive hash
        int expectedHash = StringUtilities.hashCodeIgnoreCase("Key") ^ Integer.valueOf(1).hashCode();
        assertEquals(expectedHash, map.hashCode());
    }

    @Test
    public void testLogicalValueTypeTransitions() {
        TestCompactMap<String, Integer> map = new TestCompactMap<>(2);
        assertEquals(CompactMap.LogicalValueType.EMPTY, map.logicalValueType());

        map.put("a", 1);
        assertTrue(map.logicalValueType() == CompactMap.LogicalValueType.OBJECT ||
                   map.logicalValueType() == CompactMap.LogicalValueType.ENTRY);

        map.put("b", 2);
        assertEquals(CompactMap.LogicalValueType.ARRAY, map.logicalValueType());

        map.put("c", 3);
        assertEquals(CompactMap.LogicalValueType.MAP, map.logicalValueType());

        map.remove("c");
        assertEquals(CompactMap.LogicalValueType.ARRAY, map.logicalValueType());

        map.remove("b");
        assertTrue(map.logicalValueType() == CompactMap.LogicalValueType.OBJECT ||
                   map.logicalValueType() == CompactMap.LogicalValueType.ENTRY);
    }
}
