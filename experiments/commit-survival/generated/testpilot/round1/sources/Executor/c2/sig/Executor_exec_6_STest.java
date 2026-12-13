package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;

/**
 * Tests for {@link Executor#exec(String[], String[], File)}.
 * The test runs a simple, platform‑independent command (the Java executable
 * with the {@code -version} flag) and verifies that the method returns the
 * expected exit code (0).  The test also checks that the method tolerates
 * {@code null} values for the environment and working‑directory arguments.
 */
public class Executor_exec_6_STest {

    @Test
    public void testExec() throws Exception {
        // Arrange: build a command that is guaranteed to exist on any system
        // where this library runs – the Java launcher itself.
        String javaHome = System.getProperty("java.home");
        // java.home points to the JRE directory; the executable is in the "bin" sub‑folder.
        String javaBin = javaHome + File.separator + "bin" + File.separator + "java";
        // On Windows the executable is "java.exe".
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            javaBin += ".exe";
        }
        String[] cmd = new String[] { javaBin, "-version" };

        // Act: invoke the method under test with null envp and null dir.
        Executor executor = new Executor();
        int exitCode = executor.exec(cmd, null, null);

        // Assert: the command should complete successfully (exit code 0).
        assertEquals("Executor.exec should return 0 for a successful command", 0, exitCode);
    }
}
