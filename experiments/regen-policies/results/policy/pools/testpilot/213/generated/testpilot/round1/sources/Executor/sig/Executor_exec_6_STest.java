package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;

/**
 * Tests the {@link Executor#exec(String[], String[], File)} method.
 * The test invokes a simple, platform‑independent command (the Java executable itself)
 * and verifies that the method returns a zero exit code, indicating successful execution.
 */
public class Executor_exec_6_STest {

    @Test
    public void testExec() {
        // Build a command that simply runs the Java interpreter with the "-version" flag.
        // The "-version" option prints version information and exits with status 0 on all platforms.
        String javaHome = System.getProperty("java.home");
        // The java executable resides in <java.home>/bin/java (or java.exe on Windows)
        String javaBin = javaHome + File.separator + "bin" + File.separator + "java";
        if (System.getProperty("os.name").toLowerCase().contains("win") && !javaBin.endsWith(".exe")) {
            javaBin += ".exe";
        }

        String[] cmd = new String[] { javaBin, "-version" };
        String[] env = null; // inherit current environment
        File dir = null;     // use current working directory

        Executor executor = new Executor();
        int exitCode;
        try {
            exitCode = executor.exec(cmd, env, dir);
        } catch (IOException e) {
            // If an IOException occurs the test should fail – it means the command could not be launched.
            fail("IOException thrown while executing command: " + e.getMessage());
            return; // unreachable, but keeps the compiler happy
        }

        // The Java command with "-version" should exit with status 0.
        assertEquals("Executor.exec should return 0 for a successful command", 0, exitCode);
    }
}
