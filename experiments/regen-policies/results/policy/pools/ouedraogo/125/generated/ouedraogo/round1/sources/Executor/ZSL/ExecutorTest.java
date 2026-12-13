package com.cedarsoftware.util;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ExecutorTest {

    private Executor executor;
    private boolean isWindows;
    private PrintStream originalErr;
    private ByteArrayOutputStream errContent;

    @Before
    public void setUp() {
        executor = new Executor();
        isWindows = System.getProperty("os.name").toLowerCase().contains("win");
        // Capture System.err for exception‑path verification
        originalErr = System.err;
        errContent = new ByteArrayOutputStream();
        System.setErr(new PrintStream(errContent));
    }

    @After
    public void tearDown() {
        System.setErr(originalErr);
    }

    /**
     * Helper that builds a simple echo command that works on both Windows and Unix.
     */
    private String buildEchoCommand(String message) {
        if (isWindows) {
            // cmd /c echo <message>
            return "cmd /c echo " + message;
        } else {
            // /bin/sh -c 'echo <message>'
            return "sh -c \"echo " + message + "\"";
        }
    }

    /**
     * Helper that builds an array version of the echo command.
     */
    private String[] buildEchoCommandArray(String message) {
        if (isWindows) {
            return new String[]{"cmd", "/c", "echo", message};
        } else {
            return new String[]{"sh", "-c", "echo " + message};
        }
    }

    /**
     * Executes a command that is guaranteed to exist on the host OS and checks that the
     * standard output contains the expected string.
     */
    @Test
    public void testExecString_success() {
        String msg = "helloFromString";
        int exit = executor.exec(buildEchoCommand(msg));
        assertEquals("Process should exit with code 0", 0, exit);
        assertNotNull("Stdout should not be null after successful exec", executor.getOut());
        assertThat(executor.getOut().trim(), is(msg));
        // stderr should be empty (or null) for a successful echo
        assertTrue("Stderr should be empty or null", executor.getError() == null || executor.getError().trim().isEmpty());
    }

    @Test
    public void testExecStringArray_success() {
        String msg = "helloFromArray";
        int exit = executor.exec(buildEchoCommandArray(msg));
        assertEquals("Process should exit with code 0", 0, exit);
        assertNotNull("Stdout should not be null after successful exec", executor.getOut());
        assertThat(executor.getOut().trim(), is(msg));
        assertTrue("Stderr should be empty or null", executor.getError() == null || executor.getError().trim().isEmpty());
    }

    @Test
    public void testExecWithEnv_success() {
        String varName = "EXECUTER_TEST_VAR";
        String varValue = "12345";
        String msg = "envVarIs:" + varValue;

        String command;
        if (isWindows) {
            // Windows uses %VAR% syntax
            command = "cmd /c echo %" + varName + "%";
        } else {
            // Unix uses $VAR syntax
            command = "sh -c \"echo $" + varName + "\"";
        }

        int exit = executor.exec(command, new String[]{varName + "=" + varValue});
        assertEquals("Process should exit with code 0", 0, exit);
        assertNotNull(executor.getOut());
        assertThat(executor.getOut().trim(), is(varValue));
    }

    @Test
    public void testExecStringArrayWithEnv_success() {
        String varName = "EXECUTER_TEST_ARRAY_VAR";
        String varValue = "abcde";

        String[] command;
        if (isWindows) {
            command = new String[]{"cmd", "/c", "echo", "%" + varName + "%"};
        } else {
            command = new String[]{"sh", "-c", "echo $" + varName};
        }

        int exit = executor.exec(command, new String[]{varName + "=" + varValue});
        assertEquals(0, exit);
        assertNotNull(executor.getOut());
        assertThat(executor.getOut().trim(), is(varValue));
    }

    @Test
    public void testExecWithEnvAndWorkingDir_success() throws Exception {
        // Create a temporary directory with a file we can read
        Path tempDir = Files.createTempDirectory("execTestDir");
        Path tempFile = Files.createFile(tempDir.resolve("test.txt"));
        Files.write(tempFile, "fileContent".getBytes());

        String command;
        if (isWindows) {
            // Windows: type test.txt
            command = "cmd /c type test.txt";
        } else {
            // Unix: cat test.txt
            command = "cat test.txt";
        }

        int exit = executor.exec(command, null, tempDir.toFile());
        assertEquals(0, exit);
        assertNotNull(executor.getOut());
        assertThat(executor.getOut().trim(), is("fileContent"));

        // Cleanup
        Files.deleteIfExists(tempFile);
        Files.deleteIfExists(tempDir);
    }

    @Test
    public void testExecStringArrayWithEnvAndWorkingDir_success() throws Exception {
        Path tempDir = Files.createTempDirectory("execArrayDir");
        Path tempFile = Files.createFile(tempDir.resolve("array.txt"));
        Files.write(tempFile, "arrayFile".getBytes());

        String[] command;
        if (isWindows) {
            command = new String[]{"cmd", "/c", "type", "array.txt"};
        } else {
            command = new String[]{"cat", "array.txt"};
        }

        int exit = executor.exec(command, null, tempDir.toFile());
        assertEquals(0, exit);
        assertNotNull(executor.getOut());
        assertThat(executor.getOut().trim(), is("arrayFile"));

        Files.deleteIfExists(tempFile);
        Files.deleteIfExists(tempDir);
    }

    @Test
    public void testExecInvalidCommand_returnsMinusOneAndLeavesOutputsNull() {
        // Use a command that is guaranteed not to exist
        String bogus = "nonexistent_command_12345";

        int exit = executor.exec(bogus);
        assertEquals("Invalid command should return -1", -1, exit);
        assertNull("Stdout should be null after failed exec", executor.getOut());
        assertNull("Stderr should be null after failed exec", executor.getError());

        // Verify that the error message was printed to System.err
        String errText = errContent.toString();
        assertThat(errText, containsString("Error occurred executing command"));
        assertThat(errText, containsString(bogus));
    }

    @Test
    public void testExecStringArrayInvalidCommand_returnsMinusOneAndLogsArray() {
        String[] bogusArray = new String[]{"nonexistent_command_67890"};
        int exit = executor.exec(bogusArray);
        assertEquals(-1, exit);
        assertNull(executor.getOut());
        assertNull(executor.getError());

        String errText = errContent.toString();
        assertThat(errText, containsString("Error occurred executing command"));
        // The cmdArrayToString adds a trailing space; ensure that appears
        assertThat(errText, containsString("nonexistent_command_67890 "));
    }

    @Test
    public void testGettersReturnNullBeforeAnyExecution() {
        Executor fresh = new Executor();
        assertNull("Error should be null before any exec", fresh.getError());
        assertNull("Out should be null before any exec", fresh.getOut());
    }
}
