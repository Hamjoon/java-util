package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * JUnit‑4 test suite for {@link AbstractConcurrentNullSafeMap}.
 *
 * The suite covers:
 * <ul>
 *   <li>All public API methods (including size, isEmpty, contains*, get, put, remove, …)</li>
 *   <li>Typical usage with non‑null keys/values</li>
 *   <li>Edge cases involving {@code null} keys and values (the map is null‑safe)</li>
 *   <li>Exception handling for methods that validate arguments (e.g. {@code merge})</li>
 *   <li>Correct behaviour of the collection views (keySet, values, entrySet)</li>
 *   <li>equals, hashCode and toString contracts</li>
 * </ul>
 *
 * A concrete subclass of the abstract map is defined locally for testing
 * purposes – it simply delegates to a {@link ConcurrentHashMap}.
 */
public class AbstractConcurrentNullSafeMapTest {

    /** Simple concrete implementation used only for testing. */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {
        public TestMap() {
            super(new ConcurrentHashMap<>());
        }
    }

    /** Helper to create a fresh map for each test. */
    private TestMap newMap() {
        return new TestMap();
    }

    /* ---------------------------------------------------------------------- */
    /*  1. Basic Map contract (size, isEmpty, clear, put, get, remove)        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSizeIsEmptyAndClear() {
        TestMap map = newMap();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());

        map.put("a", "A");
        map.put("b", "B");
        assertFalse(map.isEmpty());
        assertEquals(2, map.size());

        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    public void testPutGetRemoveWithNonNulls() {
        TestMap map = newMap();
        assertNull(map.put("k1", "v1"));
        assertEquals("v1", map.get("k1"));
        assertEquals("v1", map.remove("k1"));
        assertNull(map.get("k1"));
    }

    @Test
    public void testPutGetRemoveWithNullKeyAndValue() {
        TestMap map = newMap();
        // null key
        assertNull(map.put(null, "val"));
        assertEquals("val", map.get(null));
        assertEquals("val", map.remove(null));
        assertNull(map.get(null));

        // null value
        assertNull(map.put("key", null));
        assertNull(map.get("key"));
        assertNull(map.remove("key"));
    }

    @Test
    public void testPutAllAndContains() {
        TestMap map = newMap();
        Map<String, String> src = new HashMap<>();
        src.put("x", "X");
        src.put(null, null);
        src.put("y", null);
        map.putAll(src);

        assertTrue(map.containsKey("x"));
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue("X"));
        assertTrue(map.containsValue(null));
        assertEquals(3, map.size());
    }

    /* ---------------------------------------------------------------------- */
    /*  2. containsKey / containsValue edge cases                              */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testContainsKeyAndValueWithNulls() {
        TestMap map = newMap();
        map.put(null, null);
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue(null));

        map.put("k", null);
        assertTrue(map.containsKey("k"));
        assertTrue(map.containsValue(null));

