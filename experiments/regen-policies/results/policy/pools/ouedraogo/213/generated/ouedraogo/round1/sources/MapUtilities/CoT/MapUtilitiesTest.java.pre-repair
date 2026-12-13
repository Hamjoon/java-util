package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.AbstractMap.SimpleEntry;

/**
 * Comprehensive JUnit‑4 test suite for {@link MapUtilities}.
 *
 * The tests are organised as follows:
 *
 * 1. List of public methods extracted from {@code MapUtilities}.
 * 2. Basic functionality tests for each public method.
 * 3. Edge‑case / exception tests identified from the source code.
 * 4. All tests merged into a single test class.
 */
public class MapUtilitiesTest {

    /* ---------------------------------------------------------------------- *
     * 1. PUBLIC METHODS (extracted from MapUtilities)
     * ---------------------------------------------------------------------- *
     *
     * public static <T> T get(Map<?, T> map, Object key, T def)
     * public static <T extends Throwable> Object getOrThrow(Map<?, ?> map, Object key, T throwable) throws T
     * public static boolean isEmpty(Map map)
     * public static <T> Map<Class<?>, Set<T>> dupe(Map<Class<?>, Set<T>> other, boolean unmodifiable)
     * public static <T, V> Map<T, Set<V>> cloneMapOfSets(final Map<T, Set<V>> original, final boolean immutable)
     * public static <T, U, V> Map<T, Map<U, V>> cloneMapOfMaps(final Map<T, Map<U, V>> original, final boolean immutable)
     * public static <K, V> String mapToString(Map<K, V> map)
     * public static <K, V> Map<K, V> mapOf(Object... keyValues)
     * public static <K, V> Map<K, V> mapOfEntries(Map.Entry<K, V>... entries)
     * (package‑private) static String getMapStructureString(Map<?, ?> map)
     * (package‑private) static String detectMapOrdering(Map<?, ?> map)
     *
     * ---------------------------------------------------------------------- *
     * 2. BASIC FUNCTIONALITY TESTS
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetReturnsValueWhenPresent() {
        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        Integer result = MapUtilities.get(map, "one", -1);
        assertEquals(Integer.valueOf(1), result);
    }

    @Test
    public void testGetReturnsDefaultWhenMissing() {
        Map<String, Integer> map = new HashMap<>();
        Integer result = MapUtilities.get(map, "missing", 42);
        assertEquals(Integer.valueOf(42), result);
    }

    @Test
    public void testGetReturnsDefaultWhenValueIsNull() {
        Map<String, String> map = new HashMap<>();
        map.put("key", null);
        String result = MapUtilities.get(map, "key", "default");
        assertEquals("default", result);
    }

    @Test
    public void testGetOrThrowReturnsValueWhenKeyExists() throws Exception {
        Map<String, String> map = new HashMap<>();
        map.put("k", "v");
        Object result = MapUtilities.getOrThrow(map, "k", new IllegalArgumentException("missing"));
        assertEquals("v", result);
    }

    @Test
    public void testGetOrThrowReturnsNullWhenKeyExistsAndValueIsNull() throws Exception {
        Map<String, String> map = new HashMap<>();
        map.put("k", null);
        Object result = MapUtilities.getOrThrow(map, "k", new IllegalArgumentException("missing"));
        assertNull(result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetOrThrowThrowsProvidedExceptionWhenKeyMissing() throws Throwable {
        Map<String, String> map = new HashMap<>();
        MapUtilities.getOrThrow(map, "absent", new IllegalArgumentException("not found"));
    }

    @Test(expected = NullPointerException.class)
    public void testGetOrThrowNullMap() throws Throwable {
        MapUtilities.getOrThrow(null, "any", new IllegalArgumentException("map null"));
    }

    @Test(expected = NullPointerException.class)
    public void testGetOrThrowNullThrowable() throws Throwable {
        Map<String, String> map = new HashMap<>();
        MapUtilities.getOrThrow(map, "any", null);
    }

    @Test
    public void testIsEmptyWithNullMap() {
        assertTrue(MapUtilities.isEmpty(null));
    }

    @Test
    public void testIsEmptyWithEmptyMap() {
        assertTrue(MapUtilities.isEmpty(new HashMap<>()));
    }

    @Test
    public void testIsEmptyWithNonEmptyMap() {
        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        assertFalse(MapUtilities.isEmpty(map));
    }

    @Test
    public void testDupeCreatesIndependentCopy_UnmodifiableFalse() {
        Set<String> set = new HashSet<>(Arrays.asList("a", "b"));
        Map<Class<?>, Set<String>> original = new HashMap<>();
        original.put(String.class, set);

        Map<Class<?>, Set<String>> copy = MapUtilities.dupe(original, false);
        assertNotSame(original, copy);
        assertNotSame(set, copy.get(String.class));

        // modify original set – copy must stay unchanged
        set.add("c");
        assertFalse(copy.get(String.class).contains("c"));
    }

    @Test
    public void testDupeCreatesUnmodifiableMap_UnmodifiableTrue() {
        Set<Integer> set = new HashSet<>(Arrays.asList(1, 2));
        Map<Class<?>, Set<Integer>> original = new HashMap<>();
        original.put(Integer.class, set);

        Map<Class<?>, Set<Integer>> copy = MapUtilities.dupe(original, true);
        // The map itself should be unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> copy.put(Double.class, new HashSet<>()));
        // The inner set should also be unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> copy.get(Integer.class).add(3));
    }

    @Test
    public void testCloneMapOfSetsImmutableTrue() {
        Set<String> inner = new HashSet<>(Arrays.asList("x"));
        Map<String, Set<String>> original = new HashMap<>();
        original.put("key", inner);

        Map<String, Set<String>> clone = MapUtilities.cloneMapOfSets(original, true);
        assertThrows(UnsupportedOperationException.class, () -> clone.put("newKey", new HashSet<>()));
        assertThrows(UnsupportedOperationException.class, () -> clone.get("key").add("y"));
    }

    @Test
    public void testCloneMapOfSetsImmutableFalse() {
        Set<String> inner = new HashSet<>(Arrays.asList("x"));
        Map<String, Set<String>> original = new HashMap<>();
        original.put("key", inner);

        Map<String, Set<String>> clone = MapUtilities.cloneMapOfSets(original, false);
        // mutation of clone should not affect original
        clone.get("key").add("y");
        assertFalse(original.get("key").contains("y"));
    }

    @Test
    public void testCloneMapOfMapsImmutableTrue() {
        Map<String, Integer> inner = new HashMap<>();
        inner.put("a", 1);
        Map<String, Map<String, Integer>> original = new HashMap<>();
        original.put("outer", inner);

        Map<String, Map<String, Integer>> clone = MapUtilities.cloneMapOfMaps(original, true);
        assertThrows(UnsupportedOperationException.class, () -> clone.put("new", new HashMap<>()));
        assertThrows(UnsupportedOperationException.class, () -> clone.get("outer").put("b", 2));
    }

    @Test
    public void testCloneMapOfMapsImmutableFalse() {
        Map<String, Integer> inner = new HashMap<>();
        inner.put("a", 1);
        Map<String, Map<String, Integer>> original = new HashMap<>();
        original.put("outer", inner);

        Map<String, Map<String, Integer>> clone = MapUtilities.cloneMapOfMaps(original, false);
        clone.get("outer").put("b", 2);
        assertFalse(original.get("outer").containsKey("b"));
    }

    @Test
    public void testMapToStringEmptyMap() {
        Map<String, Integer> map = new HashMap<>();
        assertEquals("{}", MapUtilities.mapToString(map));
    }

    @Test
    public void testMapToStringSimpleMap() {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("a", 1);
        map.put("b", 2);
        assertEquals("{a=1, b=2}", MapUtilities.mapToString(map));
    }

    @Test
    public void testMapToStringSelfReference() {
        Map<Object, Object> map = new LinkedHashMap<>();
        map.put("self", map); // map contains itself as a value
        assertEquals("{self=(this Map)}", MapUtilities.mapToString(map));
    }

    @Test
    public void testMapOfWithNoArgumentsReturnsEmptyUnmodifiableMap() {
        Map<Object, Object> result = MapUtilities.mapOf();
        assertTrue(result.isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> result.put("x", "y"));
    }

    @Test
    public void testMapOfWithNullArrayReturnsEmptyUnmodifiableMap() {
        Map<Object, Object> result = MapUtilities.mapOf((Object[]) null);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testMapOfCreatesMapWithGivenPairs() {
        Map<String, Integer> map = MapUtilities.mapOf("one", 1, "two", 2);
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertThrows(UnsupportedOperationException.class, () -> map.put("three", 3));
    }

    @Test
    public void testMapOfAllowsNullKeyAndValue() {
        Map<String, String> map = MapUtilities.mapOf(null, "value", "key", null);
        assertEquals(2, map.size());
        assertEquals("value", map.get(null));
        assertNull(map.get("key"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMapOfOddNumberOfArgumentsThrows() {
        MapUtilities.mapOf("onlyKey");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMapOfExceedsMaximumEntriesThrows() {
        // 11 entries = 22 arguments > MAX_ENTRIES (10)
        Object[] many = new Object[22];
        for (int i = 0; i < 22; i++) {
            many[i] = i;
        }
        MapUtilities.mapOf(many);
    }

    @Test
    public void testMapOfEntriesEmptyArrayReturnsEmptyUnmodifiableMap() {
        Map<String, Integer> map = MapUtilities.mapOfEntries();
        assertTrue(map.isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> map.put("x", 1));
    }

    @Test(expected = NullPointerException.class)
    public void testMapOfEntriesNullArrayThrows() {
        MapUtilities.mapOfEntries((Map.Entry<String, Integer>[]) null);
    }

    @Test(expected = NullPointerException.class)
    public void testMapOfEntriesNullEntryThrows() {
        Map.Entry<String, Integer> nullEntry = null;
        MapUtilities.mapOfEntries(nullEntry);
    }

    @Test
    public void testMapOfEntriesCreatesMapFromEntries() {
        Map.Entry<String, Integer> e1 = new SimpleEntry<>("a", 1);
        Map.Entry<String, Integer> e2 = new SimpleEntry<>("b", 2);
        Map<String, Integer> map = MapUtilities.mapOfEntries(e1, e2);
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("b"));
        assertThrows(UnsupportedOperationException.class, () -> map.put("c", 3));
    }

    /* ---------------------------------------------------------------------- *
     * 3. EDGE‑CASE & EXCEPTION TESTS (identified from source)
     * ---------------------------------------------------------------------- */

