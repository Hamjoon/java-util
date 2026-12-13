package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;

/**
 * Tests the {@link Executor#exec(String[], String[], File)} method.
 * The test runs a simple command that always exits with status 0 and also verifies that
 * an invalid working directory causes an {@link IOException} (the actual behaviour of
 * {@link Executor#exec} when the directory does not exist).
 */
public class Executor_exec_6_STest {

    @Test
    public void testExec() throws Exception {
        // --------------------------------------------------------------------
        // 1) Execute a harmless command that should return exit code 0.
        //    The command differs between Windows and Unix‑like platforms.
        // --------------------------------------------------------------------
        String os = System.getProperty("os.name").toLowerCase();
        String[] cmd;
        if (os.contains("win")) {
            // Windows: use cmd /c exit 0
            cmd = new String[] { "cmd", "/c", "exit", "0" };
        } else {
            // Unix / Linux / macOS: use sh -c 'exit 0'
            cmd = new String[] { "sh", "-c", "exit 0" };
        }

        Executor executor = new Executor();
        int exitCode = executor.exec(cmd, null, null);
        assertEquals("The command should exit with status 0", 0, exitCode);

        // --------------------------------------------------------------------
        // 2) Verify that providing a non‑existent working directory results in
        //    an IOException (the contract of Executor.exec when the directory is invalid).
        // --------------------------------------------------------------------
        File bogusDir = new File("this-directory-should-not-exist-12345");
        assertFalse("The bogus directory must not exist", bogusDir.exists());

        try {
            executor.exec(cmd, null, bogusDir);
            fail("Expected IOException when using a non‑existent working directory");
        } catch (IOException e) {
            // Expected path – nothing to do.
        }
    }
}
