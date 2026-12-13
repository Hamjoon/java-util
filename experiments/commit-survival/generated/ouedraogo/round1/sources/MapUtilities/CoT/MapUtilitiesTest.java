package com.cedarsoftware.util;

import org.junit.Test;
import java.util.*;

import static org.junit.Assert.*;

public class MapUtilitiesTest {

    /* ----------------------------------------------------------------------
     *  Public method signatures extracted from MapUtilities
     * ---------------------------------------------------------------------- */
    // <T> T get(Map<?, T> map, Object key, T def)
    // <T extends Throwable> Object getOrThrow(Map<?, ?> map, Object key, T throwable) throws T
    // boolean isEmpty(Map map)
    // <T> Map<Class<?>, Set<T>> dupe(Map<Class<?>, Set<T>> other, boolean unmodifiable)
    // <T, V> Map<T, Set<V>> cloneMapOfSets(Map<T, Set<V>> original, boolean immutable)
    // <T, U, V> Map<T, Map<U, V>> cloneMapOfMaps(Map<T, Map<U, V>> original, boolean immutable)
    // <K, V> Map<K, V> mapOf()
    // <K, V> Map<K, V> mapOf(K k, V v)
    // <K, V> Map<K, V> mapOf(K k1, V v1, K k2, V v2)
    // <K, V> Map<K, V> mapOf(K k1, V v1, K k2, V v2, K k3, V v3)
    // <K, V> Map<K, V> mapOf(K k1, V v1, K k2, V v2, K k3, V v3, K k4, V v4)
    // <K, V> Map<K, V> mapOf(K k1, V v1, K k2, V v2, K k3, V v3, K k4, V v4, K k5, V v5)
    // <K, V> Map<K, V> mapOf(K k1, V v1, K k2, V v2, K k3, V v3, K k4, V v4, K k5, V v5, K k6, V v6)

