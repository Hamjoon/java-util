package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

/**
 * Tests for {@link Executor#exec(String[], String[], File)}.
 */
public class Executor_exec_6_SBUTest {

    @Test
    public void testExec() throws IOException, InterruptedException {
        // Prepare a temporary working directory
        File workDir = Files.createTempDirectory("execTestDir").toFile();
        workDir.deleteOnExit();

        Executor exec = new Executor();

        // -----------------------------------------------------------------
        // 1) Successful execution – platform‑dependent echo command
        // -----------------------------------------------------------------
        String os = System.getProperty("os.name").toLowerCase();
        String[] cmd;
        if (os.contains("win")) {
            // Windows: cmd /c echo hello
            cmd = new String[] { "cmd", "/c", "echo", "hello" };
        } else {
            // Unix‑like: /bin/sh -c "echo hello"
            cmd = new String[] { "/bin/sh", "-c", "echo hello" };
        }

        int exitCode = exec.exec(cmd, null, workDir);
        assertEquals("Process should exit with code 0", 0, exitCode);

        String out = exec.getOut();
        assertNotNull("Standard output should not be null", out);
        // The echo command adds a line‑separator; we just check that "hello" appears.
        assertTrue("Output should contain the word 'hello'", out.contains("hello"));

        String err = exec.getError();
        assertNotNull("Standard error should not be null", err);
        assertTrue("Standard error should be empty for a successful command", err.trim().isEmpty());

        // -----------------------------------------------------------------
        // 2) Failure execution – command that does not exist
        // -----------------------------------------------------------------
        String[] badCmd = new String[] { "thisCommandDoesNotExist12345" };
        int badExit = exec.exec(badCmd, null, workDir);
        // The Executor implementation returns -1 when Runtime.exec throws an exception
        assertEquals("Non‑existent command should result in -1", -1, badExit);

        // The error stream should contain some diagnostic text (it may not contain the exact command name)
        String badErr = exec.getError();
        assertNotNull("Error output should not be null after failure", badErr);
        assertFalse("Error output should not be empty after failure", badErr.trim().isEmpty());
    }
}
