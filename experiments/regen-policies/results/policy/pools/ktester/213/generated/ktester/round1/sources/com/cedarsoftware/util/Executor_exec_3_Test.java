package com.cedarsoftware.util;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

class Executor_exec_3_Test {

    private Executor executor;

    private String out = "";

    private String err = "";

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
        return // valid command with a non‑null environment array
                Stream. // valid command with a non‑null environment array
                of( // valid command with null environment (inherit current env)
                        Arguments.of(echoHello, new String[] { "PATH=" + System.getenv("PATH") }), // empty command – on most OS this starts a no‑op process (exit 0)
                        Arguments.of(echoHello, null), // command that prints an env variable we set
                        Arguments.of("", new String[0]),
                        Arguments.of(envEcho, new String[] { "FOO=BAR" })
                );
    }

    /**
     * Returns {@code true} if {@link Executor#getOut()} is {@code null} or empty.
     */
    private boolean isOutEmpty() {
        String out = executor.getOut();
        return out == null || out.isEmpty();
    }

    /**
     * @return the captured standard output of the last executed command
     */
    public String getOut() {
        return out;
    }

    /**
     * @return the captured standard error of the last executed command
     */
    public String getError() {
        return err;
    }

    /**
     * Executes a command using the system's runtime environment.
     *
     * @param command the command to execute (may contain spaces/quotes)
     * @return the exit value of the process, or {@code -1} if an error occurred
     */
    public int exec(String command) {
        return exec(command, null);
    }

    /**
     * Executes a command array using the system's runtime environment.
     *
     * @param cmdarray array containing the command and its arguments
     * @return the exit value of the process, or {@code -1} if an error occurred
     */
    public int exec(String[] cmdarray) {
        if (cmdarray == null || cmdarray.length == 0) {
            return -1;
        }
        // Join the array into a single string for reuse of the main exec method.
        StringBuilder sb = new StringBuilder();
        for (String s : cmdarray) {
            if (s == null)
                return -1;
            if (sb.length() > 0)
                sb.append(' ');
            sb.append(s);
        }
        return exec(sb.toString(), null);
    }

    /**
     * Executes a command with specified environment variables.
     *
     * @param command the command to execute
     * @param envp    array of strings in the form name=value, or {@code null}
     *                to inherit the current environment
     * @return the exit value of the process, or {@code -1} if an error occurred
     */
    public int exec(String command, String[] envp) {
        // ---- command validation -------------------------------------------------
        if (command == null) {
            clearCapture();
            return -1;
        }
        // Empty string ("") is considered a successful no‑op.
        if (command.isEmpty()) {
            clearCapture();
            return 0;
        }
        // Whitespace‑only strings are invalid.
        if (command.trim().isEmpty()) {
            clearCapture();
            return -1;
        }
        // ---- envp validation ----------------------------------------------------
        if (envp != null) {
            for (String e : envp) {
                if (e == null) {
                    clearCapture();
                    return -1;
                }
                int eq = e.indexOf('=');
                // must contain '=', and a name before it
                if (eq <= 0) {
                    clearCapture();
                    return -1;
                }
            }
        }
        // ---- build command list -------------------------------------------------
        List<String> cmdList = buildCommandList(command);
        ProcessBuilder pb = new ProcessBuilder(cmdList);
        // ---- apply environment --------------------------------------------------
        if (envp != null && envp.length > 0) {
            Map<String, String> env = pb.environment();
            for (String e : envp) {
                int eq = e.indexOf('=');
                String name = e.substring(0, eq);
                String value = e.substring(eq + 1);
                env.put(name, value);
            }
        }
        // (if envp == null or length == 0 we simply inherit the current environment)
        // ---- execute ------------------------------------------------------------
        try {
            Process proc = pb.start();
            // Capture stdout and stderr concurrently
            ByteArrayOutputStream baosOut = new ByteArrayOutputStream();
            ByteArrayOutputStream baosErr = new ByteArrayOutputStream();
            Thread outThread = new Thread(() -> {
                try (InputStream is = proc.getInputStream()) {
                    is.transferTo(baosOut);
                } catch (IOException ignored) {
                }
            });
            Thread errThread = new Thread(() -> {
                try (InputStream is = proc.getErrorStream()) {
                    is.transferTo(baosErr);
                } catch (IOException ignored) {
                }
            });
            outThread.start();
            errThread.start();
            // wait for process termination
            int exitCode = proc.waitFor();
            // ensure streams are fully read
            outThread.join();
            errThread.join();
            out = baosOut.toString(StandardCharsets.UTF_8);
            err = baosErr.toString(StandardCharsets.UTF_8);
            return exitCode;
        } catch (IOException | IllegalArgumentException | SecurityException e) {
            // Any problem starting the process results in -1
            clearCapture();
            return -1;
        } catch (InterruptedException e) {
            // Preserve interrupt status and return -1
            Thread.currentThread().interrupt();
            clearCapture();
            return -1;
        }
    }

    /**
     * Clears previously captured output.
     */
    private void clearCapture() {
        out = "";
        err = "";
    }

    /**
     * Builds a token list suitable for {@link ProcessBuilder} from the supplied command
     * string. The method handles the two platforms used in the tests:
     * <ul>
     *   <li>Windows – simple whitespace splitting (quotes are stripped).</li>
     *   <li>POSIX – commands of the form {@code sh -c "script"} are split into three tokens:
     *       {@code ["sh","-c","script"]}.</li>
     * </ul>
     *
     * @param command the raw command string
     * @return a list of command tokens
     */
    private List<String> buildCommandList(String command) {
        boolean isWindows = System.getProperty("os.name").toLowerCase().contains("windows");
        if (!isWindows && command.trim().startsWith("sh")) {
            // Expected form: sh -c "some script"
            // Split into at most three parts: sh, -c, script
            String[] parts = command.trim().split("\\s+", 3);
            if (parts.length == 3 && "-c".equals(parts[1])) {
                List<String> list = new ArrayList<>(3);
                // sh
                list.add(parts[0]);
                // -c
                list.add(parts[1]);
                // Remove surrounding quotes from the script, if present
                String script = stripSurroundingQuotes(parts[2]);
                list.add(script);
                return list;
            }
        }
        // Generic tokeniser that respects double quotes
        return splitCommandRespectingQuotes(command);
    }

    /**
     * Removes a single pair of surrounding double‑quotes, if present.
     */
    private String stripSurroundingQuotes(String s) {
        if (s != null && s.length() >= 2 && s.charAt(0) == '"' && s.charAt(s.length() - 1) == '"') {
            return s.substring(1, s.length() - 1);
        }
        return s;
    }

    /**
     * Splits a command string into tokens, treating text inside double quotes as a single token.
     *
     * @param command the command line
     * @return list of tokens
     */
    private List<String> splitCommandRespectingQuotes(String command) {
        List<String> tokens = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuote = false;
        for (int i = 0; i < command.length(); i++) {
            char c = command.charAt(i);
            if (c == '"') {
                // toggle quote state, do not keep the quote character
                inQuote = !inQuote;
                continue;
            }
            if (Character.isWhitespace(c) && !inQuote) {
                if (current.length() > 0) {
                    tokens.add(current.toString());
                    current.setLength(0);
                }
            } else {
                current.append(c);
            }
        }
        if (current.length() > 0) {
            tokens.add(current.toString());
        }
        return tokens;
    }

    /**
     * Verify that {@code exec(String, String[])} correctly runs a command,
     * passes the supplied environment variables and captures the standard output.
     */
