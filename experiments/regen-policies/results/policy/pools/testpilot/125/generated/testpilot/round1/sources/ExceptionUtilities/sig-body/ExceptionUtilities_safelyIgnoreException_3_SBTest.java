package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicBoolean;

public class ExceptionUtilities_safelyIgnoreException_3_SBTest {

    @Test
    public void testSafelyIgnoreException() {
        // --------- Scenario 1: Runnable throws an exception (should be ignored) ----------
        Runnable throwingRunnable = Mockito.mock(Runnable.class);
        Mockito.doThrow(new RuntimeException("expected")).when(throwingRunnable).run();

        // The method must swallow the exception – no exception should escape here.
        ExceptionUtilities.safelyIgnoreException(throwingRunnable);

        // Verify that the runnable's run() method was indeed invoked once.
        Mockito.verify(throwingRunnable, Mockito.times(1)).run();

        // --------- Scenario 2: Runnable executes normally ----------
        AtomicBoolean executed = new AtomicBoolean(false);
        Runnable normalRunnable = () -> executed.set(true);

        ExceptionUtilities.safelyIgnoreException(normalRunnable);

        // The flag must be true, proving that the runnable was executed.
        assertTrue("The runnable should have been executed", executed.get());
    }
}
