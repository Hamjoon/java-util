package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import java.util.*;

public class CompactMapTest {

    private CompactMap<String, String> map;

    @Before
    public void setUp() {
        map = new CompactMap<>();
    }

    /* --------------------------------------------------------------------- *
     *  1.  Basic empty‑map behaviour
     * --------------------------------------------------------------------- */
    @Test
    public void testEmptyMap() {
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
        assertNull(map.get("any"));
        assertFalse(map.containsKey("any"));
        assertFalse(map.containsValue("any"));
        assertEquals("{}", map.toString());
    }

    /* --------------------------------------------------------------------- *
     *  2.  Single entry where key == getSingleValueKey() ("key")
     * --------------------------------------------------------------------- */
    @Test
    public void testSingleEntryWithDefaultKey() {
        String value = "singleValue";
        map.put("key", value);               // default getSingleValueKey() is "key"
        assertEquals(1, map.size());
        assertFalse(map.isEmpty());
        assertTrue(map.containsKey("key"));
        assertEquals(value, map.get("key"));
        assertTrue(map.containsValue(value));

        // remove
        String removed = map.remove("key");
        assertEquals(value, removed);
        assertTrue(map.isEmpty());
    }

    /* --------------------------------------------------------------------- *
     *  3.  Single entry with a non‑default key (uses CompactMapEntry)
     * --------------------------------------------------------------------- */
    @Test
    public void testSingleEntryDifferentKey() {
        map.put("a", "alpha");
        assertEquals(1, map.size());
        assertTrue(map.containsKey("a"));
        assertEquals("alpha", map.get("a"));
        assertTrue(map.entrySet().iterator().hasNext());

        // overwrite should return previous value
        String old = map.put("a", "beta");
        assertEquals("alpha", old);
        assertEquals("beta", map.get("a"));
    }

    /* --------------------------------------------------------------------- *
     *  4.  Transition to array state (2 entries)
     * --------------------------------------------------------------------- */
    @Test
    public void testArrayStateTwoEntries() {
        map.put("a", "1");
        map.put("b", "2");
        assertEquals(2, map.size());
        assertTrue(map.containsKey("a"));
        assertTrue(map.containsKey("b"));
        assertEquals("1", map.get("a"));
        assertEquals("2", map.get("b"));

        // remove one entry – should shrink back to single entry
        String removed = map.remove("a");
        assertEquals("1", removed);
        assertEquals(1, map.size());
        assertFalse(map.containsKey("a"));
        assertTrue(map.containsKey("b"));
    }

    /* --------------------------------------------------------------------- *
     *  5.  Transition from array to map (size > compactSize)
     * --------------------------------------------------------------------- */
    @Test
    public void testArrayToMapTransition() {
        // default compactSize is 80 – insert 81 entries
        for (int i = 0; i < 81; i++) {
            map.put("k" + i, "v" + i);
        }
        assertEquals(81, map.size());
        assertTrue(map.containsKey("k0"));
        assertTrue(map.containsKey("k80"));
        assertEquals("v0", map.get("k0"));
        assertEquals("v80", map.get("k80"));
    }

    /* --------------------------------------------------------------------- *
     *  6.  Transition back from map to array (size drops to compactSize)
     * --------------------------------------------------------------------- */
    @Test
    public void testMapToArrayTransition() {
        // create map state first
        for (int i = 0; i < 81; i++) {
            map.put("k" + i, "v" + i);
        }
        assertEquals(81, map.size());

        // remove one entry – size becomes 80 (compactSize) and should switch back to array
        map.remove("k0");
        assertEquals(80, map.size());
        assertFalse(map.containsKey("k0"));
        assertTrue(map.containsKey("k1"));
    }

    /* --------------------------------------------------------------------- *
     *  7.  putAll handling – null argument and large collection
     * --------------------------------------------------------------------- */
    @Test
    public void testPutAllNullAndLarge() {
        // null argument – should be a no‑op, not throw
        map.putAll(null);
        assertEquals(0, map.size());

        // large map that forces map state
        Map<String, String> big = new HashMap<>();
        for (int i = 0; i < 85; i++) {
            big.put("x" + i, "y" + i);
        }
        map.putAll(big);
        assertEquals(85, map.size());
        assertTrue(map.containsKey("x84"));
        assertEquals("y84", map.get("x84"));
    }

