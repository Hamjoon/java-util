package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * Unit tests for {@link AbstractConcurrentNullSafeMap}.
 *
 * The tests focus on:
 *   • Basic Map contract (size, isEmpty, clear, put, get, remove, containsKey/Value)
 *   • Null‑key and null‑value handling via sentinels
 *   • Advanced ConcurrentMap operations (putIfAbsent, remove(key,value), replace, computeIfAbsent,
 *     compute, merge)
 *   • Views (keySet, values, entrySet) – iteration, containment and mutation
 *   • Equality, hashCode and toString
 *
 * A simple concrete implementation {@code TestMap} is provided that delegates to a
 * {@link ConcurrentHashMap}. This allows us to instantiate the abstract class without
 * using any mocking frameworks.
 */
public class AbstractConcurrentNullSafeMapTest {

    /** Simple concrete map used for all tests. */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        TestMap() {
            super(new ConcurrentHashMap<>());
        }
    }

    /** Helper to create a fresh map for each test. */
    private <K, V> TestMap<K, V> newMap() {
        return new TestMap<>();
    }

    /* -----------------------------------------------------------------------
     *  Basic Map operations
     * ----------------------------------------------------------------------- */

    @Test
    public void testPutAndGetWithNonNull() {
        TestMap<String, String> map = newMap();
        assertNull(map.put("a", "alpha"));
        assertEquals("alpha", map.get("a"));
        assertEquals(1, map.size());
    }

    @Test
    public void testPutAndGetWithNullKeyAndValue() {
        TestMap<String, String> map = newMap();

        // null key, non‑null value
        assertNull(map.put(null, "nullKey"));
        assertEquals("nullKey", map.get(null));

        // non‑null key, null value
        assertNull(map.put("nullValue", null));
        assertNull(map.get("nullValue"));

        // null key, null value
        assertNull(map.put(null, null));
        assertNull(map.get(null));

        assertEquals(2, map.size()); // entries: (null, null) and ("nullValue", null)
    }

    @Test
    public void testContainsKeyAndContainsValue() {
        TestMap<String, String> map = newMap();
        map.put("x", null);
        map.put(null, "y");

        assertTrue(map.containsKey("x"));
        assertTrue(map.containsKey(null));
        assertFalse(map.containsKey("missing"));

        assertTrue(map.containsValue(null));
        assertTrue(map.containsValue("y"));
        assertFalse(map.containsValue("absent"));
    }

    @Test
    public void testRemoveAndSize() {
        TestMap<String, Integer> map = newMap();
        map.put("one", 1);
        map.put(null, 2);
        assertEquals(Integer.valueOf(1), map.remove("one"));
        assertNull(map.remove("one")); // already removed
        assertEquals(Integer.valueOf(2), map.remove(null));
        assertTrue(map.isEmpty());
    }

    @Test
    public void testPutAllAndClear() {
        TestMap<String, String> map = newMap();
        Map<String, String> source = new HashMap<>();
        source.put("a", "A");
        source.put(null, "NULL");
        source.put("b", null);
        map.putAll(source);
        assertEquals(3, map.size());
        assertEquals("A", map.get("a"));
        assertEquals("NULL", map.get(null));
        assertNull(map.get("b"));
        map.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    public void testGetOrDefault() {
        TestMap<String, String> map = newMap();
        map.put("present", "value");
        assertEquals("value", map.getOrDefault("present", "def"));
        assertEquals("def", map.getOrDefault("missing", "def"));
        // null key handling
        map.put(null, null);
        assertNull(map.getOrDefault(null, "def"));
    }

    /* -----------------------------------------------------------------------
     *  ConcurrentMap specific operations
     * ----------------------------------------------------------------------- */

    @Test
    public void testPutIfAbsent() {
        TestMap<String, String> map = newMap();
        assertNull(map.putIfAbsent("k", "v1"));
        assertEquals("v1", map.putIfAbsent("k", "v2"));
        assertEquals("v1", map.get("k"));

        // null handling
        assertNull(map.putIfAbsent(null, "nullKey"));
        assertEquals("nullKey", map.putIfAbsent(null, "other"));
    }

    @Test
    public void testRemoveKeyValue() {
        TestMap<String, String> map = newMap();
        map.put("k", "v");
        assertTrue(map.remove("k", "v"));
        assertFalse(map.remove("k", "v")); // already removed

        // null key/value
        map.put(null, null);
        assertTrue(map.remove(null, null));
    }

    @Test
    public void testReplaceTwoArgAndThreeArg() {
        TestMap<String, String> map = newMap();
        map.put("k", "v1");
        assertTrue(map.replace("k", "v1", "v2"));
        assertEquals("v2", map.get("k"));
        assertFalse(map.replace("k", "v1", "v3")); // old value mismatch

        // replace(K key, V value) variant
        assertEquals("v2", map.replace("k", "v3"));
        assertEquals("v3", map.get("k"));

        // null handling
        map.put(null, null);
        assertTrue(map.replace(null, null, "notNull"));
        assertEquals("notNull", map.get(null));
    }

    @Test
    public void testComputeIfAbsent() {
        TestMap<String, Integer> map = newMap();
        Function<String, Integer> mapper = s -> s.length();

        // key absent
        assertEquals(Integer.valueOf(3), map.computeIfAbsent("cat", mapper));
        assertEquals(Integer.valueOf(3), map.get("cat"));

        // key present with non‑null value – mapper not called
        map.put("dog", 5);
        assertEquals(Integer.valueOf(5), map.computeIfAbsent("dog", s -> { fail("mapper should not be called"); return 0; }));

        // key present with null value – mapper called
        map.put("nullVal", null);
        assertEquals(Integer.valueOf(7), map.computeIfAbsent("nullVal", mapper));
        assertEquals(Integer.valueOf(7), map.get("nullVal"));

        // mapper returns null – entry removed
        map.put("removeMe", null);
        assertNull(map.computeIfAbsent("removeMe", s -> null));
        assertFalse(map.containsKey("removeMe"));
    }

    @Test
    public void testCompute() {
        TestMap<String, Integer> map = newMap();
        BiFunction<String, Integer, Integer> remapper = (k, v) -> (v == null ? 0 : v) + k.length();

        // absent key – oldValue null
        assertEquals(Integer.valueOf(4), map.compute("test", remapper));
        assertEquals(Integer.valueOf(4), map.get("test"));

        // present key
        assertEquals(Integer.valueOf(8), map.compute("test", remapper));
        assertEquals(Integer.valueOf(8), map.get("test"));

        // mapping returns null – entry removed
        BiFunction<String, Integer, Integer> nullRemap = (k, v) -> null;
        assertNull(map.compute("test", nullRemap));
        assertFalse(map.containsKey("test"));
    }

    @Test
    public void testMerge() {
        TestMap<String, String> map = newMap();
        BiFunction<String, String, String> concat = (v1, v2) -> v1 + v2;

        // absent key – value stored directly
        assertEquals("first", map.merge("k", "first", concat));
        assertEquals("first", map.get("k"));

        // present key – remapping function applied
        assertEquals("firstsecond", map.merge("k", "second", concat));
        assertEquals("firstsecond", map.get("k"));

        // remapping returns null – entry removed
        BiFunction<String, String, String> nullRemap = (v1, v2) -> null;
        assertNull(map.merge("k", "any", nullRemap));
        assertFalse(map.containsKey("k"));
    }

    /* -----------------------------------------------------------------------
     *  Views: keySet, values, entrySet
     * ----------------------------------------------------------------------- */

    @Test
    public void testKeySetIterationAndRemoval() {
        TestMap<String, Integer> map = newMap();
        map.put("a", 1);
        map.put(null, 2);
        map.put("b", 3);

        Set<String> keys = map.keySet();
        assertEquals(3, keys.size());
        assertTrue(keys.containsAll(Arrays.asList("a", "b", null)));

        Iterator<String> it = keys.iterator();
        while (it.hasNext()) {
            String k = it.next();
            if ("a".equals(k)) {
                it.remove();
            }
        }
        assertFalse(map.containsKey("a"));
        assertEquals(2, map.size());
    }

    @Test
    public void testValuesIterationAndContainment() {
        TestMap<String, String> map = newMap();
        map.put("x", "X");
        map.put(null, null);
        map.put("y", "Y");

        Collection<String> values = map.values();
        assertEquals(3, values.size());
        assertTrue(values.containsAll(Arrays.asList("X", "Y", null)));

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
    public void testEntrySetOperations() {
        TestMap<String, Integer> map = newMap();
        map.put("one", 1);
        map.put(null, null);

        Set<Map.Entry<String, Integer>> entries = map.entrySet();
        assertEquals(2, entries.size());

        // verify entry contents
        for (Map.Entry<String, Integer> e : entries) {
            if (e.getKey() == null) {
                assertNull(e.getValue());
            } else {
                assertEquals(Integer.valueOf(1), e.getValue());
            }
        }

        // replace value via entry.setValue
        for (Map.Entry<String, Integer> e : entries) {
            if ("one".equals(e.getKey())) {
                e.setValue(42);
            }
        }
        assertEquals(Integer.valueOf(42), map.get("one"));

        // remove entry via set.remove
        Map.Entry<String, Integer> toRemove = new AbstractMap.SimpleEntry<>(null, null);
        assertTrue(entries.remove(toRemove));
        assertFalse(map.containsKey(null));
    }

    /* -----------------------------------------------------------------------
     *  Equality, hashCode and toString
     * ----------------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCode() {
        TestMap<String, Integer> map1 = newMap();
        TestMap<String, Integer> map2 = newMap();

        map1.put("a", 1);
        map1.put(null, null);
        map2.put(null, null);
        map2.put("a", 1);

        assertEquals(map1, map2);
        assertEquals(map1.hashCode(), map2.hashCode());

        map2.put("b", 2);
        assertNotEquals(map1, map2);
    }

    @Test
    public void testToString() {
        TestMap<String, String> map = newMap();
        map.put("k1", "v1");
        map.put(null, null);
        String str = map.toString();

        // The exact ordering depends on the underlying map; verify content
        assertThat(str, both(containsString("k1=v1")).and(containsString("null=null")));
        assertTrue(str.startsWith("{") && str.endsWith("}"));
    }
}
