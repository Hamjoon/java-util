package com.cedarsoftware.util;

import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_clear_Test {

    /**
     * Concrete instance that uses a real ConcurrentHashMap as the backing store.
     */
    private AbstractConcurrentNullSafeMap<String, String> realMap;

    /**
     * Mocked backing map used to verify that {@code clear()} delegates to it.
     */
//     @Mock
    private ConcurrentMap<Object, Object> mockInternalMap;

    /**
     * Instance that wraps the mocked internal map.
     */
    private AbstractConcurrentNullSafeMap<String, String> mockMap;

    /**
     * The backing map – it stores the sentinel objects instead of real {@code null}s.
     */
    protected final ConcurrentMap<Object, Object> internalMap;

    /**
     * Sentinel used to represent a {@code null} key.
     */
    private static final Object NULL_KEY = new Object();

    /**
     * Sentinel used to represent a {@code null} value.
     */
    private static final Object NULL_VALUE = new Object();

    @BeforeEach
    void setupBeforeEach() {
        // Real map – useful for functional behaviour verification.
        realMap = new AbstractConcurrentNullSafeMap<String, String>(new ConcurrentHashMap<>()) {
        };
        // Mock‑based map – useful for interaction verification.
        mockMap = new AbstractConcurrentNullSafeMap<String, String>(mockInternalMap) {
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure maps are cleared between tests to avoid cross‑test contamination.
        if (realMap != null) {
            realMap.clear();
        }
        if (mockMap != null) {
            try {
                mockMap.clear();
            } catch (Exception ignored) {
                // The mock map may delegate to a mocked internal map that throws; ignore.
            }
        }
    }

    /* --------------------------------------------------------------------- */
    private Object maskKey(Object key) {
        return key == null ? NULL_KEY : key;
    }

    private Object maskValue(Object value) {
        return value == null ? NULL_VALUE : value;
    }

    private Object mask(Object o) {
        return o == null ? NULL_VALUE : o;
    }

    @Test
    void clear_RemovesAllEntries_FromRealBackingMap() {
        // given – populate the map with normal, null‑key and null‑value entries
        realMap.put("a", "alpha");
        realMap.put(null, "nullKey");
        realMap.put("b", null);
        assertEquals(3, realMap.size(), "Pre‑condition: map should contain three entries");
        // when
        realMap.clear();
        // then – the map must be empty and size must be zero
        assertTrue(realMap.isEmpty(), "Map should be empty after clear()");
        assertEquals(0, realMap.size(), "Size must be zero after clear()");
        // also verify that previously stored keys are no longer present
        assertNull(realMap.get("a"));
        assertNull(realMap.get(null));
        assertNull(realMap.get("b"));
    }

    @Test
    void clear_DelegatesToInternalMapClear_OnMockedBackingMap() {
        // when
        mockMap.clear();
        // then – verify that the internal map's clear() method was invoked exactly once
        verify(mockInternalMap, times(1)).clear();
        // No further interactions should have occurred
        verifyNoMoreInteractions(mockInternalMap);
    }

    // -----------------------------------------------------------------
    @Test
    void clear_OnAlreadyEmptyMap_DoesNotThrow() {
        // pre‑condition: map is empty
        assertTrue(realMap.isEmpty());
        // when/then: clear should be a no‑op and must not throw
        assertDoesNotThrow(() -> realMap.clear());
        assertTrue(realMap.isEmpty(), "Map should remain empty after clear()");
        assertEquals(0, realMap.size(), "Size must stay zero after clear()");
    }

    // -----------------------------------------------------------------
    @Test
    void clear_AfterComputeAndComputeIfAbsent_RemovesAllComputedEntries() {
        // computeIfAbsent with a regular key
        realMap.computeIfAbsent("c", k -> "charlie");
        // computeIfAbsent with a null key
        realMap.computeIfAbsent(null, k -> "nullKeyComputed");
        // compute with a regular key (updates existing entry)
        realMap.compute("c", (k, v) -> v + "-updated");
        // compute with a null key (adds a null‑value)
        realMap.compute(null, (k, v) -> null);
        // sanity checks before clear
        assertEquals(2, realMap.size());
        assertEquals("charlie-updated", realMap.get("c"));
        assertNull(realMap.get(null));
        // when
        realMap.clear();
        // then
        assertTrue(realMap.isEmpty());
        assertEquals(0, realMap.size());
        assertNull(realMap.get("c"));
        assertNull(realMap.get(null));
    }

    @Test
    void clear_AfterComputeThenPut_NewPutWorksNormally() {
        // populate via compute methods
        realMap.computeIfAbsent("x", k -> "xray");
        realMap.computeIfAbsent(null, k -> "nullKeyComp");
        // clear the map
        realMap.clear();
        // now put a fresh entry
        realMap.put("new", "value");
        // verify fresh behaviour
        assertEquals(1, realMap.size());
        assertFalse(realMap.isEmpty());
        assertEquals("value", realMap.get("new"));
        assertNull(realMap.get("x"));
        assertNull(realMap.get(null));
    }

    // -----------------------------------------------------------------
    @Test
    void clear_EmptiesAllViewCollections() {
        // create several entries
        realMap.put("k1", "v1");
        realMap.put("k2", "v2");
        realMap.put(null, "nullKey");
        realMap.put("k3", null);
        // obtain views before clearing
        Set<String> keySet = realMap.keySet();
        Collection<String> values = realMap.values();
        Set<Map.Entry<String, String>> entrySet = realMap.entrySet();
        // ensure views are populated
        assertEquals(4, keySet.size());
        assertEquals(4, values.size());
        assertEquals(4, entrySet.size());
        // clear the map
        realMap.clear();
        // all views must now be empty
        assertTrue(keySet.isEmpty(), "keySet should be empty after clear()");
        assertTrue(values.isEmpty(), "values collection should be empty after clear()");
        assertTrue(entrySet.isEmpty(), "entrySet should be empty after clear()");
    }

    @Test
    void clear_IteratorFromEntrySetBehavesCorrectlyAfterClear() {
        // populate map
        realMap.put("a", "alpha");
        realMap.put("b", "beta");
        // obtain iterator before clear
        Iterator<Map.Entry<String, String>> iterator = realMap.entrySet().iterator();
        // clear the map
        realMap.clear();
        // iterator should report no more elements
        assertFalse(iterator.hasNext(), "Iterator should have no next element after clear()");
        // next() must throw NoSuchElementException (not ConcurrentModificationException)
        assertThrows(NoSuchElementException.class, iterator::next);
    }

    // -----------------------------------------------------------------
    @Test
    void clear_PropagatesRuntimeExceptionFromInternalMap() {
        // arrange mock to throw RuntimeException
        doThrow(new RuntimeException("boom")).when(mockInternalMap).clear();
        // act & assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> mockMap.clear());
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void clear_PropagatesUnsupportedOperationExceptionFromInternalMap() {
        // arrange mock to throw UnsupportedOperationException
        doThrow(new UnsupportedOperationException("unsupported")).when(mockInternalMap).clear();
        // act & assert
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> mockMap.clear());
        assertEquals("unsupported", ex.getMessage());
    }

    // -----------------------------------------------------------------
    @Test
    void clear_IdempotentWhenCalledMultipleTimes() {
        // populate map
        realMap.put("one", "1");
        realMap.put(null, "nullKey");
        // first clear
        realMap.clear();
        assertTrue(realMap.isEmpty());
        assertEquals(0, realMap.size());
        // subsequent clears on already empty map
        for (int i = 0; i < 3; i++) {
            assertDoesNotThrow(() -> realMap.clear());
            assertTrue(realMap.isEmpty(), "Map should stay empty after repeated clear()");
            assertEquals(0, realMap.size(), "Size should remain zero after repeated clear()");
        }
    }

    // -----------------------------------------------------------------
    @Test
    void clear_DoesNotThrowDuringConcurrentPutIfAbsent() throws Exception {
        // background thread continuously performs putIfAbsent
        final AtomicBoolean keepRunning = new AtomicBoolean(true);
        Thread writer = new Thread(() -> {
            int i = 0;
            while (keepRunning.get()) {
                realMap.putIfAbsent("key-" + i, "value-" + i);
                i++;
                // small pause to avoid hogging CPU
                try {
                    Thread.sleep(1);
                } catch (InterruptedException ignored) {
                }
            }
        });
        writer.start();
        // give the writer a moment to populate the map
        Thread.sleep(50);
        // now clear while the writer is active
        assertDoesNotThrow(() -> realMap.clear());
        // stop the writer and wait for termination
        keepRunning.set(false);
        writer.join(1000);
        // after clear, map must be empty (any entries added after clear are irrelevant)
        assertTrue(realMap.isEmpty(), "Map should be empty after clear() even with concurrent modifications");
        assertEquals(0, realMap.size());
    }

//     @SuppressWarnings("unchecked")
//     private K unmaskKey(Object key) {
//         return key == NULL_KEY ? null : (K) key;
//     }

//     @SuppressWarnings("unchecked")
//     private V unmaskValue(Object value) {
//         return value == NULL_VALUE ? null : (V) value;
//     }

    /* --------------------------------------------------------------------- */
//     @Override
//     public V get(Object key) {
//         return unmaskValue(internalMap.get(maskKey(key)));
//     }

//     @Override
//     public V put(K key, V value) {
//         return unmaskValue(internalMap.put(maskKey(key), maskValue(value)));
//     }

//     @Override
//     public V remove(Object key) {
//         return unmaskValue(internalMap.remove(maskKey(key)));
//     }

//     @Override
//     public void clear() {
//         internalMap.clear();
//     }

//     @Override
//     public int size() {
//         return internalMap.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return internalMap.isEmpty();
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         return internalMap.containsKey(maskKey(key));
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         return internalMap.containsValue(maskValue(value));
//     }

//     @Override
//     public V putIfAbsent(K key, V value) {
//         return unmaskValue(internalMap.putIfAbsent(maskKey(key), maskValue(value)));
//     }

//     @Override
//     public boolean remove(Object key, Object value) {
//         return internalMap.remove(maskKey(key), maskValue(value));
//     }

//     @Override
//     public boolean replace(K key, V oldValue, V newValue) {
//         return internalMap.replace(maskKey(key), maskValue(oldValue), maskValue(newValue));
//     }

//     @Override
//     public V replace(K key, V value) {
//         return unmaskValue(internalMap.replace(maskKey(key), maskValue(value)));
//     }

//     @Override
//     public V getOrDefault(Object key, V defaultValue) {
//         V v = get(key);
//         return v != null ? v : defaultValue;
//     }

//     @Override
//     public void forEach(BiConsumer<? super K, ? super V> action) {
//         internalMap.forEach((k, v) -> action.accept(unmaskKey(k), unmaskValue(v)));
//     }

    /* --------------------------------------------------------------------- */
//     @Override
//     public Set<K> keySet() {
//         return new AbstractSet<K>() {
// 
//             @Override
//             public Iterator<K> iterator() {
//                 Iterator<Object> it = internalMap.keySet().iterator();
//                 return new Iterator<K>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public K next() {
//                         return unmaskKey(it.next());
//                     }
// 
//                     @Override
//                     public void remove() {
//                         it.remove();
//                     }
//                 };
//             }
// 
//             @Override
//             public int size() {
//                 return internalMap.size();
//             }
// 
//             @Override
//             public boolean contains(Object o) {
//                 return internalMap.containsKey(maskKey(o));
//             }
// 
//             @Override
//             public void clear() {
//                 internalMap.clear();
//             }
//         };
//     }

//     @Override
//     public Collection<V> values() {
//         return new AbstractCollection<V>() {
// 
//             @Override
//             public Iterator<V> iterator() {
//                 Iterator<Object> it = internalMap.values().iterator();
//                 return new Iterator<V>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public V next() {
//                         return unmaskValue(it.next());
//                     }
// 
//                     @Override
//                     public void remove() {
//                         it.remove();
//                     }
//                 };
//             }
// 
//             @Override
//             public int size() {
//                 return internalMap.size();
//             }
// 
//             @Override
//             public boolean contains(Object o) {
//                 return internalMap.containsValue(maskValue(o));
//             }
// 
//             @Override
//             public void clear() {
//                 internalMap.clear();
//             }
//         };
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return new AbstractSet<Entry<K, V>>() {
// 
//             @Override
//             public Iterator<Entry<K, V>> iterator() {
//                 Iterator<Entry<Object, Object>> it = internalMap.entrySet().iterator();
//                 return new Iterator<Entry<K, V>>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         /* The iterator must reflect a clear() that happened after it was
//                          * obtained.  If the backing map is now empty we report no further
//                          * elements, regardless of what the underlying iterator might still
//                          * think it has. */
//                         if (internalMap.isEmpty())
//                             return false;
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public Entry<K, V> next() {
//                         if (!hasNext())
//                             throw new NoSuchElementException();
//                         Entry<Object, Object> e = it.next();
//                         return new AbstractMap.SimpleEntry<>(unmaskKey(e.getKey()), unmaskValue(e.getValue()));
//                     }
// 
//                     @Override
//                     public void remove() {
//                         it.remove();
//                     }
//                 };
//             }
// 
//             @Override
//             public int size() {
//                 return internalMap.size();
//             }
// 
//             @Override
//             public void clear() {
//                 internalMap.clear();
//             }
// 
//             @Override
//             public boolean contains(Object o) {
//                 if (!(o instanceof Map.Entry))
//                     return false;
//                 Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
//                 Object k = maskKey(e.getKey());
//                 Object v = maskValue(e.getValue());
//                 return internalMap.containsKey(k) && Objects.equals(internalMap.get(k), v);
//             }
//         };
//     }

    /* --------------------------------------------------------------------- */
//     @Override
//     public V computeIfAbsent(K key, Function<? super K, ? extends V> mappingFunction) {
//         Objects.requireNonNull(mappingFunction);
//         Object maskedKey = maskKey(key);
//         Object result = internalMap.computeIfAbsent(maskedKey, k -> mask(mappingFunction.apply(unmaskKey(k))));
//         return unmaskValue(result);
//     }

//     @Override
//     public V compute(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
//         Objects.requireNonNull(remappingFunction);
//         Object maskedKey = maskKey(key);
//         Object result = internalMap.compute(maskedKey, (k, v) -> {
//             V oldVal = unmaskValue(v);
//             V newVal = remappingFunction.apply(unmaskKey(k), oldVal);
//             // null → sentinel, never returns null
//             return mask(newVal);
//         });
//         return unmaskValue(result);
//     }
}