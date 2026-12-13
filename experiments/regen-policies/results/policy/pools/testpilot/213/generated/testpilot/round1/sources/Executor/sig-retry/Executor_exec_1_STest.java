package com.cedarsoftware.util;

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

        try {
            // exec is an instance method, so we need to create an Executor object.
            Executor executor = new Executor();
            int exitCode = executor.exec(command);
            assertEquals("The command should exit with status 0", 0, exitCode);
        } catch (Exception e) {
            // If any exception is thrown, the test should fail.
            fail("Execution of the command threw an exception: " + e.getMessage());
        }
    }
}
