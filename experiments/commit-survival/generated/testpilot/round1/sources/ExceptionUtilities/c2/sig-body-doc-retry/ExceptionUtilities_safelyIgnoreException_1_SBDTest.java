package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ExceptionUtilities_safelyIgnoreException_1_SBDTest {

    @Test
    public void testSafelyIgnoreException() {
        // No exception should be thrown for ordinary Throwables
        ExceptionUtilities.safelyIgnoreException(new Exception("regular exception"));
        ExceptionUtilities.safelyIgnoreException(new RuntimeException("runtime"));
        ExceptionUtilities.safelyIgnoreException(null); // also safe for null

        // OutOfMemoryError must be re‑thrown
        try {
            ExceptionUtilities.safelyIgnoreException(new OutOfMemoryError("oom"));
            fail("OutOfMemoryError should have been re‑thrown");
        } catch (OutOfMemoryError e) {
            assertEquals("oom", e.getMessage());
        }

        // ThreadDeath is *not* re‑thrown by the current implementation,
        // so it should be safely ignored just like any other non‑Error throwable.
        // (If the implementation changes to re‑throw ThreadDeath, this test
        // will need to be updated accordingly.)
        ExceptionUtilities.safelyIgnoreException(new ThreadDeath());
        // No exception expected – test passes if we reach this point.
    }
}
