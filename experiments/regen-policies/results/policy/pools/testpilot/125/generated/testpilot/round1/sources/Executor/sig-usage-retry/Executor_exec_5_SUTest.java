package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests the {@link Executor#exec(String, String[], File)} method.
 * The test runs on both Unix‑like systems and Windows.
 */
public class Executor_exec_5_SUTest {

    @Test
    public void testExec() throws IOException {
        // -----------------------------------------------------------------
        // 1. Simple command – should return exit code 0 and the expected output
        // -----------------------------------------------------------------
        Executor exec = new Executor();

        // Use a command that does not rely on complex quoting – Runtime.exec will
        // split the string on whitespace, so we avoid embedded quotes.
        String simpleCmd = isWindows() ? "cmd /c echo hello" : "sh -c echo hello";
        int exitCode = exec.exec(simpleCmd, null, null);
        String out = exec.getOut().trim();
        String err = exec.getError().trim();

        assertEquals("Simple command should exit with 0", 0, exitCode);
        assertThat("Simple command output", out, Matchers.containsString("hello"));
        assertTrue("Simple command should not produce error output", err.isEmpty());

        // -----------------------------------------------------------------
        // 2. Environment variable handling – command should see the variable
        // -----------------------------------------------------------------
        exec = new Executor(); // fresh instance to avoid leftover streams
        String[] env = {"EXECUTOR_TEST_VAR=executor_test"};
        String envCmd;
        if (isWindows()) {
            // Windows uses %VAR% syntax
            envCmd = "cmd /c echo %EXECUTOR_TEST_VAR%";
        } else {
            // Unix uses $VAR syntax; avoid extra quoting
            envCmd = "sh -c echo $EXECUTOR_TEST_VAR";
        }
        exitCode = exec.exec(envCmd, env, null);
        out = exec.getOut().trim();
        err = exec.getError().trim();

        assertEquals("Env command should exit with 0", 0, exitCode);
        assertThat("Env command output", out, Matchers.equalTo("executor_test"));
        assertTrue("Env command should not produce error output", err.isEmpty());

        // -----------------------------------------------------------------
        // 3. Working directory – command should be executed inside the given dir
        // -----------------------------------------------------------------
        // Create a temporary directory and a file inside it
        Path tempDir = Files.createTempDirectory("executor_test_dir");
        File workDir = tempDir.toFile();

        // Command that prints the current working directory
        String pwdCmd = isWindows() ? "cmd /c cd" : "sh -c pwd";

        exec = new Executor();
        exitCode = exec.exec(pwdCmd, null, workDir);
        out = exec.getOut().trim();
        err = exec.getError().trim();

        assertEquals("PWD command should exit with 0", 0, exitCode);
        // On Windows, cmd /c cd prints the path with backslashes; normalize for comparison
        String expectedDir = workDir.getAbsolutePath();
        if (isWindows()) {
            expectedDir = expectedDir.replace('/', '\\');
        }
        assertThat("Command should run in the supplied working directory", out,
                Matchers.equalTo(expectedDir));
        assertTrue("PWD command should not produce error output", err.isEmpty());

        // Cleanup temporary directory
        Files.deleteIfExists(tempDir);
    }

    /** Helper to detect Windows OS */
    private static boolean isWindows() {
        return System.getProperty("os.name").toLowerCase().contains("win");
    }
}
