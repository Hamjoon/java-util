package com.cedarsoftware.util;

import org.junit.Test;
import java.util.concurrent.Callable;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ExceptionUtilitiesTest {

    /* --------------------------------------------------------------
     *  1. getDeepestException(Throwable)
     * --------------------------------------------------------------
     */

    @Test
    public void testGetDeepestException_SingleLevel() {
        Exception leaf = new Exception("leaf");
        Throwable deepest = ExceptionUtilities.getDeepestException(leaf);
        assertSame("When there is no cause, the method should return the original exception",
                leaf, deepest);
    }

    @Test
    public void testGetDeepestException_MultiLevel() {
        IllegalArgumentException level3 = new IllegalArgumentException("level3");
        RuntimeException level2 = new RuntimeException(level3);
        Exception level1 = new Exception(level2);
        Throwable deepest = ExceptionUtilities.getDeepestException(level1);
        assertSame("Should return the most nested cause", level3, deepest);
    }

    @Test(expected = NullPointerException.class)
    public void testGetDeepestException_NullArgument() {
        // The implementation does not guard against null, so a NPE is expected.
        ExceptionUtilities.getDeepestException(null);
    }

    /* --------------------------------------------------------------
     *  2. safelyIgnoreException(Callable<T>, T)
     * --------------------------------------------------------------
     */

    @Test
    public void testSafelyIgnoreException_CallableSucceeds() throws Exception {
        Callable<String> good = () -> "result";
        String value = ExceptionUtilities.safelyIgnoreException(good, "default");
        assertEquals("When callable succeeds, its result should be returned", "result", value);
    }

    @Test
    public void testSafelyIgnoreException_CallableThrowsCheckedException() {
        Callable<String> bad = () -> {
            throw new java.io.IOException("IO failure");
        };
        String value = ExceptionUtilities.safelyIgnoreException(bad, "fallback");
        assertEquals("When callable throws, default value should be returned", "fallback", value);
    }

    @Test
    public void testSafelyIgnoreException_CallableThrowsRuntimeException() {
        Callable<Integer> bad = () -> {
            throw new IllegalStateException("bad state");
        };
        Integer value = ExceptionUtilities.safelyIgnoreException(bad, 42);
        assertEquals("RuntimeException should also be caught and default used", Integer.valueOf(42), value);
    }

    @Test
    public void testSafelyIgnoreException_CallableThrowsError() {
        Callable<String> bad = () -> {
            throw new AssertionError("assertion error");
        };
        String value = ExceptionUtilities.safelyIgnoreException(bad, "defaultError");
        assertEquals("Error (including AssertionError) should be caught and default used", "defaultError", value);
    }

    @Test
    public void testSafelyIgnoreException_CallableThrowsOutOfMemoryError() {
        Callable<String> bad = () -> {
            throw new OutOfMemoryError("oom");
        };
        // Even OutOfMemoryError is a Throwable, so it is swallowed and default returned.
        String value = ExceptionUtilities.safelyIgnoreException(bad, "defaultOOM");
        assertEquals("OutOfMemoryError should be swallowed and default returned", "defaultOOM", value);
    }

    @Test
    public void testSafelyIgnoreException_CallableReturnsNull() {
        Callable<String> returnsNull = () -> null;
        String value = ExceptionUtilities.safelyIgnoreException(returnsNull, "fallback");
        assertNull("When callable returns null, null should be propagated", value);
    }

    @Test(expected = NullPointerException.class)
    public void testSafelyIgnoreException_CallableIsNull() {
        // The method does not validate the argument, so a NPE is thrown when trying to call().
        ExceptionUtilities.safelyIgnoreException(null, "any");
    }

    @Test
    public void testSafelyIgnoreException_DefaultValueIsNull() {
        Callable<String> bad = () -> {
            throw new RuntimeException("boom");
        };
        String value = ExceptionUtilities.safelyIgnoreException(bad, null);
        assertNull("When defaultValue is null, null should be returned after exception", value);
    }

    /* --------------------------------------------------------------
     *  3. safelyIgnoreException(Runnable)
     * --------------------------------------------------------------
     */

    @Test
    public void testSafelyIgnoreException_RunnableSucceeds() {
        final boolean[] executed = {false};
        Runnable good = () -> executed[0] = true;
        ExceptionUtilities.safelyIgnoreException(good);
        assertTrue("Runnable should have been executed", executed[0]);
    }

    @Test
    public void testSafelyIgnoreException_RunnableThrowsException() {
        Runnable bad = () -> {
            throw new IllegalArgumentException("bad");
        };
        // No exception should propagate
        ExceptionUtilities.safelyIgnoreException(bad);
    }

    @Test
    public void testSafelyIgnoreException_RunnableThrowsError() {
        Runnable bad = () -> {
            throw new StackOverflowError("overflow");
        };
        // The error is swallowed, no exception propagates
        ExceptionUtilities.safelyIgnoreException(bad);
    }

    @Test(expected = NullPointerException.class)
    public void testSafelyIgnoreException_RunnableIsNull() {
        // Null runnable leads to NPE when trying to invoke run()
        ExceptionUtilities.safelyIgnoreException(null);
    }

    /* --------------------------------------------------------------
     *  4. safelyIgnoreException(Throwable)
     * --------------------------------------------------------------
     */

    @Test
    public void testSafelyIgnoreException_ThrowableIsNull() {
        // Method does not guard against null; it will simply do nothing (no NPE)
        // because the instanceof check handles null safely.
        ExceptionUtilities.safelyIgnoreException(null);
        // No assertion needed – test passes if no exception is thrown.
    }

    @Test
    public void testSafelyIgnoreException_GenericExceptionIsIgnored() {
        Exception e = new Exception("generic");
        // Should be ignored silently
        ExceptionUtilities.safelyIgnoreException(e);
    }

    @Test
    public void testSafelyIgnoreException_OutOfMemoryErrorIsRethrown() {
        OutOfMemoryError oom = new OutOfMemoryError("oom");
        try {
            ExceptionUtilities.safelyIgnoreException(oom);
            fail("OutOfMemoryError should be rethrown");
        } catch (OutOfMemoryError caught) {
            assertSame("Caught error must be the same instance", oom, caught);
        }
    }

    @Test
    public void testSafelyIgnoreException_OtherErrorIsIgnored() {
        AssertionError err = new AssertionError("assert");
        // Not OutOfMemoryError, so it should be ignored.
        ExceptionUtilities.safelyIgnoreException(err);
        // No exception means success.
    }
}
