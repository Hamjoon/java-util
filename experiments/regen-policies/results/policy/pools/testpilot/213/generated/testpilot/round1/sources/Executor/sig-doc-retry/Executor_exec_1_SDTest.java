package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_1_SDTest {

    @Test
    public void testExec() {
        // Determine a command that will reliably exit with status 0 on the current OS
        String os = System.getProperty("os.name").toLowerCase();
        String successCmd;
        if (os.contains("win")) {
            // Windows: use cmd to exit with code 0
            successCmd = "cmd /c exit 0";
        } else {
            // Unix/Linux/macOS: use sh to exit with code 0
            successCmd = "sh -c \"exit 0\"";
        }

        // Create an Executor instance (exec is non‑static)
        Executor executor = new Executor();

        // Execute a command that should succeed
        int successResult = executor.exec(successCmd);
        assertEquals("Executor should return 0 for a successful command", 0, successResult);

        // Execute a command that is guaranteed to fail to start
        int failureResult = executor.exec("nonexistent_command_12345");
        assertEquals("Executor should return -1 when the command cannot be started", -1, failureResult);
    }
}