    @Test
    public void testDetectMapOrderingWithNullReturnsUnordered() {
        // CompactMap.UNORDERED is a constant; we reference it via the class.
        String ordering = MapUtilities.detectMapOrdering(null);
        assertEquals(CompactMap.UNORDERED, ordering);
    }

    @Test
    public void testDetectMapOrderingWithSortedMapReturnsSorted() {
        SortedMap<Integer, String> treeMap = new TreeMap<>();
        treeMap.put(2, "b");
        treeMap.put(1, "a");
        String ordering = MapUtilities.detectMapOrdering(treeMap);
        assertEquals(CompactMap.SORTED, ordering);
    }

    @Test
    public void testDetectMapOrderingWithLinkedHashMapReturnsInsertion() {
        Map<String, Integer> linked = new LinkedHashMap<>();
        linked.put("x", 1);
        String ordering = MapUtilities.detectMapOrdering(linked);
        assertEquals(CompactMap.INSERTION, ordering);
    }

    @Test
    public void testDetectMapOrderingWithEnumMapReturnsInsertion() {
        enum Color { RED, GREEN, BLUE }
        EnumMap<Color, String> enumMap = new EnumMap<>(Color.class);
        enumMap.put(Color.RED, "R");
        String ordering = MapUtilities.detectMapOrdering(enumMap);
        assertEquals(CompactMap.INSERTION, ordering);
    }

    @Test
    public void testDetectMapOrderingWithPlainHashMapReturnsUnordered() {
        Map<String, String> hashMap = new HashMap<>();
        hashMap.put("k", "v");
        String ordering = MapUtilities.detectMapOrdering(hashMap);
        assertEquals(CompactMap.UNORDERED, ordering);
    }

    @Test
    public void testGetMapStructureStringHandlesNull() {
        String structure = MapUtilities.getMapStructureString(null);
        assertEquals("null", structure);
    }

    @Test
    public void testGetMapStructureStringSimpleMap() {
        Map<String, Integer> map = new HashMap<>();
        String structure = MapUtilities.getMapStructureString(map);
        // Expected: class name (e.g., "HashMap")
        assertThat(structure, containsString("HashMap"));
    }

    /* ---------------------------------------------------------------------- *
     * 4. MERGED TEST CLASS END
     * ---------------------------------------------------------------------- */
}
