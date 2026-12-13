package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.ExpectedException;

import java.util.*;
import java.util.Map.Entry;

import static org.junit.Assert.*;

public class MapUtilitiesTest {

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    /* ---------------------------------------------------------------------- */
    /*  get(...)                                                               */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetFound() {
        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        Integer result = MapUtilities.get(map, "one", -1);
        assertEquals(Integer.valueOf(1), result);
    }

    @Test
    public void testGetNotFoundReturnsDefault() {
        Map<String, Integer> map = new HashMap<>();
        Integer result = MapUtilities.get(map, "missing", -1);
        assertEquals(Integer.valueOf(-1), result);
    }

    @Test
    public void testGetNullValueReturnsDefault() {
        Map<String, Integer> map = new HashMap<>();
        map.put("nullKey", null);
        Integer result = MapUtilities.get(map, "nullKey", 42);
        assertEquals(Integer.valueOf(42), result);
    }

    /* ---------------------------------------------------------------------- */
    /*  getOrThrow(...)                                                        */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetOrThrowFoundEvenIfNull() {
        Map<String, String> map = new HashMap<>();
        map.put("key", null);
        Object result = MapUtilities.getOrThrow(map, "key", new IllegalStateException("missing"));
        assertNull(result);
    }

    @Test
    public void testGetOrThrowMissingThrowsProvided() throws Throwable {
        Map<String, String> map = new HashMap<>();
        IllegalArgumentException iae = new IllegalArgumentException("not there");
        thrown.expect(IllegalArgumentException.class);
        thrown.expectMessage("not there");
        MapUtilities.getOrThrow(map, "absent", iae);
    }

    @Test
    public void testGetOrThrowNullMap() throws Throwable {
        thrown.expect(NullPointerException.class);
        thrown.expectMessage("Map parameter cannot be null");
        MapUtilities.getOrThrow(null, "any", new RuntimeException());
    }

    @Test
    public void testGetOrThrowNullThrowable() throws Throwable {
        thrown.expect(NullPointerException.class);
        thrown.expectMessage("Throwable object cannot be null");
        MapUtilities.getOrThrow(new HashMap<>(), "any", null);
    }

    /* ---------------------------------------------------------------------- */
    /*  isEmpty(...)                                                           */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testIsEmptyNull() {
        assertTrue(MapUtilities.isEmpty(null));
    }

    @Test
    public void testIsEmptyEmptyMap() {
        assertTrue(MapUtilities.isEmpty(Collections.emptyMap()));
    }

    @Test
    public void testIsEmptyNonEmptyMap() {
        Map<String, String> map = new HashMap<>();
        map.put("a", "b");
        assertFalse(MapUtilities.isEmpty(map));
    }

    /* ---------------------------------------------------------------------- */
    /*  dupe(...)                                                              */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testDupeMutableCopyIsIndependent() {
        Map<Class<?>, Set<String>> original = new LinkedHashMap<>();
        original.put(String.class, new HashSet<>(Arrays.asList("a", "b")));

        Map<Class<?>, Set<String>> copy = MapUtilities.dupe(original, false);
        assertNotSame(original, copy);
        assertEquals(original, copy);

        // modify copy and ensure original unchanged
        copy.get(String.class).add("c");
        assertFalse(original.get(String.class).contains("c"));
    }

    @Test
    public void testDupeUnmodifiable() {
        Map<Class<?>, Set<Integer>> original = new LinkedHashMap<>();
        original.put(Integer.class, new HashSet<>(Arrays.asList(1, 2)));

        Map<Class<?>, Set<Integer>> copy = MapUtilities.dupe(original, true);
        assertTrue(isUnmodifiable(copy));
        // also each set must be unmodifiable
        Set<Integer> set = copy.get(Integer.class);
        assertTrue(isUnmodifiable(set));

        // attempt to modify should throw
        thrown.expect(UnsupportedOperationException.class);
        copy.put(Double.class, new HashSet<>(Collections.singletonList(3)));
    }

