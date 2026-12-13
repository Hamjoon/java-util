package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for the protected {@code maskNullValue} method of {@link AbstractConcurrentNullSafeMap}.
 * The test class resides in the same package, therefore it can invoke the protected method directly.
 */
public class AbstractConcurrentNullSafeMap_maskNullValue_3_STest {

    @Test
    public void testMaskNullValue() {
        // Create a mock that calls real methods for a concrete instance of the abstract class.
        @SuppressWarnings("unchecked")
        AbstractConcurrentNullSafeMap<Object, Object> map =
                (AbstractConcurrentNullSafeMap<Object, Object>) Mockito.mock(
                        AbstractConcurrentNullSafeMap.class,
                        Mockito.CALLS_REAL_METHODS);

        // 1. Masking a null value must return a non‑null sentinel object.
        Object maskedNull = map.maskNullValue(null);
        assertNotNull("maskNullValue(null) should not return null", maskedNull);

        // 2. The sentinel must be consistent – the same object should be returned for each null.
        Object maskedNullAgain = map.maskNullValue(null);
        assertSame("maskNullValue(null) should return the same sentinel instance each time",
                maskedNull, maskedNullAgain);

        // 3. Non‑null values must be returned unchanged.
        String nonNull = "nonNullValue";
        Object result = map.maskNullValue(nonNull);
        assertSame("maskNullValue(nonNull) should return the original value unchanged", nonNull, result);
    }
}
