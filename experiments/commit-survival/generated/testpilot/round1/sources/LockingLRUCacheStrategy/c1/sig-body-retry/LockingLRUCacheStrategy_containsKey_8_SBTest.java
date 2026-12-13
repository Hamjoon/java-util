package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

public class LockingLRUCacheStrategy_containsKey_8_SBTest {

    @Test
    public void testContainsKey() throws Exception {
        // Arrange – create a mock for the internal cache
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<Object, Object> mockCache = Mockito.mock(ConcurrentHashMapNullSafe.class);

        // Define behaviour for two distinct keys
        String presentKey = "present";
        String absentKey  = "absent";

        Mockito.when(mockCache.containsKey(presentKey)).thenReturn(true);
        Mockito.when(mockCache.containsKey(absentKey)).thenReturn(false);

        // Create the strategy instance (the constructor requires a capacity argument)
        LockingLRUCacheStrategy<Object, Object> strategy = new LockingLRUCacheStrategy<>(16);

        // Inject the mock cache via reflection
        Field cacheField = LockingLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        cacheField.set(strategy, mockCache);

        // Act & Assert – verify that containsKey forwards to the underlying cache
        assertTrue("containsKey should return true for a key that the cache reports as present",
                strategy.containsKey(presentKey));

        assertFalse("containsKey should return false for a key that the cache reports as absent",
                strategy.containsKey(absentKey));

        // Verify that the underlying cache's containsKey method was invoked with the correct arguments
        Mockito.verify(mockCache).containsKey(presentKey);
        Mockito.verify(mockCache).containsKey(absentKey);
    }
}
