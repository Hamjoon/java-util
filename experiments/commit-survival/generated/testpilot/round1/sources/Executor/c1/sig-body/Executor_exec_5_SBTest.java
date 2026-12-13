package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

/**
 * Tests for {@link Executor#exec(String, String[], File)}.
 *
 * The test covers the normal execution path (returning the process exit value)
 * and the error handling path (returning -1 when an exception occurs).
 */
public class Executor_exec_5_SBTest {

    @Test
    public void testExec() {
        Executor executor = new Executor();

        // -----------------------------------------------------------------
        // 1. Normal execution – use a command that is guaranteed to exist.
        //    "java -version" is available on any JDK/JRE used to run the tests.
        //    The command exits with status 0, which the Executor should return.
        // -----------------------------------------------------------------
        String normalCommand = "java -version";
        int normalResult = executor.exec(normalCommand, null, null);
        // The exact exit code may be platform‑specific, but for a successful launch
        // it should be 0. If the JVM is not able to launch the process, exec will
        // return -1, which we treat as a test failure.
        assertTrue("Expected a non‑negative exit code for a valid command", normalResult >= 0);
        assertEquals("Executor should return the process exit value (0) for a successful command",
                     0, normalResult);

        // -----------------------------------------------------------------
        // 2. Error path – supply a non‑existent command to force an exception.
        //    The Executor catches the exception and returns -1.
        // -----------------------------------------------------------------
        String badCommand = "nonexistent_command_12345";
        int errorResult = executor.exec(badCommand, null, null);
        assertEquals("Executor should return -1 when the command cannot be executed",
                     -1, errorResult);
    }
}
