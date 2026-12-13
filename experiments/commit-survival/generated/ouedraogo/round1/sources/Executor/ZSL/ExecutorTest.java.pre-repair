package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Locale;

/**
 * Comprehensive JUnit‑4 test suite for {@link Executor}.
 *
 * The tests exercise every public {@code exec(...)} overload, verify that
 * {@code getOut()} and {@code getError()} correctly capture STDOUT/STDERR,
 * and also validate the private {@code cmdArrayToString(...)} helper via
 * reflection. Real OS processes are launched – no mocking of {@code Runtime},
 * {@code Process} or {@code StreamGobbler} is performed, as required by the
 * specification.
 */
public class ExecutorTest
{
    private Executor executor;
    private boolean isWindows;

    @Before
    public void setUp()
    {
        executor = new Executor();
        isWindows = System.getProperty("os.name").toLowerCase(Locale.ENGLISH).contains("win");
    }

    @After
    public void tearDown()
    {
        executor = null;
    }

    /* -------------------------------------------------------------
     * Helper utilities – OS‑specific command builders
     * ------------------------------------------------------------- */
    private String[] buildEchoCommand(String message)
    {
        if (isWindows)
        {
            // Windows: cmd /c echo <message>
            return new String[] { "cmd", "/c", "echo", message };
        }
        else
        {
            // Unix‑like: echo <message>
            return new String[] { "echo", message };
        }
    }

    private String buildEchoCommandString(String message)
    {
        if (isWindows)
        {
            return "cmd /c echo " + message;
        }
        else
        {
            return "echo " + message;
        }
    }

    private String buildStderrCommandString()
    {
        if (isWindows)
        {
            // Windows: cmd /c echo err 1>&2
            return "cmd /c echo err 1>&2";
        }
        else
        {
            // Unix‑like: sh -c 'echo err 1>&2'
            return "sh -c \"echo err 1>&2\"";
        }
    }

    private String[] buildStderrCommandArray()
    {
        if (isWindows)
        {
            return new String[] { "cmd", "/c", "echo", "err", "1>&2" };
        }
        else
        {
            return new String[] { "sh", "-c", "echo err 1>&2" };
        }
    }

    private String buildInvalidCommandString()
    {
        // Something that almost certainly does not exist
        return "nonexistent_command_12345";
    }

    private String[] buildInvalidCommandArray()
    {
        return new String[] { "nonexistent_command_12345" };
    }

    private String[] buildEnvEchoCommandArray()
    {
        if (isWindows)
        {
            // Windows: cmd /c echo %MYVAR%
            return new String[] { "cmd", "/c", "echo", "%MYVAR%" };
        }
        else
        {
            // Unix‑like: sh -c 'echo $MYVAR'
            return new String[] { "sh", "-c", "echo $MYVAR" };
        }
    }

    private String buildEnvEchoCommandString()
    {
        if (isWindows)
        {
            return "cmd /c echo %MYVAR%";
        }
        else
        {
            return "sh -c \"echo $MYVAR\"";
        }
    }

    /* -------------------------------------------------------------
     * Tests for exec(String)
     * ------------------------------------------------------------- */
    @Test
    public void testExecStringSuccess()
    {
        int exit = executor.exec(buildEchoCommandString("hello"));
        assertEquals("Process should exit with code 0", 0, exit);
        assertThat("STDOUT should contain 'hello'",
                executor.getOut().trim(), equalTo("hello"));
        assertTrue("STDERR should be empty or null",
                executor.getError() == null || executor.getError().isEmpty());
    }

    @Test
    public void testExecStringStderrCaptured()
    {
        int exit = executor.exec(buildStderrCommandString());
        assertEquals("Process should exit with code 0", 0, exit);
        assertThat("STDERR should contain the error message",
                executor.getError().trim(), equalTo("err"));
        // STDOUT may be empty; we only assert that it does not contain the error text
        assertTrue("STDOUT should not contain the error text",
                executor.getOut() == null || !executor.getOut().contains("err"));
    }

