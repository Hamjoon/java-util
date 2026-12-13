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
 * Unit tests for {@link AbstractConcurrentNullSafeMap}.
 *
 * The tests use a simple concrete subclass that delegates to a {@link ConcurrentHashMap}
 * as the backing map.  All public and protected behaviours are exercised, including
 * handling of {@code null} keys and values, collection views, and the {@code compute},
 * {@code merge} and related methods.
 */
public class AbstractConcurrentNullSafeMapTest {

    /**
     * Minimal concrete implementation for testing.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        TestMap() {
            super(new ConcurrentHashMap<>());
        }
    }

    /* ---------------------------------------------------------------------- */
    /* Basic map operations                                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testPutGetRemoveAndSize() {
        TestMap<String, String> map = new TestMap<>();

        assertTrue(map.isEmpty());
        assertEquals(0, map.size());

        // put non‑null key/value
        assertNull(map.put("a", "alpha"));
        assertEquals(1, map.size());
        assertEquals("alpha", map.get("a"));

        // replace existing entry
        assertEquals("alpha", map.put("a", "beta"));
        assertEquals("beta", map.get("a"));
        assertEquals(1, map.size());

        // remove existing entry
        assertEquals("beta", map.remove("a"));
        assertNull(map.get("a"));
        assertTrue(map.isEmpty());
    }

    @Test
    public void testNullKeyAndNullValueHandling() {
        TestMap<String, String> map = new TestMap<>();

        // null key
        assertNull(map.put(null, "nullKey"));
        assertEquals("nullKey", map.get(null));
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue("nullKey"));

        // null value
        assertNull(map.put("key", null));
        assertNull(map.get("key"));
        assertTrue(map.containsKey("key"));
        assertTrue(map.containsValue(null));

        // both null
        assertNull(map.put(null, null));
        assertNull(map.get(null));
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue(null));

        // remove via null key
        assertNull(map.remove(null));
        assertFalse(map.containsKey(null));
    }

    @Test
    public void testContainsKeyAndContainsValue() {
        TestMap<Integer, Integer> map = new TestMap<>();
        map.put(1, 10);
        map.put(null, 20);
        map.put(2, null);

        assertTrue(map.containsKey(1));
        assertTrue(map.containsKey(null));
        assertTrue(map.containsKey(2));

        assertTrue(map.containsValue(10));
        assertTrue(map.containsValue(20));
        assertTrue(map.containsValue(null));
    }

    @Test
    public void testPutAllAndClear() {
        TestMap<String, String> map = new TestMap<>();
        Map<String, String> source = new HashMap<>();
        source.put("x", "ex");
        source.put(null, "nullKey");
        source.put("y", null);

        map.putAll(source);
        assertEquals(3, map.size());
        assertEquals("ex", map.get("x"));
        assertEquals("nullKey", map.get(null));
        assertNull(map.get("y"));

        map.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    public void testGetOrDefault() {
        TestMap<String, String> map = new TestMap<>();
        map.put("present", "value");
        map.put(null, null);

        assertEquals("value", map.getOrDefault("present", "default"));
        assertEquals("default", map.getOrDefault("absent", "default"));
        assertEquals("default", map.getOrDefault(null, "default")); // because null maps to null
    }

    @Test
    public void testPutIfAbsent() {
        TestMap<String, String> map = new TestMap<>();
        assertNull(map.putIfAbsent("k", "v1"));
        assertEquals("v1", map.get("k"));
        assertEquals("v1", map.putIfAbsent("k", "v2"));
        assertEquals("v1", map.get("k"));

        // null handling
        assertNull(map.putIfAbsent(null, null));
        assertNull(map.get(null));
        assertNull(map.putIfAbsent(null, "notNull"));
        assertNull(map.get(null)); // still null because first put inserted null sentinel
    }

    @Test
    public void testRemoveKeyValue() {
        TestMap<String, String> map = new TestMap<>();
        map.put("a", "1");
        map.put(null, null);
        map.put("b", null);

        assertTrue(map.remove("a", "1"));
        assertFalse(map.remove("a", "1")); // already removed

        assertTrue(map.remove(null, null));
        assertFalse(map.remove(null, null));

        assertTrue(map.remove("b", null));
        assertFalse(map.remove("b", null));
    }

    @Test
    public void testReplaceMethods() {
        TestMap<String, String> map = new TestMap<>();
        map.put("k", "old");

        // replace(K, V)
        assertEquals("old", map.replace("k", "new"));
        assertEquals("new", map.get("k"));
        assertNull(map.replace("absent", "x")); // returns null when key absent

        // replace(K, oldV, newV)
        assertTrue(map.replace("k", "new", "final"));
        assertEquals("final", map.get("k"));
        assertFalse(map.replace("k", "wrong", "ignore"));
        assertEquals("final", map.get("k"));

        // null key/value handling
        map.put(null, null);
        assertTrue(map.replace(null, null, "notNull"));
        assertEquals("notNull", map.get(null));
        assertTrue(map.replace(null, "notNull", null));
        assertNull(map.get(null));
    }

    /* ---------------------------------------------------------------------- */
    /* computeIfAbsent, compute, merge                                        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testComputeIfAbsentWhenAbsent() {
        TestMap<String, Integer> map = new TestMap<>();
        Function<String, Integer> f = k -> k.length();

        Integer result = map.computeIfAbsent("hello", f);
        assertEquals(Integer.valueOf(5), result);
        assertEquals(Integer.valueOf(5), map.get("hello"));
    }

    @Test
    public void testComputeIfAbsentWhenPresentNonNull() {
        TestMap<String, Integer> map = new TestMap<>();
        map.put("key", 42);
        Function<String, Integer> f = k -> 0; // should not be called

        Integer result = map.computeIfAbsent("key", f);
        assertEquals(Integer.valueOf(42), result);
    }

    @Test
    public void testComputeIfAbsentWhenPresentNull() {
        TestMap<String, Integer> map = new TestMap<>();
        map.put("nullVal", null);

        Function<String, Integer> f = k -> 99;
        Integer result = map.computeIfAbsent("nullVal", f);
        assertEquals(Integer.valueOf(99), result);
        assertEquals(Integer.valueOf(99), map.get("nullVal"));
    }

    @Test
    public void testComputeIfAbsentMappingReturnsNullRemovesEntry() {
        TestMap<String, String> map = new TestMap<>();
        map.put("x", null);
        Function<String, String> f = k -> null; // compute to null

        String result = map.computeIfAbsent("x", f);
        assertNull(result);
        assertFalse(map.containsKey("x"));
    }

    @Test
    public void testComputeReplaceAndRemove() {
        TestMap<String, Integer> map = new TestMap<>();
        map.put("c", 10);

        // Increment existing value
        Integer newVal = map.compute("c", (k, v) -> v + 1);
        assertEquals(Integer.valueOf(11), newVal);
        assertEquals(Integer.valueOf(11), map.get("c"));

        // Return null to delete entry
        Integer removed = map.compute("c", (k, v) -> null);
        assertNull(removed);
        assertFalse(map.containsKey("c"));
    }

    @Test
    public void testComputeOnAbsentKey() {
        TestMap<String, String> map = new TestMap<>();
        String result = map.compute("newKey", (k, v) -> "created");
        assertEquals("created", result);
        assertEquals("created", map.get("newKey"));
    }

    @Test
    public void testMergeWhenAbsent() {
        TestMap<String, String> map = new TestMap<>();
        BiFunction<String, String, String> concat = (v1, v2) -> v1 + v2;

        String result = map.merge("m", "first", concat);
        assertEquals("first", result);
        assertEquals("first", map.get("m"));
    }

    @Test
    public void testMergeWhenPresent() {
        TestMap<String, String> map = new TestMap<>();
        map.put("m", "old");

        BiFunction<String, String, String> concat = (v1, v2) -> v1 + v2;
        String result = map.merge("m", "new", concat);
        assertEquals("oldnew", result);
        assertEquals("oldnew", map.get("m"));
    }

    @Test
    public void testMergeRemappingReturnsNullRemovesEntry() {
        TestMap<String, String> map = new TestMap<>();
        map.put("k", "value");

        BiFunction<String, String, String> remover = (v1, v2) -> null;
        String result = map.merge("k", "ignored", remover);
        assertNull(result);
        assertFalse(map.containsKey("k"));
    }

    /* ---------------------------------------------------------------------- */
    /* Collection view tests (keySet, values, entrySet)                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testKeySetOperations() {
        TestMap<String, Integer> map = new TestMap<>();
        map.put("a", 1);
        map.put(null, 2);
        map.put("b", null);

        Set<String> ks = map.keySet();
        assertEquals(3, ks.size());
        assertTrue(ks.contains("a"));
        assertTrue(ks.contains(null));
        assertTrue(ks.contains("b"));

        // remove via keySet
        assertTrue(ks.remove("a"));
        assertFalse(map.containsKey("a"));
        assertEquals(2, ks.size());

        // iterator remove
        Iterator<String> it = ks.iterator();
        while (it.hasNext()) {
            String k = it.next();
            if (k == null) {
                it.remove();
            }
        }
        assertFalse(map.containsKey(null));
        assertEquals(1, map.size());
    }

    @Test
    public void testValuesCollection() {
        TestMap<String, String> map = new TestMap<>();
        map.put("k1", "v1");
        map.put(null, null);
        map.put("k2", "v2");

        Collection<String> vals = map.values();
        assertEquals(3, vals.size());
        assertTrue(vals.contains("v1"));
        assertTrue(vals.contains("v2"));
        assertTrue(vals.contains(null));

        // remove a value (first occurrence)
        assertTrue(vals.remove("v1"));
        assertFalse(map.containsKey("k1"));
        assertEquals(2, map.size());

        // clear via collection
        vals.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    public void testEntrySetOperations() {
        TestMap<String, Integer> map = new TestMap<>();
        map.put("x", 1);
        map.put(null, null);
        map.put("y", 2);

        Set<Map.Entry<String, Integer>> entries = map.entrySet();
        assertEquals(3, entries.size());

        // find specific entry
        Map.Entry<String, Integer> target = null;
        for (Map.Entry<String, Integer> e : entries) {
            if (Objects.equals(e.getKey(), "x")) {
                target = e;
                break;
            }
        }
        assertNotNull(target);
        assertEquals(Integer.valueOf(1), target.getValue());

        // setValue via entry
        Integer old = target.setValue(10);
        assertEquals(Integer.valueOf(1), old);
        assertEquals(Integer.valueOf(10), map.get("x"));

        // remove via entrySet
        assertTrue(entries.remove(target));
        assertFalse(map.containsKey("x"));
        assertEquals(2, map.size());

        // contains check with null key/value
        Map.Entry<String, Integer> nullEntry = new AbstractMap.SimpleEntry<>(null, null);
        assertTrue(entries.contains(nullEntry));

        // remove null entry
        assertTrue(entries.remove(nullEntry));
        assertFalse(map.containsKey(null));
        assertEquals(1, map.size());
    }

    /* ---------------------------------------------------------------------- */
    /* Equality, hashCode and toString                                        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCode() {
        TestMap<String, String> map1 = new TestMap<>();
        TestMap<String, String> map2 = new TestMap<>();

        map1.put("a", "1");
        map1.put(null, null);
        map2.put(null, null);
        map2.put("a", "1");

        assertEquals(map1, map2);
        assertEquals(map2, map1);
        assertEquals(map1.hashCode(), map2.hashCode());

        map2.put("b", "2");
        assertNotEquals(map1, map2);
        assertNotEquals(map1.hashCode(), map2.hashCode());
    }

    @Test
    public void testToStringFormat() {
        TestMap<String, Integer> map = new TestMap<>();
        map.put("one", 1);
        map.put(null, null);
        map.put("two", 2);

        String s = map.toString();

        // The string must start and end with braces and contain each key=value pair.
        assertTrue(s.startsWith("{"));
        assertTrue(s.endsWith("}"));

        // Because ordering of ConcurrentHashMap is unspecified, we just verify each pair appears.
        assertThat(s, both(containsString("one=1")).and(containsString("null=null")).and(containsString("two=2")));
    }
}
