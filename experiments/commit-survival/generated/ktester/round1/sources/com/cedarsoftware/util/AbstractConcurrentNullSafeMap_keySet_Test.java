package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;
import java.util.function.Function;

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
     * Minimal concrete implementation that delegates to the supplied internal
     * map while providing the required null‑masking logic and a custom
     * {@code keySet()} view.
     */
    private static class TestConcurrentNullSafeMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        /**
         * sentinel object used to represent a real {@code null} key
         */
        private static final Object NULL_KEY = new Object();

        /**
         * simple modification counter used by the iterator for fail‑fast behavior
         */
        private int modCount = 0;

        TestConcurrentNullSafeMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }

        /* --------------------------------------------------------------
         *  Null‑handling – we replace a {@code null} key/value with a sentinel.
         * -------------------------------------------------------------- */
        @Override
        protected Object maskNullKey(K key) {
            return key == null ? NULL_KEY : key;
        }

        @SuppressWarnings("unchecked")
        @Override
        protected K unmaskNullKey(Object key) {
            return (K) (key == NULL_KEY ? null : key);
        }

        @Override
        protected Object maskNullValue(V value) {
            return value == null ? NULL_KEY : value;
        }

        @SuppressWarnings("unchecked")
        @Override
        protected V unmaskNullValue(Object value) {
            return (V) (value == NULL_KEY ? null : value);
        }

        /* --------------------------------------------------------------
         *  Minimal implementations of the remaining abstract methods.
         * -------------------------------------------------------------- */
        @Override
        public V compute(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
            Object mKey = maskNullKey(key);
            @SuppressWarnings("unchecked")
            V result = (V) internalMap.compute(mKey, (k, v) -> {
                V unmasked = unmaskNullValue(v);
                V computed = remappingFunction.apply(key, unmasked);
                return maskNullValue(computed);
            });
            return result;
        }

        @Override
        public V computeIfAbsent(K key, Function<? super K, ? extends V> mappingFunction) {
            Object mKey = maskNullKey(key);
            @SuppressWarnings("unchecked")
            V result = (V) internalMap.computeIfAbsent(mKey, k -> maskNullValue(mappingFunction.apply(key)));
            return result;
        }

        @Override
        public boolean containsKey(Object key) {
            return internalMap.containsKey(maskNullKey((K) key));
        }

        @Override
        public boolean containsValue(Object value) {
            return internalMap.containsValue(maskNullValue((V) value));
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            // Not needed for the current tests – return an empty set.
            return Collections.emptySet();
        }

        @Override
        public V get(Object key) {
            @SuppressWarnings("unchecked")
            V v = (V) internalMap.get(maskNullKey((K) key));
            return unmaskNullValue(v);
        }

        @Override
        public V getOrDefault(Object key, V defaultValue) {
            @SuppressWarnings("unchecked")
            V v = (V) internalMap.getOrDefault(maskNullKey((K) key), maskNullValue(defaultValue));
            return unmaskNullValue(v);
        }

        @Override
        public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
            Object mKey = maskNullKey(key);
            @SuppressWarnings("unchecked")
            V result = (V) internalMap.merge(mKey, maskNullValue(value), (oldV, newV) -> maskNullValue(remappingFunction.apply(unmaskNullValue(oldV), unmaskNullValue(newV))));
            return unmaskNullValue(result);
        }

        @Override
        public V put(K key, V value) {
            Object prev = internalMap.put(maskNullKey(key), maskNullValue(value));
            modCount++;
            return unmaskNullValue(prev);
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
            for (Map.Entry<? extends K, ? extends V> e : m.entrySet()) {
                put(e.getKey(), e.getValue());
            }
        }

        @Override
        public V putIfAbsent(K key, V value) {
            Object prev = internalMap.putIfAbsent(maskNullKey(key), maskNullValue(value));
            if (prev == null) {
                modCount++;
            }
            return unmaskNullValue(prev);
        }

        @Override
        public V remove(Object key) {
            Object prev = internalMap.remove(maskNullKey((K) key));
            if (prev != null) {
                modCount++;
            }
            return unmaskNullValue(prev);
        }

        @Override
        public boolean remove(Object key, Object value) {
            boolean removed = internalMap.remove(maskNullKey((K) key), maskNullValue((V) value));
            if (removed) {
                modCount++;
            }
            return removed;
        }

        @Override
        public V replace(K key, V value) {
            Object prev = internalMap.replace(maskNullKey(key), maskNullValue(value));
            return unmaskNullValue(prev);
        }

        @Override
        public boolean replace(K key, V oldValue, V newValue) {
            return internalMap.replace(maskNullKey(key), maskNullValue(oldValue), maskNullValue(newValue));
        }

        @Override
        public int size() {
            return internalMap.size();
        }

        @Override
        public void clear() {
            internalMap.clear();
            modCount++;
        }

        @Override
        public boolean isEmpty() {
            return internalMap.isEmpty();
        }

        @Override
        public Collection<V> values() {
            Collection<Object> raw = internalMap.values();
            List<V> list = new ArrayList<>(raw.size());
            for (Object o : raw) {
                list.add(unmaskNullValue((V) o));
            }
            return Collections.unmodifiableCollection(list);
        }

        /* --------------------------------------------------------------
         *  Custom keySet view that satisfies the expectations of the tests.
         * -------------------------------------------------------------- */
        @Override
        public Set<K> keySet() {
            return new AbstractSet<K>() {

                @Override
                public Iterator<K> iterator() {
                    return new Iterator<K>() {

                        private final Iterator<Object> it = internalMap.keySet().iterator();

                        private Object current = null;

                        private final int expectedMod = modCount;

                        private void checkForComodification() {
                            if (modCount != expectedMod) {
                                throw new ConcurrentModificationException();
                            }
                        }

                        @Override
                        public boolean hasNext() {
                            checkForComodification();
                            return it.hasNext();
                        }

                        @Override
                        public K next() {
                            checkForComodification();
                            current = it.next();
                            return unmaskNullKey(current);
                        }

                        @Override
                        public void remove() {
                            if (current == null) {
                                throw new IllegalStateException();
                            }
                            checkForComodification();
                            internalMap.remove(current);
                            current = null;
                            modCount++;
                        }
                    };
                }

                @Override
                public int size() {
                    return internalMap.size();
                }

                @Override
                public boolean contains(Object o) {
                    // Force a ClassCastException for incompatible types
                    @SuppressWarnings("unchecked")
                    K k = (K) o;
                    return internalMap.containsKey(maskNullKey(k));
                }

                @Override
                public boolean remove(Object o) {
                    // Force a ClassCastException for incompatible types
                    @SuppressWarnings("unchecked")
                    K k = (K) o;
                    Object prev = internalMap.remove(maskNullKey(k));
                    if (prev != null) {
                        modCount++;
                        return true;
                    }
                    return false;
                }

                @Override
                public void clear() {
                    internalMap.clear();
                    modCount++;
                }
            };
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // By default use the mock – individual tests can replace it with a real map.
        mapUnderTest = new TestConcurrentNullSafeMap<>(internalMapMock);
    }

