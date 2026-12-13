package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ExceptionUtilities_safelyIgnoreException_3_SBTest {

    @Test
    public void testSafelyIgnoreException() {
        // ----------- Scenario 1: Runnable throws an exception -----------
        Runnable throwingRunnable = Mockito.mock(Runnable.class);
        Mockito.doThrow(new RuntimeException("boom")).when(throwingRunnable).run();

        // The method must swallow the exception – no exception should be propagated.
        ExceptionUtilities.safelyIgnoreException(throwingRunnable);

        // Verify that the runnable's run() method was indeed invoked.
        Mockito.verify(throwingRunnable, Mockito.times(1)).run();

        // ----------- Scenario 2: Runnable executes normally -----------
        final boolean[] executed = {false};
        Runnable normalRunnable = () -> executed[0] = true;

        ExceptionUtilities.safelyIgnoreException(normalRunnable);

        // The runnable should have been executed, setting the flag to true.
        assertTrue("The runnable should have been executed without being ignored.", executed[0]);
    }
}