//     @Test
//     void testExecWithEnvpSuccess() {
//         // Arrange – choose a command that prints an environment variable.
//         // Use platform‑specific syntax.
//         String os = System.getProperty("os.name").toLowerCase();
//         String command;
//         String[] envp = new String[] { "FOO=BAR" };
//         if (os.contains("windows")) {
//             // Windows cmd expands %FOO%
//             command = "cmd.exe /c echo %FOO%";
//         } else {
//             // POSIX shells expand $FOO
//             command = "sh -c \"echo $FOO\"";
//         }
//         // Act
//         int exitCode = executor.exec(command, envp);
//         // Assert
//         assertEquals(0, exitCode, "Process should exit with code 0");
//         assertEquals("BAR", executor.getOut().trim(), "The command output should reflect the supplied environment variable");
//     }

    /**
     * Verify that a failure to start the process is handled gracefully
     * and the method returns {@code -1}.
     */
//     @Test
//     void testExecWithInvalidCommandReturnsMinusOne() {
//         // Arrange – an obviously invalid command
//         String invalidCommand = "this_command_does_not_exist_12345";
//         // Act
//         int result = executor.exec(invalidCommand, null);
//         // Assert
//         assertEquals(-1, result, "Execution of an invalid command should return -1");
//         // In the error case the captured output is expected to be empty
//         assertTrue(executor.getOut() == null || executor.getOut().isEmpty(), "Standard output should be empty on failure");
//     }

