package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import java.util.concurrent.Callable;
import static org.junit.Assert.*;

public class ExceptionUtilities_safelyIgnoreException_2_SBDTest {

    @Test
    public void testSafelyIgnoreException() {
        // 1. Callable that returns a value – should return that value, not the default.
        Callable<String> successCallable = () -> "actualResult";
        String result = ExceptionUtilities.safelyIgnoreException(successCallable, "defaultResult");
        assertEquals("When callable succeeds, the returned value should be the callable's result",
                     "actualResult", result);

        // 2. Callable that throws an exception – should return the default value.
        Callable<String> failingCallable = () -> {
            throw new IllegalStateException("forced failure");
        };
        String fallback = ExceptionUtilities.safelyIgnoreException(failingCallable, "defaultResult");
        assertEquals("When callable throws, the default value should be returned",
                     "defaultResult", fallback);

        // 3. Null callable – the utility treats a null callable as a failure and returns the default value.
        String nullResult = ExceptionUtilities.safelyIgnoreException(null, "defaultResult");
        assertEquals("When callable is null, the default value should be returned",
                     "defaultResult", nullResult);
    }
}
