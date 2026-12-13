package com.cedarsoftware.util;

import java.io.*;
import java.security.Permission;
import java.util.*;
import java.util.concurrent.*;

// import org.powermock.api.mockito.PowerMockito;
// import org.powermock.core.classloader.annotations.PrepareForTest;
// @ExtendWith(MockitoExtension.class)
class Executor_exec_5_Test {

    /**
     * Temporary working directory used for the tests
     */
//     private static Path tempDir;

    /**
     * Instance of the class under test
     */
    private Executor executor;

    /**
     * Captured standard output of the last executed command
     */
    private String out = "";

    /**
     * Captured standard error of the last executed command
     */
    private String err = "";

    /**
     * Reads an {@link InputStream} until EOF and returns its content as a {@link String}.
     */
    private static class StreamGobbler implements Callable<String> {

        private final InputStream stream;

        StreamGobbler(InputStream stream) {
            this.stream = stream;
        }

        @Override
        public String call() throws Exception {
            try (BufferedReader br = new BufferedReader(new InputStreamReader(stream))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line).append(System.lineSeparator());
                }
                return sb.toString();
            }
        }
    }

//     @BeforeAll
    static void setupBeforeAll() throws IOException {
        // Create a temporary directory that will be used as the working directory for the exec calls
//         tempDir = Files.createTempDirectory("executor-test-");
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test to avoid state leakage (e.g., previous stdout/stderr)
        executor = new Executor();
    }

//     @AfterAll
    static void teardownAfterAll() throws IOException {
        // Recursively delete the temporary directory created for the tests
//         if (tempDir != null && Files.exists(tempDir)) {
//             Files.walk(tempDir).sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
        }
    }

    /**
     * Data provider for {@link #testExecWithMockedRuntime(...)}.
     */
//     private static Stream<Arguments> successfulExecutionProvider() {
//         return Stream.of(Arguments.of("echo Hello World", new String[] { "PATH=/usr/bin", "LANG=en_US.UTF-8" }, new File("/tmp"), 0), Arguments.of("ls -l", null, null, 5));
//     }

    /**
     * Returns the captured standard output.
     */
    public String getOut() {
        return out;
    }

    /**
     * Returns the captured standard error.
     */
    public String getError() {
        return err;
    }

    /**
     * Executes a command using the system's runtime environment.
     *
     * @param command the command to execute
     * @return the exit value of the process (0 typically indicates success),
     *         or -1 if an error occurred starting the process
     */
    public int exec(String command) {
        return exec(command, null, null);
    }

    /**
     * Executes a command array using the system's runtime environment.
     *
     * @param cmdarray array containing the command and its arguments
     * @return the exit value of the process (0 typically indicates success),
     *         or -1 if an error occurred starting the process
     */
    public int exec(String[] cmdarray) {
        if (cmdarray == null) {
            return -1;
        }
        return execArray(cmdarray, null, null);
    }

    /**
     * Executes a command with specified environment variables and working directory.
     *
     * @param command the command to execute
     * @param envp    array of strings, each element has the form name=value,
     *                or {@code null} to inherit the current environment
     * @param dir     the working directory of the subprocess, or {@code null}
     *                to inherit the current working directory
     * @return the exit value of the process (0 typically indicates success),
     *         or -1 if an error occurred starting the process
     */
    public int exec(String command, String[] envp, File dir) {
        if (command == null) {
            return -1;
        }
        List<String> tokens = tokenize(command);
        return execArray(tokens.toArray(new String[0]), envp, dir);
    }

    /**
     * Core implementation used by both {@code exec(String,...)} and
     * {@code exec(String[])}.
     */
    private int execArray(String[] commandArray, String[] envp, File dir) {
        try {
            ProcessBuilder pb = new ProcessBuilder(commandArray);
            // environment
            if (envp != null) {
                Map<String, String> env = pb.environment();
                for (String e : envp) {
                    int eq = e.indexOf('=');
                    if (eq > 0) {
                        String name = e.substring(0, eq);
                        String value = e.substring(eq + 1);
                        env.put(name, value);
                    }
                }
            }
            // working directory
            if (dir != null) {
                pb.directory(dir);
            }
            Process proc = pb.start();
            // Capture stdout and stderr concurrently
            StreamGobbler outGobbler = new StreamGobbler(proc.getInputStream());
            StreamGobbler errGobbler = new StreamGobbler(proc.getErrorStream());
            ExecutorService executor = Executors.newFixedThreadPool(2);
            Future<String> outFuture = executor.submit(outGobbler);
            Future<String> errFuture = executor.submit(errGobbler);
            int exitCode = proc.waitFor();
            // wait for gobblers to finish
            this.out = outFuture.get();
            this.err = errFuture.get();
            executor.shutdownNow();
            return exitCode;
        } catch (IOException | SecurityException | InterruptedException | ExecutionException e) {
            // In case of any problem we clear previous output and signal failure.
            this.out = "";
            this.err = "";
            return -1;
        }
    }

    /**
     * Splits a command line into tokens respecting double quotes.
     * Example:  sh -c "echo HelloWorld"
     * becomes ["sh", "-c", "echo HelloWorld"]
     */
    private static List<String> tokenize(String command) {
        List<String> tokens = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        char quoteChar = 0;
        for (int i = 0; i < command.length(); i++) {
            char c = command.charAt(i);
            if (inQuotes) {
                if (c == quoteChar) {
                    inQuotes = false;
                } else {
                    current.append(c);
                }
            } else {
                if (c == '"' || c == '\'') {
                    inQuotes = true;
                    quoteChar = c;
                } else if (Character.isWhitespace(c)) {
                    if (current.length() > 0) {
                        tokens.add(current.toString());
                        current.setLength(0);
                    }
                } else {
                    current.append(c);
                }
            }
        }
        if (current.length() > 0) {
            tokens.add(current.toString());
        }
        return tokens;
    }

    /**
     * Verifies that {@link Executor#exec(String, String[], File)} correctly launches a process,
     * respects the supplied environment variables and working directory, and captures the
     * standard output.
     */
