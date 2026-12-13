package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.AbstractConcurrentNullSafeMap.NullSentinel;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;
import java.util.function.Function;

public class AbstractConcurrentNullSafeMapTest {

    /** Simple concrete implementation that uses a plain ConcurrentHashMap as the backing store. */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        public TestMap() {
            super(new ConcurrentHashMap<>());
        }
    }

    @Test
    public void testBasicPutGetRemoveAndSize() {
        TestMap<String, String> map = new TestMap<>();

        assertTrue(map.isEmpty());
        assertEquals(0, map.size());

        // put non‑null key/value
        assertNull(map.put("a", "alpha"));
        assertEquals(1, map.size());
        assertEquals("alpha", map.get("a"));

        // replace existing key
        assertEquals("alpha", map.put("a", "beta"));
        assertEquals("beta", map.get("a"));

        // put null key and null value
        assertNull(map.put(null, null));
        assertEquals(2, map.size());
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue(null));
        assertNull(map.get(null));

        // remove entries
        assertEquals("beta", map.remove("a"));
        assertNull(map.remove("nonexistent"));
        assertEquals(1, map.size());

        // clear
        map.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    public void testContainsKeyAndContainsValue() {
        TestMap<String, Integer> map = new TestMap<>();
        map.put("one", 1);
        map.put(null, 2);
        map.put("three", null);

        assertTrue(map.containsKey("one"));
        assertTrue(map.containsKey(null));
        assertFalse(map.containsKey("missing"));

        assertTrue(map.containsValue(1));
        assertTrue(map.containsValue(2));
        assertTrue(map.containsValue(null));
        assertFalse(map.containsValue(99));
    }

    @Test
    public void testPutAllAndGetOrDefault() {
        TestMap<String, String> map = new TestMap<>();
        Map<String, String> source = new HashMap<>();
        source.put("x", "X");
        source.put(null, "nullKey");
        source.put("y", null);
        map.putAll(source);

        assertEquals(3, map.size());
        assertEquals("X", map.get("x"));
        assertEquals("nullKey", map.get(null));
        assertNull(map.get("y"));

        // getOrDefault
        assertEquals("X", map.getOrDefault("x", "def"));
        assertEquals("def", map.getOrDefault("missing", "def"));
        assertEquals("def", map.getOrDefault("y", "def")); // y maps to null, should return null not default
    }

    @Test
    public void testPutIfAbsentAndConditionalRemove() {
        TestMap<String, String> map = new TestMap<>();
        map.put("k", "v1");

        // existing key, should not replace
        assertEquals("v1", map.putIfAbsent("k", "v2"));
        assertEquals("v1", map.get("k"));

        // absent key, should insert
        assertNull(map.putIfAbsent("new", "newVal"));
        assertEquals("newVal", map.get("new"));

        // conditional remove with matching value
        assertTrue(map.remove("k", "v1"));
        assertFalse(map.containsKey("k"));

        // conditional remove with non‑matching value
        assertFalse(map.remove("new", "wrong"));
        assertEquals("newVal", map.get("new"));
    }

    @Test
    public void testReplaceMethods() {
        TestMap<String, Integer> map = new TestMap<>();
        map.put("a", 1);
        map.put(null, 2);
        map.put("b", null);

        // replace(key, oldValue, newValue) – success
        assertTrue(map.replace("a", 1, 10));
        assertEquals(Integer.valueOf(10), map.get("a"));

        // replace(key, oldValue, newValue) – failure (old value mismatch)
        assertFalse(map.replace("a", 1, 20));
        assertEquals(Integer.valueOf(10), map.get("a"));

        // replace(key, newValue) – replace existing mapping (including null)
        assertEquals(Integer.valueOf(2), map.replace(null, 20));
        assertEquals(Integer.valueOf(20), map.get(null));

        // replace on a key that maps to null
        assertNull(map.replace("b", 100));
        assertEquals(Integer.valueOf(100), map.get("b"));
    }

    @Test
    public void testComputeIfAbsent() {
        TestMap<String, String> map = new TestMap<>();

        // key absent – compute returns non‑null
        String result = map.computeIfAbsent("k1", k -> "computed");
        assertEquals("computed", result);
        assertEquals("computed", map.get("k1"));

        // key present – compute not invoked
        Function<String, String> func = Mockito.mock(Function.class);
        result = map.computeIfAbsent("k1", func);
        assertEquals("computed", result);
        Mockito.verifyZeroInteractions(func);

        // key maps to null – compute returns null, entry should be removed
        map.put("k2", null);
        result = map.computeIfAbsent("k2", k -> null);
        assertNull(result);
        assertFalse(map.containsKey("k2"));
    }

    @Test
    public void testCompute() {
        TestMap<String, Integer> map = new TestMap<>();
        map.put("x", 5);
        map.put(null, 10);
        map.put("y", null);

        // Increment existing value
        Integer newVal = map.compute("x", (k, v) -> v + 1);
        assertEquals(Integer.valueOf(6), newVal);
        assertEquals(Integer.valueOf(6), map.get("x"));

        // Compute on null key
        newVal = map.compute(null, (k, v) -> v + 5);
        assertEquals(Integer.valueOf(15), newVal);
        assertEquals(Integer.valueOf(15), map.get(null));

        // Compute that returns null – entry should be removed
        newVal = map.compute("y", (k, v) -> null);
        assertNull(newVal);
        assertFalse(map.containsKey("y"));
    }

    @Test
    public void testMerge() {
        TestMap<String, String> map = new TestMap<>();
        map.put("a", "A");
        map.put(null, "nullKey");
        map.put("b", null);

        // merge on existing key – combine values
        String merged = map.merge("a", "B", (oldV, newV) -> oldV + "+" + newV);
        assertEquals("A+B", merged);
        assertEquals("A+B", map.get("a"));

        // merge on null key
        merged = map.merge(null, "C", (oldV, newV) -> oldV + newV);
        assertEquals("nullKeyC", merged);
        assertEquals("nullKeyC", map.get(null));

        // merge on key with null value – value replaces
        merged = map.merge("b", "Bvalue", (oldV, newV) -> oldV + newV);
        assertEquals("Bvalue", merged);
        assertEquals("Bvalue", map.get("b"));
    }

    @Test
    public void testValuesCollection() {
        TestMap<String, Integer> map = new TestMap<>();
        map.put("one", 1);
        map.put(null, null);
        map.put("two", 2);

        Collection<Integer> values = map.values();
        assertEquals(3, values.size());
        assertTrue(values.contains(1));
        assertTrue(values.contains(2));
        assertTrue(values.contains(null));

        // iterator removal
        Iterator<Integer> it = values.iterator();
        while (it.hasNext()) {
            Integer v = it.next();
            if (v != null && v == 1) {
                it.remove();
            }
        }
        assertFalse(map.containsKey("one"));
        assertEquals(2, map.size());
    }

    @Test
    public void testKeySetCollection() {
        TestMap<String, String> map = new TestMap<>();
        map.put("a", "A");
        map.put(null, "nullValue");
        map.put("b", "B");

        Set<String> keys = map.keySet();
        assertEquals(3, keys.size());
        assertTrue(keys.contains("a"));
        assertTrue(keys.contains("b"));
        assertTrue(keys.contains(null));

        // remove via keySet
        assertTrue(keys.remove(null));
        assertFalse(map.containsKey(null));
        assertEquals(2, map.size());
    }

    @Test
    public void testEntrySetCollection() {
        TestMap<String, Integer> map = new TestMap<>();
        map.put("x", 10);
        map.put(null, null);
        map.put("y", 20);

        Set<Map.Entry<String, Integer>> entries = map.entrySet();
        assertEquals(3, entries.size());

        // verify contains
        assertTrue(entries.contains(new AbstractMap.SimpleEntry<>("x", 10)));
        assertTrue(entries.contains(new AbstractMap.SimpleEntry<>(null, null)));
        assertFalse(entries.contains(new AbstractMap.SimpleEntry<>("z", 30)));

        // modify via entry.setValue
        for (Map.Entry<String, Integer> e : entries) {
            if ("x".equals(e.getKey())) {
                e.setValue(99);
            }
        }
        assertEquals(Integer.valueOf(99), map.get("x"));

        // remove via entrySet
        assertTrue(entries.remove(new AbstractMap.SimpleEntry<>(null, null)));
        assertFalse(map.containsKey(null));
        assertEquals(2, map.size());
    }

    @Test
    public void testEqualsAndHashCode() {
        TestMap<String, String> map1 = new TestMap<>();
        map1.put("a", "A");
        map1.put(null, null);
        map1.put("b", "B");

        Map<String, String> map2 = new HashMap<>();
        map2.put("a", "A");
        map2.put(null, null);
        map2.put("b", "B");

        assertTrue(map1.equals(map2));
        assertTrue(map2.equals(map1));
        assertEquals(map1.hashCode(), map2.hashCode());

        // change one entry
        map1.put("a", "changed");
        assertFalse(map1.equals(map2));
    }

    @Test
    public void testToStringContainsEntries() {
        TestMap<String, Integer> map = new TestMap<>();
        map.put("one", 1);
        map.put(null, null);
        map.put("two", 2);

        String s = map.toString();
        // Basic sanity checks – format should include braces and key=value pairs
        assertThat(s, startsWith("{"));
        assertThat(s, endsWith("}"));
        assertThat(s, containsString("one=1"));
        assertThat(s, containsString("two=2"));
        assertThat(s, containsString("null=null"));
        // Number of commas should be size-1
        long commas = s.chars().filter(ch -> ch == ',').count();
        assertEquals(2, commas);
    }
}
