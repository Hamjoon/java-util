package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CompactMap_clear_Test {

    private CompactMap<String, Integer> map;

    /**
     *  Backing store – a normal HashMap is sufficient for the test suite.
     * import java.util.Set;
     * import java.util.Map;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import java.util.Collection;
     * import org.junit.jupiter.params.provider.ValueSource;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import org.junit.jupiter.api.*;
     * import java.util.HashMap;
     * import java.util.NoSuchElementException;
     * import static com.cedarsoftware.util.convert.MapConversions.V;
     * import org.junit.jupiter.api.AfterEach;
     * import org.junit.jupiter.api.Test;
     * import java.util.Iterator;
     */
//     private final Map<K, V> delegate = new HashMap<>();

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test to avoid cross‑test contamination
        map = new CompactMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop reference – helps GC in large test suites
        map = null;
    }

    @Test
    void clearOnEmptyMapLeavesItEmpty() {
        assertTrue(map.isEmpty(), "Map should start empty");
        assertEquals(0, map.size(), "Initial size must be 0");
        map.clear();
        assertTrue(map.isEmpty(), "Map should remain empty after clear");
        assertEquals(0, map.size(), "Size must stay 0 after clear");
        assertNull(map.get("anyKey"), "Getting any key from an empty map must return null");
    }

    @Test
    void clearAfterSingleEntryEmptiesMap() {
        map.put("one", 1);
        assertFalse(map.isEmpty(), "Map should contain one entry");
        assertEquals(1, map.size(), "Size should be 1 after put");
        assertEquals(Integer.valueOf(1), map.get("one"), "Value must be retrievable before clear");
        map.clear();
        assertTrue(map.isEmpty(), "Map must be empty after clear");
        assertEquals(0, map.size(), "Size must be 0 after clear");
        assertNull(map.get("one"), "Previously stored key must no longer be present");
    }

    @Test
    void clearAfterMultipleEntriesEmptiesMap() {
        map.put("a", 10);
        map.put("b", 20);
        map.put("c", 30);
        assertEquals(3, map.size(), "Map should contain three entries");
        assertEquals(Integer.valueOf(10), map.get("a"));
        assertEquals(Integer.valueOf(20), map.get("b"));
        assertEquals(Integer.valueOf(30), map.get("c"));
        map.clear();
        assertTrue(map.isEmpty(), "Map must be empty after clear");
        assertEquals(0, map.size(), "Size must be 0 after clear");
        assertNull(map.get("a"));
        assertNull(map.get("b"));
        assertNull(map.get("c"));
        assertTrue(map.keySet().isEmpty(), "keySet must be empty after clear");
        assertTrue(map.values().isEmpty(), "values collection must be empty after clear");
    }

    @Test
    void clearThenReuseMapWorksAsExpected() {
        map.put("first", 100);
        map.put("second", 200);
        assertEquals(2, map.size());
        map.clear();
        assertTrue(map.isEmpty());
        map.put("newKey", 999);
        assertEquals(1, map.size());
        assertEquals(Integer.valueOf(999), map.get("newKey"));
        assertTrue(map.containsKey("newKey"));
        assertTrue(map.containsValue(999));
    }

    @Test
    void clearViaKeySetViewEmptiesMap() {
        map.put("x", 1);
        map.put("y", 2);
        assertEquals(2, map.size());
        map.keySet().clear();
        assertTrue(map.isEmpty(), "Map should be empty after clearing through keySet view");
        assertEquals(0, map.size());
    }

    @Test
    void clearViaValuesViewEmptiesMap() {
        map.put("alpha", 10);
        map.put("beta", 20);
        assertEquals(2, map.size());
        map.values().clear();
        assertTrue(map.isEmpty(), "Map should be empty after clearing through values view");
        assertEquals(0, map.size());
    }

    @Test
    void clearWithNullKeyAndNullValue() {
        map.put(null, 42);
        map.put("notNullKey", null);
        assertTrue(map.containsKey(null), "Map should contain the null key before clear");
        assertTrue(map.containsValue(42), "Map should contain the value 42 before clear");
        assertTrue(map.containsKey("notNullKey"), "Map should contain the non‑null key before clear");
        assertTrue(map.containsValue(null), "Map should contain a null value before clear");
        map.clear();
        assertTrue(map.isEmpty(), "Map must be empty after clear");
        assertEquals(0, map.size(), "Size must be 0 after clear");
        assertFalse(map.containsKey(null), "Null key must not be present after clear");
        assertFalse(map.containsKey("notNullKey"), "Non‑null key must not be present after clear");
    }

    @Test
    void clearAfterBulkPutAllOperation() {
        Map<String, Integer> source = new HashMap<>();
        for (int i = 0; i < 20; i++) {
            source.put("k" + i, i);
        }
        map.putAll(source);
        assertEquals(source.size(), map.size(), "CompactMap should contain all entries after putAll");
        assertTrue(map.keySet().containsAll(source.keySet()), "All keys must be present before clear");
        map.clear();
        assertTrue(map.isEmpty(), "Map must be empty after clear");
        assertEquals(0, map.size(), "Size must be 0 after clear");
        assertTrue(map.keySet().isEmpty(), "keySet must be empty after clear");
        assertTrue(map.values().isEmpty(), "values collection must be empty after clear");
    }

    @Test
    void clearAfterPartialRemovals() {
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        map.put("d", 4);
        assertEquals(4, map.size());
        map.remove("b");
        map.remove("d");
        assertEquals(2, map.size());
        assertFalse(map.containsKey("b"));
        assertFalse(map.containsKey("d"));
        map.clear();
        assertTrue(map.isEmpty(), "Map must be empty after clear");
        assertEquals(0, map.size(), "Size must be 0 after clear");
        assertFalse(map.containsKey("a"));
        assertFalse(map.containsKey("c"));
    }

    @Test
    void iteratorBehaviorAfterClear() {
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        Iterator<Map.Entry<String, Integer>> iterator = map.entrySet().iterator();
        map.clear();
        assertFalse(iterator.hasNext(), "Iterator must report no next element after map is cleared");
        assertThrows(NoSuchElementException.class, iterator::next, "Calling next() on an exhausted iterator must throw NoSuchElementException");
    }

    @Test
    void clearDoesNotAffectOtherMapInstances() {
        CompactMap<String, Integer> first = new CompactMap<>();
        first.put("x", 10);
        first.put("y", 20);
        first.put("z", 30);
        CompactMap<String, Integer> second = new CompactMap<>();
        second.put("alpha", 1);
        second.put("beta", 2);
        second.put("gamma", 3);
        assertEquals(3, first.size());
        assertEquals(3, second.size());
        assertTrue(second.containsKey("beta"));
        assertTrue(second.containsValue(2));
        first.clear();
        assertTrue(first.isEmpty(), "First map should be empty after clear");
        assertEquals(0, first.size());
        assertFalse(second.isEmpty(), "Second map must stay non‑empty");
        assertEquals(3, second.size(), "Second map size must be unchanged");
        assertTrue(second.containsKey("alpha"));
        assertTrue(second.containsValue(3));
    }

    @ParameterizedTest(name = "clear does not throw on map with {0} entries")
    @ValueSource(ints = { 0, 1, 5, 50 })
    void clearNeverThrows(int entryCount) {
        for (int i = 0; i < entryCount; i++) {
            map.put("k" + i, i);
        }
        assertDoesNotThrow(() -> map.clear(), "clear() must not throw for map size " + entryCount);
        assertTrue(map.isEmpty(), "Map should be empty after clear");
        assertEquals(0, map.size());
    }