    private static boolean isUnmodifiable(Object o) {
        try {
            if (o instanceof Map) {
                ((Map) o).put(null, null);
            } else if (o instanceof Set) {
                ((Set) o).add(null);
            } else {
                return false;
            }
        } catch (UnsupportedOperationException e) {
            return true;
        } catch (Exception e) {
            // other exceptions mean the object wasn't unmodifiable
        }
        return false;
    }

    /* ---------------------------------------------------------------------- */
    /*  cloneMapOfSets(...)                                                    */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testCloneMapOfSetsMutable() {
        Map<String, Set<Integer>> original = new HashMap<>();
        original.put("nums", new HashSet<>(Arrays.asList(1, 2)));

        Map<String, Set<Integer>> copy = MapUtilities.cloneMapOfSets(original, false);
        assertEquals(original, copy);
        assertNotSame(original, copy);
        assertNotSame(original.get("nums"), copy.get("nums"));

        // modifications to copy must not affect original
        copy.get("nums").add(3);
        assertFalse(original.get("nums").contains(3));
    }

    @Test
    public void testCloneMapOfSetsImmutable() {
        Map<String, Set<String>> original = new HashMap<>();
        original.put("letters", new HashSet<>(Arrays.asList("a", "b")));

        Map<String, Set<String>> copy = MapUtilities.cloneMapOfSets(original, true);
        assertTrue(isUnmodifiable(copy));
        assertTrue(isUnmodifiable(copy.get("letters")));

        thrown.expect(UnsupportedOperationException.class);
        copy.put("newKey", new HashSet<>());
    }

    /* ---------------------------------------------------------------------- */
    /*  cloneMapOfMaps(...)                                                    */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testCloneMapOfMapsMutable() {
        Map<String, Map<Integer, String>> original = new HashMap<>();
        Map<Integer, String> inner = new HashMap<>();
        inner.put(1, "one");
        original.put("inner", inner);

        Map<String, Map<Integer, String>> copy = MapUtilities.cloneMapOfMaps(original, false);
        assertEquals(original, copy);
        assertNotSame(original, copy);
        assertNotSame(original.get("inner"), copy.get("inner"));

        // modify copy inner map; original must stay unchanged
        copy.get("inner").put(2, "two");
        assertFalse(original.get("inner").containsKey(2));
    }

    @Test
    public void testCloneMapOfMapsImmutable() {
        Map<String, Map<String, Integer>> original = new HashMap<>();
        original.put("m", Collections.singletonMap("a", 1));

        Map<String, Map<String, Integer>> copy = MapUtilities.cloneMapOfMaps(original, true);
        assertTrue(isUnmodifiable(copy));
        assertTrue(isUnmodifiable(copy.get("m")));

        thrown.expect(UnsupportedOperationException.class);
        copy.put("new", new HashMap<>());
    }

    /* ---------------------------------------------------------------------- */
    /*  mapToString(...)                                                       */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testMapToStringEmpty() {
        assertEquals("{}", MapUtilities.mapToString(Collections.emptyMap()));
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
        map.put("key", "value");
        // Expected format: {self=(this Map), key=value}
        assertEquals("{self=(this Map), key=value}", MapUtilities.mapToString(map));
    }

    /* ---------------------------------------------------------------------- */
    /*  mapOf(...)                                                             */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testMapOfEmptyInput() {
        Map<?, ?> result = MapUtilities.mapOf();
        assertTrue(result.isEmpty());
        assertTrue(isUnmodifiable(result));
    }

    @Test
    public void testMapOfOddNumberOfArguments() {
        thrown.expect(IllegalArgumentException.class);
        thrown.expectMessage("Invalid number of arguments");
        MapUtilities.mapOf("keyOnly");
    }

