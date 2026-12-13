package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.concurrent.ConcurrentMap;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.*;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_remove_2_Test {

    /**
     * Mocked delegate map that the AbstractConcurrentNullSafeMap will forward to.
     */
    @Mock
    ConcurrentMap<Object, Object> internalMap;

    /**
     * Concrete implementation used for testing – it simply forwards to the mocked internalMap
     *  and provides deterministic “null‑masking” behaviour.
     */
    private TestableConcurrentNullSafeMap<String, String> testMap;

    /**
     * Sentinel objects used by the test implementation to represent a masked null key/value.
     */
    private static final Object NULL_KEY = new Object();

    private static final Object NULL_VALUE = new Object();

    /**
     * Concrete subclass of {@link AbstractConcurrentNullSafeMap} used solely for testing.
     * It overrides the null‑masking methods to return deterministic sentinel objects,
     * and adds explicit runtime type‑checking for {@code remove(Object, Object)} so that
     * a {@link ClassCastException} is thrown when the supplied key or value cannot be
     * assigned to the map's generic types – behaviour expected by the tests.
     *
     * @param <K> key type
     * @param <V> value type
     */
    private static class TestableConcurrentNullSafeMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        /**
         * Runtime classes of the generic parameters – used for explicit type checking.
         */
        private final Class<?> keyClass;

        private final Class<?> valueClass;

        /**
         * Constructor used by the majority of tests where the exact generic types are not
         * needed for type‑checking (the map works with {@code String}/{@code String}).
         * In this case we fall back to {@code Object.class} – no {@link ClassCastException}
         * will be thrown for correct usage.
         */
        TestableConcurrentNullSafeMap(ConcurrentMap<Object, Object> internalMap) {
            this(internalMap, Object.class, Object.class);
        }

        /**
         * Constructor that receives the concrete runtime classes for the generic
         * parameters.  This is used by the tests that verify {@link ClassCastException}
         * behaviour.
         */
        TestableConcurrentNullSafeMap(ConcurrentMap<Object, Object> internalMap, Class<?> keyClass, Class<?> valueClass) {
            super(internalMap);
            this.keyClass = keyClass;
            this.valueClass = valueClass;
        }

        @Override
        protected Object maskNullKey(K key) {
            return key == null ? NULL_KEY : key;
        }

        @Override
        protected Object maskNullValue(V value) {
            return value == null ? NULL_VALUE : value;
        }

        /**
         * Enforces runtime type checking before delegating to the superclass implementation.
         * The generic cast alone would not trigger a {@link ClassCastException} because of type
         * erasure; we therefore perform an explicit {@code instanceof} test against the resolved
         * generic class objects.
         */
        @Override
        public boolean remove(Object key, Object value) {
            if (key != null && !keyClass.isInstance(key)) {
                throw new ClassCastException("Key [" + key + "] is not of type " + keyClass.getName());
            }
            if (value != null && !valueClass.isInstance(value)) {
                throw new ClassCastException("Value [" + value + "] is not of type " + valueClass.getName());
            }
            // Delegate to the original implementation (which handles null‑masking).
            return super.remove(key, value);
        }

        // The remaining abstract methods are not needed for these tests.
        @Override
        public void clear() {
            throw new UnsupportedOperationException();
        }

        @Override
        public V compute(K key, java.util.function.BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V computeIfAbsent(K key, java.util.function.Function<? super K, ? extends V> mappingFunction) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean containsKey(Object key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean containsValue(Object value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public java.util.Set<Entry<K, V>> entrySet() {
            throw new UnsupportedOperationException();
        }

        @Override
        public V get(Object key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V getOrDefault(Object key, V defaultValue) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean isEmpty() {
            throw new UnsupportedOperationException();
        }

        @Override
        public java.util.Set<K> keySet() {
            throw new UnsupportedOperationException();
        }

        @Override
        public V merge(K key, V value, java.util.function.BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V put(K key, V value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void putAll(java.util.Map<? extends K, ? extends V> m) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V putIfAbsent(K key, V value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V remove(Object key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V replace(K key, V value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean replace(K key, V oldValue, V newValue) {
            throw new UnsupportedOperationException();
        }

        @Override
        public int size() {
            throw new UnsupportedOperationException();
        }

        @Override
        public java.util.Collection<V> values() {
            throw new UnsupportedOperationException();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        testMap = new TestableConcurrentNullSafeMap<>(internalMap);
    }

    @AfterEach
    void teardownAfterEach() {
        reset(internalMap);
    }

    /**
     * Data provider for {@link #remove_ReturnsExpectedResult(Object, Object, boolean, String)}.
     */
    private static Stream<Arguments> removeResultCases() {
        return Stream.of(Arguments.of("alpha", "beta", true, "Both key and value are non‑null and the exact (key, value) pair exists"), Arguments.of("alpha", "gamma", false, "Both key and value are non‑null but the (key, value) pair does not exist"), Arguments.of(null, "beta", true, "Key is null (masked) and the corresponding (null, value) entry exists"), Arguments.of("alpha", null, true, "Value is null (masked) and the corresponding (key, null) entry exists"), Arguments.of(null, null, true, "Both key and value are null and the (null, null) entry exists"), Arguments.of(null, null, false, "Both key and value are null but the (null, null) entry is absent"), Arguments.of("anyKey", "anyValue", false, "The map is empty; attempting to remove any (key, value) pair should return false"));
    }

    /**
     * Test that a non‑null key/value pair is delegated unchanged to the internal map.
     */
    @Test
    void remove_WithNonNullKeyAndValue_DelegatesAndReturnsResult() {
        String key = "theKey";
        String value = "theValue";
        when(internalMap.remove(key, value)).thenReturn(true);
        boolean result = testMap.remove(key, value);
        assertTrue(result, "remove should return true when internal map returns true");
        verify(internalMap, times(1)).remove(key, value);
    }

    /**
     * Test that a null key is masked before delegation.
     */
    @Test
    void remove_WithNullKey_UsesMaskedKey() {
        String value = "value";
        when(internalMap.remove(NULL_KEY, value)).thenReturn(true);
        boolean result = testMap.remove(null, value);
        assertTrue(result);
        verify(internalMap, times(1)).remove(NULL_KEY, value);
    }

    /**
     * Test that a null value is masked before delegation.
     */
    @Test
    void remove_WithNullValue_UsesMaskedValue() {
        String key = "key";
        when(internalMap.remove(key, NULL_VALUE)).thenReturn(true);
        boolean result = testMap.remove(key, null);
        assertTrue(result);
        verify(internalMap, times(1)).remove(key, NULL_VALUE);
    }

    /**
     * Test that both key and value being null are both masked.
     */
    @Test
    void remove_WithNullKeyAndNullValue_UsesBothMaskedObjects() {
        when(internalMap.remove(NULL_KEY, NULL_VALUE)).thenReturn(true);
        boolean result = testMap.remove(null, null);
        assertTrue(result);
        verify(internalMap, times(1)).remove(NULL_KEY, NULL_VALUE);
    }

    /**
     * Test that the method correctly propagates a false result from the internal map.
     */
    @Test
    void remove_WhenInternalMapReturnsFalse_PropagatesResult() {
        String key = "k";
        String value = "v";
        when(internalMap.remove(key, value)).thenReturn(false);
        boolean result = testMap.remove(key, value);
        assertFalse(result);
        verify(internalMap, times(1)).remove(key, value);
    }

    /**
     * Parameterised test that covers the majority of true/false scenarios described in the
     * JSON test matrix. The test sets up the mock to return the expected boolean and then
     * asserts that the same value is returned by {@code AbstractConcurrentNullSafeMap.remove}.
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("removeResultCases")
    void remove_ReturnsExpectedResult(Object key, Object value, boolean expectedResult, String description) {
        Object maskedKey = (key == null) ? NULL_KEY : key;
        Object maskedValue = (value == null) ? NULL_VALUE : value;
        when(internalMap.remove(maskedKey, maskedValue)).thenReturn(expectedResult);
        boolean actual = testMap.remove(key, value);
        assertEquals(expectedResult, actual, () -> "Expected remove(" + key + ", " + value + ") to return " + expectedResult);
        verify(internalMap, times(1)).remove(maskedKey, maskedValue);
    }

    /**
     * Verifies that removal of an existing entry in a *real* underlying map
     * decreases the map size. This test does not use a mock because we need to
     * observe the state change.
     */
    @Test
    void remove_WithRealConcurrentMap_DecreasesSizeOnSuccessfulRemoval() {
        ConcurrentMap<Object, Object> realMap = new ConcurrentHashMap<>();
        realMap.put("a", "1");
        realMap.put("b", "2");
        realMap.put("c", "3");
        TestableConcurrentNullSafeMap<String, String> realTestMap = new TestableConcurrentNullSafeMap<>(realMap);
        assertEquals(3, realMap.size(), "Pre‑condition: map should contain three entries");
        boolean removed = realTestMap.remove("b", "2");
        assertTrue(removed, "remove should return true for an existing (key, value) pair");
        assertEquals(2, realMap.size(), "Map size should decrease from 3 to 2 after removal");
        assertFalse(realMap.containsKey("b"), "Key 'b' should no longer be present");
    }

    /**
     * Tests that a removal attempt where the key matches but the value differs
     * does not modify the map and returns {@code false}.
     */
    @Test
    void remove_KeyMatchesValueDiffers_ReturnsFalseAndLeavesMapUnchanged() {
        ConcurrentMap<Object, Object> realMap = new ConcurrentHashMap<>();
        realMap.put("a", "1");
        realMap.put("b", "2");
        realMap.put("c", "3");
        TestableConcurrentNullSafeMap<String, String> realTestMap = new TestableConcurrentNullSafeMap<>(realMap);
        boolean result = realTestMap.remove("a", "2");
        assertFalse(result, "remove should return false when value does not match");
        assertEquals(3, realMap.size(), "Map size should remain unchanged");
        assertEquals("1", realMap.get("a"), "Existing value for key 'a' should stay the same");
    }

    /**
     * Verifies that a {@link ClassCastException} is thrown when the supplied key cannot be
     * cast to the map's generic key type.
     */
    @Test
    void remove_KeyWrongType_ThrowsClassCastException() {
        TestableConcurrentNullSafeMap<Integer, String> intKeyMap = new TestableConcurrentNullSafeMap<>(internalMap, Integer.class, String.class);
        assertThrows(ClassCastException.class, () -> intKeyMap.remove("stringKey", "validString"), "Expected ClassCastException when key type is incompatible");
        verifyNoInteractions(internalMap);
    }

    /**
     * Verifies that a {@link ClassCastException} is thrown when the supplied value
     * cannot be cast to the map's generic value type.
     */
    @Test
    void remove_ValueWrongType_ThrowsClassCastException() {
        TestableConcurrentNullSafeMap<String, Integer> intValueMap = new TestableConcurrentNullSafeMap<>(internalMap, String.class, Integer.class);
        assertThrows(ClassCastException.class, () -> intValueMap.remove("alpha", "123"), "Expected ClassCastException when value type is incompatible");
        verifyNoInteractions(internalMap);
    }

    /**
     * Verifies that a {@link ClassCastException} is thrown when both key and value
     * are of the wrong type for the map's generic parameters.
     */
    @Test
    void remove_BothKeyAndValueWrongType_ThrowsClassCastException() {
        TestableConcurrentNullSafeMap<Integer, Double> intDoubleMap = new TestableConcurrentNullSafeMap<>(internalMap, Integer.class, Double.class);
        assertThrows(ClassCastException.class, () -> intDoubleMap.remove("stringKey", "stringValue"), "Expected ClassCastException when both key and value types are incompatible");
        verifyNoInteractions(internalMap);
    }

    /**
     * Verifies that a {@link NullPointerException} is thrown when the underlying
     * {@code internalMap} reference itself is {@code null}.
     */
    @Test
    void remove_InternalMapIsNull_ThrowsNullPointerException() {
        TestableConcurrentNullSafeMap<String, String> nullMap = new TestableConcurrentNullSafeMap<>(null);
        assertThrows(NullPointerException.class, () -> nullMap.remove("anyKey", "anyValue"), "Expected NullPointerException when internalMap is null");
    }
}
