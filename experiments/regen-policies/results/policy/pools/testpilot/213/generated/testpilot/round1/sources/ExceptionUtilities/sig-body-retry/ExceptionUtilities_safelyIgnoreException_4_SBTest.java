package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ExceptionUtilities_safelyIgnoreException_4_SBTest {

    @Test
    public void testSafelyIgnoreException() {
        // 1. Passing a regular exception should be ignored (no exception thrown)
        ExceptionUtilities.safelyIgnoreException(new IllegalArgumentException("regular exception"));
        // Cast null to Throwable to disambiguate the overloaded method call
        ExceptionUtilities.safelyIgnoreException((Throwable) null); // null should also be ignored

        // 2. Passing an OutOfMemoryError must be re‑thrown
        try {
            ExceptionUtilities.safelyIgnoreException(new OutOfMemoryError("oom"));
            fail("OutOfMemoryError was expected to be re‑thrown but was not.");
        } catch (OutOfMemoryError e) {
            // Verify that the caught error is the same one we passed in
            assertEquals("oom", e.getMessage());
        }
    }
}
