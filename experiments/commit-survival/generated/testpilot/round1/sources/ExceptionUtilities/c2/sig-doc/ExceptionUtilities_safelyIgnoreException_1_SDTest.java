package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ExceptionUtilities_safelyIgnoreException_1_SDTest {

    @Test
    public void testSafelyIgnoreException() {
        // A normal exception should be ignored (no exception thrown)
        ExceptionUtilities.safelyIgnoreException(new IllegalArgumentException("ignore me"));

        // ThreadDeath must be re‑thrown
        try {
            ExceptionUtilities.safelyIgnoreException(new ThreadDeath());
            fail("ThreadDeath should have been re‑thrown by safelyIgnoreException");
        } catch (ThreadDeath ignored) {
            // expected – the method should re‑throw ThreadDeath
        }

        // OutOfMemoryError must be re‑thrown
        try {
            ExceptionUtilities.safelyIgnoreException(new OutOfMemoryError("oom"));
            fail("OutOfMemoryError should have been re‑thrown by safelyIgnoreException");
        } catch (OutOfMemoryError ignored) {
            // expected – the method should re‑throw OutOfMemoryError
        }
    }
}
