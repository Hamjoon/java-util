package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * JUnit‑4 test suite for {@link Executor}.
 *
 * <p>Public API of {@code Executor} (extracted from the source):</p>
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
 * <p>The tests cover:</p>
 * <ul>
 *   <li>basic successful execution (stdout)</li>
 *   <li>capturing stderr output</li>
 *   <li>environment‑variable handling</li>
 *   <li>working‑directory handling</li>
 *   <li>edge cases such as {@code null} command, empty command array and invalid commands</li>
 *   <li>verification that {@code getOut()} and {@code getError()} are reset appropriately</li>
 * </ul>
 *
 * <p>All tests are written to run on both Unix‑like systems and Windows. The helper
 * {@code isWindows()} determines which command syntax to use.</p>
 */
public class ExecutorTest {

    private Executor executor;
    private boolean windows;

    @Before
    public void setUp() {
        executor = new Executor();
        windows = System.getProperty("os.name").toLowerCase().contains("win");
    }

    @After
    public void tearDown() {
        executor = null;
    }

    /** Helper to decide which shell command to use for printing a string. */
    private String[] echoCommand(String text) {
        if (windows) {
            // cmd /c echo <text>
            return new String[] {"cmd", "/c", "echo", text};
        } else {
            // sh -c 'echo <text>'
            return new String[] {"sh", "-c", "echo " + text};
        }
    }

    /** Helper to produce a command that writes to STDERR. */
    private String[] errorCommand(String text) {
        if (windows) {
            // cmd /c echo <text> 1>&2
            return new String[] {"cmd", "/c", "echo", text, "1>&2"};
        } else {
            // sh -c 'echo <text> >&2'
            return new String[] {"sh", "-c", "echo " + text + " >&2"};
        }
    }

    /** Helper to produce a command that prints an environment variable. */
    private String[] envPrintCommand(String varName) {
        if (windows) {
            // cmd /c echo %VAR%
            return new String[] {"cmd", "/c", "echo", "%" + varName + "%"};
        } else {
            // sh -c 'echo $VAR'
            return new String[] {"sh", "-c", "echo $" + varName};
        }
    }

    /** -----------------------------------------------------------------------
     *  BASIC FUNCTIONALITY TESTS
     *  ---------------------------------------------------------------------*/

    @Test
    public void testExecString_success() {
        String command = windows ? "cmd /c echo hello" : "sh -c \"echo hello\"";
        int exit = executor.exec(command);
        assertEquals("Process should exit with code 0", 0, exit);
        assertThat("Stdout should contain 'hello'", executor.getOut().trim(), is("hello"));
        assertNull("Stderr should be null or empty", executor.getError());
    }

    @Test
    public void testExecStringArray_success() {
        String[] cmd = echoCommand("world");
        int exit = executor.exec(cmd);
        assertEquals(0, exit);
        assertThat(executor.getOut().trim(), is("world"));
        assertNull(executor.getError());
    }

    @Test
    public void testExecStringArray_capturesStderr() {
        String[] cmd = errorCommand("oops");
        int exit = executor.exec(cmd);
        assertEquals(0, exit);
        // stdout of the echo command is empty, stderr contains the message
        assertThat(executor.getError().trim(), is("oops"));
        assertTrue("Stdout should be empty or whitespace", executor.getOut().trim().isEmpty());
    }

    /** -----------------------------------------------------------------------
     *  ENVIRONMENT VARIABLE TESTS
     *  ---------------------------------------------------------------------*/

    @Test
    public void testExecStringWithEnv_success() {
        String varName = "EXEC_TEST_VAR";
        String varValue = "envValue";
        String command = windows ? "cmd /c echo %" + varName + "%"
                                : "sh -c \"echo $" + varName + "\"";

        int exit = executor.exec(command, new String[]{varName + "=" + varValue});
        assertEquals(0, exit);
        assertThat(executor.getOut().trim(), is(varValue));
    }

