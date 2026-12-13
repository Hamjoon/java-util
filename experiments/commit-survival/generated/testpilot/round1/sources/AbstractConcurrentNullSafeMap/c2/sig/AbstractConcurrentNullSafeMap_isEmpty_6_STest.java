package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#isEmpty()}.
 */
public class AbstractConcurrentNullSafeMap_isEmpty_6_STest {

    @Test
    public void testIsEmpty() {
        // Mock a map that delegates to real methods but allows us to stub size()
        @SuppressWarnings("unchecked")
        AbstractConcurrentNullSafeMap<String, Integer> emptyMap =
                (AbstractConcurrentNullSafeMap<String, Integer>) Mockito.mock(
                        AbstractConcurrentNullSafeMap.class,
                        Mockito.CALLS_REAL_METHODS);

        // When size() returns 0, isEmpty() must return true
        Mockito.when(emptyMap.size()).thenReturn(0);
        assertTrue("Map with size 0 should be empty", emptyMap.isEmpty());

        // When size() returns a positive number, isEmpty() must return false
        @SuppressWarnings("unchecked")
        AbstractConcurrentNullSafeMap<String, Integer> nonEmptyMap =
                (AbstractConcurrentNullSafeMap<String, Integer>) Mockito.mock(
                        AbstractConcurrentNullSafeMap.class,
                        Mockito.CALLS_REAL_METHODS);
        Mockito.when(nonEmptyMap.size()).thenReturn(3);
        assertFalse("Map with size >0 should not be empty", nonEmptyMap.isEmpty());

        // Verify that isEmpty() indeed delegates to size()
        Mockito.verify(emptyMap, Mockito.atLeastOnce()).size();
        Mockito.verify(nonEmptyMap, Mockito.atLeastOnce()).size();
    }
}
