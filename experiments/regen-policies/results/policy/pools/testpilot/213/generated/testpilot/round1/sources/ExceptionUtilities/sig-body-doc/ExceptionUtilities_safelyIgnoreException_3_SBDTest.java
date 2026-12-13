package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tests for {@link ExceptionUtilities#safelyIgnoreException(Runnable)}.
 */
public class ExceptionUtilities_safelyIgnoreException_3_SBDTest {

    @Test
    public void testSafelyIgnoreException() {
        // Scenario 1: Runnable completes normally.
        AtomicBoolean normalExecuted = new AtomicBoolean(false);
        Runnable normalRunnable = () -> normalExecuted.set(true);
        ExceptionUtilities.safelyIgnoreException(normalRunnable);
        assertTrue("Runnable should have been executed", normalExecuted.get());

        // Scenario 2: Runnable throws an exception which must be ignored.
        AtomicBoolean exceptionExecuted = new AtomicBoolean(false);
        Runnable throwingRunnable = () -> {
            exceptionExecuted.set(true);
            throw new RuntimeException("Intentional exception for testing");
        };
        // The method should swallow the exception; no exception should propagate.
        try {
            ExceptionUtilities.safelyIgnoreException(throwingRunnable);
        } catch (Throwable t) {
            fail("ExceptionUtilities.safelyIgnoreException should ignore all Throwables, but caught: " + t);
        }
        assertTrue("Throwing runnable should have been executed despite its exception", exceptionExecuted.get());
    }
}
