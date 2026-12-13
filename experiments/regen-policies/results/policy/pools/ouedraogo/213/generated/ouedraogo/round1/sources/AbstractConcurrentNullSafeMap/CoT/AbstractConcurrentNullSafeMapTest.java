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
 * Concrete implementation of {@link AbstractConcurrentNullSafeMap} used for testing.
 */
class TestConcurrentNullSafeMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
    public TestConcurrentNullSafeMap() {
        super(new ConcurrentHashMap<>());
    }
}

/**
 * JUnit‑4 test suite for {@link AbstractConcurrentNullSafeMap}.
 *
 * The public API of {@code AbstractConcurrentNullSafeMap} is:
 *
 * <pre>
 * int size()
 * boolean isEmpty()
 * boolean containsKey(Object key)
 * boolean containsValue(Object value)
 * V get(Object key)
 * V put(K key, V value)
 * V remove(Object key)
 * void putAll(Map<? extends K,? extends V> m)
 * void clear()
 * V getOrDefault(Object key, V defaultValue)
 * V putIfAbsent(K key, V value)
 * boolean remove(Object key, Object value)
 * boolean replace(K key, V oldValue, V newValue)
 * V replace(K key, V value)
 * V computeIfAbsent(K key, Function<? super K,? extends V> mappingFunction)
 * V compute(K key, BiFunction<? super K,? super V,? extends V> remappingFunction)
 * V merge(K key, V value, BiFunction<? super V,? super V,? extends V> remappingFunction)
 * Collection<V> values()
 * Set<K> keySet()
 * Set<Entry<K,V>> entrySet()
 * boolean equals(Object o)
 * int hashCode()
 * String toString()
 * </pre>
 */
public class AbstractConcurrentNullSafeMapTest {

