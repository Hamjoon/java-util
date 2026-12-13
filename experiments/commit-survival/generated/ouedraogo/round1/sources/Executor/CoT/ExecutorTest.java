package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

/**
 * JUnit‑4 test suite for {@link Executor}.
 *
 * The tests avoid any external mocking frameworks – they invoke real OS commands
 * via {@link Runtime#exec(String)} (the same mechanism used by {@code Executor}).
 * To keep the suite portable the command strings are chosen based on the
 * underlying operating system detected at runtime.
 *
 * The public API of {@code Executor} consists of:
 *
 * <ul>
 *   <li>int exec(String command)</li>
 *   <li>int exec(String[] cmdarray)</li>
 *   <li>int exec(String command, String[] envp)</li>
 *   <li>int exec(String[] cmdarray, String[] envp)</li>
 *   <li>int exec(String command, String[] envp, File dir)</li>
 *   <li>int exec(String[] cmdarray, String[] envp, File dir)</li>
 *   <li>String getError()</li>
 *   <li>String getOut()</li>
 * </ul>
 *
 * The test class covers:
 * <ol>
 *   <li>Basic successful execution (stdout only, stderr only, both).</li>
 *   <li>Execution with environment variables and working directory.</li>
 *   <li>Failure scenarios – null/empty arguments and non‑existent commands – that
 *       should cause {@code exec} to return {@code -1}.</li>
 *   <li>Verification that {@code getOut()} and {@code getError()} reflect the
 *       process streams correctly.</li>
 * </ol>
 */
public class ExecutorTest
{
    private static final boolean IS_WINDOWS = System.getProperty("os.name").toLowerCase().contains("win");

    /** Helper to build a command that writes to stdout, stderr and exits with a given code. */
    private String[] buildCommand(int exitCode, String outMsg, String errMsg)
    {
        if (IS_WINDOWS)
        {
            // Windows batch:  echo to stdout, echo to stderr (>&2), then exit /b <code>
            return new String[] {
                "cmd.exe", "/c",
                "echo " + outMsg + " && echo " + errMsg + " 1>&2 && exit /b " + exitCode
            };
        }
        else
        {
            // POSIX shell:  echo to stdout, echo to stderr, then exit <code>
            return new String[] {
                "/bin/sh", "-c",
                "echo " + outMsg + " ; echo " + errMsg + " 1>&2 ; exit " + exitCode
            };
        }
    }

    /** Returns a simple command string (single argument) that prints the given text to stdout. */
    private String simpleOutCommand(String text)
    {
        if (IS_WINDOWS)
        {
            return "cmd.exe /c echo " + text;
        }
        else
        {
            return "/bin/sh -c \"echo " + text + "\"";
        }
    }

    /** Returns a simple command string that prints the given text to stderr. */
    private String simpleErrCommand(String text)
    {
        if (IS_WINDOWS)
        {
            return "cmd.exe /c echo " + text + " 1>&2";
        }
        else
        {
            return "/bin/sh -c \"echo " + text + " 1>&2\"";
        }
    }

    /** --------------------------------------------------------------------- *
     *  BASIC FUNCTIONALITY TESTS
     *  --------------------------------------------------------------------- */

    @Test
    public void testExecString_successfulStdOut()
    {
        Executor exec = new Executor();
        String message = "stdout-" + UUID.randomUUID();
        int rc = exec.exec(simpleOutCommand(message));

        assertEquals("Process should exit with 0", 0, rc);
        assertEquals("Stdout should contain the message", message, exec.getOut().trim());
        assertTrue("Stderr should be empty", exec.getError() == null || exec.getError().isEmpty());
    }

    @Test
    public void testExecString_successfulStdErr()
    {
        Executor exec = new Executor();
        String message = "stderr-" + UUID.randomUUID();
        int rc = exec.exec(simpleErrCommand(message));

        assertEquals("Process should exit with 0", 0, rc);
        assertEquals("Stderr should contain the message", message, exec.getError().trim());
        assertTrue("Stdout should be empty", exec.getOut() == null || exec.getOut().isEmpty());
    }

    @Test
    public void testExecString_successfulBothStreams()
    {
        Executor exec = new Executor();
        String outMsg = "out-" + UUID.randomUUID();
        String errMsg = "err-" + UUID.randomUUID();

        // Build a command that prints to both streams and exits with 0
        String command;
        if (IS_WINDOWS)
        {
            command = "cmd.exe /c echo " + outMsg + " && echo " + errMsg + " 1>&2";
        }
        else
        {
            command = "/bin/sh -c \"echo " + outMsg + " ; echo " + errMsg + " 1>&2\"";
        }

        int rc = exec.exec(command);
        assertEquals("Process should exit with 0", 0, rc);
        assertEquals("Stdout should match", outMsg, exec.getOut().trim());
        assertEquals("Stderr should match", errMsg, exec.getError().trim());
    }

