package com.cedarsoftware.util;

import org.junit.Test;

import java.util.concurrent.Callable;

import static org.junit.Assert.*;

public class ExceptionUtilitiesTest {

    /* ----------------------------------------------------------------------
     *  Public methods of ExceptionUtilities (extracted signatures)
     * ---------------------------------------------------------------------- */
    // public static Throwable getDeepestException(Throwable e)
    // public static <T> T safelyIgnoreException(Callable<T> callable, T defaultValue)
    // public static void safelyIgnoreException(Runnable runnable)
    // public static void safelyIgnoreException(Throwable t)

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetDeepestException_SingleException() {
        Throwable leaf = new IllegalArgumentException("leaf");
        Throwable result = ExceptionUtilities.getDeepestException(leaf);
        assertSame("When there is no cause, the same throwable should be returned", leaf, result);
    }

    @Test
    public void testGetDeepestException_NestedCauses() {
        Throwable root = new RuntimeException("root");
        Throwable middle = new IllegalStateException("middle", root);
        Throwable top = new Exception("top", middle);

        Throwable deepest = ExceptionUtilities.getDeepestException(top);
        assertSame("Should return the most nested cause", root, deepest);
    }

    @Test(expected = NullPointerException.class)
    public void testGetDeepestException_NullArgument() {
        ExceptionUtilities.getDeepestException(null);
    }

    @Test
    public void testSafelyIgnoreException_CallableReturnsValue() throws Exception {
        Callable<String> goodCallable = () -> "success";
        String result = ExceptionUtilities.safelyIgnoreException(goodCallable, "default");
        assertEquals("When callable succeeds, its result should be returned", "success", result);
    }

    @Test
    public void testSafelyIgnoreException_CallableThrowsCheckedException() {
        Callable<String> badCallable = () -> {
            throw new java.io.IOException("IO failure");
        };
        String result = ExceptionUtilities.safelyIgnoreException(badCallable, "fallback");
        assertEquals("When callable throws, default value should be returned", "fallback", result);
    }

    @Test
    public void testSafelyIgnoreException_CallableThrowsRuntimeException() {
        Callable<Integer> badCallable = () -> {
            throw new IllegalArgumentException("bad arg");
        };
        Integer result = ExceptionUtilities.safelyIgnoreException(badCallable, 42);
        assertEquals("RuntimeException should also be ignored and default returned", Integer.valueOf(42), result);
    }

    @Test
    public void testSafelyIgnoreException_CallableThrowsError() {
        Callable<String> badCallable = () -> {
            throw new AssertionError("assertion error");
        };
        String result = ExceptionUtilities.safelyIgnoreException(badCallable, "defaultError");
        assertEquals("Error should be ignored and default returned", "defaultError", result);
    }

    @Test(expected = NullPointerException.class)
    public void testSafelyIgnoreException_CallableIsNull() {
        ExceptionUtilities.safelyIgnoreException(null, "ignored");
    }

    @Test
    public void testSafelyIgnoreException_RunnableExecutesNormally() {
        final boolean[] executed = {false};
        Runnable r = () -> executed[0] = true;
        ExceptionUtilities.safelyIgnoreException(r);
        assertTrue("Runnable should have been executed", executed[0]);
    }

    @Test
    public void testSafelyIgnoreException_RunnableThrowsRuntimeException() {
        Runnable r = () -> {
            throw new IllegalStateException("boom");
        };
        // No exception should propagate
        ExceptionUtilities.safelyIgnoreException(r);
    }

    @Test
    public void testSafelyIgnoreException_RunnableThrowsError() {
        Runnable r = () -> {
            throw new StackOverflowError("overflow");
        };
        // Should be silently ignored
        ExceptionUtilities.safelyIgnoreException(r);
    }

    @Test
    public void testSafelyIgnoreException_ThrowableOutOfMemoryErrorIsRethrown() {
        OutOfMemoryError oome = new OutOfMemoryError("oom");
        try {
            ExceptionUtilities.safelyIgnoreException(oome);
            fail("OutOfMemoryError should be rethrown");
        } catch (OutOfMemoryError e) {
            assertSame("Rethrown OutOfMemoryError should be the same instance", oome, e);
        }
    }

    @Test
    public void testSafelyIgnoreException_ThrowableOtherIsIgnored() {
        Exception ex = new Exception("generic");
        // Should not throw
        ExceptionUtilities.safelyIgnoreException(ex);
    }

    @Test
    public void testSafelyIgnoreException_ThrowableNullIsIgnored() {
        // Passing null should be a no‑op and must not throw NPE
        ExceptionUtilities.safelyIgnoreException((Throwable) null);
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case / additional scenario tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetDeepestException_DeepChainOfLengthTen() {
        Throwable leaf = new IllegalArgumentException("leaf");
        Throwable chain = leaf;
        for (int i = 0; i < 10; i++) {
            chain = new Exception("level-" + i, chain);
        }
        Throwable deepest = ExceptionUtilities.getDeepestException(chain);
        assertSame("Deepest exception should be the original leaf", leaf, deepest);
    }

    @Test
    public void testSafelyIgnoreException_CallableReturnsNull() {
        Callable<Object> returnsNull = () -> null;
        Object result = ExceptionUtilities.safelyIgnoreException(returnsNull, "default");
        assertNull("Callable may legitimately return null; that null should be propagated", result);
    }

    @Test
    public void testSafelyIgnoreException_DefaultValueIsNull() {
        Callable<String> badCallable = () -> {
            throw new RuntimeException("fail");
        };
        String result = ExceptionUtilities.safelyIgnoreException(badCallable, null);
        assertNull("When defaultValue is null, null should be returned after exception", result);
    }

    @Test
    public void testSafelyIgnoreException_RunnableDoesNothing() {
        // Runnable that does nothing should simply complete
        ExceptionUtilities.safelyIgnoreException(() -> {
            // no operation
        });
    }

    @Test
    public void testSafelyIgnoreException_ThrowableIsErrorButNotOutOfMemory() {
        Error error = new AssertionError("assert");
        // Should be ignored, not rethrown
        ExceptionUtilities.safelyIgnoreException(error);
    }
}
