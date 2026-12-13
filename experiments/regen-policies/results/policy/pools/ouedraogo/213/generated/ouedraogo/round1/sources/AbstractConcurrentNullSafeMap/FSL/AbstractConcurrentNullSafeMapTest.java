package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap.NullSentinel;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.BiFunction;
import java.util.function.Function;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMapTest {

    /** Simple concrete implementation for testing */
    private static class MyMap extends AbstractConcurrentNullSafeMap<String, String> {
        MyMap() {
            super(new ConcurrentHashMap<>());
        }
    }

    @Test
    public void testBasicPutGetRemoveAndSize() {
        MyMap map = new MyMap();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());

        // regular put
        assertNull(map.put("a", "1"));
        assertEquals("1", map.get("a"));
        assertEquals(1, map.size());

        // replace existing key
        assertEquals("1", map.put("a", "2"));
        assertEquals("2", map.get("a"));
        assertEquals(1, map.size());

        // null key and null value handling
        assertNull(map.put(null, null));
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue(null));
        assertNull(map.get(null));

        // remove
        assertEquals("2", map.remove("a"));
        assertFalse(map.containsKey("a"));
        assertEquals(1, map.size()); // only the null entry remains

        // clear
        map.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    public void testContainsKeyAndContainsValue() {
        MyMap map = new MyMap();
        map.put("k1", "v1");
        map.put(null, "vNullKey");
        map.put("kNullValue", null);

        assertTrue(map.containsKey("k1"));
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue("v1"));
        assertTrue(map.containsValue(null));
        assertTrue(map.containsValue("vNullKey"));
        assertFalse(map.containsKey("missing"));
        assertFalse(map.containsValue("missing"));
    }

    @Test
    public void testPutIfAbsent() {
        MyMap map = new MyMap();
        map.put("x", "old");

        // key already present – should return existing value and not replace
        assertEquals("old", map.putIfAbsent("x", "new"));
        assertEquals("old", map.get("x"));

        // absent key – should insert and return null
        assertNull(map.putIfAbsent("y", "first"));
        assertEquals("first", map.get("y"));

        // null key/value
        assertNull(map.putIfAbsent(null, null));
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue(null));
    }

    @Test
    public void testRemoveKeyValue() {
        MyMap map = new MyMap();
        map.put("k", "v");
        map.put(null, "nullKey");
        map.put("nullVal", null);

        // correct pair
        assertTrue(map.remove("k", "v"));
        assertFalse(map.containsKey("k"));

        // wrong value
        assertFalse(map.remove(null, "wrong"));
        assertTrue(map.containsKey(null));

        // null value pair
        assertTrue(map.remove("nullVal", null));
        assertFalse(map.containsKey("nullVal"));
    }

    @Test
    public void testReplaceMethods() {
        MyMap map = new MyMap();
        map.put("a", "1");
        map.put(null, "nullKey");
        map.put("nullVal", null);

        // replace(key, old, new) – success
        assertTrue(map.replace("a", "1", "2"));
        assertEquals("2", map.get("a"));

        // replace(key, old, new) – fail because old mismatches
        assertFalse(map.replace("a", "1", "3"));
        assertEquals("2", map.get("a"));

        // replace(key, new) – existing key
        assertEquals("2", map.replace("a", "4"));
        assertEquals("4", map.get("a"));

        // replace(key, new) – absent key returns null
        assertNull(map.replace("missing", "x"));
        assertFalse(map.containsKey("missing"));

        // replace with null value
        assertEquals("nullKey", map.replace(null, "newNullKey"));
        assertEquals("newNullKey", map.get(null));
    }

    @Test
    public void testComputeIfAbsent() {
        MyMap map = new MyMap();

        // compute for absent key
        Function<String, String> func = k -> k.toUpperCase();
        assertEquals("ABC", map.computeIfAbsent("abc", func));
        assertEquals("ABC", map.get("abc"));

        // compute should not be called when key already has non‑null value
        Function<String, String> spy = Mockito.spy(func);
        assertEquals("ABC", map.computeIfAbsent("abc", spy));
        Mockito.verify(spy, Mockito.never()).apply(Mockito.any());

        // key mapped to null – compute should be invoked
        map.put("nullMapped", null);
        Function<String, String> gen = k -> "generated";
        assertEquals("generated", map.computeIfAbsent("nullMapped", gen));
        assertEquals("generated", map.get("nullMapped"));

        // mapping function returns null – entry should be removed
        map.put("toRemove", null);
        assertNull(map.computeIfAbsent("toRemove", k -> null));
        assertFalse(map.containsKey("toRemove"));
    }

    @Test
    public void testCompute() {
        MyMap map = new MyMap();
        map.put("c", "1");

        // change existing value
        BiFunction<String, String, String> concat = (k, v) -> v + k;
        assertEquals("1c", map.compute("c", concat));
        assertEquals("1c", map.get("c"));

        // compute with null old value
        assertEquals("new", map.compute("newKey", (k, v) -> "new"));
        assertEquals("new", map.get("newKey"));

        // compute returning null removes mapping
        assertNull(map.compute("c", (k, v) -> null));
        assertFalse(map.containsKey("c"));
    }

    @Test
    public void testMerge() {
        MyMap map = new MyMap();
        map.put("m", "first");

        BiFunction<String, String, String> merger = (oldV, newV) -> oldV + "+" + newV;

        // merge existing key
        assertEquals("first+second", map.merge("m", "second", merger));
        assertEquals("first+second", map.get("m"));

        // merge absent key – value is inserted
        assertEquals("only", map.merge("absent", "only", merger));
        assertEquals("only", map.get("absent"));

        // merger returns null – removal
        assertNull(map.merge("m", "ignored", (o, n) -> null));
        assertFalse(map.containsKey("m"));
    }

    @Test
    public void testValuesCollection() {
        MyMap map = new MyMap();
        map.put("k1", "v1");
        map.put(null, null);
        map.put("k2", "v2");

        Collection<String> values = map.values();
        assertEquals(3, values.size());
        assertTrue(values.contains("v1"));
        assertTrue(values.contains(null));
        assertTrue(values.contains("v2"));

        // iterator returns unmasked values
        Iterator<String> it = values.iterator();
        Set<String> seen = new HashSet<>();
        while (it.hasNext()) {
            seen.add(it.next());
        }
        assertEquals(new HashSet<>(Arrays.asList("v1", null, "v2")), seen);

        // remove via iterator
        it = values.iterator();
        while (it.hasNext()) {
            if (Objects.equals(it.next(), "v1")) {
                it.remove();
            }
        }
        assertFalse(map.containsKey("k1"));
        assertEquals(2, map.size());
    }

    @Test
    public void testKeySetCollection() {
        MyMap map = new MyMap();
        map.put("a", "1");
        map.put(null, "nullKey");
        map.put("b", "2");

        Set<String> keys = map.keySet();
        assertEquals(3, keys.size());
        assertTrue(keys.contains("a"));
        assertTrue(keys.contains(null));
        assertTrue(keys.contains("b"));

        // remove a key via keySet
        assertTrue(keys.remove("a"));
        assertFalse(map.containsKey("a"));
        assertEquals(2, map.size());

        // iterator removal
        Iterator<String> it = keys.iterator();
        while (it.hasNext()) {
            if (it.next() == null) {
                it.remove();
            }
        }
        assertFalse(map.containsKey(null));
        assertEquals(1, map.size());
    }

    @Test
    public void testEntrySetCollection() {
        MyMap map = new MyMap();
        map.put("x", "1");
        map.put(null, null);
        map.put("y", "2");

        Set<Map.Entry<String, String>> entries = map.entrySet();
        assertEquals(3, entries.size());

        // contains check with nulls
        assertTrue(entries.contains(new AbstractMap.SimpleEntry<>("x", "1")));
        assertTrue(entries.contains(new AbstractMap.SimpleEntry<>(null, null)));
        assertFalse(entries.contains(new AbstractMap.SimpleEntry<>("z", "3")));

        // modify via entry set
        for (Map.Entry<String, String> e : entries) {
            if ("x".equals(e.getKey())) {
                e.setValue("10");
            }
        }
        assertEquals("10", map.get("x"));

        // remove entry
        assertTrue(entries.remove(new AbstractMap.SimpleEntry<>("y", "2")));
        assertFalse(map.containsKey("y"));
        assertEquals(2, map.size());
    }

    @Test
    public void testEqualsAndHashCode() {
        MyMap map1 = new MyMap();
        MyMap map2 = new MyMap();

        map1.put("a", "1");
        map1.put(null, null);
        map2.put(null, null);
        map2.put("a", "1");

        assertEquals(map1, map2);
        assertEquals(map1.hashCode(), map2.hashCode());

        // change one map
        map2.put("b", "2");
        assertNotEquals(map1, map2);
        assertNotEquals(map1.hashCode(), map2.hashCode());

        // compare with a standard HashMap containing same data
        Map<String, String> hashMap = new HashMap<>();
        hashMap.put("a", "1");
        hashMap.put(null, null);
        assertEquals(hashMap, map1);
        assertEquals(map1, hashMap);
    }

    @Test
    public void testToStringRepresentation() {
        MyMap map = new MyMap();
        map.put("k1", "v1");
        map.put(null, "nullKey");
        map.put("kNull", null);

        String s = map.toString();
        // Basic sanity checks – must start with { and end with }
        assertTrue(s.startsWith("{"));
        assertTrue(s.endsWith("}"));

        // All entries should appear (order not guaranteed)
        assertTrue(s.contains("k1=v1"));
        assertTrue(s.contains("null=nullKey"));
        assertTrue(s.contains("kNull=null"));
    }
}
