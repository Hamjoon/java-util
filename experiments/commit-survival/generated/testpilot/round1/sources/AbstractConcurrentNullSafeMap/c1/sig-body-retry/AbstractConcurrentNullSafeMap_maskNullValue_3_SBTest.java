package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_maskNullValue_3_SBTest {

    @Test
    public void testMaskNullValue() throws Exception {
        // Create a mock that calls real methods (so the protected method is usable)
        @SuppressWarnings("unchecked")
        AbstractConcurrentNullSafeMap<Object, Object> mapMock =
                (AbstractConcurrentNullSafeMap<Object, Object>) Mockito.mock(
                        AbstractConcurrentNullSafeMap.class,
                        Mockito.CALLS_REAL_METHODS);

        // Obtain the protected method via reflection
        Method maskMethod = AbstractConcurrentNullSafeMap.class
                .getDeclaredMethod("maskNullValue", Object.class);
        maskMethod.setAccessible(true);

        // Retrieve the sentinel instance used by the class (normally NullSentinel.NULL_VALUE)
        Field sentinelField = AbstractConcurrentNullSafeMap.class
                .getDeclaredField("NULL_VALUE");
        sentinelField.setAccessible(true);
        Object sentinel = sentinelField.get(null);

        // 1. When the value is null we expect the sentinel object
        Object resultForNull = maskMethod.invoke(mapMock, (Object) null);
        assertSame("maskNullValue(null) should return the sentinel instance",
                sentinel, resultForNull);

        // 2. When the value is non‑null we expect the same instance back
        String nonNull = "someValue";
        Object resultForNonNull = maskMethod.invoke(mapMock, nonNull);
        assertSame("maskNullValue(non‑null) should return the original value",
                nonNull, resultForNonNull);

        // 3. Ensure the sentinel is not returned for a non‑null value
        assertNotEquals("Sentinel must not be returned for non‑null values",
                sentinel, resultForNonNull);
    }
}
