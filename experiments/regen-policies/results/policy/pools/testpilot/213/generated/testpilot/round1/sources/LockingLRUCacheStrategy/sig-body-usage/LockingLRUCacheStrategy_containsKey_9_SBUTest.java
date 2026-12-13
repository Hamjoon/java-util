package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_containsKey_9_SBUTest {

    @Test
    public void testContainsKey() {
        // Arrange – create a mock cache and define its behaviour
        ConcurrentHashMapNullSafe mockCache = Mockito.mock(ConcurrentHashMapNullSafe.class);
        String keyPresent = "present";
        String keyAbsent = "absent";

        Mockito.when(mockCache.containsKey(keyPresent)).thenReturn(true);
        Mockito.when(mockCache.containsKey(keyAbsent)).thenReturn(false);

        // The strategy normally needs a max‑size; 5 is arbitrary for the test
        LockingLRUCacheStrategy strategy = new LockingLRUCacheStrategy(5);

        // Inject the mock cache into the strategy via reflection
        try {
            Field cacheField = LockingLRUCacheStrategy.class.getDeclaredField("cache");
            cacheField.setAccessible(true);
            cacheField.set(strategy, mockCache);
        } catch (Exception e) {
            fail("Failed to inject mock cache: " + e);
        }

        // Act & Assert – verify that containsKey delegates to the underlying cache
        assertTrue("Key that should exist was not found", strategy.containsKey(keyPresent));
        assertFalse("Key that should not exist was reported as present", strategy.containsKey(keyAbsent));

        // Verify that the underlying cache was queried with the exact keys
        Mockito.verify(mockCache).containsKey(keyPresent);
        Mockito.verify(mockCache).containsKey(keyAbsent);
    }
}