    /* ---------------------------------------------------------------------- */
    /*  Basic map operations (put, get, remove, size, isEmpty)                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testBasicPutGetRemove() {
        TestConcurrentNullSafeMap<String, String> map = new TestConcurrentNullSafeMap<>();

        // put with null key
        assertNull(map.put(null, "nullKey"));
        assertEquals("nullKey", map.get(null));

        // put with null value
        assertNull(map.put("key", null));
        assertNull(map.get("key"));

        // replace existing entry
        assertEquals("nullKey", map.put(null, "newNullKey"));
        assertEquals("newNullKey", map.get(null));

        // remove
        assertEquals("newNullKey", map.remove(null));
        assertNull(map.get(null));
        assertTrue(map.isEmpty());
    }

    @Test
    public void testSizeAndIsEmpty() {
        TestConcurrentNullSafeMap<Integer, Integer> map = new TestConcurrentNullSafeMap<>();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());

        map.put(1, 10);
        map.put(2, null);
        map.put(null, 30);

        assertFalse(map.isEmpty());
        assertEquals(3, map.size());

        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    public void testContainsKeyAndContainsValue() {
        TestConcurrentNullSafeMap<String, String> map = new TestConcurrentNullSafeMap<>();
        map.put("a", "alpha");
        map.put(null, "nullKey");
        map.put("b", null);

        assertTrue(map.containsKey("a"));
        assertTrue(map.containsKey(null));
        assertTrue(map.containsKey("b"));
        assertFalse(map.containsKey("c"));

        assertTrue(map.containsValue("alpha"));
        assertTrue(map.containsValue(null));
        assertTrue(map.containsValue("nullKey"));
        assertFalse(map.containsValue("omega"));
    }

    @Test
    public void testPutAllAndClear() {
        TestConcurrentNullSafeMap<String, String> map = new TestConcurrentNullSafeMap<>();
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
        TestConcurrentNullSafeMap<String, String> map = new TestConcurrentNullSafeMap<>();
        map.put("present", "value");

        assertEquals("value", map.getOrDefault("present", "default"));
        assertEquals("default", map.getOrDefault("absent", "default"));
        assertEquals("default", map.getOrDefault(null, "default"));
    }

    @Test
    public void testPutIfAbsent() {
        TestConcurrentNullSafeMap<String, String> map = new TestConcurrentNullSafeMap<>();
        map.put("k", "v1");

        // key already present – should not replace
        assertEquals("v1", map.putIfAbsent("k", "v2"));
        assertEquals("v1", map.get("k"));

        // absent key – should insert
        assertNull(map.putIfAbsent("new", "newValue"));
        assertEquals("newValue", map.get("new"));
    }

    @Test
    public void testConditionalRemove() {
        TestConcurrentNullSafeMap<String, String> map = new TestConcurrentNullSafeMap<>();
        map.put("a", "1");
        map.put(null, "nullValue");
        map.put("b", null);

        // correct value
        assertTrue(map.remove("a", "1"));
        assertFalse(map.containsKey("a"));

        // wrong value
        assertFalse(map.remove(null, "wrong"));
        assertTrue(map.containsKey(null));

        // null value removal
        assertTrue(map.remove("b", null));
        assertFalse(map.containsKey("b"));
    }

    @Test
    public void testReplaceMethods() {
        TestConcurrentNullSafeMap<String, String> map = new TestConcurrentNullSafeMap<>();
        map.put("k", "old");
        map.put(null, "nullOld");
        map.put("nullValKey", null);

        // replace(K, oldV, newV) – success
        assertTrue(map.replace("k", "old", "new"));
        assertEquals("new", map.get("k"));

        // replace(K, oldV, newV) – failure
        assertFalse(map.replace("k", "old", "newer"));
        assertEquals("new", map.get("k"));

        // replace(K, V) – existing key
        assertEquals("new", map.replace("k", "final"));
        assertEquals("final", map.get("k"));

        // replace(K, V) – null key
        assertEquals("nullOld", map.replace(null, "nullNew"));
        assertEquals("nullNew", map.get(null));

        // replace on a key mapped to null – should return null and set new value
        assertNull(map.replace("nullValKey", "any"));
        assertEquals("any", map.get("nullValKey"));
    }

    /* ---------------------------------------------------------------------- */
    /*  computeIfAbsent, compute, merge – edge cases and null handling         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testComputeIfAbsentWhenAbsentAndMappingReturnsValue() {
        TestConcurrentNullSafeMap<String, String> map = new TestConcurrentNullSafeMap<>();
        Function<String, String> mapping = k -> k.toUpperCase();

        String result = map.computeIfAbsent("c", mapping);
        assertEquals("C", result);
        assertEquals("C", map.get("c"));
    }

    @Test
    public void testComputeIfAbsentWhenAbsentAndMappingReturnsNull() {
        TestConcurrentNullSafeMap<String, String> map = new TestConcurrentNullSafeMap<>();
        Function<String, String> mapping = k -> null;

        String result = map.computeIfAbsent("c", mapping);
        assertNull(result);
        assertFalse(map.containsKey("c"));
    }

    @Test
    public void testComputeIfAbsentWhenPresentNonNullValue() {
        TestConcurrentNullSafeMap<String, String> map = new TestConcurrentNullSafeMap<>();
        map.put("x", "existing");

        Function<String, String> mapping = k -> "computed";
        String result = map.computeIfAbsent("x", mapping);
        assertEquals("existing", result);
        assertEquals("existing", map.get("x"));
    }

    @Test
    public void testComputeWhenRemappingReturnsValue() {
        TestConcurrentNullSafeMap<String, Integer> map = new TestConcurrentNullSafeMap<>();
        map.put("counter", 1);

        BiFunction<String, Integer, Integer> remap = (k, v) -> v + 5;
        Integer result = map.compute("counter", remap);
        assertEquals(Integer.valueOf(6), result);
        assertEquals(Integer.valueOf(6), map.get("counter"));
    }

    @Test
    public void testComputeWhenRemappingReturnsNullRemovesEntry() {
        TestConcurrentNullSafeMap<String, String> map = new TestConcurrentNullSafeMap<>();
        map.put("toRemove", "value");

        BiFunction<String, String, String> remap = (k, v) -> null;
        String result = map.compute("toRemove", remap);
        assertNull(result);
        assertFalse(map.containsKey("toRemove"));
    }

    @Test
    public void testMergeWithExistingKeyAndNonNullResult() {
        TestConcurrentNullSafeMap<String, Integer> map = new TestConcurrentNullSafeMap<>();
        map.put("sum", 10);

        BiFunction<Integer, Integer, Integer> mergeFn = Integer::sum;
        Integer result = map.merge("sum", 5, mergeFn);
        assertEquals(Integer.valueOf(15), result);
        assertEquals(Integer.valueOf(15), map.get("sum"));
    }

    @Test
    public void testMergeWhenRemappingReturnsNullRemovesEntry() {
        TestConcurrentNullSafeMap<String, String> map = new TestConcurrentNullSafeMap<>();
        map.put("k", "v1");

        BiFunction<String, String, String> remap = (oldV, newV) -> null;
        String result = map.merge("k", "v2", remap);
        assertNull(result);
        assertFalse(map.containsKey("k"));
    }

    @Test(expected = NullPointerException.class)
    public void testMergeNullRemappingFunctionThrowsNPE() {
        TestConcurrentNullSafeMap<String, String> map = new TestConcurrentNullSafeMap<>();
        map.merge("k", "v", null);
    }

    @Test(expected = NullPointerException.class)
    public void testMergeNullValueThrowsNPE() {
        TestConcurrentNullSafeMap<String, String> map = new TestConcurrentNullSafeMap<>();
        BiFunction<String, String, String> remap = (a, b) -> a + b;
        map.merge("k", null, remap);
    }

    /* ---------------------------------------------------------------------- */
    /*  Collection views: keySet, values, entrySet                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testKeySetOperations() {
        TestConcurrentNullSafeMap<String, Integer> map = new TestConcurrentNullSafeMap<>();
        map.put("one", 1);
        map.put(null, 0);
        map.put("two", 2);

        Set<String> ks = map.keySet();
        assertEquals(3, ks.size());
        assertTrue(ks.contains("one"));
        assertTrue(ks.contains(null));
        assertTrue(ks.contains("two"));
        assertFalse(ks.contains("three"));

        // remove via keySet
        assertTrue(ks.remove(null));
        assertFalse(map.containsKey(null));
        assertEquals(2, ks.size());

        // iterator remove
        Iterator<String> it = ks.iterator();
        while (it.hasNext()) {
            String k = it.next();
            if ("one".equals(k)) {
                it.remove();
            }
        }
        assertFalse(map.containsKey("one"));
        assertEquals(1, ks.size());
    }

    @Test
    public void testValuesOperations() {
        TestConcurrentNullSafeMap<String, String> map = new TestConcurrentNullSafeMap<>();
        map.put("a", "alpha");
        map.put("b", null);
        map.put(null, "nullKey");

        Collection<String> vals = map.values();
        assertEquals(3, vals.size());
        assertTrue(vals.contains("alpha"));
        assertTrue(vals.contains(null));
        assertTrue(vals.contains("nullKey"));

        // remove via iterator
        Iterator<String> it = vals.iterator();
        while (it.hasNext()) {
            String v = it.next();
            if ("alpha".equals(v)) {
                it.remove();
            }
        }
        assertFalse(map.containsKey("a"));
        assertEquals(2, vals.size());
    }

    @Test
    public void testEntrySetOperations() {
        TestConcurrentNullSafeMap<String, Integer> map = new TestConcurrentNullSafeMap<>();
        map.put("x", 100);
        map.put(null, null);
        map.put("y", 200);

        Set<Map.Entry<String, Integer>> entries = map.entrySet();
        assertEquals(3, entries.size());

        // contains specific entry (including nulls)
        Map.Entry<String, Integer> e1 = new AbstractMap.SimpleEntry<>("x", 100);
        Map.Entry<String, Integer> e2 = new AbstractMap.SimpleEntry<>(null, null);
        assertTrue(entries.contains(e1));
        assertTrue(entries.contains(e2));

        // remove via entrySet
        assertTrue(entries.remove(e1));
        assertFalse(map.containsKey("x"));
        assertEquals(2, entries.size());

        // modify value via setValue()
        for (Map.Entry<String, Integer> e : entries) {
            if ("y".equals(e.getKey())) {
                e.setValue(999);
            }
        }
        assertEquals(Integer.valueOf(999), map.get("y"));
    }

    /* ---------------------------------------------------------------------- */
    /*  equals, hashCode and toString                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCode() {
        TestConcurrentNullSafeMap<String, String> map1 = new TestConcurrentNullSafeMap<>();
        TestConcurrentNullSafeMap<String, String> map2 = new TestConcurrentNullSafeMap<>();

        map1.put("a", "1");
        map1.put(null, null);
        map1.put("b", "2");

        map2.put(null, null);
        map2.put("b", "2");
        map2.put("a", "1");

        assertTrue(map1.equals(map2));
        assertTrue(map2.equals(map1));
        assertEquals(map1.hashCode(), map2.hashCode());

        // compare with a plain HashMap having same content
        Map<String, String> plain = new HashMap<>();
        plain.put("a", "1");
        plain.put(null, null);
        plain.put("b", "2");
        assertTrue(map1.equals(plain));
        assertTrue(plain.equals(map1));
    }

    @Test
    public void testToStringFormat() {
        TestConcurrentNullSafeMap<String, Integer> map = new TestConcurrentNullSafeMap<>();
        map.put("one", 1);
        map.put(null, null);
        map.put("two", 2);

        String s = map.toString();
        // The exact order is not guaranteed, but the string must contain all pairs.
        assertThat(s, allOf(
                containsString("one=1"),
                containsString("two=2"),
                containsString("null=null"),
                startsWith("{"),
                endsWith("}")
        ));
    }

    /* ---------------------------------------------------------------------- */
    /*  Edge cases for internal helper methods (mask/unmask) via public API   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testContainsValueWithNullSentinel() {
        TestConcurrentNullSafeMap<String, String> map = new TestConcurrentNullSafeMap<>();
        map.put("k1", null);
        assertTrue(map.containsValue(null));
        assertFalse(map.containsValue("something"));
    }

    @Test
    public void testGetOrDefaultWhenStoredNullValue() {
        TestConcurrentNullSafeMap<String, String> map = new TestConcurrentNullSafeMap<>();
        map.put("k", null);
        // The stored null should be returned, not the default.
        assertNull(map.getOrDefault("k", "default"));
    }
}