    @Test
    public void testMapOfTooManyEntries() {
        thrown.expect(IllegalArgumentException.class);
        thrown.expectMessage("Too many entries");
        Object[] many = new Object[22]; // 11 pairs > MAX_ENTRIES (10)
        for (int i = 0; i < many.length; i++) many[i] = i;
        MapUtilities.mapOf(many);
    }

    @Test
    public void testMapOfNormalUsage() {
        Map<String, Integer> map = MapUtilities.mapOf("one", 1, "two", 2);
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertTrue(isUnmodifiable(map));

        // verify that modifying throws
        thrown.expect(UnsupportedOperationException.class);
        map.put("three", 3);
    }

    @Test
    public void testMapOfNullKeyAndValue() {
        Map<String, String> map = MapUtilities.mapOf(null, null);
        assertEquals(1, map.size());
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue(null));
    }

    /* ---------------------------------------------------------------------- */
    /*  mapOfEntries(...)                                                      */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testMapOfEntriesEmpty() {
        Map<?, ?> result = MapUtilities.mapOfEntries();
        assertTrue(result.isEmpty());
        assertTrue(isUnmodifiable(result));
    }

    @Test
    public void testMapOfEntriesNullArray() {
        Map<?, ?> result = MapUtilities.mapOfEntries((Entry<?, ?>[]) null);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testMapOfEntriesNullEntryInArray() {
        thrown.expect(NullPointerException.class);
        thrown.expectMessage("Entries must not be null");
        Map.Entry<String, Integer> bad = null;
        MapUtilities.mapOfEntries(bad);
    }

    @Test
    public void testMapOfEntriesNormal() {
        Entry<String, Integer> e1 = new AbstractMap.SimpleEntry<>("x", 10);
        Entry<String, Integer> e2 = new AbstractMap.SimpleEntry<>("y", 20);
        Map<String, Integer> map = MapUtilities.mapOfEntries(e1, e2);
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(10), map.get("x"));
        assertEquals(Integer.valueOf(20), map.get("y"));
        assertTrue(isUnmodifiable(map));
    }

    /* ---------------------------------------------------------------------- */
    /*  detectMapOrdering(...)                                                 */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testDetectMapOrderingNull() {
        assertEquals(CompactMap.UNORDERED, MapUtilities.detectMapOrdering(null));
    }

    @Test
    public void testDetectMapOrderingLinkedHashMap() {
        Map<String, String> map = new LinkedHashMap<>();
        assertEquals(CompactMap.INSERTION, MapUtilities.detectMapOrdering(map));
    }

    @Test
    public void testDetectMapOrderingTreeMap() {
        Map<Integer, String> map = new TreeMap<>();
        assertEquals(CompactMap.SORTED, MapUtilities.detectMapOrdering(map));
    }

    @Test
    public void testDetectMapOrderingEnumMap() {
        Map<DayOfWeek, String> map = new EnumMap<>(DayOfWeek.class);
        assertEquals(CompactMap.INSERTION, MapUtilities.detectMapOrdering(map));
    }

    @Test
    public void testDetectMapOrderingHashMap() {
        Map<String, String> map = new HashMap<>();
        assertEquals(CompactMap.UNORDERED, MapUtilities.detectMapOrdering(map));
    }

    /* ---------------------------------------------------------------------- */
    /*  getMapStructureString(...)                                             */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetMapStructureStringNull() {
        assertEquals("null", MapUtilities.getMapStructureString(null));
    }

    @Test
    public void testGetMapStructureStringSimple() {
        Map<String, Integer> map = new LinkedHashMap<>();
        String structure = MapUtilities.getMapStructureString(map);
        // Expect just the class name (LinkedHashMap)
        assertTrue(structure.contains("LinkedHashMap"));
        // No "CYCLE" part
        assertFalse(structure.contains("CYCLE"));
    }

    // Note: The library also defines CompactMap, CaseInsensitiveMap, TrackingMap.
    // Those wrapper classes are not instantiated here because they are not part of the
    // visible source. The tests above cover the public API using standard JDK maps.

}
