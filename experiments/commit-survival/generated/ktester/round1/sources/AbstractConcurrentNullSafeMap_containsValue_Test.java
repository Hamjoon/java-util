package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentMap;
import java.util.function.BiFunction;
import java.util.function.Function;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_containsValue_Test {

    /**
     * The mock that backs the abstract map.
     */
    @Mock
    private ConcurrentMap<Object, Object> internalMap;

    /**
     * Concrete instance used for the tests.
     */
    private ConcreteConcurrentNullSafeMap<String, String> map;

    /* -------------------------------------------------------------
       Helper concrete class – only the methods needed for the test
       are implemented; the rest delegate to the internal map or
       throw UnsupportedOperationException when they are not required.
       ------------------------------------------------------------- */
    private static class ConcreteConcurrentNullSafeMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        ConcreteConcurrentNullSafeMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }

        /* ----- Minimal required implementations ------------------- */
        @Override
        public void clear() {
            internalMap.clear();
        }

        @Override
        public V compute(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V computeIfAbsent(K key, Function<? super K, ? extends V> mappingFunction) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean containsKey(Object key) {
            return internalMap.containsKey(maskNullKey((K) key));
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean equals(Object o) {
            return super.equals(o);
        }

        @Override
        public V get(Object key) {
            return (V) internalMap.get(maskNullKey((K) key));
        }

        @Override
        public V getOrDefault(Object key, V defaultValue) {
            return (V) internalMap.getOrDefault(maskNullKey((K) key), defaultValue);
        }

        @Override
        public int hashCode() {
            return super.hashCode();
        }

        @Override
        public boolean isEmpty() {
            return internalMap.isEmpty();
        }

        @Override
        public Set<K> keySet() {
            throw new UnsupportedOperationException();
        }

        @Override
        protected Object maskNullKey(K key) {
            return key;
        }

        @Override
        protected Object maskNullValue(V value) {
            return value;
        }

        @Override
        public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V put(K key, V value) {
            return (V) internalMap.put(maskNullKey(key), maskNullValue(value));
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
            m.forEach(this::put);
        }

        @Override
        public V putIfAbsent(K key, V value) {
            return (V) internalMap.putIfAbsent(maskNullKey(key), maskNullValue(value));
        }

        @Override
        public V remove(Object key) {
            return (V) internalMap.remove(maskNullKey((K) key));
        }

        @Override
        public boolean remove(Object key, Object value) {
            return internalMap.remove(maskNullKey((K) key), value);
        }

        @Override
        public V replace(K key, V value) {
            return (V) internalMap.replace(maskNullKey(key), maskNullValue(value));
        }

        @Override
        public boolean replace(K key, V oldValue, V newValue) {
            return internalMap.replace(maskNullKey(key), oldValue, newValue);
        }

        @Override
        public int size() {
            return internalMap.size();
        }

        @Override
        public String toString() {
            return internalMap.toString();
        }

        @SuppressWarnings("unchecked")
        @Override
        protected K unmaskNullKey(Object key) {
            return (K) key;
        }

        @SuppressWarnings("unchecked")
        @Override
        protected V unmaskNullValue(Object value) {
            return (V) value;
        }

        @Override
        public Collection<V> values() {
            throw new UnsupportedOperationException();
        }
    }

    /**
     * Simple custom object used for reference‑equality tests.
     */
    private static final class CustomObject {

        final int id;

        CustomObject(int id) {
            this.id = id;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh concrete map for each test.
        map = new ConcreteConcurrentNullSafeMap<>(internalMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions after each test.
        reset(internalMap);
    }

    static Stream<Arguments> provideContainsValueScenarios() {
        return Stream.of(// group: AbstractConcurrentNullSafeMap.containsValue
        Arguments.of(null, true, "null value present (sentinel true)"), Arguments.of(null, false, "null value absent (sentinel false)"), Arguments.of("apple", true, "non‑null value present"), Arguments.of("banana", false, "non‑null value absent"), // group: AbstractConcurrentNullSafeMap.containsValue.additional
        Arguments.of(null, false, "empty map, null value absent"), Arguments.of("pear", false, "empty map, non‑null value absent"), Arguments.of("orange", true, "map contains \"orange\" value"), Arguments.of(null, true, "map contains null value (sentinel true)"), Arguments.of(AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE, true, "sentinel constant passed, present"), Arguments.of(AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE, false, "sentinel constant passed, absent"), Arguments.of(42, true, "integer value present"), Arguments.of(99, false, "integer value absent"), Arguments.of(new CustomObject(1), true, "custom object present"), Arguments.of(new CustomObject(2), false, "custom object absent"));
    }

    /* -------------------------------------------------------------
       Tests for AbstractConcurrentNullSafeMap.containsValue(Object)
       ------------------------------------------------------------- */
    @Test
    void containsValue_NullArgument_DelegatesToNullSentinel() {
        // GIVEN
        when(internalMap.containsValue(AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE)).thenReturn(true);
        // WHEN
        boolean result = map.containsValue(null);
        // THEN
        assertTrue(result, "containsValue(null) should return true when sentinel is present");
        verify(internalMap, times(1)).containsValue(AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE);
        verifyNoMoreInteractions(internalMap);
    }

    @Test
    void containsValue_NonNullArgument_DelegatesDirectly() {
        // GIVEN
        String value = "testValue";
        when(internalMap.containsValue(value)).thenReturn(false);
        // WHEN
        boolean result = map.containsValue(value);
        // THEN
        assertFalse(result, "containsValue(non‑null) should reflect the internal map's result");
        verify(internalMap, times(1)).containsValue(value);
        verifyNoMoreInteractions(internalMap);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("provideContainsValueScenarios")
    void containsValue_variousScenarios(Object value, boolean expectedResult, String description) {
        // ---------------------------------------------------------
        // Arrange – stub the internal map according to the scenario
        // ---------------------------------------------------------
        Object lookupKey = (value == null) ? AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE : value;
        when(internalMap.containsValue(lookupKey)).thenReturn(expectedResult);
        // ---------------------------------------------------------
        // Act
        // ---------------------------------------------------------
        boolean actual = map.containsValue(value);
        // ---------------------------------------------------------
        // Assert
        // ---------------------------------------------------------
        assertEquals(expectedResult, actual, () -> "containsValue(" + (value == null ? "null" : value) + ") should be " + expectedResult);
        verify(internalMap, times(1)).containsValue(lookupKey);
        verifyNoMoreInteractions(internalMap);
    }

    @Test
    void containsValue_nullInternalMap_throws_NullPointerException_forNullArgument() {
        // Construct a map with a null internalMap – this will cause NPE when delegating.
        AbstractConcurrentNullSafeMap<String, String> mapWithNullInternal = new AbstractConcurrentNullSafeMap<String, String>(null) {
        };
        assertThrows(NullPointerException.class, () -> mapWithNullInternal.containsValue(null), "Calling containsValue(null) on a map with null internalMap should throw NPE");
    }

    @Test
    void containsValue_nullInternalMap_throws_NullPointerException_forNonNullArgument() {
        AbstractConcurrentNullSafeMap<String, String> mapWithNullInternal = new AbstractConcurrentNullSafeMap<String, String>(null) {
        };
        assertThrows(NullPointerException.class, () -> mapWithNullInternal.containsValue("someValue"), "Calling containsValue(non‑null) on a map with null internalMap should throw NPE");
    }

    @Test
    void containsValue_internalMapThrowsUnsupportedOperationException_isPropagated() {
        // Simulate an unmodifiable map that throws UOE on containsValue.
        when(internalMap.containsValue("anyValue")).thenThrow(new UnsupportedOperationException("read‑only map"));
        assertThrows(UnsupportedOperationException.class, () -> map.containsValue("anyValue"), "UnsupportedOperationException from internalMap should be propagated");
        verify(internalMap, times(1)).containsValue("anyValue");
    }

    @Test
    void containsValue_internalMapThrowsClassCastException_isPropagated() {
        // Simulate a custom map that throws CCE for a specific argument.
        when(internalMap.containsValue("bad")).thenThrow(new ClassCastException("bad argument"));
        assertThrows(ClassCastException.class, () -> map.containsValue("bad"), "ClassCastException from internalMap should be propagated");
        verify(internalMap, times(1)).containsValue("bad");
    }
}
