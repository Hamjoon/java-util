package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ExceptionUtilities#safelyIgnoreException(Runnable)}.
 */
public class ExceptionUtilities_safelyIgnoreException_3_SDTest {

    @Test
    public void testSafelyIgnoreException() {
        // 1. Verify that a runnable that does not throw is executed exactly once.
        Runnable normalRunnable = Mockito.mock(Runnable.class);
        ExceptionUtilities.safelyIgnoreException(normalRunnable);
        Mockito.verify(normalRunnable, Mockito.times(1)).run();

        // 2. Verify that a runnable that throws an exception is still executed,
        //    and that the exception is suppressed (i.e., does not propagate).
        Runnable throwingRunnable = Mockito.mock(Runnable.class);
        RuntimeException toThrow = new RuntimeException("expected");
        Mockito.doThrow(toThrow).when(throwingRunnable).run();

        // The call should not propagate the RuntimeException.
        try {
            ExceptionUtilities.safelyIgnoreException(throwingRunnable);
        } catch (Throwable t) {
            fail("ExceptionUtilities.safelyIgnoreException should suppress all Throwables, but caught: " + t);
        }

        // Verify that the runnable's run method was still invoked.
        Mockito.verify(throwingRunnable, Mockito.times(1)).run();
    }
}
