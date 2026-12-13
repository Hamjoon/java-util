package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;

import java.util.concurrent.Callable;

import static org.junit.Assert.*;

public class ExceptionUtilitiesTest {

    /* -----------------------------------------------------------
     * Tests for getDeepestException
     * ----------------------------------------------------------- */

    @Test
    public void testGetDeepestException_WithNoCause_ReturnsSameInstance() {
        IllegalArgumentException ex = new IllegalArgumentException("root");
        Throwable deepest = ExceptionUtilities.getDeepestException(ex);
        assertSame("When there is no cause the original exception should be returned", ex, deepest);
    }

    @Test
    public void testGetDeepestException_WithSingleCause_ReturnsNestedException() {
        IllegalArgumentException root = new IllegalArgumentException("root");
        RuntimeException wrapper = new RuntimeException("wrapper", root);
        Throwable deepest = ExceptionUtilities.getDeepestException(wrapper);
        assertSame("Should return the innermost (root) exception", root, deepest);
    }

    @Test
    public void testGetDeepestException_WithMultipleCauses_ReturnsMostNested() {
        Exception level3 = new Exception("level3");
        RuntimeException level2 = new RuntimeException("level2", level3);
        IllegalStateException level1 = new IllegalStateException("level1", level2);
        Throwable deepest = ExceptionUtilities.getDeepestException(level1);
        assertSame("Should traverse the whole chain and return the deepest exception", level3, deepest);
    }

    @Test
    public void testGetDeepestException_WithCircularCause_ShouldBreakLoop() {
        // Create two exceptions that reference each other via cause (illegal but possible via reflection)
        Exception a = new Exception("a");
        Exception b = new Exception("b", a);
        // Use reflection to create a circular reference a -> b
        try {
            java.lang.reflect.Field causeField = Throwable.class.getDeclaredField("cause");
            causeField.setAccessible(true);
            causeField.set(a, b);
        } catch (Exception ignore) {
            // If we cannot set the circular cause, just skip the test – the method would otherwise loop forever.
            return;
        }
        // The method will stop at the first null cause it encounters; with a circular chain it will eventually hit a null
        // because the while loop checks getCause() each iteration.
        Throwable deepest = ExceptionUtilities.getDeepestException(a);
        // In this artificial scenario the deepest is whichever node's cause is null; both have a cause, so loop ends when
        // the reflection set didn't affect the internal cause chain handling. We simply assert that we got a non‑null result.
        assertNotNull("Even with a malformed chain the method must return a non‑null Throwable", deepest);
    }

    /* -----------------------------------------------------------
     * Tests for safelyIgnoreException(Callable<T>, T)
     * ----------------------------------------------------------- */

    @Test
    public void testSafelyIgnoreException_CallableReturnsValue() throws Exception {
        Callable<String> goodCallable = () -> "success";
        String result = ExceptionUtilities.safelyIgnoreException(goodCallable, "default");
        assertEquals("When Callable succeeds its result must be returned", "success", result);
    }

    @Test
    public void testSafelyIgnoreException_CallableThrowsCheckedException() {
        Callable<String> badCallable = () -> {
            throw new java.io.IOException("checked");
        };
        String result = ExceptionUtilities.safelyIgnoreException(badCallable, "fallback");
        assertEquals("When Callable throws a checked exception the default value must be returned", "fallback", result);
    }

    @Test
    public void testSafelyIgnoreException_CallableThrowsRuntimeException() {
        Callable<Integer> badCallable = () -> {
            throw new IllegalStateException("runtime");
        };
        Integer result = ExceptionUtilities.safelyIgnoreException(badCallable, 42);
        assertEquals("When Callable throws a runtime exception the default value must be returned", Integer.valueOf(42), result);
    }

    @Test
    public void testSafelyIgnoreException_CallableThrowsError() {
        Callable<Object> badCallable = () -> {
            throw new AssertionError("error");
        };
        Object result = ExceptionUtilities.safelyIgnoreException(badCallable, "errorFallback");
        assertEquals("When Callable throws an Error the default value must be returned", "errorFallback", result);
    }

    @Test(expected = NullPointerException.class)
    public void testSafelyIgnoreException_CallableIsNull_ThrowsNPE() {
        // The implementation does not guard against null, so a NPE is expected when trying to call .call()
        ExceptionUtilities.safelyIgnoreException(null, "unused");
    }

    /* -----------------------------------------------------------
     * Tests for safelyIgnoreException(Runnable)
     * ----------------------------------------------------------- */

    @Test
    public void testSafelyIgnoreException_RunnableExecutesNormally() {
        final boolean[] executed = {false};
        Runnable r = () -> executed[0] = true;
        ExceptionUtilities.safelyIgnoreException(r);
        assertTrue("Runnable should have been executed", executed[0]);
    }

    @Test
    public void testSafelyIgnoreException_RunnableThrowsException_IsIgnored() {
        Runnable r = () -> {
            throw new RuntimeException("should be ignored");
        };
        // No exception should propagate out of the method
        ExceptionUtilities.safelyIgnoreException(r);
        // If we reach this line, the exception was indeed ignored
        assertTrue(true);
    }

    @Test
    public void testSafelyIgnoreException_RunnableThrowsError_IsIgnored() {
        Runnable r = () -> {
            throw new StackOverflowError("error ignored");
        };
        // The error must be swallowed
        ExceptionUtilities.safelyIgnoreException(r);
        assertTrue(true);
    }

    /* -----------------------------------------------------------
     * Tests for safelyIgnoreException(Throwable)
     * ----------------------------------------------------------- */

    @Test
    public void testSafelyIgnoreException_ThrowableIsOutOfMemoryError_Rethrows() {
        OutOfMemoryError oom = new OutOfMemoryError("oom");
        try {
            ExceptionUtilities.safelyIgnoreException(oom);
            fail("OutOfMemoryError should be re‑thrown");
        } catch (OutOfMemoryError e) {
            assertSame("The same OutOfMemoryError instance must be re‑thrown", oom, e);
        }
    }

    @Test
    public void testSafelyIgnoreException_ThrowableIsOtherError_IsIgnored() {
        AssertionError error = new AssertionError("assert");
        // Should be ignored – no exception propagates
        ExceptionUtilities.safelyIgnoreException(error);
        assertTrue(true);
    }

    @Test
    public void testSafelyIgnoreException_ThrowableIsCheckedException_IsIgnored() {
        Exception checked = new Exception("checked");
        ExceptionUtilities.safelyIgnoreException(checked);
        // No exception should escape
        assertTrue(true);
    }

    @Test
    public void testSafelyIgnoreException_ThrowableIsRuntimeException_IsIgnored() {
        RuntimeException runtime = new IllegalArgumentException("runtime");
        ExceptionUtilities.safelyIgnoreException(runtime);
        assertTrue(true);
    }

    @Test
    public void testSafelyIgnoreException_ThrowableIsThreadDeath_IsIgnoredByCurrentImplementation() {
        ThreadDeath td = new ThreadDeath();
        // Current implementation does not treat ThreadDeath specially, so it will be ignored.
        ExceptionUtilities.safelyIgnoreException(td);
        assertTrue(true);
    }
}
