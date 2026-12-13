package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ExceptionUtilities_safelyIgnoreException_4_SDTest {

    @Test
    public void testSafelyIgnoreException() {
        // 1. A regular exception should be ignored (no exception thrown)
        Exception regular = new Exception("regular");
        ExceptionUtilities.safelyIgnoreException(regular); // should do nothing

        // 2. OutOfMemoryError must be re‑thrown
        try {
            ExceptionUtilities.safelyIgnoreException(new OutOfMemoryError("oom"));
            fail("OutOfMemoryError should have been re‑thrown");
        } catch (OutOfMemoryError e) {
            assertEquals("oom", e.getMessage());
        }

        // 3. ThreadDeath must be re‑thrown
        try {
            ExceptionUtilities.safelyIgnoreException(new ThreadDeath());
            fail("ThreadDeath should have been re‑thrown");
        } catch (ThreadDeath e) {
            // expected – test passes
        }
    }
}
