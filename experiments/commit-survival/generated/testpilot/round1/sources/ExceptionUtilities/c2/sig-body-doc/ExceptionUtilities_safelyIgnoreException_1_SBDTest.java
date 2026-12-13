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

        // ThreadDeath must also be re‑thrown (as per the Javadoc comment)
        try {
            ExceptionUtilities.safelyIgnoreException(new ThreadDeath());
            fail("ThreadDeath should have been re‑thrown");
        } catch (ThreadDeath e) {
            // expected – nothing to assert further
        }
    }
}
