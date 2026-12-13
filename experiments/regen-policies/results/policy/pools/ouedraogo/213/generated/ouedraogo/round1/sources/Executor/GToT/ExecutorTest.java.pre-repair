package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

/**
 * Comprehensive JUnit‑4 test suite for {@link Executor}.
 *
 * The suite covers:
 *   • Normal usage of each overload
 *   • Retrieval of stdout / stderr
 *   • Edge‑cases such as null / empty / invalid commands,
 *     null environment arrays, null or non‑existent working directories.
 *
 * The tests use only the public API of {@link Executor} and core JDK classes.
 */
public class ExecutorTest {

    private Executor executor;
    private boolean isWindows;

    @Before
    public void setUp() {
        executor = new Executor();
        isWindows = System.getProperty("os.name").toLowerCase().contains("win");
    }

    /** Helper to build a simple echo command that works on the current OS. */
    private String[] echoCommand(String message) {
        if (isWindows) {
            // Windows: cmd /c echo message
            return new String[]{"cmd", "/c", "echo", message};
        } else {
            // Unix/Linux/macOS: echo message
            return new String[]{"echo", message};
        }
    }

    /** Helper to build a command that prints the current working directory. */
    private String[] pwdCommand() {
        if (isWindows) {
            // Windows: cmd /c cd
            return new String[]{"cmd", "/c", "cd"};
        } else {
            // Unix: pwd
            return new String[]{"pwd"};
        }
    }

    // -----------------------------------------------------------------------
    // Basic functional tests for each public overload
    // -----------------------------------------------------------------------

    @Test
    public void testExecStringSuccess() {
        String cmd = isWindows ? "cmd /c echo hello" : "echo hello";
        int rc = executor.exec(cmd);
        assertThat("exit code should be 0", rc, is(0));
        assertThat(executor.getOut(), containsString("hello"));
        // stderr is expected to be empty (null or empty string)
        assertTrue("stderr should be null or empty",
                executor.getError() == null || executor.getError().isEmpty());
    }

    @Test
    public void testExecStringArraySuccess() {
        String[] cmd = echoCommand("world");
        int rc = executor.exec(cmd);
        assertThat(rc, is(0));
        assertThat(executor.getOut(), containsString("world"));
        assertTrue(executor.getError() == null || executor.getError().isEmpty());
    }

    @Test
    public void testExecStringWithNullEnv() {
        String cmd = isWindows ? "cmd /c echo envtest" : "echo envtest";
        int rc = executor.exec(cmd, null);
        assertThat(rc, is(0));
        assertThat(executor.getOut(), containsString("envtest"));
    }

    @Test
    public void testExecStringArrayWithNullEnv() {
        int rc = executor.exec(echoCommand("arrayenv"), null);
        assertThat(rc, is(0));
        assertThat(executor.getOut(), containsString("arrayenv"));
    }

    @Test
    public void testExecStringWithDir() throws IOException {
        // Create a temporary directory and run a command that prints the cwd.
        File tempDir = Files.createTempDirectory("execTestDir").toFile();
        try {
            String cmd = isWindows ? "cmd /c cd" : "pwd";
            int rc = executor.exec(cmd, null, tempDir);
            assertThat(rc, is(0));
            assertThat(executor.getOut().trim(), is(tempDir.getAbsolutePath()));
        } finally {
            tempDir.delete();
        }
    }

    @Test
    public void testExecStringArrayWithDir() throws IOException {
        File tempDir = Files.createTempDirectory("execArrayDir").toFile();
        try {
            String[] cmd = pwdCommand();
            int rc = executor.exec(cmd, null, tempDir);
            assertThat(rc, is(0));
            assertThat(executor.getOut().trim(), is(tempDir.getAbsolutePath()));
        } finally {
            tempDir.delete();
        }
    }

    // -----------------------------------------------------------------------
    // Edge‑case / error handling tests
    // -----------------------------------------------------------------------

    @Test
    public void testExecStringNullCommand() {
        int rc = executor.exec((String) null);
        assertThat("null command should return -1", rc, is(-1));
        assertNull("stdout should be null after failure", executor.getOut());
        assertNull("stderr should be null after failure", executor.getError());
    }

    @Test
    public void testExecStringEmptyCommand() {
        int rc = executor.exec("");
        // Behaviour depends on the OS – most will treat empty string as error.
        assertThat(rc, is(-1));
        assertNull(executor.getOut());
        assertNull(executor.getError());
    }

    @Test
    public void testExecStringInvalidCommand() {
        int rc = executor.exec("nonexistent_command_12345");
        assertThat(rc, is(-1));
        assertNull(executor.getOut());
        assertNull(executor.getError());
    }

    @Test
    public void testExecStringArrayNullArray() {
        int rc = executor.exec((String[]) null);
        assertThat(rc, is(-1));
        assertNull(executor.getOut());
        assertNull(executor.getError());
    }

    @Test
    public void testExecStringArrayWithNullElement() {
        String[] cmd = new String[]{"echo", null};
        int rc = executor.exec(cmd);
        assertThat(rc, is(-1));
        assertNull(executor.getOut());
        assertNull(executor.getError());
    }

    @Test
    public void testExecWithNonexistentDirectory() {
        File bogus = new File("this_directory_does_not_exist_12345");
        String cmd = isWindows ? "cmd /c echo foo" : "echo foo";
        int rc = executor.exec(cmd, null, bogus);
        assertThat(rc, is(-1));
        assertNull(executor.getOut());
        assertNull(executor.getError());
    }

    @Test
    public void testExecStringArrayLargeOutput() {
        // Use a command that prints multiple lines (e.g., `seq 1 5` on Unix,
        // or `cmd /c "for /L %i in (1,1,5) do @echo %i"` on Windows).
        String[] cmd;
        if (isWindows) {
            cmd = new String[]{"cmd", "/c", "for", "/L", "%i", "in", "(1,1,5)", "do", "@echo", "%i"};
        } else {
            cmd = new String[]{"seq", "1", "5"};
        }
        int rc = executor.exec(cmd);
        assertThat(rc, is(0));
        assertThat(executor.getOut().trim().split("\\s+").length, is(5));
    }

    // -----------------------------------------------------------------------
    // Utility verification of getters when no command has been run
    // -----------------------------------------------------------------------

    @Test
    public void testGettersBeforeAnyExec() {
        assertNull("getOut() before any exec should be null", executor.getOut());
        assertNull("getError() before any exec should be null", executor.getError());
    }
}
