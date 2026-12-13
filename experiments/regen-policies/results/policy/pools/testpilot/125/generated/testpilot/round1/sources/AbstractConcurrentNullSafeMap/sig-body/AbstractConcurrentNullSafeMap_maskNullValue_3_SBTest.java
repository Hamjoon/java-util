package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_maskNullValue_3_SBTest {

    @Test
    public void testMaskNullValue() throws Exception {
        // Create a mock of the abstract class that calls real methods.
        @SuppressWarnings("unchecked")
        AbstractConcurrentNullSafeMap<Object, Object> map =
                (AbstractConcurrentNullSafeMap<Object, Object>) Mockito.mock(
                        AbstractConcurrentNullSafeMap.class,
                        Mockito.CALLS_REAL_METHODS);

        // Access the protected method via reflection.
        Method maskMethod = AbstractConcurrentNullSafeMap.class
                .getDeclaredMethod("maskNullValue", Object.class);
        maskMethod.setAccessible(true);

        // 1. When the value is null we expect the sentinel instance.
        Object nullResult = maskMethod.invoke(map, new Object[]{null});
        assertSame("maskNullValue(null) should return the NullSentinel instance",
                AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE, nullResult);

        // 2. When the value is a non‑null object we expect the same object back.
        Object payload = new Object();
        Object payloadResult = maskMethod.invoke(map, payload);
        assertSame("maskNullValue(non‑null) should return the original value",
                payload, payloadResult);

        // 3. When the value is already the sentinel we still get the same sentinel back.
        Object sentinel = AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE;
        Object sentinelResult = maskMethod.invoke(map, sentinel);
        assertSame("maskNullValue(sentinel) should return the sentinel unchanged",
                sentinel, sentinelResult);
    }
}
