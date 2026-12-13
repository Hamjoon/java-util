package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ExceptionUtilities_safelyIgnoreException_4_SBDTest {

    @Test
    public void testSafelyIgnoreException() {
        // 1. A regular exception should be ignored (no exception thrown)
        Exception regular = new Exception("regular");
        ExceptionUtilities.safelyIgnoreException(regular); // should do nothing

        // 2. OutOfMemoryError must be re‑thrown
        OutOfMemoryError oom = new OutOfMemoryError("oom");
        try {
            ExceptionUtilities.safelyIgnoreException(oom);
            fail("OutOfMemoryError was expected to be re‑thrown but was ignored");
        } catch (OutOfMemoryError e) {
            // the same instance should be propagated
            assertSame("The re‑thrown OutOfMemoryError should be the original instance", oom, e);
        }

        // 3. ThreadDeath must also be re‑thrown (if the implementation follows the Javadoc)
        ThreadDeath td = new ThreadDeath();
        try {
            ExceptionUtilities.safelyIgnoreException(td);
            fail("ThreadDeath was expected to be re‑thrown but was ignored");
        } catch (ThreadDeath e) {
            assertSame("The re‑thrown ThreadDeath should be the original instance", td, e);
        }
    }
}
