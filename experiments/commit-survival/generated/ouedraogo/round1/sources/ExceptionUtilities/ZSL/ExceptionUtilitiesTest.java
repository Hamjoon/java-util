package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ExceptionUtilitiesTest {

    /**
     * Verify that {@code safelyIgnoreException} does nothing when passed a
     * {@code null} reference.
     */
    @Test
    public void safelyIgnoreException_NullDoesNothing() {
        // Should not throw any exception – simply invoke the method.
        ExceptionUtilities.safelyIgnoreException(null);
    }

    /**
     * Verify that {@code safelyIgnoreException} re‑throws an {@code OutOfMemoryError}
     * unchanged.
     */
    @Test(expected = OutOfMemoryError.class)
    public void safelyIgnoreException_OutOfMemoryErrorIsRethrown() {
        OutOfMemoryError oom = new OutOfMemoryError("simulated OOM");
        ExceptionUtilities.safelyIgnoreException(oom);
    }

    /**
     * Verify that {@code safelyIgnoreException} does not re‑throw a generic
     * {@code RuntimeException}. The method should simply ignore it.
     */
    @Test
    public void safelyIgnoreException_RuntimeExceptionIsIgnored() {
        RuntimeException runtimeEx = new RuntimeException("runtime problem");
        // No exception should propagate out of the call.
        ExceptionUtilities.safelyIgnoreException(runtimeEx);
    }

    /**
     * Verify that {@code safelyIgnoreException} does not re‑throw {@code ThreadDeath}
     * (or any other {@code Error} that is not an {@code OutOfMemoryError}).
     */
    @Test
    public void safelyIgnoreException_ThreadDeathIsIgnored() {
        ThreadDeath threadDeath = new ThreadDeath();
        // The method should swallow the error; no exception is expected.
        ExceptionUtilities.safelyIgnoreException(threadDeath);
    }

    /**
     * Verify that {@code getDeepestException} returns the original throwable
     * when there is no cause chain.
     */
    @Test
    public void getDeepestException_NoCauseReturnsSelf() {
        IllegalArgumentException leaf = new IllegalArgumentException("leaf");
        Throwable result = ExceptionUtilities.getDeepestException(leaf);
        assertSame("When no cause exists, the same instance should be returned", leaf, result);
    }

    /**
     * Verify that {@code getDeepestException} correctly walks a chain of causes
     * and returns the most nested (deepest) throwable.
     */
    @Test
    public void getDeepestException_DeepCauseChain() {
        // Build a three‑level cause chain: top -> middle -> bottom.
        IllegalStateException bottom = new IllegalStateException("bottom");
        RuntimeException middle = new RuntimeException("middle", bottom);
        Exception top = new Exception("top", middle);

        Throwable deepest = ExceptionUtilities.getDeepestException(top);
        assertSame("The deepest throwable should be the bottom of the chain", bottom, deepest);
        assertEquals("Message of deepest throwable must match", "bottom", deepest.getMessage());
    }

    /**
     * Verify that {@code getDeepestException} works with a mixed chain of
     * Errors and Exceptions.
     */
    @Test
    public void getDeepestException_MixedErrorExceptionChain() {
        // Error at the deepest level.
        OutOfMemoryError deepestError = new OutOfMemoryError("deep OOM");
        // Exception wrapping the error.
        Exception middleException = new Exception("middle", deepestError);
        // Error wrapping the exception.
        AssertionError topError = new AssertionError("top", middleException);

        Throwable result = ExceptionUtilities.getDeepestException(topError);
        assertSame("Should return the OutOfMemoryError at the bottom of the chain", deepestError, result);
    }

    /**
     * Ensure that {@code getDeepestException} does not modify the original
     * cause chain (i.e., it should be a read‑only traversal).
     */
    @Test
    public void getDeepestException_DoesNotAlterChain() {
        NullPointerException leaf = new NullPointerException("leaf");
        IllegalArgumentException middle = new IllegalArgumentException("middle", leaf);
        IllegalStateException top = new IllegalStateException("top", middle);

        // Capture the original references.
        Throwable originalTopCause = top.getCause();
        Throwable originalMiddleCause = middle.getCause();

        // Invoke the method.
        Throwable deepest = ExceptionUtilities.getDeepestException(top);

        // Verify that the chain is unchanged.
        assertSame("Top's cause must remain unchanged", originalTopCause, middle);
        assertSame("Middle's cause must remain unchanged", originalMiddleCause, leaf);
        assertSame("Returned deepest throwable must be the leaf", leaf, deepest);
    }
}
