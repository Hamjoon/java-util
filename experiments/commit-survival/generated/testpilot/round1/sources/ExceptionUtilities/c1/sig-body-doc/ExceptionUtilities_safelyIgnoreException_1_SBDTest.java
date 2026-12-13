package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ExceptionUtilities_safelyIgnoreException_1_SBDTest {

    @Test
    public void testSafelyIgnoreException() {
        // A regular throwable should be ignored (i.e., no exception is thrown)
        Exception regular = new Exception("regular");
        ExceptionUtilities.safelyIgnoreException(regular); // should complete silently

        // An OutOfMemoryError must NOT be ignored and should be re‑thrown
        OutOfMemoryError oom = new OutOfMemoryError("out of memory");
        try {
            ExceptionUtilities.safelyIgnoreException(oom);
            fail("OutOfMemoryError was expected to be re‑thrown but was ignored");
        } catch (OutOfMemoryError e) {
            // The same instance should be propagated
            assertSame("The re‑thrown OutOfMemoryError should be the original instance", oom, e);
        }
    }
}
