package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_1_STest {

    @Test
    public void testExec() {
        String os = System.getProperty("os.name").toLowerCase();
        String successCmd;
        String failureCmd;

        if (os.contains("win")) {
            // Windows command interpreter
            successCmd = "cmd /c exit 0";
            failureCmd = "cmd /c exit 1";
        } else {
            // POSIX shells
            successCmd = "sh -c \"exit 0\"";
            failureCmd = "sh -c \"exit 1\"";
        }

        // Create an instance of Executor (exec is non‑static)
        Executor executor = new Executor();

        // The command that should succeed (exit code 0)
        int successResult = executor.exec(successCmd);
        assertEquals("Expected success command to return exit code 0", 0, successResult);

        // The command that should fail (non‑zero exit code)
        int failureResult = executor.exec(failureCmd);
        assertNotEquals("Expected failure command to return a non‑zero exit code", 0, failureResult);
    }
}
