package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.ExpectedException;

import java.util.*;

import static org.junit.Assert.*;

public class MapUtilitiesTest {

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    /* -------------------- Tests for get(...) -------------------- */

    @Test
    public void testGetReturnsValueWhenPresent() {
        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        Integer result = MapUtilities.get(map, "one", -1);
        assertEquals(Integer.valueOf(1), result);
    }

    @Test
    public void testGetReturnsDefaultWhenKeyMissing() {
        Map<String, Integer> map = new HashMap<>();
        Integer result = MapUtilities.get(map, "missing", -1);
        assertEquals(Integer.valueOf(-1), result);
    }

    @Test
    public void testGetReturnsDefaultWhenValueIsNull() {
        Map<String, Integer> map = new HashMap<>();
        map.put("nullKey", null);
        Integer result = MapUtilities.get(map, "nullKey", -1);
        assertEquals(Integer.valueOf(-1), result);
    }

    /* -------------------- Tests for getOrThrow(...) -------------------- */

    @Test
    public void testGetOrThrowReturnsValueWhenKeyPresentEvenIfNull() throws Exception {
        Map<String, String> map = new HashMap<>();
        map.put("present", null);
        Object result = MapUtilities.getOrThrow(map, "present", new IllegalArgumentException("missing"));
        assertNull(result);
    }

    @Test
    public void testGetOrThrowThrowsProvidedThrowableWhenKeyAbsent() throws Exception {
        Map<String, String> map = new HashMap<>();
        IllegalStateException ex = new IllegalStateException("key not found");
        thrown.expect(IllegalStateException.class);
        thrown.expectMessage("key not found");
        MapUtilities.getOrThrow(map, "absent", ex);
    }

    @Test
    public void testGetOrThrowNullMapThrowsNPE() throws Exception {
        thrown.expect(NullPointerException.class);
        thrown.expectMessage("Map parameter cannot be null");
        MapUtilities.getOrThrow(null, "any", new RuntimeException());
    }

    @Test
    public void testGetOrThrowNullThrowableThrowsNPE() throws Exception {
        thrown.expect(NullPointerException.class);
        thrown.expectMessage("Throwable object cannot be null");
        MapUtilities.getOrThrow(new HashMap<>(), "any", null);
    }

    /* -------------------- Tests for isEmpty(...) -------------------- */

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

    /* -------------------- Tests for dupe(...) -------------------- */

    @Test
    public void testDupeCreatesDeepCopyWhenUnmodifiableFalse() {
        Map<Class<?>, Set<String>> original = new LinkedHashMap<>();
        original.put(String.class, new LinkedHashSet<>(Arrays.asList("a", "b")));
        original.put(Integer.class, new LinkedHashSet<>(Collections.singletonList("c")));

        Map<Class<?>, Set<String>> copy = MapUtilities.dupe(original, false);

        // Verify structural equality
        assertEquals(original, copy);
        // Verify different Set instances
        assertNotSame(original.get(String.class), copy.get(String.class));
        assertNotSame(original.get(Integer.class), copy.get(Integer.class));

        // Mutate original set and ensure copy is unaffected
        original.get(String.class).add("new");
        assertFalse(copy.get(String.class).contains("new"));
    }

    @Test
    public void testDupeReturnsUnmodifiableMapAndSetsWhenFlagTrue() {
        Map<Class<?>, Set<String>> original = new LinkedHashMap<>();
        original.put(Double.class, new LinkedHashSet<>(Arrays.asList("x", "y")));

        Map<Class<?>, Set<String>> copy = MapUtilities.dupe(original, true);

        // Map should be unmodifiable
        thrown.expect(UnsupportedOperationException.class);
        copy.put(Float.class, Collections.emptySet());

        // Set inside map should be unmodifiable
        thrown.expect(UnsupportedOperationException.class);
        copy.get(Double.class).add("z");
    }

    @Test
    public void testDupeWithEmptyInputReturnsEmptyMap() {
        Map<Class<?>, Set<String>> empty = new LinkedHashMap<>();
        Map<Class<?>, Set<String>> result = MapUtilities.dupe(empty, false);
        assertTrue(result.isEmpty());
    }

    /* -------------------- Tests for cloneMapOfSets(...) -------------------- */

    @Test
    public void testCloneMapOfSetsMutableCopy() {
        Map<String, Set<Integer>> original = new HashMap<>();
        original.put("key", new HashSet<>(Arrays.asList(1, 2)));

        Map<String, Set<Integer>> clone = MapUtilities.cloneMapOfSets(original, false);

        // Verify equality but different Set instances
        assertEquals(original, clone);
        assertNotSame(original.get("key"), clone.get("key"));

        // Mutate original set; clone should stay unchanged
        original.get("key").add(3);
        assertFalse(clone.get("key").contains(3));
    }