        map.put(null, "v");
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue("v"));
    }

    /* ---------------------------------------------------------------------- */
    /*  3. getOrDefault, putIfAbsent                                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetOrDefault() {
        TestMap map = newMap();
        map.put("a", "A");
        assertEquals("A", map.getOrDefault("a", "def"));
        assertEquals("def", map.getOrDefault("missing", "def"));
        assertEquals("def", map.getOrDefault(null, "def"));
    }

    @Test
    public void testPutIfAbsent() {
        TestMap map = newMap();
        assertNull(map.putIfAbsent("k", "v1"));
        assertEquals("v1", map.get("k"));
        // subsequent putIfAbsent should return existing value
        assertEquals("v1", map.putIfAbsent("k", "v2"));
        assertEquals("v1", map.get("k"));
    }

    /* ---------------------------------------------------------------------- */
    /*  4. Conditional remove, replace                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConditionalRemove() {
        TestMap map = newMap();
        map.put("k", "v");
        assertFalse(map.remove("k", "wrong"));
        assertTrue(map.remove("k", "v"));
        assertNull(map.get("k"));
    }

    @Test
    public void testReplaceThreeArg() {
        TestMap map = newMap();
        map.put("k", "old");
        assertTrue(map.replace("k", "old", "new"));
        assertEquals("new", map.get("k"));
        // fail when old value does not match
        assertFalse(map.replace("k", "old", "another"));
        assertEquals("new", map.get("k"));
    }

    @Test
    public void testReplaceTwoArg() {
        TestMap map = newMap();
        map.put("k", "first");
        assertEquals("first", map.replace("k", "second"));
        assertEquals("second", map.get("k"));
        // replace non‑existing key returns null
        assertNull(map.replace("missing", "value"));
    }

    /* ---------------------------------------------------------------------- */
    /*  5. computeIfAbsent, compute, merge                                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testComputeIfAbsentCreatesValue() {
        TestMap map = newMap();
        Function<String, String> mapping = s -> s.toUpperCase();
        assertEquals("A", map.computeIfAbsent("a", mapping));
        // value already present – mapping not invoked again
        assertEquals("A", map.computeIfAbsent("a", s -> { fail("Mapping should not be called"); return null; }));
    }

    @Test
    public void testComputeIfAbsentWithNullResultRemovesEntry() {
        TestMap map = newMap();
        map.put("k", null);
        Function<String, String> returnsNull = s -> null;
        assertNull(map.computeIfAbsent("k", returnsNull));
        assertFalse(map.containsKey("k"));
    }

    @Test
    public void testComputeReplacesValueAndHandlesNullResult() {
        TestMap map = newMap();
        map.put("k", "v");
        BiFunction<String, String, String> remap = (k, v) -> v + "2";
        assertEquals("v2", map.compute("k", remap));
        // compute returning null removes the entry
        BiFunction<String, String, String> remove = (k, v) -> null;
        assertNull(map.compute("k", remove));
        assertFalse(map.containsKey("k"));
    }

    @Test
    public void testMergeCombinesValues() {
        TestMap map = newMap();
        BiFunction<String, String, String> concat = (oldV, newV) -> oldV + newV;
        // first merge – key absent
        assertEquals("A", map.merge("k", "A", concat));
        // second merge – combines
        assertEquals("AB", map.merge("k", "B", concat));
    }

    @Test(expected = NullPointerException.class)
    public void testMergeRejectsNullRemappingFunction() {
        TestMap map = newMap();
        map.merge("k", "v", null);
    }

    @Test(expected = NullPointerException.class)
    public void testMergeRejectsNullValueArgument() {
        TestMap map = newMap();
        BiFunction<String, String, String> dummy = (a, b) -> a;
        map.merge("k", null, dummy);
    }

    /* ---------------------------------------------------------------------- */
    /*  6. Collection views (keySet, values, entrySet)                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testKeySetContainsAndRemove() {
        TestMap map = newMap();
        map.put("a", "A");
        map.put(null, "nullKey");
        Set<String> ks = map.keySet();

        assertTrue(ks.contains("a"));
        assertTrue(ks.contains(null));
        assertFalse(ks.contains("missing"));

        assertTrue(ks.remove(null));
        assertFalse(map.containsKey(null));
        assertEquals(1, ks.size());
    }

    @Test
    public void testValuesCollectionIterationAndRemoval() {
        TestMap map = newMap();
        map.put("a", "A");
        map.put("b", null);
        Collection<String> vals = map.values();

        List<String> captured = new ArrayList<>();
        for (String v : vals) {
            captured.add(v);
        }
        assertThat(captured, containsInAnyOrder("A", null));

        // remove via iterator
        Iterator<String> it = vals.iterator();
        while (it.hasNext()) {
            if (it.next() == null) {
                it.remove();
            }
        }
        assertFalse(map.containsValue(null));
        assertEquals(1, map.size());
    }

    @Test
    public void testEntrySetOperations() {
        TestMap map = newMap();
        map.put("x", "X");
        map.put(null, null);
        Set<Map.Entry<String, String>> entries = map.entrySet();

        // verify contains
        Map.Entry<String, String> e1 = new AbstractMap.SimpleEntry<>("x", "X");
        Map.Entry<String, String> e2 = new AbstractMap.SimpleEntry<>(null, null);
        assertTrue(entries.contains(e1));
        assertTrue(entries.contains(e2));

        // modify an entry's value via setValue
        for (Map.Entry<String, String> e : entries) {
            if ("x".equals(e.getKey())) {
                e.setValue("newX");
            }
        }
        assertEquals("newX", map.get("x"));

        // remove an entry via collection.remove
        assertTrue(entries.remove(e2));
        assertFalse(map.containsKey(null));
        assertEquals(1, map.size());
    }

    /* ---------------------------------------------------------------------- */
    /*  7. equals, hashCode, toString                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCode() {
        TestMap map1 = newMap();
        TestMap map2 = newMap();

        map1.put("a", "A");
        map1.put(null, null);
        map2.put(null, null);
        map2.put("a", "A");

        assertEquals(map1, map2);
        assertEquals(map1.hashCode(), map2.hashCode());

        map2.put("b", "B");
        assertNotEquals(map1, map2);
    }

    @Test
    public void testToStringFormatting() {
        TestMap map = newMap();
        assertEquals("{}", map.toString());

        map.put("k1", "v1");
        map.put(null, "nullKey");
        map.put("k2", null);
        String s = map.toString();

        // Order is unspecified because underlying map is unordered; verify components
        assertTrue(s.startsWith("{"));
        assertTrue(s.endsWith("}"));
        assertThat(s, containsString("k1=v1"));
        assertThat(s, containsString("null=nullKey"));
        assertThat(s, containsString("k2=null"));
    }

    /* ---------------------------------------------------------------------- */
    /*  8. Internal helper masking (indirectly verified via public API)       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testMaskingAllowsDistinctNullKeyAndValue() {
        TestMap map = newMap();
        map.put(null, null); // both key and value are null
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue(null));
        assertEquals(1, map.size());

        map.put("nullKey", null);
        map.put(null, "nullValue");
        assertTrue(map.containsKey("nullKey"));
        assertTrue(map.containsValue("nullValue"));
        assertEquals(3, map.size());
    }
}
