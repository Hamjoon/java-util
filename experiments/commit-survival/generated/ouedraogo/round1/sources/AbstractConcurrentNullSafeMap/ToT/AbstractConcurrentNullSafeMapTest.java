package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.AbstractConcurrentNullSafeMap.NullSentinel;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;
import java.util.function.Function;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMapTest {

    /** Simple concrete implementation that uses a ConcurrentHashMap internally. */
    private static class SimpleMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        SimpleMap() {
            super(new ConcurrentHashMap<>());
        }
    }

    /** Helper to create a map pre‑populated with some entries (including nulls). */
    private SimpleMap<String, Integer> createSampleMap() {
        SimpleMap<String, Integer> map = new SimpleMap<>();
        map.put("one", 1);
        map.put(null, 0);
        map.put("nullValue", null);
        return map;
    }

    /* -------------------- basic Map contract tests -------------------- */

    @Test
    public void testSizeAndIsEmpty() {
        SimpleMap<String, Integer> empty = new SimpleMap<>();
        assertTrue(empty.isEmpty());
        assertEquals(0, empty.size());

        empty.put("a", 1);
        assertFalse(empty.isEmpty());
        assertEquals(1, empty.size());
    }

    @Test
    public void testContainsKeyAndContainsValue() {
        SimpleMap<String, Integer> map = createSampleMap();

        // normal key/value
        assertTrue(map.containsKey("one"));
        assertTrue(map.containsValue(1));

        // null key/value
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue(null));

        // absent key/value
        assertFalse(map.containsKey("missing"));
        assertFalse(map.containsValue(99));
    }

    @Test
    public void testGetAndPut() {
        SimpleMap<String, Integer> map = new SimpleMap<>();

        // put non‑null
        assertNull(map.put("a", 10));
        assertEquals(Integer.valueOf(10), map.get("a"));

        // replace existing
        assertEquals(Integer.valueOf(10), map.put("a", 20));
        assertEquals(Integer.valueOf(20), map.get("a"));

        // null key and null value
        assertNull(map.put(null, null));
        assertNull(map.get(null));
    }

    @Test
    public void testRemove() {
        SimpleMap<String, Integer> map = createSampleMap();

        // remove existing non‑null entry
        assertEquals(Integer.valueOf(1), map.remove("one"));
        assertFalse(map.containsKey("one"));

        // remove null key
        assertEquals(Integer.valueOf(0), map.remove(null));
        assertFalse(map.containsKey(null));

        // remove non‑existent key
        assertNull(map.remove("absent"));
    }

    @Test
    public void testPutAllAndClear() {
        SimpleMap<String, Integer> map = new SimpleMap<>();
        Map<String, Integer> source = new HashMap<>();
        source.put("x", 5);
        source.put(null, 0);
        source.put("y", null);

        map.putAll(source);
        assertEquals(3, map.size());
        assertTrue(map.containsKey("x"));
        assertTrue(map.containsKey(null));
        assertTrue(map.containsKey("y"));
        assertTrue(map.containsValue(null));

        map.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    public void testGetOrDefault() {
        SimpleMap<String, Integer> map = createSampleMap();

        assertEquals(Integer.valueOf(1), map.getOrDefault("one", 99));
        assertEquals(Integer.valueOf(99), map.getOrDefault("missing", 99));

        // null key with null value stored
        assertNull(map.getOrDefault(null, 99));
        // null key not present
        map.remove(null);
        assertEquals(Integer.valueOf(99), map.getOrDefault(null, 99));
    }

    @Test
    public void testPutIfAbsent() {
        SimpleMap<String, Integer> map = createSampleMap();

        // key already present
        assertEquals(Integer.valueOf(1), map.putIfAbsent("one", 100));
        assertEquals(Integer.valueOf(1), map.get("one"));

        // absent key
        assertNull(map.putIfAbsent("new", 42));
        assertEquals(Integer.valueOf(42), map.get("new"));

        // null key/value
        assertEquals(Integer.valueOf(0), map.putIfAbsent(null, 99));
        assertEquals(Integer.valueOf(0), map.get(null));
    }

    @Test
    public void testRemoveKeyValue() {
        SimpleMap<String, Integer> map = createSampleMap();

        // correct pair
        assertTrue(map.remove("one", 1));
        assertFalse(map.containsKey("one"));

        // wrong value
        assertFalse(map.remove(null, 99));
        assertTrue(map.containsKey(null));

        // null value
        assertTrue(map.remove("nullValue", null));
        assertFalse(map.containsKey("nullValue"));
    }

    @Test
    public void testReplaceThreeArg() {
        SimpleMap<String, Integer> map = createSampleMap();

        // successful replace
        assertTrue(map.replace("one", 1, 10));
        assertEquals(Integer.valueOf(10), map.get("one"));

        // failed replace due to old value mismatch
        assertFalse(map.replace(null, 99, 0));
        assertEquals(Integer.valueOf(0), map.get(null));

        // replace when key maps to null
        assertTrue(map.replace("nullValue", null, 5));
        assertEquals(Integer.valueOf(5), map.get("nullValue"));
    }

    @Test
    public void testReplaceOneArg() {
        SimpleMap<String, Integer> map = createSampleMap();

        // replace existing
        assertEquals(Integer.valueOf(1), map.replace("one", 11));
        assertEquals(Integer.valueOf(11), map.get("one"));

        // replace absent key returns null
        assertNull(map.replace("absent", 22));
        assertFalse(map.containsKey("absent"));
    }

    /* -------------------- compute / merge tests -------------------- */

    @Test
    public void testComputeIfAbsent() {
        SimpleMap<String, Integer> map = new SimpleMap<>();

        // key absent, function returns non‑null
        Integer val = map.computeIfAbsent("a", k -> 5);
        assertEquals(Integer.valueOf(5), val);
        assertEquals(Integer.valueOf(5), map.get("a"));

        // key present with non‑null value, function not invoked
        map.put("a", 10);
        Integer same = map.computeIfAbsent("a", k -> {
            fail("Mapping function should not be called when value already present");
            return 0;
        });
        assertEquals(Integer.valueOf(10), same);

        // key present with null value, function returns null => entry removed
        map.put("b", null);
        Integer result = map.computeIfAbsent("b", k -> null);
        assertNull(result);
        assertFalse(map.containsKey("b"));
    }

    @Test
    public void testCompute() {
        SimpleMap<String, Integer> map = new SimpleMap<>();
        map.put("x", 2);

        // double existing value
        Integer doubled = map.compute("x", (k, v) -> v == null ? 0 : v * 2);
        assertEquals(Integer.valueOf(4), doubled);
        assertEquals(Integer.valueOf(4), map.get("x"));

        // compute on absent key (null old value)
        Integer created = map.compute("y", (k, v) -> v == null ? 7 : v);
        assertEquals(Integer.valueOf(7), created);
        assertEquals(Integer.valueOf(7), map.get("y"));

        // compute returning null removes mapping
        Integer removed = map.compute("x", (k, v) -> null);
        assertNull(removed);
        assertFalse(map.containsKey("x"));
    }

    @Test
    public void testMerge() {
        SimpleMap<String, Integer> map = new SimpleMap<>();
        map.put("k", 3);

        // merge with existing key, non‑null remapping
        Integer merged = map.merge("k", 4, Integer::sum);
        assertEquals(Integer.valueOf(7), merged);
        assertEquals(Integer.valueOf(7), map.get("k"));

        // merge with absent key
        Integer newEntry = map.merge("new", 5, (oldV, newV) -> oldV + newV);
        assertEquals(Integer.valueOf(5), newEntry);
        assertEquals(Integer.valueOf(5), map.get("new"));

        // remapping returns null => entry removed
        Integer removed = map.merge("k", 0, (oldV, newV) -> null);
        assertNull(removed);
        assertFalse(map.containsKey("k"));
    }

    /* -------------------- collection view tests -------------------- */

    @Test
    public void testValuesCollection() {
        SimpleMap<String, Integer> map = createSampleMap();
        Collection<Integer> values = map.values();

        // size and containment
        assertEquals(3, values.size());
        assertTrue(values.contains(1));
        assertTrue(values.contains(null));
        assertTrue(values.contains(0));

        // iterator returns unmasked values
        Iterator<Integer> it = values.iterator();
        Set<Integer> iterated = new HashSet<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }
        assertEquals(new HashSet<>(Arrays.asList(1, 0, null)), iterated);

        // clear via collection view clears the map
        values.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    public void testKeySetCollection() {
        SimpleMap<String, Integer> map = createSampleMap();
        Set<String> keys = map.keySet();

        // size and containment
        assertEquals(3, keys.size());
        assertTrue(keys.contains("one"));
        assertTrue(keys.contains(null));
        assertTrue(keys.contains("nullValue"));

        // remove via keySet
        assertTrue(keys.remove(null));
        assertFalse(map.containsKey(null));
        assertEquals(2, map.size());

        // iterator returns unmasked keys
        Iterator<String> it = keys.iterator();
        Set<String> iterated = new HashSet<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }
        assertEquals(new HashSet<>(Arrays.asList("one", "nullValue")), iterated);
    }

    @Test
    public void testEntrySetCollection() {
        SimpleMap<String, Integer> map = createSampleMap();
        Set<Map.Entry<String, Integer>> entries = map.entrySet();

        // size
        assertEquals(3, entries.size());

        // contains a specific entry (including nulls)
        assertTrue(entries.contains(new AbstractMap.SimpleEntry<>("one", 1)));
        assertTrue(entries.contains(new AbstractMap.SimpleEntry<>(null, 0)));
        assertTrue(entries.contains(new AbstractMap.SimpleEntry<>("nullValue", null)));

        // modify via entry.setValue
        for (Map.Entry<String, Integer> e : entries) {
            if ("one".equals(e.getKey())) {
                Integer old = e.setValue(99);
                assertEquals(Integer.valueOf(1), old);
            }
        }
        assertEquals(Integer.valueOf(99), map.get("one"));

        // remove via entrySet
        assertTrue(entries.remove(new AbstractMap.SimpleEntry<>("nullValue", null)));
        assertFalse(map.containsKey("nullValue"));
        assertEquals(2, map.size());
    }

    /* -------------------- equals, hashCode, toString -------------------- */

    @Test
    public void testEqualsAndHashCode() {
        SimpleMap<String, Integer> map1 = createSampleMap();
        SimpleMap<String, Integer> map2 = createSampleMap();

        assertEquals(map1, map2);
        assertEquals(map1.hashCode(), map2.hashCode());

        // modify one map
        map2.put("one", 42);
        assertNotEquals(map1, map2);
        assertNotEquals(map1.hashCode(), map2.hashCode());

        // compare with a standard HashMap having same entries
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("one", 1);
        hashMap.put(null, 0);
        hashMap.put("nullValue", null);
        assertEquals(map1, hashMap);
        assertEquals(hashMap, map1);
    }

    @Test
    public void testToStringRepresentation() {
        SimpleMap<String, Integer> map = new SimpleMap<>();
        assertEquals("{}", map.toString());

        map.put("a", 1);
        map.put(null, null);
        map.put("self", null); // not the map itself, just a regular entry

        String s = map.toString();
        // Order is undefined because ConcurrentHashMap iteration order is unspecified,
        // so we verify that the string contains each expected fragment.
        assertTrue(s.startsWith("{"));
        assertTrue(s.endsWith("}"));
        assertThat(s, Matchers.containsString("a=1"));
        assertThat(s, Matchers.containsString("null=null"));
        assertThat(s, Matchers.containsString("self=null"));
        // Ensure there are exactly three key‑value pairs separated by ", "
        assertEquals(3, s.split(", ").length);
    }
}
