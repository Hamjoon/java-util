package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ExceptionUtilities_safelyIgnoreException_4_SBTest {

    @Test
    public void testSafelyIgnoreException() {
        // 1. Verify that a normal exception is ignored (no exception is thrown)
        try {
            ExceptionUtilities.safelyIgnoreException(new Exception("regular exception"));
        } catch (Throwable t) {
            fail("safelyIgnoreException should not throw for regular Exception, but threw: " + t);
        }

        // 2. Verify that an OutOfMemoryError is re‑thrown
        OutOfMemoryError oom = new OutOfMemoryError("out of memory");
        try {
            ExceptionUtilities.safelyIgnoreException(oom);
            fail("safelyIgnoreException should re‑throw OutOfMemoryError, but it did not.");
        } catch (OutOfMemoryError e) {
            // Expected path – ensure the same instance is propagated
            assertSame("The thrown OutOfMemoryError should be the same instance passed in.", oom, e);
        } catch (Throwable t) {
            fail("Expected OutOfMemoryError, but caught different throwable: " + t);
        }
    }
}
