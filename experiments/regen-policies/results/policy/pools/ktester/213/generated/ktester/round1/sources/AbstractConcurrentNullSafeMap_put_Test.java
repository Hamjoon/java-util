package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;
import java.util.concurrent.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_put_Test {

    private TestMap<String, String> map;

    /**
     * Simple concrete implementation used only for testing the abstract class.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        TestMap() {
            super(new ConcurrentHashMap<>());
        }
    }

    /**
     * Allows injection of a custom {@code internalMap} (mock, spy, null, etc.).
     */
    private static class InjectableMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        InjectableMap(ConcurrentMap<Object, Object> map) {
            super(map);
        }
    }

    /**
     * Overrides {@code maskNullKey} to throw NPE when the supplied key is null.
     */
    private static class MaskKeyThrowsMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        MaskKeyThrowsMap(ConcurrentMap<Object, Object> map) {
            super(map);
        }

        @Override
        protected Object maskNullKey(K key) {
            if (key == null) {
                throw new NullPointerException("maskNullKey forced NPE");
            }
            return super.maskNullKey(key);
        }
    }

    /**
     * Overrides {@code maskNullValue} to throw NPE when the supplied value is null.
     */
    private static class MaskValueThrowsMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        MaskValueThrowsMap(ConcurrentMap<Object, Object> map) {
            super(map);
        }

        @Override
        protected Object maskNullValue(V value) {
            if (value == null) {
                throw new NullPointerException("maskNullValue forced NPE");
            }
            return super.maskNullValue(value);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new TestMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to avoid cross‑test contamination.
        map.clear();
    }

    @Test
    void putNewEntryReturnsNull() {
        // given
        String key = "key1";
        String value = "value1";
        // when
        String previous = map.put(key, value);
        // then
        assertNull(previous, "put should return null when the key was not previously present");
        assertEquals(value, map.get(key), "The map should contain the newly put value");
    }

    @Test
    void putExistingKeyReturnsOldValue() {
        // given
        String key = "key2";
        String first = "first";
        String second = "second";
        map.put(key, first);
        // when
        String previous = map.put(key, second);
        // then
        assertEquals(first, previous, "put should return the previous value associated with the key");
        assertEquals(second, map.get(key), "The map should now contain the new value");
    }

    @Test
    void putNullKeyAndNonNullValue() {
        // given
        String value = "nullKeyValue";
        // when
        String previous = map.put(null, value);
        // then
        assertNull(previous, "Previous value for a new null key should be null");
        assertEquals(value, map.get(null), "The map should return the value associated with the null key");
    }

    @Test
    void putNonNullKeyAndNullValue() {
        // given
        String key = "keyWithNullValue";
        // when
        String previous = map.put(key, null);
        // then
        assertNull(previous, "Previous value for a new key with null value should be null");
        assertNull(map.get(key), "The map should return null for the key whose value is null");
    }

    @Test
    void putNullKeyAndNullValue() {
        // when
        String previous = map.put(null, null);
        // then
        assertNull(previous, "Previous value for a new null‑key/null‑value entry should be null");
        assertNull(map.get(null), "The map should return null for the null key");
    }

    @Test
    void putReplacesNullValueWithNonNull() {
        // given
        String key = "replaceNull";
        // initial null value
        map.put(key, null);
        // when
        String previous = map.put(key, "nowNotNull");
        // then
        assertNull(previous, "Previous value should be null (masked internally)");
        assertEquals("nowNotNull", map.get(key), "The new non‑null value should replace the previous null");
    }

    @Test
    void putReplacesNonNullValueWithNull() {
        // given
        String key = "replaceNonNull";
        map.put(key, "initial");
        // when
        String previous = map.put(key, null);
        // then
        assertEquals("initial", previous, "Previous non‑null value should be returned");
        assertNull(map.get(key), "The value should now be null");
    }

    @Test
    void putNullKeyAndNullValue_usesMaskedArguments() throws Exception {
        // Arrange – a mock internal map that simply returns null
        @SuppressWarnings("unchecked")
        ConcurrentMap<Object, Object> mockInternal = mock(ConcurrentMap.class);
        when(mockInternal.put(any(), any())).thenReturn(null);
        InjectableMap<String, String> spyMap = new InjectableMap<>(mockInternal);
        // Act
        String previous = spyMap.put(null, null);
        // Assert – return value is null
        assertNull(previous, "Returned previous value should be null");
        // Capture the arguments passed to internalMap.put
        ArgumentCaptor<Object> keyCaptor = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Object> valueCaptor = ArgumentCaptor.forClass(Object.class);
        verify(mockInternal, times(1)).put(keyCaptor.capture(), valueCaptor.capture());
        // The captured arguments must be the sentinel objects (i.e., not the literal null)
        Object capturedKey = keyCaptor.getValue();
        Object capturedValue = valueCaptor.getValue();
        assertNotNull(capturedKey, "Masked key must not be null");
        assertNotNull(capturedValue, "Masked value must not be null");
        // Verify that they are exactly what the map's mask methods would produce
        Method maskKey = AbstractConcurrentNullSafeMap.class.getDeclaredMethod("maskNullKey", Object.class);
        maskKey.setAccessible(true);
        Method maskValue = AbstractConcurrentNullSafeMap.class.getDeclaredMethod("maskNullValue", Object.class);
        maskValue.setAccessible(true);
        Object expectedKey = maskKey.invoke(spyMap, (Object) null);
        Object expectedValue = maskValue.invoke(spyMap, (Object) null);
        assertSame(expectedKey, capturedKey, "Internal map should receive masked null key");
        assertSame(expectedValue, capturedValue, "Internal map should receive masked null value");
    }

    @Test
    void putNonNullKeyAndValue_forwardsExactObjects() throws Exception {
        // Arrange – spy on a real ConcurrentHashMap to capture arguments
        ConcurrentHashMap<Object, Object> realMap = new ConcurrentHashMap<>();
        ConcurrentMap<Object, Object> spyInternal = spy(realMap);
        InjectableMap<String, String> spyMap = new InjectableMap<>(spyInternal);
        // Act
        String previous = spyMap.put("rho", "sigma");
        // Assert
        assertNull(previous, "Previous value should be null for first insertion");
        verify(spyInternal, times(1)).put("rho", "sigma");
        assertEquals("sigma", spyMap.get("rho"));
    }

    @Test
    void putNonStringKeyAndValue() {
        Date key = new Date(0L);
        List<String> value = new ArrayList<>();
        // clear any previous entry
        String previous = map.put(key.toString(), "placeholder");
        // Use the generic map instance (Date, List<String>) – we need a map that accepts Object keys/values.
        // Create a fresh map with raw types for this scenario.
        @SuppressWarnings("unchecked")
        AbstractConcurrentNullSafeMap<Date, List<String>> rawMap = new InjectableMap<>(new ConcurrentHashMap<>());
        List<String> prev = rawMap.put(key, value);
        assertNull(prev, "First insertion should return null");
        assertEquals(value, rawMap.get(key), "Map should contain the exact List instance");
    }

    @Test
    void putBigIntegerAndBigDecimal() {
        BigInteger key = new BigInteger("12345678901234567890");
        BigDecimal value = new BigDecimal("3.14159");
        @SuppressWarnings("unchecked")
        AbstractConcurrentNullSafeMap<BigInteger, BigDecimal> bigMap = new InjectableMap<>(new ConcurrentHashMap<>());
        BigDecimal previous = bigMap.put(key, value);
        assertNull(previous, "First insertion should return null");
        assertEquals(value, bigMap.get(key), "Map should return the exact BigDecimal value");
    }

    @Test
    void putWhenInternalMapIsNull_throwsNullPointerException() {
        InjectableMap<String, String> mapWithNullInternal = new InjectableMap<>(null);
        assertThrows(NullPointerException.class, () -> mapWithNullInternal.put("anyKey", "anyValue"), "Calling put when internalMap is null must throw NPE");
    }

    @Test
    void internalMapPutThrowsNullPointerException_propagates() {
        @SuppressWarnings("unchecked")
        ConcurrentMap<Object, Object> faultyMap = mock(ConcurrentMap.class);
        when(faultyMap.put(any(), any())).thenThrow(new NullPointerException("forced NPE"));
        InjectableMap<String, String> mapWithFaulty = new InjectableMap<>(faultyMap);
        assertThrows(NullPointerException.class, () -> mapWithFaulty.put(null, "value"), "NPE from internalMap.put must propagate");
    }

    @Test
    void internalMapPutThrowsUnsupportedOperationException_propagates() {
        @SuppressWarnings("unchecked")
        ConcurrentMap<Object, Object> unmodifiable = mock(ConcurrentMap.class);
        when(unmodifiable.put(any(), any())).thenThrow(new UnsupportedOperationException("read‑only"));
        InjectableMap<String, String> map = new InjectableMap<>(unmodifiable);
        assertThrows(UnsupportedOperationException.class, () -> map.put("key", "value"), "UOE from internalMap.put must propagate");
    }

    @Test
    void internalMapPutThrowsClassCastException_propagates() {
        @SuppressWarnings("unchecked")
        ConcurrentMap<Object, Object> classCastMap = mock(ConcurrentMap.class);
        when(classCastMap.put(any(), any())).thenThrow(new ClassCastException("wrong type"));
        InjectableMap<String, String> map = new InjectableMap<>(classCastMap);
        assertThrows(ClassCastException.class, () -> map.put("key", "value"), "ClassCastException from internalMap.put must propagate");
    }

    @Test
    void maskNullKeyOverrideThrowsNPE_propagates() {
        @SuppressWarnings("unchecked")
        ConcurrentMap<Object, Object> dummy = new ConcurrentHashMap<>();
        MaskKeyThrowsMap<String, String> map = new MaskKeyThrowsMap<>(dummy);
        assertThrows(NullPointerException.class, () -> map.put(null, "value"), "NPE from overridden maskNullKey must propagate");
    }

    @Test
    void maskNullValueOverrideThrowsNPE_propagates() {
        @SuppressWarnings("unchecked")
        ConcurrentMap<Object, Object> dummy = new ConcurrentHashMap<>();
        MaskValueThrowsMap<String, String> map = new MaskValueThrowsMap<>(dummy);
        assertThrows(NullPointerException.class, () -> map.put("key", null), "NPE from overridden maskNullValue must propagate");
    }

    @Test
    void sizeIncrementsWithMultiplePuts() {
        // first insertion
        assertNull(map.put("nu", "xi"));
        assertEquals(1, map.size(), "Size should be 1 after first put");
        // second insertion (null value)
        assertNull(map.put("omicron", null));
        assertEquals(2, map.size(), "Size should be 2 after inserting a null value");
        // third insertion (null key)
        assertNull(map.put(null, "pi"));
        assertEquals(3, map.size(), "Size should be 3 after inserting a null key");
    }
}
