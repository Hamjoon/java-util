package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CompactMapTest {

    /** Helper subclass that exposes protected members and forces a tiny compactSize (3) */
    static class TestableCompactMap<K, V> extends CompactMap<K, V> {
        @Override protected int compactSize() { return 3; }

        // expose protected methods for testing
        LogicalValueType getLogicalValueTypePublic() { return super.getLogicalValueType(); }
    }

    /** --------------------------------------------------------------
     *  BASIC FUNCTIONALITY TESTS
     * -------------------------------------------------------------- */

    @Test
    public void testEmptyMapSizeAndIsEmpty() {
        CompactMap<String, Integer> map = new TestableCompactMap<>();
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
        assertEquals(CompactMap.LogicalValueType.EMPTY, ((TestableCompactMap<String,Integer>)map).getLogicalValueTypePublic());
    }

    @Test
    public void testSingleEntryPutAndGet() {
        CompactMap<String, Integer> map = new TestableCompactMap<>();
        Integer prev = map.put("a", 1);
        assertNull(prev);
        assertEquals(1, map.size());
        assertFalse(map.isEmpty());
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertTrue(map.containsKey("a"));
        assertTrue(map.containsValue(1));
        assertEquals(CompactMap.LogicalValueType.OBJECT, ((TestableCompactMap<String,Integer>)map).getLogicalValueTypePublic());
    }

    @Test
    public void testSingleEntryOverwrite() {
        CompactMap<String, String> map = new TestableCompactMap<>();
        map.put("x", "first");
        String old = map.put("x", "second");
        assertEquals("first", old);
        assertEquals("second", map.get("x"));
        assertEquals(1, map.size());
    }

    @Test
    public void testArrayTransition() {
        CompactMap<String, Integer> map = new TestableCompactMap<>();
        map.put("k1", 10);
        map.put("k2", 20); // should transition to Object[]
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(10), map.get("k1"));
        assertEquals(Integer.valueOf(20), map.get("k2"));
        assertEquals(CompactMap.LogicalValueType.ARRAY,
                ((TestableCompactMap<String,Integer>)map).getLogicalValueTypePublic());
    }

    @Test
    public void testMapTransition() {
        CompactMap<String, Integer> map = new TestableCompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3); // size == compactSize (3) still ARRAY
        map.put("d", 4); // exceeds compactSize -> become real Map
        assertEquals(4, map.size());
        assertTrue(map.containsKey("d"));
        assertEquals(CompactMap.LogicalValueType.MAP,
                ((TestableCompactMap<String,Integer>)map).getLogicalValueTypePublic());
    }

    @Test
    public void testRemoveFromArrayToSingle() {
        CompactMap<String, Integer> map = new TestableCompactMap<>();
        map.put("one", 1);
        map.put("two", 2); // ARRAY state
        Integer removed = map.remove("two");
        assertEquals(Integer.valueOf(2), removed);
        assertEquals(1, map.size());
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(CompactMap.LogicalValueType.OBJECT,
                ((TestableCompactMap<String,Integer>)map).getLogicalValueTypePublic());
    }

    @Test
    public void testRemoveFromMapToArray() {
        CompactMap<String, Integer> map = new TestableCompactMap<>();
        // fill to MAP state
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        map.put("d", 4); // MAP
        assertEquals(CompactMap.LogicalValueType.MAP,
                ((TestableCompactMap<String,Integer>)map).getLogicalValueTypePublic());

        // remove one entry, size becomes 3 == compactSize => should convert back to ARRAY
        map.remove("d");
        assertEquals(3, map.size());
        assertEquals(CompactMap.LogicalValueType.ARRAY,
                ((TestableCompactMap<String,Integer>)map).getLogicalValueTypePublic());
    }

    @Test
    public void testClearResetsToEmpty() {
        CompactMap<String, String> map = new TestableCompactMap<>();
        map.put("k", "v");
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertEquals(CompactMap.LogicalValueType.EMPTY,
                ((TestableCompactMap<String,String>)map).getLogicalValueTypePublic());
    }

    @Test
    public void testPutAllWithLargeCollection() {
        CompactMap<String, Integer> map = new TestableCompactMap<>();
        Map<String,Integer> src = new HashMap<>();
        src.put("x", 9);
        src.put("y", 8);
        src.put("z", 7);
        src.put("w", 6); // 4 entries > compactSize(3) => MAP state
        map.putAll(src);
        assertEquals(4, map.size());
        assertTrue(map.containsKey("z"));
        assertEquals(Integer.valueOf(6), map.get("w"));
        assertEquals(CompactMap.LogicalValueType.MAP,
                ((TestableCompactMap<String,Integer>)map).getLogicalValueTypePublic());
    }

    @Test
    public void testPutAllWithNullArgumentIsNoOp() {
        CompactMap<String, Integer> map = new TestableCompactMap<>();
        map.put("a", 1);
        map.putAll(null); // should not throw
        assertEquals(1, map.size());
        assertTrue(map.containsKey("a"));
    }

    @Test
    public void testHashCodeAndEquals() {
        CompactMap<String, Integer> map1 = new TestableCompactMap<>();
        CompactMap<String, Integer> map2 = new TestableCompactMap<>();

        map1.put("one", 1);
        map1.put("two", 2);
        map2.put("one", 1);
        map2.put("two", 2);

        assertEquals(map1, map2);
        assertEquals(map1.hashCode(), map2.hashCode());

        // change one map
        map2.put("two", 99);
        assertNotEquals(map1, map2);
    }

    @Test
    public void testToStringFormatting() {
        CompactMap<String, Integer> map = new TestableCompactMap<>();
        assertEquals("{}", map.toString());

        map.put("a", 1);
        assertEquals("{a=1}", map.toString());

        map.put("b", 2);
        // order is not guaranteed for HashMap, so we accept either ordering
        String s = map.toString();
        assertTrue(s.equals("{a=1, b=2}") || s.equals("{b=2, a=1}"));
    }

    @Test
    public void testKeySetIterationAndRemove() {
        CompactMap<String, Integer> map = new TestableCompactMap<>();
        map.put("k1", 10);
        map.put("k2", 20);
        map.put("k3", 30);

        Set<String> keys = map.keySet();
        assertEquals(3, keys.size());
        assertTrue(keys.containsAll(Arrays.asList("k1","k2","k3")));

        // remove via iterator
        Iterator<String> it = keys.iterator();
        while (it.hasNext()) {
            String k = it.next();
            if (k.equals("k2")) {
                it.remove();
            }
        }
        assertEquals(2, map.size());
        assertFalse(map.containsKey("k2"));
    }

    @Test
    public void testValuesIteration() {
        CompactMap<String, Integer> map = new TestableCompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        Collection<Integer> vals = map.values();
        assertEquals(2, vals.size());
        assertTrue(vals.containsAll(Arrays.asList(1,2)));
    }

    @Test
    public void testEntrySetIterationAndRemove() {
        CompactMap<String, Integer> map = new TestableCompactMap<>();
        map.put("x", 100);
        map.put("y", 200);
        Set<Map.Entry<String,Integer>> entries = map.entrySet();

        assertEquals(2, entries.size());

        Iterator<Map.Entry<String,Integer>> it = entries.iterator();
        while (it.hasNext()) {
            Map.Entry<String,Integer> e = it.next();
            if (e.getKey().equals("x")) {
                it.remove();
            }
        }
        assertEquals(1, map.size());
        assertFalse(map.containsKey("x"));
        assertTrue(map.containsKey("y"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testMinusUnsupported() {
        CompactMap<String,Integer> map = new TestableCompactMap<>();
        map.minus("any");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPlusUnsupported() {
        CompactMap<String,Integer> map = new TestableCompactMap<>();
        map.plus("any");
    }

    /** --------------------------------------------------------------
     *  EDGE‑CASE & EXCEPTION TESTS
     * -------------------------------------------------------------- */

    @Test
    public void testNullKeyAndValue() {
        CompactMap<String, String> map = new TestableCompactMap<>();
        map.put(null, "nullKey");
        map.put("nullValue", null);
        assertEquals("nullKey", map.get(null));
        assertNull(map.get("nullValue"));
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue(null));
    }

    @Test
    public void testKeyEqualsSingleValueKey() {
        CompactMap<String, String> map = new TestableCompactMap<>();
        // default getSingleValueKey() returns "key"
        map.put("key", "onlyValue");
        assertEquals(1, map.size());
        assertEquals("onlyValue", map.get("key"));
        // internal representation should be OBJECT (value only)
        assertEquals(CompactMap.LogicalValueType.OBJECT,
                ((TestableCompactMap<String,String>)map).getLogicalValueTypePublic());
    }

    @Test
    public void testIteratorRemoveIllegalState() {
        CompactMap<String, Integer> map = new TestableCompactMap<>();
        map.put("a", 1);
        Iterator<String> it = map.keySet().iterator();
        try {
            it.remove();
            fail("Expected IllegalStateException");
        } catch (IllegalStateException e) {
            // expected
        }
    }

    @Test
    public void testIteratorConcurrentModification() {
        CompactMap<String, Integer> map = new TestableCompactMap<>();
        map.put("x", 10);
        map.put("y", 20);
        Iterator<String> it = map.keySet().iterator();
        assertTrue(it.hasNext());
        // modify map directly
        map.put("z", 30);
        try {
            it.remove(); // should detect size change
            fail("Expected ConcurrentModificationException");
        } catch (ConcurrentModificationException e) {
            // expected
        }
    }

    @Test
    public void testCopyIteratorUsedWhenSortedMapReturned() {
        // Subclass that forces a SortedMap (TreeMap) from getNewMap()
        class SortedCompactMap<K,V> extends TestableCompactMap<K,V> {
            @Override protected Map<K,V> getNewMap() { return new TreeMap<>(); }
        }
        SortedCompactMap<String,Integer> map = new SortedCompactMap<>();
        map.put("b", 2);
        map.put("a", 1);
        // Because TreeMap is a SortedMap, useCopyIterator() returns true → copy iterator
        Iterator<String> it = map.keySet().iterator();
        List<String> order = new ArrayList<>();
        while (it.hasNext()) order.add(it.next());
        // Sorted order expected
        assertEquals(Arrays.asList("a","b"), order);
    }

    @Test
    public void testRemoveNonExistingKeyReturnsNull() {
        CompactMap<String,Integer> map = new TestableCompactMap<>();
        map.put("present", 5);
        assertNull(map.remove("absent"));
        assertEquals(1, map.size());
    }

    @Test
    public void testEqualsWithDifferentImplementation() {
        CompactMap<String,Integer> cMap = new TestableCompactMap<>();
        cMap.put("x", 1);
        cMap.put("y", 2);
        Map<String,Integer> hashMap = new HashMap<>();
        hashMap.put("x", 1);
        hashMap.put("y", 2);
        assertTrue(cMap.equals(hashMap));
        assertTrue(hashMap.equals(cMap));
    }

    @Test
    public void testHashCodeChangesAfterMutation() {
        CompactMap<String,Integer> map = new TestableCompactMap<>();
        map.put("a", 10);
        int hc1 = map.hashCode();
        map.put("b", 20);
        int hc2 = map.hashCode();
        assertNotEquals(hc1, hc2);
    }

    /** --------------------------------------------------------------
     *  INTERNAL LOGICAL VALUE TYPE VERIFICATION
     * -------------------------------------------------------------- */

    @Test
    public void testLogicalValueTypeTransitions() {
        TestableCompactMap<String,Integer> map = new TestableCompactMap<>();

        // EMPTY
        assertEquals(CompactMap.LogicalValueType.EMPTY, map.getLogicalValueTypePublic());

        // SINGLE OBJECT (key == singleValueKey)
        map.put("key", 99);
        assertEquals(CompactMap.LogicalValueType.OBJECT, map.getLogicalValueTypePublic());

        // ARRAY (2 entries)
        map.put("other", 100);
        assertEquals(CompactMap.LogicalValueType.ARRAY, map.getLogicalValueTypePublic());

        // MAP (exceed compactSize)
        map.put("third", 101);
        map.put("fourth", 102);
        assertEquals(CompactMap.LogicalValueType.MAP, map.getLogicalValueTypePublic());
    }
}
