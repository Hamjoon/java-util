package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_getError_7_STest {

    @Test
    public void testGetError() {
        // Create an instance of Executor using reflection to avoid dependence on a specific constructor signature.
        Executor executor;
        try {
            executor = Executor.class.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            fail("Unable to instantiate Executor: " + e);
            return; // unreachable, but keeps the compiler happy
        }

        // The contract of getError() (as implied by its name) is to return null when no error has occurred.
        // Verify that the freshly‑created executor reports no error.
        assertNull("Executor.getError() should return null before any error occurs", executor.getError());
    }
}
