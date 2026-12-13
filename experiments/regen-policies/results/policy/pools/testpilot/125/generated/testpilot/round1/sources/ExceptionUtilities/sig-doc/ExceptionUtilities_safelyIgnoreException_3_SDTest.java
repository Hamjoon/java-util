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
        // Runnable that throws a RuntimeException when run()
        Runnable throwingRunnable = Mockito.mock(Runnable.class);
        Mockito.doThrow(new RuntimeException("expected")).when(throwingRunnable).run();

        // Runnable that does nothing (normal execution)
        Runnable normalRunnable = Mockito.mock(Runnable.class);

        // The method under test should *not* propagate the exception from throwingRunnable
        // and should simply return after invoking run().
        ExceptionUtilities.safelyIgnoreException(throwingRunnable);
        // If an exception had been propagated, the test would have failed already.

        // Verify that the throwing runnable's run() method was indeed invoked.
        Mockito.verify(throwingRunnable, Mockito.times(1)).run();

        // Now test the normal case – the runnable should be executed exactly once.
        ExceptionUtilities.safelyIgnoreException(normalRunnable);
        Mockito.verify(normalRunnable, Mockito.times(1)).run();

        // Additional sanity check: ensure no further interactions occurred.
        Mockito.verifyNoMoreInteractions(throwingRunnable, normalRunnable);
    }
}
