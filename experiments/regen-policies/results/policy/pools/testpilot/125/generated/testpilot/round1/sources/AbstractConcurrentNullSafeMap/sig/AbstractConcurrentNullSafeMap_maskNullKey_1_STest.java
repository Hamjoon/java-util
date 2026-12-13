package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_maskNullKey_1_STest {

    @Test
    public void testMaskNullKey() throws Exception {
        // Create a real‑method mock of the abstract class so we can call the protected method.
        AbstractConcurrentNullSafeMap<Object, Object> map =
                Mockito.mock(AbstractConcurrentNullSafeMap.class, Mockito.CALLS_REAL_METHODS);

        // Obtain the protected method via reflection.
        Method maskNullKey = AbstractConcurrentNullSafeMap.class
                .getDeclaredMethod("maskNullKey", Object.class);
        maskNullKey.setAccessible(true);

        // 1. Null key should be replaced by a non‑null sentinel object.
        Object maskedNull1 = maskNullKey.invoke(map, new Object[]{null});
        Object maskedNull2 = maskNullKey.invoke(map, new Object[]{null});

        assertNotNull("maskNullKey(null) must not return null", maskedNull1);
        assertSame("Two null keys must be masked to the same sentinel instance", maskedNull1, maskedNull2);

        // 2. Non‑null key must be returned unchanged.
        String key = "myKey";
        Object maskedKey = maskNullKey.invoke(map, key);
        assertEquals("maskNullKey(non‑null) must return the original key", key, maskedKey);
        assertSame("maskNullKey(non‑null) must return the same instance", key, maskedKey);

        // 3. Sentinel must be distinct from any real key.
        assertNotEquals("Sentinel must not be equal to a real key", key, maskedNull1);
    }
}
