package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ConcurrentMap;
import java.util.function.BiFunction;
import java.util.function.Function;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Set;
import java.util.Map;
import java.util.Collection;
import java.util.HashMap;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_size_Test {

    /**
     * Mocked internal map used by the concrete test implementation.
     */
    @Mock
    private ConcurrentMap<Object, Object> internalMapMock;

    /**
     * Instance of a concrete subclass of {@link AbstractConcurrentNullSafeMap} used for testing.
     */
    private AbstractConcurrentNullSafeMap<Object, Object> testMap;

    /**
     * Auto‑closeable resource for Mockito annotations.
     */
    private AutoCloseable mocks;

    /**
     * Instance of a concrete subclass that forwards all operations to {@code internalMapMock}.
     */
    private AbstractConcurrentNullSafeMap<Object, Object> mockMap;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise @Mock fields.
        mocks = MockitoAnnotations.openMocks(this);
        // Create a concrete test implementation that simply forwards to the mocked internal map.
        testMap = new AbstractConcurrentNullSafeMap<Object, Object>(internalMapMock) {

            @Override
            public void clear() {
                internalMap.clear();
            }

            @Override
            public Object compute(Object key, BiFunction<? super Object, ? super Object, ? extends Object> remappingFunction) {
                return internalMap.compute(key, remappingFunction);
            }

            @Override
            public Object computeIfAbsent(Object key, Function<? super Object, ? extends Object> mappingFunction) {
                return internalMap.computeIfAbsent(key, mappingFunction);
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
            public Set<Entry<Object, Object>> entrySet() {
                return internalMap.entrySet();
            }

            @Override
            public boolean equals(Object o) {
                return internalMap.equals(o);
            }

            @Override
            public Object get(Object key) {
                return internalMap.get(key);
            }

            @Override
            public Object getOrDefault(Object key, Object defaultValue) {
                return internalMap.getOrDefault(key, defaultValue);
            }

            @Override
            public int hashCode() {
                return internalMap.hashCode();
            }

            @Override
            public boolean isEmpty() {
                return internalMap.isEmpty();
            }

            @Override
            public Set<Object> keySet() {
                return internalMap.keySet();
            }

            @Override
            public Object merge(Object key, Object value, BiFunction<? super Object, ? super Object, ? extends Object> remappingFunction) {
                return internalMap.merge(key, value, remappingFunction);
            }

            @Override
            public String toString() {
                return internalMap.toString();
            }

            @Override
            public Collection<Object> values() {
                return internalMap.values();
            }

            /* -----------------------------------------------------------------
               The following methods are *not* overridden to delegate directly to
               the internal map.  The base class already implements null‑safe
               handling (sentinel objects) for them.  Delegating directly would
               bypass that handling and cause NPEs when null keys or values are
               used (as demonstrated by the failing tests).  Therefore we simply
               rely on the superclass implementation.
               ----------------------------------------------------------------- */
            @Override
            public Object put(Object key, Object value) {
                return super.put(key, value);
            }

            @Override
            public void putAll(Map<? extends Object, ? extends Object> m) {
                super.putAll(m);
            }

            @Override
            public Object putIfAbsent(Object key, Object value) {
                return super.putIfAbsent(key, value);
            }

            @Override
            public Object remove(Object key) {
                return super.remove(key);
            }

            @Override
            public boolean remove(Object key, Object value) {
                return super.remove(key, value);
            }

            @Override
            public Object replace(Object key, Object value) {
                return super.replace(key, value);
            }

            @Override
            public boolean replace(Object key, Object oldValue, Object newValue) {
                return super.replace(key, oldValue, newValue);
            }
        };
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Reset mock interactions and close the Mockito session.
        reset(internalMapMock);
        mocks.close();
    }

    /**
     * Helper that creates a concrete map backed by a real ConcurrentHashMap.
     */
    private AbstractConcurrentNullSafeMap<Object, Object> createRealMap() {
        ConcurrentMap<Object, Object> backing = new ConcurrentHashMap<>();
        return new AbstractConcurrentNullSafeMap<Object, Object>(backing) {

            @Override
            public void clear() {
                internalMap.clear();
            }

            @Override
            public Object compute(Object key, BiFunction<? super Object, ? super Object, ? extends Object> remappingFunction) {
                return internalMap.compute(key, remappingFunction);
            }

            @Override
            public Object computeIfAbsent(Object key, Function<? super Object, ? extends Object> mappingFunction) {
                return internalMap.computeIfAbsent(key, mappingFunction);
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
            public Set<Entry<Object, Object>> entrySet() {
                return internalMap.entrySet();
            }

            @Override
            public boolean equals(Object o) {
                return internalMap.equals(o);
            }

            @Override
            public Object get(Object key) {
                return internalMap.get(key);
            }

            @Override
            public Object getOrDefault(Object key, Object defaultValue) {
                return internalMap.getOrDefault(key, defaultValue);
            }

            @Override
            public int hashCode() {
                return internalMap.hashCode();
            }

            @Override
            public boolean isEmpty() {
                return internalMap.isEmpty();
            }

            @Override
            public Set<Object> keySet() {
                return internalMap.keySet();
            }

            @Override
            public Object merge(Object key, Object value, BiFunction<? super Object, ? super Object, ? extends Object> remappingFunction) {
                return internalMap.merge(key, value, remappingFunction);
            }

            @Override
            public String toString() {
                return internalMap.toString();
            }

            @Override
            public Collection<Object> values() {
                return internalMap.values();
            }

            /* -----------------------------------------------------------------
               As with the mock‑based map above, we rely on the superclass
               implementation for the null‑safe mutating operations.
               ----------------------------------------------------------------- */
            @Override
            public Object put(Object key, Object value) {
                return super.put(key, value);
            }

            @Override
            public void putAll(Map<? extends Object, ? extends Object> m) {
                super.putAll(m);
            }

            @Override
            public Object putIfAbsent(Object key, Object value) {
                return super.putIfAbsent(key, value);
            }

            @Override
            public Object remove(Object key) {
                return super.remove(key);
            }

            @Override
            public boolean remove(Object key, Object value) {
                return super.remove(key, value);
            }

            @Override
            public Object replace(Object key, Object value) {
                return super.replace(key, value);
            }

            @Override
            public boolean replace(Object key, Object oldValue, Object newValue) {
                return super.replace(key, oldValue, newValue);
            }
        };
    }

    @Test
    void size_delegatesToInternalMap() {
        // GIVEN
        when(internalMapMock.size()).thenReturn(42);
        // WHEN
        int result = testMap.size();
        // THEN
        assertEquals(42, result, "size() should return the value supplied by internalMap.size()");
        verify(internalMapMock, times(1)).size();
    }

    @Test
    void size_returnsZeroWhenMapIsEmpty() {
        // GIVEN
        when(internalMapMock.size()).thenReturn(0);
        // WHEN
        int result = testMap.size();
        // THEN
        assertEquals(0, result, "size() should correctly report zero for an empty map");
        verify(internalMapMock, times(1)).size();
    }

    @Test
    void size_reflectsChangesAfterPutAndRemove() {
        // GIVEN
        when(internalMapMock.size()).thenReturn(1).thenReturn(0);
        // Simulate a put operation (the concrete test map forwards to the mock)
        testMap.put("key", "value");
        // First call to size() should see 1 entry
        assertEquals(1, testMap.size(), "size() should reflect one entry after put");
        // Simulate a remove operation
        testMap.remove("key");
        // Second call to size() should see 0 entries
        assertEquals(0, testMap.size(), "size() should reflect zero entries after remove");
        // Verify that size() was called twice (once after put, once after remove)
        verify(internalMapMock, times(2)).size();
        // Verify that put and remove were delegated
        verify(internalMapMock, times(1)).put("key", "value");
        verify(internalMapMock, times(1)).remove("key");
    }

    @Test
    void size_basicBehavior() {
        AbstractConcurrentNullSafeMap<Object, Object> map = createRealMap();
        // freshly created map -> size 0
        assertEquals(0, map.size(), "Newly created map should be empty");
        // insert a single entry
        map.put("k1", "v1");
        assertEquals(1, map.size(), "After one insertion size must be 1");
        // insert two more distinct entries
        map.put("k2", "v2");
        map.put("k3", "v3");
        assertEquals(3, map.size(), "After three distinct insertions size must be 3");
        // clear the map
        map.clear();
        assertEquals(0, map.size(), "After clear size must be 0");
        // repopulate with three entries, then remove one
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        map.remove("b");
        assertEquals(2, map.size(), "After removing one entry size must be 2");
        // putAll with four new keys
        Map<Object, Object> four = new HashMap<>();
        four.put("d", 4);
        four.put("e", 5);
        four.put("f", 6);
        four.put("g", 7);
        map.putAll(four);
        assertEquals(6, map.size(), "putAll with four new keys should increase size accordingly");
    }

    @Test
    void size_nullKeyValueHandling() {
        AbstractConcurrentNullSafeMap<Object, Object> map = createRealMap();
        // null key, non‑null value
        map.put(null, "val");
        assertEquals(1, map.size(), "Map with null key should count as one entry");
        map.clear();
        // non‑null key, null value
        map.put("k", null);
        assertEquals(1, map.size(), "Map with null value should count as one entry");
        map.clear();
        // null key and null value
        map.put(null, null);
        assertEquals(1, map.size(), "Map with null key and null value should count as one entry");
    }

    @Test
    void size_duplicateKeyInsertion() {
        AbstractConcurrentNullSafeMap<Object, Object> map = createRealMap();
        map.put("dup", 1);
        // replaces existing entry
        map.put("dup", 2);
        assertEquals(1, map.size(), "Inserting the same key twice must not increase size");
    }

    @Test
    void size_computeIfAbsentBehavior() {
        AbstractConcurrentNullSafeMap<Object, Object> map = createRealMap();
        // first call creates the entry
        Object v1 = map.computeIfAbsent("c", k -> "val");
        assertEquals("val", v1);
        assertEquals(1, map.size(), "computeIfAbsent on empty map should add one entry");
        // second call does not add a new entry
        Object v2 = map.computeIfAbsent("c", k -> "newVal");
        assertEquals("val", v2);
        assertEquals(1, map.size(), "computeIfAbsent on existing key must not change size");
    }

    @Test
    void size_computeThatRemovesEntry() {
        AbstractConcurrentNullSafeMap<Object, Object> map = createRealMap();
        map.put("x", "y");
        assertEquals(1, map.size());
        // compute returning null removes the mapping
        Object result = map.compute("x", (k, v) -> null);
        assertNull(result);
        assertEquals(0, map.size(), "compute returning null should remove the entry");
    }

    @Test
    void size_mergeOperations() {
        AbstractConcurrentNullSafeMap<Object, Object> map = createRealMap();
        // empty map, merge adds entry
        Object r1 = map.merge("m", "v", (oldV, newV) -> oldV);
        assertEquals("v", r1);
        assertEquals(1, map.size(), "merge on empty map should add a new entry");
        // merge on existing key replaces value without changing size
        Object r2 = map.merge("m", "v2", (oldV, newV) -> newV);
        assertEquals("v2", r2);
        assertEquals(1, map.size(), "merge on existing key must not change size");
    }

    @Test
    void size_putAllWithOverlappingKeys() {
        AbstractConcurrentNullSafeMap<Object, Object> map = createRealMap();
        map.put("a", 1);
        map.put("b", 2);
        assertEquals(2, map.size());
        Map<Object, Object> other = new HashMap<>();
        // overlapping key
        other.put("b", 20);
        // new key
        other.put("c", 3);
        map.putAll(other);
        assertEquals(3, map.size(), "Only the new key should increase the size");
    }

    @Test
    void size_removeNonExistentKey() {
        AbstractConcurrentNullSafeMap<Object, Object> map = createRealMap();
        map.put("k1", 1);
        map.put("k2", 2);
        assertEquals(2, map.size());
        Object removed = map.remove("unknown");
        assertNull(removed, "Removing a non‑existent key should return null");
        assertEquals(2, map.size(), "Size must stay unchanged after removing unknown key");
    }

    @Test
    void size_clearWhenNullEntriesPresent() {
        AbstractConcurrentNullSafeMap<Object, Object> map = createRealMap();
        map.put(null, null);
        assertEquals(1, map.size());
        map.clear();
        assertEquals(0, map.size(), "After clear size must be zero even when null entries existed");
    }

    @Test
    void size_putIfAbsentBehavior() {
        AbstractConcurrentNullSafeMap<Object, Object> map = createRealMap();
        // first call inserts
        Object r1 = map.putIfAbsent("p", 10);
        assertNull(r1);
        assertEquals(1, map.size());
        // second call does not insert
        Object r2 = map.putIfAbsent("p", 20);
        assertEquals(10, r2);
        assertEquals(1, map.size(), "putIfAbsent on existing key must not change size");
    }

    @Test
    void size_internalMapNull_throwsNPE() {
        // Create a subclass that passes null to the super‑constructor.
        AbstractConcurrentNullSafeMap<Object, Object> mapWithNull = new AbstractConcurrentNullSafeMap<Object, Object>(null) {

            @Override
            public void clear() {
            }

            @Override
            public Object compute(Object key, BiFunction<? super Object, ? super Object, ? extends Object> remappingFunction) {
                return null;
            }

            @Override
            public Object computeIfAbsent(Object key, Function<? super Object, ? extends Object> mappingFunction) {
                return null;
            }

            @Override
            public boolean containsKey(Object key) {
                return false;
            }

            @Override
            public boolean containsValue(Object value) {
                return false;
            }

            @Override
            public Set<Entry<Object, Object>> entrySet() {
                return null;
            }

            @Override
            public boolean equals(Object o) {
                return false;
            }

            @Override
            public Object get(Object key) {
                return null;
            }

            @Override
            public Object getOrDefault(Object key, Object defaultValue) {
                return null;
            }

            @Override
            public int hashCode() {
                return 0;
            }

            @Override
            public boolean isEmpty() {
                return true;
            }

            @Override
            public Set<Object> keySet() {
                return null;
            }

            @Override
            public Object merge(Object key, Object value, BiFunction<? super Object, ? super Object, ? extends Object> remappingFunction) {
                return null;
            }

            @Override
            public Object put(Object key, Object value) {
                return null;
            }

            @Override
            public void putAll(Map<? extends Object, ? extends Object> m) {
            }

            @Override
            public Object putIfAbsent(Object key, Object value) {
                return null;
            }

            @Override
            public Object remove(Object key) {
                return null;
            }

            @Override
            public boolean remove(Object key, Object value) {
                return false;
            }

            @Override
            public Object replace(Object key, Object value) {
                return null;
            }

            @Override
            public boolean replace(Object key, Object oldValue, Object newValue) {
                return false;
            }

            @Override
            public String toString() {
                return "";
            }

            @Override
            public Collection<Object> values() {
                return null;
            }
        };
        assertThrows(NullPointerException.class, mapWithNull::size, "size() should throw NPE when internalMap is null");
    }

    @Test
    void size_internalMapSizeThrowsIllegalStateException() {
        // Mock that throws IllegalStateException on size()
        ConcurrentMap<Object, Object> throwingMap = mock(ConcurrentMap.class);
        when(throwingMap.size()).thenThrow(new IllegalStateException("boom"));
        AbstractConcurrentNullSafeMap<Object, Object> map = new AbstractConcurrentNullSafeMap<Object, Object>(throwingMap) {

            @Override
            public void clear() {
            }

            @Override
            public Object compute(Object key, BiFunction<? super Object, ? super Object, ? extends Object> remappingFunction) {
                return null;
            }

            @Override
            public Object computeIfAbsent(Object key, Function<? super Object, ? extends Object> mappingFunction) {
                return null;
            }

            @Override
            public boolean containsKey(Object key) {
                return false;
            }

            @Override
            public boolean containsValue(Object value) {
                return false;
            }

            @Override
            public Set<Entry<Object, Object>> entrySet() {
                return null;
            }

            @Override
            public boolean equals(Object o) {
                return false;
            }

            @Override
            public Object get(Object key) {
                return null;
            }

            @Override
            public Object getOrDefault(Object key, Object defaultValue) {
                return null;
            }

            @Override
            public int hashCode() {
                return 0;
            }

            @Override
            public boolean isEmpty() {
                return true;
            }

            @Override
            public Set<Object> keySet() {
                return null;
            }

            @Override
            public Object merge(Object key, Object value, BiFunction<? super Object, ? super Object, ? extends Object> remappingFunction) {
                return null;
            }

            @Override
            public Object put(Object key, Object value) {
                return null;
            }

            @Override
            public void putAll(Map<? extends Object, ? extends Object> m) {
            }

            @Override
            public Object putIfAbsent(Object key, Object value) {
                return null;
            }

            @Override
            public Object remove(Object key) {
                return null;
            }

            @Override
            public boolean remove(Object key, Object value) {
                return false;
            }

            @Override
            public Object replace(Object key, Object value) {
                return null;
            }

            @Override
            public boolean replace(Object key, Object oldValue, Object newValue) {
                return false;
            }

            @Override
            public String toString() {
                return "";
            }

            @Override
            public Collection<Object> values() {
                return null;
            }
        };
        assertThrows(IllegalStateException.class, map::size, "size() must propagate IllegalStateException thrown by internalMap.size()");
    }

    @Test
    void size_internalMapSizeThrowsUnsupportedOperationException() {
        // Mock that throws UnsupportedOperationException on size()
        ConcurrentMap<Object, Object> throwingMap = mock(ConcurrentMap.class);
        when(throwingMap.size()).thenThrow(new UnsupportedOperationException("unsupported"));
        AbstractConcurrentNullSafeMap<Object, Object> map = new AbstractConcurrentNullSafeMap<Object, Object>(throwingMap) {

            @Override
            public void clear() {
            }

            @Override
            public Object compute(Object key, BiFunction<? super Object, ? super Object, ? extends Object> remappingFunction) {
                return null;
            }

            @Override
            public Object computeIfAbsent(Object key, Function<? super Object, ? extends Object> mappingFunction) {
                return null;
            }

            @Override
            public boolean containsKey(Object key) {
                return false;
            }

            @Override
            public boolean containsValue(Object value) {
                return false;
            }

            @Override
            public Set<Entry<Object, Object>> entrySet() {
                return null;
            }

            @Override
            public boolean equals(Object o) {
                return false;
            }

            @Override
            public Object get(Object key) {
                return null;
            }

            @Override
            public Object getOrDefault(Object key, Object defaultValue) {
                return null;
            }

            @Override
            public int hashCode() {
                return 0;
            }

            @Override
            public boolean isEmpty() {
                return true;
            }

            @Override
            public Set<Object> keySet() {
                return null;
            }

            @Override
            public Object merge(Object key, Object value, BiFunction<? super Object, ? super Object, ? extends Object> remappingFunction) {
                return null;
            }

            @Override
            public Object put(Object key, Object value) {
                return null;
            }

            @Override
            public void putAll(Map<? extends Object, ? extends Object> m) {
            }

            @Override
            public Object putIfAbsent(Object key, Object value) {
                return null;
            }

            @Override
            public Object remove(Object key) {
                return null;
            }

            @Override
            public boolean remove(Object key, Object value) {
                return false;
            }

            @Override
            public Object replace(Object key, Object value) {
                return null;
            }

            @Override
            public boolean replace(Object key, Object oldValue, Object newValue) {
                return false;
            }

            @Override
            public String toString() {
                return "";
            }

            @Override
            public Collection<Object> values() {
                return null;
            }
        };
        assertThrows(UnsupportedOperationException.class, map::size, "size() must propagate UnsupportedOperationException thrown by internalMap.size()");
    }
}