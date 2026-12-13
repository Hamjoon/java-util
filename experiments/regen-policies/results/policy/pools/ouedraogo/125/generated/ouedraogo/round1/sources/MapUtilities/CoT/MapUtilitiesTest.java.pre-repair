package com.cedarsoftware.util;

import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class MapUtilitiesTest {

    /* -------------------------------------------------
     *  List of public methods extracted from MapUtilities
     * -------------------------------------------------
     *
     * 1. public static <T> T get(Map<?, T> map, Object key, T def)
     * 2. public static <T extends Throwable> Object getOrThrow(Map<?, ?> map, Object key, T throwable) throws T
     * 3. public static boolean isEmpty(Map map)
     * 4. public static <T> Map<Class<?>, Set<T>> dupe(Map<Class<?>, Set<T>> other, boolean unmodifiable)
     * 5. public static <T, V> Map<T, Set<V>> cloneMapOfSets(final Map<T, Set<V>> original, final boolean immutable)
     * 6. public static <T, U, V> Map<T, Map<U, V>> cloneMapOfMaps(final Map<T, Map<U, V>> original, final boolean immutable)
     * 7. public static <K, V> String mapToString(Map<K, V> map)
     * 8. public static <K, V> Map<K, V> mapOf(Object... keyValues)
     * 9. public static <K, V> Map<K, V> mapOfEntries(Map.Entry<K, V>... entries)
     *
     */

    /* -------------------------------------------------
     *  Basic test cases for each method
     * ------------------------------------------------- */

    @Test
    public void testGetBasic() {
        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        assertEquals(Integer.valueOf(1), MapUtilities.get(map, "a", 99));
        assertEquals(Integer.valueOf(99), MapUtilities.get(map, "b", 99));
    }

    @Test
    public void testGetWithNullMap() {
        try {
            MapUtilities.get(null, "any", "def");
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testGetOrThrowBasic() throws Exception {
        Map<String, String> map = new HashMap<>();
        map.put("k", "v");
        assertEquals("v", MapUtilities.getOrThrow(map, "k", new IllegalArgumentException()));
        assertNull(MapUtilities.getOrThrow(map, "missing", new NullPointerException()));
    }

    @Test
    public void testGetOrThrowEdgeCases() {
        Map<String, String> map = new HashMap<>();
        map.put("present", null);
        // key present, value null -> should return null, not throw
        try {
            Object result = MapUtilities.getOrThrow(map, "present", new IllegalStateException("missing"));
            assertNull(result);
        } catch (Throwable t) {
            fail("Did not expect exception when key is present");
        }

        // null map -> NPE
        try {
            MapUtilities.getOrThrow(null, "any", new IllegalArgumentException());
            fail("Expected NullPointerException for null map");
        } catch (NullPointerException e) {
            // expected
        }

        // null throwable -> NPE
        try {
            MapUtilities.getOrThrow(map, "any", null);
            fail("Expected NullPointerException for null throwable");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testIsEmpty() {
        assertTrue(MapUtilities.isEmpty(null));
        assertTrue(MapUtilities.isEmpty(new HashMap<>()));
        Map<String, Integer> map = new HashMap<>();
        map.put("x", 10);
        assertFalse(MapUtilities.isEmpty(map));
    }

    @Test
    public void testDupeMutable() {
        Map<Class<?>, Set<String>> original = new HashMap<>();
        Set<String> set = new HashSet<>(Arrays.asList("a", "b"));
        original.put(String.class, set);

        Map<Class<?>, Set<String>> copy = MapUtilities.dupe(original, false);
        assertNotSame(original, copy);
        assertEquals(original, copy);
        // modifying original set should not affect copy (deep copy of set)
        set.add("c");
        assertFalse(copy.get(String.class).contains("c"));
    }

    @Test
    public void testDupeUnmodifiable() {
        Map<Class<?>, Set<String>> original = new HashMap<>();
        original.put(Integer.class, new HashSet<>(Arrays.asList("x")));

        Map<Class<?>, Set<String>> copy = MapUtilities.dupe(original, true);
        assertTrue(isUnmodifiableMap(copy));
        // each value set should also be unmodifiable
        try {
            copy.put(Long.class, new HashSet<>());
            fail("Expected UnsupportedOperationException for map put");
        } catch (UnsupportedOperationException ignored) {}

        try {
            copy.get(Integer.class).add("y");
            fail("Expected UnsupportedOperationException for set add");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testCloneMapOfSetsMutable() {
        Map<String, Set<Integer>> original = new HashMap<>();
        original.put("one", new HashSet<>(Arrays.asList(1, 2)));
        Map<String, Set<Integer>> clone = MapUtilities.cloneMapOfSets(original, false);
        assertNotSame(original, clone);
        assertEquals(original, clone);

        // modify original set – should not affect clone
        original.get("one").add(3);
        assertFalse(clone.get("one").contains(3));
    }

    @Test
    public void testCloneMapOfSetsImmutable() {
        Map<String, Set<Integer>> original = new HashMap<>();
        original.put("two", new HashSet<>(Arrays.asList(4, 5)));
        Map<String, Set<Integer>> clone = MapUtilities.cloneMapOfSets(original, true);
        assertTrue(isUnmodifiableMap(clone));
        // each inner set must be unmodifiable
        try {
            clone.get("two").add(6);
            fail("Expected UnsupportedOperationException for inner set");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testCloneMapOfMapsMutable() {
        Map<String, Map<Integer, String>> original = new HashMap<>();
        Map<Integer, String> inner = new HashMap<>();
        inner.put(1, "a");
        original.put("map", inner);

        Map<String, Map<Integer, String>> clone = MapUtilities.cloneMapOfMaps(original, false);
        assertNotSame(original, clone);
        assertEquals(original, clone);

        // modify original inner map – should not affect clone
        inner.put(2, "b");
        assertFalse(clone.get("map").containsKey(2));
    }

    @Test
    public void testCloneMapOfMapsImmutable() {
        Map<String, Map<Integer, String>> original = new HashMap<>();
        original.put("k", Collections.singletonMap(10, "val"));
        Map<String, Map<Integer, String>> clone = MapUtilities.cloneMapOfMaps(original, true);
        assertTrue(isUnmodifiableMap(clone));
        try {
            clone.put("new", new HashMap<>());
            fail("Expected UnsupportedOperationException for map put");
        } catch (UnsupportedOperationException ignored) {}

        try {
            clone.get("k").put(20, "x");
            fail("Expected UnsupportedOperationException for inner map put");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testMapToStringEmpty() {
        Map<String, Integer> map = new HashMap<>();
        assertEquals("{}", MapUtilities.mapToString(map));
    }

    @Test
    public void testMapToStringNormal() {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("a", 1);
        map.put("b", 2);
        assertEquals("{a=1, b=2}", MapUtilities.mapToString(map));
    }

    @Test
    public void testMapToStringSelfReference() {
        Map<Object, Object> map = new LinkedHashMap<>();
        map.put(map, "value");
        map.put("key", map);
        assertEquals("{(this Map)=value, key=(this Map)}", MapUtilities.mapToString(map));
    }

    @Test
    public void testMapOfEmpty() {
        Map<Object, Object> map = MapUtilities.mapOf();
        assertTrue(map.isEmpty());
        assertTrue(isUnmodifiableMap(map));
    }

    @Test
    public void testMapOfNormal() {
        Map<String, Integer> map = MapUtilities.mapOf("one", 1, "two", 2);
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        // order must be preserved (LinkedHashMap)
        Iterator<String> it = map.keySet().iterator();
        assertEquals("one", it.next());
        assertEquals("two", it.next());

        // map is unmodifiable
        try {
            map.put("three", 3);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testMapOfOddNumberOfArgs() {
        try {
            MapUtilities.mapOf("a", 1, "b");
            fail("Expected IllegalArgumentException for odd number of arguments");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testMapOfTooManyEntries() {
        try {
            // 11 entries => 22 arguments, exceeds MAX_ENTRIES (10)
            Object[] args = new Object[22];
            for (int i = 0; i < 22; i++) args[i] = i;
            MapUtilities.mapOf(args);
            fail("Expected IllegalArgumentException for too many entries");
        } catch (IllegalArgumentException ignored) {}
    }

    @Test
    public void testMapOfEntriesEmpty() {
        Map<String, Integer> map = MapUtilities.mapOfEntries();
        assertTrue(map.isEmpty());
        assertTrue(isUnmodifiableMap(map));
    }

    @Test
    public void testMapOfEntriesNormal() {
        Map.Entry<String, Integer> e1 = new AbstractMap.SimpleEntry<>("x", 10);
        Map.Entry<String, Integer> e2 = new AbstractMap.SimpleEntry<>("y", 20);
        Map<String, Integer> map = MapUtilities.mapOfEntries(e1, e2);
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(10), map.get("x"));
        assertEquals(Integer.valueOf(20), map.get("y"));
        // unmodifiable
        try {
            map.put("z", 30);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testMapOfEntriesNullEntry() {
        try {
            MapUtilities.mapOfEntries(new AbstractMap.SimpleEntry<>("a", 1), null);
            fail("Expected NullPointerException for null entry");
        } catch (NullPointerException ignored) {}
    }

    /* -------------------------------------------------
     *  Helper method to detect unmodifiable maps
     * ------------------------------------------------- */
    private static boolean isUnmodifiableMap(Map<?, ?> map) {
        try {
            map.put(new Object(), new Object());
            return false;
        } catch (UnsupportedOperationException e) {
            return true;
        }
    }
}
