package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.*;

public class MapUtilitiesTest {

    /* ---------- get ---------- */
    @Test
    public void testGetReturnsValueOrDefault() {
        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        assertEquals(Integer.valueOf(1), MapUtilities.get(map, "one", 99));
        assertEquals(Integer.valueOf(99), MapUtilities.get(map, "two", 99));
        map.put("nullVal", null);
        assertEquals(Integer.valueOf(88), MapUtilities.get(map, "nullVal", 88));
    }

    /* ---------- getOrThrow ---------- */
    @Test(expected = NullPointerException.class)
    public void testGetOrThrowNullMap() throws Throwable {
        MapUtilities.getOrThrow(null, "key", new IllegalArgumentException("bad"));
    }

    @Test(expected = NullPointerException.class)
    public void testGetOrThrowNullThrowable() throws Throwable {
        Map<String, String> map = Collections.singletonMap("k", "v");
        MapUtilities.getOrThrow(map, "k", null);
    }

    @Test
    public void testGetOrThrowFoundKey() throws Throwable {
        Map<String, String> map = new HashMap<>();
        map.put("a", "alpha");
        assertEquals("alpha", MapUtilities.getOrThrow(map, "a", new IllegalStateException()));
    }

    @Test(expected = IllegalStateException.class)
    public void testGetOrThrowMissingKey() throws Throwable {
        Map<String, String> map = new HashMap<>();
        map.put("a", "alpha");
        MapUtilities.getOrThrow(map, "b", new IllegalStateException("missing"));
    }

    /* ---------- isEmpty ---------- */
    @Test
    public void testIsEmpty() {
        assertTrue(MapUtilities.isEmpty(null));
        assertTrue(MapUtilities.isEmpty(Collections.emptyMap()));
        assertFalse(MapUtilities.isEmpty(Collections.singletonMap("x", "y")));
    }

    /* ---------- dupe ---------- */
    @Test
    public void testDupeModifiable() {
        Map<Class<?>, Set<String>> src = new LinkedHashMap<>();
        src.put(String.class, new HashSet<>(Arrays.asList("a", "b")));
        Map<Class<?>, Set<String>> dup = MapUtilities.dupe(src, false);
        assertNotSame(src, dup);
        assertEquals(src, dup);
        // modify original set should not affect duplicate
        src.get(String.class).add("c");
        assertFalse(dup.get(String.class).contains("c"));
    }

