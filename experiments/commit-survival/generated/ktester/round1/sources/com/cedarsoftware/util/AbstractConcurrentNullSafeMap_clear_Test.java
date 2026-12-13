package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.concurrent.*;
import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_clear_Test {

    /**
     * Mocked internal map for interaction verification.
     */
    @Mock
    private ConcurrentMap<Object, Object> mockInternalMap;

    /**
     * Instance under test that uses the mocked internal map.
     */
    private TestConcurrentNullSafeMap<String, String> mapWithMock;

    /**
     * Instance under test that uses a real ConcurrentHashMap.
     */
    private TestConcurrentNullSafeMap<String, String> mapWithReal;

    /**
     * Concrete implementation used only for testing.
     */
    private static final class TestConcurrentNullSafeMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        TestConcurrentNullSafeMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }
    }

    /**
     * Minimal implementation – only clear() is relevant for this test.
     * It throws a NullPointerException to verify propagation.
     */
    private static final class NPEConcurrentMap implements ConcurrentMap<Object, Object> {

        // The rest of the methods delegate to an internal map to satisfy the interface
        private final ConcurrentMap<Object, Object> delegate = new ConcurrentHashMap<>();

        @Override
        public void clear() {
            throw new NullPointerException("forced NPE");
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
        public Object get(Object key) {
            return delegate.get(key);
        }

        @Override
        public Object put(Object key, Object value) {
            return delegate.put(key, value);
        }

        @Override
        public Object remove(Object key) {
            return delegate.remove(key);
        }

        @Override
        public void putAll(Map<? extends Object, ? extends Object> m) {
            delegate.putAll(m);
        }

        @Override
        public Set<Object> keySet() {
            return delegate.keySet();
        }

        @Override
        public Collection<Object> values() {
            return delegate.values();
        }

        @Override
        public Set<Entry<Object, Object>> entrySet() {
            return delegate.entrySet();
        }

        @Override
        public Object putIfAbsent(Object key, Object value) {
            return delegate.putIfAbsent(key, value);
        }

        @Override
        public boolean remove(Object key, Object value) {
            return delegate.remove(key, value);
        }

        @Override
        public boolean replace(Object key, Object oldValue, Object newValue) {
            return delegate.replace(key, oldValue, newValue);
        }

        @Override
        public Object replace(Object key, Object value) {
            return delegate.replace(key, value);
        }

        @Override
        public Object computeIfAbsent(Object key, Function<? super Object, ? extends Object> mappingFunction) {
            return delegate.computeIfAbsent(key, mappingFunction);
        }

        @Override
        public Object computeIfPresent(Object key, BiFunction<? super Object, ? super Object, ? extends Object> remappingFunction) {
            return delegate.computeIfPresent(key, remappingFunction);
        }

        @Override
        public Object compute(Object key, BiFunction<? super Object, ? super Object, ? extends Object> remappingFunction) {
            return delegate.compute(key, remappingFunction);
        }

        @Override
        public Object merge(Object key, Object value, BiFunction<? super Object, ? super Object, ? extends Object> remappingFunction) {
            return delegate.merge(key, value, remappingFunction);
        }
    }

    /**
     * Implementation that throws {@link UnsupportedOperationException}
     * from {@link #clear()} to test exception propagation.
     */
    private static final class UnsupportedConcurrentMap implements ConcurrentMap<Object, Object> {

        private final ConcurrentMap<Object, Object> delegate = new ConcurrentHashMap<>();

        @Override
        public void clear() {
            throw new UnsupportedOperationException("clear not supported");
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
        public Object get(Object key) {
            return delegate.get(key);
        }

        @Override
        public Object put(Object key, Object value) {
            return delegate.put(key, value);
        }

        @Override
        public Object remove(Object key) {
            return delegate.remove(key);
        }

        @Override
        public void putAll(Map<? extends Object, ? extends Object> m) {
            delegate.putAll(m);
        }

        @Override
        public Set<Object> keySet() {
            return delegate.keySet();
        }

        @Override
        public Collection<Object> values() {
            return delegate.values();
        }

        @Override
        public Set<Entry<Object, Object>> entrySet() {
            return delegate.entrySet();
        }

        @Override
        public Object putIfAbsent(Object key, Object value) {
            return delegate.putIfAbsent(key, value);
        }

        @Override
        public boolean remove(Object key, Object value) {
            return delegate.remove(key, value);
        }

        @Override
        public boolean replace(Object key, Object oldValue, Object newValue) {
            return delegate.replace(key, oldValue, newValue);
        }

        @Override
        public Object replace(Object key, Object value) {
            return delegate.replace(key, value);
        }

        @Override
        public Object computeIfAbsent(Object key, Function<? super Object, ? extends Object> mappingFunction) {
            return delegate.computeIfAbsent(key, mappingFunction);
        }

        @Override
        public Object computeIfPresent(Object key, BiFunction<? super Object, ? super Object, ? extends Object> remappingFunction) {
            return delegate.computeIfPresent(key, remappingFunction);
        }

        @Override
        public Object compute(Object key, BiFunction<? super Object, ? super Object, ? extends Object> remappingFunction) {
            return delegate.compute(key, remappingFunction);
        }

        @Override
        public Object merge(Object key, Object value, BiFunction<? super Object, ? super Object, ? extends Object> remappingFunction) {
            return delegate.merge(key, value, remappingFunction);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create the map that delegates to the mock – this is the object whose
        // clear() method we will verify.
        mapWithMock = new TestConcurrentNullSafeMap<>(mockInternalMap);
        // Create a map backed by a real ConcurrentHashMap for functional testing.
        ConcurrentMap<Object, Object> realInternal = new ConcurrentHashMap<>();
        mapWithReal = new TestConcurrentNullSafeMap<>(realInternal);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to avoid cross‑test contamination.
        reset(mockInternalMap);
    }

    @Test
    @DisplayName("clear() should delegate to internalMap.clear()")
    void clearDelegatesToInternalMap() {
        // GIVEN – mapWithMock is already constructed with a Mockito mock.
        // WHEN
        mapWithMock.clear();
        // THEN – verify that the internal map's clear method was invoked exactly once.
        verify(mockInternalMap, times(1)).clear();
        verifyNoMoreInteractions(mockInternalMap);
    }

    @Test
    @DisplayName("clear() should remove all entries from the map")
    void clearRemovesAllEntries() {
        // GIVEN
        mapWithReal.put("key1", "value1");
        mapWithReal.put("key2", "value2");
        assertEquals(2, mapWithReal.size(), "Pre‑condition: map should contain two entries");
        assertFalse(mapWithReal.isEmpty(), "Pre‑condition: map should not be empty");
        // WHEN
        mapWithReal.clear();
        // THEN
        assertTrue(mapWithReal.isEmpty(), "Map should be empty after clear()");
        assertEquals(0, mapWithReal.size(), "Size should be zero after clear()");
        // Also verify that the underlying internal map is empty.
        assertTrue(((ConcurrentHashMap<?, ?>) mapWithReal.internalMap).isEmpty(), "Underlying internal map should also be empty");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("clear() on an empty map leaves it empty")
    void clearOnEmptyMap() {
        // Pre‑condition: freshly created map is empty
        assertEquals(0, mapWithReal.size());
        assertTrue(mapWithReal.isEmpty());
        // WHEN
        mapWithReal.clear();
        // THEN
        assertEquals(0, mapWithReal.size(), "Size must remain 0 after clear()");
        assertTrue(mapWithReal.isEmpty(), "isEmpty() must remain true after clear()");
        assertFalse(mapWithReal.containsKey("anyKey"), "containsKey should be false");
        assertFalse(mapWithReal.containsValue("anyValue"), "containsValue should be false");
        assertNull(mapWithReal.get("anyKey"), "get() should return null");
        assertEquals("default", mapWithReal.getOrDefault("anyKey", "default"), "getOrDefault should return supplied default");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("clear() on a populated map empties it and removes all entries")
    void clearOnPopulatedMap() {
        // GIVEN – three entries, one with a null key and one with a null value
        mapWithReal.put("k1", "v1");
        mapWithReal.put(null, "vNullKey");
        mapWithReal.put("kNullVal", null);
        assertEquals(3, mapWithReal.size(), "Pre‑condition: map should have 3 entries");
        // WHEN
        mapWithReal.clear();
        // THEN – size and emptiness
        assertEquals(0, mapWithReal.size(), "Size after clear should be 0");
        assertTrue(mapWithReal.isEmpty(), "Map should be empty after clear");
        // THEN – containment checks
        assertFalse(mapWithReal.containsKey("k1"));
        assertFalse(mapWithReal.containsKey(null));
        assertFalse(mapWithReal.containsValue("v1"));
        assertFalse(mapWithReal.containsValue(null));
        // THEN – get semantics
        assertNull(mapWithReal.get("k1"));
        assertNull(mapWithReal.get(null));
        assertNull(mapWithReal.get("kNullVal"));
    }

    @Test
    @DisplayName("clear() never throws even when internal map holds masked entries")
    void clearNeverThrows() {
        // GIVEN – map with masked (null) entries
        mapWithReal.put(null, null);
        mapWithReal.put("a", null);
        mapWithReal.put(null, "b");
        // WHEN / THEN – should complete without exception
        assertDoesNotThrow(() -> mapWithReal.clear(), "clear() must not throw any exception even with masked entries");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("clear() is idempotent")
    void clearIdempotence() {
        // GIVEN – populate map
        mapWithReal.put("x", "1");
        mapWithReal.put("y", "2");
        // first clear
        mapWithReal.clear();
        assertEquals(0, mapWithReal.size());
        assertTrue(mapWithReal.isEmpty());
        // WHEN – second clear
        mapWithReal.clear();
        // THEN – state unchanged
        assertEquals(0, mapWithReal.size(), "Size after second clear should stay 0");
        assertTrue(mapWithReal.isEmpty(), "isEmpty after second clear should stay true");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("clear() propagates UnsupportedOperationException from unmodifiable internal map")
    void clearPropagatesUnsupportedOperationException() {
        // GIVEN – a ConcurrentMap whose clear() throws UnsupportedOperationException
        ConcurrentMap<Object, Object> unmodifiable = new UnsupportedConcurrentMap();
        TestConcurrentNullSafeMap<String, String> map = new TestConcurrentNullSafeMap<>(unmodifiable);
        // WHEN / THEN – clear should throw the same exception
        assertThrows(UnsupportedOperationException.class, map::clear, "clear() must propagate UnsupportedOperationException");
    }

    @Test
    @DisplayName("clear() propagates NullPointerException from internal map")
    void clearPropagatesNullPointerException() {
        TestConcurrentNullSafeMap<String, String> map = new TestConcurrentNullSafeMap<>(new NPEConcurrentMap());
        assertThrows(NullPointerException.class, map::clear, "clear() must propagate NullPointerException from internal map");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("clear() propagates generic RuntimeException from internal map")
    void clearPropagatesRuntimeException() {
        // GIVEN – mock that throws RuntimeException on clear()
        @SuppressWarnings("unchecked")
        ConcurrentMap<Object, Object> throwingMap = mock(ConcurrentMap.class);
        doThrow(new RuntimeException("forced runtime")).when(throwingMap).clear();
        TestConcurrentNullSafeMap<String, String> map = new TestConcurrentNullSafeMap<>(throwingMap);
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, map::clear, "clear() must propagate RuntimeException");
        assertEquals("forced runtime", ex.getMessage());
    }
}
