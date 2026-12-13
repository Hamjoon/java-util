package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Function;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_computeIfAbsent_Test {

    private TestConcurrentNullSafeMap<String, String> map;

    private TestConcurrentNullSafeMap<Object, String> mapWithObjectKey;

    /**
     * Concrete implementation used only for testing.
     */
    private static class TestConcurrentNullSafeMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        TestConcurrentNullSafeMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test to avoid cross‑test interference.
        ConcurrentMap<Object, Object> internal = new ConcurrentHashMap<>();
        map = new TestConcurrentNullSafeMap<>(internal);
        ConcurrentMap<Object, Object> internalObj = new ConcurrentHashMap<>();
        mapWithObjectKey = new TestConcurrentNullSafeMap<>(internalObj);
    }

    /**
     * Calls the protected {@code maskNullKey} method on the given map instance.
     */
    private static Object maskNullKey(TestConcurrentNullSafeMap<?, ?> map, Object key) {
        try {
            Method m = AbstractConcurrentNullSafeMap.class.getDeclaredMethod("maskNullKey", Object.class);
            m.setAccessible(true);
            return m.invoke(map, key);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void computeIfAbsent_returnsExistingValueWhenPresent() {
        // Arrange
        map.put("key", "existing");
        @SuppressWarnings("unchecked")
        Function<String, String> mappingFunction = mock(Function.class);
        // Act
        String result = map.computeIfAbsent("key", mappingFunction);
        // Assert
        assertEquals("existing", result, "Should return the already stored value");
        // mappingFunction must not be invoked
        verifyNoInteractions(mappingFunction);
    }

    @Test
    void computeIfAbsent_computesAndStoresWhenAbsent() {
        // Arrange
        @SuppressWarnings("unchecked")
        Function<String, String> mappingFunction = mock(Function.class);
        when(mappingFunction.apply("absent")).thenReturn("computed");
        // Act
        String result = map.computeIfAbsent("absent", mappingFunction);
        // Assert
        assertEquals("computed", result, "Should return the newly computed value");
        verify(mappingFunction, times(1)).apply("absent");
        assertEquals("computed", map.get("absent"), "The computed value must be stored in the map");
    }

    @Test
    void computeIfAbsent_removesMappingWhenFunctionReturnsNull() {
        // Arrange
        @SuppressWarnings("unchecked")
        Function<String, String> mappingFunction = mock(Function.class);
        when(mappingFunction.apply("nullResult")).thenReturn(null);
        // Act
        String result = map.computeIfAbsent("nullResult", mappingFunction);
        // Assert
        assertNull(result, "Result should be null when mapping function returns null");
        verify(mappingFunction, times(1)).apply("nullResult");
        assertFalse(map.containsKey("nullResult"), "No entry should remain for the key");
    }

    @Test
    void computeIfAbsent_allowsNullKey() {
        // Arrange
        @SuppressWarnings("unchecked")
        Function<Object, String> mappingFunction = mock(Function.class);
        when(mappingFunction.apply(null)).thenReturn("nullKeyValue");
        // Act
        String result = mapWithObjectKey.computeIfAbsent(null, mappingFunction);
        // Assert
        assertEquals("nullKeyValue", result, "Should handle a null key correctly");
        verify(mappingFunction, times(1)).apply(null);
        assertEquals("nullKeyValue", mapWithObjectKey.get(null), "The value associated with the null key must be stored");
    }

    /**
     * Returns the {@code internalMap} field of the given map instance.
     */
    @SuppressWarnings("unchecked")
    private static ConcurrentMap<Object, Object> getInternalMap(TestConcurrentNullSafeMap<?, ?> map) {
        try {
            var f = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
            f.setAccessible(true);
            return (ConcurrentMap<Object, Object>) f.get(map);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void computeIfAbsent_keyPresentWithNullSentinel_isTreatedAsAbsent() {
        // Arrange: put a null key mapped to the internal NULL_VALUE sentinel.
        Object maskedNullKey = maskNullKey(mapWithObjectKey, null);
        ConcurrentMap<Object, Object> internal = getInternalMap(mapWithObjectKey);
        internal.put(maskedNullKey, AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE);
        @SuppressWarnings("unchecked")
        Function<Object, String> mappingFunction = mock(Function.class);
        when(mappingFunction.apply(null)).thenReturn("computedFromNullKey");
        // Act
        String result = mapWithObjectKey.computeIfAbsent(null, mappingFunction);
        // Assert
        assertEquals("computedFromNullKey", result, "Sentinel‑null value should be treated as absent and cause computation");
        verify(mappingFunction, times(1)).apply(null);
        assertEquals("computedFromNullKey", mapWithObjectKey.get(null), "The newly computed value must replace the sentinel entry");
    }

    @Test
    void computeIfAbsent_concurrentRaceReturnsRacedValue() {
        // Arrange: a mock internal map that will simulate a race.
        @SuppressWarnings("unchecked")
        ConcurrentMap<Object, Object> internalMock = mock(ConcurrentMap.class);
        TestConcurrentNullSafeMap<String, String> raceMap = new TestConcurrentNullSafeMap<>(internalMock);
        Object maskedKey = maskNullKey(raceMap, "4");
        // The key is initially absent.
        when(internalMock.get(maskedKey)).thenReturn(null);
        // Simulate another thread inserting "racedValue" during compute.
        when(internalMock.compute(eq(maskedKey), any())).thenAnswer(invocation -> {
            // The lambda supplied by computeIfAbsent would see a non‑null value,
            // so we directly return the raced value (already masked).
            return "racedValue";
        });
        // After compute, a get should return the raced value.
        when(internalMock.get(maskedKey)).thenReturn("racedValue");
        @SuppressWarnings("unchecked")
        Function<String, String> mappingFunction = mock(Function.class);
        when(mappingFunction.apply("4")).thenReturn("firstValue");
        // Act
        String result = raceMap.computeIfAbsent("4", mappingFunction);
        // Assert
        assertEquals("racedValue", result, "When another thread inserts a value, computeIfAbsent must return the raced value");
        verify(mappingFunction, times(1)).apply("4");
    }

    @Test
    void computeIfAbsent_nullMappingFunction_throwsNullPointerException() {
        // Arrange & Act
        assertThrows(NullPointerException.class, () -> map.computeIfAbsent("5", null), "A null mappingFunction must cause NPE per Map contract");
    }

    @Test
    void computeIfAbsent_mappingFunctionThrowsUncheckedException_propagates() {
        // Arrange
        @SuppressWarnings("unchecked")
        Function<String, String> badFunction = mock(Function.class);
        when(badFunction.apply("6")).thenThrow(new IllegalArgumentException("bad"));
        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> map.computeIfAbsent("6", badFunction), "The unchecked exception must be propagated");
        assertEquals("bad", ex.getMessage());
        // Ensure the map was not modified.
        assertFalse(map.containsKey("6"), "Map must remain unchanged after exception");
    }
}