    /* ----------------------------------------------------------------------
     *  Basic functional tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetReturnsValue() {
        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        Integer result = MapUtilities.get(map, "one", -1);
        assertEquals(Integer.valueOf(1), result);
    }

    @Test
    public void testGetReturnsDefaultWhenMissingOrNull() {
        Map<String, Integer> map = new HashMap<>();
        map.put("nullValue", null);
        // missing key
        Integer missing = MapUtilities.get(map, "missing", -1);
        assertEquals(Integer.valueOf(-1), missing);
        // present but null value
        Integer nullVal = MapUtilities.get(map, "nullValue", -1);
        assertEquals(Integer.valueOf(-1), nullVal);
    }

    @Test(expected = NullPointerException.class)
    public void testGetWithNullMapThrowsNPE() {
        MapUtilities.get(null, "key", "def");
    }

    @Test
    public void testGetOrThrowReturnsValue() throws Exception {
        Map<String, String> map = new HashMap<>();
        map.put("k", "v");
        Object result = MapUtilities.getOrThrow(map, "k", new IllegalArgumentException());
        assertEquals("v", result);
    }

    @Test
    public void testGetOrThrowReturnsNullValue() throws Exception {
        Map<String, String> map = new HashMap<>();
        map.put("k", null);
        Object result = MapUtilities.getOrThrow(map, "k", new IllegalStateException());
        assertNull(result);
    }

    @Test(expected = NullPointerException.class)
    public void testGetOrThrowMapNullThrowsNPE() throws Throwable {
        MapUtilities.getOrThrow(null, "k", new RuntimeException());
    }

    @Test(expected = NullPointerException.class)
    public void testGetOrThrowThrowableNullThrowsNPE() throws Throwable {
        Map<String, String> map = new HashMap<>();
        MapUtilities.getOrThrow(map, "k", null);
    }

    @Test
    public void testGetOrThrowThrowsProvidedException() {
        Map<String, String> map = new HashMap<>();
        RuntimeException toThrow = new RuntimeException("not found");
        try {
            MapUtilities.getOrThrow(map, "missing", toThrow);
            fail("Expected RuntimeException to be thrown");
        } catch (RuntimeException e) {
            assertSame(toThrow, e);
        }
    }

    @Test
    public void testIsEmpty() {
        assertTrue(MapUtilities.isEmpty(null));
        assertTrue(MapUtilities.isEmpty(new HashMap<>()));
        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        assertFalse(MapUtilities.isEmpty(map));
    }

    @Test
    public void testDupeMutableCopy() {
        Map<Class<?>, Set<String>> original = new LinkedHashMap<>();
        Set<String> set = new HashSet<>(Arrays.asList("x", "y"));
        original.put(String.class, set);

        Map<Class<?>, Set<String>> copy = MapUtilities.dupe(original, false);
        assertEquals(original, copy);
        // modify copy should not affect original
        copy.get(String.class).add("z");
        assertFalse(original.get(String.class).contains("z"));
    }

    @Test
    public void testDupeUnmodifiable() {
        Map<Class<?>, Set<Integer>> original = new LinkedHashMap<>();
        Set<Integer> numbers = new HashSet<>(Arrays.asList(1, 2));
        original.put(Integer.class, numbers);

        Map<Class<?>, Set<Integer>> copy = MapUtilities.dupe(original, true);
        assertEquals(original, copy);
        // map itself should be unmodifiable
        try {
            copy.put(Double.class, new HashSet<>());
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {}

        // inner set should be unmodifiable
        try {
            copy.get(Integer.class).add(3);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testCloneMapOfSetsMutable() {
        Map<String, Set<Integer>> original = new HashMap<>();
        original.put("a", new HashSet<>(Arrays.asList(1, 2)));

        Map<String, Set<Integer>> clone = MapUtilities.cloneMapOfSets(original, false);
        assertEquals(original, clone);
        // modify clone should not affect original
        clone.get("a").add(3);
        assertFalse(original.get("a").contains(3));
    }

    @Test
    public void testCloneMapOfSetsImmutable() {
        Map<String, Set<Integer>> original = new HashMap<>();
        original.put("a", new HashSet<>(Arrays.asList(1, 2)));

        Map<String, Set<Integer>> clone = MapUtilities.cloneMapOfSets(original, true);
        assertEquals(original, clone);
        // map should be unmodifiable
        try {
            clone.put("b", new HashSet<>());
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {}

        // inner set should be unmodifiable
        try {
            clone.get("a").add(3);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testCloneMapOfMapsMutable() {
        Map<String, Map<Integer, String>> original = new HashMap<>();
        Map<Integer, String> inner = new HashMap<>();
        inner.put(1, "one");
        original.put("first", inner);

        Map<String, Map<Integer, String>> clone = MapUtilities.cloneMapOfMaps(original, false);
        assertEquals(original, clone);
        // modify clone's inner map should not affect original
        clone.get("first").put(2, "two");
        assertNull(original.get("first").get(2));
    }

    @Test
    public void testCloneMapOfMapsImmutable() {
        Map<String, Map<Integer, String>> original = new HashMap<>();
        Map<Integer, String> inner = new HashMap<>();
        inner.put(1, "one");
        original.put("first", inner);

        Map<String, Map<Integer, String>> clone = MapUtilities.cloneMapOfMaps(original, true);
        assertEquals(original, clone);
        // map itself unmodifiable
        try {
            clone.put("second", new HashMap<>());
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {}

        // inner map unmodifiable
        try {
            clone.get("first").put(2, "two");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testMapOfZero() {
        Map<String, Integer> empty = MapUtilities.mapOf();
        assertTrue(empty.isEmpty());
        try {
            empty.put("x", 1);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testMapOfOne() {
        Map<String, Integer> map = MapUtilities.mapOf("a", 10);
        assertEquals(1, map.size());
        assertEquals(Integer.valueOf(10), map.get("a"));
        try {
            map.put("b", 20);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testMapOfMultiple() {
        Map<String, Integer> map = MapUtilities.mapOf(
                "a", 1,
                "b", 2,
                "c", 3,
                "d", 4,
                "e", 5,
                "f", 6);
        assertEquals(6, map.size());
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(6), map.get("f"));
        try {
            map.remove("a");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {}
    }

    /* ----------------------------------------------------------------------
     *  Additional edge‑case tests for mapOf overloads with duplicate keys
     * ---------------------------------------------------------------------- */
    @Test
    public void testMapOfDuplicateKeyKeepsLastValue() {
        // The implementation uses put sequentially; later value overwrites earlier.
        Map<String, Integer> map = MapUtilities.mapOf("k", 1, "k", 2);
        assertEquals(1, map.size());
        assertEquals(Integer.valueOf(2), map.get("k"));
    }
}
