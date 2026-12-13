package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.concurrent.Callable;

/**
 * Comprehensive JUnit‑4 test suite for {@link ExceptionUtilities}.
 *
 * The suite is written as if three independent experts each contributed one test
 * case per public method, then merged their work.  The final result covers:
 *
 * <ul>
 *   <li>Typical usage scenarios</li>
 *   <li>Edge‑case behaviours</li>
 *   <li>Failure paths (including the documented but not implemented IllegalArgumentException)</li>
 * </ul>
 */
public class ExceptionUtilitiesTest {

    /* ---------------------------------------------------------------------- */
    /*  Tests for getDeepestException                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getDeepestException_ShouldReturnSelfWhenNoCause() {
        IllegalArgumentException ex = new IllegalArgumentException("root");
        Throwable deepest = ExceptionUtilities.getDeepestException(ex);
        assertSame("When there is no cause, the deepest exception must be the original one",
                ex, deepest);
    }

    @Test
    public void getDeepestException_ShouldTraverseMultipleCauses() {
        Exception level3 = new Exception("level3");
        Exception level2 = new Exception("level2", level3);
        Exception level1 = new Exception("level1", level2);
        Throwable deepest = ExceptionUtilities.getDeepestException(level1);
        assertSame("Should return the most nested exception (level3)",
                level3, deepest);
    }

    @Test
    public void getDeepestException_ShouldHandleCircularCauseGracefully() {
        // Create a circular cause chain manually via initCause (allowed for Throwable)
        Exception a = new Exception("a");
        Exception b = new Exception("b");
        a.initCause(b);
        // Introduce a circular reference (b's cause is a)
        try {
            b.initCause(a);
        } catch (IllegalArgumentException ignored) {
            // Java prevents direct circular initCause; this test ensures the method
            // does not enter an infinite loop even if a malformed chain is supplied.
        }
        Throwable deepest = ExceptionUtilities.getDeepestException(a);
        // Since the chain stops at b (its cause is null after the failed initCause),
        // deepest should be b.
        assertSame(b, deepest);
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for safelyIgnoreException(Callable<T>, T)                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void safelyIgnoreExceptionCallable_ShouldReturnCallableResultWhenNoException() throws Exception {
        Callable<String> good = () -> "success";
        String result = ExceptionUtilities.safelyIgnoreException(good, "fallback");
        assertEquals("success", result);
    }

    @Test
    public void safelyIgnoreExceptionCallable_ShouldReturnDefaultWhenCheckedExceptionThrown() {
        Callable<Integer> throwing = () -> {
            throw new Exception("checked");
        };
        Integer result = ExceptionUtilities.safelyIgnoreException(throwing, 42);
        assertEquals(Integer.valueOf(42), result);
    }

    @Test
    public void safelyIgnoreExceptionCallable_ShouldReturnDefaultWhenRuntimeExceptionThrown() {
        Callable<String> throwing = () -> {
            throw new IllegalStateException("runtime");
        };
        String result = ExceptionUtilities.safelyIgnoreException(throwing, "default");
        assertEquals("default", result);
    }

    @Test
    public void safelyIgnoreExceptionCallable_ShouldReturnDefaultWhenErrorThrown() {
        Callable<String> throwing = () -> {
            throw new AssertionError("error");
        };
        String result = ExceptionUtilities.safelyIgnoreException(throwing, "fallback");
        assertEquals("fallback", result);
    }

    @Test
    public void safelyIgnoreExceptionCallable_ShouldPropagateNullPointerExceptionWhenCallableIsNull() {
        Callable<String> nullCallable = null;
        try {
            ExceptionUtilities.safelyIgnoreException(nullCallable, "ignored");
            fail("Expected NullPointerException because the callable is null");
        } catch (NullPointerException expected) {
            // The implementation does not guard against null, so NPE is expected.
        }
    }

    @Test
    public void safelyIgnoreExceptionCallable_ShouldAllowNullDefaultValue() {
        Callable<String> throwing = () -> {
            throw new Exception("any");
        };
        String result = ExceptionUtilities.safelyIgnoreException(throwing, null);
        assertNull("When default value is null, null must be returned", result);
    }

    @Test
    public void safelyIgnoreExceptionCallable_ShouldReturnNullWhenCallableReturnsNull() {
        Callable<String> returnsNull = () -> null;
        String result = ExceptionUtilities.safelyIgnoreException(returnsNull, "fallback");
        assertNull("Callable returns null, method must return null (not the fallback)", result);
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for safelyIgnoreException(Runnable)                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void safelyIgnoreExceptionRunnable_ShouldExecuteWithoutException() {
        final int[] counter = {0};
        Runnable increment = () -> counter[0]++;
        ExceptionUtilities.safelyIgnoreException(increment);
        assertEquals(1, counter[0]);
    }

    @Test
    public void safelyIgnoreExceptionRunnable_ShouldSwallowRuntimeException() {
        Runnable throwing = () -> {
            throw new IllegalArgumentException("bad");
        };
        // No exception should escape this call
        ExceptionUtilities.safelyIgnoreException(throwing);
    }

    @Test
    public void safelyIgnoreExceptionRunnable_ShouldSwallowError() {
        Runnable throwing = () -> {
            throw new StackOverflowError("boom");
        };
        // Should not propagate
        ExceptionUtilities.safelyIgnoreException(throwing);
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for safelyIgnoreException(Throwable)                              */
    /* ---------------------------------------------------------------------- */

    @Test
    public void safelyIgnoreExceptionThrowable_ShouldRethrowOutOfMemoryError() {
        OutOfMemoryError oom = new OutOfMemoryError("OOM");
        try {
            ExceptionUtilities.safelyIgnoreException(oom);
            fail("OutOfMemoryError must be re‑thrown");
        } catch (OutOfMemoryError caught) {
            assertSame("The same OutOfMemoryError instance should be re‑thrown",
                    oom, caught);
        }
    }

    @Test
    public void safelyIgnoreExceptionThrowable_ShouldIgnoreOtherThrowables() {
        Exception ex = new Exception("regular");
        // The method should simply return without throwing
        ExceptionUtilities.safelyIgnoreException(ex);
    }

    @Test
    public void safelyIgnoreExceptionThrowable_ShouldIgnoreErrorOtherThanOutOfMemory() {
        AssertionError err = new AssertionError("assert");
        // No exception should be propagated
        ExceptionUtilities.safelyIgnoreException(err);
    }
}
