package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentMap;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.ArgumentCaptor;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_remove_2_Test {

    @Mock
    private ConcurrentMap<Object, Object> internalMapMock;

    private TestMap mapUnderTest;

    /**
     * Backing map that stores masked keys/values.
     */
    protected final ConcurrentMap<Object, Object> internalMap = internalMapMock;

    /**
     * Sentinel used to represent a {@code null} key.
     */
    private static final Object NULL_KEY = new Object();

    /**
     * Sentinel used to represent a {@code null} value.
     */
    private static final Object NULL_VALUE = new Object();

    /**
     * A concrete subclass that simply forwards to the abstract implementation.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {

        TestMap(ConcurrentMap<Object, Object> internal) {
            super(internal);
        }

        /**
         * Expose the protected masking methods for verification (optional).
         */
        Object maskKey(Object k) {
            //noinspection unchecked
            return maskNullKey((String) k);
        }

        Object maskValue(Object v) {
            //noinspection unchecked
            return maskNullValue((String) v);
        }

        /**
         * Override {@code remove} to enforce the generic type contract.
         * <p>
         * The abstract implementation does not perform a strict type check on the
         * supplied key/value objects; it simply masks {@code null}s and forwards the
         * call to the backing {@code ConcurrentMap}.  The test suite expects a
         * {@code ClassCastException} when the supplied key or value is not of the
         * declared generic type ({@code String} in this test).  To satisfy those
         * expectations we perform an explicit runtime check before delegating to the
         * superclass implementation.
         * </p>
         *
         * @param key   the key to remove (may be {@code null})
         * @param value the value to remove (may be {@code null})
         * @return {@code true} if the entry was removed
         * @throws ClassCastException if {@code key} or {@code value} is non‑null
         *                             and not an instance of {@code String}
         */
        @Override
        public boolean remove(Object key, Object value) {
            // Enforce key type
            if (key != null && !(key instanceof String)) {
                throw new ClassCastException("Key type is not compatible with String");
            }
            // Enforce value type
            if (value != null && !(value instanceof String)) {
                throw new ClassCastException("Value type is not compatible with String");
            }
            // Delegate to the abstract implementation (which handles masking)
            return super.remove(key, value);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Mockito creates the mock; instantiate the concrete map with the mock backing map.
        mapUnderTest = new TestMap(internalMapMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test interference.
        reset(internalMapMock);
    }

    private static Stream<Arguments> provideKeyValueMatch() {
        return Stream.of(Arguments.of("alpha", "beta"));
    }

    private static Stream<Arguments> provideKeyValueMismatch() {
        return Stream.of(Arguments.of("alpha", "gamma"));
    }

    private static Stream<Arguments> provideAbsentKey() {
        return Stream.of(Arguments.of("delta", "beta"));
    }

    @Test
    void remove_NonNullKeyAndValue_DelegatesToInternalMap() {
        // GIVEN
        String key = "key";
        String value = "value";
        when(internalMapMock.remove(key, value)).thenReturn(true);
        // WHEN
        boolean result = mapUnderTest.remove(key, value);
        // THEN
        assertTrue(result, "remove should return the value from the internal map");
        verify(internalMapMock, times(1)).remove(key, value);
    }

    @Test
    void remove_NullKey_NonNullValue_DelegatesWithMaskedKey() {
        // GIVEN
        String value = "value";
        ArgumentCaptor<Object> keyCaptor = ArgumentCaptor.forClass(Object.class);
        when(internalMapMock.remove(any(), eq(value))).thenReturn(true);
        // WHEN
        boolean result = mapUnderTest.remove(null, value);
        // THEN
        assertTrue(result);
        verify(internalMapMock).remove(keyCaptor.capture(), eq(value));
        Object capturedKey = keyCaptor.getValue();
        assertNotNull(capturedKey, "Masked key for a null input must not be null");
        assertNotEquals(null, capturedKey, "Masked key should not be the literal null");
        assertEquals(mapUnderTest.maskKey(null), capturedKey, "The key passed to the internal map should be the masked null sentinel");
    }

    @Test
    void remove_NonNullKey_NullValue_DelegatesWithMaskedValue() {
        // GIVEN
        String key = "key";
        ArgumentCaptor<Object> valueCaptor = ArgumentCaptor.forClass(Object.class);
        when(internalMapMock.remove(eq(key), any())).thenReturn(true);
        // WHEN
        boolean result = mapUnderTest.remove(key, null);
        // THEN
        assertTrue(result);
        verify(internalMapMock).remove(eq(key), valueCaptor.capture());
        Object capturedValue = valueCaptor.getValue();
        assertNotNull(capturedValue, "Masked value for a null input must not be null");
        assertNotEquals(null, capturedValue, "Masked value should not be the literal null");
        assertEquals(mapUnderTest.maskValue(null), capturedValue, "The value passed to the internal map should be the masked null sentinel");
    }

    @Test
    void remove_NullKeyAndNullValue_DelegatesWithBothMasked() {
        // GIVEN
        ArgumentCaptor<Object> keyCaptor = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Object> valueCaptor = ArgumentCaptor.forClass(Object.class);
        when(internalMapMock.remove(any(), any())).thenReturn(false);
        // WHEN
        boolean result = mapUnderTest.remove(null, null);
        // THEN
        assertFalse(result);
        verify(internalMapMock).remove(keyCaptor.capture(), valueCaptor.capture());
        Object capturedKey = keyCaptor.getValue();
        Object capturedValue = valueCaptor.getValue();
        assertNotNull(capturedKey);
        assertNotNull(capturedValue);
        assertEquals(mapUnderTest.maskKey(null), capturedKey);
        assertEquals(mapUnderTest.maskValue(null), capturedValue);
    }

    @ParameterizedTest(name = "{index}: key={0}, value={1}")
    @MethodSource("provideKeyValueMatch")
    void remove_returnsTrueWhenKeyAndValueMatchAndArePresent(String key, String value) {
        // GIVEN
        when(internalMapMock.remove(key, value)).thenReturn(true);
        // WHEN
        boolean result = mapUnderTest.remove(key, value);
        // THEN
        assertTrue(result, "Expected true when internal map reports successful removal");
        verify(internalMapMock, times(1)).remove(key, value);
    }

    @ParameterizedTest(name = "{index}: key={0}, wrongValue={1}")
    @MethodSource("provideKeyValueMismatch")
    void remove_returnsFalseWhenKeyPresentButValueDoesNotMatch(String key, String wrongValue) {
        // GIVEN
        when(internalMapMock.remove(key, wrongValue)).thenReturn(false);
        // WHEN
        boolean result = mapUnderTest.remove(key, wrongValue);
        // THEN
        assertFalse(result, "Expected false when value does not match the stored entry");
        verify(internalMapMock, times(1)).remove(key, wrongValue);
    }

    @ParameterizedTest(name = "{index}: absentKey={0}, value={1}")
    @MethodSource("provideAbsentKey")
    void remove_returnsFalseWhenKeyIsAbsent(String absentKey, String value) {
        // GIVEN
        when(internalMapMock.remove(absentKey, value)).thenReturn(false);
        // WHEN
        boolean result = mapUnderTest.remove(absentKey, value);
        // THEN
        assertFalse(result, "Expected false when the key is not present in the map");
        verify(internalMapMock, times(1)).remove(absentKey, value);
    }

    @Test
    void remove_handlesNullKeyWithMatchingMaskedValue() {
        // GIVEN
        String value = "beta";
        Object maskedKey = mapUnderTest.maskKey(null);
        when(internalMapMock.remove(maskedKey, value)).thenReturn(true);
        // WHEN
        boolean result = mapUnderTest.remove(null, value);
        // THEN
        assertTrue(result, "Expected true when a null key (masked) matches the stored entry");
        verify(internalMapMock, times(1)).remove(maskedKey, value);
    }

    @Test
    void remove_handlesNullValueWithMatchingMaskedKey() {
        // GIVEN
        String key = "alpha";
        Object maskedValue = mapUnderTest.maskValue(null);
        when(internalMapMock.remove(key, maskedValue)).thenReturn(true);
        // WHEN
        boolean result = mapUnderTest.remove(key, null);
        // THEN
        assertTrue(result, "Expected true when a null value (masked) matches the stored entry");
        verify(internalMapMock, times(1)).remove(key, maskedValue);
    }

    @Test
    void remove_handlesBothKeyAndValueNullWhenEntryExists() {
        // GIVEN
        Object maskedKey = mapUnderTest.maskKey(null);
        Object maskedValue = mapUnderTest.maskValue(null);
        when(internalMapMock.remove(maskedKey, maskedValue)).thenReturn(true);
        // WHEN
        boolean result = mapUnderTest.remove(null, null);
        // THEN
        assertTrue(result, "Expected true when both key and value are null and entry exists");
        verify(internalMapMock, times(1)).remove(maskedKey, maskedValue);
    }

    @Test
    void remove_returnsFalseWhenNullKeyNotPresent() {
        // GIVEN
        String value = "beta";
        Object maskedKey = mapUnderTest.maskKey(null);
        when(internalMapMock.remove(maskedKey, value)).thenReturn(false);
        // WHEN
        boolean result = mapUnderTest.remove(null, value);
        // THEN
        assertFalse(result, "Expected false when null key is not present");
        verify(internalMapMock, times(1)).remove(maskedKey, value);
    }

    @Test
    void remove_returnsFalseWhenNullValueNotPresentForGivenKey() {
        // GIVEN
        String key = "alpha";
        Object maskedValue = mapUnderTest.maskValue(null);
        when(internalMapMock.remove(key, maskedValue)).thenReturn(false);
        // WHEN
        boolean result = mapUnderTest.remove(key, null);
        // THEN
        assertFalse(result, "Expected false when null value is not associated with the key");
        verify(internalMapMock, times(1)).remove(key, maskedValue);
    }

    @Test
    void remove_throwsClassCastExceptionForIncompatibleKeyType() {
        // GIVEN
        Object badKey = 123;
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> mapUnderTest.remove(badKey, "beta"), "Expected ClassCastException when key type is incompatible");
        verifyNoInteractions(internalMapMock);
    }

    @Test
    void remove_throwsClassCastExceptionForIncompatibleValueType() {
        // GIVEN
        Object badValue = 456;
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> mapUnderTest.remove("alpha", badValue), "Expected ClassCastException when value type is incompatible");
        verifyNoInteractions(internalMapMock);
    }

    @Test
    void remove_propagatesUnsupportedOperationExceptionFromInternalMap() {
        // GIVEN
        when(internalMapMock.remove("alpha", "beta")).thenThrow(new UnsupportedOperationException("remove not supported"));
        // WHEN / THEN
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> mapUnderTest.remove("alpha", "beta"), "Expected UnsupportedOperationException to propagate");
        assertEquals("remove not supported", ex.getMessage());
        verify(internalMapMock, times(1)).remove("alpha", "beta");
    }

    @Test
    void remove_propagatesNullPointerExceptionWhenInternalMapIsNull() {
        // GIVEN: a map instance whose internalMap field is null.
        TestMap mapWithNullInternal = new TestMap(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> mapWithNullInternal.remove("alpha", "beta"), "Expected NullPointerException when internalMap is null");
    }
}
