package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import java.util.concurrent.Callable;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ExceptionUtilities_safelyIgnoreException_2_SBTest {

    @Test
    public void testSafelyIgnoreException() throws Exception {
        // Scenario 1: Callable completes normally – the returned value should be used.
        Callable<String> successfulCallable = () -> "result";
        String success = ExceptionUtilities.safelyIgnoreException(successfulCallable, "default");
        assertEquals("result", success);

        // Scenario 2: Callable throws an exception – the default value should be returned.
        @SuppressWarnings("unchecked")
        Callable<String> failingCallable = (Callable<String>) Mockito.mock(Callable.class);
        Mockito.when(failingCallable.call()).thenThrow(new RuntimeException("boom"));
        String fallback = ExceptionUtilities.safelyIgnoreException(failingCallable, "default");
        assertEquals("default", fallback);
    }
}