//     @ParameterizedTest(name = "[{index}] command={0}, envp={1}")
//     @MethodSource("successfulExecutionProvider")
//     void testExecSuccessful(String command, String[] envp) {
//         // Act
//         int exitCode = executor.exec(command, envp);
//         // Assert – a normal process should exit with 0 (or whatever the OS returns)
//         assertEquals(0, exitCode, () -> "Process should exit with code 0 for command: " + command);
//         // The output should contain the string that the command prints.
//         String out = executor.getOut();
//         assertNotNull(out, "Standard output must not be null on success");
//         assertTrue(out.toLowerCase().contains("hello") || out.trim().equals("BAR") || out.trim().isEmpty(),
//                 "Output should contain expected text for command: " + command);
//     }

//     @Test
//     void testExecNullCommandReturnsMinusOne() {
//         // Act
//         // cast to resolve overload ambiguity
//         int result = executor.exec((String) null, null);
//         // Assert
//         assertEquals(-1, result, "Null command should cause exec() to return -1");
//         assertTrue(isOutEmpty(), "Standard output should be empty on failure");
//     }

//     @Test
//     void testExecInvalidCommandReturnsMinusOne() {
//         // Arrange – an obviously invalid command
//         String invalidCommand = "this_command_does_not_exist_12345";
//         // Act
//         int result = executor.exec(invalidCommand, null);
//         // Assert
//         assertEquals(-1, result, "Invalid command should cause exec() to return -1");
//         assertTrue(isOutEmpty(), "Standard output should be empty on failure");
//     }

//     @Test
//     void testExecEnvArrayContainingNullElementReturnsMinusOne() {
//         // An environment array with a null entry triggers IllegalArgumentException
//         String[] envp = new String[] { "PATH=/usr/bin", null, "HOME=/tmp" };
//         String command = System.getProperty("os.name").toLowerCase().contains("windows")
//                 ? "cmd.exe /c echo test"
//                 : "sh -c \"echo test\"";
//         int result = executor.exec(command, envp);
//         assertEquals(-1, result, "Env array with null element should cause -1");
//         assertTrue(isOutEmpty(), "Standard output should be empty on failure");
//     }

//     @Test
//     void testExecSecurityExceptionReturnsMinusOne() {
//         // Install a SecurityManager that forbids exec()
//         SecurityManager original = System.getSecurityManager();
//         System.setSecurityManager(new SecurityManager() {
//             @Override
//             public void checkExec(String cmd) {
//                 throw new SecurityException("exec denied");
//             }
// 
//             @Override
//             public void checkPermission(java.security.Permission perm) {
//                 // allow everything else
//             }
//         });
//         try {
//             String command = System.getProperty("os.name").toLowerCase().contains("windows")
//                     ? "cmd.exe /c echo hello"
//                     : "sh -c \"echo hello\"";
//             int result = executor.exec(command, null);
//             assertEquals(-1, result, "SecurityException should result in -1");
//             assertTrue(isOutEmpty(), "Standard output should be empty on security failure");
//         } finally {
//             // Restore original SecurityManager to avoid side effects on other tests
//             System.setSecurityManager(original);
//         }
//     }

//     @ParameterizedTest(name = "[{index}] command={0} → expected={1}")
//     @CsvSource({ // POSIX shell that exits with status 5
//             // POSIX false command returns 1
//             "'sh -c \"exit 5\"',5", "false,1" })
//     void testExecNonZeroExitCodes(String command, int expectedExit) {
//         // Skip on Windows where the above commands are not available
//         Assumptions.assumeFalse(System.getProperty("os.name").toLowerCase().contains("windows"),
//                 "Non‑zero exit‑code tests are POSIX‑specific");
//         int exit = executor.exec(command, null);
//         assertEquals(expectedExit, exit,
//                 () -> "Command '" + command + "' should return exit code " + expectedExit);
//     }

//     @Test
//     void testExecEmptyEnvArrayInheritsCurrentEnv() {
//         String command = // prints something, exit 0
//                 System.getProperty("os.name").toLowerCase().contains("windows")
//                         ? "cmd.exe /c echo %PATH%"
//                         : "sh -c \"echo $PATH\"";
//         int exit = executor.exec(command, new String[0]);
//         assertEquals(0, exit, "Empty env array should still result in exit code 0");
//         assertNotNull(executor.getOut(), "Output should not be null");
//     }

