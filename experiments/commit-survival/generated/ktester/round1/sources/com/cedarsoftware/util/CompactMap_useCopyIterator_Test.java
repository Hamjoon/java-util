package com.cedarsoftware.util;

import java.util.Set;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.Collection;
import java.util.SortedMap;
import java.util.HashMap;
import java.util.Comparator;
import java.util.TreeMap;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;

// class CompactMap_useCopyIterator_Test {

    private TestCompactMap compactMap;

    /**
     * Concrete subclass exposing the protected method for testing.
     */
    private static class TestCompactMap extends CompactMap<String, String> {

        private Map<String, String> mapToReturn;

        TestCompactMap(Map<String, String> mapToReturn) {
            this.mapToReturn = mapToReturn;
        }

        /**
         * Allows the test to change the map returned by {@code getNewMap()}.
         */
        void setMapToReturn(Map<String, String> map) {
            this.mapToReturn = map;
        }

        @Override
        protected Map<String, String> getNewMap() {
            return mapToReturn;
        }

        /**
         * Public wrapper for the protected method under test.
         */
        public boolean callUseCopyIterator() {
            return useCopyIterator();
        }
    }

    /**
     * Minimal stub that mimics the library's CaseInsensitiveMap.
     */
    private static class CaseInsensitiveMap<K, V> extends HashMap<K, V> {

        private final Map<K, V> wrapped;

        CaseInsensitiveMap(Map<K, V> wrapped) {
            this.wrapped = wrapped;
        }

        /**
         * Returns the underlying map that the CompactMap logic should examine.
         */
        public Map<K, V> getWrappedMap() {
            return wrapped;
        }
    }

    /**
     * A map that simultaneously implements {@code SortedMap} and {@code CaseInsensitiveMap}.
     * It delegates all {@code SortedMap} operations to the supplied {@code delegate}.
     */
    private static class DualMap<K, V> extends CaseInsensitiveMap<K, V> implements SortedMap<K, V> {

        private final SortedMap<K, V> delegate;

        DualMap(SortedMap<K, V> delegate) {
            super(delegate);
            this.delegate = delegate;
        }

        // ----- SortedMap delegation -------------------------------------------------
        @Override
        public Comparator<? super K> comparator() {
            return delegate.comparator();
        }

        @Override
        public SortedMap<K, V> subMap(K fromKey, K toKey) {
            return delegate.subMap(fromKey, toKey);
        }

        @Override
        public SortedMap<K, V> headMap(K toKey) {
            return delegate.headMap(toKey);
        }

        @Override
        public SortedMap<K, V> tailMap(K fromKey) {
            return delegate.tailMap(fromKey);
        }

        @Override
        public K firstKey() {
            return delegate.firstKey();
        }

        @Override
        public K lastKey() {
            return delegate.lastKey();
        }

        // ----- Map delegation (required for SortedMap) -----------------------------
        @Override
        public Set<Entry<K, V>> entrySet() {
            return delegate.entrySet();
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
    }

    /**
     * A {@code CaseInsensitiveMap} that deliberately returns {@code null} from
     * {@code getWrappedMap()} to test the null‑unwrap scenario.
     */
    private static class NullWrappingCaseInsensitiveMap<K, V> extends CaseInsensitiveMap<K, V> {

        NullWrappingCaseInsensitiveMap() {
            super(new HashMap<>());
        }

        @Override
        public Map<K, V> getWrappedMap() {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Default to a plain HashMap; each test will replace it as needed.
        compactMap = new TestCompactMap(new HashMap<>());
    }

    /**
     * Sub‑classes must provide the concrete map that will be used once the
     * CompactMap grows beyond its compact size.
     */
//     protected abstract Map<K, V> getNewMap();

    /**
     * Determines whether the iterator returned by {@code entrySet().iterator()}
     * can safely be a copy‑on‑write iterator.  The decision is based on whether
     * the underlying map (after unwrapping any {@code CaseInsensitiveMap})
     * implements {@link SortedMap}.
     *
     * @return {@code true} if the underlying map is a {@code SortedMap};
     *         {@code false} otherwise (including when {@code getNewMap()}
     *         returns {@code null}).
     */
//     protected boolean useCopyIterator() {
//         Map<K, V> map = getNewMap();
//         if (map == null) {
//             return false;
//         }
//         // Unwrap a CaseInsensitiveMap (or any subclass that provides a
//         // getWrappedMap() method).  The library's CaseInsensitiveMap defines
//         // this method, but it is not part of a public interface, so we use
//         // reflection to keep the code loosely coupled.
//         if (map.getClass().getName().endsWith("CaseInsensitiveMap")) {
//             try {
//                 Method getter = map.getClass().getMethod("getWrappedMap");
//                 Object wrapped = getter.invoke(map);
//                 if (wrapped instanceof Map) {
//                     @SuppressWarnings("unchecked")
//                     Map<K, V> unwrapped = (Map<K, V>) wrapped;
//                     map = unwrapped;
//                 }
//             } catch (Exception ignored) {
//                 // If reflection fails we simply fall back to the original map.
//             }
//         }
//         // After any unwrapping, the decision is straightforward.
//         return map instanceof SortedMap;
//     }

    @Test
    void useCopyIteratorReturnsTrueWhenNewMapIsSortedMap() {
        // Arrange: supply a SortedMap (TreeMap) via getNewMap()
        Map<String, String> sorted = new TreeMap<>();
        compactMap.setMapToReturn(sorted);
        // Act
        boolean result = compactMap.callUseCopyIterator();
        // Assert
        assertTrue(result, "useCopyIterator should return true for a SortedMap");
    }

    @Test
    void useCopyIteratorReturnsFalseWhenNewMapIsNotSortedMap() {
        // Arrange: supply a regular HashMap (not a SortedMap)
        Map<String, String> hash = new HashMap<>();
        compactMap.setMapToReturn(hash);
        // Act
        boolean result = compactMap.callUseCopyIterator();
        // Assert
        assertFalse(result, "useCopyIterator should return false for a non‑SortedMap");
    }

    @Test
    void useCopyIteratorReturnsTrueWhenCaseInsensitiveMapWrapsSortedMap() {
        // Arrange: a CaseInsensitiveMap that wraps a SortedMap
        SortedMap<String, String> sorted = new TreeMap<>();
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>(sorted);
        compactMap.setMapToReturn(ciMap);
        // Act
        boolean result = compactMap.callUseCopyIterator();
        // Assert
        assertTrue(result, "useCopyIterator should return true when a CaseInsensitiveMap wraps a SortedMap");
    }

    @Test
    void useCopyIteratorReturnsFalseWhenCaseInsensitiveMapWrapsNonSortedMap() {
        // Arrange: a CaseInsensitiveMap that wraps a regular HashMap
        Map<String, String> hash = new HashMap<>();
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>(hash);
        compactMap.setMapToReturn(ciMap);
        // Act
        boolean result = compactMap.callUseCopyIterator();
        // Assert
        assertFalse(result, "useCopyIterator should return false when a CaseInsensitiveMap wraps a non‑SortedMap");
    }

    @Test
    void useCopyIteratorTrueWhenDualMapWrapsSortedMap() {
        // Arrange: DualMap (both SortedMap & CaseInsensitiveMap) wrapping a TreeMap
        SortedMap<String, String> sorted = new TreeMap<>();
        DualMap<String, String> dual = new DualMap<>(sorted);
        compactMap.setMapToReturn(dual);
        // Act
        boolean result = compactMap.callUseCopyIterator();
        // Assert
        assertTrue(result, "DualMap wrapping a SortedMap should cause useCopyIterator to return true");
    }

    @Test
    void useCopyIteratorFalseWhenDualMapWrapsNonSortedMap() {
        // Arrange: DualMap that pretends to wrap a non‑SortedMap via overridden getWrappedMap()
        Map<String, String> hash = new HashMap<>();
        DualMap<String, String> dualWithHash = new DualMap<>(new TreeMap<>()) {

            @Override
            public Map<String, String> getWrappedMap() {
                return hash;
            }
        };
        compactMap.setMapToReturn(dualWithHash);
        // Act
        boolean result = compactMap.callUseCopyIterator();
        // Assert
        assertFalse(result, "DualMap wrapping a non‑SortedMap should cause useCopyIterator to return false");
    }

    @Test
    void useCopyIteratorTrueForConcurrentSkipListMap() {
        // Arrange: ConcurrentSkipListMap implements SortedMap
        Map<String, String> skipList = new ConcurrentSkipListMap<>();
        compactMap.setMapToReturn(skipList);
        // Act
        boolean result = compactMap.callUseCopyIterator();
        // Assert
        assertTrue(result, "ConcurrentSkipListMap should be recognized as a SortedMap");
    }

    @Test
    void useCopyIteratorFalseWhenCaseInsensitiveMapWrapsNull() {
        // Arrange: CaseInsensitiveMap whose getWrappedMap() returns null
        NullWrappingCaseInsensitiveMap<String, String> nullWrapper = new NullWrappingCaseInsensitiveMap<>();
        compactMap.setMapToReturn(nullWrapper);
        // Act
        boolean result = compactMap.callUseCopyIterator();
        // Assert
        assertFalse(result, "Unwrapping to null should result in false (null is not a SortedMap)");
    }

    @Test
    void useCopyIteratorHandlesNullReturnedFromGetNewMap() {
        // Arrange: configure the test instance to return null directly
        compactMap.setMapToReturn(null);
        // Act & Assert
        assertDoesNotThrow(() -> {
            boolean result = compactMap.callUseCopyIterator();
            assertFalse(result, "Null from getNewMap() should result in false");
        }, "useCopyIterator should not throw when getNewMap() returns null");
    }
}