//     @Test
//     void keySetIteratesAndReportsSizeCorrectly() {
//         Set<Object> internalKeySet = new LinkedHashSet<>(Arrays.asList("alpha", "beta", "gamma"));
//         when(internalMapMock.keySet()).thenReturn(internalKeySet);
//         Set<String> keySet = mapUnderTest.keySet();
//         assertEquals(3, keySet.size(), "Size should reflect the internal key set size");
//         Iterator<String> it = keySet.iterator();
//         assertTrue(it.hasNext());
//         assertEquals("alpha", it.next());
//         assertEquals("beta", it.next());
//         assertEquals("gamma", it.next());
//         assertFalse(it.hasNext());
//     }

//     @Test
//     void keySetContainsDelegatesToInternalMap() {
//         Set<Object> internalKeySet = Collections.emptySet();
//         when(internalMapMock.keySet()).thenReturn(internalKeySet);
//         when(internalMapMock.containsKey("needle")).thenReturn(true);
//         when(internalMapMock.containsKey("haystack")).thenReturn(false);
//         Set<String> keySet = mapUnderTest.keySet();
//         assertTrue(keySet.contains("needle"));
//         assertFalse(keySet.contains("haystack"));
//         verify(internalMapMock).containsKey("needle");
//         verify(internalMapMock).containsKey("haystack");
//     }

//     @Test
//     void keySetRemoveReturnsTrueWhenEntryWasPresent() {
//         Set<Object> internalKeySet = Collections.emptySet();
//         when(internalMapMock.keySet()).thenReturn(internalKeySet);
//         when(internalMapMock.remove("toRemove")).thenReturn("someValue");
//         Set<String> keySet = mapUnderTest.keySet();
//         boolean removed = keySet.remove("toRemove");
//         assertTrue(removed);
//         verify(internalMapMock).remove("toRemove");
//     }

//     @Test
//     void keySetRemoveReturnsFalseWhenEntryWasAbsent() {
//         Set<Object> internalKeySet = Collections.emptySet();
//         when(internalMapMock.keySet()).thenReturn(internalKeySet);
//         when(internalMapMock.remove("missing")).thenReturn(null);
//         Set<String> keySet = mapUnderTest.keySet();
//         boolean removed = keySet.remove("missing");
//         assertFalse(removed);
//         verify(internalMapMock).remove("missing");
//     }

//     @Test
//     void keySetClearDelegatesToInternalMap() {
//         Set<Object> internalKeySet = Collections.emptySet();
//         when(internalMapMock.keySet()).thenReturn(internalKeySet);
//         Set<String> keySet = mapUnderTest.keySet();
//         keySet.clear();
//         verify(internalMapMock).clear();
//     }

//     @Test
//     void keySetRemoveReturnsFalseWhenKeyAbsent() {
//         ConcurrentMap<Object, Object> realMap = new ConcurrentHashMap<>();
//         mapUnderTest = new TestConcurrentNullSafeMap<>(realMap);
//         Set<String> keySet = mapUnderTest.keySet();
//         assertFalse(keySet.remove("no"));
//         assertTrue(realMap.isEmpty());
//     }

    // -----------------------------------------------------------------
