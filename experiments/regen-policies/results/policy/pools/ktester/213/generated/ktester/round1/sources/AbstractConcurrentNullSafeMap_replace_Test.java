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
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_replace_Test {

    /**
     * The mock backing map used to verify delegation.
     */
    @Mock
    private ConcurrentMap<Object, Object> internalMapMock;

    /**
     * A concrete instance of the abstract class under test.
     */
    private AbstractConcurrentNullSafeMap<String, String> map;

    @BeforeEach
    void setupBeforeEach() {
        // Create an anonymous concrete subclass that simply forwards to the mocked internal map.
        map = new AbstractConcurrentNullSafeMap<String, String>(internalMapMock) {
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test interference.
        reset(internalMapMock);
    }

    // ---------- Group: matching old value (non‑null key/value) ----------
    private static Stream<Arguments> matchingOldValueNonNullProvider() {
        return Stream.of(Arguments.of("alpha", "100", "200", true), Arguments.of("beta", null, "42", true));
    }

    // ---------- Group: non‑matching old value (non‑null key/value) ----------
    private static Stream<Arguments> nonMatchingOldValueProvider() {
        return Stream.of(Arguments.of("gamma", "1", "2", false), Arguments.of("delta", null, null, false));
    }

    // ---------- Group: key not present ----------
    private static Stream<Arguments> keyNotPresentProvider() {
        return Stream.of(Arguments.of("epsilon", "10", "20", false));
    }

    // ---------- Group: null key handling ----------
    private static Stream<Arguments> nullKeyHandlingProvider() {
        return Stream.of(Arguments.of(null, null, "123", true), Arguments.of(null, "999", "0", false));
    }

    // ---------- Group: null newValue handling ----------
    private static Stream<Arguments> nullNewValueHandlingProvider() {
        return Stream.of(Arguments.of("zeta", "555", null, true), Arguments.of("eta", null, null, true));
    }

    // ---------- Group: matching old value, new value identical ----------
    private static Stream<Arguments> matchingOldValueIdenticalNewProvider() {
        return Stream.of(Arguments.of("theta", "123", "123", true));
    }

    @Test
    void replace_nonNullValues_delegatesAndReturnsResult() {
        // GIVEN
        String key = "key";
        String oldVal = "old";
        String newVal = "new";
        when(internalMapMock.replace(key, oldVal, newVal)).thenReturn(true);
        // WHEN
        boolean result = map.replace(key, oldVal, newVal);
        // THEN
        assertTrue(result, "replace should return true when the underlying map reports success");
        verify(internalMapMock, times(1)).replace(key, oldVal, newVal);
    }

    @Test
    void replace_nonNullValues_whenUnderlyingReturnsFalse() {
        // GIVEN
        String key = "k2";
        String oldVal = "v1";
        String newVal = "v2";
        when(internalMapMock.replace(key, oldVal, newVal)).thenReturn(false);
        // WHEN
        boolean result = map.replace(key, oldVal, newVal);
        // THEN
        assertFalse(result, "replace should return false when the underlying map reports failure");
        verify(internalMapMock, times(1)).replace(key, oldVal, newVal);
    }

    @Test
    void replace_nullKeyAndValues_areMaskedBeforeDelegation() {
        // GIVEN
        // The sentinel objects used by AbstractConcurrentNullSafeMap are internal; we only need to ensure
        // that the underlying map never receives a literal null.
        when(internalMapMock.replace(any(), any(), any())).thenReturn(true);
        // WHEN
        boolean result = map.replace(null, null, null);
        // THEN
        assertTrue(result, "replace should propagate the boolean result from the underlying map");
        // Capture the arguments passed to the mock to ensure they are not null (they should be the sentinel objects).
        ArgumentCaptor<Object> keyCaptor = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Object> oldCaptor = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Object> newCaptor = ArgumentCaptor.forClass(Object.class);
        verify(internalMapMock, times(1)).replace(keyCaptor.capture(), oldCaptor.capture(), newCaptor.capture());
        assertNotNull(keyCaptor.getValue(), "Masked key must not be null");
        assertNotNull(oldCaptor.getValue(), "Masked old value must not be null");
        assertNotNull(newCaptor.getValue(), "Masked new value must not be null");
    }

    @Test
    void replace_propagatesRuntimeException() {
        // GIVEN
        String key = "exKey";
        String oldVal = "old";
        String newVal = "new";
        RuntimeException boom = new RuntimeException("boom");
        when(internalMapMock.replace(key, oldVal, newVal)).thenThrow(boom);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> map.replace(key, oldVal, newVal), "replace should propagate RuntimeException from the underlying map");
        assertSame(boom, thrown, "The thrown exception should be the exact one from the mock");
    }

    @ParameterizedTest(name = "[{index}] replace(key={0}, old={1}, new={2}) → {3}")
    @MethodSource("matchingOldValueNonNullProvider")
    void replace_matchingOldValue_nonNullKeyValue(String key, String oldVal, String newVal, boolean expected) {
        // Stub the internal map to return the expected boolean for the *masked* arguments.
        when(internalMapMock.replace(any(), any(), any())).thenReturn(expected);
        boolean result = map.replace(key, oldVal, newVal);
        assertEquals(expected, result, "Result should match the stubbed value");
        // Capture arguments to verify correct masking.
        ArgumentCaptor<Object> keyCap = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Object> oldCap = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Object> newCap = ArgumentCaptor.forClass(Object.class);
        verify(internalMapMock, times(1)).replace(keyCap.capture(), oldCap.capture(), newCap.capture());
        // Non‑null inputs must be passed through unchanged; null inputs must be masked (i.e., not null).
        if (key == null) {
            assertNotNull(keyCap.getValue(), "Masked key must not be null");
        } else {
            assertEquals(key, keyCap.getValue(), "Non‑null key should be passed unchanged");
        }
        if (oldVal == null) {
            assertNotNull(oldCap.getValue(), "Masked old value must not be null");
        } else {
            assertEquals(oldVal, oldCap.getValue(), "Non‑null old value should be passed unchanged");
        }
        if (newVal == null) {
            assertNotNull(newCap.getValue(), "Masked new value must not be null");
        } else {
            assertEquals(newVal, newCap.getValue(), "Non‑null new value should be passed unchanged");
        }
    }

    @ParameterizedTest(name = "[{index}] replace(key={0}, old={1}, new={2}) → {3}")
    @MethodSource("nonMatchingOldValueProvider")
    void replace_nonMatchingOldValue_nonNullKeyValue(String key, String oldVal, String newVal, boolean expected) {
        when(internalMapMock.replace(any(), any(), any())).thenReturn(expected);
        boolean result = map.replace(key, oldVal, newVal);
        assertEquals(expected, result);
        ArgumentCaptor<Object> keyCap = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Object> oldCap = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Object> newCap = ArgumentCaptor.forClass(Object.class);
        verify(internalMapMock, times(1)).replace(keyCap.capture(), oldCap.capture(), newCap.capture());
        // Same verification logic as previous test.
        if (key == null) {
            assertNotNull(keyCap.getValue());
        } else {
            assertEquals(key, keyCap.getValue());
        }
        if (oldVal == null) {
            assertNotNull(oldCap.getValue());
        } else {
            assertEquals(oldVal, oldCap.getValue());
        }
        if (newVal == null) {
            assertNotNull(newCap.getValue());
        } else {
            assertEquals(newVal, newCap.getValue());
        }
    }

    @ParameterizedTest(name = "[{index}] replace(key={0}, old={1}, new={2}) → {3}")
    @MethodSource("keyNotPresentProvider")
    void replace_keyNotPresent(String key, String oldVal, String newVal, boolean expected) {
        when(internalMapMock.replace(any(), any(), any())).thenReturn(expected);
        boolean result = map.replace(key, oldVal, newVal);
        assertEquals(expected, result);
        ArgumentCaptor<Object> keyCap = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Object> oldCap = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Object> newCap = ArgumentCaptor.forClass(Object.class);
        verify(internalMapMock, times(1)).replace(keyCap.capture(), oldCap.capture(), newCap.capture());
        // Verify masking for possible nulls.
        if (key == null) {
            assertNotNull(keyCap.getValue());
        } else {
            assertEquals(key, keyCap.getValue());
        }
        if (oldVal == null) {
            assertNotNull(oldCap.getValue());
        } else {
            assertEquals(oldVal, oldCap.getValue());
        }
        if (newVal == null) {
            assertNotNull(newCap.getValue());
        } else {
            assertEquals(newVal, newCap.getValue());
        }
    }

    @ParameterizedTest(name = "[{index}] replace(key=null, old={1}, new={2}) → {3}")
    @MethodSource("nullKeyHandlingProvider")
    void replace_nullKeyHandling(String key, String oldVal, String newVal, boolean expected) {
        when(internalMapMock.replace(any(), any(), any())).thenReturn(expected);
        boolean result = map.replace(key, oldVal, newVal);
        assertEquals(expected, result);
        ArgumentCaptor<Object> keyCap = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Object> oldCap = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Object> newCap = ArgumentCaptor.forClass(Object.class);
        verify(internalMapMock, times(1)).replace(keyCap.capture(), oldCap.capture(), newCap.capture());
        // The key is null → must be masked (i.e., not null).
        assertNotNull(keyCap.getValue(), "Masked null key must not be null");
        // Old and new values follow the same rule.
        if (oldVal == null) {
            assertNotNull(oldCap.getValue(), "Masked null old value must not be null");
        } else {
            assertEquals(oldVal, oldCap.getValue(), "Non‑null old value should be unchanged");
        }
        if (newVal == null) {
            assertNotNull(newCap.getValue(), "Masked null new value must not be null");
        } else {
            assertEquals(newVal, newCap.getValue(), "Non‑null new value should be unchanged");
        }
    }

    @ParameterizedTest(name = "[{index}] replace(key={0}, old={1}, new=null) → {3}")
    @MethodSource("nullNewValueHandlingProvider")
    void replace_nullNewValueHandling(String key, String oldVal, String newVal, boolean expected) {
        when(internalMapMock.replace(any(), any(), any())).thenReturn(expected);
        boolean result = map.replace(key, oldVal, newVal);
        assertEquals(expected, result);
        ArgumentCaptor<Object> keyCap = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Object> oldCap = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Object> newCap = ArgumentCaptor.forClass(Object.class);
        verify(internalMapMock, times(1)).replace(keyCap.capture(), oldCap.capture(), newCap.capture());
        // Verify key and old value handling.
        if (key == null) {
            assertNotNull(keyCap.getValue());
        } else {
            assertEquals(key, keyCap.getValue());
        }
        if (oldVal == null) {
            assertNotNull(oldCap.getValue());
        } else {
            assertEquals(oldVal, oldCap.getValue());
        }
        // newVal is null → must be masked.
        assertNotNull(newCap.getValue(), "Masked null new value must not be null");
    }

    @ParameterizedTest(name = "[{index}] replace(key={0}, old={1}, new={2}) → {3}")
    @MethodSource("matchingOldValueIdenticalNewProvider")
    void replace_matchingOldValue_newValueIdentical(String key, String oldVal, String newVal, boolean expected) {
        when(internalMapMock.replace(any(), any(), any())).thenReturn(expected);
        boolean result = map.replace(key, oldVal, newVal);
        assertEquals(expected, result);
        ArgumentCaptor<Object> keyCap = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Object> oldCap = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Object> newCap = ArgumentCaptor.forClass(Object.class);
        verify(internalMapMock, times(1)).replace(keyCap.capture(), oldCap.capture(), newCap.capture());
        // All values are non‑null, so they should be passed through unchanged.
        assertEquals(key, keyCap.getValue());
        assertEquals(oldVal, oldCap.getValue());
        assertEquals(newVal, newCap.getValue());
    }
}