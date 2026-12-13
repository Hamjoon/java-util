package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * Test suite for {@link AbstractConcurrentNullSafeMap}.
 *
 * <p>This test class provides:
 * <ul>
 *   <li>A concrete minimal subclass {@code TestMap} that uses {@link ConcurrentHashMap}
 *       as the backing store.</li>
 *   <li>Basic functionality tests for every public method.</li>
 *   <li>Edge‑case tests that focus on {@code null} handling, sentinel usage,
 *       and the contract‑enforced exceptions (e.g., {@code merge} with a {@code null}
 *       remapping function).</li>
 * </ul>
 */
public class AbstractConcurrentNullSafeMapTest {

    /** Simple concrete implementation used for all tests. */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        TestMap() {
            super(new ConcurrentHashMap<>());
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  Helper utilities                                                       */
    /* ---------------------------------------------------------------------- */

    /** Asserts that the map contains exactly the given entries (order‑independent). */
    private static <K, V> void assertMapEquals(Map<K, V> expected, Map<K, V> actual) {
        assertEquals("Map size differs", expected.size(), actual.size());
        for (Map.Entry<K, V> e : expected.entrySet()) {
            assertTrue("Missing key: " + e.getKey(), actual.containsKey(e.getKey()));
            assertEquals("Value mismatch for key " + e.getKey(),
                    e.getValue(), actual.get(e.getKey()));
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  Basic Map operations                                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSizeIsEmptyAndClear() {
        TestMap<String, String> map = new TestMap<>();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());

        map.put("a", "1");
        map.put("b", "2");
        assertFalse(map.isEmpty());
        assertEquals(2, map.size());

        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    public void testPutGetRemoveWithNulls() {
        TestMap<String, String> map = new TestMap<>();

        // regular put/get
        assertNull(map.put("key", "value"));
        assertEquals("value", map.get("key"));

        // replace existing value
        assertEquals("value", map.put("key", "new"));
        assertEquals("new", map.get("key"));

        // null value
        assertEquals("new", map.put("key", null));
        assertNull(map.get("key"));

        // null key
        assertNull(map.put(null, "nullKey"));
        assertEquals("nullKey", map.get(null));

        // remove null key
        assertEquals("nullKey", map.remove(null));
        assertNull(map.get(null));

        // remove non‑existent key
        assertNull(map.remove("missing"));
    }

    @Test
    public void testContainsKeyAndContainsValue() {
        TestMap<String, String> map = new TestMap<>();
        map.put("k1", "v1");
        map.put(null, null);
        map.put("k2", null);
        map.put(null, "v2"); // overwrites previous null key entry

        assertTrue(map.containsKey("k1"));
        assertTrue(map.containsKey(null));
        assertFalse(map.containsKey("missing"));

        assertTrue(map.containsValue("v1"));
        assertTrue(map.containsValue(null));
        assertFalse(map.containsValue("missing"));
    }

    @Test
    public void testPutAll() {
        TestMap<String, String> map = new TestMap<>();
        Map<String, String> src = new HashMap<>();
        src.put("a", "1");
        src.put(null, "nullKey");
        src.put("b", null);

        map.putAll(src);
        assertMapEquals(src, map);
    }

    @Test
    public void testGetOrDefault() {
        TestMap<String, String> map = new TestMap<>();
        map.put("x", "y");
        assertEquals("y", map.getOrDefault("x", "def"));
        assertEquals("def", map.getOrDefault("missing", "def"));
        // null key/value handling
        map.put(null, null);
        assertNull(map.getOrDefault(null, "def"));
        assertEquals("def", map.getOrDefault("missing", null));
    }

    /* ---------------------------------------------------------------------- */
    /*  Conditional operations (putIfAbsent, replace, remove with value)       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testPutIfAbsent() {
        TestMap<String, String> map = new TestMap<>();
        assertNull(map.putIfAbsent("k", "v1"));
        assertEquals("v1", map.get("k"));
        // existing key – should not replace
        assertEquals("v1", map.putIfAbsent("k", "v2"));
        assertEquals("v1", map.get("k"));
        // null key/value
        assertNull(map.putIfAbsent(null, null));
        assertNull(map.get(null));
        assertNull(map.putIfAbsent(null, "notNull"));
        assertEquals("notNull", map.get(null));
    }

    @Test
    public void testRemoveWithValue() {
        TestMap<String, String> map = new TestMap<>();
        map.put("k", "v");
        assertTrue(map.remove("k", "v"));
        assertFalse(map.containsKey("k"));

        map.put("k", null);
        assertTrue(map.remove("k", null));
        assertFalse(map.containsKey("k"));

        map.put(null, "nullKey");
        assertTrue(map.remove(null, "nullKey"));
        assertFalse(map.containsKey(null));
    }

    @Test
    public void testReplaceTwoArgAndThreeArg() {
        TestMap<String, String> map = new TestMap<>();
        map.put("k", "old");
        // replace(K key, V value)
        assertEquals("old", map.replace("k", "new"));
        assertEquals("new", map.get("k"));

        // replace(K key, V oldValue, V newValue) – success
        assertTrue(map.replace("k", "new", "final"));
        assertEquals("final", map.get("k"));

        // replace with mismatching old value – should fail
        assertFalse(map.replace("k", "wrong", "ignored"));
        assertEquals("final", map.get("k"));

        // null handling
        map.put(null, null);
        assertEquals(null, map.replace(null, "value"));
        assertEquals("value", map.get(null));

        assertTrue(map.replace(null, "value", null));
        assertNull(map.get(null));
    }

    /* ---------------------------------------------------------------------- */
    /*  computeIfAbsent, compute, merge                                        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testComputeIfAbsent() {
        TestMap<String, String> map = new TestMap<>();

        // key absent – compute function called
        Function<String, String> f = k -> k.toUpperCase();
        assertEquals("A", map.computeIfAbsent("a", f));
        assertEquals("A", map.get("a"));

        // key present with non‑null value – function not called
        Function<String, String> fail = k -> { fail("Function should not be called"); return null; };
        assertEquals("A", map.computeIfAbsent("a", fail));

        // key present with null value – function called
        map.put("b", null);
        assertEquals("B", map.computeIfAbsent("b", f));
        assertEquals("B", map.get("b"));

        // mapping function returns null – entry removed
        map.put("c", null);
        assertNull(map.computeIfAbsent("c", k -> null));
        assertFalse(map.containsKey("c"));

        // null key handling
        assertEquals("NULL", map.computeIfAbsent(null, k -> "NULL"));
        assertEquals("NULL", map.get(null));
    }

    @Test
    public void testCompute() {
        TestMap<String, Integer> map = new TestMap<>();

        // key absent – oldValue is null
        BiFunction<String, Integer, Integer> inc = (k, v) -> (v == null ? 1 : v + 1);
        assertEquals(Integer.valueOf(1), map.compute("x", inc));
        assertEquals(Integer.valueOf(1), map.get("x"));

        // key present – increment
        assertEquals(Integer.valueOf(2), map.compute("x", inc));
        assertEquals(Integer.valueOf(2), map.get("x"));

        // compute returning null removes the entry
        BiFunction<String, Integer, Integer> remover = (k, v) -> null;
        assertNull(map.compute("x", remover));
        assertFalse(map.containsKey("x"));

        // null key handling
        assertEquals(Integer.valueOf(5), map.compute(null, (k, v) -> 5));
        assertEquals(Integer.valueOf(5), map.get(null));
    }

    @Test
    public void testMerge() {
        TestMap<String, String> map = new TestMap<>();
        BiFunction<String, String, String> concat = (v1, v2) -> v1 + v2;

        // key absent – value stored directly
        assertEquals("first", map.merge("k", "first", concat));
        assertEquals("first", map.get("k"));

        // key present – remapping function applied
        assertEquals("firstsecond", map.merge("k", "second", concat));
        assertEquals("firstsecond", map.get("k"));

        // remapping function returns null – entry removed
        assertNull(map.merge("k", "any", (v1, v2) -> null));
        assertFalse(map.containsKey("k"));

        // null key handling
        assertEquals("nullKey", map.merge(null, "nullKey", concat));
        assertEquals("nullKey", map.get(null));
    }

    @Test(expected = NullPointerException.class)
    public void testMergeNullRemappingFunctionThrows() {
        TestMap<String, String> map = new TestMap<>();
        map.merge("k", "v", null); // should NPE
    }

    @Test(expected = NullPointerException.class)
    public void testMergeNullValueThrows() {
        TestMap<String, String> map = new TestMap<>();
        map.merge("k", null, (v1, v2) -> v1); // should NPE because value argument must be non‑null
    }

    /* ---------------------------------------------------------------------- */
    /*  Collection views (values, keySet, entrySet)                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testValuesView() {
        TestMap<String, Integer> map = new TestMap<>();
        map.put("a", 1);
        map.put(null, null);
        map.put("b", 2);

        Collection<Integer> values = map.values();
        assertThat(values, containsInAnyOrder(1, null, 2));
        assertEquals(3, values.size());

        // remove via iterator
        Iterator<Integer> it = values.iterator();
        while (it.hasNext()) {
            if (it.next() == null) {
                it.remove();
            }
        }
        assertFalse(map.containsKey(null));
        assertEquals(2, map.size());
    }

    @Test
    public void testKeySetView() {
        TestMap<String, String> map = new TestMap<>();
        map.put("a", "1");
        map.put(null, "nullKey");
        map.put("b", "2");

        Set<String> keys = map.keySet();
        assertThat(keys, containsInAnyOrder("a", null, "b"));
        assertEquals(3, keys.size());

        // remove a key via set
        assertTrue(keys.remove(null));
        assertFalse(map.containsKey(null));
        assertEquals(2, map.size());
    }

    @Test
    public void testEntrySetView() {
        TestMap<String, String> map = new TestMap<>();
        map.put("x", "1");
        map.put(null, null);
        map.put("y", "2");

        Set<Map.Entry<String, String>> entries = map.entrySet();
        assertEquals(3, entries.size());

        // verify iterator returns unmasked keys/values
        for (Map.Entry<String, String> e : entries) {
            if (e.getKey() == null) {
                assertNull(e.getValue());
            } else if (e.getKey().equals("x")) {
                assertEquals("1", e.getValue());
            } else if (e.getKey().equals("y")) {
                assertEquals("2", e.getValue());
            } else {
                fail("Unexpected entry: " + e);
            }
        }

        // test entry.setValue()
        for (Map.Entry<String, String> e : entries) {
            if ("x".equals(e.getKey())) {
                String old = e.setValue("new");
                assertEquals("1", old);
                assertEquals("new", map.get("x"));
            }
        }

        // test entry removal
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

    /* ---------------------------------------------------------------------- */
    /*  equals, hashCode, toString                                              */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCode() {
        TestMap<String, String> m1 = new TestMap<>();
        TestMap<String, String> m2 = new TestMap<>();

        m1.put("a", "1");
        m1.put(null, null);
        m2.put(null, null);
        m2.put("a", "1");

        assertTrue(m1.equals(m2));
        assertTrue(m2.equals(m1));
        assertEquals(m1.hashCode(), m2.hashCode());

        m2.put("b", "2");
        assertFalse(m1.equals(m2));
    }

    @Test
    public void testToString() {
        TestMap<String, Integer> map = new TestMap<>();
        map.put("one", 1);
        map.put(null, null);
        map.put("two", 2);
        String s = map.toString();

        // The exact order is unspecified; verify that each entry appears correctly.
        assertThat(s, allOf(
                containsString("one=1"),
                containsString("null=null"),
                containsString("two=2"),
                startsWith("{"),
                endsWith("}")
        ));
    }
}
