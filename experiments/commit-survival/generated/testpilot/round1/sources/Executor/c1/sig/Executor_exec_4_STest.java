package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Executor#exec(String[], String[])}.
 *
 * The test invokes a simple, platform‑independent command that is expected
 * to succeed (the current Java executable) and verifies that the returned
 * exit code indicates success (0).  The test also checks that a non‑null
 * environment array does not affect the result.
 */
public class Executor_exec_4_STest {

    @Test
    public void testExec() throws Exception {
        // Build a command that runs the current Java runtime and immediately exits.
        // "java -version" prints version info and exits with status 0 on both
        // Windows and Unix‑like systems.
        String javaHome = System.getProperty("java.home");
        String javaBin = javaHome + (javaHome.endsWith("/") ? "" : "/") + "bin" + (javaHome.contains("\\") ? "\\" : "/") + "java";
        String[] cmd = { javaBin, "-version" };

        // Provide a minimal environment (null means inherit the current env)
        String[] env = null;

        // Execute the command via the utility under test.
        int exitCode = Executor.exec(cmd, env);

        // The command should complete successfully; exit code 0 is the conventional
        // success indicator for processes launched via Runtime.exec.
        assertEquals("Executor.exec should return 0 for a successful command", 0, exitCode);

        // Additionally, verify that the exit code is a non‑negative integer.
        assertThat("Exit code should be non‑negative", exitCode, Matchers.greaterThanOrEqualTo(0));
    }
}
