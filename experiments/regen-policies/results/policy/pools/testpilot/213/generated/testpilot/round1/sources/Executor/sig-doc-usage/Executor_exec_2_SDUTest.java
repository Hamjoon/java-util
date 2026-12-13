package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code Executor#exec(String[])} method.
 * The test runs a simple, platform‑independent command (the current Java executable)
 * and verifies that the exit code is non‑negative and that the error stream contains
 * the expected version information (java -version writes to stderr).
 */
public class Executor_exec_2_SDUTest {

    @Test
    public void testExec() {
        // Arrange – create the executor and a command array that invokes the current JVM
        Executor exec = new Executor();
        String javaHome = System.getProperty("java.home");
        // The java executable is located under $JAVA_HOME/bin/java (or java.exe on Windows)
        String javaBin = javaHome + java.io.File.separator + "bin" + java.io.File.separator + "java";
        String[] cmd = { javaBin, "-version" };

        // Act – execute the command
        int exitCode = exec.exec(cmd);

        // Assert – the process should start successfully and return a non‑negative exit code
        assertTrue("Expected a non‑negative exit code, but got " + exitCode, exitCode >= 0);

        // java -version writes its output to the error stream; verify that it contains the word "version"
        String errorOutput = exec.getError();
        assertNotNull("Error output should not be null", errorOutput);
        assertThat("Error output should contain the word 'version'",
                errorOutput, Matchers.containsString("version"));
    }
}