    /* --------------------------------------------------------------------- *
     *  8.  Null key and null value support
     * --------------------------------------------------------------------- */
    @Test
    public void testNullKeyAndValue() {
        map.put(null, null);
        assertEquals(1, map.size());
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue(null));
        assertNull(map.get(null));

        // overwrite null key with a real value
        String old = map.put(null, "notNull");
        assertNull(old);
        assertEquals("notNull", map.get(null));
    }

    /* --------------------------------------------------------------------- *
     *  9.  equals() and hashCode() consistency with a regular HashMap
     * --------------------------------------------------------------------- */
    @Test
    public void testEqualsAndHashCode() {
        Map<String, String> reference = new HashMap<>();
        reference.put("a", "1");
        reference.put("b", "2");
        reference.put(null, "nullKey");

        for (Map.Entry<String, String> e : reference.entrySet()) {
            map.put(e.getKey(), e.getValue());
        }

        assertTrue(map.equals(reference));
        assertTrue(reference.equals(map));
        assertEquals(reference.hashCode(), map.hashCode());
    }

    /* --------------------------------------------------------------------- *
     * 10.  Unsupported operations: minus() and plus()
     * --------------------------------------------------------------------- */
    @Test(expected = UnsupportedOperationException.class)
    public void testMinusUnsupported() {
        map.minus("anything");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testPlusUnsupported() {
        map.plus("anything");
    }

    /* --------------------------------------------------------------------- *
     * 11.  Iterator basic behaviour and fail‑fast detection
     * --------------------------------------------------------------------- */
    @Test
    public void testIteratorBasicAndFailFast() {
        map.put("a", "1");
        map.put("b", "2");
        Iterator<String> keyIter = map.keySet().iterator();

        assertTrue(keyIter.hasNext());
        String first = keyIter.next();
        assertNotNull(first);

        // modify map after iterator creation – next() should throw CME
        map.put("c", "3");
        try {
            keyIter.next();
            fail("Expected ConcurrentModificationException");
        } catch (ConcurrentModificationException expected) {
            // ok
        }

        // test iterator.remove illegal state
        Iterator<String> iter = map.keySet().iterator();
        try {
            iter.remove();
            fail("Expected IllegalStateException");
        } catch (IllegalStateException expected) {
            // ok
        }

        // proper remove
        iter = map.keySet().iterator();
        String k = iter.next();
        iter.remove();
        assertFalse(map.containsKey(k));
        assertEquals(1, map.size());
    }

    /* --------------------------------------------------------------------- *
     * 12.  Copy iterator path (force SortedMap to trigger copy iterator)
     * --------------------------------------------------------------------- */
    private static class CopyIterMap extends CompactMap<String, String> {
        @Override
        protected Map<String, String> getNewMap() {
            // TreeMap implements SortedMap → useCopyIterator() will be true
            return new java.util.TreeMap<>();
        }
    }

    @Test
    public void testCopyIteratorPath() {
        CopyIterMap cmap = new CopyIterMap();
        cmap.put("a", "1");
        cmap.put("b", "2");

        // Because TreeMap is SortedMap, useCopyIterator() == true, so we get Copy* iterators
        Iterator<String> keyIter = cmap.keySet().iterator();
        Set<String> collected = new HashSet<>();
        while (keyIter.hasNext()) {
            collected.add(keyIter.next());
        }
        assertEquals(new HashSet<>(Arrays.asList("a", "b")), collected);
    }

    /* --------------------------------------------------------------------- *
     * 13.  toString formatting
     * --------------------------------------------------------------------- */
    @Test
    public void testToString() {
        assertEquals("{}", map.toString());
        map.put("x", "y");
        assertEquals("{x=y}", map.toString());

        map.put("self", null);
        // map may contain (this Map) placeholder only when key/value is the map itself – not exercised here
        String s = map.toString();
        assertTrue(s.contains("x=y"));
        assertTrue(s.contains("self=null"));
    }
}
