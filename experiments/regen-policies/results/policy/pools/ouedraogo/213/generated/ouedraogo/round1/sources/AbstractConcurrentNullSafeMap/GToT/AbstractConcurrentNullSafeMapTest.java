package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;

import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;
import java.util.function.Function;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMapTest {

    /**
     * Simple concrete implementation of AbstractConcurrentNullSafeMap using a ConcurrentHashMap.
     */
    private static class SimpleMap extends AbstractConcurrentNullSafeMap<String, String> {
        SimpleMap() {
            super(new ConcurrentHashMap<>());
        }
    }

    /** Helper to create a fresh map for each test. */
    private SimpleMap newMap() {
        return new SimpleMap();
    }

    /* ----------------------------------------------------------------------
     *  Basic public Map/ConcurrentMap method tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testSizeAndIsEmpty() {
        SimpleMap map = newMap();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());

        map.put("a", "1");
        assertFalse(map.isEmpty());
        assertEquals(1, map.size());
    }

    @Test
    public void testPutAndGet() {
        SimpleMap map = newMap();
        assertNull(map.put("k1", "v1"));
        assertEquals("v1", map.get("k1"));

        // overwrite existing value
        assertEquals("v1", map.put("k1", "v2"));
        assertEquals("v2", map.get("k1"));
    }

    @Test
    public void testPutAndGet_NullKeyAndValue() {
        SimpleMap map = newMap();

        // null key
        assertNull(map.put(null, "nullKey"));
        assertEquals("nullKey", map.get(null));

        // null value
        assertNull(map.put("nullValue", null));
        assertNull(map.get("nullValue"));

        // both null
        assertNull(map.put(null, null));
        assertNull(map.get(null));
    }

    @Test
    public void testRemove() {
        SimpleMap map = newMap();
        map.put("k", "v");
        assertEquals("v", map.remove("k"));
        assertNull(map.get("k"));
        assertTrue(map.isEmpty());

        // removing non‑existent key returns null
        assertNull(map.remove("missing"));
    }

    @Test
    public void testRemove_NullKey() {
        SimpleMap map = newMap();
        map.put(null, "nullKey");
        assertEquals("nullKey", map.remove(null));
        assertFalse(map.containsKey(null));
    }

    @Test
    public void testContainsKeyAndContainsValue() {
        SimpleMap map = newMap();
        map.put("k1", "v1");
        map.put(null, "nullKey");
        map.put("nullValue", null);

        assertTrue(map.containsKey("k1"));
        assertTrue(map.containsKey(null));
        assertFalse(map.containsKey("missing"));

        assertTrue(map.containsValue("v1"));
        assertTrue(map.containsValue(null));
        assertFalse(map.containsValue("nope"));
    }

    @Test
    public void testPutAllAndClear() {
        SimpleMap map = newMap();
        Map<String, String> src = new ConcurrentHashMap<>();
        src.put("a", "1");
        src.put(null, "nullKey");
        src.put("b", null);

        map.putAll(src);
        assertEquals(3, map.size());
        assertEquals("1", map.get("a"));
        assertEquals("nullKey", map.get(null));
        assertNull(map.get("b"));

        map.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    public void testGetOrDefault() {
        SimpleMap map = newMap();
        map.put("k", "v");
        assertEquals("v", map.getOrDefault("k", "def"));
        assertEquals("def", map.getOrDefault("missing", "def"));
        assertEquals("def", map.getOrDefault(null, "def"));
    }

    @Test
    public void testPutIfAbsent() {
        SimpleMap map = newMap();
        assertNull(map.putIfAbsent("k", "v1"));
        assertEquals("v1", map.get("k"));
        assertEquals("v1", map.putIfAbsent("k", "v2")); // existing value returned
        assertEquals("v1", map.get("k"));
    }

    @Test
    public void testRemoveWithValue() {
        SimpleMap map = newMap();
        map.put("k", "v");
        assertFalse(map.remove("k", "wrong"));
        assertTrue(map.remove("k", "v"));
        assertFalse(map.containsKey("k"));
    }

    @Test
    public void testReplaceThreeArg() {
        SimpleMap map = newMap();
        map.put("k", "v1");
        assertFalse(map.replace("k", "notV1", "v2"));
        assertTrue(map.replace("k", "v1", "v2"));
        assertEquals("v2", map.get("k"));
    }

    @Test
    public void testReplaceTwoArg() {
        SimpleMap map = newMap();
        map.put("k", "v1");
        assertEquals("v1", map.replace("k", "v2"));
        assertEquals("v2", map.get("k"));
        // replace non‑existent key returns null
        assertNull(map.replace("missing", "x"));
    }

    /* ----------------------------------------------------------------------
     *  computeIfAbsent, compute, merge
     * ---------------------------------------------------------------------- */

    @Test
    public void testComputeIfAbsent_KeyAbsent_ComputesValue() {
        SimpleMap map = newMap();
        Function<String, String> func = k -> "computed-" + k;
        assertEquals("computed-null", map.computeIfAbsent(null, func));
        assertEquals("computed-null", map.get(null));
    }

    @Test
    public void testComputeIfAbsent_KeyPresent_NoRecompute() {
        SimpleMap map = newMap();
        map.put("k", "v");
        Function<String, String> func = k -> "new";
        assertEquals("v", map.computeIfAbsent("k", func));
        assertEquals("v", map.get("k"));
    }

    @Test
    public void testComputeIfAbsent_FunctionReturnsNull_RemovesMapping() {
        SimpleMap map = newMap();
        map.put("k", null);
        Function<String, String> func = k -> null;
        assertNull(map.computeIfAbsent("k", func));
        assertFalse(map.containsKey("k"));
    }

    @Test
    public void testCompute_KeyPresentAndReturnsNonNull() {
        SimpleMap map = newMap();
        map.put("k", "v");
        BiFunction<String, String, String> remap = (k, v) -> v + "-updated";
        assertEquals("v-updated", map.compute("k", remap));
        assertEquals("v-updated", map.get("k"));
    }

    @Test
    public void testCompute_KeyPresentAndReturnsNull_RemovesEntry() {
        SimpleMap map = newMap();
        map.put("k", "v");
        BiFunction<String, String, String> remap = (k, v) -> null;
        assertNull(map.compute("k", remap));
        assertFalse(map.containsKey("k"));
    }

    @Test
    public void testCompute_KeyAbsentAndFunctionReturnsValue() {
        SimpleMap map = newMap();
        BiFunction<String, String, String> remap = (k, v) -> "created";
        assertEquals("created", map.compute("newKey", remap));
        assertEquals("created", map.get("newKey"));
    }

    @Test
    public void testMerge_WithNonNullRemapping() {
        SimpleMap map = newMap();
        map.put("k", "v1");
        BiFunction<String, String, String> mergeFn = (oldV, newV) -> oldV + "+" + newV;
        assertEquals("v1+v2", map.merge("k", "v2", mergeFn));
        assertEquals("v1+v2", map.get("k"));
    }

    @Test
    public void testMerge_KeyAbsent_InsertsValue() {
        SimpleMap map = newMap();
        BiFunction<String, String, String> mergeFn = (oldV, newV) -> oldV; // never used
        assertEquals("v", map.merge("new", "v", mergeFn));
        assertEquals("v", map.get("new"));
    }

    @Test(expected = NullPointerException.class)
    public void testMerge_NullRemappingFunction_Throws() {
        SimpleMap map = newMap();
        map.merge("k", "v", null);
    }

    @Test(expected = NullPointerException.class)
    public void testMerge_NullValue_Throws() {
        SimpleMap map = newMap();
        BiFunction<String, String, String> fn = (a, b) -> a;
        map.merge("k", null, fn);
    }

    @Test
    public void testMerge_RemappingReturnsNull_RemovesEntry() {
        SimpleMap map = newMap();
        map.put("k", "v1");
        BiFunction<String, String, String> remap = (oldV, newV) -> null;
        assertNull(map.merge("k", "v2", remap));
        assertFalse(map.containsKey("k"));
    }

    /* ----------------------------------------------------------------------
     *  Collection views: values(), keySet(), entrySet()
     * ---------------------------------------------------------------------- */

    @Test
    public void testValuesCollection() {
        SimpleMap map = newMap();
        map.put("a", "1");
        map.put(null, "nullKey");
        map.put("b", null);

        Collection<String> values = map.values();
        assertEquals(3, values.size());
        assertTrue(values.contains("1"));
        assertTrue(values.contains("nullKey"));
        assertTrue(values.contains(null));

        // remove via iterator
        Iterator<String> it = values.iterator();
        while (it.hasNext()) {
            if ("1".equals(it.next())) {
                it.remove();
            }
        }
        assertFalse(map.containsKey("a"));
        assertEquals(2, map.size());
    }

    @Test
    public void testKeySetCollection() {
        SimpleMap map = newMap();
        map.put("x", "1");
        map.put(null, "nullKey");

        Set<String> keys = map.keySet();
        assertEquals(2, keys.size());
        assertTrue(keys.contains("x"));
        assertTrue(keys.contains(null));

        // remove a key via set
        assertTrue(keys.remove(null));
        assertFalse(map.containsKey(null));
        assertEquals(1, map.size());
    }

    @Test
    public void testEntrySetOperations() {
        SimpleMap map = newMap();
        map.put("k1", "v1");
        map.put(null, null);

        Set<Map.Entry<String, String>> entries = map.entrySet();
        assertEquals(2, entries.size());

        // verify entry content
        for (Map.Entry<String, String> e : entries) {
            if (e.getKey() == null) {
                assertNull(e.getValue());
            } else {
                assertEquals("v1", e.getValue());
            }
        }

        // modify a value via setValue()
        for (Map.Entry<String, String> e : entries) {
            if ("k1".equals(e.getKey())) {
                e.setValue("v2");
            }
        }
        assertEquals("v2", map.get("k1"));

        // remove an entry via iterator
        Iterator<Map.Entry<String, String>> it = entries.iterator();
        while (it.hasNext()) {
            Map.Entry<String, String> e = it.next();
            if (e.getKey() == null) {
                it.remove();
            }
        }
        assertFalse(map.containsKey(null));
        assertEquals(1, map.size());
    }

    /* ----------------------------------------------------------------------
     *  equals, hashCode, toString
     * ---------------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCode() {
        SimpleMap map1 = newMap();
        SimpleMap map2 = newMap();

        map1.put("a", "1");
        map1.put(null, null);
        map2.put(null, null);
        map2.put("a", "1");

        assertEquals(map1, map2);
        assertEquals(map1.hashCode(), map2.hashCode());

        // different content
        map2.put("b", "2");
        assertNotEquals(map1, map2);
    }

    @Test
    public void testEquals_WithDifferentMapImplementation() {
        SimpleMap map = newMap();
        map.put("x", "y");
        map.put(null, "nullVal");

        Map<String, String> other = new ConcurrentHashMap<>();
        other.put("x", "y");
        other.put(null, "nullVal");

        assertEquals(map, other);
        assertEquals(other, map);
    }

    @Test
    public void testToStringContainsEntries() {
        SimpleMap map = newMap();
        map.put("k1", "v1");
        map.put(null, "nullKey");
        map.put("k2", null);

        String s = map.toString();

        // The exact format is delegated to MapUtilities.mapToString; we verify presence of key/value pairs.
        assertTrue(s.contains("k1=v1"));
        assertTrue(s.contains("nullKey")); // value for null key
        assertTrue(s.contains("k2=null")); // null value displayed as "null"
        assertTrue(s.startsWith("{") && s.endsWith("}"));
    }

    /* ----------------------------------------------------------------------
     *  Additional edge cases for internal helper methods via public API
     * ---------------------------------------------------------------------- */

    @Test
    public void testContainsValue_NullValue_UsesSentinel() {
        SimpleMap map = newMap();
        map.put("a", null);
        assertTrue(map.containsValue(null));
        assertFalse(map.containsValue("something"));
    }

    @Test
    public void testGetOrDefault_NullMappedValue() {
        SimpleMap map = newMap();
        map.put("a", null);
        // getOrDefault should return the stored null, not the default
        assertNull(map.getOrDefault("a", "default"));
        // missing key returns default
        assertEquals("default", map.getOrDefault("missing", "default"));
    }

    @Test
    public void testCompute_NullKeyAndValue() {
        SimpleMap map = newMap();
        BiFunction<String, String, String> fn = (k, v) -> (k == null && v == null) ? "filled" : null;
        assertEquals("filled", map.compute(null, fn));
        assertEquals("filled", map.get(null));
    }
}
