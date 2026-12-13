package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.BiFunction;
import java.util.function.Function;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMapTest {

    /**
     * Simple concrete implementation of the abstract map using a ConcurrentHashMap as the
     * backing store. This class is only for testing purposes.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        TestMap() {
            super(new ConcurrentHashMap<>());
        }

        TestMap(ConcurrentMap<Object, Object> backing) {
            super(backing);
        }
    }

    private TestMap<String, String> map;

    @Before
    public void setUp() {
        map = new TestMap<>();
    }

    /* --------------------------------------------------------------------- */
    /*  Basic Map Operations                                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testPutAndGet_WithNullKeyAndValue() {
        // put null key
        assertNull(map.put(null, "nullKey"));
        assertEquals("nullKey", map.get(null));

        // put null value
        assertNull(map.put("key", null));
        assertNull(map.get("key"));

        // replace existing null key/value
        assertEquals("nullKey", map.put(null, "newNullKey"));
        assertEquals("newNullKey", map.get(null));
    }

    @Test
    public void testSizeAndIsEmpty() {
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());

        map.put("a", "1");
        map.put(null, "nullKey");
        map.put("b", null);

        assertFalse(map.isEmpty());
        assertEquals(3, map.size());
    }

    @Test
    public void testContainsKeyAndContainsValue() {
        map.put("foo", "bar");
        map.put(null, "nullKey");
        map.put("nullVal", null);

        assertTrue(map.containsKey("foo"));
        assertTrue(map.containsKey(null));
        assertFalse(map.containsKey("missing"));

        assertTrue(map.containsValue("bar"));
        assertTrue(map.containsValue(null));
        assertFalse(map.containsValue("missing"));
    }

    @Test
    public void testRemove() {
        map.put("x", "y");
        map.put(null, "nullKey");
        map.put("z", null);

        assertEquals("y", map.remove("x"));
        assertNull(map.remove("x")); // already removed

        assertEquals("nullKey", map.remove(null));
        assertNull(map.remove(null)); // already removed

        assertNull(map.remove("z"));
        assertNull(map.get("z"));
    }

    @Test
    public void testPutAllAndClear() {
        Map<String, String> source = new HashMap<>();
        source.put("a", "1");
        source.put(null, "nullKey");
        source.put("b", null);

        map.putAll(source);
        assertEquals(3, map.size());
        assertEquals("1", map.get("a"));
        assertEquals("nullKey", map.get(null));
        assertNull(map.get("b"));

        map.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    public void testGetOrDefault() {
        map.put("present", "value");
        assertEquals("value", map.getOrDefault("present", "default"));
        assertEquals("default", map.getOrDefault("absent", "default"));
        // Null key/value handling
        map.put(null, null);
        assertNull(map.getOrDefault(null, "default"));
    }

    @Test
    public void testPutIfAbsent() {
        map.put("k", "v1");
        assertEquals("v1", map.putIfAbsent("k", "v2"));
        assertEquals("v1", map.get("k"));

        assertNull(map.putIfAbsent("new", "vNew"));
        assertEquals("vNew", map.get("new"));

        // null key/value
        assertNull(map.putIfAbsent(null, null));
        assertNull(map.get(null));
    }

    @Test
    public void testRemoveKeyValuePair() {
        map.put("k", "v");
        assertTrue(map.remove("k", "v"));
        assertFalse(map.remove("k", "v")); // already removed

        map.put(null, null);
        assertTrue(map.remove(null, null));
        assertFalse(map.remove(null, null));
    }

    @Test
    public void testReplaceTwoArgAndThreeArg() {
        map.put("k", "old");
        // three-arg replace success
        assertTrue(map.replace("k", "old", "new"));
        assertEquals("new", map.get("k"));
        // three-arg replace failure
        assertFalse(map.replace("k", "old", "new2"));
        assertEquals("new", map.get("k"));

        // two-arg replace (replace value)
        assertEquals("new", map.replace("k", "replaced"));
        assertEquals("replaced", map.get("k"));

        // null handling
        map.put(null, null);
        assertTrue(map.replace(null, null, "v"));
        assertEquals("v", map.get(null));
    }

    /* --------------------------------------------------------------------- */
    /*  Compute, Merge, and Related Operations                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testComputeIfAbsent() {
        // key absent -> compute
        String result = map.computeIfAbsent("c", k -> "computed");
        assertEquals("computed", result);
        assertEquals("computed", map.get("c"));

        // key present with non-null value -> no recompute
        map.put("c", "present");
        result = map.computeIfAbsent("c", k -> "newValue");
        assertEquals("present", result);
        assertEquals("present", map.get("c"));

        // key present with null value -> compute
        map.put("nullVal", null);
        result = map.computeIfAbsent("nullVal", k -> "filled");
        assertEquals("filled", result);
        assertEquals("filled", map.get("nullVal"));

        // mapping function returns null -> mapping removed
        map.put("removeMe", null);
        result = map.computeIfAbsent("removeMe", k -> null);
        assertNull(result);
        assertFalse(map.containsKey("removeMe"));
    }

    @Test(expected = NullPointerException.class)
    public void testComputeIfAbsent_NullFunction() {
        map.computeIfAbsent("x", null);
    }

    @Test
    public void testCompute() {
        map.put("a", "1");
        // replace existing value
        String newVal = map.compute("a", (k, v) -> v + "2");
        assertEquals("12", newVal);
        assertEquals("12", map.get("a"));

        // compute on missing key
        newVal = map.compute("b", (k, v) -> "init");
        assertEquals("init", newVal);
        assertEquals("init", map.get("b"));

        // compute returning null removes entry
        map.compute("b", (k, v) -> null);
        assertFalse(map.containsKey("b"));
    }

    @Test
    public void testMerge() {
        // simple merge when key absent
        String merged = map.merge("k1", "v1", (oldV, newV) -> oldV + newV);
        assertEquals("v1", merged);
        assertEquals("v1", map.get("k1"));

        // merge when key present
        map.put("k1", "v2");
        merged = map.merge("k1", "v3", (oldV, newV) -> oldV + "+" + newV);
        assertEquals("v2+v3", merged);
        assertEquals("v2+v3", map.get("k1"));

        // merge function returns null -> entry removed
        map.merge("k1", "any", (oldV, newV) -> null);
        assertFalse(map.containsKey("k1"));
    }

    @Test(expected = NullPointerException.class)
    public void testMerge_NullRemappingFunction() {
        map.merge("x", "y", null);
    }

    @Test(expected = NullPointerException.class)
    public void testMerge_NullValue() {
        map.merge("x", null, (a, b) -> a);
    }

    /* --------------------------------------------------------------------- */
    /*  Collection Views (values, keySet, entrySet)                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testValuesCollection() {
        map.put("a", "1");
        map.put(null, null);
        map.put("b", "2");

        Collection<String> values = map.values();
        assertEquals(3, values.size());
        assertTrue(values.contains("1"));
        assertTrue(values.contains(null));
        assertTrue(values.contains("2"));

        // remove via iterator
        Iterator<String> it = values.iterator();
        while (it.hasNext()) {
            if (it.next() == null) {
                it.remove();
            }
        }
        assertFalse(map.containsValue(null));
        assertEquals(2, map.size());
    }

    @Test
    public void testKeySetCollection() {
        map.put("a", "1");
        map.put(null, "nullKey");
        map.put("b", null);

        Set<String> keys = map.keySet();
        assertEquals(3, keys.size());
        assertTrue(keys.contains("a"));
        assertTrue(keys.contains(null));
        assertTrue(keys.contains("b"));

        // test remove via keySet
        assertTrue(keys.remove(null));
        assertFalse(map.containsKey(null));
        assertEquals(2, map.size());
    }

    @Test
    public void testEntrySetCollection() {
        map.put("x", "y");
        map.put(null, null);
        map.put("z", "w");

        Set<Map.Entry<String, String>> entries = map.entrySet();
        assertEquals(3, entries.size());

        // verify entry contents
        for (Map.Entry<String, String> e : entries) {
            if (e.getKey() == null) {
                assertNull(e.getValue());
            } else if (e.getKey().equals("x")) {
                assertEquals("y", e.getValue());
            } else if (e.getKey().equals("z")) {
                assertEquals("w", e.getValue());
            } else {
                fail("Unexpected entry: " + e);
            }
        }

        // test setValue via entry
        for (Map.Entry<String, String> e : entries) {
            if ("x".equals(e.getKey())) {
                e.setValue("newY");
            }
        }
        assertEquals("newY", map.get("x"));

        // test remove via entrySet
        Map.Entry<String, String> toRemove = null;
        for (Map.Entry<String, String> e : entries) {
            if (e.getKey() == null) {
                toRemove = e;
                break;
            }
        }
        assertNotNull(toRemove);
        assertTrue(entries.remove(toRemove));
        assertFalse(map.containsKey(null));
        assertEquals(2, map.size());
    }

    /* --------------------------------------------------------------------- */
    /*  Equality, HashCode, ToString                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCode() {
        map.put("a", "1");
        map.put(null, null);
        map.put("b", "2");

        // Build an equivalent map using a regular HashMap (null handling)
        Map<String, String> other = new HashMap<>();
        other.put("a", "1");
        other.put(null, null);
        other.put("b", "2");

        assertTrue(map.equals(other));
        assertTrue(other.equals(map));

        // hash codes should match
        assertEquals(map.hashCode(), other.hashCode());

        // modify other -> inequality
        other.put("c", "3");
        assertFalse(map.equals(other));
    }

    @Test
    public void testToString() {
        map.put("one", "1");
        map.put(null, null);
        map.put("two", "2");

        String s = map.toString();
        // The exact ordering is not guaranteed, but the string must contain all entries
        assertTrue(s.startsWith("{"));
        assertTrue(s.endsWith("}"));
        assertTrue(s.contains("one=1"));
        assertTrue(s.contains("null=null"));
        assertTrue(s.contains("two=2"));
        // Ensure commas separate entries
        assertTrue(s.contains(","));
    }

    /* --------------------------------------------------------------------- */
    /*  Additional Edge Cases                                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConcurrentMapSpecificMethods() {
        // putIfAbsent with null key/value
        assertNull(map.putIfAbsent(null, null));
        assertNull(map.get(null));

        // replace with null oldValue (should succeed)
        map.put("k", null);
        assertTrue(map.replace("k", null, "v"));
        assertEquals("v", map.get("k"));
    }

    @Test
    public void testEntrySetContainsAndRemove() {
        map.put("x", "y");
        Map.Entry<String, String> entry = new AbstractMap.SimpleEntry<>("x", "y");
        Set<Map.Entry<String, String>> entrySet = map.entrySet();

        assertTrue(entrySet.contains(entry));
        assertTrue(entrySet.remove(entry));
        assertFalse(map.containsKey("x"));
    }
}
