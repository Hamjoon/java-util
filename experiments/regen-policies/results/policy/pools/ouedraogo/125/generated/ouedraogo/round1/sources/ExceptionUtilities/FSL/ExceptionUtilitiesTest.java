package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.Callable;

public class ExceptionUtilitiesTest {

    /* ----------------------------------------------------------------------
     * Tests for getDeepestException
     * ---------------------------------------------------------------------- */

    @Test
    public void getDeepestException_ReturnsSelfWhenNoCause() {
        IllegalArgumentException e = new IllegalArgumentException("root");
        Throwable deepest = ExceptionUtilities.getDeepestException(e);
        assertSame("When there is no cause the same throwable should be returned", e, deepest);
    }

    @Test
    public void getDeepestException_FindsDeepestInChain() {
        IllegalArgumentException deep = new IllegalArgumentException("deep");
        Exception middle = new Exception("middle", deep);
        RuntimeException top = new RuntimeException("top", middle);

        Throwable deepest = ExceptionUtilities.getDeepestException(top);
        assertSame("The deepest throwable in the chain should be returned", deep, deepest);
    }

    @Test
    public void getDeepestException_HandlesSingleLevelCause() {
        NullPointerException cause = new NullPointerException("cause");
        Exception wrapper = new Exception("wrapper", cause);

        Throwable deepest = ExceptionUtilities.getDeepestException(wrapper);
        assertSame("Should return the immediate cause when it is the deepest", cause, deepest);
    }

    /* ----------------------------------------------------------------------
     * Tests for safelyIgnoreException(Callable<T>, T)
     * ---------------------------------------------------------------------- */

    @Test
    public void safelyIgnoreExceptionCallable_ReturnsValueWhenNoException() throws Exception {
        Callable<String> ok = () -> "success";
        String result = ExceptionUtilities.safelyIgnoreException(ok, "fallback");
        assertEquals("When callable succeeds the result should be the callable's value", "success", result);
    }

    @Test
    public void safelyIgnoreExceptionCallable_ReturnsDefaultOnCheckedException() {
        Callable<String> throwsChecked = () -> {
            throw new java.io.IOException("checked");
        };
        String result = ExceptionUtilities.safelyIgnoreException(throwsChecked, "fallback");
        assertEquals("When callable throws a checked exception the default should be returned", "fallback", result);
    }

    @Test
    public void safelyIgnoreExceptionCallable_ReturnsDefaultOnRuntimeException() {
        Callable<Integer> throwsRuntime = () -> {
            throw new IllegalStateException("runtime");
        };
        Integer result = ExceptionUtilities.safelyIgnoreException(throwsRuntime, 42);
        assertEquals("When callable throws a runtime exception the default should be returned", Integer.valueOf(42), result);
    }

    @Test
    public void safelyIgnoreExceptionCallable_ReturnsDefaultOnError() {
        Callable<String> throwsError = () -> {
            throw new AssertionError("error");
        };
        String result = ExceptionUtilities.safelyIgnoreException(throwsError, "default");
        assertEquals("When callable throws an Error the default should be returned", "default", result);
    }

    @Test
    public void safelyIgnoreExceptionCallable_ReturnsDefaultOnOutOfMemoryError() {
        Callable<String> throwsOOM = () -> {
            throw new OutOfMemoryError("oom");
        };
        String result = ExceptionUtilities.safelyIgnoreException(throwsOOM, "fallback");
        assertEquals("OutOfMemoryError is also a Throwable, so default should be returned", "fallback", result);
    }

    @Test(expected = NullPointerException.class)
    public void safelyIgnoreExceptionCallable_NullCallableThrowsNPE() {
        // The implementation does not guard against null, so a NPE is expected when trying to call it.
        ExceptionUtilities.safelyIgnoreException(null, "unused");
    }

    /* ----------------------------------------------------------------------
     * Tests for safelyIgnoreException(Runnable)
     * ---------------------------------------------------------------------- */

    @Test
    public void safelyIgnoreExceptionRunnable_CompletesNormally() {
        final boolean[] executed = {false};
        Runnable r = () -> executed[0] = true;
        ExceptionUtilities.safelyIgnoreException(r);
        assertTrue("Runnable should have been executed", executed[0]);
    }

    @Test
    public void safelyIgnoreExceptionRunnable_IgnoresRuntimeException() {
        Runnable throwsRuntime = () -> {
            throw new IllegalArgumentException("runtime");
        };
        // Should not propagate
        ExceptionUtilities.safelyIgnoreException(throwsRuntime);
    }

    @Test
    public void safelyIgnoreExceptionRunnable_IgnoresError() {
        Runnable throwsError = () -> {
            throw new StackOverflowError("error");
        };
        // Should not propagate
        ExceptionUtilities.safelyIgnoreException(throwsError);
    }

    @Test
    public void safelyIgnoreExceptionRunnable_NullRunnableDoesNothing() {
        // Passing null will cause a NullPointerException when trying to invoke run(),
        // but the method catches Throwable, so it will be swallowed.
        ExceptionUtilities.safelyIgnoreException((Runnable) null);
        // No exception should escape
    }

    /* ----------------------------------------------------------------------
     * Tests for safelyIgnoreException(Throwable)
     * ---------------------------------------------------------------------- */

    @Test
    public void safelyIgnoreExceptionThrowable_IgnoresRegularThrowable() {
        // No exception should be thrown for a normal Throwable
        ExceptionUtilities.safelyIgnoreException(new Exception("regular"));
    }

    @Test
    public void safelyIgnoreExceptionThrowable_RethrowsOutOfMemoryError() {
        OutOfMemoryError oom = new OutOfMemoryError("boom");
        try {
            ExceptionUtilities.safelyIgnoreException(oom);
            fail("OutOfMemoryError should be rethrown");
        } catch (OutOfMemoryError e) {
            assertSame("The same OutOfMemoryError instance should be rethrown", oom, e);
        }
    }

    @Test
    public void safelyIgnoreExceptionThrowable_NullArgumentIsIgnored() {
        // Passing null should be a no‑op and must not throw NPE
        ExceptionUtilities.safelyIgnoreException((Throwable) null);
    }
}
