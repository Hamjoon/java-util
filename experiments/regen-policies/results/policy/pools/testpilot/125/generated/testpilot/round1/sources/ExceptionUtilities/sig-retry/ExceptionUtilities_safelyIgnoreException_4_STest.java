package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ExceptionUtilities_safelyIgnoreException_4_STest {

    @Test
    public void testSafelyIgnoreException() {
        // The method should safely ignore a null argument without throwing.
        ExceptionUtilities.safelyIgnoreException((Throwable) null);

        // The method should safely ignore a checked exception without throwing.
        Exception checked = new Exception("checked exception");
        ExceptionUtilities.safelyIgnoreException(checked);

        // The method should safely ignore a runtime exception without throwing.
        RuntimeException runtime = new RuntimeException("runtime exception");
        ExceptionUtilities.safelyIgnoreException(runtime);

        // If we reach this point, no exception was propagated.
        assertTrue(true);
    }
}
