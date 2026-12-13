package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import java.util.concurrent.Callable;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class ExceptionUtilities_safelyIgnoreException_2_STest {

    @Test
    public void testSafelyIgnoreException() throws Exception {
        // Scenario 1: Callable executes successfully and its result is returned.
        Callable<String> successfulCallable = () -> "success";
        String resultSuccess = ExceptionUtilities.safelyIgnoreException(successfulCallable, "default");
        assertThat(resultSuccess, is("success"));

        // Scenario 2: Callable throws an exception; the default value should be returned.
        @SuppressWarnings("unchecked")
        Callable<String> failingCallable = (Callable<String>) Mockito.mock(Callable.class);
        Mockito.when(failingCallable.call()).thenThrow(new RuntimeException("boom"));
        String resultFailure = ExceptionUtilities.safelyIgnoreException(failingCallable, "default");
        assertThat(resultFailure, is("default"));
    }
}
