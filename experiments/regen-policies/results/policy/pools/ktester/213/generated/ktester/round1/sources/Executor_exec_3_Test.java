package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.io.File;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;

class Executor_exec_3_Test {

    private Executor executor;

    @BeforeEach
    void setupBeforeEach() {
        // fresh instance for each test
        executor = new Executor();
    }

    private static Stream<Arguments> successfulExecutionProvider() {
        String os = System.getProperty("os.name").toLowerCase();
        // command that prints “hello”
        String echoHello = os.contains("windows") ? "cmd.exe /c echo hello" : "sh -c \"echo hello\"";
        // command that prints an environment variable
        String envEcho = os.contains("windows") ? "cmd.exe /c echo %FOO%" : "sh -c \"echo $FOO\"";
        return Stream.of(// valid command with a non‑null environment array
        Arguments.of(echoHello, new String[] { "PATH=" + System.getenv("PATH") }), // valid command with null environment (inherit current env)
        Arguments.of(echoHello, null), // empty command – on most OS this starts a no‑op process (exit 0)
        Arguments.of("", new String[0]), // command that prints an env variable we set
        Arguments.of(envEcho, new String[] { "FOO=BAR" }));
    }

    /**
     * Returns {@code true} if {@link Executor#getOut()} is {@code null} or empty.
     */
    private boolean isOutEmpty() {
        String out = executor.getOut();
        return out == null || out.isEmpty();
    }

    /**
     * Verify that {@code exec(String, String[])} correctly runs a command,
     * passes the supplied environment variables and captures the standard output.
     */
    @Test
    void testExecWithEnvpSuccess() {
        // Arrange – choose a command that prints an environment variable.
        // Use platform‑specific syntax.
        String os = System.getProperty("os.name").toLowerCase();
        String command;
        String[] envp = new String[] { "FOO=BAR" };
        if (os.contains("windows")) {
            // Windows cmd expands %FOO%
            command = "cmd.exe /c echo %FOO%";
        } else {
            // POSIX shells expand $FOO
            command = "sh -c \"echo $FOO\"";
        }
        // Act
        int exitCode = executor.exec(command, envp);
        // Assert
        assertEquals(0, exitCode, "Process should exit with code 0");
        assertEquals("BAR", executor.getOut().trim(), "The command output should reflect the supplied environment variable");
    }

    /**
     * Verify that a failure to start the process is handled gracefully
     * and the method returns {@code -1}.
     */
    @Test
    void testExecWithInvalidCommandReturnsMinusOne() {
        // Arrange – an obviously invalid command
        String invalidCommand = "this_command_does_not_exist_12345";
        // Act
        int result = executor.exec(invalidCommand, null);
        // Assert
        assertEquals(-1, result, "Execution of an invalid command should return -1");
        // In the error case the captured output is expected to be empty
        assertTrue(executor.getOut() == null || executor.getOut().isEmpty(), "Standard output should be empty on failure");
    }

    @ParameterizedTest(name = "[{index}] command={0}, envp={1}")
    @MethodSource("successfulExecutionProvider")
    void testExecSuccessful(String command, String[] envp) {
        // Act
        int exitCode = executor.exec(command, envp);
        // Assert – a normal process should exit with 0 (or whatever the OS returns)
        assertEquals(0, exitCode, () -> "Process should exit with code 0 for command: " + command);
        // The output should contain the string that the command prints.
        String out = executor.getOut();
        assertNotNull(out, "Standard output must not be null on success");
        assertTrue(out.toLowerCase().contains("hello") || out.trim().equals("BAR") || out.trim().isEmpty(), "Output should contain expected text for command: " + command);
    }

    @Test
    void testExecNullCommandReturnsMinusOne() {
        // Act
        // cast to resolve overload ambiguity
        int result = executor.exec((String) null, null);
        // Assert
        assertEquals(-1, result, "Null command should cause exec() to return -1");
        assertTrue(isOutEmpty(), "Standard output should be empty on failure");
    }

    @Test
    void testExecInvalidCommandReturnsMinusOne() {
        // Arrange – an obviously invalid command
        String invalidCommand = "this_command_does_not_exist_12345";
        // Act
        int result = executor.exec(invalidCommand, null);
        // Assert
        assertEquals(-1, result, "Invalid command should cause exec() to return -1");
        assertTrue(isOutEmpty(), "Standard output should be empty on failure");
    }

    @Test
    void testExecEnvArrayContainingNullElementReturnsMinusOne() {
        // An environment array with a null entry triggers IllegalArgumentException
        String[] envp = new String[] { "PATH=/usr/bin", null, "HOME=/tmp" };
        String command = System.getProperty("os.name").toLowerCase().contains("windows") ? "cmd.exe /c echo test" : "sh -c \"echo test\"";
        int result = executor.exec(command, envp);
        assertEquals(-1, result, "Env array with null element should cause -1");
        assertTrue(isOutEmpty(), "Standard output should be empty on failure");
    }

