package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ExceptionUtilities_safelyIgnoreException_1_SBTest {

    @Test
    public void testSafelyIgnoreException() {
        // 1. Verify that a normal exception is ignored (no exception is thrown)
        try {
            ExceptionUtilities.safelyIgnoreException(new IllegalArgumentException("normal"));
        } catch (Throwable t) {
            fail("safelyIgnoreException should not re‑throw non‑OutOfMemoryError throwables");
        }

        // 2. Verify that an OutOfMemoryError is re‑thrown
        OutOfMemoryError oom = new OutOfMemoryError("oom test");
        try {
            ExceptionUtilities.safelyIgnoreException(oom);
            fail("Expected OutOfMemoryError to be re‑thrown");
        } catch (OutOfMemoryError e) {
            // The same instance should be propagated
            assertSame("The re‑thrown OutOfMemoryError should be the same instance", oom, e);
            assertEquals("oom test", e.getMessage());
        }
    }
}
