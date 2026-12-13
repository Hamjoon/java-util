package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_1_SBTest {

    @Test
    public void testExec() {
        // Determine a command that is guaranteed to succeed on the current OS.
        String os = System.getProperty("os.name").toLowerCase();
        String successCmd;
        if (os.contains("win")) {
            // Windows: use cmd to exit with code 0
            successCmd = "cmd /c exit 0";
        } else {
            // Unix/Linux/macOS: the 'true' command exits with code 0
            successCmd = "true";
        }

        // Executor is not static, so create an instance.
        Executor executor = new Executor();

        // Execute the successful command and verify that the returned exit code is 0.
        int successResult = executor.exec(successCmd);
        assertEquals("Executor should return 0 for a successful command", 0, successResult);

        // Now execute a command that does not exist to trigger the exception handling path.
        // The exact string is unlikely to be a valid executable on any platform.
        String bogusCmd = "nonexistentcommand12345";
        int failureResult = executor.exec(bogusCmd);
        assertEquals("Executor should return -1 when the command cannot be executed", -1, failureResult);
    }
}
