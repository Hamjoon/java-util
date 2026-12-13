package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TrackingMap_containsValue_Test {

    @Mock
    private Map<String, Integer> // mocked dependency
    mockInternalMap;

    // class under test
    private TrackingMap<String, Integer> trackingMap;

    /**
     * Helper class with overridden {@code equals} to test equality‑vs‑identity handling.
     */
    static class CustomValue {

        private final String id;

        CustomValue(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof CustomValue))
                return false;
            CustomValue that = (CustomValue) o;
            return Objects.equals(id, that.id);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }
    }

    /* -------------------------------------------------------------
     *  Custom Map implementations that deliberately throw exceptions
     * ------------------------------------------------------------- */
    static class ClassCastThrowingMap<K, V> implements Map<K, V> {

        @Override
        public boolean containsValue(Object value) {
            throw new ClassCastException("forced");
        }

        // Minimal stub implementations for the remaining Map methods
        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public boolean containsKey(Object key) {
            return false;
        }

        @Override
        public V get(Object key) {
            return null;
        }

        @Override
        public V put(K key, V value) {
            return null;
        }

        @Override
        public V remove(Object key) {
            return null;
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
        }

        @Override
        public void clear() {
        }

        @Override
        public Set<K> keySet() {
            return Collections.emptySet();
        }

        @Override
        public Collection<V> values() {
            return Collections.emptyList();
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return Collections.emptySet();
        }
    }

    static class IllegalArgumentThrowingMap<K, V> implements Map<K, V> {

        @Override
        public boolean containsValue(Object value) {
            if (value instanceof Integer && ((Integer) value) > 10) {
                throw new IllegalArgumentException("value too large");
            }
            return false;
        }

        // Stub methods
        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public boolean containsKey(Object key) {
            return false;
        }

        @Override
        public V get(Object key) {
            return null;
        }

        @Override
        public V put(K key, V value) {
            return null;
        }

        @Override
        public V remove(Object key) {
            return null;
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
        }

        @Override
        public void clear() {
        }

        @Override
        public Set<K> keySet() {
            return Collections.emptySet();
        }

        @Override
        public Collection<V> values() {
            return Collections.emptyList();
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return Collections.emptySet();
        }
    }

    static class RuntimeThrowingMap<K, V> implements Map<K, V> {

        @Override
        public boolean containsValue(Object value) {
            throw new RuntimeException("forced runtime exception");
        }

        // Stub methods
        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public boolean containsKey(Object key) {
            return false;
        }

        @Override
        public V get(Object key) {
            return null;
        }

        @Override
        public V put(K key, V value) {
            return null;
        }

        @Override
        public V remove(Object key) {
            return null;
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
        }

        @Override
        public void clear() {
        }

        @Override
        public Set<K> keySet() {
            return Collections.emptySet();
        }

        @Override
        public Collection<V> values() {
            return Collections.emptyList();
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return Collections.emptySet();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // By default the tests use a mocked internal map; individual tests may replace it.
        trackingMap = new TrackingMap<>(mockInternalMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock so that each test starts with a clean slate
        reset(mockInternalMap);
    }

    private static Stream<Arguments> differentTypeProvider() {
        return Stream.of(// exact type match
        Arguments.of(42, true), // different type, should not match
        Arguments.of("42", false));
    }

    @Test
    void containsValue_delegatesToInternalMap_andReturnsTrue() {
        // GIVEN
        String searchedValue = "42";
        when(mockInternalMap.containsValue(searchedValue)).thenReturn(true);
        // WHEN
        boolean result = trackingMap.containsValue(searchedValue);
        // THEN
        assertTrue(result, "TrackingMap should return true when the internal map reports the value is present");
        verify(mockInternalMap, times(1)).containsValue(searchedValue);
    }

    @Test
    void containsValue_delegatesToInternalMap_andReturnsFalse() {
        // GIVEN
        String searchedValue = "not-present";
        when(mockInternalMap.containsValue(searchedValue)).thenReturn(false);
        // WHEN
        boolean result = trackingMap.containsValue(searchedValue);
        // THEN
        assertFalse(result, "TrackingMap should return false when the internal map reports the value is absent");
        verify(mockInternalMap, times(1)).containsValue(searchedValue);
    }

    @Test
    void containsValue_handlesNullArgument() {
        // GIVEN
        when(mockInternalMap.containsValue(null)).thenReturn(false);
        // WHEN
        boolean result = trackingMap.containsValue(null);
        // THEN
        assertFalse(result, "TrackingMap should correctly forward a null argument to the internal map");
        verify(mockInternalMap, times(1)).containsValue(null);
    }

    @Test
    void constructorRejectsNullMap() {
        // GIVEN / WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new TrackingMap<String, Integer>(null));
        assertEquals("Cannot construct a TrackingMap() with null", ex.getMessage());
    }

    @Test
    void containsValue_internalMapIsNull_throwsNullPointerException() throws Exception {
        // GIVEN – a normal TrackingMap instance
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        // Use reflection to set the private internalMap field to null
        Field field = TrackingMap.class.getDeclaredField("internalMap");
        field.setAccessible(true);
        field.set(map, null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> map.containsValue("any"), "Calling containsValue when internalMap is null should throw NPE");
    }

    @Test
    void containsValue_onEmptyWrappedMap_returnsFalse() {
        // GIVEN – an empty backing map
        TrackingMap<String, String> emptyMap = new TrackingMap<>(new HashMap<>());
        // WHEN
        boolean result = emptyMap.containsValue("anyValue");
        // THEN
        assertFalse(result, "Empty wrapped map must always return false for containsValue");
    }

    @Test
    void containsValue_duplicateValues_returnsTrue() {
        // GIVEN – two different keys map to the same value "shared"
        Map<String, String> backing = new HashMap<>();
        backing.put("k1", "shared");
        backing.put("k2", "shared");
        TrackingMap<String, String> map = new TrackingMap<>(backing);
        // WHEN
        boolean result = map.containsValue("shared");
        // THEN
        assertTrue(result, "containsValue should be true when the value appears under multiple keys");
    }

    @Test
    void containsValue_equalityVsIdentity_trueWhenEqual() {
        // GIVEN – map stores a CustomValue instance
        CustomValue stored = new CustomValue("key1");
        Map<Integer, CustomValue> backing = new HashMap<>();
        backing.put(1, stored);
        TrackingMap<Integer, CustomValue> map = new TrackingMap<>(backing);
        // WHEN – a different instance that is equal is queried
        CustomValue query = new CustomValue("key1");
        boolean result = map.containsValue(query);
        // THEN
        assertTrue(result, "containsValue should return true when an equal (but not identical) value exists");
    }

    @Test
    void containsValue_afterRemoval_returnsFalse() {
        // GIVEN – map initially contains the value "toBeRemoved"
        Map<String, String> backing = new HashMap<>();
        backing.put("a", "toBeRemoved");
        TrackingMap<String, String> map = new TrackingMap<>(backing);
        // WHEN – remove the key and query again
        map.remove("a");
        boolean result = map.containsValue("toBeRemoved");
        // THEN
        assertFalse(result, "After removal of the associated key, containsValue should be false");
    }

    @Test
    void containsValue_afterClear_returnsFalse() {
        // GIVEN – map with several entries
        Map<String, Integer> backing = new HashMap<>();
        backing.put("x", 1);
        backing.put("y", 2);
        TrackingMap<String, Integer> map = new TrackingMap<>(backing);
        // WHEN – clear the map and query a previous value
        map.clear();
        boolean result = map.containsValue(1);
        // THEN
        assertFalse(result, "After clear(), containsValue must return false for any previously present value");
    }

    /* -------------------------------------------------------------
     *  Parameterized test for different type handling
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => value={0}, expected={1}")
    @MethodSource("differentTypeProvider")
    void containsValue_differentTypeHandling(Object value, boolean expected) {
        // GIVEN – map stores an Integer 42
        Map<String, Integer> backing = new HashMap<>();
        backing.put("int", 42);
        TrackingMap<String, Integer> map = new TrackingMap<>(backing);
        // WHEN
        boolean result = map.containsValue(value);
        // THEN
        assertEquals(expected, result, () -> "containsValue with value [" + value + "] should be " + expected);
    }

    @Test
    void containsValue_selfReferenceValue_returnsTrue() {
        // GIVEN – map entry points to the TrackingMap instance itself
        TrackingMap<String, Object> map = new TrackingMap<>(new HashMap<>());
        // value is the map itself
        map.put("self", map);
        // WHEN
        boolean result = map.containsValue(map);
        // THEN
        assertTrue(result, "containsValue should detect a self‑reference value correctly");
    }

    @Test
    void containsValue_concurrentHashMap_nullValue_throwsNullPointerException() {
        // GIVEN – ConcurrentHashMap does not permit null values
        Map<String, String> concurrentMap = new ConcurrentHashMap<>();
        TrackingMap<String, String> map = new TrackingMap<>(concurrentMap);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> map.containsValue(null), "ConcurrentHashMap.containsValue(null) should propagate NPE");
    }

    @Test
    void containsValue_hashtable_nullValue_throwsNullPointerException() {
        // GIVEN – Hashtable does not permit null values
        Map<String, String> hashtable = new Hashtable<>();
        TrackingMap<String, String> map = new TrackingMap<>(hashtable);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> map.containsValue(null), "Hashtable.containsValue(null) should propagate NPE");
    }

    @Test
    void containsValue_customMapThrowsClassCastException_propagates() {
        // GIVEN
        TrackingMap<String, String> map = new TrackingMap<>(new ClassCastThrowingMap<>());
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> map.containsValue("someString"), "Exception from internal map must propagate unchanged");
    }

    @Test
    void containsValue_customMapThrowsIllegalArgumentException_propagates() {
        // GIVEN
        TrackingMap<String, Integer> map = new TrackingMap<>(new IllegalArgumentThrowingMap<>());
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> map.containsValue(42), "IllegalArgumentException from internal map must be propagated");
        assertEquals("value too large", ex.getMessage());
    }

    @Test
    void containsValue_customMapThrowsRuntimeException_propagates() {
        // GIVEN
        TrackingMap<String, String> map = new TrackingMap<>(new RuntimeThrowingMap<>());
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> map.containsValue("trigger"), "RuntimeException from internal map must be propagated");
        assertEquals("forced runtime exception", ex.getMessage());
    }
}
