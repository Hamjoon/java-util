package com.cedarsoftware.util;

import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CompactMapTest {

    /** Simple subclass exposing protected methods for testing. */
    private static class TestCompactMap<K, V> extends CompactMap<K, V> {
        @Override
        protected boolean isCaseInsensitive() { return false; }

        @Override
        protected int compactSize() { return 3; } // small size to force map transition

        @Override
        protected Map<K, V> getNewMap() { return new HashMap<>(); }

        /** expose protected helpers */
        int computeKeyHashCodePublic(Object key) { return computeKeyHashCode(key); }
        int computeValueHashCodePublic(Object value) { return computeValueHashCode(value); }
    }

    @Test
    public void testEmptyMapBehavior() {
        CompactMap<String,Integer> map = new CompactMap<>();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertEquals(CompactMap.LogicalValueType.EMPTY, map.getLogicalValueType());
        assertFalse(map.containsKey("anything"));
        assertFalse(map.containsValue(123));
        assertNull(map.get("nothing"));
        assertEquals("{}", map.toString());
    }

    @Test
    public void testSingleEntryOptimizedStorage() {
        CompactMap<String,Integer> map = new CompactMap<>();
        // default single key is "id"
        map.put("id", 42);
        assertEquals(1, map.size());
        assertEquals(Integer.valueOf(42), map.get("id"));
        assertEquals(CompactMap.LogicalValueType.OBJECT, map.getLogicalValueType());

        // overwrite same key
        Integer old = map.put("id", 99);
        assertEquals(Integer.valueOf(42), old);
        assertEquals(Integer.valueOf(99), map.get("id"));
        assertEquals(CompactMap.LogicalValueType.OBJECT, map.getLogicalValueType());

        // put a different key -> transition to array
        map.put("other", 1);
        assertEquals(2, map.size());
        assertEquals(CompactMap.LogicalValueType.ARRAY, map.getLogicalValueType());
        assertTrue(map.containsKey("other"));
        assertTrue(map.containsValue(1));
    }

    @Test
    public void testArrayToMapTransitionViaSubclass() {
        TestCompactMap<String,Integer> map = new TestCompactMap<>();
        // add entries up to compactSize (3) -> array
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        assertEquals(3, map.size());
        assertEquals(CompactMap.LogicalValueType.ARRAY, map.getLogicalValueType());

        // adding fourth entry forces transition to backing map
        map.put("d", 4);
        assertEquals(4, map.size());
        assertEquals(CompactMap.LogicalValueType.MAP, map.getLogicalValueType());

        // verify all entries present
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("b"));
        assertEquals(Integer.valueOf(3), map.get("c"));
        assertEquals(Integer.valueOf(4), map.get("d"));
    }

    @Test
    public void testRemoveTransitions() {
        TestCompactMap<String,Integer> map = new TestCompactMap<>();
        map.put("x", 10);
        map.put("y", 20);
        map.put("z", 30); // now array (size 3)
        assertEquals(CompactMap.LogicalValueType.ARRAY, map.getLogicalValueType());

        // remove one entry -> still array
        map.remove("y");
        assertEquals(2, map.size());
        assertEquals(CompactMap.LogicalValueType.ARRAY, map.getLogicalValueType());

        // remove another -> transition to single entry (OBJECT)
        map.remove("z");
        assertEquals(1, map.size());
        assertEquals(CompactMap.LogicalValueType.OBJECT, map.getLogicalValueType());

        // remove last -> empty
        map.remove("x");
        assertTrue(map.isEmpty());
        assertEquals(CompactMap.LogicalValueType.EMPTY, map.getLogicalValueType());
    }

    @Test
    public void testKeySetAndValueCollection() {
        CompactMap<String,Integer> map = new CompactMap<>();
        map.put("id", 100); // single optimized
        map.put("a", 1);
        map.put("b", 2);

        Set<String> keys = map.keySet();
        assertThat(keys, containsInAnyOrder("id", "a", "b"));
        assertTrue(keys.contains("a"));
        assertFalse(keys.contains("c"));

        Collection<Integer> values = map.values();
        assertThat(values, containsInAnyOrder(100, 1, 2));

        // remove via keySet
        keys.remove("a");
        assertNull(map.get("a"));
        assertEquals(2, map.size());

        // retain only "id"
        keys.retainAll(Collections.singleton("id"));
        assertEquals(1, map.size());
        assertTrue(map.containsKey("id"));
        assertFalse(map.containsKey("b"));
    }

    @Test
    public void testEntrySetOperations() {
        CompactMap<String,Integer> map = new CompactMap<>();
        map.put("id", 5);
        map.put("x", 10);
        map.put("y", 20);

        Set<Map.Entry<String,Integer>> entries = map.entrySet();
        assertEquals(3, entries.size());

        // contains
        Map.Entry<String,Integer> e = new AbstractMap.SimpleEntry<>("x", 10);
        assertTrue(entries.contains(e));

        // remove via entrySet
        assertTrue(entries.remove(e));
        assertFalse(map.containsKey("x"));
        assertEquals(2, map.size());

        // clear via entrySet
        entries.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    public void testEqualsAndHashCodeConsistency() {
        CompactMap<String,Integer> map1 = new CompactMap<>();
        CompactMap<String,Integer> map2 = new CompactMap<>();

        map1.put("id", 1);
        map1.put("a", 2);
        map2.put("a", 2);
        map2.put("id", 1);

        assertTrue(map1.equals(map2));
        assertEquals(map1.hashCode(), map2.hashCode());

        // different content
        map2.put("b", 3);
        assertFalse(map1.equals(map2));
    }

    @Test
    public void testIteratorBehaviorAndConcurrentModification() {
        CompactMap<String,Integer> map = new CompactMap<>();
        map.put("id", 0);
        map.put("one", 1);
        map.put("two", 2);

        Iterator<String> keyIter = map.keySet().iterator();
        assertTrue(keyIter.hasNext());
        String first = keyIter.next();
        assertNotNull(first);

        // modify map after iterator creation
        map.put("three", 3);
        try {
            keyIter.next();
            fail("Expected ConcurrentModificationException");
        } catch (ConcurrentModificationException expected) {
            // ok
        }

        // test remove via iterator
        Iterator<Integer> valIter = map.values().iterator();
        while (valIter.hasNext()) {
            Integer v = valIter.next();
            if (v == 1) {
                valIter.remove();
            }
        }
        assertFalse(map.containsValue(1));
        assertEquals(3, map.size()); // original 4 entries, one removed
    }

    @Test
    public void testCompactMapComparatorSortingAndCaseSensitivity() {
        // case‑insensitive comparator
        CompactMap.CompactMapComparator ci = new CompactMap.CompactMapComparator(true, false);
        assertEquals(0, ci.compare("Apple", "apple"));
        assertTrue(ci.compare("apple", "Banana") < 0);
        assertTrue(ci.compare("Banana", "apple") > 0);

        // reverse order, case‑sensitive
        CompactMap.CompactMapComparator rev = new CompactMap.CompactMapComparator(false, true);
        assertTrue(rev.compare(10, 5) < 0); // reverse: larger key comes first
        assertTrue(rev.compare(5, 10) > 0);
        assertEquals(0, rev.compare(null, null));
        assertTrue(rev.compare(null, 1) > 0);
        assertTrue(rev.compare(1, null) < 0);
    }

    @Test
    public void testProtectedHashHelpersViaSubclass() {
        TestCompactMap<String,Integer> map = new TestCompactMap<>();
        // normal string case‑sensitive
        assertEquals("test".hashCode(), map.computeKeyHashCodePublic("test"));
        // null key
        assertEquals(0, map.computeKeyHashCodePublic(null));
        // self‑reference key
        assertEquals(37, map.computeKeyHashCodePublic(map));

        // value helpers
        assertEquals(0, map.computeValueHashCodePublic(null));
        assertEquals(17, map.computeValueHashCodePublic(map));
        assertEquals(Integer.valueOf(5).hashCode(), map.computeValueHashCodePublic(5));
    }

    @Test
    public void testClearResetsState() {
        CompactMap<String,Integer> map = new CompactMap<>();
        map.put("id", 1);
        map.put("a", 2);
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertEquals(CompactMap.LogicalValueType.EMPTY, map.getLogicalValueType());
    }

    @Test
    public void testGetConfigReflectsDefaults() {
        CompactMap<String,Integer> map = new CompactMap<>();
        Map<String,Object> cfg = map.getConfig();
        assertEquals(CompactMap.DEFAULT_COMPACT_SIZE, cfg.get(CompactMap.COMPACT_SIZE));
        assertEquals(Boolean.TRUE, cfg.get(CompactMap.CASE_SENSITIVE));
        assertEquals(CompactMap.UNORDERED, cfg.get(CompactMap.ORDERING));
        assertEquals(CompactMap.DEFAULT_SINGLE_KEY, cfg.get(CompactMap.SINGLE_KEY));
        assertEquals(CompactMap.DEFAULT_MAP_TYPE, cfg.get(CompactMap.MAP_TYPE));
    }
}
