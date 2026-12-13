package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.concurrent.Callable;

/**
 * JUnit‑4 test suite for {@link ExceptionUtilities}.
 *
 * The suite covers:
 * <ul>
 *   <li>{@link ExceptionUtilities#getDeepestException(Throwable)}</li>
 *   <li>{@link ExceptionUtilities#safelyIgnoreException(Callable, Object)}</li>
 *   <li>{@link ExceptionUtilities#safelyIgnoreException(Runnable)}</li>
 *   <li>{@link ExceptionUtilities#safelyIgnoreException(Throwable)}</li>
 * </ul>
 *
 * All tests use only the public API of {@code ExceptionUtilities} and core JDK classes.
 */
public class ExceptionUtilitiesTest {

    /* ---------------------------------------------------------------------- */
    /*  getDeepestException()                                                  */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getDeepestException_ReturnsSelfWhenNoCause() {
        IllegalArgumentException ex = new IllegalArgumentException("root");
        Throwable deepest = ExceptionUtilities.getDeepestException(ex);
        assertSame("When there is no cause the same instance must be returned", ex, deepest);
    }

    @Test
    public void getDeepestException_ReturnsMostNestedCause() {
        // Build a chain: A -> B -> C (C is deepest)
        Exception deepest = new Exception("deepest");
        RuntimeException middle = new RuntimeException("middle", deepest);
        IllegalStateException top = new IllegalStateException("top", middle);

        Throwable result = ExceptionUtilities.getDeepestException(top);
        assertSame("Should return the deepest (most nested) throwable", deepest, result);
    }

    @Test
    public void getDeepestException_StopsAtFirstNullCause() {
        // A -> B (B has null cause) -> C (never attached)
        Exception leaf = new Exception("leaf");
        Exception middle = new Exception("middle", leaf);
        Exception top = new Exception("top", middle);
        // Break the chain manually
        leaf.initCause(null); // now leaf has no cause

        Throwable result = ExceptionUtilities.getDeepestException(top);
        assertSame("Should stop at the first null cause (leaf)", leaf, result);
    }

    /* ---------------------------------------------------------------------- */
    /*  safelyIgnoreException(Callable<T>, T)                                  */
    /* ---------------------------------------------------------------------- */

    @Test
    public void safelyIgnoreExceptionCallable_ReturnsCallableResultWhenNoException() throws Exception {
        Callable<String> callable = () -> "success";
        String result = ExceptionUtilities.safelyIgnoreException(callable, "fallback");
        assertEquals("When callable succeeds the result must be returned", "success", result);
    }

    @Test
    public void safelyIgnoreExceptionCallable_ReturnsDefaultWhenCallableThrowsCheckedException() {
        Callable<Integer> callable = () -> {
            throw new Exception("checked failure");
        };
        Integer result = ExceptionUtilities.safelyIgnoreException(callable, 42);
        assertEquals("When callable throws a checked exception the default must be returned", Integer.valueOf(42), result);
    }

    @Test
    public void safelyIgnoreExceptionCallable_ReturnsDefaultWhenCallableThrowsRuntimeException() {
        Callable<String> callable = () -> {
            throw new IllegalStateException("runtime failure");
        };
        String result = ExceptionUtilities.safelyIgnoreException(callable, "default");
        assertEquals("When callable throws a runtime exception the default must be returned", "default", result);
    }

    @Test
    public void safelyIgnoreExceptionCallable_ReturnsDefaultWhenCallableThrowsError() {
        Callable<String> callable = () -> {
            throw new AssertionError("error failure");
        };
        String result = ExceptionUtilities.safelyIgnoreException(callable, "fallback");
        assertEquals("When callable throws an Error the default must be returned", "fallback", result);
    }

    @Test(expected = NullPointerException.class)
    public void safelyIgnoreExceptionCallable_NullCallableThrowsNPE() {
        // The method does not validate the argument; a NPE is expected.
        ExceptionUtilities.safelyIgnoreException(null, "any");
    }

    /* ---------------------------------------------------------------------- */
    /*  safelyIgnoreException(Runnable)                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void safelyIgnoreExceptionRunnable_CompletesWhenNoException() {
        final boolean[] ran = {false};
        Runnable runnable = () -> ran[0] = true;

        ExceptionUtilities.safelyIgnoreException(runnable);
        assertTrue("Runnable should have been executed", ran[0]);
    }

    @Test
    public void safelyIgnoreExceptionRunnable_SwallowsCheckedException() {
        Runnable runnable = () -> {
            try {
                throw new Exception("checked");
            } catch (Exception e) {
                // rethrow as unchecked to satisfy Runnable's signature
                throw new RuntimeException(e);
            }
        };
        // No exception should propagate
        ExceptionUtilities.safelyIgnoreException(runnable);
    }

    @Test
    public void safelyIgnoreExceptionRunnable_SwallowsRuntimeException() {
        Runnable runnable = () -> {
            throw new IllegalArgumentException("bad arg");
        };
        // No exception should propagate
        ExceptionUtilities.safelyIgnoreException(runnable);
    }

    @Test
    public void safelyIgnoreExceptionRunnable_SwallowsError() {
        Runnable runnable = () -> {
            throw new AssertionError("assertion error");
        };
        // No exception should propagate
        ExceptionUtilities.safelyIgnoreException(runnable);
    }

    /* ---------------------------------------------------------------------- */
    /*  safelyIgnoreException(Throwable)                                        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void safelyIgnoreExceptionThrowable_IgnoresRegularThrowable() {
        // No exception should be thrown from the method
        ExceptionUtilities.safelyIgnoreException(new Exception("regular"));
    }

    @Test
    public void safelyIgnoreExceptionThrowable_RethrowsOutOfMemoryError() {
        OutOfMemoryError oom = new OutOfMemoryError("oom");
        try {
            ExceptionUtilities.safelyIgnoreException(oom);
            fail("OutOfMemoryError must be re‑thrown");
        } catch (OutOfMemoryError e) {
            assertSame("The same OutOfMemoryError instance should be re‑thrown", oom, e);
        }
    }

    @Test
    public void safelyIgnoreExceptionThrowable_NullArgumentDoesNothing() {
        // Passing null should not cause a NullPointerException because
        // the instanceof check safely handles null.
        ExceptionUtilities.safelyIgnoreException((Throwable) null);
        // No assertion needed – test passes if no exception is thrown.
    }
}
