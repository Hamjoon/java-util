package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * JUnit‑4 test suite for {@link Executor}.
 *
 * The tests cover:
 *  • All public methods (exec overloads, getError, getOut)
 *  • Normal successful execution
 *  • Execution with environment variables
 *  • Execution in a specific working directory
 *  • Commands that write to STDOUT and STDERR
 *  • Non‑zero exit codes
 *  • Invalid / null arguments that trigger exception handling
 *
 * The test code deliberately avoids any mocking; it launches real OS
 * processes using commands that are safe on the host platform.
 */
public class ExecutorTest
{
    private Executor executor;
    private boolean isWindows;

    @Before
    public void setUp()
    {
        executor = new Executor();
        isWindows = System.getProperty("os.name").toLowerCase().contains("win");
    }

    /**
     * Helper to build a simple command that prints a string to STDOUT.
     */
    private String buildEchoCommand(String text)
    {
        if (isWindows)
        {
            // cmd /c echo <text>
            return "cmd /c echo " + text;
        }
        else
        {
            // sh -c 'echo <text>'
            return "sh -c 'echo " + text + "'";
        }
    }

    /**
     * Helper to build a command array equivalent to {@link #buildEchoCommand(String)}.
     */
    private String[] buildEchoCommandArray(String text)
    {
        if (isWindows)
        {
            return new String[]{"cmd", "/c", "echo", text};
        }
        else
        {
            return new String[]{"sh", "-c", "echo " + text};
        }
    }

    /**
     * Helper to build a command that writes to STDERR.
     */
    private String buildStderrCommand(String text)
    {
        if (isWindows)
        {
            // cmd /c echo <text> 1>&2
            return "cmd /c echo " + text + " 1>&2";
        }
        else
        {
            // sh -c 'echo <text> 1>&2'
            return "sh -c 'echo " + text + " 1>&2'";
        }
    }

    /**
     * Helper to build a command that exits with a given status code.
     */
    private String buildExitCommand(int status)
    {
        if (isWindows)
        {
            // cmd /c exit <status>
            return "cmd /c exit " + status;
        }
        else
        {
            // sh -c 'exit <status>'
            return "sh -c 'exit " + status + "'";
        }
    }

    /*--------------------------------------------------------------
     *  1. exec(String) – normal successful execution
     *--------------------------------------------------------------*/
    @Test
    public void testExecStringSuccess()
    {
        String command = buildEchoCommand("hello");
        int rc = executor.exec(command);
        assertEquals("Process should exit with 0", 0, rc);
        assertNotNull("STDOUT should not be null", executor.getOut());
        assertTrue("STDOUT should contain the echoed text",
                executor.getOut().trim().equals("hello"));
        // STDERR is expected to be empty (null or empty string)
        assertTrue("STDERR should be empty or null",
                executor.getError() == null || executor.getError().trim().isEmpty());
    }

    /*--------------------------------------------------------------
     *  2. exec(String[]) – normal successful execution
     *--------------------------------------------------------------*/
    @Test
    public void testExecStringArraySuccess()
    {
        String[] cmdArray = buildEchoCommandArray("world");
        int rc = executor.exec(cmdArray);
        assertEquals(0, rc);
        assertNotNull(executor.getOut());
        assertEquals("world", executor.getOut().trim());
        assertTrue(executor.getError() == null || executor.getError().trim().isEmpty());
    }

    /*--------------------------------------------------------------
     *  3. exec(String, String[]) – environment variable propagation
     *--------------------------------------------------------------*/
    @Test
    public void testExecStringWithEnv()
    {
        String envVar = "EXECUTOR_TEST_VAR=12345";
        String command;
        if (isWindows)
        {
            command = "cmd /c echo %EXECUTOR_TEST_VAR%";
        }
        else
        {
            command = "sh -c 'echo $EXECUTOR_TEST_VAR'";
        }

        int rc = executor.exec(command, new String[]{envVar});
        assertEquals(0, rc);
        assertNotNull(executor.getOut());
        assertEquals("12345", executor.getOut().trim());
        assertTrue(executor.getError() == null || executor.getError().trim().isEmpty());
    }

    /*--------------------------------------------------------------
     *  4. exec(String[], String[], File) – working directory
     *--------------------------------------------------------------*/
    @Test
    public void testExecStringArrayWithDir()
    throws IOException
    {
        // Create a temporary directory and a file inside it
        Path tempDir = Files.createTempDirectory("execTestDir");
        File dir = tempDir.toFile();

        String command;
        if (isWindows)
        {
            command = "cmd /c cd";
        }
        else
        {
            command = "sh -c 'pwd'";
        }

        // Using the String version (exec(String, String[], File))
        int rc = executor.exec(command, null, dir);
        assertEquals(0, rc);
        assertNotNull(executor.getOut());
        // The output should be the temporary directory path (or a variant ending with it)
        assertTrue("Output should contain the temporary directory",
                executor.getOut().trim().endsWith(dir.getAbsolutePath()));
        assertTrue(executor.getError() == null || executor.getError().trim().isEmpty());

        // Clean up
        Files.deleteIfExists(tempDir);
    }

