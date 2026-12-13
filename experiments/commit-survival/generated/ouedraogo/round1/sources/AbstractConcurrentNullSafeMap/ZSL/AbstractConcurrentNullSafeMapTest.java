package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMapTest {

    /**
     * Simple concrete implementation that uses a {@link ConcurrentHashMap}
     * as the backing store.
     */
    private static class SimpleMap extends AbstractConcurrentNullSafeMap<String, Integer> {
        SimpleMap() {
            super(new ConcurrentHashMap<>());
        }
    }

    @Test
    public void testBasicPutGetAndSize() {
        SimpleMap map = new SimpleMap();

        assertTrue(map.isEmpty());
        assertEquals(0, map.size());

        // normal put / get
        assertNull(map.put("one", 1));
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(1, map.size());

        // replace existing value
        assertEquals(Integer.valueOf(1), map.put("one", 11));
        assertEquals(Integer.valueOf(11), map.get("one"));
        assertEquals(1, map.size());

        // null key handling
        assertNull(map.put(null, 42));
        assertEquals(Integer.valueOf(42), map.get(null));
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue(42));

        // null value handling
        assertNull(map.put("nullValue", null));
        assertTrue(map.containsKey("nullValue"));
        assertTrue(map.containsValue(null));
        assertNull(map.get("nullValue"));
        assertEquals(3, map.size());

        // removal
        assertEquals(Integer.valueOf(42), map.remove(null));
        assertFalse(map.containsKey(null));
        assertEquals(2, map.size());

        assertNull(map.remove("missing"));
        assertEquals(2, map.size());
    }

    @Test
    public void testPutIfAbsentAndReplace() {
        SimpleMap map = new SimpleMap();

        // putIfAbsent on empty map
        assertNull(map.putIfAbsent("k", 10));
        assertEquals(Integer.valueOf(10), map.get("k"));

        // putIfAbsent when key already present
        assertEquals(Integer.valueOf(10), map.putIfAbsent("k", 20));
        assertEquals(Integer.valueOf(10), map.get("k"));

        // replace with matching old value
        assertTrue(map.replace("k", 10, 30));
        assertEquals(Integer.valueOf(30), map.get("k"));

        // replace with mismatching old value
        assertFalse(map.replace("k", 10, 40));
        assertEquals(Integer.valueOf(30), map.get("k"));

        // replace key that does not exist
        assertNull(map.replace("missing", 1));
    }

    @Test
    public void testComputeIfAbsent() {
        SimpleMap map = new SimpleMap();

        // key absent -> compute new non‑null value
        Integer v1 = map.computeIfAbsent("a", k -> 100);
        assertEquals(Integer.valueOf(100), v1);
        assertEquals(Integer.valueOf(100), map.get("a"));

        // key present with non‑null value -> mapping function not called
        Integer v2 = map.computeIfAbsent("a", k -> {
            fail("Mapping function should not be invoked when value already present");
            return 0;
        });
        assertEquals(Integer.valueOf(100), v2);

        // key present with null value -> compute new value
        map.put("b", null);
        Integer v3 = map.computeIfAbsent("b", k -> 200);
        assertEquals(Integer.valueOf(200), v3);
        assertEquals(Integer.valueOf(200), map.get("b"));

        // mapping function returns null -> entry removed
        map.put("c", null);
        Integer v4 = map.computeIfAbsent("c", k -> null);
        assertNull(v4);
        assertFalse(map.containsKey("c"));
    }

    @Test
    public void testCompute() {
        SimpleMap map = new SimpleMap();

        // compute on absent key, return non‑null
        Integer r1 = map.compute("x", (k, v) -> 5);
        assertEquals(Integer.valueOf(5), r1);
        assertEquals(Integer.valueOf(5), map.get("x"));

        // compute on existing key, return null -> remove entry
        Integer r2 = map.compute("x", (k, v) -> null);
        assertNull(r2);
        assertFalse(map.containsKey("x"));

        // compute with null key
        map.put(null, 1);
        Integer r3 = map.compute(null, (k, v) -> v + 9);
        assertEquals(Integer.valueOf(10), r3);
        assertEquals(Integer.valueOf(10), map.get(null));
    }

    @Test
    public void testMerge() {
        SimpleMap map = new SimpleMap();

        // merge on absent key
        Integer m1 = map.merge("m", 7, (oldV, newV) -> oldV + newV);
        assertEquals(Integer.valueOf(7), m1);
        assertEquals(Integer.valueOf(7), map.get("m"));

        // merge on present key
        Integer m2 = map.merge("m", 3, (oldV, newV) -> oldV + newV);
        assertEquals(Integer.valueOf(10), m2);
        assertEquals(Integer.valueOf(10), map.get("m"));

        // merge that returns null -> entry removed
        Integer m3 = map.merge("m", 1, (oldV, newV) -> null);
        assertNull(m3);
        assertFalse(map.containsKey("m"));
    }

    @Test
    public void testKeySetAndValuesViews() {
        SimpleMap map = new SimpleMap();

        map.put("k1", 1);
        map.put(null, 2);
        map.put("k3", null);

        Set<String> keys = map.keySet();
        assertEquals(3, keys.size());
        assertTrue(keys.contains("k1"));
        assertTrue(keys.contains(null));
        assertTrue(keys.contains("k3"));

        // remove via keySet iterator
        Iterator<String> kit = keys.iterator();
        while (kit.hasNext()) {
            if (Objects.equals(kit.next(), "k1")) {
                kit.remove();
            }
        }
        assertFalse(map.containsKey("k1"));
        assertEquals(2, map.size());

        // values view
        Collection<Integer> vals = map.values();
        assertEquals(2, vals.size());
        assertTrue(vals.contains(2));
        assertTrue(vals.contains(null));

        // remove null value via values iterator
        Iterator<Integer> vit = vals.iterator();
        while (vit.hasNext()) {
            if (vit.next() == null) {
                vit.remove();
            }
        }
        assertFalse(map.containsKey("k3"));
        assertEquals(1, map.size());
    }

    @Test
    public void testEntrySetAndEntrySetOperations() {
        SimpleMap map = new SimpleMap();

        map.put("a", 1);
        map.put(null, null);

        Set<Map.Entry<String, Integer>> entries = map.entrySet();
        assertEquals(2, entries.size());

        // find entry for null key
        Map.Entry<String, Integer> nullEntry = null;
        for (Map.Entry<String, Integer> e : entries) {
            if (e.getKey() == null) {
                nullEntry = e;
                break;
            }
        }
        assertNotNull(nullEntry);
        assertNull(nullEntry.getValue());

        // change value via setValue
        Integer old = nullEntry.setValue(99);
        assertNull(old);
        assertEquals(Integer.valueOf(99), map.get(null));

        // remove via entrySet.remove(Object)
        boolean removed = entries.remove(new AbstractMap.SimpleEntry<>(null, 99));
        assertTrue(removed);
        assertFalse(map.containsKey(null));
        assertEquals(1, map.size());
    }

    @Test
    public void testEqualsAndHashCode() {
        SimpleMap map1 = new SimpleMap();
        SimpleMap map2 = new SimpleMap();

        map1.put("x", 10);
        map1.put(null, null);
        map2.put(null, null);
        map2.put("x", 10);

        assertTrue(map1.equals(map2));
        assertTrue(map2.equals(map1));
        assertEquals(map1.hashCode(), map2.hashCode());

        // different content
        map2.put("y", 20);
        assertFalse(map1.equals(map2));
    }

    @Test
    public void testToStringFormatting() {
        SimpleMap map = new SimpleMap();

        // empty map
        assertEquals("{}", map.toString());

        map.put("one", 1);
        map.put(null, null);
        map.put("self", null); // value not this map

        String s = map.toString();

        // Verify that each key/value appears exactly once and format matches expectations
        assertThat(s, startsWith("{"));
        assertThat(s, endsWith("}"));
        assertThat(s, containsString("one=1"));
        assertThat(s, containsString("null=null"));
        assertThat(s, containsString("self=null"));
        // there should be two commas for three entries
        assertEquals(2, s.chars().filter(ch -> ch == ',').count());
    }

    @Test
    public void testPutAllCopiesAllEntriesIncludingNulls() {
        SimpleMap map = new SimpleMap();
        Map<String, Integer> source = new HashMap<>();
        source.put("a", 1);
        source.put(null, 2);
        source.put("b", null);

        map.putAll(source);
        assertEquals(3, map.size());
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get(null));
        assertNull(map.get("b"));
    }

    @Test
    public void testGetOrDefault() {
        SimpleMap map = new SimpleMap();
        map.put("present", 5);
        map.put(null, null);

        assertEquals(Integer.valueOf(5), map.getOrDefault("present", 99));
        assertEquals(Integer.valueOf(99), map.getOrDefault("absent", 99));
        assertEquals(Integer.valueOf(99), map.getOrDefault(null, 99)); // null key maps to null value, so default is returned
    }
}
