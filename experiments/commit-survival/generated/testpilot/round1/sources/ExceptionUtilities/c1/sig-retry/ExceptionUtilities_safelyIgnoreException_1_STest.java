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

        // 3. RuntimeException – should be ignored (no re‑throw).
        IllegalArgumentException runtime = new IllegalArgumentException("runtime");
        ExceptionUtilities.safelyIgnoreException(runtime);

        // 4. Error – should be ignored (no re‑throw).
        AssertionError error = new AssertionError("error");
        ExceptionUtilities.safelyIgnoreException(error);
    }
}