    @Test
    public void testDupeUnmodifiable() {
        Map<Class<?>, Set<Integer>> src = new LinkedHashMap<>();
        src.put(Integer.class, new HashSet<>(Arrays.asList(1, 2)));
        Map<Class<?>, Set<Integer>> dup = MapUtilities.dupe(src, true);
        assertNotSame(src, dup);
        assertEquals(src, dup);
        // attempt to modify should throw UnsupportedOperationException
        try {
            dup.put(Long.class, Collections.singleton(3));
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }

        try {
            dup.get(Integer.class).add(99);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    /* ---------- cloneMapOfSets ---------- */
    @Test
    public void testCloneMapOfSetsMutable() {
        Map<String, Set<String>> original = new HashMap<>();
        original.put("k1", new HashSet<>(Arrays.asList("v1")));
        Map<String, Set<String>> cloned = MapUtilities.cloneMapOfSets(original, false);
        assertNotSame(original, cloned);
        assertEquals(original, cloned);
        // modifications to cloned set should not affect original
        cloned.get("k1").add("v2");
        assertFalse(original.get("k1").contains("v2"));
    }

    @Test
    public void testCloneMapOfSetsImmutable() {
        Map<String, Set<String>> original = new HashMap<>();
        original.put("k1", new HashSet<>(Arrays.asList("v1")));
        Map<String, Set<String>> cloned = MapUtilities.cloneMapOfSets(original, true);
        assertNotSame(original, cloned);
        assertEquals(original, cloned);
        // map should be unmodifiable
        try {
            cloned.put("k2", new HashSet<>());
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }

        // sets should be unmodifiable
        try {
            cloned.get("k1").add("v2");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    /* ---------- cloneMapOfMaps ---------- */
    @Test
    public void testCloneMapOfMapsMutable() {
        Map<String, Map<Integer, String>> original = new HashMap<>();
        Map<Integer, String> inner = new HashMap<>();
        inner.put(1, "one");
        original.put("first", inner);

        Map<String, Map<Integer, String>> cloned = MapUtilities.cloneMapOfMaps(original, false);
        assertNotSame(original, cloned);
        assertEquals(original, cloned);
        // modify inner map of clone should not affect original
        cloned.get("first").put(2, "two");
        assertFalse(original.get("first").containsKey(2));
    }

    @Test
    public void testCloneMapOfMapsImmutable() {
        Map<String, Map<Integer, String>> original = new HashMap<>();
        Map<Integer, String> inner = new HashMap<>();
        inner.put(1, "one");
        original.put("first", inner);

        Map<String, Map<Integer, String>> cloned = MapUtilities.cloneMapOfMaps(original, true);
        assertNotSame(original, cloned);
        assertEquals(original, cloned);
        // map unmodifiable
        try {
            cloned.put("second", new HashMap<>());
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }

        // inner map unmodifiable
        try {
            cloned.get("first").put(2, "two");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    /* ---------- mapToString ---------- */
    @Test
    public void testMapToStringEmpty() {
        Map<String, Integer> empty = new HashMap<>();
        assertEquals("{}", MapUtilities.mapToString(empty));
    }

    @Test
    public void testMapToStringSimple() {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("a", 1);
        map.put("b", 2);
        assertEquals("{a=1, b=2}", MapUtilities.mapToString(map));
    }

    @Test
    public void testMapToStringSelfReference() {
        Map<Object, Object> map = new LinkedHashMap<>();
        map.put("self", map);
        assertEquals("{self=(this Map)}", MapUtilities.mapToString(map));
    }

    /* ---------- mapOf ---------- */
    @Test
    public void testMapOfEmpty() {
        Map<?, ?> empty = MapUtilities.mapOf();
        assertTrue(empty.isEmpty());
        assertTrue(empty instanceof Collections.unmodifiableMap(Collections.emptyMap()).getClass()
                || empty.getClass().getName().contains("Unmodifiable"));
    }

    @Test
    public void testMapOfValidPairs() {
        Map<String, Integer> map = MapUtilities.mapOf("one", 1, "two", 2);
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        // map should be unmodifiable
        try {
            map.put("three", 3);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMapOfOddNumberOfArguments() {
        MapUtilities.mapOf("one", 1, "two");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMapOfTooManyEntries() {
        // 11 entries = 22 arguments > MAX_ENTRIES (10)
        Object[] args = new Object[22];
        for (int i = 0; i < 22; i++) {
            args[i] = i;
        }
        MapUtilities.mapOf(args);
    }

    /* ---------- mapOfEntries ---------- */
    @Test
    public void testMapOfEntriesEmpty() {
        Map<?, ?> map = MapUtilities.mapOfEntries();
        assertTrue(map.isEmpty());
    }

    @Test
    public void testMapOfEntriesValid() {
        Map.Entry<String, Integer> e1 = new AbstractMap.SimpleEntry<>("a", 1);
        Map.Entry<String, Integer> e2 = new AbstractMap.SimpleEntry<>("b", 2);
        Map<String, Integer> map = MapUtilities.mapOfEntries(e1, e2);
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("b"));
        // unmodifiable check
        try {
            map.clear();
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test(expected = NullPointerException.class)
    public void testMapOfEntriesNullArray() {
        MapUtilities.mapOfEntries((Map.Entry<?, ?>[]) null);
    }

    @Test(expected = NullPointerException.class)
    public void testMapOfEntriesNullEntry() {
        Map.Entry<String, Integer> e = null;
        MapUtilities.mapOfEntries(e);
    }

    /* ---------- getMapStructureString ---------- */
    @Test
    public void testGetMapStructureStringNull() {
        assertEquals("null", MapUtilities.getMapStructureString(null));
    }

    @Test
    public void testGetMapStructureStringSimpleMap() {
        Map<String, Integer> map = new HashMap<>();
        String s = MapUtilities.getMapStructureString(map);
        // should contain the concrete class name (HashMap)
        assertThat(s, containsString("HashMap"));
    }

    @Test
    public void testGetMapStructureStringNavigableMap() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        String s = MapUtilities.getMapStructureString(map);
        // TreeMap implements NavigableMap, should be indicated
        assertThat(s, containsString("TreeMap"));
        assertThat(s, not(containsString("CYCLE")));
    }

    /* ---------- detectMapOrdering ---------- */
    @Test
    public void testDetectMapOrderingNull() {
        // For a null map the utility returns CompactMap.UNORDERED
        assertEquals(CompactMap.UNORDERED, MapUtilities.detectMapOrdering(null));
    }

    @Test
    public void testDetectMapOrderingLinkedHashMap() {
        Map<String, String> map = new LinkedHashMap<>();
        assertEquals(CompactMap.INSERTION, MapUtilities.detectMapOrdering(map));
    }

    @Test
    public void testDetectMapOrderingEnumMap() {
        EnumMap<Day, String> map = new EnumMap<>(Day.class);
        assertEquals(CompactMap.INSERTION, MapUtilities.detectMapOrdering(map));
    }

    @Test
    public void testDetectMapOrderingTreeMap() {
        SortedMap<Integer, String> map = new TreeMap<>();
        assertEquals(CompactMap.SORTED, MapUtilities.detectMapOrdering(map));
    }

    // Dummy enum for EnumMap test
    private enum Day { MON, TUE, WED }
}
