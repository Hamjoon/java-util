package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_4_STest {

    @Test
    public void testExec() {
        // Choose a command that exits with status 0 on both Windows and Unix-like systems.
        String os = System.getProperty("os.name").toLowerCase();
        String[] cmd;
        if (os.contains("win")) {
            // Windows: use cmd.exe to exit with code 0
            cmd = new String[]{"cmd", "/c", "exit", "0"};
        } else {
            // Unix/Linux/macOS: use sh to exit with code 0
            cmd = new String[]{"sh", "-c", "exit 0"};
        }

        // Execute the command using the Executor under test.
        int exitCode = new Executor().exec(cmd, null);

        // Verify that the command completed successfully (exit code 0).
        assertEquals("The command should exit with code 0", 0, exitCode);
    }
}
