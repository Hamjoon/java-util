package com.cedarsoftware.util;

import org.junit.Test;

import java.util.AbstractMap;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import static org.junit.Assert.*;

public class MapUtilitiesTest {

    /* --------------------------------------------------------------------- */
    /*  get(..)                                                              */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetReturnsExistingValue() {
        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        Integer result = MapUtilities.get(map, "one", -1);
        assertEquals(Integer.valueOf(1), result);
    }

    @Test
    public void testGetReturnsDefaultWhenMissing() {
        Map<String, Integer> map = new HashMap<>();
        Integer result = MapUtilities.get(map, "missing", -1);
        assertEquals(Integer.valueOf(-1), result);
    }

    @Test
    public void testGetReturnsDefaultWhenValueIsNull() {
        Map<String, String> map = new HashMap<>();
        map.put("key", null);
        String result = MapUtilities.get(map, "key", "def");
        assertEquals("def", result);
    }

    /* --------------------------------------------------------------------- */
    /*  getOrThrow(..)                                                       */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetOrThrowReturnsValueWhenPresent() throws Exception {
        Map<String, String> map = new HashMap<>();
        map.put("a", "alpha");
        Object value = MapUtilities.getOrThrow(map, "a", new IllegalStateException("missing"));
        assertEquals("alpha", value);
    }

