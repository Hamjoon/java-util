package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import org.mockito.Mockito;

/**
 * Tests the protected {@code maskNullKey(K)} method of {@link AbstractConcurrentNullSafeMap}.
 * The method should replace a {@code null} key with an internal sentinel object,
 * while leaving non‑null keys unchanged.
 */
public class AbstractConcurrentNullSafeMap_maskNullKey_1_STest {

    @Test
    public void testMaskNullKey() throws Exception {
        // Create a mock of the abstract class that calls real methods for non‑abstract members.
        @SuppressWarnings("unchecked")
        AbstractConcurrentNullSafeMap<Object, Object> map =
                (AbstractConcurrentNullSafeMap<Object, Object>) Mockito.mock(
                        AbstractConcurrentNullSafeMap.class,
                        Mockito.CALLS_REAL_METHODS);

        // Obtain the protected method via reflection.
        Method maskNullKey = AbstractConcurrentNullSafeMap.class
                .getDeclaredMethod("maskNullKey", Object.class);
        maskNullKey.setAccessible(true);

        // 1. Passing a null key should return a non‑null sentinel object.
        Object sentinel1 = maskNullKey.invoke(map, (Object) null);
        assertNotNull("Sentinel for null key must not be null", sentinel1);

        // 2. Re‑invoking with null must return the *same* sentinel instance.
        Object sentinel2 = maskNullKey.invoke(map, (Object) null);
        assertSame("Sentinel must be the same instance for repeated null keys", sentinel1, sentinel2);

        // 3. A non‑null key should be returned unchanged.
        String key = "myKey";
        Object returned = maskNullKey.invoke(map, key);
        assertSame("Non‑null key must be returned unchanged", key, returned);

        // 4. The sentinel must be distinct from any legitimate key.
        assertNotSame("Sentinel must not be equal to a real key", key, sentinel1);
    }
}
