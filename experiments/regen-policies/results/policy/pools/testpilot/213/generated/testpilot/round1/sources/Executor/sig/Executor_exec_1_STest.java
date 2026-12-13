package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_1_STest {

    @Test
    public void testExec() {
        // Choose a command that exits with status 0 on both Windows and Unix-like systems.
        String os = System.getProperty("os.name").toLowerCase();
        String command;
        if (os.contains("win")) {
            // Windows: use cmd to exit with code 0
            command = "cmd /c exit 0";
        } else {
            // Unix/Linux/macOS: use sh to exit with code 0
            command = "sh -c \"exit 0\"";
        }

        int exitCode = Executor.exec(command);
        assertEquals("The command should exit with status 0", 0, exitCode);
    }
}
