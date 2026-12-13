package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#remove(Object, Object)}.
 */
public class AbstractConcurrentNullSafeMap_remove_16_STest {

    @Test
    public void testRemove() {
        // Create a mock that calls real methods for the class under test.
        @SuppressWarnings("unchecked")
        AbstractConcurrentNullSafeMap<String, Integer> map =
                (AbstractConcurrentNullSafeMap<String, Integer>) Mockito.mock(
                        AbstractConcurrentNullSafeMap.class,
                        Mockito.CALLS_REAL_METHODS);

        // -------------------------------------------------
        // 1. Key present and value matches – removal should succeed.
        // -------------------------------------------------
        Mockito.when(map.get("a")).thenReturn(1);
        Mockito.when(map.remove("a")).thenReturn(1); // delegate single‑arg remove
        assertTrue("remove should return true when key/value match", map.remove("a", 1));
        Mockito.verify(map, Mockito.times(1)).remove("a");

        // Reset interactions for the next scenario.
        Mockito.reset(map);

        // -------------------------------------------------
        // 2. Key present but value does NOT match – removal must fail.
        // -------------------------------------------------
        Mockito.when(map.get("b")).thenReturn(2);
        // No stubbing for remove(Object) because it must NOT be invoked.
        assertFalse("remove should return false when value does not match", map.remove("b", 3));
        Mockito.verify(map, Mockito.never()).remove("b");

        // Reset interactions for the final scenario.
        Mockito.reset(map);

        // -------------------------------------------------
        // 3. Key absent – removal must fail.
        // -------------------------------------------------
        Mockito.when(map.get("c")).thenReturn(null);
        assertFalse("remove should return false when key is absent", map.remove("c", 5));
        Mockito.verify(map, Mockito.never()).remove("c");
    }
}
