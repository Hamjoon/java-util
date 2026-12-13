package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_3_STest {

    @Test
    public void testExec() {
        // Choose a command that is guaranteed to exit with status 0 on the current platform.
        String os = System.getProperty("os.name").toLowerCase();
        String command;
        String[] env = null; // use the current environment

        if (os.contains("win")) {
            // Windows: "cmd /c exit" exits with code 0.
            command = "cmd /c exit";
        } else {
            // Unix/Linux/macOS: the built‑in "true" command exits with code 0.
            command = "true";
        }

        // Execute the command via Executor
        int exitCode = new Executor().exec(command, env);

        // The Executor should return the process exit code, which we expect to be 0.
        assertEquals("Executor should return exit code 0 for a successful command", 0, exitCode);
    }
}