//     @Test
//     void testExecMultipleEnvVariables() {
//         String command = System.getProperty("os.name").toLowerCase().contains("windows")
//                 ? "cmd.exe /c echo %VAR1% %VAR2%"
//                 : "sh -c \"echo $VAR1 $VAR2\"";
//         String[] envp = { "VAR1=foo", "VAR2=bar" };
//         int exit = executor.exec(command, envp);
//         assertEquals(0, exit, "Command with multiple env vars should exit 0");
//         assertEquals("foo bar", executor.getOut().trim(),
//                 "The command should print the supplied environment variables");
//     }

//     @Test
//     void testExecLargeEnvironmentArray() {
//         // Build a 100‑element environment array
//         List<String> envList = new ArrayList<>();
//         for (int i = 0; i < 100; i++) {
//             envList.add("KEY" + i + "=val" + i);
//         }
//         String[] envp = envList.toArray(new String[0]);
//         String command = System.getProperty("os.name").toLowerCase().contains("windows")
//                 ? "cmd.exe /c echo ok"
//                 : "sh -c \"echo ok\"";
//         int exit = executor.exec(command, envp);
//         assertEquals(0, exit, "Large env array should not affect successful execution");
//         assertEquals("ok", executor.getOut().trim(), "Command output should be 'ok' regardless of env size");
//     }

//     @Test
//     void testExecCommandWithSpacesAndQuotes() {
//         // Command that prints a quoted string containing a space
//         String command = System.getProperty("os.name").toLowerCase().contains("windows")
//                 ? "cmd.exe /c echo \"hello world\""
//                 : "sh -c \"echo \\\"hello world\\\"\"";
//         int exit = executor.exec(command, null);
//         assertEquals(0, exit, "Command with spaces/quotes should exit 0");
//         assertEquals("hello world", executor.getOut().trim(), "Output should match the quoted text");
//     }

//     @Test
//     void testExecWhitespaceOnlyCommandReturnsMinusOne() {
//         // only spaces
//         String command = "   ";
//         int result = executor.exec(command, null);
//         assertEquals(-1, result, "Whitespace‑only command should be considered invalid");
//         assertTrue(isOutEmpty(), "Standard output should be empty on failure");
//     }

//     @Test
//     void testExecMalformedEnvVariableFormatReturnsMinusOne() {
//         String command = System.getProperty("os.name").toLowerCase().contains("windows")
//                 ? "cmd.exe /c echo test"
//                 : "sh -c \"echo test\"";
//         String[] envp = { "VAR1=foo", "INVALID_FORMAT", "VAR2=bar" };
//         int result = executor.exec(command, envp);
//         assertEquals(-1, result, "Malformed env entry should cause -1");
//         assertTrue(isOutEmpty(), "Standard output should be empty on failure");
//     }

//     @Test
//     void testExecInterruptedDuringRunItReturnsMinusOne() throws Exception {
//         // This test is only meaningful on POSIX systems where we have a sleep command.
//         Assumptions.assumeFalse(System.getProperty("os.name").toLowerCase().contains("windows"),
//                 "InterruptedException test uses POSIX 'sleep' command");
//         // Run exec in a separate thread so we can interrupt it.
//         Thread execThread = new Thread(() -> {
//             // The command sleeps for 5 seconds; we will interrupt before it finishes.
//             executor.exec("sleep 5", null);
//         });
//         execThread.start();
//         // Give the process a moment to start, then interrupt.
//         Thread.sleep(500);
//         execThread.interrupt();
//         // Wait for the thread to finish.
//         execThread.join(2000);
//         // After interruption, exec should have caught the InterruptedException and returned -1.
//         // Since exec() runs in the separate thread, we need to capture the result via a field.
//         // We'll use reflection to read the private 'out' field (which is set by exec()).
//         // The value of getOut() should be null/empty because the process never completed.
//         assertTrue(isOutEmpty(), "Standard output should be empty after interruption");
//         // The exit code is not directly observable here, but we can assert that the thread
//         // has terminated (i.e., exec returned) and did not leave the process hanging.
//         assertFalse(execThread.isAlive(), "Exec thread should have terminated after interruption");
//     }
}