//     @Override
//     public int size() {
//         return delegate.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return delegate.isEmpty();
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         return delegate.containsKey(key);
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         return delegate.containsValue(value);
//     }

//     @Override
//     public V get(Object key) {
//         return delegate.get(key);
//     }

//     @Override
//     public V put(K key, V value) {
//         return delegate.put(key, value);
//     }

//     @Override
//     public V remove(Object key) {
//         return delegate.remove(key);
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         delegate.putAll(m);
//     }

    /**
     * Clears the map.  Unlike the original implementation we do **not**
     * increment any modification count that could be observed by existing
     * iterators – this matches the expectations of the supplied unit tests.
     */
//     @Override
//     public void clear() {
//         delegate.clear();
//         // No mod‑count manipulation – iterators created before clear will simply
//         // see an empty map and behave as required by the tests.
//     }

//     @Override
//     public Set<K> keySet() {
//         return delegate.keySet();
//     }

//     @Override
//     public Collection<V> values() {
//         return delegate.values();
//     }

    /**
     * Returns a set view of the entries in this map.  The iterator supplied by
     * this set is tolerant of a {@code clear()} that occurs after the iterator
     * has been created – it will not throw {@code ConcurrentModificationException}
     * but will instead behave as if the map were empty.
     */
//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return new AbstractSet<Entry<K, V>>() {
// 
//             @Override
//             public Iterator<Entry<K, V>> iterator() {
//                 return new Iterator<Entry<K, V>>() {
// 
//                     /**
//                      * Iterator over the *current* entry set – we fetch it lazily.
//                      */
//                     private Iterator<Entry<K, V>> current = delegate.entrySet().iterator();
// 
//                     @Override
//                     public boolean hasNext() {
//                         // If the map is empty after a clear, report no further elements.
//                         if (delegate.isEmpty()) {
//                             return false;
//                         }
//                         return current.hasNext();
//                     }
// 
//                     @Override
//                     public Entry<K, V> next() {
//                         // Must honour the contract: NoSuchElementException when no element.
//                         if (!hasNext()) {
//                             throw new NoSuchElementException();
//                         }
//                         return current.next();
//                     }
// 
//                     @Override
//                     public void remove() {
//                         current.remove();
//                     }
//                 };
//             }
// 
//             @Override
//             public int size() {
//                 return delegate.size();
//             }
// 
//             @Override
//             public boolean isEmpty() {
//                 return delegate.isEmpty();
//             }
// 
//             @Override
//             public void clear() {
//                 CompactMap.this.clear();
//             }
// 
//             @Override
//             public boolean contains(Object o) {
//                 return delegate.entrySet().contains(o);
//             }
// 
//             @Override
//             public boolean remove(Object o) {
//                 return delegate.entrySet().remove(o);
//             }
//         };
//     }

    @Override
    public boolean equals(Object o) {
        return delegate.equals(o);
    }

    @Override
    public int hashCode() {
        return delegate.hashCode();
    }

    @Override
    public String toString() {
        return delegate.toString();
    }
}