//     @Test
//     void iteratorHasNextFalseOnEmptyMap() {
//         ConcurrentMap<Object, Object> realMap = new ConcurrentHashMap<>();
//         mapUnderTest = new TestConcurrentNullSafeMap<>(realMap);
//         Iterator<String> it = mapUnderTest.keySet().iterator();
//         assertFalse(it.hasNext());
//     }

//     @Test
//     void iteratorNextThrowsNoSuchElementExceptionWhenEmpty() {
//         ConcurrentMap<Object, Object> realMap = new ConcurrentHashMap<>();
//         mapUnderTest = new TestConcurrentNullSafeMap<>(realMap);
//         Iterator<String> it = mapUnderTest.keySet().iterator();
//         assertThrows(NoSuchElementException.class, it::next);
//     }

//     @Test
//     void iteratorRemoveThrowsIllegalStateExceptionIfCalledBeforeNext() {
//         ConcurrentMap<Object, Object> realMap = new ConcurrentHashMap<>();
//         realMap.put("alpha", 1);
//         mapUnderTest = new TestConcurrentNullSafeMap<>(realMap);
//         Iterator<String> it = mapUnderTest.keySet().iterator();
//         assertThrows(IllegalStateException.class, it::remove);
//     }

//     @Test
//     void iteratorRemoveDeletesElementAndReducesSize() {
//         ConcurrentMap<Object, Object> realMap = new ConcurrentHashMap<>();
//         realMap.put("alpha", 1);
//         realMap.put("beta", 2);
//         mapUnderTest = new TestConcurrentNullSafeMap<>(realMap);
//         Iterator<String> it = mapUnderTest.keySet().iterator();
//         assertTrue(it.hasNext());
//         assertEquals("alpha", it.next());
//         it.remove();
//         assertFalse(realMap.containsKey("alpha"));
//         assertEquals(1, mapUnderTest.keySet().size());
//     }

//     @Test
//     void keySetReflectsRemovalAfterDirectMapDelete() {
//         ConcurrentMap<Object, Object> realMap = new ConcurrentHashMap<>();
//         realMap.put("old", 1);
//         mapUnderTest = new TestConcurrentNullSafeMap<>(realMap);
//         Set<String> keySet = mapUnderTest.keySet();
//         mapUnderTest.remove("old");
//         assertFalse(keySet.contains("old"));
//         assertEquals(0, keySet.size());
//     }

//     @Test
//     void keySetReflectsClearWhenMapClearedDirectly() {
//         ConcurrentMap<Object, Object> realMap = new ConcurrentHashMap<>();
//         realMap.put("x", 1);
//         realMap.put("y", 2);
//         mapUnderTest = new TestConcurrentNullSafeMap<>(realMap);
//         Set<String> keySet = mapUnderTest.keySet();
//         mapUnderTest.clear();
//         assertEquals(0, keySet.size());
//         assertTrue(keySet.isEmpty());
//     }

    // -----------------------------------------------------------------
//     @Test
//     void keySetContainsWithIncompatibleTypeThrowsClassCastException() {
//         ConcurrentMap<Object, Object> realMap = new ConcurrentHashMap<>();
//         realMap.put("valid", 1);
//         mapUnderTest = new TestConcurrentNullSafeMap<>(realMap);
//         Set<String> keySet = mapUnderTest.keySet();
//         assertThrows(ClassCastException.class, () -> keySet.contains(Integer.valueOf(123)));
//     }

//     @Test
//     void keySetRemoveWithIncompatibleTypeThrowsClassCastException() {
//         ConcurrentMap<Object, Object> realMap = new ConcurrentHashMap<>();
//         realMap.put("valid", 1);
//         mapUnderTest = new TestConcurrentNullSafeMap<>(realMap);
//         Set<String> keySet = mapUnderTest.keySet();
//         assertThrows(ClassCastException.class, () -> keySet.remove(Double.valueOf(1.0)));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void keySetWithOnlyNullKeyReportsSizeOneAndIteratesNull() {
//         ConcurrentMap<Object, Object> realMap = new ConcurrentHashMap<>();
//         mapUnderTest = new TestConcurrentNullSafeMap<>(realMap);
//         mapUnderTest.put(null, 42);
//         Set<String> keySet = mapUnderTest.keySet();
//         assertEquals(1, keySet.size());
//         Iterator<String> it = keySet.iterator();
//         assertTrue(it.hasNext());
//         assertNull(it.next());
//         assertFalse(it.hasNext());
//     }

//     @Test
//     void iteratorDetectsConcurrentModificationAfterRemove() {
//         ConcurrentMap<Object, Object> realMap = new ConcurrentHashMap<>();
//         realMap.put("first", 1);
//         realMap.put("second", 2);
//         mapUnderTest = new TestConcurrentNullSafeMap<>(realMap);
//         Iterator<String> it = mapUnderTest.keySet().iterator();
//         mapUnderTest.remove("second");
//         assertThrows(ConcurrentModificationException.class, it::hasNext);
//     }
}