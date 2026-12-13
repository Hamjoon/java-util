package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Comprehensive JUnit‑4 test suite for {@link ExceptionUtilities}.
 */
public class ExceptionUtilitiesTest {

    /* -----------------------------------------------------------
     *  Tests for getDeepestException
     * ----------------------------------------------------------- */

    @Test
    public void getDeepestException_ReturnsDeepestWhenMultipleCauses() {
        IllegalArgumentException deepest = new IllegalArgumentException("deepest");
        RuntimeException middle = new RuntimeException("middle", deepest);
        Exception top = new Exception("top", middle);

        Throwable result = ExceptionUtilities.getDeepestException(top);
        assertSame("Should return the most nested exception", deepest, result);
    }

    @Test
    public void getDeepestException_ReturnsSameWhenNoCause() {
        NullPointerException single = new NullPointerException("single");
        Throwable result = ExceptionUtilities.getDeepestException(single);
        assertSame("When there is no cause the same exception should be returned", single, result);
    }

    @Test(expected = NullPointerException.class)
    public void getDeepestException_NullArgumentThrowsNPE() {
        ExceptionUtilities.getDeepestException(null);
    }

    /* -----------------------------------------------------------
     *  Tests for safelyIgnoreException(Callable<T>, T)
     * ----------------------------------------------------------- */

    @Test
    public void safelyIgnoreExceptionCallable_ReturnsCallableResultWhenNoException() throws Exception {
        Callable<String> callable = () -> "expected";
        String result = ExceptionUtilities.safelyIgnoreException(callable, "default");
        assertEquals("When callable succeeds the result should be the callable's value", "expected", result);
    }

    @Test
    public void safelyIgnoreExceptionCallable_ReturnsDefaultOnCheckedException() {
        Callable<String> callable = () -> {
            throw new Exception("checked");
        };
        String result = ExceptionUtilities.safelyIgnoreException(callable, "fallback");
        assertEquals("When callable throws a checked exception the default should be returned", "fallback", result);
    }

    @Test
    public void safelyIgnoreExceptionCallable_ReturnsDefaultOnRuntimeException() {
        Callable<Integer> callable = () -> {
            throw new IllegalStateException("runtime");
        };
        Integer result = ExceptionUtilities.safelyIgnoreException(callable, 42);
        assertEquals("When callable throws a runtime exception the default should be returned", Integer.valueOf(42), result);
    }

    @Test
    public void safelyIgnoreExceptionCallable_ReturnsDefaultOnError() {
        Callable<String> callable = () -> {
            throw new AssertionError("error");
        };
        String result = ExceptionUtilities.safelyIgnoreException(callable, "errorFallback");
        assertEquals("When callable throws an Error the default should be returned", "errorFallback", result);
    }

    @Test
    public void safelyIgnoreExceptionCallable_ReturnsNullDefaultWhenCallableFails() {
        Callable<Object> callable = () -> {
            throw new Exception("boom");
        };
        Object result = ExceptionUtilities.safelyIgnoreException(callable, null);
        assertNull("When default value is null it should be returned after failure", result);
    }

    @Test(expected = NullPointerException.class)
    public void safelyIgnoreExceptionCallable_NullCallableThrowsNPE() {
        ExceptionUtilities.safelyIgnoreException(null, "ignored");
    }

    /* -----------------------------------------------------------
     *  Tests for safelyIgnoreException(Runnable)
     * ----------------------------------------------------------- */

    @Test
    public void safelyIgnoreExceptionRunnable_ExecutesRunnableWhenNoException() {
        AtomicBoolean ran = new AtomicBoolean(false);
        Runnable runnable = ran::setTrue;
        // Using a lambda that sets the flag to true
        ExceptionUtilities.safelyIgnoreException(() -> ran.set(true));
        assertTrue("Runnable should have been executed", ran.get());
    }

    @Test
    public void safelyIgnoreExceptionRunnable_IgnoresThrownException() {
        Runnable throwingRunnable = () -> {
            throw new RuntimeException("should be ignored");
        };
        // No exception should propagate to the test method
        ExceptionUtilities.safelyIgnoreException(throwingRunnable);
    }

    /* -----------------------------------------------------------
     *  Tests for safelyIgnoreException(Throwable)
     * ----------------------------------------------------------- */

    @Test
    public void safelyIgnoreExceptionThrowable_IgnoresRegularThrowable() {
        // No exception should be thrown from the utility method
        ExceptionUtilities.safelyIgnoreException(new Exception("regular"));
    }

    @Test
    public void safelyIgnoreExceptionThrowable_ReThrowsOutOfMemoryError() {
        OutOfMemoryError oome = new OutOfMemoryError("OOM");
        try {
            ExceptionUtilities.safelyIgnoreException(oome);
            fail("OutOfMemoryError should be re‑thrown");
        } catch (OutOfMemoryError e) {
            assertSame("The same OutOfMemoryError instance should be propagated", oome, e);
        }
    }

    @Test
    public void safelyIgnoreExceptionThrowable_NullArgumentIsIgnored() {
        // Null should be safely ignored (no NPE)
        ExceptionUtilities.safelyIgnoreException((Throwable) null);
    }
}
