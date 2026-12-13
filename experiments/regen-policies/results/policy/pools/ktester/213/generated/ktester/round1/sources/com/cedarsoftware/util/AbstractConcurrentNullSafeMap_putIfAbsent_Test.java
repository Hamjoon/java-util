package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ConcurrentMap;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_putIfAbsent_Test {

    /**
     * Mock backing map used to verify interactions.
     */
    @Mock
    private ConcurrentMap<Object, Object> mockInternalMap;

    /**
     * Concrete instance of the abstract class under test.
     */
    private TestMap<String, String> map;

    /**
     * Simple concrete subclass exposing the protected constructor.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        TestMap(ConcurrentMap<Object, Object> internal) {
            super(internal);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map instance for each test.
        map = new TestMap<>(mockInternalMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to avoid cross‑test contamination.
        reset(mockInternalMap);
    }

    /**
     * Supplies arguments for {@link #putIfAbsent_keyAbsent_newEntry}.
     */
//     private static Stream<Arguments> provideAbsentKeyScenarios() {
//         return Stream.of(// Non‑null key/value
//         Arguments.of(// description
//         "Non‑null key and value", // key
//         "a", // value
//         "v1", // expected masked key (no masking)
//         "a", // expected masked value (no masking)
//         "v1"), // Null key, non‑null value
//         Arguments.of(// description
//         "Null key, non‑null value", // key
//         null, // value
//         "v2", // expected masked key
//         NullSentinel.NULL_KEY, // expected masked value (no masking)
//         "v2"));
//     }

    @Test
    void putIfAbsent_whenKeyAndValueAreNonNull_andNoPreviousMapping_returnsNull() {
        // GIVEN
        String key = "key";
        String value = "value";
        when(mockInternalMap.putIfAbsent(key, value)).thenReturn(null);
        // WHEN
        String result = map.putIfAbsent(key, value);
        // THEN
        assertNull(result, "Expected null because there was no previous mapping");
        verify(mockInternalMap, times(1)).putIfAbsent(key, value);
    }

//     @Test
//     void putIfAbsent_whenKeyIsNull_andNoPreviousMapping_returnsNull() {
//         // GIVEN
//         String value = "value";
//         // The abstract class masks a null key with NullSentinel.NULL_KEY.
//         Object maskedKey = NullSentinel.NULL_KEY;
//         when(mockInternalMap.putIfAbsent(maskedKey, value)).thenReturn(null);
//         // WHEN
//         String result = map.putIfAbsent(null, value);
//         // THEN
//         assertNull(result);
//         verify(mockInternalMap, times(1)).putIfAbsent(maskedKey, value);
//     }

//     @Test
//     void putIfAbsent_whenValueIsNull_andNoPreviousMapping_returnsNull() {
//         // GIVEN
//         String key = "key";
//         // The abstract class masks a null value with NullSentinel.NULL_VALUE.
//         Object maskedValue = NullSentinel.NULL_VALUE;
//         when(mockInternalMap.putIfAbsent(key, maskedValue)).thenReturn(null);
//         // WHEN
//         String result = map.putIfAbsent(key, null);
//         // THEN
//         assertNull(result);
//         verify(mockInternalMap, times(1)).putIfAbsent(key, maskedValue);
//     }

    @Test
    void putIfAbsent_whenPreviousMappingExists_returnsPreviousValue() {
        // GIVEN
        String key = "key";
        String newValue = "newValue";
        String previousValue = "oldValue";
        when(mockInternalMap.putIfAbsent(key, newValue)).thenReturn(previousValue);
        // WHEN
        String result = map.putIfAbsent(key, newValue);
        // THEN
        assertEquals(previousValue, result);
        verify(mockInternalMap, times(1)).putIfAbsent(key, newValue);
    }

//     @Test
//     void putIfAbsent_whenPreviousMappingWasNull_returnsNull() {
//         // GIVEN
//         String key = "key";
//         String newValue = "newValue";
//         // The backing map returns the sentinel that represents a stored null value.
//         when(mockInternalMap.putIfAbsent(key, newValue)).thenReturn(NullSentinel.NULL_VALUE);
//         // WHEN
//         String result = map.putIfAbsent(key, newValue);
//         // THEN
//         assertNull(result, "The method should unmask the sentinel and return null");
//         verify(mockInternalMap, times(1)).putIfAbsent(key, newValue);
//     }

    /**
     * Parameterized test for the "Key absent - new entry" group.
     *
     * <p>Two scenarios are covered:</p>
     * <ol>
     *   <li>Both key and value are non‑null.</li>
     *   <li>The key is {@code null} (which gets masked internally).</li>
     * </ol>
     *
     * In both cases the backing map returns {@code null} indicating that there was
     * no previous mapping, therefore {@code putIfAbsent} must return {@code null}.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideAbsentKeyScenarios")
    void putIfAbsent_keyAbsent_newEntry(String description, String key, String value, Object expectedMaskedKey, Object expectedMaskedValue) {
        // GIVEN
        when(mockInternalMap.putIfAbsent(expectedMaskedKey, expectedMaskedValue)).thenReturn(null);
        // WHEN
        String result = map.putIfAbsent(key, value);
        // THEN
        assertNull(result, "When the key is absent the method should return null");
        verify(mockInternalMap, times(1)).putIfAbsent(expectedMaskedKey, expectedMaskedValue);
    }

    /**
     * Verifies that a {@link NullPointerException} is thrown when the internal
     * {@code ConcurrentMap} reference is {@code null}.
     *
     * <p>The map instance is created normally, then the private {@code internalMap}
     * field is set to {@code null} via reflection to simulate a corrupted state.</p>
     */
    @Test
    void putIfAbsent_whenInternalMapIsNull_throwsNullPointerException() throws Exception {
        // GIVEN: force internalMap to null using reflection
        Field field = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        field.setAccessible(true);
        field.set(map, null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> map.putIfAbsent("anyKey", "anyValue"), "Expected NPE because internalMap is null");
    }
}