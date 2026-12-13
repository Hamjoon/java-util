package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ExceptionUtilities_safelyIgnoreException_1_SDTest {

    @Test
    public void testSafelyIgnoreException() {
        // A normal exception should be ignored (no exception thrown)
        ExceptionUtilities.safelyIgnoreException(new IllegalArgumentException("ignore me"));

        // ThreadDeath is currently ignored by safelyIgnoreException (no re‑throw)
        // The call should simply return without throwing.
        ExceptionUtilities.safelyIgnoreException(new ThreadDeath());

        // OutOfMemoryError must be re‑thrown
        try {
            ExceptionUtilities.safelyIgnoreException(new OutOfMemoryError("oom"));
            fail("OutOfMemoryError should have been re‑thrown by safelyIgnoreException");
        } catch (OutOfMemoryError ignored) {
            // expected – the method should re‑throw OutOfMemoryError
        }
    }
}
