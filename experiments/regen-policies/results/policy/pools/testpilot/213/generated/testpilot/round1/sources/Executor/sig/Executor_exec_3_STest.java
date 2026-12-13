package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_3_STest {

    @Test
    public void testExec() throws Exception {
        Executor executor = new Executor();

        // A command that always succeeds (exit code 0) on Unix‑like systems.
        int success = executor.exec("true", null);
        assertEquals("The 'true' command should return exit code 0", 0, success);

        // A command that always fails (exit code 1) on Unix‑like systems.
        int failure = executor.exec("false", null);
        assertEquals("The 'false' command should return exit code 1", 1, failure);
    }
}
