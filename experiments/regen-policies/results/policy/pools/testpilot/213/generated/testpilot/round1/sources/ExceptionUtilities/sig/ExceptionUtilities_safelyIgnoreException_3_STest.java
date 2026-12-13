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
public class ExceptionUtilities_safelyIgnoreException_3_STest {

    @Test
    public void testSafelyIgnoreException() {
        // Runnable that throws a RuntimeException when run()
        Runnable throwingRunnable = Mockito.mock(Runnable.class);
        Mockito.doThrow(new RuntimeException("expected")).when(throwingRunnable).run();

        // Runnable that does nothing (normal execution)
        Runnable normalRunnable = Mockito.mock(Runnable.class);

        // The method under test should *not* propagate the exception from throwingRunnable
        // and should simply execute normalRunnable without side‑effects.
        // If an exception propagates the test will fail automatically.
        ExceptionUtilities.safelyIgnoreException(throwingRunnable);
        ExceptionUtilities.safelyIgnoreException(normalRunnable);

        // Verify that each runnable's run() method was indeed invoked exactly once.
        Mockito.verify(throwingRunnable, Mockito.times(1)).run();
        Mockito.verify(normalRunnable, Mockito.times(1)).run();

        // Additional sanity check using Hamcrest to demonstrate the imported matcher.
        // Since verify() returns void, we assert true to keep the test meaningful.
        assertThat("Both runnables should have been executed once", true, Matchers.is(true));
    }
}
