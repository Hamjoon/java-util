package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ConcurrentMap;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_containsValue_Test {

    @Mock
    private ConcurrentMap<Object, Object> mockInternalMap;

    private TestMap testMap;

    /**
     * Minimal concrete implementation used only for testing.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {

        TestMap(ConcurrentMap<Object, Object> internal) {
            super(internal);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test, using the mocked internal map.
        testMap = new TestMap(mockInternalMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions with the mock to avoid cross‑test contamination.
        reset(mockInternalMap);
    }

    /**
     * Supplies arguments for the parameterized test above.
     */
    private static Stream<Arguments> nonNullValueProvider() {
        return Stream.of(// value, internalMap.containsValue return, expected result
        // present string
        Arguments.of("apple", true, true), // absent string
        Arguments.of("banana", false, false), // type‑mismatch integer
        Arguments.of(123, false, false));
    }

    @Test
    void containsValue_nullArgument_asksInternalMapForNullSentinel_andReturnsTrue() {
        // GIVEN
        when(mockInternalMap.containsValue(AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE)).thenReturn(true);
        // WHEN
        boolean result = testMap.containsValue(null);
        // THEN
        assertTrue(result, "containsValue(null) should return true when sentinel is present");
        verify(mockInternalMap, times(1)).containsValue(AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE);
        verifyNoMoreInteractions(mockInternalMap);
    }

    @Test
    void containsValue_nullArgument_asksInternalMapForNullSentinel_andReturnsFalse() {
        // GIVEN
        when(mockInternalMap.containsValue(AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE)).thenReturn(false);
        // WHEN
        boolean result = testMap.containsValue(null);
        // THEN
        assertFalse(result, "containsValue(null) should return false when sentinel is absent");
        verify(mockInternalMap, times(1)).containsValue(AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE);
        verifyNoMoreInteractions(mockInternalMap);
    }

    @Test
    void containsValue_nonNullArgument_delegatesDirectly_andReturnsTrue() {
        // GIVEN
        String value = "someValue";
        when(mockInternalMap.containsValue(value)).thenReturn(true);
        // WHEN
        boolean result = testMap.containsValue(value);
        // THEN
        assertTrue(result, "containsValue(non‑null) should return true when value is present");
        verify(mockInternalMap, times(1)).containsValue(value);
        verifyNoMoreInteractions(mockInternalMap);
    }

    @Test
    void containsValue_nonNullArgument_delegatesDirectly_andReturnsFalse() {
        // GIVEN
        String value = "absentValue";
        when(mockInternalMap.containsValue(value)).thenReturn(false);
        // WHEN
        boolean result = testMap.containsValue(value);
        // THEN
        assertFalse(result, "containsValue(non‑null) should return false when value is absent");
        verify(mockInternalMap, times(1)).containsValue(value);
        verifyNoMoreInteractions(mockInternalMap);
    }

    /**
     * Sentinel argument (non‑null) – present in the internal map.
     */
    @Test
    void containsValue_sentinelArgument_present_returnsTrue() {
        // GIVEN
        Object sentinel = AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE;
        when(mockInternalMap.containsValue(sentinel)).thenReturn(true);
        // WHEN
        boolean result = testMap.containsValue(sentinel);
        // THEN
        assertTrue(result, "Sentinel argument present should yield true");
        verify(mockInternalMap, times(1)).containsValue(sentinel);
        verifyNoMoreInteractions(mockInternalMap);
    }

    /**
     * Sentinel argument (non‑null) – absent from the internal map.
     */
    @Test
    void containsValue_sentinelArgument_absent_returnsFalse() {
        // GIVEN
        Object sentinel = AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE;
        when(mockInternalMap.containsValue(sentinel)).thenReturn(false);
        // WHEN
        boolean result = testMap.containsValue(sentinel);
        // THEN
        assertFalse(result, "Sentinel argument absent should yield false");
        verify(mockInternalMap, times(1)).containsValue(sentinel);
        verifyNoMoreInteractions(mockInternalMap);
    }

    /**
     * Empty map – null argument should return false.
     */
    @Test
    void containsValue_onEmptyMap_nullArgument_returnsFalse() {
        // GIVEN
        when(mockInternalMap.containsValue(AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE)).thenReturn(false);
        // WHEN
        boolean result = testMap.containsValue(null);
        // THEN
        assertFalse(result, "Empty map should return false for null argument");
        verify(mockInternalMap, times(1)).containsValue(AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE);
        verifyNoMoreInteractions(mockInternalMap);
    }

    /**
     * Empty map – any non‑null argument should return false.
     */
    @Test
    void containsValue_onEmptyMap_nonNullArgument_returnsFalse() {
        // GIVEN
        String any = "anyString";
        when(mockInternalMap.containsValue(any)).thenReturn(false);
        // WHEN
        boolean result = testMap.containsValue(any);
        // THEN
        assertFalse(result, "Empty map should return false for non‑null argument");
        verify(mockInternalMap, times(1)).containsValue(any);
        verifyNoMoreInteractions(mockInternalMap);
    }

    /**
     * Mixed entries – null argument should detect sentinel and return true.
     */
    @Test
    void containsValue_mixedEntries_nullArgument_returnsTrue() {
        // GIVEN
        when(mockInternalMap.containsValue(AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE)).thenReturn(true);
        // WHEN
        boolean result = testMap.containsValue(null);
        // THEN
        assertTrue(result, "Mixed map with sentinel should return true for null argument");
        verify(mockInternalMap, times(1)).containsValue(AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE);
        verifyNoMoreInteractions(mockInternalMap);
    }

    /**
     * Mixed entries – regular value present should return true.
     */
    @Test
    void containsValue_mixedEntries_regularValue_returnsTrue() {
        // GIVEN
        String regular = "orange";
        when(mockInternalMap.containsValue(regular)).thenReturn(true);
        // WHEN
        boolean result = testMap.containsValue(regular);
        // THEN
        assertTrue(result, "Mixed map should return true for existing regular value");
        verify(mockInternalMap, times(1)).containsValue(regular);
        verifyNoMoreInteractions(mockInternalMap);
    }

    /**
     * Key‑like value absent – value equals a key but not a stored value.
     */
    @Test
    void containsValue_keyLikeValueAbsent_returnsFalse() {
        // GIVEN
        String keyLike = "key1";
        when(mockInternalMap.containsValue(keyLike)).thenReturn(false);
        // WHEN
        boolean result = testMap.containsValue(keyLike);
        // THEN
        assertFalse(result, "Value that matches a key but not a stored value should return false");
        verify(mockInternalMap, times(1)).containsValue(keyLike);
        verifyNoMoreInteractions(mockInternalMap);
    }

    /**
     * Type mismatch – map contains only Strings, Integer argument should return false.
     */
    @Test
    void containsValue_typeMismatchInteger_returnsFalse() {
        // GIVEN
        Integer intValue = 123;
        when(mockInternalMap.containsValue(intValue)).thenReturn(false);
        // WHEN
        boolean result = testMap.containsValue(intValue);
        // THEN
        assertFalse(result, "Integer argument not present in a String‑only map should return false");
        verify(mockInternalMap, times(1)).containsValue(intValue);
        verifyNoMoreInteractions(mockInternalMap);
    }

    /* --------------------------------------------------------------
     * Parameterized test covering a set of non‑null values (both true
     * and false expectations). Demonstrates concise handling of many
     * similar cases.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => value={0}, expected={2}")
    @MethodSource("nonNullValueProvider")
    void containsValue_parameterized_nonNull(Object value, boolean internalMapResult, boolean expected) {
        // GIVEN
        when(mockInternalMap.containsValue(value)).thenReturn(internalMapResult);
        // WHEN
        boolean result = testMap.containsValue(value);
        // THEN
        assertEquals(expected, result, () -> "containsValue(" + value + ") should return " + expected);
        verify(mockInternalMap, times(1)).containsValue(value);
        verifyNoMoreInteractions(mockInternalMap);
    }
}
