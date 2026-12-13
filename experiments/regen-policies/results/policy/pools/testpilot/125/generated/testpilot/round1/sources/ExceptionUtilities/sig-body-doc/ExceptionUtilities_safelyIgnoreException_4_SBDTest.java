package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ExceptionUtilities_safelyIgnoreException_4_SBDTest {

    @Test
    public void testSafelyIgnoreException() {
        // 1. A normal exception should be ignored (no exception thrown)
        try {
            ExceptionUtilities.safelyIgnoreException(new IllegalArgumentException("normal"));
        } catch (Throwable t) {
            fail("safelyIgnoreException should not re‑throw a regular exception");
        }

        // 2. An OutOfMemoryError must be re‑thrown
        try {
            ExceptionUtilities.safelyIgnoreException(new OutOfMemoryError("oom"));
            fail("safelyIgnoreException should re‑throw OutOfMemoryError");
        } catch (OutOfMemoryError e) {
            assertEquals("oom", e.getMessage());
        }

        // 3. A ThreadDeath error must also be re‑thrown (if the implementation follows the Javadoc)
        try {
            ExceptionUtilities.safelyIgnoreException(new ThreadDeath());
            fail("safelyIgnoreException should re‑throw ThreadDeath");
        } catch (ThreadDeath e) {
            // Expected – test passes
        }
    }
}
