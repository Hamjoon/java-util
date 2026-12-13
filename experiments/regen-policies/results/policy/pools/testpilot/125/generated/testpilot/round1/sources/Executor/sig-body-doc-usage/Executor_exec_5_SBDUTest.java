package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

/**
 * Tests for {@link Executor#exec(String, String[], File)}.
 *
 * The test runs a known‑good command (java -version) and verifies that the
 * method returns a non‑negative exit code (the typical success value is 0).
 * It then runs a deliberately invalid command and verifies that the method
 * returns -1, which is the documented error indicator.
 *
 * The test does not depend on any external files or environment variables,
 * and works on both Windows and Unix‑like platforms because the {@code java}
 * executable is expected to be on the system {@code PATH} when the tests are
 * executed.
 */
public class Executor_exec_5_SBDUTest {

    @Test
    public void testExec() {
        Executor exec = new Executor();

        // -----------------------------------------------------------------
        // 1. Execute a valid command – java -version.
        //    The command should start successfully and return an exit code
        //    of 0 (or another non‑negative value).  We also verify that the
        //    Executor captured some output (java prints version info to
        //    stderr, but the implementation may redirect it to the "out"
        //    field – we only assert that *some* output was captured).
        // -----------------------------------------------------------------
        int goodExit = exec.exec("java -version", null, null);
        assertTrue("Expected a non‑negative exit code for a valid command", goodExit >= 0);

        // The Executor class provides getOut() and getError() accessors.
        // At least one of them should contain non‑empty text for the version
        // command.  We guard against a null return just in case the
        // implementation returns null instead of an empty string.
        String out = exec.getOut();
        String err = exec.getError();
        boolean hasOutput = (out != null && !out.isEmpty()) || (err != null && !err.isEmpty());
        assertTrue("Expected some output from java -version", hasOutput);

        // -----------------------------------------------------------------
        // 2. Execute an invalid command – a nonsense executable name.
        //    The method should catch the exception and return -1.
        // -----------------------------------------------------------------
        int badExit = exec.exec("nonexistent_command_12345", null, null);
        assertEquals("Expected -1 for a command that cannot be started", -1, badExit);
    }
}
