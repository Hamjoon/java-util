package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_3_SDTest {

    @Test
    public void testExec() {
        Executor executor = new Executor();

        // Use a command that is guaranteed not to exist.
        // The Executor implementation is documented to return -1 when the process cannot be started.
        int exitCode = executor.exec("nonexistentcommand12345", null);

        // Verify that the method reports the error condition with -1.
        assertEquals("Executor should return -1 for a command that cannot be started", -1, exitCode);
    }
}
