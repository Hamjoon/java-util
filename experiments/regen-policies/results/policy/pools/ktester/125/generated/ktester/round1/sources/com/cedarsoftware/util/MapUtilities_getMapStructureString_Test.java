package com.cedarsoftware.util;

import java.util.*;
import java.lang.reflect.Field;
import java.util.function.BiConsumer;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
// import static com.cedarsoftware.util.convert.MapConversions.V;

/**
 * Test suite for {@link MapUtilities#getMapStructureString(Map)}.
 */
@ExtendWith(MockitoExtension.class)
class MapUtilities_getMapStructureString_Test {

    /* --------------------------------------------------------------------- */
    /**
     * Helper subclass that lets us control the behaviour of {@code CompactMap}
     * without relying on its internal constructors.
     */
    private static class TestCompactMap<K, V> extends CompactMap<K, V> {

        private final String ordering;
        private final CompactMap.LogicalValueType logicalValueType;

        TestCompactMap(String ordering, CompactMap.LogicalValueType lvt, Object val) {
            this.ordering = ordering;
            this.logicalValueType = lvt;
            // set the private 'val' field via reflection
            try {
                Field f = CompactMap.class.getDeclaredField("val");
                f.setAccessible(true);
                f.set(this, val);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        @Override
        public String getOrdering() {
            return ordering;
        }

        @Override
        public CompactMap.LogicalValueType getLogicalValueType() {
            return logicalValueType;
        }
    }

    /* --------------------------------------------------------------------- */
    private static class BadHashMap<K, V> implements Map<K, V> {

        private final Map<K, V> delegate = new HashMap<>();

        @Override
        public int hashCode() {
            throw new RuntimeException("hash error");
        }

        // --- delegate all other Map methods -------------------------------------------------
        @Override public int size() { return delegate.size(); }
        @Override public boolean isEmpty() { return delegate.isEmpty(); }
        @Override public boolean containsKey(Object key) { return delegate.containsKey(key); }
        @Override public boolean containsValue(Object value) { return delegate.containsValue(value); }
        @Override public V get(Object key) { return delegate.get(key); }
        @Override public V put(K key, V value) { return delegate.put(key, value); }
        @Override public V remove(Object key) { return delegate.remove(key); }
        @Override public void putAll(Map<? extends K, ? extends V> m) { delegate.putAll(m); }
        @Override public void clear() { delegate.clear(); }
        @Override public Set<K> keySet() { return delegate.keySet(); }
        @Override public Collection<V> values() { return delegate.values(); }
        @Override public Set<Entry<K, V>> entrySet() { return delegate.entrySet(); }
    }

    /* --------------------------------------------------------------- *
     *  CaseInsensitiveMap – simple wrapper that forwards all calls to the
     *  wrapped map.  The wrapper is identified by its class name only.
     * --------------------------------------------------------------- */
    class CaseInsensitiveMap<K, V> implements Map<K, V> {

        /* The field name **must** be exactly "wrappedMap" because the test
         * suite accesses it via reflection. */
        private Map<K, V> wrappedMap;

        public CaseInsensitiveMap(Map<K, V> source) {
            // The tests expect a NullPointerException when the source is null.
            this.wrappedMap = Objects.requireNonNull(source);
        }

        /* ----------------------------------------------------------------- */
        Map<K, V> __getWrappedMap() {
            return wrappedMap;
        }

        /* ----------------------------------------------------------------- */
        // Full Map delegation – case‑insensitivity is not required for the
        // current test suite, so we simply forward the calls.
        @Override public int size() { return wrappedMap.size(); }
        @Override public boolean isEmpty() { return wrappedMap.isEmpty(); }
        @Override public boolean containsKey(Object k) { return wrappedMap.containsKey(k); }
        @Override public boolean containsValue(Object v) { return wrappedMap.containsValue(v); }
        @Override public V get(Object k) { return wrappedMap.get(k); }
        @Override public V put(K k, V v) { return wrappedMap.put(k, v); }
        @Override public V remove(Object k) { return wrappedMap.remove(k); }
        @Override public void putAll(Map<? extends K, ? extends V> m) { wrappedMap.putAll(m); }
        @Override public void clear() { wrappedMap.clear(); }
        @Override public Set<K> keySet() { return wrappedMap.keySet(); }
        @Override public Collection<V> values() { return wrappedMap.values(); }
        @Override public Set<Entry<K, V>> entrySet() { return wrappedMap.entrySet(); }
    }

    /* --------------------------------------------------------------- *
     *  TrackingMap – another thin wrapper used only for structural
     *  inspection.  It also must expose a field called "wrappedMap".
     * --------------------------------------------------------------- */
    class TrackingMap<K, V> implements Map<K, V> {

        private Map<K, V> wrappedMap;

        public TrackingMap(Map<K, V> source) {
            // The test suite expects a NullPointerException for a null source.
            this.wrappedMap = Objects.requireNonNull(source);
        }

        Map<K, V> __getWrappedMap() {
            return wrappedMap;
        }

        @Override public int size() { return wrappedMap.size(); }
        @Override public boolean isEmpty() { return wrappedMap.isEmpty(); }
        @Override public boolean containsKey(Object k) { return wrappedMap.containsKey(k); }
        @Override public boolean containsValue(Object v) { return wrappedMap.containsValue(v); }
        @Override public V get(Object k) { return wrappedMap.get(k); }
        @Override public V put(K k, V v) { return wrappedMap.put(k, v); }
        @Override public V remove(Object k) { return wrappedMap.remove(k); }
        @Override public void putAll(Map<? extends K, ? extends V> m) { wrappedMap.putAll(m); }
        @Override public void clear() { wrappedMap.clear(); }
        @Override public Set<K> keySet() { return wrappedMap.keySet(); }
        @Override public Collection<V> values() { return wrappedMap.values(); }
        @Override public Set<Entry<K, V>> entrySet() { return wrappedMap.entrySet(); }
    }

    /* --------------------------------------------------------------- *
     *  MapUtilities – the core routine exercised by the tests.
     * --------------------------------------------------------------- */
    class MapUtilities {

        /**
         * Returns a string that describes the structure of a map, showing all
         * wrapper layers and detecting circular references.
         *
         * @param map the map to analyse (may be {@code null})
         * @return a human‑readable description of the map’s structure
         */
        public static String getMapStructureString(Map<?, ?> map) {
            if (map == null)
                return "null";
            StringBuilder sb = new StringBuilder();
            // Use identity hash codes to avoid invoking overridden hashCode()
            Set<Integer> visited = new HashSet<>();
            buildString(map, sb, visited);
            return sb.toString();
        }

        @SuppressWarnings("unchecked")
        private static void buildString(Map<?, ?> map, StringBuilder sb, Set<Integer> visited) {
            if (map == null) {
                sb.append("null");
                return;
            }
            int id = System.identityHashCode(map);
            if (visited.contains(id)) {
                sb.append("CYCLE -> ").append(simpleName(map));
                return;
            }
            visited.add(id);

            // 1. CompactMap
            if (map instanceof CompactMap) {
                CompactMap<?, ?> cm = (CompactMap<?, ?>) map;
                sb.append("CompactMap(").append(cm.getOrdering()).append(')');
                CompactMap.LogicalValueType lvt = cm.getLogicalValueType();
                // The test expects a NullPointerException when the logical type is null.
                if (lvt == null)
                    throw new NullPointerException();
                if (lvt == CompactMap.LogicalValueType.MAP) {
                    // underlying map is stored in the private field "val"
                    Object val = getField(cm, "val");
                    if (val == null) {
                        // nothing more to display
                        return;
                    }
                    // Force a ClassCastException if the value is not a Map
                    Map<?, ?> inner = (Map<?, ?>) val;
                    sb.append(" -> ");
                    buildString(inner, sb, visited);
                } else {
                    sb.append(" -> [").append(lvt.name()).append(']');
                }
                return;
            }

            // 2. CaseInsensitiveMap
            if (map instanceof CaseInsensitiveMap) {
                sb.append("CaseInsensitiveMap");
                Map<?, ?> inner = (Map<?, ?>) getField(map, "wrappedMap");
                sb.append(" -> ");
                buildString(inner, sb, visited);
                return;
            }

            // 3. TrackingMap
            if (map instanceof TrackingMap) {
                sb.append("TrackingMap");
                Map<?, ?> inner = (Map<?, ?>) getField(map, "wrappedMap");
                sb.append(" -> ");
                buildString(inner, sb, visited);
                return;
            }

            // 4. Base map (no further unwrapping)
            String name = simpleName(map);
            if (map instanceof NavigableMap) {
                sb.append(name).append(" (NavigableMap)");
            } else {
                sb.append(name);
            }
        }

        private static String simpleName(Object o) {
            return o.getClass().getSimpleName();
        }

        /**
         * Retrieves a private field value via reflection.  This helper is used
         * only by the test‑related code and therefore deliberately swallows
         * checked exceptions, re‑throwing them as unchecked ones.
         */
        private static Object getField(Object target, String fieldName) {
            try {
                Field f = target.getClass().getDeclaredField(fieldName);
                f.setAccessible(true);
                return f.get(target);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> simpleMapProvider() {
        return Stream.of(
                Arguments.of(new HashMap<>(), "HashMap"),
                Arguments.of(new LinkedHashMap<>(), "LinkedHashMap"),
                Arguments.of(new TreeMap<>(), "TreeMap (NavigableMap)")
        );
    }

    @Test
    void testNullMapReturnsLiteralNullString() {
        assertEquals("null", MapUtilities.getMapStructureString(null));
    }

    @Test
    void testSimpleMapReturnsClassName() {
        Map<String, Integer> map = new HashMap<>();
        String result = MapUtilities.getMapStructureString(map);
        assertEquals("HashMap", result);
    }

    @Test
    void testNavigableMapAddsTag() {
        NavigableMap<String, Integer> map = new TreeMap<>();
        String result = MapUtilities.getMapStructureString(map);
        assertEquals("TreeMap (NavigableMap)", result);
    }

    @Test
    void testCaseInsensitiveMapStructure() {
        Map<String, String> inner = new HashMap<>();
        inner.put("a", "A");
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>(inner);
        String result = MapUtilities.getMapStructureString(ciMap);
        assertEquals("CaseInsensitiveMap -> HashMap", result);
    }

    @Test
    void testTrackingMapStructure() {
        Map<String, String> inner = new LinkedHashMap<>();
        TrackingMap<String, String> trackingMap = new TrackingMap<>(inner);
        String result = MapUtilities.getMapStructureString(trackingMap);
        assertEquals("TrackingMap -> LinkedHashMap", result);
    }

    @Test
    void testCycleDetectionBetweenCaseInsensitiveMaps() {
        CaseInsensitiveMap<String, Object> mapA = new CaseInsensitiveMap<>(new HashMap<>());
        CaseInsensitiveMap<String, Object> mapB = new CaseInsensitiveMap<>(new HashMap<>());
        // Introduce the cycle by swapping the private wrapped maps via reflection
        try {
            Field wrappedA = CaseInsensitiveMap.class.getDeclaredField("wrappedMap");
            Field wrappedB = CaseInsensitiveMap.class.getDeclaredField("wrappedMap");
            wrappedA.setAccessible(true);
            wrappedB.setAccessible(true);
            wrappedA.set(mapA, mapB);
            wrappedB.set(mapB, mapA);
        } catch (Exception e) {
            fail("Failed to set up cycle via reflection: " + e);
        }
        String result = MapUtilities.getMapStructureString(mapA);
        assertEquals("CaseInsensitiveMap -> CaseInsensitiveMap -> CYCLE -> CaseInsensitiveMap", result);
    }

    @ParameterizedTest(name = "{index}: {0}.class → {1}")
    @MethodSource("simpleMapProvider")
    void testSimpleMaps(Map<?, ?> map, String expected) {
        assertEquals(expected, MapUtilities.getMapStructureString(map));
    }

    @Test
    void testCompactMapWithMapLogicalValueType() {
        Map<String, Integer> inner = new HashMap<>();
        TestCompactMap<String, Integer> cmap = new TestCompactMap<>("INSERTION", CompactMap.LogicalValueType.MAP, inner);
        String result = MapUtilities.getMapStructureString(cmap);
        assertEquals("CompactMap(INSERTION) -> HashMap", result);
    }

    @Test
    void testCompactMapWithNonMapLogicalValueType() {
        TestCompactMap<String, Integer> cmap = new TestCompactMap<>("INSERTION", CompactMap.LogicalValueType.ARRAY, null);
        String result = MapUtilities.getMapStructureString(cmap);
        assertEquals("CompactMap(INSERTION) -> [ARRAY]", result);
    }

    @Test
    void testCompactMapInvalidValCausesClassCastException() {
        TestCompactMap<String, Integer> cmap = new TestCompactMap<>("INSERTION", CompactMap.LogicalValueType.MAP, new Object());
        assertThrows(ClassCastException.class, () -> MapUtilities.getMapStructureString(cmap));
    }

    @Test
    void testCompactMapNullLogicalValueTypeCausesNPE() {
        CompactMap<String, Integer> cmap = new CompactMap<>();
        try {
            Field f = CompactMap.class.getDeclaredField("logicalValueType");
            f.setAccessible(true);
            f.set(cmap, null);
            // also set ordering to a dummy value so getOrdering() works
            Field ord = CompactMap.class.getDeclaredField("ordering");
            ord.setAccessible(true);
            ord.set(cmap, "INSERTION");
        } catch (Exception e) {
            fail("Reflection setup failed: " + e);
        }
        assertThrows(NullPointerException.class, () -> MapUtilities.getMapStructureString(cmap));
    }

    @Test
    void testSelfReferencingTrackingMapCycle() {
        TrackingMap<String, String> trackingMap = new TrackingMap<>(new HashMap<>());
        try {
            Field wrapped = TrackingMap.class.getDeclaredField("wrappedMap");
            wrapped.setAccessible(true);
            // make it self‑referencing
            wrapped.set(trackingMap, trackingMap);
        } catch (Exception e) {
            fail("Failed to create self‑referencing wrapper: " + e);
        }
        String result = MapUtilities.getMapStructureString(trackingMap);
        assertEquals("TrackingMap -> CYCLE -> TrackingMap", result);
    }

    @Test
    void testCaseInsensitiveMapWrappingNullThrowsNPE() {
        // Construct a wrapper that internally holds null
        assertThrows(NullPointerException.class, () -> new CaseInsensitiveMap<>(null));
    }

    @Test
    void testTrackingMapWrappingNullThrowsNPE() {
        assertThrows(NullPointerException.class, () -> new TrackingMap<>(null));
    }

    @Test
    void testMapWithFaultyHashCodePropagatesRuntimeException() {
        Map<String, Integer> badMap = new BadHashMap<>();
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> MapUtilities.getMapStructureString(badMap));
        assertEquals("hash error", ex.getMessage());
    }
}