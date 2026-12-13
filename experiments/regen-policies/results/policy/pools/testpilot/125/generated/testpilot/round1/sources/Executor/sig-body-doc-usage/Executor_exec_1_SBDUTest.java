package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_1_SBDUTest {

    @Test
    public void testExec() {
        Executor exec = new Executor();

        // Determine a command that is guaranteed to succeed on the current OS
        boolean isWindows = System.getProperty("os.name").toLowerCase().contains("win");
        String successCmd = isWindows ? "cmd /c exit 0" : "sh -c exit 0";

        // Execute the successful command and verify the exit code is 0
        int successCode = exec.exec(successCmd);
        assertEquals("Successful command should return exit code 0", 0, successCode);

        // Execute a command that does not exist; the implementation should return -1
        int failureCode = exec.exec("nonexistentcommand12345");
        assertEquals("Invalid command should return -1", -1, failureCode);
    }
}
