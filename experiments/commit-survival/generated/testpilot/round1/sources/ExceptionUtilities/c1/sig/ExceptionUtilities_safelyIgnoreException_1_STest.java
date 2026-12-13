package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;

public class ExceptionUtilities_safelyIgnoreException_1_STest {

    @Test
    public void testSafelyIgnoreException() {
        // 1. Null argument – should be ignored without any exception.
        ExceptionUtilities.safelyIgnoreException(null);

        // 2. Checked exception – should be ignored (no re‑throw).
        IOException checked = new IOException("checked");
        ExceptionUtilities.safelyIgnoreException(checked);

        // 3. RuntimeException – should be re‑thrown unchanged.
        IllegalArgumentException runtime = new IllegalArgumentException("runtime");
        try {
            ExceptionUtilities.safelyIgnoreException(runtime);
            fail("RuntimeException should have been re‑thrown");
        } catch (IllegalArgumentException e) {
            // The same instance should be propagated.
            assertSame("Propagated RuntimeException must be the original instance", runtime, e);
        }

        // 4. Error – should be re‑thrown unchanged.
        AssertionError error = new AssertionError("error");
        try {
            ExceptionUtilities.safelyIgnoreException(error);
            fail("Error should have been re‑thrown");
        } catch (AssertionError e) {
            // The same instance should be propagated.
            assertSame("Propagated Error must be the original instance", error, e);
        }
    }
}
