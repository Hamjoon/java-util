package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;

import java.util.AbstractMap;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;

import static org.junit.Assert.*;

public class MapUtilitiesTest {

    /* ---------- get(...) ---------- */

    @Test
    public void testGetReturnsValueOrDefault() {
        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        assertEquals(Integer.valueOf(1), MapUtilities.get(map, "a", 99));
        // key not present → default
        assertEquals(Integer.valueOf(99), MapUtilities.get(map, "b", 99));
        // value present but null → default
        map.put("c", null);
        assertEquals(Integer.valueOf(99), MapUtilities.get(map, "c", 99));
    }

    /* ---------- getOrThrow(...) ---------- */

    @Test
    public void testGetOrThrowReturnsValueIncludingNull() throws Exception {
        Map<String, String> map = new HashMap<>();
        map.put("present", "value");
        map.put("nullVal", null);
        assertEquals("value", MapUtilities.getOrThrow(map, "present", new IllegalArgumentException()));
        assertNull(MapUtilities.getOrThrow(map, "nullVal", new IllegalArgumentException()));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetOrThrowThrowsIfKeyMissing() throws Exception {
        Map<String, String> map = Collections.singletonMap("x", "y");
        MapUtilities.getOrThrow(map, "missing", new IllegalArgumentException("missing key"));
    }

    @Test(expected = NullPointerException.class)
    public void testGetOrThrowNullMapThrowsNPE() throws Exception {
        MapUtilities.getOrThrow(null, "any", new IllegalArgumentException());
    }

    @Test(expected = NullPointerException.class)
    public void testGetOrThrowNullThrowableThrowsNPE() throws Exception {
        Map<String, String> map = Collections.singletonMap("k", "v");
        MapUtilities.getOrThrow(map, "k", null);
    }

    /* ---------- isEmpty(...) ---------- */

    @Test
    public void testIsEmptyHandlesNullAndEmpty() {
        assertTrue(MapUtilities.isEmpty(null));
        assertTrue(MapUtilities.isEmpty(Collections.emptyMap()));
    }

    @Test
    public void testIsEmptyDetectsNonEmpty() {
        Map<String, String> map = Collections.singletonMap("k", "v");
        assertFalse(MapUtilities.isEmpty(map));
    }

    /* ---------- dupe(...) ---------- */

    @Test
    public void testDupeCreatesMutableCopy() {
        Map<Class<?>, Set<String>> original = new LinkedHashMap<>();
        original.put(String.class, new HashSet<>(Collections.singleton("one")));
        Map<Class<?>, Set<String>> copy = MapUtilities.dupe(original, false);
        assertNotSame(original, copy);
        assertEquals(original, copy);
        // mutable – should be able to add
        copy.get(String.class).add("two");
        assertTrue(copy.get(String.class).contains("two"));
    }

    @Test
    public void testDupeCreatesUnmodifiableCopy() {
        Map<Class<?>, Set<String>> original = new LinkedHashMap<>();
        original.put(Integer.class, new HashSet<>(Collections.singleton("num")));
        Map<Class<?>, Set<String>> copy = MapUtilities.dupe(original, true);
        assertNotSame(original, copy);
        assertEquals(original, copy);
        // unmodifiable map
        try {
            copy.put(Double.class, new HashSet<>());
            fail("Expected UnsupportedOperationException for map put");
        } catch (UnsupportedOperationException ignored) {}

        // unmodifiable set inside map
        try {
            copy.get(Integer.class).add("another");
            fail("Expected UnsupportedOperationException for set add");
        } catch (UnsupportedOperationException ignored) {}
    }

    /* ---------- cloneMapOfSets(...) ---------- */

    @Test
    public void testCloneMapOfSetsMutable() {
        Map<String, Set<Integer>> original = new HashMap<>();
        original.put("a", new HashSet<>(Collections.singleton(1)));
        Map<String, Set<Integer>> clone = MapUtilities.cloneMapOfSets(original, false);
        assertNotSame(original, clone);
        assertEquals(original, clone);
        // verify deep clone of set
        clone.get("a").add(2);
        assertFalse(original.get("a").contains(2));
    }

    @Test
    public void testCloneMapOfSetsImmutable() {
        Map<String, Set<Integer>> original = new HashMap<>();
        original.put("b", new HashSet<>(Collections.singleton(10)));
        Map<String, Set<Integer>> clone = MapUtilities.cloneMapOfSets(original, true);
        // map should be unmodifiable
        try {
            clone.put("c", new HashSet<>());
            fail("Expected UnsupportedOperationException for map put");
        } catch (UnsupportedOperationException ignored) {}

        // set should be unmodifiable
        try {
            clone.get("b").add(20);
            fail("Expected UnsupportedOperationException for set add");
        } catch (UnsupportedOperationException ignored) {}
    }

    /* ---------- cloneMapOfMaps(...) ---------- */

    @Test
    public void testCloneMapOfMapsMutable() {
        Map<String, Map<Integer, String>> original = new HashMap<>();
        Map<Integer, String> inner = new HashMap<>();
        inner.put(1, "one");
        original.put("inner", inner);

        Map<String, Map<Integer, String>> clone = MapUtilities.cloneMapOfMaps(original, false);
        assertNotSame(original, clone);
        assertEquals(original, clone);
        // deep clone check
        clone.get("inner").put(2, "two");
        assertFalse(original.get("inner").containsKey(2));
    }

    @Test
    public void testCloneMapOfMapsImmutable() {
        Map<String, Map<Integer, String>> original = new HashMap<>();
        original.put("map", Collections.singletonMap(5, "five"));
        Map<String, Map<Integer, String>> clone = MapUtilities.cloneMapOfMaps(original, true);
        // outer map unmodifiable
        try {
            clone.put("new", Collections.emptyMap());
            fail("Expected UnsupportedOperationException for outer map");
        } catch (UnsupportedOperationException ignored) {}

        // inner map unmodifiable
        try {
            clone.get("map").put(6, "six");
            fail("Expected UnsupportedOperationException for inner map");
        } catch (UnsupportedOperationException ignored) {}
    }

    /* ---------- mapToString(...) ---------- */

    @Test
    public void testMapToStringEmpty() {
        assertEquals("{}", MapUtilities.mapToString(Collections.emptyMap()));
    }

    @Test
    public void testMapToStringSingleEntry() {
        Map<String, Integer> map = Collections.singletonMap("x", 42);
        assertEquals("{x=42}", MapUtilities.mapToString(map));
    }

    @Test
    public void testMapToStringMultipleEntriesAndSelfReference() {
        Map<Object, Object> map = new LinkedHashMap<>();
        map.put("a", 1);
        map.put("self", map); // self‑reference
        map.put("b", null);
        String result = MapUtilities.mapToString(map);
        // Expected order: a=1, self=(this Map), b=null
        assertEquals("{a=1, self=(this Map), b=null}", result);
    }

    /* ---------- mapOf(...) ---------- */

    @Test
    public void testMapOfEmptyReturnsUnmodifiableEmptyMap() {
        Map<?, ?> map = MapUtilities.mapOf();
        assertTrue(map.isEmpty());
        try {
            map.put("x", "y");
            fail("Expected UnsupportedOperationException for empty map");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testMapOfSinglePair() {
        Map<String, Integer> map = MapUtilities.mapOf("one", 1);
        assertEquals(1, map.size());
        assertEquals(Integer.valueOf(1), map.get("one"));
        // unmodifiable
        try {
            map.put("two", 2);
            fail("Expected UnsupportedOperationException for single pair map");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testMapOfMultiplePairs() {
        Map<String, String> map = MapUtilities.mapOf("k1", "v1", "k2", "v2", "k3", "v3");
        assertEquals(3, map.size());
        assertEquals("v2", map.get("k2"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMapOfOddNumberThrows() {
        MapUtilities.mapOf("onlyKey");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMapOfTooManyEntriesThrows() {
        // 11 entries → 22 arguments, exceeds MAX_ENTRIES (10)
        Object[] args = new Object[22];
        for (int i = 0; i < 22; i++) {
            args[i] = i;
        }
        MapUtilities.mapOf(args);
    }

    @Test
    public void testMapOfAllowsNullKeyAndValue() {
        Map<String, String> map = MapUtilities.mapOf(null, "nullKey", "nullVal", null);
        assertEquals(2, map.size());
        assertEquals("nullKey", map.get(null));
        assertNull(map.get("nullVal"));
    }

    /* ---------- mapOfEntries(...) ---------- */

    @Test
    public void testMapOfEntriesEmptyReturnsUnmodifiableEmptyMap() {
        Map<?, ?> map = MapUtilities.mapOfEntries();
        assertTrue(map.isEmpty());
        try {
            map.put("k", "v");
            fail("Expected UnsupportedOperationException for empty entries map");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testMapOfEntriesMultiple() {
        Map.Entry<String, Integer> e1 = new AbstractMap.SimpleEntry<>("a", 1);
        Map.Entry<String, Integer> e2 = new AbstractMap.SimpleEntry<>("b", 2);
        Map<String, Integer> map = MapUtilities.mapOfEntries(e1, e2);
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(2), map.get("b"));
        // unmodifiable
        try {
            map.remove("a");
            fail("Expected UnsupportedOperationException for entries map");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test(expected = NullPointerException.class)
    public void testMapOfEntriesNullEntryThrows() {
        MapUtilities.mapOfEntries((Map.Entry<String, String>) null);
    }

    @Test
    public void testMapOfEntriesAllowsNullKeyAndValue() {
        Map.Entry<String, String> e1 = new AbstractMap.SimpleEntry<>(null, "nullKey");
        Map.Entry<String, String> e2 = new AbstractMap.SimpleEntry<>("nullVal", null);
        Map<String, String> map = MapUtilities.mapOfEntries(e1, e2);
        assertEquals(2, map.size());
        assertEquals("nullKey", map.get(null));
        assertNull(map.get("nullVal"));
    }

    /* ---------- detectMapOrdering and getMapStructureString ----------
       These methods rely on internal classes (CompactMap, CaseInsensitiveMap, TrackingMap)
       that are not part of the public test contract.  Therefore they are exercised
       indirectly via standard JDK maps to ensure the fallback logic works.
    */

    @Test
    public void testDetectMapOrderingOnStandardMaps() {
        // null → UNORDERED
        assertEquals(CompactMap.UNORDERED, MapUtilities.detectMapOrdering(null));

        // SortedMap → SORTED
        SortedMap<Integer, String> tree = new TreeMap<>();
        assertEquals(CompactMap.SORTED, MapUtilities.detectMapOrdering(tree));

        // LinkedHashMap → INSERTION
        Map<Integer, String> linked = new LinkedHashMap<>();
        assertEquals(CompactMap.INSERTION, MapUtilities.detectMapOrdering(linked));

        // EnumMap → INSERTION
        Map<Thread.State, String> enumMap = new EnumMap<>(Thread.State.class);
        assertEquals(CompactMap.INSERTION, MapUtilities.detectMapOrdering(enumMap));

        // Plain HashMap → UNORDERED
        Map<String, String> hash = new HashMap<>();
        assertEquals(CompactMap.UNORDERED, MapUtilities.detectMapOrdering(hash));
    }

    @Test
    public void testGetMapStructureStringOnStandardMaps() {
        assertEquals("null", MapUtilities.getMapStructureString(null));

        Map<String, String> hash = new HashMap<>();
        assertTrue(MapUtilities.getMapStructureString(hash).contains("HashMap"));

        Map<String, String> linked = new LinkedHashMap<>();
        assertTrue(MapUtilities.getMapStructureString(linked).contains("LinkedHashMap"));
    }
}
