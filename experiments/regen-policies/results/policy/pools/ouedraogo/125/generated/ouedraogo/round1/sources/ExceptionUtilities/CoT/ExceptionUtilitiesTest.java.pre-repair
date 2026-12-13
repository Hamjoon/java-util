package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.concurrent.Callable;

/**
 * Tests for {@link ExceptionUtilities}.
 */
public class ExceptionUtilitiesTest {

    /* -------------------------------------------------
     *  Tests for getDeepestException
     * ------------------------------------------------- */

    @Test
    public void testGetDeepestException_NoCause() {
        IllegalArgumentException ex = new IllegalArgumentException("root");
        Throwable deepest = ExceptionUtilities.getDeepestException(ex);
        assertSame("When there is no cause the same exception should be returned", ex, deepest);
    }

    @Test
    public void testGetDeepestException_WithChain() {
        Exception leaf = new Exception("leaf");
        RuntimeException middle = new RuntimeException("middle", leaf);
        IllegalStateException root = new IllegalStateException("root", middle);

        Throwable deepest = ExceptionUtilities.getDeepestException(root);
        assertSame("Should return the most nested cause", leaf, deepest);
    }

    @Test(expected = NullPointerException.class)
    public void testGetDeepestException_NullArgument() {
        ExceptionUtilities.getDeepestException(null);
    }

    /* -------------------------------------------------
     *  Tests for safelyIgnoreException(Callable,T)
     * ------------------------------------------------- */

    @Test
    public void testSafelyIgnoreException_CallableSucceeds() throws Exception {
        Callable<String> good = () -> "OK";
        String result = ExceptionUtilities.safelyIgnoreException(good, "DEFAULT");
        assertEquals("OK", result);
    }

    @Test
    public void testSafelyIgnoreException_CallableThrowsCheckedException() {
        Callable<String> bad = () -> {
            throw new java.io.IOException("boom");
        };
        String result = ExceptionUtilities.safelyIgnoreException(bad, "DEFAULT");
        assertEquals("DEFAULT", result);
    }

    @Test
    public void testSafelyIgnoreException_CallableThrowsRuntimeException() {
        Callable<Integer> bad = () -> {
            throw new IllegalStateException("bad state");
        };
        Integer result = ExceptionUtilities.safelyIgnoreException(bad, 42);
        assertEquals(Integer.valueOf(42), result);
    }

    @Test
    public void testSafelyIgnoreException_CallableThrowsError() {
        Callable<Double> bad = () -> {
            throw new AssertionError("assertion failed");
        };
        Double result = ExceptionUtilities.safelyIgnoreException(bad, 3.14);
        assertEquals(Double.valueOf(3.14), result);
    }

    @Test
    public void testSafelyIgnoreException_CallableReturnsNullAndDefaultIsNull() {
        Callable<Object> good = () -> null;
        Object result = ExceptionUtilities.safelyIgnoreException(good, null);
        assertNull(result);
    }

    @Test(expected = NullPointerException.class)
    public void testSafelyIgnoreException_CallableIsNull() {
        ExceptionUtilities.safelyIgnoreException(null, "ignored");
    }

    /* -------------------------------------------------
     *  Tests for safelyIgnoreException(Runnable)
     * ------------------------------------------------- */

    @Test
    public void testSafelyIgnoreException_RunnableRunsNormally() {
        final boolean[] ran = {false};
        Runnable r = () -> ran[0] = true;
        ExceptionUtilities.safelyIgnoreException(r);
        assertTrue("Runnable should have been executed", ran[0]);
    }

    @Test
    public void testSafelyIgnoreException_RunnableThrowsExceptionIsSwallowed() {
        Runnable r = () -> {
            throw new RuntimeException("boom");
        };
        // No exception should propagate out of the utility method
        ExceptionUtilities.safelyIgnoreException(r);
        // If we reach here the exception was correctly ignored
        assertTrue(true);
    }

    @Test(expected = NullPointerException.class)
    public void testSafelyIgnoreException_RunnableIsNull() {
        ExceptionUtilities.safelyIgnoreException((Runnable) null);
    }

    /* -------------------------------------------------
     *  Tests for safelyIgnoreException(Throwable)
     * ------------------------------------------------- */

    @Test
    public void testSafelyIgnoreException_ThrowableIsRegularException() {
        // Should be ignored – no exception should be thrown from the utility method
        ExceptionUtilities.safelyIgnoreException(new Exception("just an exception"));
        assertTrue(true);
    }

    @Test
    public void testSafelyIgnoreException_ThrowableIsOtherError() {
        // AssertionError is an Error but not OutOfMemoryError – should be ignored
        ExceptionUtilities.safelyIgnoreException(new AssertionError("assert"));
        assertTrue(true);
    }

    @Test(expected = OutOfMemoryError.class)
    public void testSafelyIgnoreException_ThrowableIsOutOfMemoryError() {
        ExceptionUtilities.safelyIgnoreException(new OutOfMemoryError("oom"));
    }

    /* -------------------------------------------------
     *  Additional sanity checks (type‑parameter handling)
     * ------------------------------------------------- */

    @Test
    public void testSafelyIgnoreException_GenericReturnType() {
        Callable<String> callable = () -> "generic";
        String result = ExceptionUtilities.safelyIgnoreException(callable, "fallback");
        assertEquals("generic", result);
    }
}
