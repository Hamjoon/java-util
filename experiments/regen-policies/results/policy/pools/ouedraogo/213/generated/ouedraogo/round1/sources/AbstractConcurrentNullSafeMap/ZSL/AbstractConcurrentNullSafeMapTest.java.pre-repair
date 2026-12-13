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
 * Test suite for {@link AbstractConcurrentNullSafeMap}.
 * A simple concrete implementation is provided for the purpose of testing.
 */
public class AbstractConcurrentNullSafeMapTest {

    /** Simple concrete map that uses a ConcurrentHashMap as backing store. */
    private static class SimpleConcurrentNullSafeMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        SimpleConcurrentNullSafeMap() {
            super(new ConcurrentHashMap<>());
        }
    }

    private AbstractConcurrentNullSafeMap<String, String> createMap() {
        return new SimpleConcurrentNullSafeMap<>();
    }

    @Test
    public void testBasicPutGetRemoveAndSize() {
        AbstractConcurrentNullSafeMap<String, String> map = createMap();

        assertTrue(map.isEmpty());
        assertEquals(0, map.size());

        // put non‑null
        assertNull(map.put("a", "alpha"));
        assertEquals("alpha", map.get("a"));
        assertFalse(map.isEmpty());
        assertEquals(1, map.size());

        // put null value
        assertNull(map.put("b", null));
        assertNull(map.get("b"));
        assertEquals(2, map.size());

        // put null key
        assertNull(map.put(null, "nullKey"));
        assertEquals("nullKey", map.get(null));
        assertEquals(3, map.size());

        // replace existing
        assertEquals("alpha", map.put("a", "newAlpha"));
        assertEquals("newAlpha", map.get("a"));
        assertEquals(3, map.size());

        // remove key
        assertEquals("newAlpha", map.remove("a"));
        assertNull(map.get("a"));
        assertEquals(2, map.size());

        // remove null key
        assertEquals("nullKey", map.remove(null));
        assertNull(map.get(null));
        assertEquals(1, map.size());

        // clear
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    public void testContainsKeyAndContainsValue() {
        AbstractConcurrentNullSafeMap<String, String> map = createMap();

        map.put("x", "X");
        map.put(null, "nullKey");
        map.put("y", null);

        assertTrue(map.containsKey("x"));
        assertTrue(map.containsKey(null));
        assertFalse(map.containsKey("missing"));

        assertTrue(map.containsValue("X"));
        assertTrue(map.containsValue(null));
        assertFalse(map.containsValue("missing"));
    }

    @Test
    public void testPutAllAndGetOrDefault() {
        AbstractConcurrentNullSafeMap<String, String> map = createMap();

        Map<String, String> source = new HashMap<>();
        source.put("k1", "v1");
        source.put(null, "nullKey");
        source.put("k2", null);

        map.putAll(source);

        assertEquals("v1", map.get("k1"));
        assertEquals("nullKey", map.get(null));
        assertNull(map.get("k2"));

        // getOrDefault
        assertEquals("v1", map.getOrDefault("k1", "default"));
        assertEquals("default", map.getOrDefault("missing", "default"));
        assertEquals("default", map.getOrDefault("k2", "default"));
    }

    @Test
    public void testPutIfAbsentAndConditionalRemove() {
        AbstractConcurrentNullSafeMap<String, String> map = createMap();

        // initial absent
        assertNull(map.putIfAbsent("a", "first"));
        assertEquals("first", map.get("a"));

        // already present
        assertEquals("first", map.putIfAbsent("a", "second"));
        assertEquals("first", map.get("a"));

        // conditional remove (matching value)
        assertTrue(map.remove("a", "first"));
        assertNull(map.get("a"));

        // conditional remove (non‑matching)
        map.put("b", "B");
        assertFalse(map.remove("b", "WRONG"));
        assertEquals("B", map.get("b"));
    }

    @Test
    public void testReplaceMethods() {
        AbstractConcurrentNullSafeMap<String, String> map = createMap();

        map.put("k", "v1");
        // replace with old value match
        assertTrue(map.replace("k", "v1", "v2"));
        assertEquals("v2", map.get("k"));

        // replace with old value mismatch
        assertFalse(map.replace("k", "v1", "v3"));
        assertEquals("v2", map.get("k"));

        // replace(key, value) when key exists
        assertEquals("v2", map.replace("k", "v4"));
        assertEquals("v4", map.get("k"));

        // replace on missing key returns null
        assertNull(map.replace("missing", "any"));
    }

    @Test
    public void testComputeIfAbsent() {
        AbstractConcurrentNullSafeMap<String, String> map = createMap();

        // key absent, mapping returns non‑null
        String result = map.computeIfAbsent("c", k -> "computed-" + k);
        assertEquals("computed-c", result);
        assertEquals("computed-c", map.get("c"));

        // key present with non‑null value, mapping not called
        Function<String, String> spy = Mockito.spy(new Function<String, String>() {
            @Override public String apply(String s) { return "shouldNotRun"; }
        });
        result = map.computeIfAbsent("c", spy);
        assertEquals("computed-c", result);
        Mockito.verifyZeroInteractions(spy);

        // key present with null value, mapping returns null -> entry removed
        map.put("nullVal", null);
        result = map.computeIfAbsent("nullVal", k -> null);
        assertNull(result);
        assertFalse(map.containsKey("nullVal"));
    }

    @Test
    public void testCompute() {
        AbstractConcurrentNullSafeMap<String, Integer> map = new SimpleConcurrentNullSafeMap<>();

        map.put("num", 10);
        // increment existing value
        Integer newVal = map.compute("num", (k, v) -> v + 5);
        assertEquals(Integer.valueOf(15), newVal);
        assertEquals(Integer.valueOf(15), map.get("num"));

        // compute on missing key returns null -> no entry
        newVal = map.compute("missing", (k, v) -> v == null ? 1 : v + 1);
        assertEquals(Integer.valueOf(1), newVal);
        assertEquals(Integer.valueOf(1), map.get("missing"));

        // compute returning null removes entry
        newVal = map.compute("missing", (k, v) -> null);
        assertNull(newVal);
        assertFalse(map.containsKey("missing"));
    }

    @Test
    public void testMerge() {
        AbstractConcurrentNullSafeMap<String, String> map = createMap();

        // merge on absent key
        String merged = map.merge("k", "v1", (oldV, newV) -> oldV + newV);
        assertEquals("v1", merged);
        assertEquals("v1", map.get("k"));

        // merge on existing key with non‑null result
        merged = map.merge("k", "v2", (oldV, newV) -> oldV + "+" + newV);
        assertEquals("v1+v2", merged);
        assertEquals("v1+v2", map.get("k"));

        // merge where remapping returns null removes entry
        merged = map.merge("k", "any", (oldV, newV) -> null);
        assertNull(merged);
        assertFalse(map.containsKey("k"));
    }

    @Test
    public void testValuesCollection() {
        AbstractConcurrentNullSafeMap<String, String> map = createMap();
        map.put("a", "A");
        map.put(null, null);
        map.put("b", "B");

        Collection<String> values = map.values();
        assertEquals(3, values.size());
        assertTrue(values.containsAll(Arrays.asList("A", "B", null)));

        // iterator order is not guaranteed, just test iteration
        Set<String> iterated = new HashSet<>();
        for (String v : values) {
            iterated.add(v);
        }
        assertEquals(new HashSet<>(Arrays.asList("A", "B", null)), iterated);

        // test remove via iterator
        Iterator<String> it = values.iterator();
        while (it.hasNext()) {
            if (it.next() == null) {
                it.remove();
            }
        }
        assertFalse(map.containsKey(null));
        assertEquals(2, map.size());
    }

    @Test
    public void testKeySetOperations() {
        AbstractConcurrentNullSafeMap<String, String> map = createMap();
        map.put("x", "X");
        map.put(null, "nullKey");
        map.put("y", "Y");

        Set<String> keys = map.keySet();
        assertEquals(3, keys.size());
        assertTrue(keys.containsAll(Arrays.asList("x", "y", null)));

        // remove a key via keySet
        assertTrue(keys.remove("x"));
        assertFalse(map.containsKey("x"));
        assertEquals(2, map.size());

        // remove null key
        assertTrue(keys.remove(null));
        assertFalse(map.containsKey(null));
        assertEquals(1, map.size());

        // test iterator removal
        Iterator<String> it = keys.iterator();
        while (it.hasNext()) {
            it.next();
            it.remove();
        }
        assertTrue(map.isEmpty());
    }

    @Test
    public void testEntrySetOperations() {
        AbstractConcurrentNullSafeMap<String, String> map = createMap();
        map.put("k1", "v1");
        map.put(null, null);
        map.put("k2", "v2");

        Set<Map.Entry<String, String>> entries = map.entrySet();
        assertEquals(3, entries.size());

        // verify contains
        Map.Entry<String, String> e = new AbstractMap.SimpleEntry<>("k1", "v1");
        assertTrue(entries.contains(e));

        // test setValue
        for (Map.Entry<String, String> entry : entries) {
            if ("k1".equals(entry.getKey())) {
                String old = entry.setValue("newV1");
                assertEquals("v1", old);
                assertEquals("newV1", map.get("k1"));
            }
        }

        // test remove via entrySet
        assertTrue(entries.remove(new AbstractMap.SimpleEntry<>("k2", "v2")));
        assertFalse(map.containsKey("k2"));
        assertEquals(2, map.size());

        // iterator remove
        Iterator<Map.Entry<String, String>> it = entries.iterator();
        while (it.hasNext()) {
            Map.Entry<String, String> entry = it.next();
            if (entry.getKey() == null) {
                it.remove();
            }
        }
        assertFalse(map.containsKey(null));
        assertEquals(1, map.size());
    }

    @Test
    public void testEqualsAndHashCode() {
        AbstractConcurrentNullSafeMap<String, String> map1 = createMap();
        AbstractConcurrentNullSafeMap<String, String> map2 = createMap();

        map1.put("a", "A");
        map1.put(null, null);
        map2.put(null, null);
        map2.put("a", "A");

        assertEquals(map1, map2);
        assertEquals(map2, map1);
        assertEquals(map1.hashCode(), map2.hashCode());

        map2.put("b", "B");
        assertNotEquals(map1, map2);
    }

    @Test
    public void testToStringUsesMapUtilities() {
        AbstractConcurrentNullSafeMap<String, String> map = createMap();
        map.put("one", "1");
        map.put(null, "nullKey");
        map.put("two", null);

        String str = map.toString();

        // The exact order is unspecified; verify that all key‑value pairs appear correctly.
        assertThat(str, allOf(
                containsString("one=1"),
                containsString("null=nullKey"),
                containsString("two=null")
        ));
        assertThat(str, startsWith("{"));
        assertThat(str, endsWith("}"));
    }
}
