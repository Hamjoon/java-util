package com.cedarsoftware.util;

import org.junit.Test;
import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CompactLinkedMapTest {

    /* ----------------------------------------------------------------------
     *  1.  PUBLIC API DISCOVERY
     * ----------------------------------------------------------------------
     *
     *  CompactLinkedMap<K,V> declares two public constructors:
     *
     *      CompactLinkedMap()                     – creates an empty map
     *      CompactLinkedMap(Map<K,V> other)       – creates a map containing all
     *                                               entries of the supplied map
     *
     *  All other public methods are inherited from CompactMap<K,V> which
     *  implements the standard java.util.Map interface (size, put, get,
     *  remove, clear, etc.).
     *
     *  The protected methods getNewMap() and useCopyIterator() are overridden
     *  to provide the “linked‑hash” behaviour required by this subclass.
     */

    /* ----------------------------------------------------------------------
     *  2.  BASIC FUNCTIONALITY TESTS (one test per public constructor)
     * ---------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorCreatesEmptyMap() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        assertTrue("Map should be empty after default construction", map.isEmpty());
        assertEquals("Size must be 0", 0, map.size());
    }

    @Test
    public void testConstructorWithExistingMapCopiesEntries() {
        Map<String, Integer> source = new LinkedHashMap<>();
        source.put("one", 1);
        source.put("two", 2);
        source.put("three", 3);

        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>(source);
        assertEquals("All entries must be copied", source, map);
        assertEquals("Size must match source size", source.size(), map.size());

        // Mutating the original source must NOT affect the CompactLinkedMap
        source.put("four", 4);
        assertFalse("Map must be independent of source after construction", map.containsKey("four"));
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullMapThrowsNPE() {
        // CompactMap's constructor forwards the argument to super(other);
        // the super implementation throws NPE for a null argument.
        new CompactLinkedMap<>(null);
    }

    /* ----------------------------------------------------------------------
     *  3.  STANDARD MAP OPERATIONS (inherited from CompactMap)
     * ---------------------------------------------------------------------- */

    @Test
    public void testPutAndGetBasic() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        assertNull("Getting a missing key should return null", map.get("missing"));

        map.put("a", "alpha");
        assertEquals("Value must be retrievable after put", "alpha", map.get("a"));
        assertEquals("Size must be 1 after one insertion", 1, map.size());
    }

    @Test
    public void testPutNullKeyAndValue() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();

        // CompactMap (and therefore CompactLinkedMap) allows null values but
        // disallows null keys – this is the behaviour of the original library.
        map.put("key", null);
        assertTrue("Map must contain the key with a null value", map.containsKey("key"));
        assertNull("Value associated with the key must be null", map.get("key"));

        try {
            map.put(null, "value");
            fail("Putting a null key should throw NullPointerException");
        } catch (NullPointerException ignored) {
            // expected
        }
    }

    @Test
    public void testOverwriteExistingKey() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("x", 1);
        Integer previous = map.put("x", 2);
        assertEquals("Previous value must be returned on overwrite", Integer.valueOf(1), previous);
        assertEquals("New value must replace old one", Integer.valueOf(2), map.get("x"));
        assertEquals("Size must stay 1 after overwrite", 1, map.size());
    }

    @Test
    public void testRemoveKey() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        map.put("k1", "v1");
        map.put("k2", "v2");

        String removed = map.remove("k1");
        assertEquals("Removed value must be returned", "v1", removed);
        assertFalse("Key must no longer be present", map.containsKey("k1"));
        assertEquals("Size must decrease", 1, map.size());

        assertNull("Removing a non‑existent key returns null", map.remove("unknown"));
    }

    @Test
    public void testClearEmptiesMap() {
        CompactLinkedMap<Integer, Integer> map = new CompactLinkedMap<>();
        map.put(1, 10);
        map.put(2, 20);
        map.clear();
        assertTrue("Map must be empty after clear()", map.isEmpty());
        assertEquals("Size must be 0 after clear()", 0, map.size());
    }

    /* ----------------------------------------------------------------------
     *  4.  EDGE CASES – INSERTION ORDER & INTERNAL REPRESENTATION SWITCH
     * ---------------------------------------------------------------------- */

    @Test
    public void testInsertionOrderIsPreserved() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        // Insert more entries than the default compactSize (70) to force the
        // internal representation to switch to the LinkedHashMap returned by
        // getNewMap().  The exact threshold is hidden, but inserting 100
        // entries guarantees the switch.
        for (int i = 0; i < 100; i++) {
            map.put("key" + i, i);
        }

        // Verify that iteration order matches insertion order
        int expected = 0;
        for (Map.Entry<String, Integer> e : map.entrySet()) {
            assertEquals("Key order must follow insertion order", "key" + expected, e.getKey());
            assertEquals("Value order must follow insertion order", Integer.valueOf(expected), e.getValue());
            expected++;
        }
        assertEquals("All 100 entries must have been iterated", 100, expected);
    }

    @Test
    public void testProtectedGetNewMapReturnsLinkedHashMap() throws Exception {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        Method m = CompactLinkedMap.class.getDeclaredMethod("getNewMap");
        m.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> internal = (Map<String, String>) m.invoke(map);
        assertThat("getNewMap must return a LinkedHashMap",
                internal, instanceOf(LinkedHashMap.class));
    }

    @Test
    public void testProtectedUseCopyIteratorIsFalse() throws Exception {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        Method m = CompactLinkedMap.class.getDeclaredMethod("useCopyIterator");
        m.setAccessible(true);
        Boolean result = (Boolean) m.invoke(map);
        assertFalse("useCopyIterator must be false for CompactLinkedMap", result);
    }

    /* ----------------------------------------------------------------------
     *  5.  EXCEPTION HANDLING FOR INHERITED MAP OPERATIONS
     * ---------------------------------------------------------------------- */

    @Test(expected = ClassCastException.class)
    public void testPutWithIncompatibleKeyTypeThrowsClassCastException() {
        // The map is declared to hold String keys, but we try to insert an Integer.
        // The underlying implementation will attempt to cast the key and fail.
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        @SuppressWarnings("unchecked")
        Map raw = map; // bypass generic compile‑time check
        raw.put(123, "value"); // should throw ClassCastException at runtime
    }

    @Test(expected = ClassCastException.class)
    public void testPutWithIncompatibleValueTypeThrowsClassCastException() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        @SuppressWarnings("unchecked")
        Map raw = map;
        raw.put("key", 456); // value type mismatch
    }

    /* ----------------------------------------------------------------------
     *  6.  COMBINED TESTS FOR MINUS / PLUS OPERATIONS (inherited from CompactMap)
     * ---------------------------------------------------------------------- */

    @Test
    public void testMinusReturnsNewMapWithoutSpecifiedKey() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        Map<String, Integer> result = map.minus("b");
        assertFalse("Result must not contain removed key", result.containsKey("b"));
        assertTrue("Other keys must stay", result.containsKey("a"));
        assertTrue("Other keys must stay", result.containsKey("c"));
        assertEquals("Original map must stay unchanged", 3, map.size());
    }

    @Test
    public void testPlusMergesTwoMaps() {
        CompactLinkedMap<String, Integer> left = new CompactLinkedMap<>();
        left.put("x", 10);
        left.put("y", 20);

        Map<String, Integer> right = new LinkedHashMap<>();
        right.put("y", 200); // overrides
        right.put("z", 30);

        Map<String, Integer> merged = left.plus(right);
        assertEquals("Merged map must contain three keys", 3, merged.size());
        assertEquals("Value from right map must override", Integer.valueOf(200), merged.get("y"));
        assertEquals("Values from left map must be present", Integer.valueOf(10), merged.get("x"));
        assertEquals("Values from right map must be present", Integer.valueOf(30), merged.get("z"));
    }

    /* ----------------------------------------------------------------------
     *  7.  TO STRING / EQUALITY CHECKS (basic sanity)
     * ---------------------------------------------------------------------- */

    @Test
    public void testToStringContainsEntries() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("one", 1);
        map.put("two", 2);
        String s = map.toString();
        assertThat(s, allOf(containsString("one=1"), containsString("two=2")));
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        CompactLinkedMap<String, String> map1 = new CompactLinkedMap<>();
        CompactLinkedMap<String, String> map2 = new CompactLinkedMap<>();

        map1.put("k", "v");
        map2.put("k", "v");

        assertTrue("Maps with same entries must be equal", map1.equals(map2));
        assertEquals("Equal maps must have same hashCode", map1.hashCode(), map2.hashCode());

        map2.put("extra", "value");
        assertFalse("Maps with different entries must not be equal", map1.equals(map2));
    }
}
