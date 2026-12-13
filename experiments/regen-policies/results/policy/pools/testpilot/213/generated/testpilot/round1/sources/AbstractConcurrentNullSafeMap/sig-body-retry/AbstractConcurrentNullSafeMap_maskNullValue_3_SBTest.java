package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.NullSentinel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import org.mockito.Mockito;

/**
 * Tests the protected {@code maskNullValue(V)} method of {@link AbstractConcurrentNullSafeMap}.
 * The method should replace a {@code null} value with {@link NullSentinel#NULL_VALUE}
 * and return any non‑null value unchanged.
 */
public class AbstractConcurrentNullSafeMap_maskNullValue_3_SBTest {

    @Test
    public void testMaskNullValue() throws Exception {
        // Create a partial mock that calls real methods for the abstract class.
        AbstractConcurrentNullSafeMap<?, ?> map = Mockito.mock(
                AbstractConcurrentNullSafeMap.class,
                Mockito.CALLS_REAL_METHODS);

        // Obtain the protected method via reflection.
        Method maskMethod = AbstractConcurrentNullSafeMap.class
                .getDeclaredMethod("maskNullValue", Object.class);
        maskMethod.setAccessible(true);

        // 1. When the input is null the sentinel should be returned.
        Object resultForNull = maskMethod.invoke(map, (Object) null);
        assertSame("maskNullValue(null) should return NullSentinel.NULL_VALUE",
                NullSentinel.NULL_VALUE, resultForNull);

        // 2. When the input is a non‑null object the same instance should be returned.
        Object nonNull = new Object();
        Object resultForNonNull = maskMethod.invoke(map, nonNull);
        assertSame("maskNullValue(non‑null) should return the original value",
                nonNull, resultForNonNull);
    }
}
