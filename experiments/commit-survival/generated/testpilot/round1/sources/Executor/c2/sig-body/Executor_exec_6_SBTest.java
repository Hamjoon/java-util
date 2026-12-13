package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;

/**
 * Tests the {@link Executor#exec(String[], String[], File)} method.
 * The test covers a successful command execution (returning 0) and a failure
 * scenario where the command cannot be started (returning -1).
 */
public class Executor_exec_6_SBTest {

    @Test
    public void testExec() {
        Executor executor = new Executor();

        // -----------------------------------------------------------------
        // 1) Successful execution – should return the process exit code (0)
        // -----------------------------------------------------------------
        String os = System.getProperty("os.name").toLowerCase();
        String[] successCmd;
        if (os.contains("win")) {
            // Windows: use cmd /c exit 0
            successCmd = new String[]{"cmd", "/c", "exit", "0"};
        } else {
            // Unix/Linux/macOS: use sh -c 'exit 0'
            successCmd = new String[]{"sh", "-c", "exit 0"};
        }

        int successResult = executor.exec(successCmd, null, null);
        assertEquals("Executor should return 0 for a command that exits successfully", 0, successResult);

        // -----------------------------------------------------------------
        // 2) Failure execution – command does not exist, should return -1
        // -----------------------------------------------------------------
        String[] failCmd = new String[]{"nonexistentcommand12345"};
        int failResult = executor.exec(failCmd, null, null);
        assertEquals("Executor should return -1 when the command cannot be started", -1, failResult);
    }
}
