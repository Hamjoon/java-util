package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * JUnit 4 tests for {@link Executor}.
 *
 * The tests try to be platform‑independent by detecting the operating system
 * and using the appropriate shell commands for stdout, stderr, environment
 * variable expansion and directory listing.
 *
 * The tests execute real processes (no mocking) because {@link Executor}
 * internally creates {@link Process} instances via {@link Runtime#exec(String)}.
 */
public class ExecutorTest
{
    private Executor exec;
    private boolean isWindows;

    @Before
    public void setUp()
    {
        exec = new Executor();
        isWindows = System.getProperty("os.name").toLowerCase().contains("win");
    }

    /**
     * Helper to build a command that prints a given string on stdout.
     */
    private String[] buildEchoCommand(String message)
    {
        if (isWindows)
        {
            // cmd /c echo hello
            return new String[] { "cmd", "/c", "echo", message };
        }
        else
        {
            // /bin/sh -c 'echo hello'
            return new String[] { "sh", "-c", "echo " + message };
        }
    }

    /**
     * Helper to build a command that prints a given string on stderr.
     */
    private String[] buildStderrCommand(String message)
    {
        if (isWindows)
        {
            // cmd /c echo err 1>&2
            return new String[] { "cmd", "/c", "echo", message, "1>&2" };
        }
        else
        {
            // sh -c 'echo err 1>&2'
            return new String[] { "sh", "-c", "echo " + message + " 1>&2" };
        }
    }

    /**
     * Helper to build a command that prints the value of an environment variable.
     */
    private String[] buildEnvPrintCommand(String varName)
    {
        if (isWindows)
        {
            // cmd /c echo %VAR%
            return new String[] { "cmd", "/c", "echo", "%" + varName + "%" };
        }
        else
        {
            // sh -c 'echo $VAR'
            return new String[] { "sh", "-c", "echo $" + varName };
        }
    }

    /**
     * Helper to build a command that lists the contents of the current directory.
     */
    private String[] buildListDirCommand()
    {
        if (isWindows)
        {
            // cmd /c dir /b
            return new String[] { "cmd", "/c", "dir", "/b" };
        }
        else
        {
            // ls -1
            return new String[] { "ls", "-1" };
        }
    }

    @Test
    public void testInitialState()
    {
        assertNull("Error output should be null before any exec", exec.getError());
        assertNull("Stdout output should be null before any exec", exec.getOut());
    }

    @Test
    public void testExecString_SimpleEcho()
    {
        // use a single string command that works on both platforms
        String command = isWindows ? "cmd /c echo hello" : "sh -c \"echo hello\"";
        int exit = exec.exec(command);
        assertEquals("Process should exit with code 0", 0, exit);
        assertNotNull("Stdout should not be null after exec", exec.getOut());
        assertThat("Stdout should contain the echoed word",
                exec.getOut().trim(), equalTo("hello"));
        // echo does not write to stderr
        assertThat("Stderr should be empty or null", exec.getError(), anyOf(nullValue(), equalTo("")));
    }

    @Test
    public void testExecStringArray_Echo()
    {
        String[] cmd = buildEchoCommand("world");
        int exit = exec.exec(cmd);
        assertEquals(0, exit);
        assertNotNull(exec.getOut());
        assertThat(exec.getOut().trim(), equalTo("world"));
        assertThat(exec.getError(), anyOf(nullValue(), equalTo("")));
    }

    @Test
    public void testExecStringArray_Stderr()
    {
        String[] cmd = buildStderrCommand("errorMessage");
        int exit = exec.exec(cmd);
        assertEquals(0, exit);
        // stdout is likely empty
        assertThat(exec.getOut(), anyOf(nullValue(), equalTo("")));
        // stderr should contain our message
        assertNotNull(exec.getError());
        assertThat(exec.getError().trim(), equalTo("errorMessage"));
    }

    @Test
    public void testExecWithEnvironmentVariable()
    {
        String varName = "EXECUTER_TEST_VAR";
        String varValue = "testValue123";
        String[] env = new String[] { varName + "=" + varValue };
        String[] cmd = buildEnvPrintCommand(varName);

        int exit = exec.exec(cmd, env);
        assertEquals(0, exit);
        assertNotNull(exec.getOut());
        // The command prints the variable value followed by a newline
        assertThat(exec.getOut().trim(), equalTo(varValue));
        assertThat(exec.getError(), anyOf(nullValue(), equalTo("")));
    }

    @Test
    public void testExecWithWorkingDirectory()
    throws IOException
    {
        // Create a temporary directory with a single file inside
        Path tempDir = Files.createTempDirectory("execTestDir");
        Path tempFile = Files.createFile(tempDir.resolve("sample.txt"));
        // Ensure the file actually exists
        assertTrue(Files.exists(tempFile));

        String[] cmd = buildListDirCommand();
        int exit = exec.exec(cmd, null, tempDir.toFile());
        assertEquals(0, exit);
        assertNotNull(exec.getOut());
        // The directory listing should contain our file name
        assertThat(exec.getOut(), containsString("sample.txt"));
        // Clean up
        Files.deleteIfExists(tempFile);
        Files.deleteIfExists(tempDir);
    }

    @Test
    public void testExecInvalidCommandReturnsMinusOne()
    {
        // Use a command that is guaranteed not to exist
        String bogus = "thisCommandDoesNotExistAtAll";
        int exit = exec.exec(bogus);
        assertEquals("Invalid command should result in -1", -1, exit);
        // No process was started, so error/stdout remain unchanged (still null)
        assertNull(exec.getError());
        assertNull(exec.getOut());
    }

    @Test
    public void testExecStringArray_WithEnvAndDir()
    throws IOException
    {
        // Create temp dir with a file named "envtest.txt"
        Path dir = Files.createTempDirectory("envDir");
        Files.createFile(dir.resolve("envtest.txt"));

        String varName = "DIR_VAR";
        String varValue = "dirValue";
        String[] env = new String[] { varName + "=" + varValue };
        String[] cmd = buildEnvPrintCommand(varName);

        int exit = exec.exec(cmd, env, dir.toFile());
        assertEquals(0, exit);
        assertNotNull(exec.getOut());
        assertThat(exec.getOut().trim(), equalTo(varValue));

        // Cleanup
        Files.deleteIfExists(dir.resolve("envtest.txt"));
        Files.deleteIfExists(dir);
    }
}
