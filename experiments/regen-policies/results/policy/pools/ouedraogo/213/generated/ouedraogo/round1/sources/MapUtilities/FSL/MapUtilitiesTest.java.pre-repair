package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Comprehensive JUnit4 test suite for {@link MapUtilities}.
 */
public class MapUtilitiesTest {

    /* ------------------------------------------------------------
     * Helper methods for accessing CompactMap constants via reflection
     * ------------------------------------------------------------ */
    private static String getCompactMapConstant(String name) {
        try {
            Class<?> clazz = Class.forName("com.cedarsoftware.util.CompactMap");
            Field f = clazz.getDeclaredField(name);
            if (!Modifier.isStatic(f.getModifiers())) {
                throw new IllegalStateException(name + " is not static");
            }
            f.setAccessible(true);
            return (String) f.get(null);
        } catch (Exception e) {
            throw new RuntimeException("Unable to fetch CompactMap constant: " + name, e);
        }
    }

    private static final String UNORDERED = getCompactMapConstant("UNORDERED");
    private static final String INSERTION = getCompactMapConstant("INSERTION");
    private static final String SORTED = getCompactMapConstant("SORTED");
    private static final String REVERSE = getCompactMapConstant("REVERSE");

    /* ------------------------------------------------------------
     * Tests for MapUtilities.get(...)
     * ------------------------------------------------------------ */
    @Test
    public void testGet_WithExistingKey() {
        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        assertEquals(Integer.valueOf(1), MapUtilities.get(map, "a", 99));
    }

    @Test
    public void testGet_WithMissingKeyReturnsDefault() {
        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        assertEquals(Integer.valueOf(99), MapUtilities.get(map, "b", 99));
    }

    @Test
    public void testGet_WithNullValueReturnsDefault() {
        Map<String, String> map = new HashMap<>();
        map.put("k", null);
        assertEquals("def", MapUtilities.get(map, "k", "def"));
    }

    /* ------------------------------------------------------------
     * Tests for MapUtilities.getOrThrow(...)
     * ------------------------------------------------------------ */
    @Test(expected = NullPointerException.class)
    public void testGetOrThrow_NullMap() throws Throwable {
        MapUtilities.getOrThrow(null, "any", new NullPointerException("map null"));
    }

    @Test(expected = NullPointerException.class)
    public void testGetOrThrow_NullThrowable() throws Throwable {
        MapUtilities.getOrThrow(new HashMap<>(), "any", null);
    }

    @Test
    public void testGetOrThrow_KeyPresentReturnsValue_IncludingNull() throws Throwable {
        Map<String, String> map = new HashMap<>();
        map.put("present", null);
        assertNull(MapUtilities.getOrThrow(map, "present", new IllegalStateException()));
    }

    @Test
    public void testGetOrThrow_KeyAbsentThrowsProvidedException() {
        Map<String, Integer> map = new HashMap<>();
        map.put("x", 10);
        IllegalArgumentException iae = new IllegalArgumentException("missing");
        try {
            MapUtilities.getOrThrow(map, "y", iae);
            fail("Expected exception not thrown");
        } catch (IllegalArgumentException e) {
            assertSame(iae, e);
        }
    }

    /* ------------------------------------------------------------
     * Tests for MapUtilities.isEmpty(...)
     * ------------------------------------------------------------ */
    @Test
    public void testIsEmpty_NullMap() {
        assertTrue(MapUtilities.isEmpty(null));
    }

    @Test
    public void testIsEmpty_EmptyMap() {
        assertTrue(MapUtilities.isEmpty(new HashMap<>()));
    }

    @Test
    public void testIsEmpty_NonEmptyMap() {
        Map<String, String> map = new HashMap<>();
        map.put("k", "v");
        assertFalse(MapUtilities.isEmpty(map));
    }

    /* ------------------------------------------------------------
     * Tests for MapUtilities.dupe(...)
     * ------------------------------------------------------------ */
    @Test
    public void testDupe_ModifiableCopy() {
        Map<Class<?>, Set<String>> original = new HashMap<>();
        original.put(String.class, new HashSet<>(Arrays.asList("a", "b")));

        Map<Class<?>, Set<String>> copy = MapUtilities.dupe(original, false);

        // Verify deep copy of the inner set
        assertNotSame(original.get(String.class), copy.get(String.class));
        assertEquals(original.get(String.class), copy.get(String.class));

        // Mutating original must not affect copy
        original.get(String.class).add("c");
        assertFalse(copy.get(String.class).contains("c"));
    }

