package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CompactMapTest {

    /** Helper to expose the protected getLogicalValueType() method via reflection. */
    private CompactMap.LogicalValueType logicalType(CompactMap<?,?> map) {
        try {
            java.lang.reflect.Method m = CompactMap.class.getDeclaredMethod("getLogicalValueType");
            m.setAccessible(true);
            return (CompactMap.LogicalValueType) m.invoke(map);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testEmptyMapBasics() {
        CompactMap<String, String> map = new CompactMap<>();
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
        assertNull(map.get("any"));
        assertFalse(map.containsKey("any"));
        assertFalse(map.containsValue("any"));
        assertEquals(0, map.hashCode());
        assertEquals("{}", map.toString());
    }

    @Test
    public void testSingleEntryOptimizedStorage() {
        CompactMap<String, String> map = new CompactMap<>();
        // default single value key is "id"
        assertNull(map.put("id", "first"));
        assertEquals(1, map.size());
        assertEquals("first", map.get("id"));
        assertTrue(map.containsKey("id"));
        assertTrue(map.containsValue("first"));
        // overwrite same key – should stay in optimized storage
        assertEquals("first", map.put("id", "second"));
        assertEquals("second", map.get("id"));
        assertEquals(CompactMap.LogicalValueType.OBJECT, logicalType(map));
    }

    @Test
    public void testSingleEntryEntryStorage() {
        CompactMap<String, String> map = new CompactMap<>();
        assertNull(map.put("foo", "bar"));
        assertEquals(1, map.size());
        assertEquals("bar", map.get("foo"));
        assertTrue(map.containsKey("foo"));
        assertTrue(map.containsValue("bar"));
        assertEquals(CompactMap.LogicalValueType.ENTRY, logicalType(map));
    }

    @Test
    public void testCompactArrayAndMapTransition() {
        // Compact size set to 3 so we can see the transitions quickly
        CompactMap<String, Integer> map = CompactMap.<String, Integer>builder()
                .compactSize(3)
                .build();

        // Add first entry – single entry state
        map.put("a", 1);
        assertEquals(CompactMap.LogicalValueType.ENTRY, logicalType(map));

        // Add second entry – should become compact array
        map.put("b", 2);
        assertEquals(CompactMap.LogicalValueType.ARRAY, logicalType(map));
        assertEquals(2, map.size());

        // Add third entry – still array (size == compactSize)
        map.put("c", 3);
        assertEquals(CompactMap.LogicalValueType.ARRAY, logicalType(map));
        assertEquals(3, map.size());

        // Add fourth entry – should switch to backing map
        map.put("d", 4);
        assertEquals(CompactMap.LogicalValueType.MAP, logicalType(map));
        assertEquals(4, map.size());

        // Remove one entry – size becomes compactSize again, should revert to array
        map.remove("a");
        assertEquals(3, map.size());
        assertEquals(CompactMap.LogicalValueType.ARRAY, logicalType(map));
    }

    @Test
    public void testCaseInsensitiveKeys() {
        CompactMap<String, String> map = CompactMap.<String, String>builder()
                .caseSensitive(false)
                .build();

        map.put("Key", "value");
        assertTrue(map.containsKey("key"));
        assertTrue(map.containsKey("KEY"));
        assertEquals("value", map.get("kEy"));
        // ensure that a different key is not mistakenly considered equal
        assertFalse(map.containsKey("another"));
    }

    @Test
    public void testSortedOrderIteration() {
        CompactMap<String, Integer> map = CompactMap.<String, Integer>builder()
                .sortedOrder()
                .compactSize(5)
                .build();

        map.put("b", 2);
        map.put("c", 3);
        map.put("a", 1);

        List<String> keys = new ArrayList<>(map.keySet());
        assertEquals(Arrays.asList("a", "b", "c"), keys);
    }

    @Test
    public void testReverseOrderIteration() {
        CompactMap<String, Integer> map = CompactMap.<String, Integer>builder()
                .reverseOrder()
                .compactSize(5)
                .build();

        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        List<String> keys = new ArrayList<>(map.keySet());
        assertEquals(Arrays.asList("c", "b", "a"), keys);
    }

    @Test
    public void testInsertionOrderIteration() {
        CompactMap<String, Integer> map = CompactMap.<String, Integer>builder()
                .insertionOrder()
                .compactSize(5)
                .build();

        map.put("first", 1);
        map.put("second", 2);
        map.put("third", 3);

        List<String> keys = new ArrayList<>(map.keySet());
        assertEquals(Arrays.asList("first", "second", "third"), keys);
    }

    @Test
    public void testKeySetRemoveAndClear() {
        CompactMap<String, String> map = new CompactMap<>();
        map.put("x", "1");
        map.put("y", "2");
        map.put("z", "3");

        Set<String> ks = map.keySet();
        assertTrue(ks.remove("y"));
        assertFalse(ks.contains("y"));
        assertEquals(2, map.size());

        ks.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, ks.size());
    }

    @Test
    public void testEntrySetContainsAndRemove() {
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);

        Set<Map.Entry<String,Integer>> entries = map.entrySet();
        Map.Entry<String,Integer> e = new AbstractMap.SimpleEntry<>("one", 1);
        assertTrue(entries.contains(e));

        // Remove via entrySet
        assertTrue(entries.remove(e));
        assertFalse(map.containsKey("one"));
        assertEquals(1, map.size());
    }

    @Test(expected = ConcurrentModificationException.class)
    public void testIteratorConcurrentModification() {
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);

        Iterator<String> it = map.keySet().iterator();
        assertTrue(it.hasNext());
        // modify map after iterator creation
        map.put("c", 3);
        // next() should detect the change and throw
        it.next();
    }

    @Test
    public void testCompactMapEntrySetValueUpdatesMap() {
        CompactMap<String, String> map = new CompactMap<>();
        map.put("id", "old");
        // retrieve the entry via entrySet iterator
        Map.Entry<String,String> entry = map.entrySet().iterator().next();
        assertEquals("old", entry.getValue());

        // change value through entry
        entry.setValue("new");
        assertEquals("new", map.get("id"));
        // ensure the entry reflects the new value
        assertEquals("new", entry.getValue());
    }

    @Test
    public void testEqualsAndHashCodeConsistency() {
        CompactMap<String, Integer> map1 = new CompactMap<>();
        CompactMap<String, Integer> map2 = new CompactMap<>();

        map1.put("a", 1);
        map1.put("b", 2);

        map2.put("b", 2);
        map2.put("a", 1);

        assertTrue(map1.equals(map2));
        assertTrue(map2.equals(map1));
        assertEquals(map1.hashCode(), map2.hashCode());

        // different content
        map2.put("c", 3);
        assertFalse(map1.equals(map2));
    }

    @Test
    public void testValuesCollectionBehaviour() {
        CompactMap<String, String> map = new CompactMap<>();
        map.put("k1", "v1");
        map.put("k2", "v2");
        Collection<String> values = map.values();
        assertTrue(values.contains("v1"));
        assertTrue(values.contains("v2"));
        assertEquals(2, values.size());

        // remove via iterator
        Iterator<String> it = values.iterator();
        while (it.hasNext()) {
            if ("v1".equals(it.next())) {
                it.remove();
            }
        }
        assertFalse(map.containsValue("v1"));
        assertEquals(1, map.size());
    }

    @Test
    public void testSourceMapInitialisationViaBuilder() {
        Map<String, Integer> source = new HashMap<>();
        source.put("a", 10);
        source.put("b", 20);

        CompactMap<String, Integer> map = CompactMap.<String, Integer>builder()
                .sourceMap(source)
                .compactSize(5)
                .build();

        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(10), map.get("a"));
        assertEquals(Integer.valueOf(20), map.get("b"));
    }

    @Test
    public void testCompactMapComparatorBehaviour() {
        CompactMap.CompactMapComparator comp = new CompactMap.CompactMapComparator(true, false);
        // case‑insensitive compare
        assertEquals(0, comp.compare("ABC", "abc"));
        // reverse ordering
        CompactMap.CompactMapComparator revComp = new CompactMap.CompactMapComparator(false, true);
        assertTrue(revComp.compare("a", "b") > 0);
    }

    @Test
    public void testRemoveFromSingleEntryAndTransitionToEmpty() {
        CompactMap<String, String> map = new CompactMap<>();
        map.put("only", "value");
        assertEquals(1, map.size());
        assertEquals("value", map.remove("only"));
        assertTrue(map.isEmpty());
        assertEquals(CompactMap.LogicalValueType.EMPTY, logicalType(map));
    }

    @Test
    public void testRemoveFromCompactArrayToSingleEntry() {
        CompactMap<String, Integer> map = CompactMap.<String, Integer>builder()
                .compactSize(5)
                .build();

        map.put("x", 1);
        map.put("y", 2);
        // currently ARRAY state with two entries
        assertEquals(CompactMap.LogicalValueType.ARRAY, logicalType(map));

        // remove one entry, should transition back to single entry (ENTRY or OBJECT)
        map.remove("x");
        assertEquals(1, map.size());
        assertTrue(map.containsKey("y"));
        CompactMap.LogicalValueType type = logicalType(map);
        assertTrue(type == CompactMap.LogicalValueType.ENTRY || type == CompactMap.LogicalValueType.OBJECT);
    }

    @Test
    public void testClearResetsState() {
        CompactMap<String, String> map = new CompactMap<>();
        map.put("k", "v");
        assertFalse(map.isEmpty());
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertEquals(CompactMap.LogicalValueType.EMPTY, logicalType(map));
    }

    @Test
    public void testToStringContainsEntries() {
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        String s = map.toString();
        assertTrue(s.contains("one=1"));
        assertTrue(s.contains("two=2"));
        assertTrue(s.startsWith("{") && s.endsWith("}"));
    }
}
