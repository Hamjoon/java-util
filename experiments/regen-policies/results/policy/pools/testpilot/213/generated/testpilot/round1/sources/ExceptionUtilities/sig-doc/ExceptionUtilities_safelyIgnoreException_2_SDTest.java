package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import java.util.concurrent.Callable;
import static org.junit.Assert.*;

public class ExceptionUtilities_safelyIgnoreException_2_SDTest {

    @Test
    public void testSafelyIgnoreException() {
        // 1. Callable completes normally – should return its value
        Callable<String> success = () -> "ok";
        String normalResult = ExceptionUtilities.safelyIgnoreException(success, "default");
        assertEquals("ok", normalResult);

        // 2. Callable throws an exception – should return the supplied default value
        Callable<String> failing = () -> { throw new RuntimeException("boom"); };
        String fallbackResult = ExceptionUtilities.safelyIgnoreException(failing, "default");
        assertEquals("default", fallbackResult);

        // 3. Callable is null – should throw IllegalArgumentException
        try {
            ExceptionUtilities.safelyIgnoreException(null, "default");
            fail("Expected IllegalArgumentException when callable is null");
        } catch (IllegalArgumentException expected) {
            // expected path – test passes
        }
    }
}
