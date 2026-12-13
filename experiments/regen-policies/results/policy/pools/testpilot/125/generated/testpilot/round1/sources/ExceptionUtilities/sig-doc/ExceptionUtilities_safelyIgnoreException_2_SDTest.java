package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import java.util.concurrent.Callable;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ExceptionUtilities#safelyIgnoreException(Callable, Object)}.
 */
public class ExceptionUtilities_safelyIgnoreException_2_SDTest {

    @Test
    public void testSafelyIgnoreException() throws Exception {
        // 1. Callable completes normally – the returned value should be used.
        Callable<String> normal = () -> "success";
        String resultNormal = ExceptionUtilities.safelyIgnoreException(normal, "fallback");
        assertEquals("success", resultNormal);

        // 2. Callable throws an exception – the default value should be returned.
        @SuppressWarnings("unchecked")
        Callable<String> throwing = (Callable<String>) Mockito.mock(Callable.class);
        Mockito.when(throwing.call()).thenThrow(new RuntimeException("boom"));
        String resultThrowing = ExceptionUtilities.safelyIgnoreException(throwing, "fallback");
        assertEquals("fallback", resultThrowing);

        // 3. Callable is null – an IllegalArgumentException must be thrown.
        try {
            ExceptionUtilities.safelyIgnoreException(null, "fallback");
            fail("Expected IllegalArgumentException when callable is null");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