    /*--------------------------------------------------------------
     *  5. exec(String) – command that writes to STDERR
     *--------------------------------------------------------------*/
    @Test
    public void testExecStringStderr()
    {
        String command = buildStderrCommand("error_msg");
        int rc = executor.exec(command);
        assertEquals(0, rc);
        // STDOUT should be empty
        assertTrue(executor.getOut() == null || executor.getOut().trim().isEmpty());
        // STDERR should contain our message
        assertNotNull(executor.getError());
        assertEquals("error_msg", executor.getError().trim());
    }

    /*--------------------------------------------------------------
     *  6. exec(String) – non‑zero exit status
     *--------------------------------------------------------------*/
    @Test
    public void testExecStringNonZeroExit()
    {
        int expectedStatus = 42;
        String command = buildExitCommand(expectedStatus);
        int rc = executor.exec(command);
        assertEquals("Process should return the non‑zero status", expectedStatus, rc);
        // No output expected
        assertTrue(executor.getOut() == null || executor.getOut().trim().isEmpty());
        assertTrue(executor.getError() == null || executor.getError().trim().isEmpty());
    }

    /*--------------------------------------------------------------
     *  7. exec(String) – invalid command (should return -1)
     *--------------------------------------------------------------*/
    @Test
    public void testExecStringInvalidCommand()
    {
        int rc = executor.exec("this_command_does_not_exist_12345");
        assertEquals("Invalid command should result in -1", -1, rc);
        // When an exception occurs the fields are left untouched (null)
        assertNull(executor.getOut());
        assertNull(executor.getError());
    }

    /*--------------------------------------------------------------
     *  8. exec(String) – null command (should return -1)
     *--------------------------------------------------------------*/
    @Test
    public void testExecStringNullCommand()
    {
        int rc = executor.exec((String) null);
        assertEquals(-1, rc);
        assertNull(executor.getOut());
        assertNull(executor.getError());
    }

    /*--------------------------------------------------------------
     *  9. exec(String[]) – null array (should return -1)
     *--------------------------------------------------------------*/
    @Test
    public void testExecStringArrayNull()
    {
        int rc = executor.exec((String[]) null);
        assertEquals(-1, rc);
        assertNull(executor.getOut());
        assertNull(executor.getError());
    }

    /*--------------------------------------------------------------
     * 10. exec(String[]) – empty array (should return -1)
     *--------------------------------------------------------------*/
    @Test
    public void testExecStringArrayEmpty()
    {
        int rc = executor.exec(new String[0]);
        assertEquals(-1, rc);
        assertNull(executor.getOut());
        assertNull(executor.getError());
    }

    /*--------------------------------------------------------------
     * 11. exec(String[], String[]) – environment + array command
     *--------------------------------------------------------------*/
    @Test
    public void testExecArrayWithEnv()
    {
        String envVar = "EXECUTOR_ENV_TEST=9876";
        String[] cmdArray = buildEchoCommandArray("$EXECUTOR_ENV_TEST");
        // On Windows we need to use %VAR% syntax; adjust the command array accordingly
        if (isWindows)
        {
            cmdArray = new String[]{"cmd", "/c", "echo", "%EXECUTOR_ENV_TEST%"};
        }

        int rc = executor.exec(cmdArray, new String[]{envVar});
        assertEquals(0, rc);
        assertNotNull(executor.getOut());
        assertEquals("9876", executor.getOut().trim());
        assertTrue(executor.getError() == null || executor.getError().trim().isEmpty());
    }

    /*--------------------------------------------------------------
     * 12. exec(String[], String[], File) – full overload with valid inputs
     *--------------------------------------------------------------*/
    @Test
    public void testExecFullOverloadSuccess()
    throws IOException
    {
        Path tempDir = Files.createTempDirectory("execFullTest");
        File dir = tempDir.toFile();

        // Command that prints the current directory
        String[] cmdArray;
        if (isWindows)
        {
            cmdArray = new String[]{"cmd", "/c", "cd"};
        }
        else
        {
            cmdArray = new String[]{"sh", "-c", "pwd"};
        }

        int rc = executor.exec(cmdArray, null, dir);
        assertEquals(0, rc);
        assertNotNull(executor.getOut());
        assertTrue(executor.getOut().trim().endsWith(dir.getAbsolutePath()));
        assertTrue(executor.getError() == null || executor.getError().trim().isEmpty());

        Files.deleteIfExists(tempDir);
    }

    /*--------------------------------------------------------------
     * 13. exec(String[], String[], File) – invalid directory (should return -1)
     *--------------------------------------------------------------*/
    @Test
    public void testExecFullOverloadInvalidDir()
    {
        // Construct a File that does not exist
        File bogusDir = new File("non_existent_directory_12345");
        String[] cmdArray = buildEchoCommandArray("test");
        int rc = executor.exec(cmdArray, null, bogusDir);
        // Runtime.exec will throw an IOException because the directory is invalid
        assertEquals(-1, rc);
        assertNull(executor.getOut());
        assertNull(executor.getError());
    }
}
