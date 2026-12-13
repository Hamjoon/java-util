package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;

public class Executor_exec_5_SBDTest {

    @Test
    public void testExec() {
        Executor executor = new Executor();

        // 1. Verify that a valid command returns a zero exit code.
        String validCommand;
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            // Windows: use cmd to exit with code 0
            validCommand = "cmd /c exit 0";
        } else {
            // Unix-like: the 'true' command always exits with 0
            validCommand = "true";
        }

        int successExit = executor.exec(validCommand, null, null);
        assertEquals("Expected successful command to return exit code 0", 0, successExit);

        // 2. Verify that an invalid command results in -1 (error starting the process).
        String invalidCommand = "nonexistentcommand12345";
        int failureExit = executor.exec(invalidCommand, null, null);
        assertEquals("Expected invalid command to return -1", -1, failureExit);
    }
}
