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

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_computeIfAbsent_Test {

    private TestMap<String, String> map;

    /**
     * Concrete implementation used only for testing.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        TestMap() {
            super(new ConcurrentHashMap<>());
        }

        /**
         * Expose the protected internal map for occasional assertions.
         */
        ConcurrentMap<Object, Object> getInternalMap() {
            return internalMap;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new TestMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure each test starts with a clean map.
        map.clear();
    }

    @Test
    void computeIfAbsent_returnsExistingValueWhenKeyAlreadyPresent() {
        // given
        map.put("a", "existing");
        @SuppressWarnings("unchecked")
        Function<String, String> mappingFunction = mock(Function.class);
        // when
        String result = map.computeIfAbsent("a", mappingFunction);
        // then
        assertEquals("existing", result);
        verify(mappingFunction, never()).apply(any());
    }

    @Test
    void computeIfAbsent_computesAndStoresWhenKeyAbsentAndMappingReturnsNonNull() {
        // given
        @SuppressWarnings("unchecked")
        Function<String, String> mappingFunction = mock(Function.class);
        when(mappingFunction.apply("b")).thenReturn("computed");
        // when
        String result = map.computeIfAbsent("b", mappingFunction);
        // then
        assertEquals("computed", result);
        verify(mappingFunction, times(1)).apply("b");
        assertEquals("computed", map.get("b"));
    }

    @Test
    void computeIfAbsent_returnsNullAndDoesNotStoreWhenMappingReturnsNull() {
        // given
        @SuppressWarnings("unchecked")
        Function<String, String> mappingFunction = mock(Function.class);
        when(mappingFunction.apply("c")).thenReturn(null);
        // when
        String result = map.computeIfAbsent("c", mappingFunction);
        // then
        assertNull(result);
        verify(mappingFunction, times(1)).apply("c");
        assertFalse(map.containsKey("c"));
    }

    @Test
    void computeIfAbsent_handlesNullKeyCorrectly() {
        // given
        map.put(null, "nullKeyValue");
        @SuppressWarnings("unchecked")
        Function<String, String> mappingFunction = mock(Function.class);
        // when
        String result = map.computeIfAbsent(null, mappingFunction);
        // then
        assertEquals("nullKeyValue", result);
        verify(mappingFunction, never()).apply(any());
    }

    @Test
    void computeIfAbsent_replacesNullValueWithComputedValue() {
        // given
        // store a null value (masked internally)
        map.put("d", null);
        @SuppressWarnings("unchecked")
        Function<String, String> mappingFunction = mock(Function.class);
        when(mappingFunction.apply("d")).thenReturn("newValue");
        // when
        String result = map.computeIfAbsent("d", mappingFunction);
        // then
        assertEquals("newValue", result);
        verify(mappingFunction, times(1)).apply("d");
        assertEquals("newValue", map.get("d"));
    }

    @Test
    void computeIfAbsent_existingNonNullValue_NoComputationPerformed() {
        // given: map already contains key "alpha" -> "A"
        map.put("alpha", "A");
        @SuppressWarnings("unchecked")
        Function<String, String> mappingFunction = mock(Function.class);
        // No stubbing needed because the function must never be called.
        // when
        String result = map.computeIfAbsent("alpha", mappingFunction);
        // then
        assertEquals("A", result, "Should return the existing non‑null value");
        verify(mappingFunction, never()).apply(any());
    }

    @Test
    void computeIfAbsent_nullKeyWithExistingNonNullValue_NoComputationPerformed() {
        // given: map already contains a null key mapped to "existing"
        map.put(null, "existing");
        @SuppressWarnings("unchecked")
        Function<String, String> mappingFunction = mock(Function.class);
        // mappingFunction should never be invoked
        // when
        String result = map.computeIfAbsent(null, mappingFunction);
        // then
        assertEquals("existing", result, "Should return the existing value for null key");
        verify(mappingFunction, never()).apply(any());
    }

    @Test
    void computeIfAbsent_nullMappingFunction_throwsNullPointerException() {
        // given
        int initialSize = map.size();
        // when / then
        NullPointerException npe = assertThrows(NullPointerException.class, () -> map.computeIfAbsent("anyKey", null), "computeIfAbsent must throw NPE when mappingFunction is null");
        assertNotNull(npe);
        // Ensure the map was not modified as a result of the exception
        assertEquals(initialSize, map.size(), "Map size should remain unchanged after NPE");
    }

    @Test
    void computeIfAbsent_mappingFunctionThrowsRuntimeException_propagates() {
        // given
        Function<String, String> throwingFunction = key -> {
            throw new IllegalStateException("boom");
        };
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> map.computeIfAbsent("trigger", throwingFunction), "Exception from mappingFunction must propagate");
        assertEquals("boom", ex.getMessage());
        // The key must not be present after the exception
        assertFalse(map.containsKey("trigger"), "Key should not be stored when mappingFunction throws");
    }
}
