package com.cedarsoftware.util;

import java.util.Map;
import java.util.Set;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import java.util.AbstractMap;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collection;
import java.util.concurrent.ConcurrentMap;

class AbstractConcurrentNullSafeMap_entrySet_Test {

    private TestMap map;

    /**
     * Backing map – stores masked keys and values.
     */
    protected final ConcurrentMap<Object, Object> internalMap;

    /**
     * Sentinels used to represent a real {@code null} key or value.
     */
    private static final Object NULL_KEY = new Object();

    private static final Object NULL_VALUE = new Object();

//     private final class EntrySet extends AbstractSet<Map.Entry<K, V>> {

//         @Override
//         public Iterator<Map.Entry<K, V>> iterator() {
//             final Iterator<Map.Entry<Object, Object>> it = internalMap.entrySet().iterator();
//             return new Iterator<Map.Entry<K, V>>() {
// 
//                 private Map.Entry<Object, Object> current = null;
// 
//                 private boolean canRemove = false;
// 
//                 @Override
//                 public boolean hasNext() {
//                     return it.hasNext();
//                 }
// 
//                 @Override
//                 public Map.Entry<K, V> next() {
//                     current = it.next();
//                     canRemove = true;
//                     return new SimpleEntry<K, V>(unmaskKey(current.getKey()), unmaskValue(current.getValue())) {
// 
//                         @Override
//                         public V setValue(V value) {
//                             Object old = internalMap.replace(current.getKey(), maskValue(value));
//                             // old is the previous masked value (or null if absent – but entry exists)
//                             return unmaskValue(old);
//                         }
// 
//                         @Override
//                         public boolean equals(Object o) {
//                             if (this == o)
//                                 return true;
//                             if (!(o instanceof Map.Entry))
//                                 return false;
//                             Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
//                             return Objects.equals(getKey(), e.getKey()) && Objects.equals(getValue(), e.getValue());
//                         }
// 
//                         @Override
//                         public int hashCode() {
//                             return Objects.hashCode(getKey()) ^ Objects.hashCode(getValue());
//                         }
// 
//                         @Override
//                         public String toString() {
//                             return String.valueOf(getKey()) + "=" + String.valueOf(getValue());
//                         }
//                     };
//                 }
// 
//                 @Override
//                 public void remove() {
//                     if (!canRemove)
//                         throw new IllegalStateException();
//                     it.remove();
//                     canRemove = false;
//                 }
//             };
//         }

//         @Override
//         public int size() {
//             return internalMap.size();
//         }

//         @Override
//         public boolean contains(Object o) {
//             if (!(o instanceof Map.Entry))
//                 return false;
//             @SuppressWarnings("unchecked")
//             Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
//             // The casts below must throw ClassCastException when the supplied
//             // key or value type is incompatible with K or V.
//             K key = (K) e.getKey();
//             V value = (V) e.getValue();
//             V mapValue = AbstractConcurrentNullSafeMap.this.get(key);
//             return Objects.equals(mapValue, value);
//         }

//         @Override
//         public boolean remove(Object o) {
//             if (!(o instanceof Map.Entry))
//                 return false;
//             @SuppressWarnings("unchecked")
//             Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
//             // Casts enforce the required ClassCastException semantics.
//             K key = (K) e.getKey();
//             V value = (V) e.getValue();
//             return AbstractConcurrentNullSafeMap.this.remove(key, value);
//         }

//         @Override
//         public void clear() {
//             AbstractConcurrentNullSafeMap.this.clear();
//         }
    }

    /**
     * Simple concrete implementation of the abstract class for testing purposes.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {

        TestMap() {
            super(new ConcurrentHashMap<>());
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new TestMap();
    }

    @AfterEach
    void teardownAfterEach() {
        map.clear();
    }

    /* --------------------------------------------------------------------- */
    private Object maskKey(Object key) {
        return key == null ? NULL_KEY : key;
    }

    private Object maskValue(Object value) {
        return value == null ? NULL_VALUE : value;
    }

    @Test
    void entrySetReflectsSizeAndContents() {
        map.put("a", "alpha");
        map.put(null, "nullKey");
        map.put("b", null);
        // overwrites previous null‑key entry with null value
        map.put(null, null);
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        assertEquals(3, entrySet.size(), "entrySet size must match number of distinct keys");
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>("a", "alpha")));
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>(null, null)));
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>("b", null)));
    }

    @Test
    void iteratorReturnsUnmaskedEntries() {
        map.put("x", "ex");
        map.put(null, "nullKey");
        map.put("y", null);
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        for (Map.Entry<String, String> e : entrySet) {
            if ("x".equals(e.getKey())) {
                assertEquals("ex", e.getValue());
            } else if (e.getKey() == null) {
                assertEquals("nullKey", e.getValue());
            } else if ("y".equals(e.getKey())) {
                assertNull(e.getValue());
            } else {
                fail("Unexpected entry: " + e);
            }
        }
    }

    @Test
    void entrySetRemoveUpdatesUnderlyingMap() {
        map.put("k1", "v1");
        map.put("k2", "v2");
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        boolean removed = entrySet.remove(new AbstractMap.SimpleEntry<>("k1", "v1"));
        assertTrue(removed, "remove should return true for existing entry");
        assertFalse(map.containsKey("k1"));
        assertEquals(1, entrySet.size());
        boolean notRemoved = entrySet.remove(new AbstractMap.SimpleEntry<>("missing", "value"));
        assertFalse(notRemoved);
    }

    @Test
    void entrySetClearEmptiesMap() {
        map.put("one", "1");
        map.put(null, null);
        map.put("two", "2");
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        assertFalse(entrySet.isEmpty());
        entrySet.clear();
        assertTrue(entrySet.isEmpty());
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    // -----------------------------------------------------------------
    @Test
    void entrySetContainsNonEntryObject() {
        map.put("a", "alpha");
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        assertFalse(entrySet.contains("not an entry"));
    }

    @Test
    void entrySetContainsMatchingEntry() {
        map.put("key", "value");
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>("key", "value")));
    }

    @Test
    void entrySetContainsMismatchedValue() {
        map.put("key", "value");
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        assertFalse(entrySet.contains(new AbstractMap.SimpleEntry<>("key", "different")));
    }

    // -----------------------------------------------------------------
    @Test
    void entrySetRemoveNonEntryObject() {
        map.put("a", "alpha");
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        assertFalse(entrySet.remove("not an entry"));
    }

    @Test
    void entrySetRemoveMatchingEntry() {
        map.put("k", "v");
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        assertTrue(entrySet.remove(new AbstractMap.SimpleEntry<>("k", "v")));
        assertFalse(map.containsKey("k"));
    }

    @Test
    void entrySetRemoveMismatchedEntry() {
        map.put("k", "v");
        Set<Map.Entry<String, String>> entrySet = map.entrySet();
        assertFalse(entrySet.remove(new AbstractMap.SimpleEntry<>("k", "other")));
        assertTrue(map.containsKey("k"));
    }

    // -----------------------------------------------------------------
    @Test
    void iteratorEntryEqualsNonEntry() {
        map.put("a", "alpha");
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        Map.Entry<String, String> entry = it.next();
        assertFalse(entry.equals("string"));
    }

    @Test
    void iteratorEntryEqualsEqualEntry() {
        map.put("a", "alpha");
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        Map.Entry<String, String> entry = it.next();
        assertTrue(entry.equals(new AbstractMap.SimpleEntry<>("a", "alpha")));
    }

    @Test
    void iteratorEntryEqualsDifferentEntry() {
        map.put("a", "alpha");
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        Map.Entry<String, String> entry = it.next();
        assertFalse(entry.equals(new AbstractMap.SimpleEntry<>("a", "beta")));
    }

    // -----------------------------------------------------------------
    @Test
    void iteratorEntrySetValueReplacesUnderlyingValue() {
        map.put("k", "oldVal");
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        Map.Entry<String, String> entry = it.next();
        String returnedOld = entry.setValue("newVal");
        assertEquals("oldVal", returnedOld);
        assertEquals("newVal", map.get("k"));
    }

    @Test
    void iteratorEntrySetValueToNull() {
        map.put("k", "oldVal");
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        Map.Entry<String, String> entry = it.next();
        String returnedOld = entry.setValue(null);
        assertEquals("oldVal", returnedOld);
        assertNull(map.get("k"));
    }

    // -----------------------------------------------------------------
    @Test
    void entrySetSizeReflectsUnderlyingMap() {
        map.put("x", "1");
        map.put("y", "2");
        map.put(null, null);
        assertEquals(3, map.entrySet().size());
    }

    @Test
    void entrySetClearEmptiesUnderlyingMap() {
        map.put("a", "A");
        map.put("b", "B");
        map.entrySet().clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.entrySet().size());
    }

    // -----------------------------------------------------------------
    @Test
    void iteratorRemoveDeletesCurrentEntry() {
        map.put("k1", "v1");
        map.put("k2", "v2");
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        Map.Entry<String, String> first = it.next();
        it.remove();
        assertFalse(map.containsKey(first.getKey()));
        assertEquals(1, map.size());
    }

    // -----------------------------------------------------------------
    @Test
    void iteratorHasNextBeforeAndAfterIteration() {
        map.put("a", "1");
        map.put("b", "2");
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        assertTrue(it.hasNext());
        it.next();
        it.next();
        assertFalse(it.hasNext());
    }

    // -----------------------------------------------------------------
    @Test
    void iteratorNextHandlesMaskedNullKeyAndValue() {
        map.put(null, null);
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        Map.Entry<String, String> e = it.next();
        assertNull(e.getKey());
        assertNull(e.getValue());
    }

    // -----------------------------------------------------------------
    @Test
    void entrySetContainsNullKeyMatchingValue() {
        map.put(null, "val");
        assertTrue(map.entrySet().contains(new AbstractMap.SimpleEntry<>(null, "val")));
    }

    @Test
    void entrySetContainsNullKeyMismatchedValue() {
        map.put(null, "val");
        assertFalse(map.entrySet().contains(new AbstractMap.SimpleEntry<>(null, "other")));
    }

    @Test
    void entrySetContainsNullValueMatchingKey() {
        map.put("k", null);
        assertTrue(map.entrySet().contains(new AbstractMap.SimpleEntry<>("k", null)));
    }

    @Test
    void entrySetContainsNullValueMismatchedKey() {
        map.put("k", null);
        assertFalse(map.entrySet().contains(new AbstractMap.SimpleEntry<>("other", null)));
    }

    // -----------------------------------------------------------------
    @Test
    void entrySetRemoveNullKeyMatchingValue() {
        map.put(null, "val");
        assertTrue(map.entrySet().remove(new AbstractMap.SimpleEntry<>(null, "val")));
        assertFalse(map.containsKey(null));
    }

    @Test
    void entrySetRemoveNullKeyMismatchedValue() {
        map.put(null, "val");
        assertFalse(map.entrySet().remove(new AbstractMap.SimpleEntry<>(null, "other")));
        assertTrue(map.containsKey(null));
    }

    @Test
    void entrySetRemoveNullValueMatchingKey() {
        map.put("k", null);
        assertTrue(map.entrySet().remove(new AbstractMap.SimpleEntry<>("k", null)));
        assertFalse(map.containsKey("k"));
    }

    @Test
    void entrySetRemoveNullValueMismatchedKey() {
        map.put("k", null);
        assertFalse(map.entrySet().remove(new AbstractMap.SimpleEntry<>("other", null)));
        assertTrue(map.containsKey("k"));
    }

    // -----------------------------------------------------------------
    @Test
    void iteratorEntryHashCodeMatchesXorFormula() {
        map.put("key", "val");
        map.put(null, "val2");
        map.put("k3", null);
        for (Map.Entry<String, String> e : map.entrySet()) {
            int expected = (e.getKey() == null ? 0 : e.getKey().hashCode()) ^ (e.getValue() == null ? 0 : e.getValue().hashCode());
            assertEquals(expected, e.hashCode());
        }
    }

    // -----------------------------------------------------------------
    @Test
    void iteratorEntryToStringWithNullKey() {
        map.put(null, "someVal");
        Map.Entry<String, String> e = map.entrySet().iterator().next();
        assertEquals("null=someVal", e.toString());
    }

    @Test
    void iteratorEntryToStringWithNullValue() {
        map.put("someKey", null);
        Map.Entry<String, String> e = map.entrySet().iterator().next();
        assertEquals("someKey=null", e.toString());
    }

    // -----------------------------------------------------------------
    @Test
    void iteratorRemoveWithoutNextThrows() {
        map.put("a", "1");
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        assertThrows(IllegalStateException.class, it::remove);
    }

    // -----------------------------------------------------------------
    @Test
    void iteratorRemoveTwiceThrows() {
        map.put("a", "1");
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        it.next();
        // first removal OK
        it.remove();
        assertThrows(IllegalStateException.class, it::remove);
    }

    // -----------------------------------------------------------------
    @Test
    void entrySetContainsClassCastOnWrongKeyType() {
        map.put("good", "value");
        AbstractMap.SimpleEntry<Integer, String> wrongKey = new AbstractMap.SimpleEntry<>(123, "value");
        assertThrows(ClassCastException.class, () -> map.entrySet().contains(wrongKey));
    }

    @Test
    void entrySetContainsClassCastOnWrongValueType() {
        map.put("good", "value");
        AbstractMap.SimpleEntry<String, Integer> wrongValue = new AbstractMap.SimpleEntry<>("good", 999);
        assertThrows(ClassCastException.class, () -> map.entrySet().contains(wrongValue));
    }

    @Test
    void entrySetRemoveClassCastOnWrongKeyType() {
        map.put("good", "value");
        AbstractMap.SimpleEntry<Integer, String> wrongKey = new AbstractMap.SimpleEntry<>(123, "value");
        assertThrows(ClassCastException.class, () -> map.entrySet().remove(wrongKey));
    }

    @Test
    void entrySetRemoveClassCastOnWrongValueType() {
        map.put("good", "value");
        AbstractMap.SimpleEntry<String, Integer> wrongValue = new AbstractMap.SimpleEntry<>("good", 999);
        assertThrows(ClassCastException.class, () -> map.entrySet().remove(wrongValue));
    }

    // -----------------------------------------------------------------
    @Test
    void iteratorNextAfterExhaustionThrows() {
        map.put("a", "1");
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        // consume the only element
        it.next();
        assertThrows(NoSuchElementException.class, it::next);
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
//         Object v = internalMap.get(maskKey(key));
//         return unmaskValue(v);
//     }

//     @Override
//     public V put(K key, V value) {
//         Object old = internalMap.put(maskKey(key), maskValue(value));
//         return unmaskValue(old);
//     }

//     @Override
//     public V remove(Object key) {
//         Object old = internalMap.remove(maskKey(key));
//         return unmaskValue(old);
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         return internalMap.containsKey(maskKey(key));
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         Object masked = maskValue(value);
//         for (Object v : internalMap.values()) {
//             if (Objects.equals(v, masked)) {
//                 return true;
//             }
//         }
//         return false;
//     }

//     @Override
//     public void clear() {
//         internalMap.clear();
//     }

//     @Override
//     public boolean isEmpty() {
//         return internalMap.isEmpty();
//     }

//     @Override
//     public int size() {
//         return internalMap.size();
//     }

//     @Override
//     public Set<K> keySet() {
//         return new AbstractSet<K>() {
// 
//             @Override
//             public Iterator<K> iterator() {
//                 final Iterator<Object> it = internalMap.keySet().iterator();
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
//         };
//     }

//     @Override
//     public Collection<V> values() {
//         return new AbstractCollection<V>() {
// 
//             @Override
//             public Iterator<V> iterator() {
//                 final Iterator<Object> it = internalMap.values().iterator();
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
//         };
//     }

    /* --------------------------------------------------------------------- */
//     @Override
//     public V putIfAbsent(K key, V value) {
//         Object prev = internalMap.putIfAbsent(maskKey(key), maskValue(value));
//         return unmaskValue(prev);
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
//         Object old = internalMap.replace(maskKey(key), maskValue(value));
//         return unmaskValue(old);
//     }

    /* --------------------------------------------------------------------- */
//     @Override
//     public Set<Map.Entry<K, V>> entrySet() {
//         return new EntrySet();
//     }
}