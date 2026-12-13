package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

/**
 * Tests for {@link Executor#exec(String, String[], File)}.
 */
public class Executor_exec_5_SBDTest {

    @Test
    public void testExec() {
        Executor executor = new Executor();

        // ---- Successful execution -------------------------------------------------
        // Choose a command that is guaranteed to exit with status 0 on the current OS.
        String successCommand;
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            // Windows: use cmd to exit with code 0
            successCommand = "cmd /c exit 0";
        } else {
            // Unix/Linux/macOS: use sh to exit with code 0
            successCommand = "sh -c \"exit 0\"";
        }

        int successResult = executor.exec(successCommand, null, null);
        // The method should return the exit value of the process (0 for success)
        assertEquals("Executor should return 0 for a command that exits successfully", 0, successResult);

        // ---- Failure execution ----------------------------------------------------
        // Use a command that does not exist; Runtime.exec will throw an IOException,
        // which the Executor implementation catches and translates to -1.
        String failureCommand = "nonexistentcommandXYZ12345";

        int failureResult = executor.exec(failureCommand, null, null);
        // The method should return -1 when the command cannot be started
        assertEquals("Executor should return -1 when the command cannot be executed", -1, failureResult);
    }
}