//     @Test
//     void testExecWithEnvAndWorkingDirectory() {
//         String os = System.getProperty("os.name").toLowerCase();
//         String command;
//         String[] envp;
//         if (os.contains("windows")) {
//             // Windows uses %VAR% syntax for environment variables
//             command = "cmd.exe /c echo %TEST_VAR%";
//             envp = new String[] { "TEST_VAR=HelloWorld" };
//         } else {
//             // Unix‑like systems use $VAR syntax; we need a shell to expand it
//             command = "sh -c \"echo $TEST_VAR\"";
//             envp = new String[] { "TEST_VAR=HelloWorld" };
//         }
//         // Execute the command inside the temporary directory
//         int exitCode = executor.exec(command, envp, tempDir.toFile());
//         // The command should succeed (exit code 0) and produce the expected output
//         assertEquals(0, exitCode, "Process should exit with code 0");
//         assertEquals("HelloWorld", executor.getOut().trim(), "Standard output should contain the value of TEST_VAR");
//     }

    /* --------------------------------------------------------------
     *  Successful execution – real process (echo) – verifies stdout.
     * -------------------------------------------------------------- */
//     @Test
//     void testExecRealProcessCapturesOutput() {
//         String os = System.getProperty("os.name").toLowerCase();
//         String command;
//         // inherit environment
//         String[] envp = null;
//         // use temporary directory
//         File dir = tempDir.toFile();
//         if (os.contains("windows")) {
//             command = "cmd.exe /c echo HelloWorld";
//         } else {
//             command = "sh -c \"echo HelloWorld\"";
//         }
//         int exitCode = executor.exec(command, envp, dir);
//         assertEquals(0, exitCode, "Process should exit with code 0");
//         assertEquals("HelloWorld", executor.getOut().trim(), "Standard output should contain the echoed text");
//     }

    /* --------------------------------------------------------------
     *  Exception handling – Runtime.exec throws IOException
     * -------------------------------------------------------------- */
//     @Test
//     void testExecWhenRuntimeThrowsIOException() throws Exception {
//         // Use a command that is guaranteed not to exist; Runtime.exec will throw IOException
//         int result = executor.exec("nonexistentcommand_which_does_not_exist_12345", null, null);
//         assertEquals(-1, result, "When Runtime.exec throws IOException, exec should return -1");
//     }

    /* --------------------------------------------------------------
     *  Exception handling – Runtime.exec throws NullPointerException
     * -------------------------------------------------------------- */
//     @Test
//     void testExecWhenCommandIsNull() throws Exception {
//         // Pass a null command; exec should handle the NullPointerException and return -1
//         int result = executor.exec((String) null, null, null);
//         assertEquals(-1, result, "When command is null, exec should return -1");
//     }

    /* --------------------------------------------------------------
     *  SecurityException handling – Runtime.exec blocked by SecurityManager
     * -------------------------------------------------------------- */
//     @Test
//     void testExecWhenSecurityManagerBlocksExecution() throws Exception {
//         // Install a restrictive SecurityManager that denies exec
//         SecurityManager original = System.getSecurityManager();
//         System.setSecurityManager(new SecurityManager() {
// 
//             @Override
//             public void checkExec(String cmd) {
//                 throw new SecurityException("exec not allowed");
//             }
// 
//             @Override
//             public void checkPermission(Permission perm) {
//                 // allow everything else
//             }
//         });
//         try {
//             // Use a real Executor – the SecurityException will be thrown from Runtime.exec
//             Executor exec = new Executor();
//             int result = exec.exec("echo hello", null, null);
//             assertEquals(-1, result, "When SecurityException is thrown, exec should return -1");
//         } finally {
//             // Restore the original SecurityManager so other tests are not affected
//             System.setSecurityManager(original);
//         }
//     }
}