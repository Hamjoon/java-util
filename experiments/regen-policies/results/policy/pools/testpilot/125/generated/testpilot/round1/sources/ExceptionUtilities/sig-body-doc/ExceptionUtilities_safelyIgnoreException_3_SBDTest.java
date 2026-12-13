package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ExceptionUtilities_safelyIgnoreException_3_SBDTest {

    @Test
    public void testSafelyIgnoreException() {
        // Scenario 1: Runnable completes normally
        Runnable normalRunnable = Mockito.mock(Runnable.class);
        ExceptionUtilities.safelyIgnoreException(normalRunnable);
        Mockito.verify(normalRunnable).run();

        // Scenario 2: Runnable throws a RuntimeException (or any Throwable)
        Runnable throwingRunnable = Mockito.mock(Runnable.class);
        Mockito.doThrow(new IllegalStateException("boom")).when(throwingRunnable).run();

        try {
            ExceptionUtilities.safelyIgnoreException(throwingRunnable);
            // No exception should propagate; reaching here means the method behaved correctly.
        } catch (Throwable t) {
            fail("ExceptionUtilities.safelyIgnoreException should ignore all Throwables, but it propagated: " + t);
        }

        // Verify that the runnable's run method was still invoked despite the exception.
        Mockito.verify(throwingRunnable).run();
    }
}
