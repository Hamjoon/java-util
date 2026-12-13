package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class MapUtilities_detectMapOrdering_Test {

    /**
     * Simple delegating map used for the underlying‑CompactMap test already present
     * in the original file. Kept unchanged.
     */
    private static class DelegatingMap<K, V> implements Map<K, V> {

        private final Map<K, V> delegate;

        DelegatingMap(Map<K, V> delegate) {
            this.delegate = delegate;
        }

        // Exposes the underlying map via a method name that {@code MapUtilities.getUnderlyingMap}
        // looks for via reflection.
        public Map<K, V> getUnderlyingMap() {
            return delegate;
        }

        // ---- Minimal Map delegation (only methods required for the tests) ----
        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean isEmpty() {
            return delegate.isEmpty();
        }

        @Override
        public boolean containsKey(Object key) {
            return delegate.containsKey(key);
        }

        @Override
        public boolean containsValue(Object value) {
            return delegate.containsValue(value);
        }

        @Override
        public V get(Object key) {
            return delegate.get(key);
        }

        @Override
        public V put(K key, V value) {
            return delegate.put(key, value);
        }

        @Override
        public V remove(Object key) {
            return delegate.remove(key);
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
            delegate.putAll(m);
        }

        @Override
        public void clear() {
            delegate.clear();
        }

        @Override
        public Set<K> keySet() {
            return delegate.keySet();
        }

        @Override
        public Collection<V> values() {
            return delegate.values();
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return delegate.entrySet();
        }
    }

    /**
     * Wrapper that deliberately throws an {@link IllegalArgumentException} from its
     * {@code getUnderlyingMap()} method. Used to verify that {@code detectMapOrdering}
     * propagates a new exception with the expected prefix.
     */
    private static class BadUnderlyingMapWrapper<K, V> implements Map<K, V> {

        // The method name matches what {@code MapUtilities.getUnderlyingMap} expects.
        public Map<K, V> getUnderlyingMap() {
            throw new IllegalArgumentException("bad underlying");
        }

        // Minimal Map implementation – delegate to an empty HashMap (not used in the test).
        private final Map<K, V> delegate = new HashMap<>();

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean isEmpty() {
            return delegate.isEmpty();
        }

        @Override
        public boolean containsKey(Object key) {
            return delegate.containsKey(key);
        }

        @Override
        public boolean containsValue(Object value) {
            return delegate.containsValue(value);
        }

        @Override
        public V get(Object key) {
            return delegate.get(key);
        }

        @Override
        public V put(K key, V value) {
            return delegate.put(key, value);
        }

        @Override
        public V remove(Object key) {
            return delegate.remove(key);
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
            delegate.putAll(m);
        }

        @Override
        public void clear() {
            delegate.clear();
        }

        @Override
        public Set<K> keySet() {
            return delegate.keySet();
        }

        @Override
        public Collection<V> values() {
            return delegate.values();
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return delegate.entrySet();
        }
    }

    /**
     * Provider for the SortedMap group – a plain TreeMap and an unmodifiable view.
     */
    private static Stream<Map<String, Integer>> sortedMapProvider() {
        TreeMap<String, Integer> treeMap = new TreeMap<>();
        treeMap.put("a", 1);
        treeMap.put("b", 2);
        Map<String, Integer> unmodifiable = Collections.unmodifiableSortedMap(new TreeMap<>(treeMap));
        return Stream.of(treeMap, unmodifiable);
    }

    /**
     * Provider for the Unordered HashMap group – a regular HashMap and a synchronized wrapper.
     */
    private static Stream<Map<String, String>> unorderedMapProvider() {
        Map<String, String> hashMap = new HashMap<>();
        hashMap.put("k", "v");
        Map<String, String> synchronizedMap = Collections.synchronizedMap(new HashMap<>(hashMap));
        return Stream.of(hashMap, synchronizedMap);
    }

    @Test
    void detectMapOrdering_nullMap_returnsUnordered() {
        assertEquals(CompactMap.UNORDERED, MapUtilities.detectMapOrdering(null));
    }

    @Test
    void detectMapOrdering_directCompactMap_returnsItsOrdering(@Mock CompactMap<String, Integer> mockCompact) {
        // Arrange – the mock reports a specific ordering.
        when(mockCompact.getOrdering()).thenReturn(CompactMap.SORTED);
        // Act
        String ordering = MapUtilities.detectMapOrdering(mockCompact);
        // Assert
        assertEquals(CompactMap.SORTED, ordering);
        verify(mockCompact).getOrdering();
    }

    @Test
    void detectMapOrdering_sortedMap_returnsSorted() {
        SortedMap<String, Integer> treeMap = new TreeMap<>();
        treeMap.put("a", 1);
        assertEquals(CompactMap.SORTED, MapUtilities.detectMapOrdering(treeMap));
    }

    @Test
    void detectMapOrdering_linkedHashMap_returnsInsertion() {
        Map<String, Integer> linkedHashMap = new LinkedHashMap<>();
        linkedHashMap.put("x", 10);
        linkedHashMap.put("y", 20);
        assertEquals(CompactMap.INSERTION, MapUtilities.detectMapOrdering(linkedHashMap));
    }

//     @Test
//     void detectMapOrdering_enumMap_returnsInsertion() {
//         EnumMap<Day, String> enumMap = new EnumMap<>(Day.class);
//         enumMap.put(Day.MON, "Monday");
//         enumMap.put(Day.TUE, "Tuesday");
//         assertEquals(CompactMap.INSERTION, MapUtilities.detectMapOrdering(enumMap));
//     }

    @Test
    void detectMapOrdering_regularHashMap_returnsUnordered() {
        Map<String, String> hashMap = new HashMap<>();
        hashMap.put("key", "value");
        assertEquals(CompactMap.UNORDERED, MapUtilities.detectMapOrdering(hashMap));
    }

    @Test
    void detectMapOrdering_underlyingCompactMap_isDetected() {
        // Simulate a wrapper map that delegates to an underlying CompactMap.
        // We'll create a simple delegating map implementation for the test.
        CompactMap<String, Integer> underlying = mock(CompactMap.class);
        when(underlying.getOrdering()).thenReturn(CompactMap.INSERTION);
        Map<String, Integer> wrapper = new DelegatingMap<>(underlying);
        // The method should discover the underlying CompactMap and return its ordering.
        assertEquals(CompactMap.INSERTION, MapUtilities.detectMapOrdering(wrapper));
    }

    /**
     * Group: Wrapped CompactMap (unmodifiable)
     */
    @Test
    void detectMapOrdering_unmodifiableCompactMap_returnsUnderlyingOrdering(@Mock CompactMap<String, Integer> mockCompact) {
        // Arrange – underlying CompactMap reports INSERTION ordering.
        when(mockCompact.getOrdering()).thenReturn(CompactMap.INSERTION);
        Map<String, Integer> unmodifiable = Collections.unmodifiableMap(mockCompact);
        // Act
        String ordering = MapUtilities.detectMapOrdering(unmodifiable);
        // Assert – the utility should unwrap and return the underlying ordering.
        assertEquals(CompactMap.INSERTION, ordering);
        verify(mockCompact).getOrdering();
    }

    /**
     * Group: Unordered HashMap (parameterized)
     */
    @ParameterizedTest(name = "[{index}] Unordered map test with {0}")
    @MethodSource("unorderedMapProvider")
    void detectMapOrdering_unorderedMap_returnsUnordered(Map<String, String> map) {
        assertEquals(CompactMap.UNORDERED, MapUtilities.detectMapOrdering(map));
    }

    /**
     * Group: CompactMap ordering throws IllegalArgumentException
     */
    @Test
    void detectMapOrdering_compactMapOrderingThrows_rethrowsWithPrefixedMessage(@Mock CompactMap<String, Integer> mockCompact) {
        // Arrange – getOrdering throws the original exception.
        when(mockCompact.getOrdering()).thenThrow(new IllegalArgumentException("unknown ordering"));
        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapUtilities.detectMapOrdering(mockCompact));
        assertEquals("Cannot determine map ordering: unknown ordering", ex.getMessage());
        verify(mockCompact).getOrdering();
    }

    /**
     * Group: Underlying map throws IllegalArgumentException
     */
    @Test
    void detectMapOrdering_underlyingMapThrows_rethrowsWithPrefixedMessage() {
        // Arrange – a wrapper whose getUnderlyingMap method throws IllegalArgumentException.
        Map<String, Integer> badWrapper = new BadUnderlyingMapWrapper<>();
        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapUtilities.detectMapOrdering(badWrapper));
        assertTrue(ex.getMessage().startsWith("Cannot determine map ordering:"));
    }
}