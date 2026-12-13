package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.concurrent.Callable;

/**
 * Comprehensive JUnit‑4 test suite for {@link ExceptionUtilities}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal behaviour of each public method.</li>
 *   <li>Edge‑case scenarios such as {@code null} arguments, deep exception chains,
 *       and the handling of {@link Error}s.</li>
 *   <li>Verification that {@code safelyIgnoreException} really suppresses
 *       all {@link Throwable}s except {@link OutOfMemoryError}.</li>
 * </ul>
 */
public class ExceptionUtilitiesTest {

    /* ---------------------------------------------------------------------- */
    /* 1. Tests for getDeepestException                                        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getDeepestException_ReturnsSelfWhenNoCause() {
        IllegalArgumentException leaf = new IllegalArgumentException("leaf");
        Throwable result = ExceptionUtilities.getDeepestException(leaf);
        assertSame("When there is no cause the same throwable should be returned",
                leaf, result);
    }

    @Test
    public void getDeepestException_FindsDeepestCause() {
        Exception root = new Exception("root");
        RuntimeException middle = new RuntimeException("middle", root);
        IllegalStateException leaf = new IllegalStateException("leaf", middle);

        Throwable deepest = ExceptionUtilities.getDeepestException(leaf);
        assertSame("Should return the most nested cause", root, deepest);
    }

    @Test(expected = NullPointerException.class)
    public void getDeepestException_NullArgumentThrowsNPE() {
        ExceptionUtilities.getDeepestException(null);
    }

    /* ---------------------------------------------------------------------- */
    /* 2. Tests for safelyIgnoreException(Callable<T>, T)                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void safelyIgnoreException_CallableReturnsValue() throws Exception {
        Callable<String> good = () -> "success";
        String result = ExceptionUtilities.safelyIgnoreException(good, "fallback");
        assertEquals("When callable succeeds the result should be returned", "success", result);
    }

    @Test
    public void safelyIgnoreException_CallableThrowsCheckedException() {
        Callable<Integer> bad = () -> {
            throw new java.io.IOException("checked");
        };
        Integer result = ExceptionUtilities.safelyIgnoreException(bad, 42);
        assertEquals("When callable throws, default value must be returned", Integer.valueOf(42), result);
    }

    @Test
    public void safelyIgnoreException_CallableThrowsRuntimeException() {
        Callable<String> bad = () -> {
            throw new IllegalStateException("runtime");
        };
        String result = ExceptionUtilities.safelyIgnoreException(bad, "default");
        assertEquals("RuntimeException should be suppressed and default returned", "default", result);
    }

    @Test
    public void safelyIgnoreException_CallableThrowsError() {
        Callable<String> bad = () -> {
            throw new AssertionError("error");
        };
        String result = ExceptionUtilities.safelyIgnoreException(bad, "fallback");
        assertEquals("Error should also be suppressed and default returned", "fallback", result);
    }

    @Test
    public void safelyIgnoreException_CallableIsNullReturnsDefault() {
        // The implementation does not guard against null, so a NullPointerException is caught
        // and the default value is returned.
        Callable<Object> nullCallable = null;
        Object defaultValue = new Object();
        Object result = ExceptionUtilities.safelyIgnoreException(nullCallable, defaultValue);
        assertSame("Null callable should result in default value being returned", defaultValue, result);
    }

    @Test
    public void safelyIgnoreException_DefaultValueCanBeNull() {
        Callable<String> bad = () -> {
            throw new Exception("oops");
        };
        String result = ExceptionUtilities.safelyIgnoreException(bad, null);
        assertNull("When defaultValue is null, null should be returned after exception", result);
    }

    /* ---------------------------------------------------------------------- */
    /* 3. Tests for safelyIgnoreException(Runnable)                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void safelyIgnoreException_RunnableRunsWithoutException() {
        final boolean[] executed = {false};
        Runnable r = () -> executed[0] = true;
        ExceptionUtilities.safelyIgnoreException(r);
        assertTrue("Runnable should have been executed", executed[0]);
    }

    @Test
    public void safelyIgnoreException_RunnableThrowsExceptionIsSuppressed() {
        Runnable bad = () -> {
            throw new IllegalArgumentException("bad");
        };
        // No exception should propagate
        ExceptionUtilities.safelyIgnoreException(bad);
    }

    @Test
    public void safelyIgnoreException_RunnableThrowsErrorIsSuppressed() {
        Runnable bad = () -> {
            throw new StackOverflowError("error");
        };
        ExceptionUtilities.safelyIgnoreException(bad);
    }

    @Test
    public void safelyIgnoreException_RunnableIsNullIsSuppressed() {
        // Null runnable leads to NPE which is caught and ignored
        ExceptionUtilities.safelyIgnoreException((Runnable) null);
    }

    /* ---------------------------------------------------------------------- */
    /* 4. Tests for safelyIgnoreException(Throwable)                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void safelyIgnoreException_ThrowableIsOutOfMemoryError_Rethrown() {
        OutOfMemoryError oome = new OutOfMemoryError("oom");
        try {
            ExceptionUtilities.safelyIgnoreException(oome);
            fail("OutOfMemoryError must be re‑thrown");
        } catch (OutOfMemoryError e) {
            assertSame("The same OutOfMemoryError instance should be re‑thrown", oome, e);
        }
    }

    @Test
    public void safelyIgnoreException_ThrowableIsOtherError_IsIgnored() {
        Error err = new AssertionError("assert");
        // Should be ignored silently
        ExceptionUtilities.safelyIgnoreException(err);
    }

    @Test
    public void safelyIgnoreException_ThrowableIsException_IsIgnored() {
        Exception ex = new Exception("generic");
        ExceptionUtilities.safelyIgnoreException(ex);
    }

    @Test
    public void safelyIgnoreException_ThrowableIsThreadDeath_IsIgnored() {
        // Although ThreadDeath is a subclass of Error, the method only checks for OutOfMemoryError,
        // so ThreadDeath will be ignored.
        ThreadDeath td = new ThreadDeath();
        ExceptionUtilities.safelyIgnoreException(td);
    }
}
