package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link LockingLRUCacheStrategy#containsKey(Object)}.
 */
public class LockingLRUCacheStrategy_containsKey_8_SBTest {

    @Test
    public void testContainsKey() throws Exception {
        // Arrange – create a mock underlying cache
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<Object, Object> mockCache = Mockito.mock(ConcurrentHashMapNullSafe.class);
        String presentKey = "present";
        String absentKey = "absent";

        // Define mock behaviour
        Mockito.when(mockCache.containsKey(presentKey)).thenReturn(true);
        Mockito.when(mockCache.containsKey(absentKey)).thenReturn(false);

        // Create the strategy instance.
        // LockingLRUCacheStrategy does not have a no‑arg constructor; it requires a max‑size argument.
        // The exact value is irrelevant for this test – we just need a valid instance.
        LockingLRUCacheStrategy<Object, Object> strategy = new LockingLRUCacheStrategy<>(10);

        // Inject the mock cache via reflection
        Field cacheField = LockingLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        cacheField.set(strategy, mockCache);

        // Act & Assert
        assertTrue("containsKey should return true for a key that the underlying cache reports as present",
                strategy.containsKey(presentKey));

        assertFalse("containsKey should return false for a key that the underlying cache reports as absent",
                strategy.containsKey(absentKey));

        // Verify that the underlying cache was queried exactly once for each key
        Mockito.verify(mockCache, Mockito.times(1)).containsKey(presentKey);
        Mockito.verify(mockCache, Mockito.times(1)).containsKey(absentKey);
    }
}
