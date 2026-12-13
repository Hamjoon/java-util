package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ExceptionUtilities_safelyIgnoreException_1_SDTest {

    @Test
    public void testSafelyIgnoreException() {
        // Normal throwable should be ignored (no exception thrown)
        ExceptionUtilities.safelyIgnoreException(new IllegalArgumentException("normal"));

        // ThreadDeath is ignored (no exception thrown)
        ExceptionUtilities.safelyIgnoreException(new ThreadDeath());

        // OutOfMemoryError must be re‑thrown
        try {
            ExceptionUtilities.safelyIgnoreException(new OutOfMemoryError("oom"));
            fail("OutOfMemoryError should have been rethrown");
        } catch (OutOfMemoryError expected) {
            // expected behavior
        }
    }
}
