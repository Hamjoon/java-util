package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.Callable;

public class ExceptionUtilities_safelyIgnoreException_2_SBTest {

    @Test
    public void testSafelyIgnoreException() throws Exception {
        // Scenario 1: Callable completes normally – the returned value should be used.
        Callable<String> successfulCallable = () -> "actualResult";
        String resultWhenSuccessful = ExceptionUtilities.safelyIgnoreException(successfulCallable, "defaultResult");
        assertEquals("actualResult", resultWhenSuccessful);

        // Scenario 2: Callable throws an exception – the default value should be returned.
        Callable<String> failingCallable = () -> {
            throw new RuntimeException("simulated failure");
        };
        String resultWhenFailing = ExceptionUtilities.safelyIgnoreException(failingCallable, "defaultResult");
        assertEquals("defaultResult", resultWhenFailing);
    }
}
