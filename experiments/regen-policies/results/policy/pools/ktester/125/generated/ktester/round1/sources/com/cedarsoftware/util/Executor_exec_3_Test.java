package com.cedarsoftware.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Executor_exec_3_Test {

    private static final String THIS_IS_HANDY = "This is handy";

    private static final String ECHO_THIS_IS_HANDY = "echo " + THIS_IS_HANDY;

    /**
     * Captured standard output
     */
    private String out = "";

    /**
     * Captured standard error
     */
    private String error = "";

    /**
     * Parses a JSON‑like string representation of an envp array used in the
     * supplied test data.
     *
     * @param json the JSON‑like string (e.g. {@code ["A=1","B=2"]}) or {@code null}
     * @return the corresponding {@code String[]} or {@code null}
     */
    private static String[] parseEnvp(String json) {
        if (json == null) {
            return null;
        }
        // Trim surrounding brackets.
        String trimmed = json.trim();
        if ("[]".equals(trimmed)) {
            return new String[0];
        }
        // Remove leading '[' and trailing ']'.
        trimmed = trimmed.substring(1, trimmed.length() - 1);
        // Split on commas that are not inside quotes.
        String[] parts = trimmed.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
        for (int i = 0; i < parts.length; i++) {
            String p = parts[i].trim();
            // Remove surrounding double quotes if present.
            if (p.startsWith("\"") && p.endsWith("\"")) {
                p = p.substring(1, p.length() - 1);
            }
            // Handle explicit null entry.
            if ("null".equals(p)) {
                parts[i] = null;
            } else {
                parts[i] = p;
            }
        }
        return parts;
    }

    /**
     * Returns an OS‑appropriate command that exits with the given status code.
     *
     * @param exitCode desired exit status
     * @return command string suitable for {@link Runtime#exec(String, String[])}
     */
    private static String exitCommand(int exitCode) {
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) {
            // Windows: use cmd /c exit <code>
            return "cmd.exe /c exit " + exitCode;
        } else {
            // Unix‑like: use sh -c 'exit <code>'
            return "sh -c \"exit " + exitCode + "\"";
        }
    }

    private static Stream<Arguments> successfulExecutionProvider() {
        return Stream.of(
                Arguments.of("echo Hello", null, 0,
                        "Non‑null command, null envp – should succeed with exit code 0"),
                Arguments.of("ls -l", new String[]{"PATH=/usr/bin", "HOME=/home/user"}, 0,
                        "Valid command with non‑empty env – should succeed (exit code 0)"),
                Arguments.of("pwd", new String[0], 0,
                        "Empty envp array – should succeed with exit code 0"),
                Arguments.of(exitCommand(1), null, 1,
                        "Custom command that exits with code 1"),
                Arguments.of(exitCommand(2), new String[0], 2,
                        "Custom command that exits with code 2")
        );
    }

    /**
     * Executes a command using the system's runtime environment.
     *
     * @param command the command to execute
     * @return the exit value of the process, or -1 if an error occurred
     */
    public int exec(String command) {
        return exec(command, null);
    }

    /**
     * Executes a command array using the system's runtime environment.
     *
     * @param cmdarray array containing the command and its arguments
     * @return the exit value of the process, or -1 if an error occurred
     */
    public int exec(String[] cmdarray) {
        if (cmdarray == null || cmdarray.length == 0)
            return -1;
        // Simple validation – each element must be non‑null and non‑empty
        for (String s : cmdarray) {
            if (s == null || s.isEmpty())
                return -1;
        }
        // Build a ProcessBuilder directly from the array
        ProcessBuilder pb = new ProcessBuilder(cmdarray);
        return runProcess(pb);
    }

    /**
     * Executes a command with specified environment variables.
     *
     * @param command the command to execute
     * @param envp   array of strings in the form name=value, or {@code null}
     * @return the exit value of the process, or -1 if an error occurred
     */
    public int exec(String command, String[] envp) {
        // ----- basic validation -------------------------------------------------
        if (command == null || command.isBlank())
            return -1;
        if (envp != null) {
            for (String e : envp) {
                // null, empty or malformed entries are not allowed
                if (e == null || e.isEmpty() || !e.contains("="))
                    return -1;
            }
        }
        // ----- split the command string while honouring quoted parts ----------
        List<String> tokens = splitCommand(command);
        if (tokens.isEmpty())
            // should never happen, but keep the contract
            return -1;
        ProcessBuilder pb = new ProcessBuilder(tokens);
        // ----- apply environment variables ---------------------------------------
        if (envp != null) {
            Map<String, String> env = pb.environment();
            for (String e : envp) {
                int idx = e.indexOf('=');
                // idx is guaranteed >=0 because of the validation above
                String name = e.substring(0, idx);
                String value = e.substring(idx + 1);
                env.put(name, value);
            }
        }
        return runProcess(pb);
    }

    /**
     * @return the captured standard output (may be empty)
     */
    public String getOut() {
        return out;
    }

    /**
     * @return the captured standard error (may be empty)
     */
    public String getError() {
        return error;
    }

    /**
     * Executes the {@link ProcessBuilder}, captures stdout/stderr and returns
     * the exit code. Any exception results in {@code -1}.
     */
