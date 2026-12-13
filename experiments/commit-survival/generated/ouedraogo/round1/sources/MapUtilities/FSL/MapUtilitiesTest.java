package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class MapUtilitiesTest {

    /* --------------------  get(...)  -------------------- */

    @Test
    public void testGetReturnsValueWhenPresent() {
        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        Integer result = MapUtilities.get(map, "one", 99);
        assertEquals(Integer.valueOf(1), result);
    }

    @Test
    public void testGetReturnsDefaultWhenMissing() {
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

    /* --------------------  getOrThrow(...)  -------------------- */

    @Test(expected = NullPointerException.class)
    public void testGetOrThrowMapIsNull() throws Throwable {
        MapUtilities.getOrThrow(null, "any", new IllegalArgumentException("map null"));
    }

    @Test(expected = NullPointerException.class)
    public void testGetOrThrowThrowableIsNull() throws Throwable {
        Map<String, String> map = Collections.singletonMap("k", "v");
        MapUtilities.getOrThrow(map, "k", null);
    }

    @Test
    public void testGetOrThrowReturnsValueWhenKeyPresent() throws Throwable {
        Map<String, String> map = new HashMap<>();
        map.put("k", "v");
        Object result = MapUtilities.getOrThrow(map, "k", new IllegalStateException("should not throw"));
        assertEquals("v", result);
    }

    @Test
    public void testGetOrThrowReturnsNullWhenKeyPresentAndValueNull() throws Throwable {
        Map<String, String> map = new HashMap<>();
        map.put("nullKey", null);
        Object result = MapUtilities.getOrThrow(map, "nullKey", new IllegalStateException("should not throw"));
        assertNull(result);
    }

    @Test
    public void testGetOrThrowThrowsProvidedThrowableWhenKeyMissing() {
        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        IllegalArgumentException toThrow = new IllegalArgumentException("missing");
        try {
            MapUtilities.getOrThrow(map, "b", toThrow);
            fail("Expected exception to be thrown");
        } catch (IllegalArgumentException e) {
            assertSame(toThrow, e);
        } catch (Throwable t) {
            fail("Unexpected throwable type: " + t);
        }
    }

    /* --------------------  isEmpty(...)  -------------------- */

    @Test
    public void testIsEmptyWithNull() {
        assertTrue(MapUtilities.isEmpty(null));
    }

    @Test
    public void testIsEmptyWithEmptyMap() {
        assertTrue(MapUtilities.isEmpty(new HashMap<>()));
    }

    @Test
    public void testIsEmptyWithNonEmptyMap() {
        Map<String, String> map = new HashMap<>();
        map.put("k", "v");
        assertFalse(MapUtilities.isEmpty(map));
    }

    /* --------------------  dupe(...)  -------------------- */

    @Test
    public void testDupeCreatesShallowCopyWhenMutable() {
        Set<String> setA = new HashSet<>(Arrays.asList("a1", "a2"));
        Set<String> setB = new HashSet<>(Collections.singletonList("b1"));
        Map<Class<?>, Set<String>> original = new LinkedHashMap<>();
        original.put(String.class, setA);
        original.put(Integer.class, setB);

        Map<Class<?>, Set<String>> copy = MapUtilities.dupe(original, false);

        // Different map instance
        assertNotSame(original, copy);
        // Same entries
        assertEquals(original, copy);
        // Sets are copied (different instances)
        assertNotSame(setA, copy.get(String.class));
        assertNotSame(setB, copy.get(Integer.class));
        // Modifying original set does not affect copy
        setA.add("new");
        assertFalse(copy.get(String.class).contains("new"));
    }

    @Test
    public void testDupeCreatesUnmodifiableMapAndSets() {
        Set<String> set = new HashSet<>(Arrays.asList("x", "y"));
        Map<Class<?>, Set<String>> original = new HashMap<>();
        original.put(Object.class, set);

        Map<Class<?>, Set<String>> duped = MapUtilities.dupe(original, true);

        // Map should be unmodifiable
        try {
            duped.put(String.class, Collections.emptySet());
            fail("Expected UnsupportedOperationException for map put");
        } catch (UnsupportedOperationException ignored) {}

        // Set inside map should be unmodifiable
        Set<String> inner = duped.get(Object.class);
        try {
            inner.add("z");
            fail("Expected UnsupportedOperationException for set add");
        } catch (UnsupportedOperationException ignored) {}

        // Verify content is equal to original
        assertEquals(original, duped);
    }

    @Test
    public void testDupeWithEmptyMapReturnsEmptyUnmodifiableWhenRequested() {
        Map<Class<?>, Set<String>> empty = Collections.emptyMap();
        Map<Class<?>, Set<String>> result = MapUtilities.dupe(empty, true);
        assertTrue(result.isEmpty());
        try {
            result.put(String.class, Collections.emptySet());
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {}
    }

    /* --------------------  cloneMapOfSets(...)  -------------------- */

    @Test
    public void testCloneMapOfSetsMutable() {
        Set<Integer> ints = new HashSet<>(Arrays.asList(1, 2));
        Map<String, Set<Integer>> original = new HashMap<>();
        original.put("nums", ints);

        Map<String, Set<Integer>> clone = MapUtilities.cloneMapOfSets(original, false);

        assertNotSame(original, clone);
        assertEquals(original, clone);
        assertNotSame(ints, clone.get("nums"));

        // Mutating original set should not affect clone
        ints.add(3);
        assertFalse(clone.get("nums").contains(3));
    }

    @Test
    public void testCloneMapOfSetsImmutable() {
        Set<String> strs = new HashSet<>(Arrays.asList("a", "b"));
        Map<Integer, Set<String>> original = new HashMap<>();
        original.put(10, strs);

        Map<Integer, Set<String>> clone = MapUtilities.cloneMapOfSets(original, true);

        // Map should be unmodifiable
        try {
            clone.put(20, Collections.emptySet());
            fail("Expected UnsupportedOperationException for map put");
        } catch (UnsupportedOperationException ignored) {}

        // Set should be unmodifiable
        Set<String> inner = clone.get(10);
        try {
            inner.add("c");
            fail("Expected UnsupportedOperationException for set add");
        } catch (UnsupportedOperationException ignored) {}

        // Content must match original
        assertEquals(original, clone);
    }

    /* --------------------  cloneMapOfMaps(...)  -------------------- */

    @Test
    public void testCloneMapOfMapsMutable() {
        Map<String, Integer> inner = new HashMap<>();
        inner.put("a", 1);
        Map<Integer, Map<String, Integer>> original = new HashMap<>();
        original.put(5, inner);

        Map<Integer, Map<String, Integer>> clone = MapUtilities.cloneMapOfMaps(original, false);

        assertNotSame(original, clone);
        assertEquals(original, clone);
        assertNotSame(inner, clone.get(5));

        // Changing original inner map does not affect clone
        inner.put("b", 2);
        assertFalse(clone.get(5).containsKey("b"));
    }

    @Test
    public void testCloneMapOfMapsImmutable() {
        Map<String, String> inner = new HashMap<>();
        inner.put("k", "v");
        Map<Long, Map<String, String>> original = new HashMap<>();
        original.put(100L, inner);

        Map<Long, Map<String, String>> clone = MapUtilities.cloneMapOfMaps(original, true);

        // Map should be unmodifiable
        try {
            clone.put(200L, Collections.emptyMap());
            fail("Expected UnsupportedOperationException for map put");
        } catch (UnsupportedOperationException ignored) {}

        // Inner map should be unmodifiable
        Map<String, String> innerClone = clone.get(100L);
        try {
            innerClone.put("new", "value");
            fail("Expected UnsupportedOperationException for inner map put");
        } catch (UnsupportedOperationException ignored) {}

        assertEquals(original, clone);
    }

    /* --------------------  mapOf() overloads  -------------------- */

    @Test
    public void testMapOfZeroArgsReturnsEmptyUnmodifiableMap() {
        Map<String, Integer> map = MapUtilities.mapOf();
        assertTrue(map.isEmpty());
        try {
            map.put("x", 1);
            fail("Expected UnsupportedOperationException for map put");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testMapOfOnePair() {
        Map<String, Integer> map = MapUtilities.mapOf("one", 1);
        assertEquals(1, map.size());
        assertEquals(Integer.valueOf(1), map.get("one"));
        // Unmodifiable
        try {
            map.put("two", 2);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testMapOfTwoPairs() {
        Map<String, String> map = MapUtilities.mapOf("a", "A", "b", "B");
        assertEquals(2, map.size());
        assertThat(map, hasEntry("a", "A"));
        assertThat(map, hasEntry("b", "B"));
        try {
            map.clear();
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testMapOfThreePairs() {
        Map<Integer, String> map = MapUtilities.mapOf(1, "one", 2, "two", 3, "three");
        assertEquals(3, map.size());
        assertEquals("two", map.get(2));
    }

    @Test
    public void testMapOfFourPairs() {
        Map<Character, Integer> map = MapUtilities.mapOf('a', 1, 'b', 2, 'c', 3, 'd', 4);
        assertEquals(4, map.size());
        assertEquals(Integer.valueOf(3), map.get('c'));
    }

    @Test
    public void testMapOfFivePairs() {
        Map<String, Boolean> map = MapUtilities.mapOf("k1", true, "k2", false, "k3", true, "k4", false, "k5", true);
        assertEquals(5, map.size());
        assertTrue(map.get("k5"));
    }

    @Test
    public void testMapOfSixPairs() {
        Map<Integer, Integer> map = MapUtilities.mapOf(1, 10, 2, 20, 3, 30, 4, 40, 5, 50, 6, 60);
        assertEquals(6, map.size());
        assertEquals(Integer.valueOf(40), map.get(4));
    }

    /* Additional sanity check: ensure that mapOf does not allow duplicate keys (last wins) */
    @Test
    public void testMapOfDuplicateKeyKeepsLastValue() {
        Map<String, String> map = MapUtilities.mapOf("dup", "first", "dup", "second");
        // The second entry should overwrite the first.
        assertEquals(1, map.size());
        assertEquals("second", map.get("dup"));
    }
}
