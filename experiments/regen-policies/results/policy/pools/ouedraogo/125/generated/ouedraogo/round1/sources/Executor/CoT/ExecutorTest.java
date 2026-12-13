package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;

/**
 * Test suite for {@link Executor}. The tests cover all public methods,
 * normal operation, and edge‑case/error handling paths.
 */
public class ExecutorTest {

    /** Helper to decide which command works on the current OS. */
    private static String[] getEchoCommandArray() {
        boolean windows = System.getProperty("os.name").toLowerCase().contains("win");
        if (windows) {
            // Windows: cmd.exe /c echo hello
            return new String[] { "cmd.exe", "/c", "echo", "hello" };
        } else {
            // Unix/Linux/macOS: /bin/sh -c "echo hello"
            return new String[] { "/bin/sh", "-c", "echo hello" };
        }
    }

    /** Helper to get the same command as a single string (used for exec(String)). */
    private static String getEchoCommandString() {
        boolean windows = System.getProperty("os.name").toLowerCase().contains("win");
        if (windows) {
            return "cmd.exe /c echo hello";
        } else {
            return "/bin/sh -c \"echo hello\"";
        }
    }

    /**
     * List of public methods (including signatures) in {@link Executor}.
     *
     * <pre>
     * int exec(String command)
     * int exec(String[] cmdarray)
     * int exec(String command, String[] envp)
     * int exec(String[] cmdarray, String[] envp)
     * int exec(String command, String[] envp, File dir)
     * int exec(String[] cmdarray, String[] envp, File dir)
     * String getError()
     * String getOut()
     * </pre>
     */

    // ----------------------------------------------------------------------
    // Basic functionality tests
    // ----------------------------------------------------------------------

    @Test
    public void testExecStringSuccess() {
        Executor exec = new Executor();
        String command = getEchoCommandString();

        int exitCode = exec.exec(command);
        assertEquals("Process should exit with code 0", 0, exitCode);

        String out = exec.getOut();
        assertNotNull("Stdout should not be null after successful exec", out);
        assertThat("Stdout should contain the echoed word", out.trim(), org.hamcrest.Matchers.containsString("hello"));

        // Errors are unlikely for a simple echo; they may be empty or null.
        String err = exec.getError();
        assertTrue("Stderr should be null or empty for a successful echo",
                err == null || err.trim().isEmpty());
    }

    @Test
    public void testExecArraySuccess() {
        Executor exec = new Executor();
        String[] cmd = getEchoCommandArray();

        int exitCode = exec.exec(cmd);
        assertEquals("Process should exit with code 0", 0, exitCode);

        String out = exec.getOut();
        assertNotNull(out);
        assertThat(out.trim(), org.hamcrest.Matchers.containsString("hello"));

        String err = exec.getError();
        assertTrue(err == null || err.trim().isEmpty());
    }

    @Test
    public void testGettersBeforeAnyExecution() {
        Executor exec = new Executor();
        assertNull("getOut() should be null before any exec()", exec.getOut());
        assertNull("getError() should be null before any exec()", exec.getError());
    }

    // ----------------------------------------------------------------------
    // Edge‑case / exception handling tests
    // ----------------------------------------------------------------------

    @Test
    public void testExecStringNullCommand() {
        Executor exec = new Executor();
        int exitCode = exec.exec((String) null);
        assertEquals("Null command should result in error code -1", -1, exitCode);
        assertNull("Stdout should be null after failure", exec.getOut());
        assertNull("Stderr should be null after failure", exec.getError());
    }

    @Test
    public void testExecArrayNullCommand() {
        Executor exec = new Executor();
        int exitCode = exec.exec((String[]) null);
        assertEquals("Null command array should result in error code -1", -1, exitCode);
        assertNull(exec.getOut());
        assertNull(exec.getError());
    }

    @Test
    public void testExecStringEmptyCommand() {
        Executor exec = new Executor();
        int exitCode = exec.exec("");
        // An empty string is passed to Runtime.exec which throws IOException;
        // the wrapper catches it and returns -1.
        assertEquals("Empty command should result in error code -1", -1, exitCode);
        assertNull(exec.getOut());
        assertNull(exec.getError());
    }

    @Test
    public void testExecArrayInvalidCommand() {
        Executor exec = new Executor();
        // Use a deliberately non‑existent command.
        String[] cmd = new String[] { "nonexistentCommandXYZ" };
        int exitCode = exec.exec(cmd);
        assertEquals("Invalid command array should return -1", -1, exitCode);
        assertNull(exec.getOut());
        assertNull(exec.getError());
    }

    @Test
    public void testExecWithEnvAndDirSuccess() throws IOException {
        Executor exec = new Executor();
        String[] env = new String[] { "TEST_VAR=12345" };
        // Use a temporary directory as the working dir (it definitely exists).
        File tempDir = File.createTempFile("executorTest", "dir");
        // delete the file and turn it into a directory
        assertTrue("Temp file should be deleted", tempDir.delete());
        assertTrue("Temp directory should be created", tempDir.mkdir());

        int exitCode = exec.exec(getEchoCommandString(), env, tempDir);
        assertEquals("Process should exit with code 0", 0, exitCode);
        assertNotNull(exec.getOut());
        assertThat(exec.getOut().trim(), org.hamcrest.Matchers.containsString("hello"));
        // Cleanup
        assertTrue("Temp directory should be removed", tempDir.delete());
    }

    @Test
    public void testExecWithNonExistingWorkingDir() {
        Executor exec = new Executor();
        String[] env = null;
        File nonExistingDir = new File("this_dir_should_not_exist_12345");
        // Ensure the directory really does not exist
        if (nonExistingDir.exists()) {
            // If by chance it exists, skip the test to avoid false failure.
            return;
        }

        int exitCode = exec.exec(getEchoCommandString(), env, nonExistingDir);
        assertEquals("Non‑existent working directory should cause -1", -1, exitCode);
        assertNull(exec.getOut());
        assertNull(exec.getError());
    }

    @Test
    public void testExecArrayWithEnvAndNullDir() {
        Executor exec = new Executor();
        String[] cmd = getEchoCommandArray();
        String[] env = new String[] { "FOO=BAR" };
        int exitCode = exec.exec(cmd, env, null);
        assertEquals("Process should exit with code 0", 0, exitCode);
        assertNotNull(exec.getOut());
        assertThat(exec.getOut().trim(), org.hamcrest.Matchers.containsString("hello"));
        // No expectation on stderr; just ensure the call succeeded.
    }

    @Test
    public void testExecStringWithNullEnvArray() {
        Executor exec = new Executor();
        int exitCode = exec.exec(getEchoCommandString(), null);
        assertEquals("Process should exit with code 0 when envp is null", 0, exitCode);
        assertNotNull(exec.getOut());
        assertThat(exec.getOut().trim(), org.hamcrest.Matchers.containsString("hello"));
    }

    @Test
    public void testExecArrayWithNullEnvArray() {
        Executor exec = new Executor();
        String[] cmd = getEchoCommandArray();
        int exitCode = exec.exec(cmd, null);
        assertEquals("Process should exit with code 0 when envp is null", 0, exitCode);
        assertNotNull(exec.getOut());
        assertThat(exec.getOut().trim(), org.hamcrest.Matchers.containsString("hello"));
    }
}
