package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.ConcurrentMap;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_keySet_Test {

    /**
     * Mocked internal map that the abstract class delegates to.
     */
    @Mock
    private ConcurrentMap<Object, Object> internalMapMock;

    /**
     * Concrete instance under test.
     */
    private TestConcurrentNullSafeMap<String, String> mapUnderTest;

    /**
     * Simple concrete implementation that exposes the abstract class.
     */
    private static class TestConcurrentNullSafeMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        TestConcurrentNullSafeMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }

        /* -----------------------------------------------------------------
         *  Null‑handling – identity (no sentinel) for the purpose of these tests.
         * ----------------------------------------------------------------- */
        @Override
        protected Object maskNullKey(K key) {
            return key;
        }

        @SuppressWarnings("unchecked")
        @Override
        protected K unmaskNullKey(Object key) {
            return (K) key;
        }

        @Override
        protected Object maskNullValue(V value) {
            return value;
        }

        @SuppressWarnings("unchecked")
        @Override
        protected V unmaskNullValue(Object value) {
            return (V) value;
        }

        /* -----------------------------------------------------------------
         *  Minimal implementations of the remaining abstract methods.
         * ----------------------------------------------------------------- */
        @Override
        public V compute(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
            return null;
        }

        @Override
        public V computeIfAbsent(K key, Function<? super K, ? extends V> mappingFunction) {
            return null;
        }

        @Override
        public boolean containsKey(Object key) {
            return internalMap.containsKey(key);
        }

        @Override
        public boolean containsValue(Object value) {
            return internalMap.containsValue(value);
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return null;
        }

        @Override
        public V get(Object key) {
            return (V) internalMap.get(key);
        }

        @Override
        public V getOrDefault(Object key, V defaultValue) {
            return (V) internalMap.getOrDefault(key, defaultValue);
        }

        @Override
        public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
            return null;
        }

        @Override
        public V put(K key, V value) {
            return (V) internalMap.put(key, value);
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
            internalMap.putAll((Map) m);
        }

        @Override
        public V putIfAbsent(K key, V value) {
            return (V) internalMap.putIfAbsent(key, value);
        }

        @Override
        public V remove(Object key) {
            return (V) internalMap.remove(key);
        }

        @Override
        public boolean remove(Object key, Object value) {
            return internalMap.remove(key, value);
        }

        @Override
        public V replace(K key, V value) {
            return (V) internalMap.replace(key, value);
        }

        @Override
        public boolean replace(K key, V oldValue, V newValue) {
            return internalMap.replace(key, oldValue, newValue);
        }

        @Override
        public int size() {
            return internalMap.size();
        }

        @Override
        public void clear() {
            internalMap.clear();
        }

        @Override
        public boolean isEmpty() {
            return internalMap.isEmpty();
        }

        @Override
        public Collection<V> values() {
            return (Collection<V>) internalMap.values();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // By default use the mock – individual tests can replace it with a real map.
        mapUnderTest = new TestConcurrentNullSafeMap<>(internalMapMock);
    }

    @Test
    void keySetIteratesAndReportsSizeCorrectly() {
        Set<Object> internalKeySet = new LinkedHashSet<>(Arrays.asList("alpha", "beta", "gamma"));
        when(internalMapMock.keySet()).thenReturn(internalKeySet);
        Set<String> keySet = mapUnderTest.keySet();
        assertEquals(3, keySet.size(), "Size should reflect the internal key set size");
        Iterator<String> it = keySet.iterator();
        assertTrue(it.hasNext());
        assertEquals("alpha", it.next());
        assertEquals("beta", it.next());
        assertEquals("gamma", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void keySetContainsDelegatesToInternalMap() {
        Set<Object> internalKeySet = Collections.emptySet();
        when(internalMapMock.keySet()).thenReturn(internalKeySet);
        when(internalMapMock.containsKey("needle")).thenReturn(true);
        when(internalMapMock.containsKey("haystack")).thenReturn(false);
        Set<String> keySet = mapUnderTest.keySet();
        assertTrue(keySet.contains("needle"));
        assertFalse(keySet.contains("haystack"));
        verify(internalMapMock).containsKey("needle");
        verify(internalMapMock).containsKey("haystack");
    }

    @Test
    void keySetRemoveReturnsTrueWhenEntryWasPresent() {
        Set<Object> internalKeySet = Collections.emptySet();
        when(internalMapMock.keySet()).thenReturn(internalKeySet);
        when(internalMapMock.remove("toRemove")).thenReturn("someValue");
        Set<String> keySet = mapUnderTest.keySet();
        boolean removed = keySet.remove("toRemove");
        assertTrue(removed);
        verify(internalMapMock).remove("toRemove");
    }

    @Test
    void keySetRemoveReturnsFalseWhenEntryWasAbsent() {
        Set<Object> internalKeySet = Collections.emptySet();
        when(internalMapMock.keySet()).thenReturn(internalKeySet);
        when(internalMapMock.remove("missing")).thenReturn(null);
        Set<String> keySet = mapUnderTest.keySet();
        boolean removed = keySet.remove("missing");
        assertFalse(removed);
        verify(internalMapMock).remove("missing");
    }

    @Test
    void keySetClearDelegatesToInternalMap() {
        Set<Object> internalKeySet = Collections.emptySet();
        when(internalMapMock.keySet()).thenReturn(internalKeySet);
        Set<String> keySet = mapUnderTest.keySet();
        keySet.clear();
        verify(internalMapMock).clear();
    }

    // -----------------------------------------------------------------
//     @Test
//     void keySetSizeReflectsUnderlyingMapAfterPuts() {
//         ConcurrentMap<Object, Object> realMap = new ConcurrentHashMap<>();
//         mapUnderTest = new TestConcurrentNullSafeMap<>(realMap);
//         mapUnderTest.put("a", 1);
//         mapUnderTest.put("b", 2);
//         Set<String> keySet = mapUnderTest.keySet();
//         assertEquals(2, keySet.size());
//     }

//     @Test
//     void keySetIteratorReturnsNullKeyWhenPresent() {
//         ConcurrentMap<Object, Object> realMap = new ConcurrentHashMap<>();
//         mapUnderTest = new TestConcurrentNullSafeMap<>(realMap);
//         mapUnderTest.put("x", 10);
//         mapUnderTest.put(null, 20);
//         Set<String> keySet = mapUnderTest.keySet();
//         List<String> keys = new ArrayList<>();
//         keySet.forEach(keys::add);
//         assertTrue(keys.contains("x"));
//         assertTrue(keys.contains(null));
//         assertEquals(2, keys.size());
//     }

//     @Test
//     void keySetContainsWorksForExistingAndMissingKeysIncludingNull() {
//         ConcurrentMap<Object, Object> realMap = new ConcurrentHashMap<>();
//         mapUnderTest = new TestConcurrentNullSafeMap<>(realMap);
//         mapUnderTest.put("key1", 100);
//         mapUnderTest.put(null, 200);
//         Set<String> keySet = mapUnderTest.keySet();
//         assertTrue(keySet.contains("key1"));
//         assertTrue(keySet.contains(null));
//         assertFalse(keySet.contains("missing"));
//     }

//     @Test
//     void keySetRemoveHandlesExistingAndNullKeysCorrectly() {
//         ConcurrentMap<Object, Object> realMap = new ConcurrentHashMap<>();
//         mapUnderTest = new TestConcurrentNullSafeMap<>(realMap);
//         mapUnderTest.put("toRemove", 1);
//         mapUnderTest.put(null, 2);
//         Set<String> keySet = mapUnderTest.keySet();
//         assertTrue(keySet.remove("toRemove"));
//         assertFalse(realMap.containsKey("toRemove"));
//         assertTrue(keySet.remove(null));
//         assertFalse(realMap.containsKey(null));
//     }

    @Test
    void keySetRemoveReturnsFalseWhenKeyAbsent() {
        ConcurrentMap<Object, Object> realMap = new ConcurrentHashMap<>();
        mapUnderTest = new TestConcurrentNullSafeMap<>(realMap);
        Set<String> keySet = mapUnderTest.keySet();
        assertFalse(keySet.remove("no"));
        assertTrue(realMap.isEmpty());
    }

//     @Test
//     void keySetClearEmptiesUnderlyingMap() {
//         ConcurrentMap<Object, Object> realMap = new ConcurrentHashMap<>();
//         mapUnderTest = new TestConcurrentNullSafeMap<>(realMap);
//         mapUnderTest.put("a", 1);
//         mapUnderTest.put("b", 2);
//         assertFalse(mapUnderTest.isEmpty());
//         Set<String> keySet = mapUnderTest.keySet();
//         keySet.clear();
//         assertEquals(0, mapUnderTest.size());
//         assertTrue(mapUnderTest.isEmpty());
//     }

    // -----------------------------------------------------------------
    @Test
    void iteratorHasNextFalseOnEmptyMap() {
        ConcurrentMap<Object, Object> realMap = new ConcurrentHashMap<>();
        mapUnderTest = new TestConcurrentNullSafeMap<>(realMap);
        Iterator<String> it = mapUnderTest.keySet().iterator();
        assertFalse(it.hasNext());
    }

    @Test
    void iteratorNextThrowsNoSuchElementExceptionWhenEmpty() {
        ConcurrentMap<Object, Object> realMap = new ConcurrentHashMap<>();
        mapUnderTest = new TestConcurrentNullSafeMap<>(realMap);
        Iterator<String> it = mapUnderTest.keySet().iterator();
        assertThrows(NoSuchElementException.class, it::next);
    }

    @Test
    void iteratorRemoveThrowsIllegalStateExceptionIfCalledBeforeNext() {
        ConcurrentMap<Object, Object> realMap = new ConcurrentHashMap<>();
        realMap.put("alpha", 1);
        mapUnderTest = new TestConcurrentNullSafeMap<>(realMap);
        Iterator<String> it = mapUnderTest.keySet().iterator();
        assertThrows(IllegalStateException.class, it::remove);
    }

    @Test
    void iteratorRemoveDeletesElementAndReducesSize() {
        ConcurrentMap<Object, Object> realMap = new ConcurrentHashMap<>();
        realMap.put("alpha", 1);
        realMap.put("beta", 2);
        mapUnderTest = new TestConcurrentNullSafeMap<>(realMap);
        Iterator<String> it = mapUnderTest.keySet().iterator();
        assertTrue(it.hasNext());
        assertEquals("alpha", it.next());
        it.remove();
        assertFalse(realMap.containsKey("alpha"));
        assertEquals(1, mapUnderTest.keySet().size());
    }

    // -----------------------------------------------------------------
//     @Test
//     void keySetReflectsAdditionAfterViewObtained() {
//         ConcurrentMap<Object, Object> realMap = new ConcurrentHashMap<>();
//         realMap.put("a", 1);
//         realMap.put("b", 2);
//         mapUnderTest = new TestConcurrentNullSafeMap<>(realMap);
//         Set<String> keySet = mapUnderTest.keySet();
//         mapUnderTest.put("c", 3);
//         assertEquals(3, keySet.size());
//         assertTrue(keySet.contains("c"));
//     }

    @Test
    void keySetReflectsRemovalAfterDirectMapDelete() {
        ConcurrentMap<Object, Object> realMap = new ConcurrentHashMap<>();
        realMap.put("old", 1);
        mapUnderTest = new TestConcurrentNullSafeMap<>(realMap);
        Set<String> keySet = mapUnderTest.keySet();
        mapUnderTest.remove("old");
        assertFalse(keySet.contains("old"));
        assertEquals(0, keySet.size());
    }

    @Test
    void keySetReflectsClearWhenMapClearedDirectly() {
        ConcurrentMap<Object, Object> realMap = new ConcurrentHashMap<>();
        realMap.put("x", 1);
        realMap.put("y", 2);
        mapUnderTest = new TestConcurrentNullSafeMap<>(realMap);
        Set<String> keySet = mapUnderTest.keySet();
        mapUnderTest.clear();
        assertEquals(0, keySet.size());
        assertTrue(keySet.isEmpty());
    }

    // -----------------------------------------------------------------
    @Test
    void keySetContainsWithIncompatibleTypeThrowsClassCastException() {
        ConcurrentMap<Object, Object> realMap = new ConcurrentHashMap<>();
        realMap.put("valid", 1);
        mapUnderTest = new TestConcurrentNullSafeMap<>(realMap);
        Set<String> keySet = mapUnderTest.keySet();
        assertThrows(ClassCastException.class, () -> keySet.contains(Integer.valueOf(123)));
    }

    @Test
    void keySetRemoveWithIncompatibleTypeThrowsClassCastException() {
        ConcurrentMap<Object, Object> realMap = new ConcurrentHashMap<>();
        realMap.put("valid", 1);
        mapUnderTest = new TestConcurrentNullSafeMap<>(realMap);
        Set<String> keySet = mapUnderTest.keySet();
        assertThrows(ClassCastException.class, () -> keySet.remove(Double.valueOf(1.0)));
    }

    // -----------------------------------------------------------------
    @Test
    void keySetWithOnlyNullKeyReportsSizeOneAndIteratesNull() {
        ConcurrentMap<Object, Object> realMap = new ConcurrentHashMap<>();
        realMap.put(null, 42);
        mapUnderTest = new TestConcurrentNullSafeMap<>(realMap);
        Set<String> keySet = mapUnderTest.keySet();
        assertEquals(1, keySet.size());
        Iterator<String> it = keySet.iterator();
        assertTrue(it.hasNext());
        assertNull(it.next());
        assertFalse(it.hasNext());
    }

    // -----------------------------------------------------------------
//     @Test
//     void iteratorDetectsConcurrentModificationAfterPut() {
//         ConcurrentMap<Object, Object> realMap = new ConcurrentHashMap<>();
//         realMap.put("first", 1);
//         mapUnderTest = new TestConcurrentNullSafeMap<>(realMap);
//         Iterator<String> it = mapUnderTest.keySet().iterator();
//         mapUnderTest.put("second", 2);
//         assertThrows(ConcurrentModificationException.class, it::next);
//     }

    @Test
    void iteratorDetectsConcurrentModificationAfterRemove() {
        ConcurrentMap<Object, Object> realMap = new ConcurrentHashMap<>();
        realMap.put("first", 1);
        realMap.put("second", 2);
        mapUnderTest = new TestConcurrentNullSafeMap<>(realMap);
        Iterator<String> it = mapUnderTest.keySet().iterator();
        mapUnderTest.remove("second");
        assertThrows(ConcurrentModificationException.class, it::hasNext);
    }
}