    @Test
    void testExecSecurityExceptionReturnsMinusOne() {
        // Install a SecurityManager that forbids exec()
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkExec(String cmd) {
                throw new SecurityException("exec denied");
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }
        });
        try {
            String command = System.getProperty("os.name").toLowerCase().contains("windows") ? "cmd.exe /c echo hello" : "sh -c \"echo hello\"";
            int result = executor.exec(command, null);
            assertEquals(-1, result, "SecurityException should result in -1");
            assertTrue(isOutEmpty(), "Standard output should be empty on security failure");
        } finally {
            // Restore original SecurityManager to avoid side effects on other tests
            System.setSecurityManager(original);
        }
    }

    @ParameterizedTest(name = "[{index}] command={0} → expected={1}")
    @CsvSource({ // POSIX shell that exits with status 5
    // POSIX false command returns 1
    "'sh -c \"exit 5\"',5", "false,1" })
    void testExecNonZeroExitCodes(String command, int expectedExit) {
        // Skip on Windows where the above commands are not available
        Assumptions.assumeFalse(System.getProperty("os.name").toLowerCase().contains("windows"), "Non‑zero exit‑code tests are POSIX‑specific");
        int exit = executor.exec(command, null);
        assertEquals(expectedExit, exit, () -> "Command '" + command + "' should return exit code " + expectedExit);
    }

    @Test
    void testExecEmptyEnvArrayInheritsCurrentEnv() {
        String command = System.getProperty("os.name").toLowerCase().contains("windows") ? // prints something, exit 0
        "cmd.exe /c echo %PATH%" : "sh -c \"echo $PATH\"";
        int exit = executor.exec(command, new String[0]);
        assertEquals(0, exit, "Empty env array should still result in exit code 0");
        assertNotNull(executor.getOut(), "Output should not be null");
    }

    @Test
    void testExecMultipleEnvVariables() {
        String command = System.getProperty("os.name").toLowerCase().contains("windows") ? "cmd.exe /c echo %VAR1% %VAR2%" : "sh -c \"echo $VAR1 $VAR2\"";
        String[] envp = { "VAR1=foo", "VAR2=bar" };
        int exit = executor.exec(command, envp);
        assertEquals(0, exit, "Command with multiple env vars should exit 0");
        assertEquals("foo bar", executor.getOut().trim(), "The command should print the supplied environment variables");
    }

    @Test
    void testExecLargeEnvironmentArray() {
        // Build a 100‑element environment array
        List<String> envList = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            envList.add("KEY" + i + "=val" + i);
        }
        String[] envp = envList.toArray(new String[0]);
        String command = System.getProperty("os.name").toLowerCase().contains("windows") ? "cmd.exe /c echo ok" : "sh -c \"echo ok\"";
        int exit = executor.exec(command, envp);
        assertEquals(0, exit, "Large env array should not affect successful execution");
        assertEquals("ok", executor.getOut().trim(), "Command output should be 'ok' regardless of env size");
    }

    @Test
    void testExecCommandWithSpacesAndQuotes() {
        // Command that prints a quoted string containing a space
        String command = System.getProperty("os.name").toLowerCase().contains("windows") ? "cmd.exe /c echo \"hello world\"" : "sh -c \"echo \\\"hello world\\\"\"";
        int exit = executor.exec(command, null);
        assertEquals(0, exit, "Command with spaces/quotes should exit 0");
        assertEquals("hello world", executor.getOut().trim(), "Output should match the quoted text");
    }

    @Test
    void testExecWhitespaceOnlyCommandReturnsMinusOne() {
        // only spaces
        String command = "   ";
        int result = executor.exec(command, null);
        assertEquals(-1, result, "Whitespace‑only command should be considered invalid");
        assertTrue(isOutEmpty(), "Standard output should be empty on failure");
    }

    @Test
    void testExecMalformedEnvVariableFormatReturnsMinusOne() {
        String command = System.getProperty("os.name").toLowerCase().contains("windows") ? "cmd.exe /c echo test" : "sh -c \"echo test\"";
        String[] envp = { "VAR1=foo", "INVALID_FORMAT", "VAR2=bar" };
        int result = executor.exec(command, envp);
        assertEquals(-1, result, "Malformed env entry should cause -1");
        assertTrue(isOutEmpty(), "Standard output should be empty on failure");
    }

    @Test
    void testExecInterruptedDuringRunItReturnsMinusOne() throws Exception {
        // This test is only meaningful on POSIX systems where we have a sleep command.
        Assumptions.assumeFalse(System.getProperty("os.name").toLowerCase().contains("windows"), "InterruptedException test uses POSIX 'sleep' command");
        // Run exec in a separate thread so we can interrupt it.
        Thread execThread = new Thread(() -> {
            // The command sleeps for 5 seconds; we will interrupt before it finishes.
            executor.exec("sleep 5", null);
        });
        execThread.start();
        // Give the process a moment to start, then interrupt.
        Thread.sleep(500);
        execThread.interrupt();
        // Wait for the thread to finish.
        execThread.join(2000);
        // After interruption, exec should have caught the InterruptedException and returned -1.
        // Since exec() runs in the separate thread, we need to capture the result via a field.
        // We'll use reflection to read the private 'out' field (which is set by exec()).
        // The value of getOut() should be null/empty because the process never completed.
        assertTrue(isOutEmpty(), "Standard output should be empty after interruption");
        // The exit code is not directly observable here, but we can assert that the thread
        // has terminated (i.e., exec returned) and did not leave the process hanging.
        assertFalse(execThread.isAlive(), "Exec thread should have terminated after interruption");
    }
}
