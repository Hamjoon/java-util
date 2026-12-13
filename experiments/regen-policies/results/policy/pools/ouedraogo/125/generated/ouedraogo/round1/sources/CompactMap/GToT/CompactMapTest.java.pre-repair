package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.*;

public class CompactMapTest {

    private CompactMap<String, Object> map;

    @Before
    public void setUp() {
        map = new CompactMap<>();
    }

    /* --------------------------------------------------------------------- */
    /*  Basic size / emptiness tests                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEmptyMapSizeAndIsEmpty() {
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
    }

    @Test
    public void testSingleEntrySize() {
        map.put("a", 1);
        assertEquals(1, map.size());
        assertFalse(map.isEmpty());
    }

    @Test
    public void testSingleEntryWithDefaultSingleValueKey() {
        // default single value key is "id"
        map.put("id", "single");
        assertEquals(1, map.size());
        assertEquals("single", map.get("id"));
    }

    /* --------------------------------------------------------------------- */
    /*  containsKey / containsValue                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testContainsKeyAndValueInVariousStates() {
        // empty
        assertFalse(map.containsKey("x"));
        assertFalse(map.containsValue(10));

        // single entry
        map.put("key1", "val1");
        assertTrue(map.containsKey("key1"));
        assertTrue(map.containsValue("val1"));
        assertFalse(map.containsKey("key2"));
        assertFalse(map.containsValue("val2"));

        // add entries to trigger compact array (compactSize default 70, we use small size)
        CompactMap<String, Integer> small = CompactMap.<String, Integer>builder()
                .compactSize(2)               // force array after 2 entries
                .build();
        small.put("a", 1);
        small.put("b", 2);
        assertTrue(small.containsKey("a"));
        assertTrue(small.containsValue(2));
        assertFalse(small.containsKey("c"));
    }

    @Test
    public void testNullKeyAndNullValue() {
        map.put(null, "nullKey");
        assertTrue(map.containsKey(null));
        assertEquals("nullKey", map.get(null));

        map.put("nullVal", null);
        assertTrue(map.containsKey("nullVal"));
        assertNull(map.get("nullVal"));
        assertTrue(map.containsValue(null));
    }

    /* --------------------------------------------------------------------- */
    /*  get / put behavior across storage transitions                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testPutAndGetTransitions() {
        CompactMap<String, Integer> cm = CompactMap.<String, Integer>builder()
                .compactSize(2)   // small threshold to trigger transition
                .build();

        // first entry (empty -> single)
        cm.put("first", 10);
        assertEquals(Integer.valueOf(10), cm.get("first"));
        assertEquals(1, cm.size());

        // second entry (single -> array)
        cm.put("second", 20);
        assertEquals(Integer.valueOf(20), cm.get("second"));
        assertEquals(2, cm.size());

        // third entry (array -> backing map)
        cm.put("third", 30);
        assertEquals(Integer.valueOf(30), cm.get("third"));
        assertEquals(3, cm.size());

        // verify all values are present
        assertEquals(Integer.valueOf(10), cm.get("first"));
        assertEquals(Integer.valueOf(20), cm.get("second"));
    }

    @Test
    public void testRemoveTransitionsBackToSingle() {
        CompactMap<String, Integer> cm = CompactMap.<String, Integer>builder()
                .compactSize(2)
                .build();

        cm.put("a", 1);
        cm.put("b", 2); // now array of 2
        assertEquals(2, cm.size());

        // remove one key, should go back to single entry
        cm.remove("a");
        assertEquals(1, cm.size());
        assertEquals(Integer.valueOf(2), cm.get("b"));
    }

    @Test
    public void testRemoveFromBackingMapBackToArray() {
        CompactMap<String, Integer> cm = CompactMap.<String, Integer>builder()
                .compactSize(2)
                .build();

        // fill to map storage
        cm.put("a", 1);
        cm.put("b", 2);
        cm.put("c", 3); // now map storage
        assertEquals(3, cm.size());

        // remove until size equals compactSize (2) – should transition back to array
        cm.remove("c");
        assertEquals(2, cm.size());
        // internal state is array; we test behavior by adding another entry and checking order
        cm.put("d", 4);
        assertEquals(Integer.valueOf(4), cm.get("d"));
    }

    /* --------------------------------------------------------------------- */
    /*  Builder validation and error handling                                  */
    /* --------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testBuilderRejectsCompactSizeBelowTwo() {
        CompactMap.<String, Integer>builder()
                .compactSize(1)   // invalid
                .build();
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBuilderRejectsUnsupportedMapType() {
        CompactMap.<String, Integer>builder()
                .mapType(IdentityHashMap.class) // not supported
                .build();
    }

    @Test
    public void testBuilderWithSourceMap() {
        Map<String, Integer> src = new HashMap<>();
        src.put("x", 100);
        src.put("y", 200);

        CompactMap<String, Integer> cm = CompactMap.<String, Integer>builder()
                .sourceMap(src)
                .build();

        assertEquals(2, cm.size());
        assertEquals(Integer.valueOf(100), cm.get("x"));
        assertEquals(Integer.valueOf(200), cm.get("y"));
    }

    @Test
    public void testBuilderCaseInsensitiveSortedMap() {
        CompactMap<String, Integer> cm = CompactMap.<String, Integer>builder()
                .caseSensitive(false)   // ignore case
                .sortedOrder()
                .compactSize(5)
                .build();

        cm.put("Key", 1);
        // same key with different case should overwrite
        cm.put("kEy", 2);
        assertEquals(1, cm.size());
        assertEquals(Integer.valueOf(2), cm.get("KEY"));
    }

    @Test
    public void testBuilderInsertionOrderPreservesOrder() {
        CompactMap<String, Integer> cm = CompactMap.<String, Integer>builder()
                .insertionOrder()
                .compactSize(5)
                .build();

        cm.put("first", 1);
        cm.put("second", 2);
        cm.put("third", 3);

        List<String> keys = new ArrayList<>();
        for (String k : cm.keySet()) {
            keys.add(k);
        }
        assertThat(keys, contains("first", "second", "third"));
    }

    @Test
    public void testBuilderSortedOrderNatural() {
        CompactMap<Integer, String> cm = CompactMap.<Integer, String>builder()
                .sortedOrder()
                .compactSize(5)
                .build();

        cm.put(30, "c");
        cm.put(10, "a");
        cm.put(20, "b");

        List<Integer> keys = new ArrayList<>();
        for (Integer k : cm.keySet()) {
            keys.add(k);
        }
        assertThat(keys, contains(10, 20, 30));
    }

    @Test
    public void testBuilderReverseOrder() {
        CompactMap<Integer, String> cm = CompactMap.<Integer, String>builder()
                .reverseOrder()
                .compactSize(5)
                .build();

        cm.put(1, "one");
        cm.put(3, "three");
        cm.put(2, "two");

        List<Integer> keys = new ArrayList<>();
        for (Integer k : cm.keySet()) {
            keys.add(k);
        }
        assertThat(keys, contains(3, 2, 1));
    }

    /* --------------------------------------------------------------------- */
    /*  equals / hashCode consistency                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCodeAgainstStandardMap() {
        CompactMap<String, Integer> cm = CompactMap.<String, Integer>builder()
                .compactSize(3)
                .build();

        cm.put("a", 1);
        cm.put("b", 2);
        cm.put("c", 3);

        Map<String, Integer> std = new HashMap<>();
        std.put("a", 1);
        std.put("b", 2);
        std.put("c", 3);

        assertTrue(cm.equals(std));
        assertEquals(cm.hashCode(), std.hashCode());
    }

    @Test
    public void testEqualsSelfAndDifferentTypes() {
        assertTrue(map.equals(map));
        assertFalse(map.equals("not a map"));
    }

    /* --------------------------------------------------------------------- */
    /*  Collection view behavior (keySet, values, entrySet)                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testKeySetRemoveAndClear() {
        map.put("k1", 10);
        map.put("k2", 20);
        Set<String> ks = map.keySet();

        assertTrue(ks.remove("k1"));
        assertFalse(ks.contains("k1"));
        assertEquals(1, map.size());

        ks.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    public void testValuesCollection() {
        map.put("a", "A");
        map.put("b", "B");
        Collection<Object> vals = map.values();
        assertTrue(vals.contains("A"));
        assertTrue(vals.contains("B"));
        assertEquals(2, vals.size());

        vals.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    public void testEntrySetRemoveAndRetainAll() {
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        Set<Map.Entry<String, Object>> entries = map.entrySet();

        // remove a specific entry
        Map.Entry<String, Object> e = new AbstractMap.SimpleEntry<>("two", 2);
        assertTrue(entries.remove(e));
        assertFalse(map.containsKey("two"));
        assertEquals(2, map.size());

        // retain only "one"
        Set<Map.Entry<String, Object>> retain = new HashSet<>();
        retain.add(new AbstractMap.SimpleEntry<>("one", 1));
        assertTrue(entries.retainAll(retain));
        assertEquals(1, map.size());
        assertTrue(map.containsKey("one"));
    }

    /* --------------------------------------------------------------------- */
    /*  Iterator behavior (hasNext, next, remove, concurrent modification)    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIteratorHasNextAndNext() {
        map.put("a", 1);
        map.put("b", 2);
        CompactMap<String, Integer>.CompactKeyIterator it = map.new CompactKeyIterator();

        assertTrue(it.hasNext());
        String first = it.next();
        assertTrue(first.equals("a") || first.equals("b"));
        assertTrue(it.hasNext());
        String second = it.next();
        assertNotEquals(first, second);
        assertFalse(it.hasNext());
    }

    @Test
    public void testIteratorRemove() {
        map.put("x", 10);
        map.put("y", 20);
        CompactMap<String, Integer>.CompactKeyIterator it = map.new CompactKeyIterator();

        while (it.hasNext()) {
            String k = it.next();
            if ("x".equals(k)) {
                it.remove();
            }
        }
        assertFalse(map.containsKey("x"));
        assertEquals(1, map.size());
    }

    @Test(expected = ConcurrentModificationException.class)
    public void testIteratorConcurrentModificationDetection() {
        map.put("a", 1);
        map.put("b", 2);
        CompactMap<String, Integer>.CompactKeyIterator it = map.new CompactKeyIterator();

        // modify map after iterator creation
        map.put("c", 3);
        it.next(); // should throw CME
    }

    @Test(expected = IllegalStateException.class)
    public void testIteratorRemoveWithoutNext() {
        map.put("z", 99);
        CompactMap<String, Integer>.CompactKeyIterator it = map.new CompactKeyIterator();
        it.remove(); // illegal state
    }

    /* --------------------------------------------------------------------- */
    /*  CompactMapEntry specific behavior                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCompactMapEntrySetValueWritesThroughParent() {
        CompactMap<String, Integer> cm = new CompactMap<>();
        cm.put("id", 5); // uses optimized single value storage
        // Force entry creation by putting a different key
        cm.put("other", 10);
        // Now we have an entry we can retrieve
        CompactMap<String, Integer>.CompactEntryIterator entryIt = cm.new CompactEntryIterator();
        Map.Entry<String, Integer> entry = entryIt.next();
        // Change value via setValue
        Integer old = entry.setValue(99);
        assertEquals(Integer.valueOf(10), old);
        assertEquals(Integer.valueOf(99), cm.get(entry.getKey()));
    }

    @Test
    public void testCompactMapEntryEqualsAndHashCode() {
        CompactMap<String, Integer>.CompactMapEntry e1 =
                new CompactMap<String, Integer>().new CompactMapEntry("k", 1);
        CompactMap<String, Integer>.CompactMapEntry e2 =
                new CompactMap<String, Integer>().new CompactMapEntry("k", 1);
        CompactMap<String, Integer>.CompactMapEntry e3 =
                new CompactMap<String, Integer>().new CompactMapEntry("k", 2);

        assertTrue(e1.equals(e2));
        assertEquals(e1.hashCode(), e2.hashCode());
        assertFalse(e1.equals(e3));
    }

    /* --------------------------------------------------------------------- */
    /*  CompactMapComparator edge cases                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testComparatorWithNullsAndMixedTypes() {
        CompactMap.CompactMapComparator comp = new CompactMap.CompactMapComparator(false, false);
        assertEquals(0, comp.compare(null, null));
        assertTrue(comp.compare(null, "a") > 0);
        assertTrue(comp.compare("a", null) < 0);
        assertTrue(comp.compare("a", "b") < 0);
        assertTrue(comp.compare(5, 10) < 0);
        assertTrue(comp.compare(5, "a") < 0); // class name comparison
    }

    @Test
    public void testComparatorCaseInsensitiveAndReverse() {
        CompactMap.CompactMapComparator comp = new CompactMap.CompactMapComparator(true, true);
        assertTrue(comp.compare("a", "B") > 0); // reverse order, case‑insensitive
        assertEquals(0, comp.compare("Key", "kEy"));
    }

    /* --------------------------------------------------------------------- */
    /*  toString delegating to MapUtilities (basic sanity check)               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToStringFormat() {
        map.put("one", 1);
        map.put("two", 2);
        String s = map.toString();
        // Order is unspecified for unordered map; just check it contains both mappings
        assertThat(s, allOf(containsString("one=1"), containsString("two=2")));
        assertTrue(s.startsWith("{") && s.endsWith("}"));
    }
}