    @Test
    public void testGetOrThrowReturnsNullWhenKeyExistsWithNullValue() throws Exception {
        Map<String, String> map = new HashMap<>();
        map.put("b", null);
        Object value = MapUtilities.getOrThrow(map, "b", new IllegalArgumentException("missing"));
        assertNull(value);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetOrThrowThrowsProvidedExceptionWhenMissing() throws Exception {
        Map<String, Integer> map = new HashMap<>();
        MapUtilities.getOrThrow(map, "absent", new IllegalArgumentException("key not found"));
    }

    @Test(expected = NullPointerException.class)
    public void testGetOrThrowNullMapThrowsNPE() throws Exception {
        MapUtilities.getOrThrow(null, "any", new RuntimeException("oops"));
    }

    @Test(expected = NullPointerException.class)
    public void testGetOrThrowNullThrowableThrowsNPE() throws Exception {
        Map<String, String> map = Collections.emptyMap();
        MapUtilities.getOrThrow(map, "any", null);
    }

    /* --------------------------------------------------------------------- */
    /*  isEmpty(..)                                                          */
    /* --------------------------------------------------------------------- */
    @Test
    public void testIsEmptyHandlesNull() {
        assertTrue(MapUtilities.isEmpty(null));
    }

    @Test
    public void testIsEmptyOnEmptyMap() {
        assertTrue(MapUtilities.isEmpty(Collections.emptyMap()));
    }

    @Test
    public void testIsEmptyOnNonEmptyMap() {
        Map<String, String> map = new HashMap<>();
        map.put("x", "y");
        assertFalse(MapUtilities.isEmpty(map));
    }

    /* --------------------------------------------------------------------- */
    /*  dupe(..)                                                              */
    /* --------------------------------------------------------------------- */
    @Test
    public void testDupeCreatesMutableCopy() {
        Map<Class<?>, Set<String>> original = new LinkedHashMap<>();
        Set<String> set = new HashSet<>();
        set.add("value");
        original.put(String.class, set);

        Map<Class<?>, Set<String>> copy = MapUtilities.dupe(original, false);
        assertNotSame(original, copy);
        assertNotSame(set, copy.get(String.class));

        // modify copy should not affect original
        copy.get(String.class).add("new");
        assertFalse(original.get(String.class).contains("new"));
    }

    @Test
    public void testDupeCreatesUnmodifiableMapAndSets() {
        Map<Class<?>, Set<Integer>> original = new LinkedHashMap<>();
        Set<Integer> set = new HashSet<>();
        set.add(42);
        original.put(Integer.class, set);

        Map<Class<?>, Set<Integer>> copy = MapUtilities.dupe(original, true);
        // map unmodifiable
        try {
            copy.put(Long.class, Collections.emptySet());
            fail("Expected UnsupportedOperationException for unmodifiable map");
        } catch (UnsupportedOperationException ignored) {
        }

        // set unmodifiable
        try {
            copy.get(Integer.class).add(99);
            fail("Expected UnsupportedOperationException for unmodifiable set");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    /* --------------------------------------------------------------------- */
    /*  cloneMapOfSets(..)                                                   */
    /* --------------------------------------------------------------------- */
    @Test
    public void testCloneMapOfSetsMutable() {
        Map<String, Set<Integer>> original = new HashMap<>();
        original.put("k", new HashSet<>());
        original.get("k").add(1);

        Map<String, Set<Integer>> clone = MapUtilities.cloneMapOfSets(original, false);
        assertNotSame(original, clone);
        assertNotSame(original.get("k"), clone.get("k"));

        // mutable
        clone.get("k").add(2);
        assertTrue(clone.get("k").contains(2));
        assertFalse(original.get("k").contains(2));
    }

    @Test
    public void testCloneMapOfSetsImmutable() {
        Map<String, Set<Integer>> original = new HashMap<>();
        original.put("k", new HashSet<>());
        original.get("k").add(1);

        Map<String, Set<Integer>> clone = MapUtilities.cloneMapOfSets(original, true);
        // map unmodifiable
        try {
            clone.put("newKey", new HashSet<>());
            fail("Expected UnsupportedOperationException for immutable map");
        } catch (UnsupportedOperationException ignored) {
        }

        // set unmodifiable
        try {
            clone.get("k").add(2);
            fail("Expected UnsupportedOperationException for immutable set");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    /* --------------------------------------------------------------------- */
    /*  cloneMapOfMaps(..)                                                   */
    /* --------------------------------------------------------------------- */
    @Test
    public void testCloneMapOfMapsMutable() {
        Map<String, Map<Integer, String>> original = new HashMap<>();
        Map<Integer, String> inner = new HashMap<>();
        inner.put(1, "one");
        original.put("outer", inner);

        Map<String, Map<Integer, String>> clone = MapUtilities.cloneMapOfMaps(original, false);
        assertNotSame(original, clone);
        assertNotSame(inner, clone.get("outer"));

        // mutable inner map
        clone.get("outer").put(2, "two");
        assertTrue(clone.get("outer").containsKey(2));
        assertFalse(original.get("outer").containsKey(2));
    }

    @Test
    public void testCloneMapOfMapsImmutable() {
        Map<String, Map<Integer, String>> original = new HashMap<>();
        Map<Integer, String> inner = new HashMap<>();
        inner.put(1, "one");
        original.put("outer", inner);

        Map<String, Map<Integer, String>> clone = MapUtilities.cloneMapOfMaps(original, true);
        // map unmodifiable
        try {
            clone.put("new", new HashMap<>());
            fail("Expected UnsupportedOperationException for immutable outer map");
        } catch (UnsupportedOperationException ignored) {
        }

        // inner map unmodifiable
        try {
            clone.get("outer").put(2, "two");
            fail("Expected UnsupportedOperationException for immutable inner map");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    /* --------------------------------------------------------------------- */
    /*  mapToString(..)                                                      */
    /* --------------------------------------------------------------------- */
    @Test
    public void testMapToStringEmpty() {
        Map<String, Integer> empty = Collections.emptyMap();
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
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("self", map);
        map.put("key", "value");
        String result = MapUtilities.mapToString(map);
        // Expected: {self=(this Map), key=value}
        assertEquals("{self=(this Map), key=value}", result);
    }

    @Test
    public void testMapToStringKeyIsMapItself() {
        Map<Object, String> map = new LinkedHashMap<>();
        map.put(map, "value");
        String result = MapUtilities.mapToString(map);
        // Expected: {(this Map)=value}
        assertEquals("{(this Map)=value}", result);
    }

    /* --------------------------------------------------------------------- */
    /*  mapOf(..)                                                            */
    /* --------------------------------------------------------------------- */
    @Test
    public void testMapOfEmptyReturnsUnmodifiable() {
        Map<Object, Object> map = MapUtilities.mapOf();
        assertTrue(map.isEmpty());
        try {
            map.put("x", "y");
            fail("Expected UnsupportedOperationException for mapOf empty map");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testMapOfCreatesMapWithPairs() {
        Map<String, Integer> map = MapUtilities.mapOf("one", 1, "two", 2);
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMapOfOddNumberOfArgumentsThrows() {
        MapUtilities.mapOf("keyOnly");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMapOfTooManyEntriesThrows() {
        // 11 entries => 22 arguments, exceeds MAX_ENTRIES (10)
        Object[] args = new Object[22];
        for (int i = 0; i < 22; i++) args[i] = i;
        MapUtilities.mapOf(args);
    }

    @Test
    public void testMapOfAllowsNullKeyAndValue() {
        Map<String, String> map = MapUtilities.mapOf(null, "v", "k", null);
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue(null));
        assertEquals("v", map.get(null));
        assertNull(map.get("k"));
    }

    /* --------------------------------------------------------------------- */
    /*  mapOfEntries(..)                                                     */
    /* --------------------------------------------------------------------- */
    @Test
    public void testMapOfEntriesEmptyReturnsUnmodifiable() {
        Map<Object, Object> map = MapUtilities.mapOfEntries();
        assertTrue(map.isEmpty());
        try {
            map.put("a", "b");
            fail("Expected UnsupportedOperationException for empty mapOfEntries");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testMapOfEntriesCreatesMapFromEntries() {
        Map.Entry<String, Integer> e1 = new AbstractMap.SimpleEntry<>("one", 1);
        Map.Entry<String, Integer> e2 = new AbstractMap.SimpleEntry<>("two", 2);
        Map<String, Integer> map = MapUtilities.mapOfEntries(e1, e2);
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
    }

    @Test(expected = NullPointerException.class)
    public void testMapOfEntriesNullEntryThrows() {
        MapUtilities.mapOfEntries((Map.Entry<String, Integer>) null);
    }

    @Test
    public void testMapOfEntriesResultIsUnmodifiable() {
        Map.Entry<String, String> e = new AbstractMap.SimpleEntry<>("k", "v");
        Map<String, String> map = MapUtilities.mapOfEntries(e);
        try {
            map.put("new", "value");
            fail("Expected UnsupportedOperationException for unmodifiable mapOfEntries");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    /* --------------------------------------------------------------------- */
    /*  detectMapOrdering and getMapStructureString are not directly testable */
    /*  without the concrete implementations of CompactMap, CaseInsensitiveMap */
    /*  and TrackingMap, which are outside the visible source. Therefore they */
    /*  are omitted from this test suite.                                   */
    /* --------------------------------------------------------------------- */
}
