package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentMap;
import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_replace_Test {

    @Mock
    private ConcurrentMap<Object, Object> internalMap; // mock backing map

    // map under test
    private TestConcurrentNullSafeMap<String, String> map;

    /**
     * Concrete implementation used only for testing – it simply forwards the supplied
     * {@code internalMap} to the abstract superclass.
     */
    private static class TestConcurrentNullSafeMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        TestConcurrentNullSafeMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }
    }

    /**
     * Subclass that deliberately passes {@code null} as the backing map – used to test NPE handling.
     */
    private static class NullBackingMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        NullBackingMap() {
            super(null);
        }
    }

    /**
     * Sentinels used to represent a real {@code null} key or value inside the backing map.
     */
    private static final class NullSentinel {
        // unique sentinel for a null key
        static final Object NULL_KEY = new Object();

        // unique sentinel for a null value
        static final Object NULL_VALUE = new Object();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map instance for each test, using the mocked internal map
        map = new TestConcurrentNullSafeMap<>(internalMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to keep tests independent
        reset(internalMap);
    }

    /* --------------------------------------------------------------
     *  Basic functionality – true / false outcomes
     * -------------------------------------------------------------- */
    private static Stream<Arguments> basicCases() {
        return Stream.of(
                Arguments.of("a", "old", "new", true),
                Arguments.of("a", "different", "new", false)
        );
    }

    /* --------------------------------------------------------------
     *  Null‑key handling – sentinel verification
     * -------------------------------------------------------------- */
    private static Stream<Arguments> nullKeyCases() {
        return Stream.of(
                Arguments.of(null, "old", "new", true),
                Arguments.of(null, "different", "new", false),
                Arguments.of(null, null, "new", true),
                Arguments.of(null, "old", null, true)
        );
    }

    /* --------------------------------------------------------------
     *  Null‑value handling (non‑null key)
     * -------------------------------------------------------------- */
    private static Stream<Arguments> nullValueCases() {
        return Stream.of(
                Arguments.of("a", null, "new", true),
                Arguments.of("a", null, null, true),
                Arguments.of("a", "old", null, true)
        );
    }

    /* --------------------------------------------------------------
     *  Missing key scenarios – internal map returns false
     * -------------------------------------------------------------- */
    private static Stream<Arguments> missingKeyCases() {
        return Stream.of(
                Arguments.of("missing", "any", "new"),
                Arguments.of(null, "any", "new")
        );
    }

    @Test
    void replace_WithNonNullKeyAndValues_DelegatesToInternalMapAndReturnsTrue() {
        // given
        String key = "key";
        String oldValue = "old";
        String newValue = "new";
        when(internalMap.replace(key, oldValue, newValue)).thenReturn(true);
        // when
        boolean result = map.replace(key, oldValue, newValue);
        // then
        assertTrue(result, "replace should return true when internal map reports success");
        verify(internalMap, times(1)).replace(key, oldValue, newValue);
    }

    @Test
    void replace_WithNullKeyAndValues_DelegatesUsingSentinelObjects() {
        // given
        String key = null;
        String oldValue = null;
        String newValue = null;
        // Capture the arguments passed to the internal map
        ArgumentCaptor<Object> keyCaptor = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Object> oldCaptor = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Object> newCaptor = ArgumentCaptor.forClass(Object.class);
        when(internalMap.replace(any(), any(), any())).thenReturn(true);
        // when
        boolean result = map.replace(key, oldValue, newValue);
        // then
        assertTrue(result, "replace should return true for null arguments when internal map reports success");
        verify(internalMap, times(1)).replace(keyCaptor.capture(), oldCaptor.capture(), newCaptor.capture());
        // The captured arguments must be non‑null sentinel objects (the exact type is internal,
        // we only assert they are not the original nulls)
        assertNotNull(keyCaptor.getValue(), "Masked key should not be null");
        assertNotNull(oldCaptor.getValue(), "Masked old value should not be null");
        assertNotNull(newCaptor.getValue(), "Masked new value should not be null");
        // They must be distinct objects (sentinels for key/value are different)
        assertNotSame(keyCaptor.getValue(), oldCaptor.getValue(), "Key sentinel should differ from value sentinel");
    }

    @Test
    void replace_WhenInternalMapReturnsFalse_ReturnsFalse() {
        // given
        String key = "anotherKey";
        String oldValue = "oldVal";
        String newValue = "newVal";
        when(internalMap.replace(key, oldValue, newValue)).thenReturn(false);
        // when
        boolean result = map.replace(key, oldValue, newValue);
        // then
        assertFalse(result, "replace should propagate false when internal map fails to replace");
        verify(internalMap, times(1)).replace(key, oldValue, newValue);
    }

    @ParameterizedTest(name = "replace(key={0}, old={1}, new={2}) → {3}")
    @MethodSource("basicCases")
    void replace_BasicFunctionality(String key, String oldValue, String newValue, boolean expected) {
        // Arrange
        when(internalMap.replace(key, oldValue, newValue)).thenReturn(expected);
        // Act
        boolean result = map.replace(key, oldValue, newValue);
        // Assert
        assertEquals(expected, result, () -> "replace should return " + expected + " for the given inputs");
        verify(internalMap, times(1)).replace(key, oldValue, newValue);
    }

    @ParameterizedTest(name = "replace(nullKey, old={1}, new={2}) → {3}")
    @MethodSource("nullKeyCases")
    void replace_NullKeyHandling(String key, String oldValue, String newValue, boolean expected) {
        // Arrange – capture the three arguments passed to the internal map
        ArgumentCaptor<Object> keyCap = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Object> oldCap = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Object> newCap = ArgumentCaptor.forClass(Object.class);
        when(internalMap.replace(any(), any(), any())).thenReturn(expected);
        // Act
        boolean result = map.replace(key, oldValue, newValue);
        // Assert result propagation
        assertEquals(expected, result);
        // Verify that the internal map received three *non‑null* sentinel objects
        verify(internalMap, times(1)).replace(keyCap.capture(), oldCap.capture(), newCap.capture());
        assertNotNull(keyCap.getValue(), "Masked key sentinel must not be null");
        assertNotNull(oldCap.getValue(), "Masked old‑value sentinel must not be null");
        assertNotNull(newCap.getValue(), "Masked new‑value sentinel must not be null");
        // The sentinel for the key must be distinct from the sentinel for values
        assertNotSame(keyCap.getValue(), oldCap.getValue(), "Key sentinel should differ from value sentinel");
        assertNotSame(keyCap.getValue(), newCap.getValue(), "Key sentinel should differ from value sentinel");
    }

    @ParameterizedTest(name = "replace(key={0}, old=null?, new={2}) → {3}")
    @MethodSource("nullValueCases")
    void replace_NullValueHandling(String key, String oldValue, String newValue, boolean expected) {
        // Arrange
        when(internalMap.replace(key, oldValue, newValue)).thenReturn(expected);
        // Act
        boolean result = map.replace(key, oldValue, newValue);
        // Assert
        assertEquals(expected, result);
        verify(internalMap, times(1)).replace(key, oldValue, newValue);
    }

    @ParameterizedTest(name = "replace(missingKey={0}) → false")
    @MethodSource("missingKeyCases")
    void replace_MissingKeyScenarios(String key, String oldValue, String newValue) {
        // Arrange – internal map reports failure
        when(internalMap.replace(any(), any(), any())).thenReturn(false);
        // Act
        boolean result = map.replace(key, oldValue, newValue);
        // Assert
        assertFalse(result, "replace should return false when key is absent");
        verify(internalMap, times(1)).replace(any(), any(), any());
    }

    /* --------------------------------------------------------------
     *  Type‑safety / casting edge cases
     * -------------------------------------------------------------- */
    @Test
    void replace_TypeSafety_IntegerKey_Succeeds() {
        // Use a raw‑typed map so we can pass an Integer key despite the generic declaration.
        @SuppressWarnings("unchecked")
        TestConcurrentNullSafeMap rawMap = new TestConcurrentNullSafeMap(internalMap);
        Integer intKey = 123;
        String oldVal = "old";
        String newVal = "new";
        when(internalMap.replace(intKey, oldVal, newVal)).thenReturn(true);
        boolean result = rawMap.replace(intKey, oldVal, newVal);
        assertTrue(result, "replace should succeed for matching Integer key");
        verify(internalMap, times(1)).replace(intKey, oldVal, newVal);
    }

    @Test
    void replace_TypeSafety_OldValueWrongType_ReturnsFalse() {
        // Use a raw map to bypass compile‑time generic checks.
        @SuppressWarnings("unchecked")
        TestConcurrentNullSafeMap rawMap = new TestConcurrentNullSafeMap(internalMap);
        // The mock will simply return false to simulate a failed equality check.
        when(internalMap.replace("a", true, "new")).thenReturn(false);
        boolean result = rawMap.replace("a", true, "new");
        assertFalse(result, "replace should return false when oldValue type does not match stored type");
        verify(internalMap, times(1)).replace("a", true, "new");
    }

    /* --------------------------------------------------------------
     *  Internal map is null – NPE should be thrown
     * -------------------------------------------------------------- */
    @Test
    void replace_InternalMapIsNull_ThrowsNullPointerException() {
        NullBackingMap<String, String> nullMap = new NullBackingMap<>();
        assertThrows(NullPointerException.class,
                () -> nullMap.replace("anyKey", "old", "new"),
                "replace should throw NPE when internalMap is null");
    }

    /* --------------------------------------------------------------
     *  Internal map throws UnsupportedOperationException
     * -------------------------------------------------------------- */
    @Test
    void replace_InternalMapUnsupportedOperation_PropagatesException() {
        when(internalMap.replace(any(), any(), any()))
                .thenThrow(new UnsupportedOperationException("unsupported"));
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class,
                () -> map.replace("k", "v1", "v2"),
                "replace should propagate UnsupportedOperationException from internal map");
        assertEquals("unsupported", ex.getMessage());
    }

    /* --------------------------------------------------------------
     *  Internal map throws ClassCastException (key mismatch)
     * -------------------------------------------------------------- */
    @Test
    void replace_InternalMapKeyClassCast_PropagatesException() {
        when(internalMap.replace(any(), any(), any()))
                .thenThrow(new ClassCastException("key type mismatch"));
        // Use a raw map to allow passing an Integer key at compile time.
        @SuppressWarnings("unchecked")
        TestConcurrentNullSafeMap rawMap = new TestConcurrentNullSafeMap(internalMap);
        ClassCastException ex = assertThrows(ClassCastException.class,
                () -> rawMap.replace(123, "old", "new"),
                "replace should propagate ClassCastException caused by key type mismatch");
        assertTrue(ex.getMessage().contains("key type mismatch"));
    }

    /* --------------------------------------------------------------
     *  Internal map throws ClassCastException (value mismatch)
     * -------------------------------------------------------------- */
    @Test
    void replace_InternalMapValueClassCast_PropagatesException() {
        when(internalMap.replace(any(), any(), any()))
                .thenThrow(new ClassCastException("value type mismatch"));
        // Use a raw map to allow passing a Boolean as the old value.
        @SuppressWarnings("unchecked")
        TestConcurrentNullSafeMap rawMap = new TestConcurrentNullSafeMap(internalMap);
        ClassCastException ex = assertThrows(ClassCastException.class,
                () -> rawMap.replace("key", true, "new"),
                "replace should propagate ClassCastException caused by value type mismatch");
        assertTrue(ex.getMessage().contains("value type mismatch"));
    }

    /* --------------------------------------------------------------
     *  Internal map throws IllegalStateException
     * -------------------------------------------------------------- */
    @Test
    void replace_InternalMapIllegalState_PropagatesException() {
        when(internalMap.replace(any(), any(), any()))
                .thenThrow(new IllegalStateException("illegal state"));
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> map.replace("key", "old", "new"),
                "replace should propagate IllegalStateException from internal map");
        assertEquals("illegal state", ex.getMessage());
    }
}