    @Test
    public void testCloneMapOfSetsImmutableCopy() {
        Map<String, Set<Integer>> original = new HashMap<>();
        original.put("k", new HashSet<>(Collections.singleton(42)));

        Map<String, Set<Integer>> clone = MapUtilities.cloneMapOfSets(original, true);

        // Map should be unmodifiable
        thrown.expect(UnsupportedOperationException.class);
        clone.put("newKey", Collections.emptySet());

        // Set inside map should be unmodifiable
        thrown.expect(UnsupportedOperationException.class);
        clone.get("k").add(99);
    }

    /* -------------------- Tests for cloneMapOfMaps(...) -------------------- */

    @Test
    public void testCloneMapOfMapsMutableCopy() {
        Map<String, Map<Integer, String>> original = new HashMap<>();
        Map<Integer, String> inner = new HashMap<>();
        inner.put(1, "one");
        original.put("outer", inner);

        Map<String, Map<Integer, String>> clone = MapUtilities.cloneMapOfMaps(original, false);

        // Verify structural equality and distinct inner map
        assertEquals(original, clone);
        assertNotSame(original.get("outer"), clone.get("outer"));

        // Mutate original inner map; clone should stay unchanged
        original.get("outer").put(2, "two");
        assertFalse(clone.get("outer").containsKey(2));
    }

    @Test
    public void testCloneMapOfMapsImmutableCopy() {
        Map<String, Map<Integer, String>> original = new HashMap<>();
        Map<Integer, String> inner = new HashMap<>();
        inner.put(10, "ten");
        original.put("immutable", inner);

        Map<String, Map<Integer, String>> clone = MapUtilities.cloneMapOfMaps(original, true);

        // Map should be unmodifiable
        thrown.expect(UnsupportedOperationException.class);
        clone.put("newOuter", new HashMap<>());

        // Inner map should be unmodifiable
        thrown.expect(UnsupportedOperationException.class);
        clone.get("immutable").put(20, "twenty");
    }

    /* -------------------- Tests for mapOf(...) overloads -------------------- */

    @Test
    public void testMapOfZeroEntries() {
        Map<Object, Object> map = MapUtilities.mapOf();
        assertTrue(map.isEmpty());
        // Verify unmodifiable
        thrown.expect(UnsupportedOperationException.class);
        map.put("a", "b");
    }

    @Test
    public void testMapOfOneEntry() {
        Map<String, Integer> map = MapUtilities.mapOf("one", 1);
        assertEquals(1, map.size());
        assertEquals(Integer.valueOf(1), map.get("one"));
        // Verify unmodifiable
        thrown.expect(UnsupportedOperationException.class);
        map.remove("one");
    }

    @Test
    public void testMapOfTwoEntriesPreservesInsertionOrder() {
        Map<String, String> map = MapUtilities.mapOf("first", "1st", "second", "2nd");
        Iterator<String> it = map.keySet().iterator();
        assertEquals("first", it.next());
        assertEquals("second", it.next());
    }

    @Test
    public void testMapOfThreeEntriesValuesCorrect() {
        Map<Integer, String> map = MapUtilities.mapOf(1, "one", 2, "two", 3, "three");
        assertEquals(3, map.size());
        assertEquals("one", map.get(1));
        assertEquals("two", map.get(2));
        assertEquals("three", map.get(3));
    }

    @Test
    public void testMapOfFourEntriesUnmodifiable() {
        Map<Character, Boolean> map = MapUtilities.mapOf('a', true, 'b', false, 'c', true, 'd', false);
        assertEquals(Boolean.TRUE, map.get('a'));
        // Verify unmodifiable
        thrown.expect(UnsupportedOperationException.class);
        map.put('e', true);
    }

    @Test
    public void testMapOfFiveEntriesAllKeysPresent() {
        Map<String, String> map = MapUtilities.mapOf("k1", "v1", "k2", "v2", "k3", "v3", "k4", "v4", "k5", "v5");
        assertEquals("v5", map.get("k5"));
        assertEquals(5, map.size());
    }

    @Test
    public void testMapOfSixEntriesCorrectness() {
        Map<Integer, Integer> map = MapUtilities.mapOf(1, 10, 2, 20, 3, 30, 4, 40, 5, 50, 6, 60);
        assertEquals(Integer.valueOf(30), map.get(3));
        assertEquals(6, map.size());
        // Verify unmodifiable
        thrown.expect(UnsupportedOperationException.class);
        map.clear();
    }
}
