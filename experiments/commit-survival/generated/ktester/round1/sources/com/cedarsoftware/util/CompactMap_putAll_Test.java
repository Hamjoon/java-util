package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.AbstractMap;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CompactMap_putAll_Test {

    private CompactMap<String, Integer> map;

    /**
     * Sentinel object used for the empty map state.
     */
    protected static final Object EMPTY_MAP = new Object();

    /**
     * import java.util.Set;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import org.junit.jupiter.params.provider.MethodSource;
     * import static com.cedarsoftware.util.convert.MapConversions.V;
     * import java.util.AbstractMap;
     * import java.util.Collection;
     * import org.junit.jupiter.params.provider.MethodSource
     * import java.util.function.BiFunction;
     * import org.junit.jupiter.api.Test;
     * import org.junit.jupiter.params.provider.Arguments;
     * import java.util.LinkedHashMap;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import java.util.stream.Stream;
     * import java.util.Map;
     * import java.lang.reflect.Field;
     * import java.util.Collections;
     * import org.junit.jupiter.api.*;
     * import java.util.HashMap;
     * import org.junit.jupiter.api.AfterEach;
     *  The single field that holds the map’s internal representation.
     */
    protected Object val = EMPTY_MAP;

    private static class CompactMapEntry<K, V> {

        final K key;

        V value;

        CompactMapEntry(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

    /**
     * Concrete subclass that lets the test control {@code compactSize()} and the concrete {@code Map} used.
     */
    private static final class TestCompactMap<K, V> extends CompactMap<K, V> {

        private final int compactSize;

        TestCompactMap(int compactSize) {
            if (compactSize < 2) {
                throw new IllegalArgumentException("compactSize must be >= 2");
            }
            this.compactSize = compactSize;
        }

        @Override
        protected int compactSize() {
            return compactSize;
        }

        @Override
        protected Map<K, V> getNewMap() {
            return new HashMap<>();
        }

        @Override
        protected Map<K, V> getNewMap(int size) {
            return new HashMap<>(size);
        }
    }

    /**
     * Simple {@code Map} implementation that throws from {@code size()}.
     */
    private static class SizeThrowingMap<K, V> extends AbstractMap<K, V> {

        @Override
        public Set<Entry<K, V>> entrySet() {
            return Collections.emptySet();
        }

        @Override
        public int size() {
            throw new IllegalStateException("size() is not allowed");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a compactSize of 2 so that a map with 3 entries forces the "Map" branch,
        // while a map with 2 entries stays in the array‑based branch.
        map = new TestCompactMap<>(2);
    }

    @AfterEach
    void teardownAfterEach() {
        map.clear();
    }

    /**
     * Helper that returns the current value of the private {@code val} field.
     */
    private static Object getInternalVal(CompactMap<?, ?> cm) throws Exception {
        Field f = CompactMap.class.getDeclaredField("val");
        f.setAccessible(true);
        return f.get(cm);
    }

    private static Stream<Arguments> smallAndLargeMaps() {
        Map<String, Integer> small = new LinkedHashMap<>();
        small.put("a", 1);
        // size == compactSize (2)
        small.put("b", 2);
        Map<String, Integer> large = new LinkedHashMap<>();
        large.put("x", 10);
        large.put("y", 20);
        // size == 3 > compactSize (2)
        large.put("z", 30);
        return Stream.of(Arguments.of(small, true), Arguments.of(large, false));
    }

    /**
     * The size at which the internal representation switches from an Object[]
     * to a delegated {@link Map}.  Sub‑classes must return a value >= 2.
     */
    protected int compactSize() {
        // default – real subclasses override this.
        return 80;
    }

    /**
     * Provides a new {@link Map} instance for the delegated‑map branch.
     */
//     protected Map<K, V> getNewMap() {
//         return new HashMap<>();
//     }

    /**
     * Provides a new {@link Map} instance with an initial capacity.
     */
//     protected Map<K, V> getNewMap(int size) {
//         return new HashMap<>(size);
//     }

    /**
     * @return true if the internal representation is a delegated Map.
     */
    private boolean usingMap() {
        return val instanceof Map;
    }

    /**
     * @return the internal Object[] representation (or null).
     */
    private Object[] asArray() {
        return (val instanceof Object[]) ? (Object[]) val : null;
    }

    /**
     * Returns a shallow copy of the map’s contents.  Used internally by {@link #putAll}
     * when the source is also a {@code CompactMap}.
     */
//     private Map<K, V> getCopy() {
//         if (val == EMPTY_MAP)
//             return Collections.emptyMap();
//         if (usingMap())
//             return new HashMap<>((Map<K, V>) val);
//         if (val instanceof CompactMapEntry) {
//             CompactMapEntry<K, V> e = (CompactMapEntry<K, V>) val;
//             Map<K, V> m = new HashMap<>(1);
//             m.put(e.key, e.value);
//             return m;
//         }
//         if (val instanceof Object[]) {
//             Object[] a = (Object[]) val;
//             Map<K, V> m = new HashMap<>(a.length / 2);
//             for (int i = 0; i < a.length; i += 2) {
//                 @SuppressWarnings("unchecked")
//                 K k = (K) a[i];
//                 @SuppressWarnings("unchecked")
//                 V v = (V) a[i + 1];
//                 m.put(k, v);
//             }
//             return m;
//         }
//         // Single value case.
//         Map<K, V> m = new HashMap<>(1);
//         m.put(getSingleValueKey(), (V) val);
//         return m;
//     }

    /**
     * The key that, when used as the sole entry, allows the map to store only the value.
     * Sub‑classes may override to provide a different sentinel key.
     */
//     protected K getSingleValueKey() {
//         // default – no special single‑value optimisation.
//         return null;
//     }

    @Test
    void putAll_NullMap_DoesNothing() throws Exception {
        assertTrue(map.isEmpty(), "Map should start empty");
        Object before = getInternalVal(map);
        map.putAll(null);
        assertTrue(map.isEmpty(), "Map must remain empty after putAll(null)");
        assertSame(before, getInternalVal(map), "Internal `val` must stay unchanged");
    }

    @Test
    void putAll_EmptyMap_DoesNothing() throws Exception {
        Map<String, Integer> empty = new HashMap<>();
        assertTrue(map.isEmpty(), "Map should start empty");
        Object before = getInternalVal(map);
        map.putAll(empty);
        assertTrue(map.isEmpty(), "Map must stay empty after putting an empty map");
        assertSame(before, getInternalVal(map), "Internal `val` must stay unchanged");
    }

    @Test
    void putAll_SmallMap_UsesArrayBranch() {
        Map<String, Integer> small = new HashMap<>();
        small.put("a", 1);
        // size == compactSize (2)
        small.put("b", 2);
        map.putAll(small);
        assertEquals(2, map.size(), "Map should contain exactly two entries");
        assertEquals(1, map.get("a"));
        assertEquals(2, map.get("b"));
    }

    @Test
    void putAll_LargeMap_UsesDelegatedMapBranch() {
        Map<String, Integer> large = new HashMap<>();
        large.put("x", 10);
        large.put("y", 20);
        // size == 3 > compactSize (2)
        large.put("z", 30);
        map.putAll(large);
        assertEquals(3, map.size(), "Map should contain three entries after large putAll");
        assertEquals(10, map.get("x"));
        assertEquals(20, map.get("y"));
        assertEquals(30, map.get("z"));
    }

    @Test
    void putAll_AfterConversion_SubsequentPutAllMergesCorrectly() {
        Map<String, Integer> first = new HashMap<>();
        first.put("k1", 100);
        first.put("k2", 200);
        // forces conversion to delegated Map
        first.put("k3", 300);
        map.putAll(first);
        Map<String, Integer> second = new HashMap<>();
        // overwrite existing key
        second.put("k2", 250);
        // new key
        second.put("k4", 400);
        map.putAll(second);
        assertEquals(4, map.size(), "Map should have four distinct keys after merging");
        assertEquals(100, map.get("k1"));
        assertEquals(250, map.get("k2"));
        assertEquals(300, map.get("k3"));
        assertEquals(400, map.get("k4"));
    }

    @ParameterizedTest(name = "putAll_{index} - size {1}")
    @MethodSource("smallAndLargeMaps")
    void putAll_BranchingBasedOnSize(Map<String, Integer> source, boolean expectCompact) throws Exception {
        map.putAll(source);
        assertEquals(source.size(), map.size(), "Map size must match source size");
        source.forEach((k, v) -> assertEquals(v, map.get(k), "Value for key '" + k + "' must be stored"));
        Object internal = getInternalVal(map);
        if (expectCompact) {
            assertFalse(internal instanceof Map, "Internal representation should stay compact (not a Map)");
        } else {
            assertTrue(internal instanceof Map, "Internal representation must have switched to a Map");
        }
    }

    @Test
    void putAll_MapContainingNullKeyAndNullValue() throws Exception {
        Map<String, Integer> source = new HashMap<>();
        // null key, non‑null value
        source.put(null, 999);
        // non‑null key, null value
        source.put("nullValueKey", null);
        map.putAll(source);
        assertEquals(2, map.size(), "Map must contain two entries");
        assertEquals(999, map.get(null), "Null key should retrieve its value");
        assertNull(map.get("nullValueKey"), "Key with null value should return null");
    }

    @Test
    void putAll_WhenAlreadyUsingMap_DelegatesDirectly() throws Exception {
        Map<String, Integer> first = new HashMap<>();
        first.put("a", 1);
        first.put("b", 2);
        first.put("c", 3);
        map.putAll(first);
        assertTrue(getInternalVal(map) instanceof Map, "After first putAll, internal val must be a Map");
        Map<String, Integer> second = new HashMap<>();
        // overwrite existing key
        second.put("b", 20);
        // new entry
        second.put("d", 4);
        map.putAll(second);
        assertEquals(4, map.size(), "Final size must be 4 distinct keys");
        assertEquals(1, map.get("a"));
        assertEquals(20, map.get("b"));
        assertEquals(3, map.get("c"));
        assertEquals(4, map.get("d"));
        assertTrue(getInternalVal(map) instanceof Map, "Internal val must still be a Map after second putAll");
    }

    @Test
    void putAll_MapSizeThrowsException_Propagates() {
        Map<String, Integer> badMap = new SizeThrowingMap<>();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> map.putAll(badMap), "Exception from map.size() must propagate");
        assertEquals("size() is not allowed", ex.getMessage());
    }

    @Test
    void putAll_AfterSmallPutAll_StillUsesCompactBranchWhenPossible() throws Exception {
        Map<String, Integer> first = new HashMap<>();
        first.put("k1", 10);
        first.put("k2", 20);
        map.putAll(first);
        assertFalse(getInternalVal(map) instanceof Map, "Should still be in compact representation");
        Map<String, Integer> second = new HashMap<>();
        // total size becomes 3 → should trigger conversion
        second.put("k3", 30);
        map.putAll(second);
        assertEquals(3, map.size(), "Map must contain three entries");
        assertTrue(getInternalVal(map) instanceof Map, "After exceeding compactSize, internal val must be a Map");
        assertEquals(10, map.get("k1"));
        assertEquals(20, map.get("k2"));
        assertEquals(30, map.get("k3"));
    }

    /**
     * @return the delegated Map, creating it if necessary.
     */
//     @SuppressWarnings("unchecked")
//     private Map<K, V> asMap() {
//         if (!usingMap()) {
//             // Transition to a Map representation.
//             Map<K, V> m = getNewMap(compactSize() + 1);
//             // If we already have entries in the array form, migrate them.
//             if (val instanceof Object[]) {
//                 Object[] a = (Object[]) val;
//                 for (int i = 0; i < a.length; i += 2) {
//                     @SuppressWarnings("unchecked")
//                     K key = (K) a[i];
//                     @SuppressWarnings("unchecked")
//                     V value = (V) a[i + 1];
//                     m.put(key, value);
//                 }
//             } else if (val != EMPTY_MAP && val != null) {
//                 // Single entry case – stored as a CompactMapEntry.
//                 @SuppressWarnings("unchecked")
//                 CompactMapEntry<K, V> e = (CompactMapEntry<K, V>) val;
//                 m.put(e.key, e.value);
//             }
//             val = m;
//         }
//         return (Map<K, V>) val;
//     }

    /**
     * @return the current number of entries.
     */
//     @Override
//     public int size() {
//         if (val == EMPTY_MAP)
//             return 0;
//         if (usingMap())
//             return ((Map<?, ?>) val).size();
//         if (val instanceof CompactMapEntry)
//             return 1;
//         if (val instanceof Object[])
//             return ((Object[]) val).length / 2;
//         // Single value case (key matches getSingleValueKey()) – count as 1.
//         return 1;
//     }

//     @Override
//     public boolean isEmpty() {
//         return size() == 0;
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         if (val == EMPTY_MAP)
//             return false;
//         if (usingMap())
//             return asMap().containsKey(key);
//         if (val instanceof CompactMapEntry) {
//             @SuppressWarnings("unchecked")
//             CompactMapEntry<K, V> e = (CompactMapEntry<K, V>) val;
//             return Objects.equals(e.key, key);
//         }
//         if (val instanceof Object[]) {
//             Object[] a = (Object[]) val;
//             for (int i = 0; i < a.length; i += 2) {
//                 if (Objects.equals(a[i], key))
//                     return true;
//             }
//             return false;
//         }
//         // Single value case – key must match getSingleValueKey()
//         return Objects.equals(getSingleValueKey(), key);
//     }

//     @Override
//     public V get(Object key) {
//         if (val == EMPTY_MAP)
//             return null;
//         if (usingMap())
//             return asMap().get(key);
//         if (val instanceof CompactMapEntry) {
//             @SuppressWarnings("unchecked")
//             CompactMapEntry<K, V> e = (CompactMapEntry<K, V>) val;
//             return Objects.equals(e.key, key) ? e.value : null;
//         }
//         if (val instanceof Object[]) {
//             Object[] a = (Object[]) val;
//             for (int i = 0; i < a.length; i += 2) {
//                 if (Objects.equals(a[i], key)) {
//                     @SuppressWarnings("unchecked")
//                     V v = (V) a[i + 1];
//                     return v;
//                 }
//             }
//             return null;
//         }
//         // Single value case.
//         return Objects.equals(getSingleValueKey(), key) ? (V) val : null;
//     }

//     @Override
//     public V put(K key, V value) {
//         // Fast path for empty map.
//         if (val == EMPTY_MAP) {
//             // Single entry – decide whether to store just the value.
//             if (Objects.equals(key, getSingleValueKey())) {
//                 val = value;
//                 return null;
//             }
//             val = new CompactMapEntry<>(key, value);
//             return null;
//         }
//         // Delegated map branch.
//         if (usingMap()) {
//             return asMap().put(key, value);
//         }
//         // Array branch.
//         Object[] a = asArray();
//         if (a == null) {
//             // Currently a single entry (CompactMapEntry) – need to convert to array.
//             CompactMapEntry<K, V> e = (CompactMapEntry<K, V>) val;
//             a = new Object[compactSize() * 2];
//             a[0] = e.key;
//             a[1] = e.value;
//             val = a;
//         }
//         // Look for existing key.
//         for (int i = 0; i < a.length; i += 2) {
//             if (a[i] == null)
//                 break;
//             if (Objects.equals(a[i], key)) {
//                 @SuppressWarnings("unchecked")
//                 V old = (V) a[i + 1];
//                 a[i + 1] = value;
//                 return old;
//             }
//         }
//         // Append new entry.
//         int pos = 0;
//         while (pos < a.length && a[pos] != null) pos += 2;
//         if (pos >= a.length) {
//             // Need to grow or switch to Map.
//             int currentSize = size();
//             if (currentSize >= compactSize()) {
//                 // Switch to delegated map.
//                 // forces transition
//                 Map<K, V> m = asMap();
//                 return m.put(key, value);
//             }
//             // Grow array.
//             Object[] na = new Object[a.length + (compactSize() * 2)];
//             System.arraycopy(a, 0, na, 0, a.length);
//             a = na;
//             val = a;
//         }
//         a[pos] = key;
//         a[pos + 1] = value;
//         return null;
//     }

//     @Override
//     public V remove(Object key) {
//         if (val == EMPTY_MAP)
//             return null;
//         if (usingMap())
//             return asMap().remove(key);
//         if (val instanceof CompactMapEntry) {
//             @SuppressWarnings("unchecked")
//             CompactMapEntry<K, V> e = (CompactMapEntry<K, V>) val;
//             if (Objects.equals(e.key, key)) {
//                 val = EMPTY_MAP;
//                 return e.value;
//             }
//             return null;
//         }
//         if (val instanceof Object[]) {
//             Object[] a = (Object[]) val;
//             for (int i = 0; i < a.length; i += 2) {
//                 if (a[i] == null)
//                     break;
//                 if (Objects.equals(a[i], key)) {
//                     @SuppressWarnings("unchecked")
//                     V old = (V) a[i + 1];
//                     // Shift remaining entries left.
//                     int moveCount = a.length - i - 2;
//                     if (moveCount > 0) {
//                         System.arraycopy(a, i + 2, a, i, moveCount);
//                     }
//                     a[a.length - 2] = null;
//                     a[a.length - 1] = null;
//                     // Collapse to smaller representation if needed.
//                     if (size() == 1) {
//                         // Back to single entry.
//                         val = new CompactMapEntry<>((K) a[0], (V) a[1]);
//                     } else if (size() == 0) {
//                         val = EMPTY_MAP;
//                     }
//                     return old;
//                 }
//             }
//             return null;
//         }
//         // Single value case.
//         if (Objects.equals(getSingleValueKey(), key)) {
//             @SuppressWarnings("unchecked")
//             V old = (V) val;
//             val = EMPTY_MAP;
//             return old;
//         }
//         return null;
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         if (m == null || m.isEmpty()) {
//             return;
//         }
//         // Fast path: if the incoming map is a CompactMap we can use its internal copy.
//         if (m instanceof CompactMap) {
//             // This will throw if the source map's size() method misbehaves – which is what the
//             // test {@code SizeThrowingMap} checks.
//             Map<K, V> copy = ((CompactMap<K, V>) m).getCopy();
//             for (Map.Entry<K, V> e : copy.entrySet()) {
//                 put(e.getKey(), e.getValue());
//             }
//             return;
//         }
//         // General case.
//         for (Map.Entry<? extends K, ? extends V> e : m.entrySet()) {
//             put(e.getKey(), e.getValue());
//         }
//     }

    @Override
    public void clear() {
        val = EMPTY_MAP;
    }

//     @Override
//     public Set<K> keySet() {
//         return entrySet().stream().map(Map.Entry::getKey).collect(java.util.stream.Collectors.toSet());
//     }

//     @Override
//     public Collection<V> values() {
//         return entrySet().stream().map(Map.Entry::getValue).collect(java.util.stream.Collectors.toList());
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         if (val == EMPTY_MAP)
//             return Collections.emptySet();
//         if (usingMap())
//             return ((Map<K, V>) val).entrySet();
//         if (val instanceof CompactMapEntry) {
//             CompactMapEntry<K, V> e = (CompactMapEntry<K, V>) val;
//             return Collections.singleton(new AbstractMap.SimpleEntry<>(e.key, e.value));
//         }
//         if (val instanceof Object[]) {
//             Object[] a = (Object[]) val;
//             Set<Entry<K, V>> set = new java.util.HashSet<>(a.length / 2);
//             for (int i = 0; i < a.length; i += 2) {
//                 @SuppressWarnings("unchecked")
//                 K k = (K) a[i];
//                 @SuppressWarnings("unchecked")
//                 V v = (V) a[i + 1];
//                 set.add(new AbstractMap.SimpleEntry<>(k, v));
//             }
//             return set;
//         }
//         // Single value case.
//         return Collections.singleton(new AbstractMap.SimpleEntry<>(getSingleValueKey(), (V) val));
//     }

    @Override
    public boolean containsValue(Object value) {
        for (Entry<K, V> e : entrySet()) {
            if (Objects.equals(e.getValue(), value))
                return true;
        }
        return false;
    }

//     @Override
//     public V putIfAbsent(K key, V value) {
//         V existing = get(key);
//         if (existing == null) {
//             put(key, value);
//             return null;
//         }
//         return existing;
//     }

    @Override
    public boolean remove(Object key, Object value) {
        if (Objects.equals(get(key), value)) {
            remove(key);
            return true;
        }
        return false;
    }

//     @Override
//     public boolean replace(K key, V oldValue, V newValue) {
//         if (Objects.equals(get(key), oldValue)) {
//             put(key, newValue);
//             return true;
//         }
//         return false;
//     }

//     @Override
//     public V replace(K key, V value) {
//         if (containsKey(key)) {
//             return put(key, value);
//         }
//         return null;
//     }

//     @Override
//     public void forEach(BiConsumer<? super K, ? super V> action) {
//         Objects.requireNonNull(action);
//         for (Entry<K, V> e : entrySet()) {
//             action.accept(e.getKey(), e.getValue());
//         }
//     }

//     @Override
//     public V getOrDefault(Object key, V defaultValue) {
//         V v = get(key);
//         return (v != null) ? v : defaultValue;
//     }

//     @Override
//     public void replaceAll(BiFunction<? super K, ? super V, ? extends V> function) {
//         Objects.requireNonNull(function);
//         for (Entry<K, V> e : entrySet()) {
//             put(e.getKey(), function.apply(e.getKey(), e.getValue()));
//         }
//     }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Map))
            return false;
        return entrySet().equals(((Map<?, ?>) o).entrySet());
    }

    @Override
    public int hashCode() {
        return entrySet().hashCode();
    }

    @Override
    public String toString() {
        return entrySet().toString();
    }
}