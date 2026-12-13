package com.cedarsoftware.util;

import org.junit.Test;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.*;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMapTest {

    /**
     * Simple concrete implementation of the abstract class that uses a plain
     * ConcurrentHashMap as its internal storage.
     */
    private static class SimpleMap extends AbstractConcurrentNullSafeMap<String, String> {
        SimpleMap() {
            super(new ConcurrentHashMap<>());
        }

        SimpleMap(ConcurrentMap<Object, Object> internal) {
            super(internal);
        }
    }

    // -----------------------------------------------------------------------
    // 1.  List of public methods (signatures)
    // -----------------------------------------------------------------------
    // int size()
    // boolean isEmpty()
    // boolean containsKey(Object key)
    // boolean containsValue(Object value)
    // String get(Object key)
    // String put(String key, String value)
    // String remove(Object key)
    // void putAll(Map<? extends String, ? extends String> m)
    // void clear()
    // String getOrDefault(Object key, String defaultValue)
    // String putIfAbsent(String key, String value)
    // boolean remove(Object key, Object value)
    // boolean replace(String key, String oldValue, String newValue)
    // String replace(String key, String value)
    // String computeIfAbsent(String key, Function<? super String, ? extends String> mappingFunction)
    // String compute(String key, BiFunction<? super String, ? super String, ? extends String> remappingFunction)
    // String merge(String key, String value, BiFunction<? super String, ? super String, ? extends String> remappingFunction)
    // Collection<String> values()
    // Set<String> keySet()
    // Set<Map.Entry<String, String>> entrySet()
    // boolean equals(Object o)
    // int hashCode()
    // String toString()

    // -----------------------------------------------------------------------
    // 2.  Basic test cases for each public method
    // -----------------------------------------------------------------------

    @Test
    public void testSizeAndIsEmpty() {
        SimpleMap map = new SimpleMap();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());

        map.put("a", "1");
        assertFalse(map.isEmpty());
        assertEquals(1, map.size());
    }

    @Test
    public void testContainsKeyAndContainsValue() {
        SimpleMap map = new SimpleMap();
        map.put("k1", "v1");
        map.put(null, "nullKey"); // null key is allowed
        map.put("kNull", null);    // null value is allowed

        assertTrue(map.containsKey("k1"));
        assertTrue(map.containsKey(null));
        assertFalse(map.containsKey("missing"));

        assertTrue(map.containsValue("v1"));
        assertTrue(map.containsValue(null));
        assertFalse(map.containsValue("missing"));
    }

    @Test
    public void testGetAndPut() {
        SimpleMap map = new SimpleMap();
        assertNull(map.put("x", "y"));
        assertEquals("y", map.get("x"));
        assertNull(map.get("missing"));

        // null key/value handling
        map.put(null, null);
        assertNull(map.get(null));
    }

    @Test
    public void testRemove() {
        SimpleMap map = new SimpleMap();
        map.put("a", "1");
        map.put(null, "nullKey");
        assertEquals("1", map.remove("a"));
        assertNull(map.remove("a")); // already removed

        // remove with null key
        assertEquals("nullKey", map.remove(null));
        assertNull(map.remove(null));
    }

    @Test
    public void testPutAllAndClear() {
        SimpleMap map = new SimpleMap();
        Map<String, String> source = new HashMap<>();
        source.put("one", "1");
        source.put(null, "nullKey");
        source.put("nullVal", null);
        map.putAll(source);

        assertEquals(3, map.size());
        assertTrue(map.containsKey(null));
        assertTrue(map.containsKey("nullVal"));
        assertTrue(map.containsValue(null));

        map.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    public void testGetOrDefault() {
        SimpleMap map = new SimpleMap();
        map.put("a", "alpha");
        assertEquals("alpha", map.getOrDefault("a", "default"));
        assertEquals("default", map.getOrDefault("missing", "default"));
    }

    @Test
    public void testPutIfAbsent() {
        SimpleMap map = new SimpleMap();
        assertNull(map.putIfAbsent("k", "v1"));
        assertEquals("v1", map.putIfAbsent("k", "v2")); // returns existing
        assertEquals("v1", map.get("k"));
    }

    @Test
    public void testConditionalRemove() {
        SimpleMap map = new SimpleMap();
        map.put("k", "v");
        assertFalse(map.remove("k", "wrong"));
        assertTrue(map.remove("k", "v"));
        assertFalse(map.remove("missing", "any"));
    }

    @Test
    public void testReplaceConditional() {
        SimpleMap map = new SimpleMap();
        map.put("k", "old");
        assertTrue(map.replace("k", "old", "new"));
        assertEquals("new", map.get("k"));
        assertFalse(map.replace("k", "old", "new2")); // old value no longer matches
    }

    @Test
    public void testReplaceUnconditional() {
        SimpleMap map = new SimpleMap();
        map.put("k", "old");
        assertEquals("old", map.replace("k", "new"));
        assertEquals("new", map.get("k"));

        // replace on missing key returns null
        assertNull(map.replace("missing", "any"));
    }

    @Test
    public void testComputeIfAbsent() {
        SimpleMap map = new SimpleMap();

        // key absent – mapping function returns non‑null
        String result = map.computeIfAbsent("c", k -> "computed");
        assertEquals("computed", result);
        assertEquals("computed", map.get("c"));

        // key present with non‑null value – mapping function should NOT be called
        map.put("c", "already");
        String unchanged = map.computeIfAbsent("c", k -> {
            fail("Mapping function should not be invoked when value is present");
            return "won't happen";
        });
        assertEquals("already", unchanged);

        // key present with null value – mapping function should be invoked
        map.put("nullKey", null);
        String computedForNull = map.computeIfAbsent("nullKey", k -> "fromNull");
        assertEquals("fromNull", computedForNull);
        assertEquals("fromNull", map.get("nullKey"));

        // mapping function returns null – entry should be removed
        map.put("removeMe", null);
        assertNull(map.computeIfAbsent("removeMe", k -> null));
        assertFalse(map.containsKey("removeMe"));
    }

    @Test
    public void testCompute() {
        SimpleMap map = new SimpleMap();
        map.put("x", "1");

        // increment existing value
        String newVal = map.compute("x", (k, v) -> v + "2");
        assertEquals("12", newVal);
        assertEquals("12", map.get("x"));

        // compute on missing key – remappingFunction receives null
        String added = map.compute("y", (k, v) -> v == null ? "first" : v);
        assertEquals("first", added);
        assertEquals("first", map.get("y"));

        // return null to delete entry
        assertNull(map.compute("x", (k, v) -> null));
        assertFalse(map.containsKey("x"));
    }

    @Test
    public void testMerge() {
        SimpleMap map = new SimpleMap();
        map.put("a", "1");

        // merge with existing key – remapping concatenates
        String merged = map.merge("a", "2", (v1, v2) -> v1 + v2);
        assertEquals("12", merged);
        assertEquals("12", map.get("a"));

        // merge with absent key – value is inserted directly
        String newEntry = map.merge("b", "X", (v1, v2) -> fail("Should not be called"));
        assertEquals("X", newEntry);
        assertEquals("X", map.get("b"));

        // remapping function returns null – entry should be removed
        map.put("c", "keep");
        String removed = map.merge("c", "ignore", (v1, v2) -> null);
        assertNull(removed);
        assertFalse(map.containsKey("c"));
    }

    @Test(expected = NullPointerException.class)
    public void testMergeNullRemappingFunction() {
        SimpleMap map = new SimpleMap();
        map.merge("k", "v", null);
    }

    @Test(expected = NullPointerException.class)
    public void testMergeNullValueNotAllowed() {
        SimpleMap map = new SimpleMap();
        map.merge("k", null, (v1, v2) -> "won't be used");
    }

    @Test
    public void testValuesCollection() {
        SimpleMap map = new SimpleMap();
        map.put("a", "1");
        map.put(null, null);
        Collection<String> values = map.values();

        assertTrue(values.contains("1"));
        assertTrue(values.contains(null));
        assertEquals(2, values.size());

        // test iterator remove
        Iterator<String> it = values.iterator();
        while (it.hasNext()) {
            if (it.next() == null) {
                it.remove();
            }
        }
        assertFalse(map.containsKey(null));
        assertEquals(1, map.size());
    }

    @Test
    public void testKeySet() {
        SimpleMap map = new SimpleMap();
        map.put("a", "1");
        map.put(null, "nullKey");
        Set<String> keys = map.keySet();

        assertTrue(keys.contains("a"));
        assertTrue(keys.contains(null));
        assertEquals(2, keys.size());

        // remove via keySet
        assertTrue(keys.remove(null));
        assertFalse(map.containsKey(null));
        assertEquals(1, map.size());
    }

    @Test
    public void testEntrySetAndSetValue() {
        SimpleMap map = new SimpleMap();
        map.put("k1", "v1");
        map.put(null, null);
        Set<Map.Entry<String, String>> entries = map.entrySet();

        // verify size and content
        assertEquals(2, entries.size());

        // locate entry with null key
        Map.Entry<String, String> nullEntry = null;
        for (Map.Entry<String, String> e : entries) {
            if (e.getKey() == null) {
                nullEntry = e;
                break;
            }
        }
        assertNotNull(nullEntry);
        assertNull(nullEntry.getValue());

        // change value via setValue
        String old = nullEntry.setValue("newNullVal");
        assertNull(old);
        assertEquals("newNullVal", map.get(null));
    }

    @Test
    public void testEqualsAndHashCode() {
        SimpleMap map1 = new SimpleMap();
        SimpleMap map2 = new SimpleMap();

        map1.put("a", "1");
        map1.put(null, null);
        map2.put(null, null);
        map2.put("a", "1");

        assertTrue(map1.equals(map2));
        assertEquals(map1.hashCode(), map2.hashCode());

        // modify one map
        map2.put("b", "2");
        assertFalse(map1.equals(map2));
    }

    @Test
    public void testToString() {
        SimpleMap map = new SimpleMap();
        assertEquals("{}", map.toString());

        map.put("x", "y");
        map.put(null, "nullVal");
        String s = map.toString();
        // order is unspecified due to hashmap, so just check both entries exist
        assertTrue(s.startsWith("{"));
        assertTrue(s.endsWith("}"));
        assertTrue(s.contains("x=y"));
        assertTrue(s.contains("null=nullVal"));
    }
}
