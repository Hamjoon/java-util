package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ExceptionUtilities_safelyIgnoreException_4_SDTest {

    @Test
    public void testSafelyIgnoreException() {
        // 1. A regular exception should be silently ignored.
        try {
            ExceptionUtilities.safelyIgnoreException(new Exception("regular"));
        } catch (Throwable t) {
            fail("Regular exception should have been ignored, but was rethrown: " + t);
        }

        // 2. ThreadDeath must be re‑thrown.
        try {
            ExceptionUtilities.safelyIgnoreException(new ThreadDeath());
            fail("ThreadDeath should have been rethrown, but was ignored.");
        } catch (ThreadDeath td) {
            // expected – test passes
        } catch (Throwable t) {
            fail("Expected ThreadDeath to be rethrown, but got: " + t);
        }

        // 3. OutOfMemoryError must be re‑thrown.
        try {
            ExceptionUtilities.safelyIgnoreException(new OutOfMemoryError("oom"));
            fail("OutOfMemoryError should have been rethrown, but was ignored.");
        } catch (OutOfMemoryError oome) {
            // expected – test passes
        } catch (Throwable t) {
            fail("Expected OutOfMemoryError to be rethrown, but got: " + t);
        }
    }
}
