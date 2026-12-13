package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * Unit tests for {@link AbstractConcurrentNullSafeMap}.
 *
 * The tests cover:
 *   • Basic map operations (put, get, remove, size, etc.)
 *   • Null‑key and null‑value handling
 *   • Advanced ConcurrentMap methods (putIfAbsent, computeIfAbsent, compute, merge, replace, etc.)
 *   • Collection views (keySet, values, entrySet)
 *   • equals, hashCode and toString contracts
 *   • Edge cases and expected exceptions
 */
public class AbstractConcurrentNullSafeMapTest {

    /** Simple concrete implementation that uses a ConcurrentHashMap as the backing store. */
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
     *  Public methods extracted from AbstractConcurrentNullSafeMap
     * ----------------------------------------------------------------------
     *
     * int size()
     * boolean isEmpty()
     * boolean containsKey(Object key)
     * boolean containsValue(Object value)
     * V get(Object key)
     * V put(K key, V value)
     * V remove(Object key)
     * void putAll(Map<? extends K, ? extends V> m)
     * void clear()
     * V getOrDefault(Object key, V defaultValue)
     * V putIfAbsent(K key, V value)
     * boolean remove(Object key, Object value)
     * boolean replace(K key, V oldValue, V newValue)
     * V replace(K key, V value)
     * V computeIfAbsent(K key, java.util.function.Function<? super K, ? extends V> mappingFunction)
     * V compute(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction)
     * V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction)
     * Collection<V> values()
     * Set<K> keySet()
     * Set<Entry<K,V>> entrySet()
     * boolean equals(Object o)
     * int hashCode()
     * String toString()
     */

    /* ----------------------------------------------------------------------
     *  Basic map operations
     * ---------------------------------------------------------------------- */

    @Test
    public void testPutAndGetIncludingNulls() {
        SimpleMap map = newMap();
        assertNull(map.put(null, "nullKey"));
        assertEquals("nullKey", map.get(null));

        assertNull(map.put("k1", null));
        assertNull(map.get("k1"));

        assertNull(map.put("k2", "v2"));
        assertEquals("v2", map.get("k2"));
    }

    @Test
    public void testSizeAndIsEmpty() {
        SimpleMap map = newMap();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());

        map.put("a", "1");
        assertFalse(map.isEmpty());
        assertEquals(1, map.size());

        map.put(null, null);
        assertEquals(2, map.size());
    }

    @Test
    public void testContainsKeyAndValue() {
        SimpleMap map = newMap();
        map.put("x", "y");
        map.put(null, "nullKey");
        map.put("z", null);

        assertTrue(map.containsKey("x"));
        assertTrue(map.containsKey(null));
        assertFalse(map.containsKey("missing"));

        assertTrue(map.containsValue("y"));
        assertTrue(map.containsValue(null));
        assertTrue(map.containsValue("nullKey"));
        assertFalse(map.containsValue("absent"));
    }

    @Test
    public void testRemove() {
        SimpleMap map = newMap();
        map.put("k", "v");
        map.put(null, null);
        assertEquals("v", map.remove("k"));
        assertNull(map.get("k"));
        assertNull(map.remove(null));
        assertFalse(map.containsKey(null));
    }

    @Test
    public void testPutAllAndClear() {
        SimpleMap map = newMap();
        Map<String, String> src = new HashMap<>();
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
        map.put("present", "value");
        assertEquals("value", map.getOrDefault("present", "def"));
        assertEquals("def", map.getOrDefault("absent", "def"));
        // default value can be null
        assertNull(map.getOrDefault("absent", null));
    }

    /* ----------------------------------------------------------------------
     *  ConcurrentMap specific methods
     * ---------------------------------------------------------------------- */

    @Test
    public void testPutIfAbsent() {
        SimpleMap map = newMap();
        assertNull(map.putIfAbsent("k", "v1"));
        assertEquals("v1", map.get("k"));
        // second call should return existing value and not replace it
        assertEquals("v1", map.putIfAbsent("k", "v2"));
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
    public void testReplaceThreeArgs() {
        SimpleMap map = newMap();
        map.put("k", "old");
        // wrong old value – no replace
        assertFalse(map.replace("k", "notOld", "new"));
        assertEquals("old", map.get("k"));
        // correct old value – replace succeeds
        assertTrue(map.replace("k", "old", "new"));
        assertEquals("new", map.get("k"));
    }

    @Test
    public void testReplaceTwoArgs() {
        SimpleMap map = newMap();
        map.put("k", "v1");
        assertEquals("v1", map.replace("k", "v2"));
        assertEquals("v2", map.get("k"));
        // replace on non‑existent key returns null
        assertNull(map.replace("missing", "any"));
    }

    @Test
    public void testComputeIfAbsentExistingNonNull() {
        SimpleMap map = newMap();
        map.put("k", "present");
        Function<String, String> fn = Mockito.mock(Function.class);
        // mappingFunction must NOT be invoked because key already has a non‑null value
        assertEquals("present", map.computeIfAbsent("k", fn));
        Mockito.verifyZeroInteractions(fn);
    }

    @Test
    public void testComputeIfAbsentWhenAbsent() {
        SimpleMap map = newMap();
        Function<String, String> fn = k -> k.toUpperCase();
        assertEquals("KEY", map.computeIfAbsent("key", fn));
        assertEquals("KEY", map.get("key"));
    }

    @Test
    public void testComputeIfAbsentWhenMappingReturnsNull() {
        SimpleMap map = newMap();
        Function<String, String> fn = k -> null;
        assertNull(map.computeIfAbsent("k", fn));
        assertFalse(map.containsKey("k"));
    }

    @Test
    public void testComputeIfAbsentNullMappingFunctionThrowsNPE() {
        SimpleMap map = newMap();
        try {
            map.computeIfAbsent("k", null);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {
            // expected
        }
    }

    @Test
    public void testComputeReplaceAndRemove() {
        SimpleMap map = newMap();
        map.put("k", "v1");
        BiFunction<String, String, String> fn = (k, v) -> v + "2";
        assertEquals("v12", map.compute("k", fn));
        assertEquals("v12", map.get("k"));

        // return null to delete entry
        BiFunction<String, String, String> deleteFn = (k, v) -> null;
        assertNull(map.compute("k", deleteFn));
        assertFalse(map.containsKey("k"));
    }

    @Test
    public void testMergeBasic() {
        SimpleMap map = newMap();
        BiFunction<String, String, String> concat = (v1, v2) -> v1 + v2;

        // first insert (no existing value)
        assertEquals("a", map.merge("k", "a", concat));
        assertEquals("a", map.get("k"));

        // merge with existing value
        assertEquals("ab", map.merge("k", "b", concat));
        assertEquals("ab", map.get("k"));
    }

    @Test
    public void testMergeWithNullResultRemovesEntry() {
        SimpleMap map = newMap();
        BiFunction<String, String, String> returnNull = (v1, v2) -> null;
        map.put("k", "v");
        assertNull(map.merge("k", "x", returnNull));
        assertFalse(map.containsKey("k"));
    }

    @Test
    public void testMergeRejectsNullRemappingFunction() {
        SimpleMap map = newMap();
        try {
            map.merge("k", "v", null);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {
            // expected
        }
    }

    @Test
    public void testMergeRejectsNullValueArgument() {
        SimpleMap map = newMap();
        BiFunction<String, String, String> fn = (v1, v2) -> v1 + v2;
        try {
            map.merge("k", null, fn);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {
            // expected
        }
    }

    /* ----------------------------------------------------------------------
     *  Collection view tests (values, keySet, entrySet)
     * ---------------------------------------------------------------------- */

    @Test
    public void testValuesView() {
        SimpleMap map = newMap();
        map.put("a", "1");
        map.put(null, null);
        Collection<String> vals = map.values();

        assertEquals(2, vals.size());
        assertTrue(vals.contains("1"));
        assertTrue(vals.contains(null));

        // remove via iterator should affect the map
        Iterator<String> it = vals.iterator();
        while (it.hasNext()) {
            if (it.next() == null) {
                it.remove();
            }
        }
        assertEquals(1, map.size());
        assertFalse(map.containsKey(null));
    }

    @Test
    public void testKeySetView() {
        SimpleMap map = newMap();
        map.put("x", "1");
        map.put(null, "nullKey");
        Set<String> keys = map.keySet();

        assertEquals(2, keys.size());
        assertTrue(keys.contains("x"));
        assertTrue(keys.contains(null));

        // remove a key via the set
        assertTrue(keys.remove(null));
        assertFalse(map.containsKey(null));
        assertEquals(1, map.size());
    }

    @Test
    public void testEntrySetViewAndEntryModification() {
        SimpleMap map = newMap();
        map.put("k1", "v1");
        map.put(null, null);
        Set<Map.Entry<String, String>> entries = map.entrySet();

        assertEquals(2, entries.size());

        // verify iteration and unmasking of nulls
        boolean foundNullEntry = false;
        for (Map.Entry<String, String> e : entries) {
            if (e.getKey() == null) {
                foundNullEntry = true;
                assertNull(e.getValue());
                // change value via setValue
                e.setValue("newNullVal");
            }
        }
        assertTrue(foundNullEntry);
        assertEquals("newNullVal", map.get(null));

        // remove an entry via iterator
        Iterator<Map.Entry<String, String>> it = entries.iterator();
        while (it.hasNext()) {
            Map.Entry<String, String> e = it.next();
            if ("k1".equals(e.getKey())) {
                it.remove();
            }
        }
        assertFalse(map.containsKey("k1"));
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

        assertTrue(map1.equals(map2));
        assertTrue(map2.equals(map1));
        assertEquals(map1.hashCode(), map2.hashCode());

        map2.put("b", "2");
        assertFalse(map1.equals(map2));
    }

    @Test
    public void testToString() {
        SimpleMap map = newMap();
        map.put("x", "1");
        map.put(null, null);
        String s = map.toString();
        // The exact format is delegated to MapUtilities; we only verify it is non‑null
        // and contains the known keys/values.
        assertNotNull(s);
        assertThat(s, anyOf(containsString("x=1"), containsString("null=null")));
    }
}
