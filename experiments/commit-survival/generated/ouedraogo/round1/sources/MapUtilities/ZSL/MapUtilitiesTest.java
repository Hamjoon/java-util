package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class MapUtilitiesTest {

    /* ---------- Tests for get(...) ---------- */

    @Test
    public void testGetReturnsExistingValue() {
        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        Integer result = MapUtilities.get(map, "one", 99);
        assertEquals(Integer.valueOf(1), result);
    }

    @Test
    public void testGetReturnsDefaultWhenMissingKey() {
        Map<String, String> map = new HashMap<>();
        map.put("a", "alpha");
        String result = MapUtilities.get(map, "b", "default");
        assertEquals("default", result);
    }

    @Test
    public void testGetReturnsDefaultWhenValueIsNull() {
        Map<String, String> map = new HashMap<>();
        map.put("nullKey", null);
        String result = MapUtilities.get(map, "nullKey", "fallback");
        assertEquals("fallback", result);
    }

    /* ---------- Tests for getOrThrow(...) ---------- */

    @Test(expected = NullPointerException.class)
    public void testGetOrThrowMapIsNull() throws Throwable {
        MapUtilities.getOrThrow(null, "key", new IllegalArgumentException("map null"));
    }

    @Test(expected = NullPointerException.class)
    public void testGetOrThrowThrowableIsNull() throws Throwable {
        Map<String, String> map = new HashMap<>();
        MapUtilities.getOrThrow(map, "key", null);
    }

    @Test
    public void testGetOrThrowReturnsValueWhenKeyExists() throws Throwable {
        Map<Integer, String> map = new HashMap<>();
        map.put(10, null); // value may be null
        Object result = MapUtilities.getOrThrow(map, 10, new IllegalStateException());
        assertNull(result);
    }

    @Test
    public void testGetOrThrowReturnsValueWhenKeyExistsNonNull() throws Throwable {
        Map<String, String> map = new HashMap<>();
        map.put("k", "v");
        Object result = MapUtilities.getOrThrow(map, "k", new IllegalStateException());
        assertEquals("v", result);
    }

    @Test
    public void testGetOrThrowThrowsProvidedExceptionWhenKeyMissing() {
        Map<String, Integer> map = new HashMap<>();
        map.put("present", 1);
        IllegalArgumentException ex = new IllegalArgumentException("missing");
        try {
            MapUtilities.getOrThrow(map, "absent", ex);
            fail("Expected exception to be thrown");
        } catch (IllegalArgumentException thrown) {
            assertSame(ex, thrown);
        }
    }

    /* ---------- Tests for isEmpty(...) ---------- */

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
        Map<String, String> map = new HashMap<>();
        map.put("x", "y");
        assertFalse(MapUtilities.isEmpty(map));
    }

    /* ---------- Tests for dupe(...) ---------- */

    @Test
    public void testDupeCreatesDeepCopyAndPreservesContent() {
        Map<Class<?>, Set<String>> original = new LinkedHashMap<>();
        Set<String> setA = new HashSet<>(Arrays.asList("a", "b"));
        original.put(String.class, setA);

        Map<Class<?>, Set<String>> copy = MapUtilities.dupe(original, false);
        assertEquals(original, copy);
        // Ensure deep copy: modifying original set does not affect copy
        setA.add("c");
        assertFalse(copy.get(String.class).contains("c"));
    }

    @Test
    public void testDupeUnmodifiableMapAndSet() {
        Map<Class<?>, Set<Integer>> original = new LinkedHashMap<>();
        original.put(Integer.class, new HashSet<>(Arrays.asList(1, 2)));

        Map<Class<?>, Set<Integer>> copy = MapUtilities.dupe(original, true);
        // Map should be unmodifiable
        try {
            copy.put(Double.class, new HashSet<>());
            fail("Expected UnsupportedOperationException on map put");
        } catch (UnsupportedOperationException ignored) {}

        // Set inside map should be unmodifiable
        try {
            copy.get(Integer.class).add(3);
            fail("Expected UnsupportedOperationException on set add");
        } catch (UnsupportedOperationException ignored) {}
    }

    /* ---------- Tests for cloneMapOfSets(...) ---------- */

    @Test
    public void testCloneMapOfSetsMutableCopy() {
        Map<String, Set<Integer>> original = new HashMap<>();
        original.put("nums", new HashSet<>(Arrays.asList(1, 2)));

        Map<String, Set<Integer>> clone = MapUtilities.cloneMapOfSets(original, false);
        assertEquals(original, clone);

        // Modify original should not affect clone
        original.get("nums").add(3);
        assertFalse(clone.get("nums").contains(3));

        // Clone should be mutable
        clone.get("nums").add(4);
        assertTrue(clone.get("nums").contains(4));
    }

    @Test
    public void testCloneMapOfSetsImmutableCopy() {
        Map<String, Set<String>> original = new HashMap<>();
        original.put("letters", new HashSet<>(Arrays.asList("a", "b")));

        Map<String, Set<String>> clone = MapUtilities.cloneMapOfSets(original, true);
        // Map unmodifiable
        try {
            clone.put("newKey", new HashSet<>());
            fail("Expected UnsupportedOperationException on map put");
        } catch (UnsupportedOperationException ignored) {}

        // Set unmodifiable
        try {
            clone.get("letters").add("c");
            fail("Expected UnsupportedOperationException on set add");
        } catch (UnsupportedOperationException ignored) {}
    }

    /* ---------- Tests for cloneMapOfMaps(...) ---------- */

    @Test
    public void testCloneMapOfMapsMutableCopy() {
        Map<String, Map<Integer, String>> original = new HashMap<>();
        Map<Integer, String> inner = new HashMap<>();
        inner.put(1, "one");
        original.put("first", inner);

        Map<String, Map<Integer, String>> clone = MapUtilities.cloneMapOfMaps(original, false);
        assertEquals(original, clone);

        // Changing original inner map does not affect clone
        inner.put(2, "two");
        assertFalse(clone.get("first").containsKey(2));

        // Clone inner map is mutable
        clone.get("first").put(3, "three");
        assertEquals("three", clone.get("first").get(3));
    }

    @Test
    public void testCloneMapOfMapsImmutableCopy() {
        Map<String, Map<String, Integer>> original = new HashMap<>();
        Map<String, Integer> inner = new HashMap<>();
        inner.put("a", 1);
        original.put("map", inner);

        Map<String, Map<String, Integer>> clone = MapUtilities.cloneMapOfMaps(original, true);
        // Map unmodifiable
        try {
            clone.put("new", new HashMap<>());
            fail("Expected UnsupportedOperationException on outer map put");
        } catch (UnsupportedOperationException ignored) {}

        // Inner map unmodifiable
        try {
            clone.get("map").put("b", 2);
            fail("Expected UnsupportedOperationException on inner map put");
        } catch (UnsupportedOperationException ignored) {}
    }

    /* ---------- Tests for mapOf(...) overloads ---------- */

    @Test
    public void testMapOfZeroArgsReturnsEmptyUnmodifiableMap() {
        Map<Object, Object> map = MapUtilities.mapOf();
        assertTrue(map.isEmpty());
        try {
            map.put("key", "value");
            fail("Expected UnsupportedOperationException on put");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testMapOfOnePair() {
        Map<String, Integer> map = MapUtilities.mapOf("one", 1);
        assertEquals(1, map.size());
        assertEquals(Integer.valueOf(1), map.get("one"));
        // Unmodifiable
        try {
            map.remove("one");
            fail("Expected UnsupportedOperationException on remove");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testMapOfTwoPairs() {
        Map<String, String> map = MapUtilities.mapOf("a", "A", "b", "B");
        assertThat(map, allOf(
                hasEntry("a", "A"),
                hasEntry("b", "B")
        ));
        assertEquals(2, map.size());
    }

    @Test
    public void testMapOfThreePairs() {
        Map<Integer, String> map = MapUtilities.mapOf(1, "one", 2, "two", 3, "three");
        assertThat(map, allOf(
                hasEntry(1, "one"),
                hasEntry(2, "two"),
                hasEntry(3, "three")
        ));
    }

    @Test
    public void testMapOfFourPairs() {
        Map<String, Integer> map = MapUtilities.mapOf("a", 1, "b", 2, "c", 3, "d", 4);
        assertThat(map, allOf(
                hasEntry("a", 1),
                hasEntry("b", 2),
                hasEntry("c", 3),
                hasEntry("d", 4)
        ));
    }

    @Test
    public void testMapOfFivePairs() {
        Map<String, String> map = MapUtilities.mapOf("k1", "v1", "k2", "v2", "k3", "v3", "k4", "v4", "k5", "v5");
        assertEquals(5, map.size());
        assertEquals("v5", map.get("k5"));
    }

    @Test
    public void testMapOfSixPairs() {
        Map<Integer, Integer> map = MapUtilities.mapOf(1, 10, 2, 20, 3, 30, 4, 40, 5, 50, 6, 60);
        assertEquals(6, map.size());
        assertEquals(Integer.valueOf(60), map.get(6));
    }

    @Test
    public void testMapOfDuplicateKeyKeepsLastValue() {
        // Although not explicitly documented, LinkedHashMap will overwrite earlier entry.
        Map<String, String> map = MapUtilities.mapOf("dup", "first", "dup", "second");
        assertEquals(1, map.size());
        assertEquals("second", map.get("dup"));
    }
}
