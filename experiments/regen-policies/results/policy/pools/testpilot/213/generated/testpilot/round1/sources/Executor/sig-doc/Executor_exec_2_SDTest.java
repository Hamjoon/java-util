package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_2_SDTest {

    @Test
    public void testExec() {
        Executor executor = new Executor();

        // Determine platform‑specific command that exits with status 0
        String os = System.getProperty("os.name").toLowerCase();
        String[] successCmd;
        if (os.contains("win")) {
            // Windows: use cmd /c exit 0
            successCmd = new String[] { "cmd", "/c", "exit", "0" };
        } else {
            // Unix‑like: use the built‑in true command (always returns 0)
            successCmd = new String[] { "true" };
        }

        // Command that is guaranteed to fail to start
        String[] failureCmd = new String[] { "nonexistentcommand12345" };

        int successResult = executor.exec(successCmd);
        int failureResult = executor.exec(failureCmd);

        // The successful command should return 0 (normal exit)
        assertEquals("Expected successful command to return exit code 0", 0, successResult);

        // The failing command should return -1 according to the Javadoc
        assertEquals("Expected failing command to return -1", -1, failureResult);
    }
}
