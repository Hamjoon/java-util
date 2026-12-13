package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_maskNullKey_1_SBTest {

    @Test
    public void testMaskNullKey() throws Exception {
        // Create a mock of the abstract class that calls real methods for non‑stubbed invocations.
        @SuppressWarnings("unchecked")
        AbstractConcurrentNullSafeMap<Object, Object> map =
                (AbstractConcurrentNullSafeMap<Object, Object>) Mockito.mock(
                        AbstractConcurrentNullSafeMap.class,
                        Mockito.CALLS_REAL_METHODS);

        // Obtain the protected method via reflection.
        Method maskNullKey = AbstractConcurrentNullSafeMap.class
                .getDeclaredMethod("maskNullKey", Object.class);
        maskNullKey.setAccessible(true);

        // Case 1: key is null → should return the sentinel object.
        Object nullResult = maskNullKey.invoke(map, (Object) null);
        assertSame("maskNullKey(null) should return the NULL_KEY sentinel",
                AbstractConcurrentNullSafeMap.NullSentinel.NULL_KEY, nullResult);

        // Case 2: key is a non‑null object → should return the same object.
        String key = "nonNullKey";
        Object nonNullResult = maskNullKey.invoke(map, key);
        assertSame("maskNullKey(non‑null) should return the original key", key, nonNullResult);
    }
}