    @Test
    public void testExecStringInvalidCommand()
    {
        int exit = executor.exec(buildInvalidCommandString());
        assertEquals("Invalid command should return -1", -1, exit);
        // When exec fails before starting a process, the fields remain null
        assertNull("STDOUT should be null after failure", executor.getOut());
        assertNull("STDERR should be null after failure", executor.getError());
    }

    /* -------------------------------------------------------------
     * Tests for exec(String[])
     * ------------------------------------------------------------- */
    @Test
    public void testExecArraySuccess()
    {
        String[] cmd = buildEchoCommand("world");
        int exit = executor.exec(cmd);
        assertEquals(0, exit);
        assertThat(executor.getOut().trim(), equalTo("world"));
        assertTrue(executor.getError() == null || executor.getError().isEmpty());
    }

    @Test
    public void testExecArrayInvalidCommand()
    {
        int exit = executor.exec(buildInvalidCommandArray());
        assertEquals(-1, exit);
        assertNull(executor.getOut());
        assertNull(executor.getError());
    }

    /* -------------------------------------------------------------
     * Tests for exec(String, String[])
     * ------------------------------------------------------------- */
    @Test
    public void testExecStringWithEnv()
    {
        String[] env = new String[] { "MYVAR=testing123" };
        int exit = executor.exec(buildEnvEchoCommandString(), env);
        assertEquals(0, exit);
        assertThat(executor.getOut().trim(), equalTo("testing123"));
        assertTrue(executor.getError() == null || executor.getError().isEmpty());
    }

    /* -------------------------------------------------------------
     * Tests for exec(String[], String[])
     * ------------------------------------------------------------- */
    @Test
    public void testExecArrayWithEnv()
    {
        String[] env = new String[] { "MYVAR=envValue" };
        String[] cmd = buildEnvEchoCommandArray();
        int exit = executor.exec(cmd, env);
        assertEquals(0, exit);
        assertThat(executor.getOut().trim(), equalTo("envValue"));
        assertTrue(executor.getError() == null || executor.getError().isEmpty());
    }

    /* -------------------------------------------------------------
     * Tests for exec(String, String[], File)
     * ------------------------------------------------------------- */
    @Test
    public void testExecStringEnvAndDir() throws IOException
    {
        // Create a temporary directory – the command does not really need it,
        // we just verify that the overload works without throwing.
        File tempDir = Files.createTempDirectory("execTestDir").toFile();
        try
        {
            String[] env = new String[] { "MYVAR=dirTest" };
            int exit = executor.exec(buildEnvEchoCommandString(), env, tempDir);
            assertEquals(0, exit);
            assertThat(executor.getOut().trim(), equalTo("dirTest"));
        }
        finally
        {
            // Cleanup the temporary directory
            tempDir.delete();
        }
    }

    /* -------------------------------------------------------------
     * Tests for exec(String[], String[], File)
     * ------------------------------------------------------------- */
    @Test
    public void testExecArrayEnvAndDir() throws IOException
    {
        File tempDir = Files.createTempDirectory("execTestDir2").toFile();
        try
        {
            String[] env = new String[] { "MYVAR=dirArray" };
            String[] cmd = buildEnvEchoCommandArray();
            int exit = executor.exec(cmd, env, tempDir);
            assertEquals(0, exit);
            assertThat(executor.getOut().trim(), equalTo("dirArray"));
        }
        finally
        {
            tempDir.delete();
        }
    }

    /* -------------------------------------------------------------
     * Reflection test for private cmdArrayToString(...)
     * ------------------------------------------------------------- */
    @Test
    public void testCmdArrayToStringViaReflection() throws Exception
    {
        String[] sample = new String[] { "one", "two", "three" };
        java.lang.reflect.Method m = Executor.class.getDeclaredMethod("cmdArrayToString", String[].class);
        m.setAccessible(true);
        String result = (String) m.invoke(executor, (Object) sample);
        // Expected format: "one two three "
        assertEquals("one two three ", result);
    }
}
