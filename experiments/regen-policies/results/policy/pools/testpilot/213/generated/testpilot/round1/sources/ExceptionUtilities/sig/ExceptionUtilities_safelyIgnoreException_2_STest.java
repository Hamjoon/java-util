package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import java.util.concurrent.Callable;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ExceptionUtilities_safelyIgnoreException_2_STest {

    @Test
    public void testSafelyIgnoreException() throws Exception {
        // Scenario 1: Callable completes normally – the returned value should be used.
        Callable<String> normalCallable = () -> "result";
        String normalResult = ExceptionUtilities.safelyIgnoreException(normalCallable, "default");
        assertEquals("result", normalResult);

        // Scenario 2: Callable throws an exception – the default value should be returned.
        @SuppressWarnings("unchecked")
        Callable<String> throwingCallable = (Callable<String>) Mockito.mock(Callable.class);
        Mockito.when(throwingCallable.call()).thenThrow(new RuntimeException("boom"));
        String fallbackResult = ExceptionUtilities.safelyIgnoreException(throwingCallable, "fallback");
        assertThat(fallbackResult, is("fallback"));
    }
}
