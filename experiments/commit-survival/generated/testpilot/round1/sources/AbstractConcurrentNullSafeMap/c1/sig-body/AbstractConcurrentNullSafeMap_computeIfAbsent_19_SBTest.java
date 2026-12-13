package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AbstractConcurrentNullSafeMap_computeIfAbsent_19_SBTest {

    /**
     * A minimal concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that treats keys and values as non‑null (no special masking). This is
     * sufficient for exercising {@code computeIfAbsent} without pulling in the
     * full library implementation.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        public TestMap() {
            super(new ConcurrentHashMap<>());
        }

        @Override
        protected Object maskNullKey(Object key) {
            return key;               // no special handling
        }

        @Override
        protected Object maskNullValue(Object value) {
            return value;             // no special handling
        }

        @SuppressWarnings("unchecked")
        @Override
        protected K unmaskNullKey(Object key) {
            return (K) key;
        }

        @SuppressWarnings("unchecked")
        @Override
        protected V unmaskNullValue(Object value) {
            return (V) value;
        }
    }

    @Test
    public void testComputeIfAbsent() {
        // Arrange
        TestMap<String, Integer> map = new TestMap<>();

        @SuppressWarnings("unchecked")
        Function<String, Integer> mappingFunction = mock(Function.class);
        when(mappingFunction.apply("present")).thenReturn(42);
        when(mappingFunction.apply("absent")).thenReturn(null);

        // Act – first call, key absent, mapping function should be invoked
        Integer firstResult = map.computeIfAbsent("present", mappingFunction);
        // Assert – value is stored and function called exactly once
        assertEquals(Integer.valueOf(42), firstResult);
        verify(mappingFunction, times(1)).apply("present");

        // Act – second call with same key, value already present, function must NOT be invoked again
        Integer secondResult = map.computeIfAbsent("present", mappingFunction);
        // Assert – same value returned, no additional invocation
        assertEquals(Integer.valueOf(42), secondResult);
        verifyNoMoreInteractions(mappingFunction);

        // Act – key that maps to null (function returns null)
        Integer nullResult = map.computeIfAbsent("absent", mappingFunction);
        // Assert – result is null and no entry is created for the key
        assertNull(nullResult);
        // The mapping function should have been called for "absent"
        verify(mappingFunction, times(1)).apply("absent");
        // Ensure the map does not contain the key after a null result
        assertFalse(map.containsKey("absent"));
    }
}
