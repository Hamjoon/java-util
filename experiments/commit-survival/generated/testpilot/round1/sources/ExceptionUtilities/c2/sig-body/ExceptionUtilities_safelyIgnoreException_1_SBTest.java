package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ExceptionUtilities_safelyIgnoreException_1_SBTest {

    @Test
    public void testSafelyIgnoreException() {
        // Case 1: a regular exception should be ignored (no exception thrown)
        try {
            ExceptionUtilities.safelyIgnoreException(new RuntimeException("regular"));
        } catch (Throwable t) {
            fail("safelyIgnoreException should not rethrow non‑OutOfMemoryError throwables");
        }

        // Case 2: an OutOfMemoryError must be re‑thrown
        OutOfMemoryError oom = new OutOfMemoryError("oom");
        try {
            ExceptionUtilities.safelyIgnoreException(oom);
            fail("safelyIgnoreException should rethrow OutOfMemoryError");
        } catch (OutOfMemoryError e) {
            // Verify that the same instance is re‑thrown
            assertSame("The rethrown OutOfMemoryError should be the original instance", oom, e);
        }
    }
}
