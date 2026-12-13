package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ExceptionUtilitiesTest {

    /**
     * Verify that a regular throwable is ignored (i.e., the method returns normally).
     */
    @Test
    public void testSafelyIgnoreException_NonCritical() {
        // No exception should be thrown for a normal RuntimeException.
        ExceptionUtilities.safelyIgnoreException(new RuntimeException("regular"));
    }

    /**
     * Verify that an OutOfMemoryError is *not* ignored and is re‑thrown.
     */
    @Test(expected = OutOfMemoryError.class)
    public void testSafelyIgnoreException_OutOfMemoryError() {
        ExceptionUtilities.safelyIgnoreException(new OutOfMemoryError("OOM"));
    }

    /**
     * getDeepestException should return the same instance when there is no cause.
     */
    @Test
    public void testGetDeepestException_NoCause() {
        IllegalArgumentException leaf = new IllegalArgumentException("leaf");
        Throwable result = ExceptionUtilities.getDeepestException(leaf);
        assertSame("When there is no cause the original throwable should be returned",
                leaf, result);
    }

    /**
     * getDeepestException should walk a chain of causes and return the most‑nested one.
     */
    @Test
    public void testGetDeepestException_MultiLevelCause() {
        Throwable leaf = new IllegalStateException("leaf");
        Throwable middle = new RuntimeException("middle", leaf);
        Throwable top = new Exception("top", middle);

        Throwable result = ExceptionUtilities.getDeepestException(top);
        assertSame("The deepest (leaf) throwable should be returned", leaf, result);
    }

    /**
     * Passing a null reference should result in a NullPointerException
     * (the method dereferences the argument immediately).
     */
    @Test(expected = NullPointerException.class)
    public void testGetDeepestException_NullArgument() {
        ExceptionUtilities.getDeepestException(null);
    }

    /**
     * Edge case: a throwable whose cause is itself would cause an infinite loop.
     * This test demonstrates that such a situation leads to a StackOverflowError.
     * The library does not protect against it, so the test expects the error.
     */
    @Test(expected = StackOverflowError.class)
    public void testGetDeepestException_SelfReferencingCause() {
        Throwable self = new RuntimeException("self");
        // create a self‑referencing cause via reflection (allowed because we stay within the
        // visible API of Throwable)
        try {
            java.lang.reflect.Field causeField = Throwable.class.getDeclaredField("cause");
            causeField.setAccessible(true);
            causeField.set(self, self);
        } catch (Exception e) {
            // If reflection fails, the test cannot be performed – fail explicitly.
            fail("Reflection failed while setting self‑referencing cause: " + e);
        }
        // This call should now loop forever and eventually overflow the stack.
        ExceptionUtilities.getDeepestException(self);
    }
}