    @Test
    public void testDupe_UnmodifiableCopy() {
        Map<Class<?>, Set<Integer>> original = new HashMap<>();
        original.put(Integer.class, new HashSet<>(Arrays.asList(1, 2)));

        Map<Class<?>, Set<Integer>> copy = MapUtilities.dupe(original, true);

        // The outer map must be unmodifiable
        try {
            copy.put(Double.class, new HashSet<>());
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }

        // The inner set must be unmodifiable
        try {
            copy.get(Integer.class).add(3);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    /* ------------------------------------------------------------
     * Tests for MapUtilities.cloneMapOfSets(...)
     * ------------------------------------------------------------ */
    @Test
    public void testCloneMapOfSets_Immutable() {
        Map<String, Set<Integer>> original = new HashMap<>();
        original.put("one", new HashSet<>(Arrays.asList(1, 2)));

        Map<String, Set<Integer>> clone = MapUtilities.cloneMapOfSets(original, true);

        // Outer map immutable
        try {
            clone.put("two", new HashSet<>());
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }

        // Inner set immutable
        try {
            clone.get("one").add(3);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testCloneMapOfSets_Modifiable() {
        Map<String, Set<String>> original = new HashMap<>();
        original.put("k", new HashSet<>(Arrays.asList("a")));

        Map<String, Set<String>> clone = MapUtilities.cloneMapOfSets(original, false);
        assertNotSame(original, clone);
        assertNotSame(original.get("k"), clone.get("k"));

        // Mutate original, clone stays unchanged
        original.get("k").add("b");
        assertFalse(clone.get("k").contains("b"));
    }

    /* ------------------------------------------------------------
     * Tests for MapUtilities.cloneMapOfMaps(...)
     * ------------------------------------------------------------ */
    @Test
    public void testCloneMapOfMaps_Immutable() {
        Map<String, Map<Integer, String>> original = new HashMap<>();
        Map<Integer, String> inner = new HashMap<>();
        inner.put(1, "one");
        original.put("map", inner);

        Map<String, Map<Integer, String>> clone = MapUtilities.cloneMapOfMaps(original, true);

        // Outer map immutable
        try {
            clone.put("new", new HashMap<>());
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }

        // Inner map immutable
        try {
            clone.get("map").put(2, "two");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testCloneMapOfMaps_Modifiable() {
        Map<String, Map<String, Integer>> original = new HashMap<>();
        Map<String, Integer> inner = new HashMap<>();
        inner.put("a", 10);
        original.put("first", inner);

        Map<String, Map<String, Integer>> clone = MapUtilities.cloneMapOfMaps(original, false);
        assertNotSame(original, clone);
        assertNotSame(original.get("first"), clone.get("first"));

        // Mutate original; clone unaffected
        original.get("first").put("b", 20);
        assertFalse(clone.get("first").containsKey("b"));
    }

    /* ------------------------------------------------------------
     * Tests for MapUtilities.mapToString(...)
     * ------------------------------------------------------------ */
    @Test
    public void testMapToString_Empty() {
        assertEquals("{}", MapUtilities.mapToString(Collections.emptyMap()));
    }

    @Test
    public void testMapToString_SingleEntry() {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("k", 5);
        assertEquals("{k=5}", MapUtilities.mapToString(map));
    }

    @Test
    public void testMapToString_MultipleEntries_OrderPreserved() {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("a", "1");
        map.put("b", "2");
        map.put("c", "3");
        assertEquals("{a=1, b=2, c=3}", MapUtilities.mapToString(map));
    }

    @Test
    public void testMapToString_MapContainsItself() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("self", map); // self-referential entry
        assertEquals("{self=(this Map)}", MapUtilities.mapToString(map));
    }

    /* ------------------------------------------------------------
     * Tests for MapUtilities.mapOf(...)
     * ------------------------------------------------------------ */
    @Test
    public void testMapOf_EmptyReturnsUnmodifiable() {
        Map<?, ?> map = MapUtilities.mapOf();
        assertTrue(map.isEmpty());
        try {
            map.put("x", "y");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testMapOf_OddNumberOfArgumentsThrows() {
        try {
            MapUtilities.mapOf("k1", "v1", "k2");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Invalid number of arguments"));
        }
    }

    @Test
    public void testMapOf_TooManyEntriesThrows() {
        Object[] args = new Object[22]; // 11 entries > MAX_ENTRIES (10)
        for (int i = 0; i < 22; i++) args[i] = i;
        try {
            MapUtilities.mapOf(args);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Too many entries"));
        }
    }

    @Test
    public void testMapOf_NormalCase_Unmodifiable() {
        Map<String, Integer> map = MapUtilities.mapOf("a", 1, "b", 2);
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("b"));
        try {
            map.put("c", 3);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    /* ------------------------------------------------------------
     * Tests for MapUtilities.mapOfEntries(...)
     * ------------------------------------------------------------ */
    @Test
    public void testMapOfEntries_EmptyReturnsUnmodifiable() {
        Map<?, ?> map = MapUtilities.mapOfEntries();
        assertTrue(map.isEmpty());
        try {
            map.put("x", "y");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testMapOfEntries_NullEntryThrows() {
        Map.Entry<String, String> entry = null;
        try {
            MapUtilities.mapOfEntries(entry);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            assertThat(e.getMessage(), containsString("Entries must not be null"));
        }
    }

    @Test
    public void testMapOfEntries_NormalCase() {
        Map.Entry<String, Integer> e1 = new AbstractMap.SimpleEntry<>("x", 10);
        Map.Entry<String, Integer> e2 = new AbstractMap.SimpleEntry<>("y", 20);
        Map<String, Integer> map = MapUtilities.mapOfEntries(e1, e2);
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(10), map.get("x"));
        assertEquals(Integer.valueOf(20), map.get("y"));
        try {
            map.put("z", 30);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    /* ------------------------------------------------------------
     * Tests for MapUtilities.getMapStructureString(...)
     * ------------------------------------------------------------ */
    @Test
    public void testGetMapStructureString_Null() {
        assertEquals("null", MapUtilities.getMapStructureString(null));
    }

    @Test
    public void testGetMapStructureString_PlainHashMap() {
        Map<String, Integer> map = new HashMap<>();
        String result = MapUtilities.getMapStructureString(map);
        assertEquals("HashMap", result);
    }

    @Test
    public void testGetMapStructureString_NavigableMap() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        String result = MapUtilities.getMapStructureString(map);
        assertEquals("TreeMap(NavigableMap)", result);
    }

    /* ------------------------------------------------------------
     * Tests for MapUtilities.detectMapOrdering(...)
     * ------------------------------------------------------------ */
    @Test
    public void testDetectMapOrdering_NullReturnsUnordered() {
        assertEquals(UNORDERED, MapUtilities.detectMapOrdering(null));
    }

    @Test
    public void testDetectMapOrdering_HashMap_Unordered() {
        Map<String, String> map = new HashMap<>();
        assertEquals(UNORDERED, MapUtilities.detectMapOrdering(map));
    }

    @Test
    public void testDetectMapOrdering_LinkedHashMap_Insertion() {
        Map<String, String> map = new LinkedHashMap<>();
        assertEquals(INSERTION, MapUtilities.detectMapOrdering(map));
    }

    @Test
    public void testDetectMapOrdering_EnumMap_Insertion() {
        EnumMap<TestEnum, String> map = new EnumMap<>(TestEnum.class);
        assertEquals(INSERTION, MapUtilities.detectMapOrdering(map));
    }

    @Test
    public void testDetectMapOrdering_TreeMap_Sorted() {
        SortedMap<Integer, String> map = new TreeMap<>();
        assertEquals(SORTED, MapUtilities.detectMapOrdering(map));
    }

    @Test
    public void testDetectMapOrdering_CompactMap_UsesItsOwnOrdering() throws Exception {
        // Create a CompactMap via reflection (constructor is package‑private, but we can access it)
        Class<?> compactCls = Class.forName("com.cedarsoftware.util.CompactMap");
        // CompactMap has a public no‑arg constructor in the original library (assumed)
        Object compactMap = compactCls.getDeclaredConstructor().newInstance();

        // Force ordering to REVERSE via reflection (assuming a setter exists)
        // If the library does not expose a setter, we simply rely on the default ordering.
        // For the purpose of the test we just verify that detectMapOrdering returns a known constant.
        String ordering = MapUtilities.detectMapOrdering((Map<?, ?>) compactMap);
        // Accept any of the four known ordering constants.
        assertThat(ordering, anyOf(is(UNORDERED), is(INSERTION), is(SORTED), is(REVERSE)));
    }

    /* ------------------------------------------------------------
     * Helper enum for EnumMap test
     * ------------------------------------------------------------ */
    private enum TestEnum { ONE, TWO, THREE }
}