    @Test
    public void testExecStringArrayWithEnv_success() {
        String varName = "EXEC_ARRAY_VAR";
        String varValue = "arrayEnv";
        String[] cmd = envPrintCommand(varName);
        int exit = executor.exec(cmd, new String[]{varName + "=" + varValue});
        assertEquals(0, exit);
        assertThat(executor.getOut().trim(), is(varValue));
    }

    /** -----------------------------------------------------------------------
     *  WORKING DIRECTORY TESTS
     *  ---------------------------------------------------------------------*/

    @Test
    public void testExecStringWithWorkingDir_listsFile() throws IOException {
        // Create a temporary directory with a single file inside.
        Path tempDir = Files.createTempDirectory("execTestDir");
        Path tempFile = Files.createFile(tempDir.resolve("testFile.txt"));
        try {
            String command = windows ? "cmd /c dir" : "sh -c \"ls\"";
            int exit = executor.exec(command, null, tempDir.toFile());
            assertEquals(0, exit);
            assertThat("Output should contain the created file name",
                       executor.getOut(), containsString("testFile.txt"));
        } finally {
            Files.deleteIfExists(tempFile);
            Files.deleteIfExists(tempDir);
        }
    }

    @Test
    public void testExecStringArrayWithWorkingDir_listsFile() throws IOException {
        Path tempDir = Files.createTempDirectory("execArrayDir");
        Path tempFile = Files.createFile(tempDir.resolve("arrayFile.log"));
        try {
            String[] cmd = windows ? new String[]{"cmd", "/c", "dir"} 
                                   : new String[]{"sh", "-c", "ls"};
            int exit = executor.exec(cmd, null, tempDir.toFile());
            assertEquals(0, exit);
            assertThat(executor.getOut(), containsString("arrayFile.log"));
        } finally {
            Files.deleteIfExists(tempFile);
            Files.deleteIfExists(tempDir);
        }
    }

    /** -----------------------------------------------------------------------
     *  EDGE CASE & EXCEPTION HANDLING TESTS
     *  ---------------------------------------------------------------------*/

    @Test
    public void testExecString_nullCommand_returnsMinusOne() {
        int exit = executor.exec((String) null);
        assertEquals("Null command should result in -1", -1, exit);
        assertNull("Error output should be null after failure", executor.getError());
        assertNull("Stdout should be null after failure", executor.getOut());
    }

    @Test
    public void testExecStringArray_nullArray_returnsMinusOne() {
        int exit = executor.exec((String[]) null);
        assertEquals(-1, exit);
        assertNull(executor.getError());
        assertNull(executor.getOut());
    }

    @Test
    public void testExecStringArray_emptyArray_returnsMinusOne() {
        int exit = executor.exec(new String[0]);
        assertEquals(-1, exit);
        assertNull(executor.getError());
        assertNull(executor.getOut());
    }

    @Test
    public void testExecInvalidCommand_returnsMinusOne() {
        // Use a command that does not exist.
        String badCommand = "this_command_should_not_exist_12345";
        int exit = executor.exec(badCommand);
        assertEquals(-1, exit);
        // The executor catches the exception and returns -1; stdout/stderr remain null.
        assertNull(executor.getError());
        assertNull(executor.getOut());
    }

    /** -----------------------------------------------------------------------
     *  STATE CONSISTENCY TESTS
     *  ---------------------------------------------------------------------*/

    @Test
    public void testGettersResetBetweenRuns() {
        // First run – successful command
        executor.exec(echoCommand("first"));
        String outFirst = executor.getOut();
        String errFirst = executor.getError();

        // Second run – command that writes to stderr only
        executor.exec(errorCommand("second"));
        String outSecond = executor.getOut();
        String errSecond = executor.getError();

        assertNotEquals("Stdout should change between runs", outFirst, outSecond);
        assertNotEquals("Stderr should change between runs", errFirst, errSecond);
        assertTrue("Second stdout should be empty", outSecond.trim().isEmpty());
        assertThat(errSecond.trim(), is("second"));
    }
}