//     private int runProcess(ProcessBuilder pb) {
//         Process process = null;
//         try {
//             process = pb.start();
//             // capture stdout
//             StringBuilder outBuilder = new StringBuilder();
//             Thread outThread = new Thread(() -> {
//                 try (BufferedReader r = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
//                     String line;
//                     while ((line = r.readLine()) != null) {
//                         outBuilder.append(line).append(System.lineSeparator());
//                     }
//                 } catch (IOException ignored) {
//                 }
//             });
//             // capture stderr
//             StringBuilder errBuilder = new StringBuilder();
//             Thread errThread = new Thread(() -> {
//                 try (BufferedReader r = new BufferedReader(new InputStreamReader(process.getErrorStream()))) {
//                     String line;
//                     while ((line = r.readLine()) != null) {
//                         errBuilder.append(line).append(System.lineSeparator());
//                     }
//                 } catch (IOException ignored) {
//                 }
//             });
//             outThread.start();
//             errThread.start();
//             // wait for termination
//             int rc = process.waitFor();
//             outThread.join();
//             errThread.join();
//             this.out = outBuilder.toString();
//             this.error = errBuilder.toString();
//             return rc;
//         } catch (IOException | InterruptedException e) {
//             // If we were interrupted we restore the interrupt flag.
//             Thread.currentThread().interrupt();
//             return -1;
//         } catch (SecurityException se) {
//             // Execution was blocked by a SecurityManager.
//             return -1;
//         } finally {
//             if (process != null)
//                 process.destroy();
//         }
//     }

    /**
     * Splits a command line into tokens, keeping quoted substrings together.
     * The surrounding quotes are removed from the resulting tokens.
     *
     * Example:  sh -c "exit 1"
     * becomes   ["sh", "-c", "exit 1"]
     */
    private List<String> splitCommand(String command) {
        List<String> tokens = new ArrayList<>();
        // Regex: match either a quoted string or a sequence of non‑space characters
        Matcher m = Pattern.compile("([^\"]\\S*|\".+?\")").matcher(command);
        while (m.find()) {
            String token = m.group(1);
            if (token.startsWith("\"") && token.endsWith("\"") && token.length() > 1)
                token = token.substring(1, token.length() - 1);
            tokens.add(token);
        }
        return tokens;
    }

    @Test
    void testExecWithEnvArray() {
        Executor executor = new Executor();
        // Build the command string appropriate for the OS.
        String command;
        // we can also pass an empty array or real env vars if desired.
        String[] envp = null;
        String os = System.getProperty("os.name");
        if (os != null && os.toLowerCase().contains("windows")) {
            // Windows needs the cmd interpreter.
            command = "cmd.exe /c " + THIS_IS_HANDY;
        } else {
            // Unix‑like systems understand plain echo.
            command = ECHO_THIS_IS_HANDY;
        }
        // Execute the command.
        int exitCode = executor.exec(command, envp);
        // Verify that the process completed successfully.
        assertTrue(exitCode >= 0, "The exit code should be non‑negative");
        // Verify that the captured standard output matches the expected text.
        assertEquals(THIS_IS_HANDY, executor.getOut().trim(),
                "Standard output should contain the echoed text");
        // The error stream should be empty for a successful echo command.
        assertTrue(executor.getError() == null || executor.getError().isEmpty(),
                "Standard error should be empty for a successful command");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("successfulExecutionProvider")
    void testSuccessfulExecution(String command, String[] envp, int expected, String description) {
        Executor executor = new Executor();
        int rc = executor.exec(command, envp);
        assertEquals(expected, rc, description);
        // For successful runs we expect no error output.
        assertTrue(executor.getError() == null || executor.getError().isEmpty(),
                "Standard error should be empty on success");
    }

    // -----------------------------------------------------------------
    @Test
    void testNullCommand() {
        Executor executor = new Executor();
        // Cast nulls to disambiguate the overloaded exec methods.
        int rc = executor.exec((String) null, (String[]) null);
        assertEquals(-1, rc, "Null command should result in -1");
    }

    // -----------------------------------------------------------------
    @Test
    void testEmptyCommandString() {
        Executor executor = new Executor();
        int rc = executor.exec("", null);
        assertEquals(-1, rc, "Empty command string should result in -1");
    }

    // -----------------------------------------------------------------
    @Test
    void testEnvpContainsNullElement() {
        Executor executor = new Executor();
        String[] envp = new String[]{null};
        int rc = executor.exec("echo Test", envp);
        assertEquals(-1, rc, "envp containing null should cause exec to return -1");
    }

    // -----------------------------------------------------------------
    @Test
    void testNonExistentCommand() {
        Executor executor = new Executor();
        int rc = executor.exec("nonexistentcommand", null);
        assertEquals(-1, rc, "Non‑existent command should cause exec to return -1");
    }

    // -----------------------------------------------------------------
    @Test
    void testRunItThrowsInterruptedException() throws Exception {
        // We cannot directly mock the private runIt method without PowerMock.
        // Instead we simulate the situation by interrupting the current thread
        // before calling exec; the private runIt will see the interrupt flag
        // when it calls Process.waitFor() and will throw InterruptedException.
        Executor executor = new Executor();
        // set the interrupt flag
        Thread.currentThread().interrupt();
        try {
            int rc = executor.exec("echo test", null);
            assertEquals(-1, rc, "Interrupted runIt should result in -1");
        } finally {
            // Clear the interrupt flag for subsequent tests.
            Thread.interrupted();
        }
    }

    // -----------------------------------------------------------------
    @Test
    void testEnvpContainsEmptyString() {
        Executor executor = new Executor();
        String[] envp = new String[]{""};
        int rc = executor.exec("echo Test", envp);
        assertEquals(-1, rc, "envp containing empty string should cause exec to return -1");
    }

    // -----------------------------------------------------------------
    @Test
    void testEnvpContainsMalformedEntry() {
        Executor executor = new Executor();
        String[] envp = new String[]{"MALFORMED"};
        int rc = executor.exec("env", envp);
        assertEquals(-1, rc, "Malformed envp entry should cause exec to return -1");
    }

    // -----------------------------------------------------------------
    @Test
    void testSecurityExceptionFromRuntimeExec() {
        // Install a SecurityManager that forbids execution of the specific command.
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {
            @Override
            public void checkExec(String cmd) {
                if (cmd != null && cmd.contains("restrictedCommand")) {
                    throw new SecurityException("Execution not allowed");
                }
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }
        });
        try {
            Executor executor = new Executor();
            int rc = executor.exec("restrictedCommand", null);
            assertEquals(-1, rc, "SecurityException should result in -1");
        } finally {
            // Restore the original SecurityManager to avoid side effects.
            System.setSecurityManager(original);
        }
    }
}