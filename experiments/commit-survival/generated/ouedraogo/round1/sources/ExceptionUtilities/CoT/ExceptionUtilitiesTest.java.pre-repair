package com.cedarsoftware.util;

import org.junit.Test;

import static org.junit.Assert.*;

public class ExceptionUtilitiesTest {

    /* -----------------------------------------------------------
     *  Public method signatures extracted from ExceptionUtilities
     * -----------------------------------------------------------
     *  public static void safelyIgnoreException(Throwable t)
     *  public static Throwable getDeepestException(Throwable e)
     * ----------------------------------------------------------- */

    /* -------------------------- *
     *  Basic functionality tests *
     * -------------------------- */

    @Test
    public void safelyIgnoreException_DoesNothingForRegularException() {
        // No exception should be thrown for a normal checked exception
        Exception ex = new Exception("regular");
        ExceptionUtilities.safelyIgnoreException(ex);
        // If we reach this line, the method behaved as expected
    }

    @Test
    public void safelyIgnoreException_DoesNothingForRuntimeException() {
        RuntimeException rex = new RuntimeException("runtime");
        ExceptionUtilities.safelyIgnoreException(rex);
        // No exception expected
    }

    @Test
    public void safelyIgnoreException_DoesNothingForNull() {
        // null should be safely ignored (instanceof returns false)
        ExceptionUtilities.safelyIgnoreException(null);
        // No exception expected
    }

    @Test(expected = OutOfMemoryError.class)
    public void safelyIgnoreException_RethrowsOutOfMemoryError() {
        // The method must re‑throw an OutOfMemoryError
        OutOfMemoryError oom = new OutOfMemoryError("oom");
        ExceptionUtilities.safelyIgnoreException(oom);
        // The test will pass only if the error propagates
    }

    @Test(expected = OutOfMemoryError.class)
    public void safelyIgnoreException_RethrowsSubclassOfOutOfMemoryError() {
        // Create a custom subclass to ensure instanceof works for subclasses
        class MyOOMError extends OutOfMemoryError {
            MyOOMError(String s) { super(s); }
        }
        Throwable myOom = new MyOOMError("custom oom");
        ExceptionUtilities.safelyIgnoreException(myOom);
    }

    @Test
    public void getDeepestException_ReturnsSelfWhenNoCause() {
        IllegalArgumentException leaf = new IllegalArgumentException("leaf");
        Throwable result = ExceptionUtilities.getDeepestException(leaf);
        assertSame("When there is no cause, the original throwable should be returned",
                leaf, result);
    }

    @Test
    public void getDeepestException_ReturnsDeepestInChain() {
        // Build a chain: top -> middle -> leaf
        IllegalStateException leaf = new IllegalStateException("leaf");
        RuntimeException middle = new RuntimeException("middle", leaf);
        Exception top = new Exception("top", middle);

        Throwable deepest = ExceptionUtilities.getDeepestException(top);
        assertSame("The deepest throwable in the chain should be returned", leaf, deepest);
    }

    @Test(expected = NullPointerException.class)
    public void getDeepestException_NullArgumentThrowsNPE() {
        // The implementation does not guard against null, so a NPE is expected
        ExceptionUtilities.getDeepestException(null);
    }

    @Test
    public void getDeepestException_ChainWithSingleCause() {
        // A chain with exactly one cause
        Exception cause = new Exception("cause");
        Exception wrapper = new Exception("wrapper", cause);

        Throwable deepest = ExceptionUtilities.getDeepestException(wrapper);
        assertSame(cause, deepest);
    }

    @Test
    public void getDeepestException_DeepChainBeyondTwoLevels() {
        // Build a deeper chain: level1 -> level2 -> level3 -> leaf
        Throwable leaf = new Exception("leaf");
        Throwable level3 = new Exception("level3", leaf);
        Throwable level2 = new Exception("level2", level3);
        Throwable level1 = new Exception("level1", level2);

        Throwable deepest = ExceptionUtilities.getDeepestException(level1);
        assertSame("Deepest throwable should be leaf", leaf, deepest);
    }

    @Test
    public void safelyIgnoreException_DoesNotRethrowErrorOtherThanOutOfMemory() {
        // Verify that other Errors are ignored (no rethrow)
        AssertionError error = new AssertionError("assertion");
        ExceptionUtilities.safelyIgnoreException(error);
        // If no exception propagates, the test passes
    }
}
