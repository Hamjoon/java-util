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
 * The tests cover:
 * <ul>
 *   <li>Basic retrieval helpers ({@code get}, {@code getOrThrow})</li>
 *   <li>Null‑safe {@code isEmpty}</li>
 *   <li>Duplication of {@code Map<Class<?>,Set<T>>} with mutable / immutable options</li>
 *   <li>Cloning of maps‑of‑sets and maps‑of‑maps (mutable & immutable)</li>
 *   <li>String conversion ({@code mapToString}) including self‑reference handling</li>
 *   <li>Factory methods {@code mapOf} and {@code mapOfEntries}</li>
 *   <li>Structure string generation and ordering detection for standard JDK maps</li>
 * </ul>
 *
 * Note: The library‑specific wrapper types {@code CompactMap}, {@code CaseInsensitiveMap}
 * and {@code TrackingMap} are not instantiated directly (their constructors are not
 * publicly visible).  The ordering detection tests therefore rely on plain JDK maps
 * that exercise the same code paths.
 */
public class MapUtilitiesTest {

    /* ---------------------------------------------------------------------- */
    /* get(..)                                                                */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetReturnsValueWhenPresent() {
        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        assertEquals(Integer.valueOf(1), MapUtilities.get(map, "one", -1));
    }

    @Test
    public void testGetReturnsDefaultWhenMissing() {
        Map<String, Integer> map = new HashMap<>();
        assertEquals(Integer.valueOf(-1), MapUtilities.get(map, "missing", -1));
    }

    @Test
    public void testGetReturnsDefaultWhenNullValue() {
        Map<String, String> map = new HashMap<>();
        map.put("key", null);
        assertEquals("def", MapUtilities.get(map, "key", "def"));
    }

    /* ---------------------------------------------------------------------- */
    /* getOrThrow(..)                                                          */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetOrThrowReturnsValueWhenKeyPresent() throws Exception {
        Map<String, String> map = new HashMap<>();
        map.put("a", "value");
        Object result = MapUtilities.getOrThrow(map, "a", new IllegalStateException("missing"));
        assertEquals("value", result);
    }

    @Test
    public void testGetOrThrowAllowsNullValueWhenKeyPresent() throws Exception {
        Map<String, String> map = new HashMap<>();
        map.put("nullKey", null);
        Object result = MapUtilities.getOrThrow(map, "nullKey", new IllegalArgumentException("missing"));
        assertNull(result);
    }

    @Test
    public void testGetOrThrowThrowsProvidedThrowableWhenKeyAbsent() {
        Map<String, Integer> map = new HashMap<>();
        IllegalArgumentException iae = new IllegalArgumentException("not found");
        try {
            MapUtilities.getOrThrow(map, "missing", iae);
            fail("Expected exception to be thrown");
        } catch (IllegalArgumentException ex) {
            assertSame(iae, ex);
        }
    }

    @Test(expected = NullPointerException.class)
    public void testGetOrThrowNullMapThrowsNPE() throws Throwable {
        MapUtilities.getOrThrow(null, "any", new IllegalStateException());
    }

    @Test(expected = NullPointerException.class)
    public void testGetOrThrowNullThrowableThrowsNPE() throws Throwable {
        MapUtilities.getOrThrow(new HashMap<>(), "any", null);
    }

