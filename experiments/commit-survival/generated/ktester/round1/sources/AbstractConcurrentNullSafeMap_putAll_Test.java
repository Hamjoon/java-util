package com.cedarscience.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_putAll_Test {

    /**
     * Mocked internal map used by the concrete test implementation.
     */
    @Mock
    private ConcurrentMap<Object, Object> internalMapMock;

    /**
     * Concrete instance of the abstract class under test.
     */
    private TestMap<String, String> testMap;

    /**
     * Simple concrete subclass that only forwards the internal map.
     */
    private static final class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        TestMap(ConcurrentMap<Object, Object> internal) {
            super(internal);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Mockito creates the mock for us via the @Mock annotation.
        testMap = new TestMap<>(internalMapMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test interference.
        reset(internalMapMock);
    }

    @Test
    void putAll_WithNonNullEntries_DelegatesToInternalMap() {
        // GIVEN
        Map<String, String> source = new HashMap<>();
        source.put("alpha", "A");
        source.put("beta", "B");
        // WHEN
        testMap.putAll(source);
        // THEN
        // Verify that each entry was forwarded to the internal map exactly once.
        verify(internalMapMock, times(1)).put("alpha", "A");
        verify(internalMapMock, times(1)).put("beta", "B");
        verifyNoMoreInteractions(internalMapMock);
    }

    @Test
    void putAll_WithNullKeyAndNullValue_UsesMaskedNonNullObjects() {
        // GIVEN
        Map<String, String> source = Collections.singletonMap(null, null);
        // WHEN
        testMap.putAll(source);
        // THEN
        // Capture the arguments passed to internalMap.put.
        ArgumentCaptor<Object> keyCaptor = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Object> valueCaptor = ArgumentCaptor.forClass(Object.class);
        verify(internalMapMock, times(1)).put(keyCaptor.capture(), valueCaptor.capture());
        // The abstract class masks nulls with sentinel objects; they must not be null.
        assertNotNull(keyCaptor.getValue(), "Masked key should not be null");
        assertNotNull(valueCaptor.getValue(), "Masked value should not be null");
        // The sentinel objects are internal implementation details, so we only assert non‑null.
    }

    @Test
    void putAll_WithEmptyMap_PerformsNoPutOperations() {
        // GIVEN
        Map<String, String> empty = Collections.emptyMap();
        // WHEN
        testMap.putAll(empty);
        // THEN
        verifyNoInteractions(internalMapMock);
    }

    @Test
    void putAll_WithSingleEntry_DelegatesToInternalMap() {
        // GIVEN
        Map<String, String> source = Collections.singletonMap("key1", "value1");
        // WHEN
        testMap.putAll(source);
        // THEN
        verify(internalMapMock, times(1)).put("key1", "value1");
        verifyNoMoreInteractions(internalMapMock);
    }

    @Test
    void putAll_WithMultipleEntries_DelegatesToInternalMapForAll() {
        // GIVEN
        Map<String, String> source = new LinkedHashMap<>();
        source.put("k1", "v1");
        source.put("k2", "v2");
        source.put("k3", "v3");
        // WHEN
        testMap.putAll(source);
        // THEN
        source.forEach((k, v) -> verify(internalMapMock, times(1)).put(k, v));
        verifyNoMoreInteractions(internalMapMock);
    }

    /* -------------------------------------------------------------
     *  Null handling tests
     * ------------------------------------------------------------- */
    @Test
    void putAll_WithNullKeyAndNonNullValue_UsesMaskedKey() {
        // GIVEN
        Map<String, String> source = new HashMap<>();
        source.put(null, "value1");
        // WHEN
        testMap.putAll(source);
        // THEN
        ArgumentCaptor<Object> keyCaptor = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Object> valueCaptor = ArgumentCaptor.forClass(Object.class);
        verify(internalMapMock, times(1)).put(keyCaptor.capture(), valueCaptor.capture());
        // Null key must be masked (i.e., not null)
        assertNotNull(keyCaptor.getValue(), "Masked key should not be null");
        // Value is unchanged
        assertEquals("value1", valueCaptor.getValue());
    }

    @Test
    void putAll_WithNonNullKeyAndNullValue_UsesMaskedValue() {
        // GIVEN
        Map<String, String> source = new HashMap<>();
        source.put("key1", null);
        // WHEN
        testMap.putAll(source);
        // THEN
        ArgumentCaptor<Object> keyCaptor = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Object> valueCaptor = ArgumentCaptor.forClass(Object.class);
        verify(internalMapMock, times(1)).put(keyCaptor.capture(), valueCaptor.capture());
        assertEquals("key1", keyCaptor.getValue());
        // Null value must be masked (i.e., not null)
        assertNotNull(valueCaptor.getValue(), "Masked value should not be null");
    }

    @Test
    void putAll_WithNullKeyAndNullValue_UsesMaskedKeyAndValue() {
        // GIVEN
        Map<String, String> source = Collections.singletonMap(null, null);
        // WHEN
        testMap.putAll(source);
        // THEN
        ArgumentCaptor<Object> keyCaptor = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Object> valueCaptor = ArgumentCaptor.forClass(Object.class);
        verify(internalMapMock, times(1)).put(keyCaptor.capture(), valueCaptor.capture());
        assertNotNull(keyCaptor.getValue(), "Masked key should not be null");
        assertNotNull(valueCaptor.getValue(), "Masked value should not be null");
    }

    @Test
    void putAll_WithMixedNullAndNonNullEntries_AllHandledCorrectly() {
        // GIVEN
        Map<String, String> source = new LinkedHashMap<>();
        // null key
        source.put(null, "val1");
        // null value
        source.put("key2", null);
        // regular entry
        source.put("key3", "val3");
        // WHEN
        testMap.putAll(source);
        // THEN
        ArgumentCaptor<Object> keyCaptor = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Object> valueCaptor = ArgumentCaptor.forClass(Object.class);
        verify(internalMapMock, times(3)).put(keyCaptor.capture(), valueCaptor.capture());
        List<Object> capturedKeys = keyCaptor.getAllValues();
        List<Object> capturedValues = valueCaptor.getAllValues();
        // Order is preserved because we used LinkedHashMap
        assertNotNull(capturedKeys.get(0), "First key (null) should be masked");
        assertEquals("val1", capturedValues.get(0));
        assertEquals("key2", capturedKeys.get(1));
        assertNotNull(capturedValues.get(1), "Second value (null) should be masked");
        assertEquals("key3", capturedKeys.get(2));
        assertEquals("val3", capturedValues.get(2));
    }

    /* -------------------------------------------------------------
     *  Overwrite existing entries
     * ------------------------------------------------------------- */
    @Test
    void putAll_OverwriteExistingEntries_ReplacesOldValuesAndAddsNewOnes() {
        // GIVEN
        // Simulate an existing mapping in the internal map via a stubbed behavior.
        // The implementation of putAll does not read the map, it just calls put,
        // so we only need to verify the calls.
        Map<String, String> source = new LinkedHashMap<>();
        // should replace old value
        source.put("a", "new");
        // new entry
        source.put("b", "val");
        // WHEN
        testMap.putAll(source);
        // THEN
        verify(internalMapMock, times(1)).put("a", "new");
        verify(internalMapMock, times(1)).put("b", "val");
        verifyNoMoreInteractions(internalMapMock);
    }

    /* -------------------------------------------------------------
     *  Exceptional situations
     * ------------------------------------------------------------- */
    @Test
    void putAll_NullArgument_ThrowsNullPointerException() {
        // GIVEN
        Map<String, String> nullMap = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> testMap.putAll(nullMap));
    }

    @Test
    void putAll_InternalMapIsNull_ThrowsNullPointerException() {
        // GIVEN
        TestMap<String, String> mapWithNullInternal = new TestMap<>(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> mapWithNullInternal.putAll(Collections.emptyMap()));
    }

    @Test
    void putAll_InternalMapUnmodifiable_PropagatesUnsupportedOperationException() {
        // GIVEN
        // Create an unmodifiable view of a ConcurrentHashMap and cast it.
        @SuppressWarnings("unchecked")
        ConcurrentMap<Object, Object> unmodifiable = (ConcurrentMap<Object, Object>) Collections.unmodifiableMap(new ConcurrentHashMap<>());
        TestMap<String, String> unmodifiableMap = new TestMap<>(unmodifiable);
        Map<String, String> source = Collections.singletonMap("key", "value");
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> unmodifiableMap.putAll(source));
    }
}