    @Test
    public void testExecStringArray_successful()
    {
        Executor exec = new Executor();
        String outMsg = "arrayOut-" + UUID.randomUUID();
        String errMsg = "arrayErr-" + UUID.randomUUID();

        String[] cmd = buildCommand(0, outMsg, errMsg);
        int rc = exec.exec(cmd);

        assertEquals("Process should exit with 0", 0, rc);
        assertEquals("Stdout should match", outMsg, exec.getOut().trim());
        assertEquals("Stderr should match", errMsg, exec.getError().trim());
    }

    @Test
    public void testExecWithEnvAndDir()
    {
        Executor exec = new Executor();

        // Create a temporary directory; the command will list its path via the env var.
        File tempDir = new File(System.getProperty("java.io.tmpdir"),
                "ExecutorTestDir-" + UUID.randomUUID());
        assertTrue("Temp directory should be created", tempDir.mkdirs());

        // Set an environment variable that the command will echo.
        String varName = "EXECUTOR_TEST_VAR";
        String varValue = "value-" + UUID.randomUUID();
        String[] env = { varName + "=" + varValue };

        String command;
        if (IS_WINDOWS)
        {
            // Windows: echo the env var
            command = "cmd.exe /c echo %" + varName + "%";
        }
        else
        {
            // POSIX: echo the env var
            command = "/bin/sh -c \"echo $" + varName + "\"";
        }

        int rc = exec.exec(command, env, tempDir);
        assertEquals("Process should exit with 0", 0, rc);
        assertEquals("Stdout must contain the environment variable value",
                varValue, exec.getOut().trim());
        // Stderr should be empty for this simple command
        assertTrue("Stderr should be empty", exec.getError() == null || exec.getError().isEmpty());

        // Clean up
        assertTrue("Temp directory should be removed", tempDir.delete());
    }

    /** --------------------------------------------------------------------- *
     *  EDGE‑CASE & EXCEPTION HANDLING TESTS
     *  --------------------------------------------------------------------- */

    @Test
    public void testExecString_nullCommand()
    {
        Executor exec = new Executor();
        int rc = exec.exec((String) null);
        assertEquals("Null command should result in -1", -1, rc);
        // When an exception occurs _error and _out stay null
        assertNull("Error string should be null on failure", exec.getError());
        assertNull("Out string should be null on failure", exec.getOut());
    }

    @Test
    public void testExecStringArray_nullArray()
    {
        Executor exec = new Executor();
        int rc = exec.exec((String[]) null);
        assertEquals("Null array should result in -1", -1, rc);
        assertNull(exec.getError());
        assertNull(exec.getOut());
    }

    @Test
    public void testExecStringArray_emptyArray()
    {
        Executor exec = new Executor();
        int rc = exec.exec(new String[0]);
        // Runtime.exec with an empty array throws IllegalArgumentException,
        // which is caught and results in -1.
        assertEquals("Empty array should result in -1", -1, rc);
        assertNull(exec.getError());
        assertNull(exec.getOut());
    }

    @Test
    public void testExecNonExistentCommand()
    {
        Executor exec = new Executor();
        // Use a command name that is virtually guaranteed not to exist.
        String bogus = "thisCommandDoesNotExist_" + UUID.randomUUID();
        int rc = exec.exec(bogus);
        assertEquals("Non‑existent command should return -1", -1, rc);
        assertNull(exec.getError());
        assertNull(exec.getOut());
    }

    @Test
    public void testExecStringArray_nonExistentCommand()
    {
        Executor exec = new Executor();
        String[] cmd = { "nonexistentCmd_" + UUID.randomUUID() };
        int rc = exec.exec(cmd);
        assertEquals("Non‑existent command array should return -1", -1, rc);
        assertNull(exec.getError());
        assertNull(exec.getOut());
    }

    @Test
    public void testExecString_withInvalidEnv()
    {
        Executor exec = new Executor();

        // Passing a null environment array is legal – the JVM will use the current env.
        // This test ensures that a null env does not cause a crash.
        String command = simpleOutCommand("envTest");
        int rc = exec.exec(command, null);
        assertEquals("Exec with null env should succeed", 0, rc);
        assertEquals("Stdout should contain the message", "envTest", exec.getOut().trim());
    }

    @Test
    public void testExecStringArray_withInvalidDir()
    {
        Executor exec = new Executor();

        // Use a non‑existent directory; Runtime.exec should throw IOException,
        // which Executor translates to -1.
        File bogusDir = new File("nonexistentDir_" + UUID.randomUUID());
        String[] cmd = buildCommand(0, "out", "err");
        int rc = exec.exec(cmd, null, bogusDir);
        assertEquals("Exec with nonexistent dir should return -1", -1, rc);
        assertNull(exec.getError());
        assertNull(exec.getOut());
    }
}