    /* ---------------------------------------------------------------------- */
    /* isEmpty(..)                                                             */
    /* ---------------------------------------------------------------------- */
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
        map.put("x", "y");
        assertFalse(MapUtilities.isEmpty(map));
    }

    /* ---------------------------------------------------------------------- */
    /* dupe(..)                                                                 */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testDupeCreatesDeepCopyAndPreservesMutability() {
        Set<String> setA = new LinkedHashSet<>(Arrays.asList("a1", "a2"));
        Set<Integer> setB = new LinkedHashSet<>(Arrays.asList(1, 2));

        Map<Class<?>, Set<?>> original = new LinkedHashMap<>();
        original.put(String.class, setA);
        original.put(Integer.class, setB);

        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<Object>> copy = (Map<Class<?>, Set<Object>>) MapUtilities.dupe((Map) original, false);

        // Verify deep copy (different set instances)
        assertNotSame(setA, copy.get(String.class));
        assertNotSame(setB, copy.get(Integer.class));

        // Mutating the copy must not affect the original
        copy.get(String.class).add("new");
        assertFalse(setA.contains("new"));
    }

    @Test
    public void testDupeReturnsUnmodifiableMapWhenRequested() {
        Set<String> set = new LinkedHashSet<>(Collections.singletonList("x"));
        Map<Class<?>, Set<String>> original = new LinkedHashMap<>();
        original.put(String.class, set);

        Map<Class<?>, Set<String>> unmod = MapUtilities.dupe(original, true);

        // The map itself should be unmodifiable
        try {
            unmod.put(Integer.class, new HashSet<>());
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }

        // The inner set should also be unmodifiable
        try {
            unmod.get(String.class).add("y");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    /* ---------------------------------------------------------------------- */
    /* cloneMapOfSets(..)                                                       */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testCloneMapOfSetsMutableCopy() {
        Map<String, Set<Integer>> original = new HashMap<>();
        original.put("one", new HashSet<>(Arrays.asList(1, 2)));

        Map<String, Set<Integer>> clone = MapUtilities.cloneMapOfSets(original, false);

        // Different map instance
        assertNotSame(original, clone);
        // Different set instance for each entry
        assertNotSame(original.get("one"), clone.get("one"));

        // Mutating clone does not affect original
        clone.get("one").add(3);
        assertFalse(original.get("one").contains(3));
    }

    @Test
    public void testCloneMapOfSetsImmutableCopy() {
        Map<String, Set<Integer>> original = new HashMap<>();
        original.put("key", new HashSet<>(Arrays.asList(10)));

        Map<String, Set<Integer>> immutable = MapUtilities.cloneMapOfSets(original, true);

        // Map should be unmodifiable
        try {
            immutable.put("new", new HashSet<>());
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }

        // Inner set should be unmodifiable
        try {
            immutable.get("key").add(99);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    /* ---------------------------------------------------------------------- */
    /* cloneMapOfMaps(..)                                                       */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testCloneMapOfMapsMutableCopy() {
        Map<String, Map<Integer, String>> original = new HashMap<>();
        Map<Integer, String> inner = new HashMap<>();
        inner.put(1, "one");
        original.put("outer", inner);

        Map<String, Map<Integer, String>> clone = MapUtilities.cloneMapOfMaps(original, false);

        assertNotSame(original, clone);
        assertNotSame(inner, clone.get("outer"));

        // Mutate clone, original unchanged
        clone.get("outer").put(2, "two");
        assertFalse(original.get("outer").containsKey(2));
    }

    @Test
    public void testCloneMapOfMapsImmutableCopy() {
        Map<String, Map<Integer, String>> original = new HashMap<>();
        Map<Integer, String> inner = new HashMap<>();
        inner.put(5, "five");
        original.put("i", inner);

        Map<String, Map<Integer, String>> immutable = MapUtilities.cloneMapOfMaps(original, true);

        // Outer map unmodifiable
        try {
            immutable.put("new", new HashMap<>());
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }

        // Inner map unmodifiable
        try {
            immutable.get("i").put(6, "six");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    /* ---------------------------------------------------------------------- */
    /* mapToString(..)                                                          */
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
    public void testMapToStringHandlesSelfReference() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("self", map);
        map.put("key", "value");
        assertEquals("{self=(this Map), key=value}", MapUtilities.mapToString(map));
    }

    @Test
    public void testMapToStringHandlesKeyEqualToMap() {
        Map<Object, String> map = new LinkedHashMap<>();
        map.put(map, "value");
        assertEquals("{(this Map)=value}", MapUtilities.mapToString(map));
    }

    /* ---------------------------------------------------------------------- */
    /* mapOf(..)                                                                */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testMapOfWithNoArgumentsReturnsEmptyUnmodifiableMap() {
        Map<?, ?> result = MapUtilities.mapOf();
        assertTrue(result.isEmpty());
        try {
            result.put("x", "y");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testMapOfCreatesImmutableMapWithPairs() {
        Map<String, Integer> map = MapUtilities.mapOf("one", 1, "two", 2);
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        // Verify immutability
        try {
            map.put("three", 3);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMapOfThrowsWhenOddNumberOfArguments() {
        MapUtilities.mapOf("onlyKey");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMapOfThrowsWhenTooManyEntries() {
        // 11 entries = 22 arguments, exceeding MAX_ENTRIES (10)
        Object[] args = new Object[22];
        for (int i = 0; i < 22; i++) {
            args[i] = "k" + i;
        }
        MapUtilities.mapOf(args);
    }

    /* ---------------------------------------------------------------------- */
    /* mapOfEntries(..)                                                         */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testMapOfEntriesCreatesImmutableMap() {
        Map.Entry<String, Integer> e1 = new SimpleEntry<>("a", 1);
        Map.Entry<String, Integer> e2 = new SimpleEntry<>("b", 2);
        Map<String, Integer> map = MapUtilities.mapOfEntries(e1, e2);
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(2), map.get("b"));
        try {
            map.remove("a");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test(expected = NullPointerException.class)
    public void testMapOfEntriesThrowsWhenEntryIsNull() {
        MapUtilities.mapOfEntries((Map.Entry<?, ?>) null);
    }

    @Test
    public void testMapOfEntriesWithNoEntriesReturnsEmptyUnmodifiableMap() {
        Map<String, String> empty = MapUtilities.mapOfEntries();
        assertTrue(empty.isEmpty());
        try {
            empty.put("x", "y");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    /* ---------------------------------------------------------------------- */
    /* getMapStructureString(..)                                                */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetMapStructureStringWithPlainMap() {
        Map<String, Integer> map = new HashMap<>();
        String structure = MapUtilities.getMapStructureString(map);
        // For a plain HashMap we expect just its class name
        assertThat(structure, containsString("HashMap"));
    }

    @Test
    public void testGetMapStructureStringWithNull() {
        assertEquals("null", MapUtilities.getMapStructureString(null));
    }

    /* ---------------------------------------------------------------------- */
    /* detectMapOrdering(..)                                                    */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testDetectMapOrderingNullReturnsUnordered() {
        String ordering = MapUtilities.detectMapOrdering(null);
        assertEquals(CompactMap.UNORDERED, ordering);
    }

    @Test
    public void testDetectMapOrderingWithLinkedHashMapIsInsertion() {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("x", "y");
        String ordering = MapUtilities.detectMapOrdering(map);
        assertEquals(CompactMap.INSERTION, ordering);
    }

    @Test
    public void testDetectMapOrderingWithEnumMapIsInsertion() {
        EnumMap<TestEnum, String> map = new EnumMap<>(TestEnum.class);
        map.put(TestEnum.A, "a");
        String ordering = MapUtilities.detectMapOrdering(map);
        assertEquals(CompactMap.INSERTION, ordering);
    }

    @Test
    public void testDetectMapOrderingWithTreeMapIsSorted() {
        Map<Integer, String> map = new TreeMap<>();
        map.put(2, "b");
        map.put(1, "a");
        String ordering = MapUtilities.detectMapOrdering(map);
        assertEquals(CompactMap.SORTED, ordering);
    }

    @Test
    public void testDetectMapOrderingPrefersCompactMapOrdering() {
        // Simulate a CompactMap by creating a subclass that overrides getOrdering()
        CompactMap<String, String> compact = new CompactMap<String, String>(CompactMap.INSERTION) {
            @Override public String getOrdering() { return CompactMap.REVERSE; }
            @Override public LogicalValueType getLogicalValueType() { return LogicalValueType.MAP; }
            @Override public Object getWrappedMap() { return new HashMap<>(); } // not used in this path
        };
        String ordering = MapUtilities.detectMapOrdering(compact);
        assertEquals(CompactMap.REVERSE, ordering);
    }

    /* ---------------------------------------------------------------------- */
    /* Helper enum for EnumMap tests                                           */
    /* ---------------------------------------------------------------------- */
    private enum TestEnum { A, B, C }
}
