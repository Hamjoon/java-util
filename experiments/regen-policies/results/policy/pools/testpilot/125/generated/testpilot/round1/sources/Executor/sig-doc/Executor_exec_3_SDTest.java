package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_3_SDTest {

    @Test
    public void testExec() {
        // Determine a command that reliably exits with status 0 on the current OS.
        String os = System.getProperty("os.name").toLowerCase();
        String command;
        if (os.contains("win")) {
            // Windows: use cmd to exit with code 0
            command = "cmd /c exit 0";
        } else {
            // Unix/Linux/macOS: the 'true' command always exits with 0
            command = "true";
        }

        Executor executor = new Executor();

        // 1. Execute with a null environment (inherit current environment)
        int exitNullEnv = executor.exec(command, null);
        assertEquals("Executor should return 0 for a successful command with null envp", 0, exitNullEnv);

        // 2. Execute with an explicit (but empty) environment array
        int exitEmptyEnv = executor.exec(command, new String[0]);
        assertEquals("Executor should return 0 for a successful command with empty envp", 0, exitEmptyEnv);
    }
}
