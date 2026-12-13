package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ExceptionUtilitiesTest {

    // -----------------------------------------------------------------
    // Tests for safelyIgnoreException
    // -----------------------------------------------------------------

    @Test
    public void safelyIgnoreException_DoesNothingForNull() {
        // Should not throw any exception when null is passed
        ExceptionUtilities.safelyIgnoreException(null);
    }

    @Test
    public void safelyIgnoreException_DoesNothingForRegularThrowable() {
        Throwable t = new Throwable("regular");
        // No exception should be thrown
        ExceptionUtilities.safelyIgnoreException(t);
    }

    @Test
    public void safelyIgnoreException_DoesNothingForRuntimeException() {
        RuntimeException re = new RuntimeException("runtime");
        // No exception should be thrown
        ExceptionUtilities.safelyIgnoreException(re);
    }

    @Test(expected = OutOfMemoryError.class)
    public void safelyIgnoreException_RethrowsOutOfMemoryError() {
        OutOfMemoryError oome = new OutOfMemoryError("oom");
        ExceptionUtilities.safelyIgnoreException(oome);
        // Expected OutOfMemoryError to be rethrown
    }

    @Test(expected = MyOutOfMemoryError.class)
    public void safelyIgnoreException_RethrowsSubclassOfOutOfMemoryError() {
        MyOutOfMemoryError myError = new MyOutOfMemoryError("my oom");
        ExceptionUtilities.safelyIgnoreException(myError);
        // Expected MyOutOfMemoryError (subclass) to be rethrown
    }

    /**
     * Simple subclass of OutOfMemoryError to verify that the method
     * rethrows subclasses as well.
     */
    private static class MyOutOfMemoryError extends OutOfMemoryError {
        MyOutOfMemoryError(String message) {
            super(message);
        }
    }

    // -----------------------------------------------------------------
    // Tests for getDeepestException
    // -----------------------------------------------------------------

    @Test
    public void getDeepestException_ReturnsSelfWhenNoCause() {
        Exception e = new Exception("root");
        Throwable deepest = ExceptionUtilities.getDeepestException(e);
        assertSame("When there is no cause, the deepest exception should be the original one",
                   e, deepest);
    }

    @Test
    public void getDeepestException_ReturnsDeepestInSingleLevelChain() {
        Exception root = new Exception("root");
        Exception wrapper = new Exception("wrapper", root);
        Throwable deepest = ExceptionUtilities.getDeepestException(wrapper);
        assertSame("Deepest exception should be the root cause",
                   root, deepest);
    }

    @Test
    public void getDeepestException_ReturnsDeepestInMultiLevelChain() {
        Exception level3 = new Exception("level3");
        Exception level2 = new Exception("level2", level3);
        Exception level1 = new Exception("level1", level2);
        Exception top = new Exception("top", level1);

        Throwable deepest = ExceptionUtilities.getDeepestException(top);
        assertSame("Deepest exception should be the most nested cause (level3)",
                   level3, deepest);
    }

    @Test
    public void getDeepestException_HandlesCauseBeingNullMidChain() {
        // Create a chain where an intermediate cause is null
        Exception leaf = new Exception("leaf");
        Exception middle = new Exception("middle", leaf);
        Exception root = new Exception("root") {
            @Override
            public synchronized Throwable getCause() {
                // Break the chain intentionally
                return null;
            }
        };
        // Link root -> middle manually (using initCause)
        root.initCause(middle);

        // Even though root's getCause() returns null, the method should stop at root
        Throwable deepest = ExceptionUtilities.getDeepestException(root);
        assertSame("When an intermediate cause is null, the method should stop at that point",
                   root, deepest);
    }

    @Test
    public void getDeepestException_DoesNotModifyOriginalChain() {
        Exception a = new Exception("a");
        Exception b = new Exception("b", a);
        Exception c = new Exception("c", b);

        // Capture the original chain references
        Throwable originalDeepest = a;

        Throwable deepest = ExceptionUtilities.getDeepestException(c);
        assertSame("Returned deepest exception should be the original deepest object",
                   originalDeepest, deepest);

        // Verify that the chain is still intact
        assertSame("c's cause should still be b", b, c.getCause());
        assertSame("b's cause should still be a", a, b.getCause());
    }
}
