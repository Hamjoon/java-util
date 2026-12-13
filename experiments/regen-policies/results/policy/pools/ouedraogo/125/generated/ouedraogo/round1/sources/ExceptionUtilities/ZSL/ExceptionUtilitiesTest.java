package com.cedarsoftware.util;

import org.junit.Test;
import java.util.concurrent.Callable;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ExceptionUtilitiesTest {

    /* -------------------------------------------------
     *  Tests for getDeepestException
     * ------------------------------------------------- */

    @Test
    public void testGetDeepestException_NoCause_ReturnsSelf() {
        Exception e = new IllegalArgumentException("root");
        Throwable deepest = ExceptionUtilities.getDeepestException(e);
        assertSame("When there is no cause, the deepest exception should be the original one",
                e, deepest);
    }

    @Test
    public void testGetDeepestException_WithCause_ReturnsMostNested() {
        Exception root = new IllegalArgumentException("root");
        Exception mid = new RuntimeException("mid", root);
        Exception top = new Exception("top", mid);

        Throwable deepest = ExceptionUtilities.getDeepestException(top);
        assertSame("Should return the most nested cause (root)", root, deepest);
    }

    @Test
    public void testGetDeepestException_DeepChain_MultipleLevels() {
        Throwable level5 = new IllegalStateException("level5");
        Throwable level4 = new Exception("level4", level5);
        Throwable level3 = new RuntimeException("level3", level4);
        Throwable level2 = new Exception("level2", level3);
        Throwable level1 = new Exception("level1", level2);

        Throwable deepest = ExceptionUtilities.getDeepestException(level1);
        assertSame(level5, deepest);
    }

    /* -------------------------------------------------
     *  Tests for safelyIgnoreException(Callable<T>, T)
     * ------------------------------------------------- */

    @Test
    public void testSafelyIgnoreExceptionCallable_ReturnsValueWhenNoException() throws Exception {
        Callable<String> callable = () -> "success";
        String result = ExceptionUtilities.safelyIgnoreException(callable, "default");
        assertEquals("Should return the callable's result when no exception is thrown", "success", result);
    }

    @Test
    public void testSafelyIgnoreExceptionCallable_ReturnsDefaultOnCheckedException() {
        Callable<String> callable = () -> { throw new java.io.IOException("IO failure"); };
        String result = ExceptionUtilities.safelyIgnoreException(callable, "default");
        assertEquals("Should return default value when a checked exception is thrown", "default", result);
    }

    @Test
    public void testSafelyIgnoreExceptionCallable_ReturnsDefaultOnRuntimeException() {
        Callable<Integer> callable = () -> { throw new IllegalArgumentException("bad arg"); };
        Integer result = ExceptionUtilities.safelyIgnoreException(callable, 42);
        assertEquals("Should return default value when a runtime exception is thrown", Integer.valueOf(42), result);
    }

    @Test
    public void testSafelyIgnoreExceptionCallable_ReturnsDefaultOnError() {
        Callable<Double> callable = () -> { throw new AssertionError("assertion failed"); };
        Double result = ExceptionUtilities.safelyIgnoreException(callable, 3.14);
        assertEquals("Should return default value when an Error is thrown", Double.valueOf(3.14), result);
    }

    @Test(expected = NullPointerException.class)
    public void testSafelyIgnoreExceptionCallable_NullCallableThrowsNPE() {
        // The implementation does not guard against null, so a NPE is expected.
        ExceptionUtilities.safelyIgnoreException(null, "default");
    }

    /* -------------------------------------------------
     *  Tests for safelyIgnoreException(Runnable)
     * ------------------------------------------------- */

    @Test
    public void testSafelyIgnoreExceptionRunnable_NoException() {
        final boolean[] ran = {false};
        Runnable runnable = () -> ran[0] = true;
        ExceptionUtilities.safelyIgnoreException(runnable);
        assertTrue("Runnable should have been executed", ran[0]);
    }

    @Test
    public void testSafelyIgnoreExceptionRunnable_IgnoresRuntimeException() {
        Runnable runnable = () -> { throw new IllegalStateException("boom"); };
        // Should not propagate; test passes if no exception escapes.
        ExceptionUtilities.safelyIgnoreException(runnable);
    }

    @Test
    public void testSafelyIgnoreExceptionRunnable_IgnoresError() {
        Runnable runnable = () -> { throw new StackOverflowError("overflow"); };
        ExceptionUtilities.safelyIgnoreException(runnable);
    }

    @Test
    public void testSafelyIgnoreExceptionRunnable_NullRunnableDoesNothing() {
        // Passing null leads to NPE inside the try block; however, the method catches Throwable,
        // so the NPE is swallowed and the method returns normally.
        ExceptionUtilities.safelyIgnoreException((Runnable) null);
        // No assertion needed; test will fail if an exception propagates.
    }

    /* -------------------------------------------------
     *  Tests for safelyIgnoreException(Throwable)
     * ------------------------------------------------- */

    @Test
    public void testSafelyIgnoreException_Throwable_IgnoresGeneralThrowable() {
        Throwable t = new Exception("just a test");
        // Should not throw; method returns normally.
        ExceptionUtilities.safelyIgnoreException(t);
    }

    @Test
    public void testSafelyIgnoreException_Throwable_RethrowsOutOfMemoryError() {
        OutOfMemoryError oome = new OutOfMemoryError("OOM");
        try {
            ExceptionUtilities.safelyIgnoreException(oome);
            fail("OutOfMemoryError should be rethrown");
        } catch (OutOfMemoryError e) {
            assertSame("Rethrown error should be the same instance", oome, e);
        }
    }

    @Test
    public void testSafelyIgnoreException_Throwable_NullIsIgnored() {
        // Null should be safely ignored (instanceof check returns false)
        ExceptionUtilities.safelyIgnoreException((Throwable) null);
        // No exception expected.
    }
}
