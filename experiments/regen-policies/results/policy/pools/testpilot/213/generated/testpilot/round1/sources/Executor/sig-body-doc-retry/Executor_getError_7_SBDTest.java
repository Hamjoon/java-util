package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_getError_7_SBDTest {

    @Test
    public void testGetError() throws Exception {
        // Create a fresh Executor instance
        Executor executor = new Executor();

        // 1. Before any command is run, getError() should return null
        assertNull("Expected getError() to be null before any execution", executor.getError());

        // 2. Execute a command that deliberately writes to standard error.
        //    The command works on Unix‑like platforms; it prints the text "errorMessage"
        //    to stderr and nothing to stdout.
        //    Use single‑quotes to avoid Java‑level escaping issues.
        String command = "sh -c 'echo errorMessage 1>&2'";
        executor.exec(command);

        // 3. After execution, getError() must return a non‑null string containing the
        //    text that was written to stderr.
        String error = executor.getError();
        assertNotNull("Expected getError() to return a non‑null value after execution", error);

        // 4. Trim possible line‑breaks and verify the exact content.
        assertEquals("errorMessage", error.trim());
    }
}
