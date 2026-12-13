package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class MapUtilitiesTest {

    /* --------------------------------------------------------------------- */
    /* 1. get(Map, Object, T)                                                */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetFoundAndDefault() {
        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        assertEquals(Integer.valueOf(1), MapUtilities.get(map, "one", 99));
        // missing key → default
        assertEquals(Integer.valueOf(99), MapUtilities.get(map, "two", 99));
        // key present with null value → default
        map.put("nullKey", null);
        assertEquals(Integer.valueOf(99), MapUtilities.get(map, "nullKey", 99));
    }

    /* --------------------------------------------------------------------- */
    /* 2. getOrThrow(Map, Object, Throwable)                                 */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetOrThrowFound() throws Throwable {
        Map<String, String> map = new HashMap<>();
        map.put("k", "v");
        Object result = MapUtilities.getOrThrow(map, "k", new IllegalStateException());
        assertEquals("v", result);
    }

    @Test
    public void testGetOrThrowFoundNullValue() throws Throwable {
        Map<String, String> map = new HashMap<>();
        map.put("k", null);
        Object result = MapUtilities.getOrThrow(map, "k", new IllegalArgumentException());
        assertNull(result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetOrThrowMissingKeyThrowsProvidedException() throws Throwable {
        Map<String, String> map = new HashMap<>();
        map.put("present", "value");
        MapUtilities.getOrThrow(map, "missing", new IllegalArgumentException("missing"));
    }

    @Test(expected = NullPointerException.class)
    public void testGetOrThrowNullMap() throws Throwable {
        MapUtilities.getOrThrow(null, "any", new RuntimeException());
    }

    @Test(expected = NullPointerException.class)
    public void testGetOrThrowNullThrowable() throws Throwable {
        Map<String, String> map = new HashMap<>();
        map.put("k", "v");
        MapUtilities.getOrThrow(map, "k", null);
    }

    /* --------------------------------------------------------------------- */
    /* 3. isEmpty(Map)                                                       */
    /* --------------------------------------------------------------------- */
    @Test
    public void testIsEmpty() {
        assertTrue(MapUtilities.isEmpty(null));

        Map<String, Integer> empty = new HashMap<>();
        assertTrue(MapUtilities.isEmpty(empty));

        empty.put("a", 1);
        assertFalse(MapUtilities.isEmpty(empty));
    }

    /* --------------------------------------------------------------------- */
    /* 4. dupe(Map<Class<?>, Set<T>>, boolean)                               */
    /* --------------------------------------------------------------------- */
    @Test
    public void testDupeMutable() {
        Map<Class<?>, Set<String>> src = new LinkedHashMap<>();
        src.put(String.class, new HashSet<>(Arrays.asList("a", "b")));

        Map<Class<?>, Set<String>> copy = MapUtilities.dupe(src, false);
        assertEquals(src, copy);
        assertFalse(copy instanceof Collections.UnmodifiableMap);
        // modify copy – should not affect src
        copy.get(String.class).add("c");
        assertFalse(src.get(String.class).contains("c"));
    }

    @Test
    public void testDupeUnmodifiable() {
        Map<Class<?>, Set<String>> src = new LinkedHashMap<>();
        src.put(Integer.class, new HashSet<>(Collections.singleton("x")));

        Map<Class<?>, Set<String>> copy = MapUtilities.dupe(src, true);
        // map must be unmodifiable
        try {
            copy.put(Long.class, new HashSet<>());
            fail("Expected UnsupportedOperationException on map modification");
        } catch (UnsupportedOperationException ignored) {}

        // inner set must be unmodifiable
        try {
            copy.get(Integer.class).add("y");
            fail("Expected UnsupportedOperationException on set modification");
        } catch (UnsupportedOperationException ignored) {}

        // original can still be changed without affecting copy
        src.get(Integer.class).add("y");
        assertFalse(copy.get(Integer.class).contains("y"));
    }

    @Test
    public void testDupeEmpty() {
        Map<Class<?>, Set<String>> src = Collections.emptyMap();
        Map<Class<?>, Set<String>> copy = MapUtilities.dupe(src, false);
        assertTrue(copy.isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /* 5. cloneMapOfSets(Map<T, Set<V>>, boolean)                            */
    /* --------------------------------------------------------------------- */
    @Test
    public void testCloneMapOfSetsMutable() {
        Map<Integer, Set<String>> src = new HashMap<>();
        src.put(1, new HashSet<>(Arrays.asList("a", "b")));

        Map<Integer, Set<String>> clone = MapUtilities.cloneMapOfSets(src, false);
        assertEquals(src, clone);
        // map mutability
        clone.put(2, new HashSet<>(Collections.singleton("c")));
        assertTrue(clone.containsKey(2));
        // inner set mutability – should be a copy
        clone.get(1).add("z");
        assertFalse(src.get(1).contains("z"));
    }

    @Test
    public void testCloneMapOfSetsImmutable() {
        Map<Integer, Set<String>> src = new HashMap<>();
        src.put(1, new HashSet<>(Arrays.asList("a")));

        Map<Integer, Set<String>> clone = MapUtilities.cloneMapOfSets(src, true);
        // map unmodifiable
        try {
            clone.put(2, new HashSet<>());
            fail("Expected UnsupportedOperationException on map modification");
        } catch (UnsupportedOperationException ignored) {}

        // inner set unmodifiable
        try {
            clone.get(1).add("b");
            fail("Expected UnsupportedOperationException on set modification");
        } catch (UnsupportedOperationException ignored) {}

        // original can still be mutated without affecting clone
        src.get(1).add("b");
        assertFalse(clone.get(1).contains("b"));
    }

    @Test
    public void testCloneMapOfSetsEmpty() {
        Map<String, Set<Integer>> src = Collections.emptyMap();
        Map<String, Set<Integer>> clone = MapUtilities.cloneMapOfSets(src, false);
        assertTrue(clone.isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /* 6. cloneMapOfMaps(Map<T, Map<U, V>>, boolean)                         */
    /* --------------------------------------------------------------------- */
    @Test
    public void testCloneMapOfMapsMutable() {
        Map<String, Map<Integer, String>> src = new HashMap<>();
        Map<Integer, String> inner = new HashMap<>();
        inner.put(1, "one");
        src.put("first", inner);

        Map<String, Map<Integer, String>> clone = MapUtilities.cloneMapOfMaps(src, false);
        assertEquals(src, clone);

        // modify clone's inner map – should not affect src
        clone.get("first").put(2, "two");
        assertFalse(src.get("first").containsKey(2));
    }

    @Test
    public void testCloneMapOfMapsImmutable() {
        Map<String, Map<Integer, String>> src = new HashMap<>();
        Map<Integer, String> inner = new HashMap<>();
        inner.put(10, "ten");
        src.put("key", inner);

        Map<String, Map<Integer, String>> clone = MapUtilities.cloneMapOfMaps(src, true);
        // map unmodifiable
        try {
            clone.put("new", new HashMap<>());
            fail("Expected UnsupportedOperationException on outer map modification");
        } catch (UnsupportedOperationException ignored) {}

        // inner map unmodifiable
        try {
            clone.get("key").put(20, "twenty");
            fail("Expected UnsupportedOperationException on inner map modification");
        } catch (UnsupportedOperationException ignored) {}

        // original can still be changed
        src.get("key").put(20, "twenty");
        assertFalse(clone.get("key").containsKey(20));
    }

    @Test
    public void testCloneMapOfMapsEmpty() {
        Map<String, Map<Integer, String>> src = Collections.emptyMap();
        Map<String, Map<Integer, String>> clone = MapUtilities.cloneMapOfMaps(src, false);
        assertTrue(clone.isEmpty());
    }

    /* --------------------------------------------------------------------- */
    /* 7‑13. mapOf() overloads                                                */
    /* --------------------------------------------------------------------- */
    @Test
    public void testMapOfZeroArgs() {
        Map<String, Integer> map = MapUtilities.mapOf();
        assertTrue(map.isEmpty());
        try {
            map.put("x", 1);
            fail("Expected map to be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testMapOfOnePair() {
        Map<String, Integer> map = MapUtilities.mapOf("a", 1);
        assertEquals(1, map.size());
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertInsertionOrder(map, "a");
        assertUnmodifiable(map);
    }

    @Test
    public void testMapOfTwoPairs() {
        Map<String, Integer> map = MapUtilities.mapOf("a", 1, "b", 2);
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("b"));
        assertInsertionOrder(map, "a", "b");
        assertUnmodifiable(map);
    }

    @Test
    public void testMapOfThreePairs() {
        Map<String, Integer> map = MapUtilities.mapOf("a", 1, "b", 2, "c", 3);
        assertEquals(3, map.size());
        assertInsertionOrder(map, "a", "b", "c");
        assertUnmodifiable(map);
    }

    @Test
    public void testMapOfFourPairs() {
        Map<String, Integer> map = MapUtilities.mapOf("a", 1, "b", 2, "c", 3, "d", 4);
        assertEquals(4, map.size());
        assertInsertionOrder(map, "a", "b", "c", "d");
        assertUnmodifiable(map);
    }

    @Test
    public void testMapOfFivePairs() {
        Map<String, Integer> map = MapUtilities.mapOf("a", 1, "b", 2, "c", 3, "d", 4, "e", 5);
        assertEquals(5, map.size());
        assertInsertionOrder(map, "a", "b", "c", "d", "e");
        assertUnmodifiable(map);
    }

    @Test
    public void testMapOfSixPairs() {
        Map<String, Integer> map = MapUtilities.mapOf(
                "a", 1, "b", 2, "c", 3, "d", 4, "e", 5, "f", 6);
        assertEquals(6, map.size());
        assertInsertionOrder(map, "a", "b", "c", "d", "e", "f");
        assertUnmodifiable(map);
    }

    @Test
    public void testMapOfDuplicateKeyKeepsLastValue() {
        Map<String, Integer> map = MapUtilities.mapOf("dup", 1, "dup", 2);
        // The second put overwrites the first
        assertEquals(1, map.size());
        assertEquals(Integer.valueOf(2), map.get("dup"));
    }

    /* --------------------------------------------------------------------- */
    /* Helper methods                                                         */
    /* --------------------------------------------------------------------- */
    private static <K, V> void assertUnmodifiable(Map<K, V> map) {
        try {
            map.put(null, null);
            fail("Expected UnsupportedOperationException for map modification");
        } catch (UnsupportedOperationException ignored) {}
    }

    private static <K, V> void assertInsertionOrder(Map<K, V> map, K... expectedOrder) {
        List<K> actual = new ArrayList<>(map.keySet());
        assertEquals("Insertion order differs", Arrays.asList(expectedOrder), actual);
    }
}
