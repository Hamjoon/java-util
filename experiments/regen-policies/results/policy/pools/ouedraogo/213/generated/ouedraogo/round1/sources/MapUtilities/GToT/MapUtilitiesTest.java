package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class MapUtilitiesTest {

    /* -------------------------------------------------------
     *  Public method signatures extracted from MapUtilities
     * -------------------------------------------------------
     *  <T> T get(Map<?, T> map, Object key, T def)
     *  <T extends Throwable> Object getOrThrow(Map<?, ?> map, Object key, T throwable) throws T
     *  boolean isEmpty(Map map)
     *  <T> Map<Class<?>, Set<T>> dupe(Map<Class<?>, Set<T>> other, boolean unmodifiable)
     *  <T, V> Map<T, Set<V>> cloneMapOfSets(Map<T, Set<V>> original, boolean immutable)
     *  <T, U, V> Map<T, Map<U, V>> cloneMapOfMaps(Map<T, Map<U, V>> original, boolean immutable)
     *  <K, V> String mapToString(Map<K, V> map)
     *  <K, V> Map<K, V> mapOf(Object... keyValues)
     *  <K, V> Map<K, V> mapOfEntries(Map.Entry<K, V>... entries)
     */

    /* ------------------------------- *
     *  Basic functionality tests
     * ------------------------------- */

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
        Integer result = MapUtilities.get(map, "missing", 99);
        assertEquals(Integer.valueOf(99), result);
    }

    @Test
    public void testGetNullValueReturnsDefault() {
        Map<String, String> map = new HashMap<>();
        map.put("key", null);
        String result = MapUtilities.get(map, "key", "def");
        assertEquals("def", result);
    }

    @Test
    public void testIsEmptyNullMap() {
        assertTrue(MapUtilities.isEmpty(null));
    }

    @Test
    public void testIsEmptyEmptyMap() {
        assertTrue(MapUtilities.isEmpty(new HashMap<>()));
    }

    @Test
    public void testIsEmptyNonEmptyMap() {
        Map<String, String> map = new HashMap<>();
        map.put("a", "b");
        assertFalse(MapUtilities.isEmpty(map));
    }

    @Test
    public void testMapToStringEmpty() {
        assertEquals("{}", MapUtilities.mapToString(new HashMap<>()));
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
        map.put(map, map); // self‑reference both as key and value
        assertEquals("{(this Map)=(this Map)}", MapUtilities.mapToString(map));
    }

    @Test
    public void testGetOrThrowKeyPresent() throws Throwable {
        Map<String, Integer> map = new HashMap<>();
        map.put("x", 42);
        Object result = MapUtilities.getOrThrow(map, "x", new IllegalStateException("missing"));
        assertEquals(42, result);
    }

    @Test
    public void testGetOrThrowKeyPresentNullValue() throws Throwable {
        Map<String, String> map = new HashMap<>();
        map.put("k", null);
        Object result = MapUtilities.getOrThrow(map, "k", new IllegalStateException("missing"));
        assertNull(result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetOrThrowKeyAbsentThrowsProvidedException() throws Throwable {
        Map<String, String> map = new HashMap<>();
        MapUtilities.getOrThrow(map, "nope", new IllegalArgumentException("not found"));
    }

    @Test(expected = NullPointerException.class)
    public void testGetOrThrowNullMap() throws Throwable {
        MapUtilities.getOrThrow(null, "any", new IllegalStateException("boom"));
    }

    @Test(expected = NullPointerException.class)
    public void testGetOrThrowNullThrowable() throws Throwable {
        MapUtilities.getOrThrow(new HashMap<>(), "any", null);
    }

    /* -------------------------- *
     *  Edge‑case & exception tests
     * -------------------------- */

    @Test
    public void testMapOfEmpty() {
        Map<Object, Object> result = MapUtilities.mapOf();
        assertTrue(result.isEmpty());
        // ensure immutability
        try {
            result.put("a", "b");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testMapOfSinglePair() {
        Map<String, Integer> result = MapUtilities.mapOf("one", 1);
        assertEquals(1, (int) result.get("one"));
        // immutability check
        try {
            result.put("two", 2);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMapOfOddNumberOfArguments() {
        MapUtilities.mapOf("keyOnly");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMapOfTooManyEntries() {
        // 11 entries => 22 arguments, exceeds MAX_ENTRIES (10)
        Object[] args = new Object[22];
        for (int i = 0; i < 22; i++) {
            args[i] = "k" + i;
        }
        MapUtilities.mapOf(args);
    }

    @Test
    public void testMapOfAllowsNullKeyAndValue() {
        // The implementation does not guard against nulls, so this succeeds.
        Map<String, String> result = MapUtilities.mapOf(null, "value", "key", null);
        assertTrue(result.containsKey(null));
        assertTrue(result.containsValue(null));
    }

    @Test
    public void testMapOfEntriesEmpty() {
        Map<Object, Object> result = MapUtilities.mapOfEntries();
        assertTrue(result.isEmpty());
    }

    @Test
    public void testMapOfEntriesSimple() {
        Map.Entry<String, Integer> e1 = new AbstractMap.SimpleEntry<>("a", 1);
        Map.Entry<String, Integer> e2 = new AbstractMap.SimpleEntry<>("b", 2);
        Map<String, Integer> result = MapUtilities.mapOfEntries(e1, e2);
        assertEquals(Integer.valueOf(1), result.get("a"));
        assertEquals(Integer.valueOf(2), result.get("b"));
        // immutability check
        try {
            result.put("c", 3);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test(expected = NullPointerException.class)
    public void testMapOfEntriesNullArray() {
        MapUtilities.mapOfEntries((Map.Entry<?, ?>[]) null);
    }

    @Test(expected = NullPointerException.class)
    public void testMapOfEntriesContainsNullEntry() {
        Map.Entry<String, Integer> e1 = new AbstractMap.SimpleEntry<>("a", 1);
        MapUtilities.mapOfEntries(e1, null);
    }

    @Test
    public void testDupeMutableCopy() {
        Set<String> set = new HashSet<>(Arrays.asList("x", "y"));
        Map<Class<?>, Set<String>> original = new HashMap<>();
        original.put(String.class, set);

        Map<Class<?>, Set<String>> copy = MapUtilities.dupe(original, false);

        // Modifying the original set must NOT affect the copy
        set.add("z");
        assertFalse(copy.get(String.class).contains("z"));

        // Modifying the copy's set must NOT affect the original
        copy.get(String.class).add("w");
        assertFalse(original.get(String.class).contains("w"));
    }

    @Test
    public void testDupeUnmodifiableCopy() {
        Set<Integer> set = new HashSet<>(Arrays.asList(1, 2));
        Map<Class<?>, Set<Integer>> original = new HashMap<>();
        original.put(Integer.class, set);

        Map<Class<?>, Set<Integer>> copy = MapUtilities.dupe(original, true);

        // The outer map must be unmodifiable
        try {
            copy.put(Double.class, new HashSet<>());
            fail("Expected UnsupportedOperationException for outer map");
        } catch (UnsupportedOperationException ignored) {}

        // The inner set must be unmodifiable
        try {
            copy.get(Integer.class).add(3);
            fail("Expected UnsupportedOperationException for inner set");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testCloneMapOfSetsMutable() {
        Set<String> s1 = new HashSet<>(Arrays.asList("a"));
        Set<String> s2 = new HashSet<>(Arrays.asList("b"));
        Map<String, Set<String>> original = new HashMap<>();
        original.put("first", s1);
        original.put("second", s2);

        Map<String, Set<String>> clone = MapUtilities.cloneMapOfSets(original, false);

        // Mutating original set does not affect clone
        s1.add("c");
        assertFalse(clone.get("first").contains("c"));

        // Mutating clone set does not affect original
        clone.get("second").add("d");
        assertFalse(original.get("second").contains("d"));
    }

    @Test
    public void testCloneMapOfSetsImmutable() {
        Set<Integer> s = new HashSet<>(Arrays.asList(1, 2));
        Map<String, Set<Integer>> original = new HashMap<>();
        original.put("nums", s);

        Map<String, Set<Integer>> clone = MapUtilities.cloneMapOfSets(original, true);

        // Outer map unmodifiable
        try {
            clone.put("other", new HashSet<>());
            fail("Expected UnsupportedOperationException on outer map");
        } catch (UnsupportedOperationException ignored) {}

        // Inner set unmodifiable
        try {
            clone.get("nums").add(3);
            fail("Expected UnsupportedOperationException on inner set");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testCloneMapOfMapsMutable() {
        Map<String, Integer> inner1 = new HashMap<>();
        inner1.put("a", 1);
        Map<String, Integer> inner2 = new HashMap<>();
        inner2.put("b", 2);
        Map<String, Map<String, Integer>> original = new HashMap<>();
        original.put("first", inner1);
        original.put("second", inner2);

        Map<String, Map<String, Integer>> clone = MapUtilities.cloneMapOfMaps(original, false);

        // Changing original inner map does not affect clone
        inner1.put("c", 3);
        assertFalse(clone.get("first").containsKey("c"));

        // Changing clone inner map does not affect original
        clone.get("second").put("d", 4);
        assertFalse(original.get("second").containsKey("d"));
    }

    @Test
    public void testCloneMapOfMapsImmutable() {
        Map<String, Integer> inner = new HashMap<>();
        inner.put("x", 10);
        Map<String, Map<String, Integer>> original = new HashMap<>();
        original.put("map", inner);

        Map<String, Map<String, Integer>> clone = MapUtilities.cloneMapOfMaps(original, true);

        // Outer map immutable
        try {
            clone.put("new", new HashMap<>());
            fail("Expected UnsupportedOperationException on outer map");
        } catch (UnsupportedOperationException ignored) {}

        // Inner map immutable
        try {
            clone.get("map").put("y", 20);
            fail("Expected UnsupportedOperationException on inner map");
        } catch (UnsupportedOperationException ignored) {}
    }

    /* -------------------------------------------------
     *  Tests for package‑private helper methods (same package)
     * ------------------------------------------------- */

    @Test
    public void testDetectMapOrderingWithCompactMap() {
        // We cannot instantiate CompactMap directly (no public constructor in this context),
        // but we can verify that a plain LinkedHashMap yields INSERTION ordering.
        Map<String, Integer> linked = new LinkedHashMap<>();
        linked.put("a", 1);
        linked.put("b", 2);
        String ordering = MapUtilities.detectMapOrdering(linked);
        assertEquals(CompactMap.INSERTION, ordering);
    }

    @Test
    public void testDetectMapOrderingWithSortedMap() {
        Map<String, Integer> tree = new TreeMap<>();
        tree.put("b", 2);
        tree.put("a", 1);
        String ordering = MapUtilities.detectMapOrdering(tree);
        assertEquals(CompactMap.SORTED, ordering);
    }

    @Test
    public void testDetectMapOrderingNullMap() {
        assertEquals(CompactMap.UNORDERED, MapUtilities.detectMapOrdering(null));
    }

    @Test
    public void testGetMapStructureStringSimple() {
        Map<String, Integer> map = new HashMap<>();
        String structure = MapUtilities.getMapStructureString(map);
        // For a plain HashMap we expect just the class name
        assertThat(structure, containsString("HashMap"));
    }

    @Test
    public void testGetMapStructureStringDetectCycle() {
        // Construct a tiny cycle using a custom Map implementation that returns itself as the wrapped map.
        // Since we cannot create real CompactMap/CaseInsensitiveMap instances without library code,
        // we mimic the detection logic by creating a map that implements TrackingMap with a
        // getWrappedMap() that returns the same instance.
        class SelfWrappingMap extends HashMap<Object, Object> implements TrackingMap<Object, Object> {
            @Override public Map<Object, Object> getWrappedMap() { return this; }
        }
        Map<Object, Object> cyc = new SelfWrappingMap();
        String structure = MapUtilities.getMapStructureString(cyc);
        // The method should detect a cycle and include the "CYCLE" marker.
        assertThat(structure, containsString("CYCLE"));
    }

    /* -------------------------------------------------
     *  Helper interface stubs (only needed for compile)
     * ------------------------------------------------- */

    // Minimal stub definitions to allow compilation of the cycle‑detection test.
    // In the real library these are proper classes; here we only need the methods used above.
    interface TrackingMap<K, V> {
        Map<K, V> getWrappedMap();
    }

    // Stub for CompactMap used only for constant references in ordering tests.
    static class CompactMap<K, V> {
        static final String UNORDERED = "UNORDERED";
        static final String INSERTION = "INSERTION";
        static final String SORTED = "SORTED";
        static final String REVERSE = "REVERSE";

        enum LogicalValueType { MAP, LIST, SET, SINGLE, EMPTY}
        enum Ordering { UNORDERED, INSERTION, SORTED, REVERSE }

        // The real class has many methods; we only need the ones referenced.
        Ordering getOrdering() { return Ordering.UNORDERED; }
        LogicalValueType getLogicalValueType() { return LogicalValueType.EMPTY; }
        Object val; // package‑private in real class
    }

    // Stub for CaseInsensitiveMap – only used for compile‑time type reference.
    static class CaseInsensitiveMap<K, V> implements Map<K, V> {
        private final Map<K, V> wrapped = new HashMap<>();
        Map<K, V> getWrappedMap() { return wrapped; }
        // Implement Map methods by delegating to 'wrapped' (minimal set for compilation)
        public int size() { return wrapped.size(); }
        public boolean isEmpty() { return wrapped.isEmpty(); }
        public boolean containsKey(Object key) { return wrapped.containsKey(key); }
        public boolean containsValue(Object value) { return wrapped.containsValue(value); }
        public V get(Object key) { return wrapped.get(key); }
        public V put(K key, V value) { return wrapped.put(key, value); }
        public V remove(Object key) { return wrapped.remove(key); }
        public void putAll(Map<? extends K, ? extends V> m) { wrapped.putAll(m); }
        public void clear() { wrapped.clear(); }
        public Set<K> keySet() { return wrapped.keySet(); }
        public Collection<V> values() { return wrapped.values(); }
        public Set<Entry<K, V>> entrySet() { return wrapped.entrySet(); }
        public boolean equals(Object o) { return wrapped.equals(o); }
        public int hashCode() { return wrapped.hashCode(); }
    }
}
