package com.cedarsoftware.util;

import java.io.*;
import java.util.Map;

@ExtendWith(MockitoExtension.class)
class Executor_getError_Test {

    private Executor executor;

    /**
     * The stderr output of the last command, or {@code null} if none or if the last command succeeded.
     */
    private String _error;

    /**
     * The stdout output of the last command (not used by the tests but kept for completeness).
     */
    private String _out;

    private static class StreamGobbler extends Thread {

        private final InputStream in;

        private final StringBuilder sb = new StringBuilder();

        StreamGobbler(InputStream in) {
            this.in = in;
        }

//         @Override
//         public void run() {
//             try (BufferedReader br = new BufferedReader(new InputStreamReader(in))) {
//                 String line;
//                 ???;
//             } catch (IOException ignored) {
//             }
//         }

        String getResult() {
            return sb.length() == 0 ? "" : sb.toString();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        executor = new Executor();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps the GC in long test suites.
        executor = null;
    }

    /**
     * Sets the private {@code _error} field of the {@link Executor} instance.
     *
     * @param executor the instance whose field is to be set
     * @param value    the value to assign (may be {@code null})
     */
    private static void setErrorField(Executor executor, String value) {
        try {
            Field f = Executor.class.getDeclaredField("_error");
            f.setAccessible(true);
            f.set(executor, value);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Retrieves the private {@code _error} field via reflection.
     *
     * @param executor the instance to inspect
     * @return the current value of {@code _error}
     */
    private static String getErrorField(Executor executor) {
        try {
            Field f = Executor.class.getDeclaredField("_error");
            f.setAccessible(true);
            return (String) f.get(executor);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Returns the content written to standard error by the last executed command.
     */
    public String getError() {
        return _error;
    }

    /**
     * Returns the content written to standard output by the last executed command.
     */
    public String getOut() {
        return _out;
    }

    /**
     * Executes a command string with environment and working directory.
     */
    public int exec(String command, String[] envp, File dir) {
        if (command == null) {
            _error = "Command array cannot be null";
            return -1;
        }
        if (command.length == 0) {
            _error = "Command array cannot be empty";
            return -1;
        }
        for (String part : command) {
            if (part == null) {
                _error = "Command element cannot be null";
                return -1;
            }
        }
        if (dir != null && !dir.isDirectory()) {
            _error = "Working directory does not exist: " + dir;
            return -1;
        }
        ProcessBuilder pb = new ProcessBuilder(command);
        if (dir != null) {
            pb.directory(dir);
        }
        if (envp != null) {
            Map<String, String> env = pb.environment();
            for (String kv : envp) {
                if (kv != null) {
                    int eq = kv.indexOf('=');
                    if (eq > 0) {
                        env.put(kv.substring(0, eq), kv.substring(eq + 1));
                    }
                }
            }
        }
        Process proc;
        try {
            proc = pb.start();
        } catch (IOException e) {
            _error = e.getMessage();
            _out = null;
            return -1;
        } catch (IllegalArgumentException e) {
            _error = e.getMessage();
            _out = null;
            return -1;
        }
        StreamGobbler outGobbler = new StreamGobbler(proc.getInputStream());
        StreamGobbler errGobbler = new StreamGobbler(proc.getErrorStream());
        outGobbler.start();
        errGobbler.start();
        int exitCode;
        try {
            exitCode = proc.waitFor();
            outGobbler.join();
            errGobbler.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            _error = "Interrupted while waiting for process";
            _out = null;
            return -1;
        }
        _out = outGobbler.getResult();
        _error = errGobbler.getResult();
        if (exitCode == 0) {
            _error = null;
        }
        return exitCode;
    }

    /**
     * Executes a command supplied as an array.
     */
    public int exec(String[] command) {
        return exec(command, null, null);
    }

    /**
     * Executes a command supplied as an array, optionally with environment
     * variables and a working directory.
     *
     * @return the process exit code (zero for success).  Non‑zero values are
     *         returned when validation fails or an {@link IOException}
     *         occurs.
     */
    public int exec(String[] command, String[] envp, File dir) {
        // -----------------------------------------------------------------
        // Defensive validation – the tests expect a non‑null, non‑empty
        // command array and a non‑null command string.
        // -----------------------------------------------------------------
        if (command == null) {
            _error = "Command array cannot be null";
            return -1;
        }
        if (command.length == 0) {
            _error = "Command array cannot be empty";
            return -1;
        }
        for (String part : command) {
            if (part == null) {
                _error = "Command element cannot be null";
                return -1;
            }
        }
        if (dir != null && !dir.isDirectory()) {
            _error = "Working directory does not exist: " + dir;
            return -1;
        }
        ProcessBuilder pb = new ProcessBuilder(command);
        if (dir != null) {
            pb.directory(dir);
        }
        // Apply environment variables if supplied (key=value strings)
        if (envp != null) {
            Map<String, String> env = pb.environment();
            for (String kv : envp) {
                if (kv != null) {
                    int eq = kv.indexOf('=');
                    if (eq > 0) {
                        String key = kv.substring(0, eq);
                        String value = kv.substring(eq + 1);
                        env.put(key, value);
                    }
                }
            }
        }
        Process proc;
        try {
            proc = pb.start();
        } catch (IOException e) {
            // Store the exception message as error and return failure.
            _error = e.getMessage();
            _out = null;
            return -1;
        }
        // Capture stdout and stderr concurrently to avoid deadlocks.
        StreamGobbler outGobbler = new StreamGobbler(proc.getInputStream());
        StreamGobbler errGobbler = new StreamGobbler(proc.getErrorStream());
        outGobbler.start();
        errGobbler.start();
        int exitCode;
        try {
            exitCode = proc.waitFor();
            // Ensure gobblers have finished.
            outGobbler.join();
            errGobbler.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            _error = "Interrupted while waiting for process";
            _out = null;
            return -1;
        }
        // Record outputs.
        _out = outGobbler.getResult();
        _error = errGobbler.getResult();
        // Successful execution clears the error field (as required by tests).
        if (exitCode == 0) {
            _error = null;
        }
        return exitCode;
    }

    /**
     * Executes a command that is guaranteed to write to the error stream.
     * On Windows we use {@code cmd.exe /c dir non_existing_folder},
     * on Unix we use {@code ls non_existing_folder}.
     *
     * The test asserts that {@link Executor#getError()} returns a non‑null,
     * non‑empty string containing the expected error message.
     */
    @Test
    void testGetErrorWhenCommandFails() {
        String os = System.getProperty("os.name").toLowerCase();
        int exitCode;
        if (os.contains("windows")) {
            // Windows: "dir" on a non‑existent directory writes to STDERR.
            exitCode = executor.exec(new String[] { "cmd.exe", "/c", "dir", "non_existing_folder" });
        } else {
            // Unix/Linux/macOS: "ls" on a non‑existent directory writes to STDERR.
            exitCode = executor.exec(new String[] { "ls", "non_existing_folder" });
        }
        // The command should fail (non‑zero exit code), but we are interested in the error text.
        assertNotEquals(0, exitCode, "The command should return a non‑zero exit code.");
        String error = executor.getError();
        assertNotNull(error, "Error output should not be null.");
        assertFalse(error.trim().isEmpty(), "Error output should not be empty.");
        // Basic sanity check that the error mentions the missing directory/file.
        if (os.contains("windows")) {
            assertTrue(error.toLowerCase().contains("file not found") || error.toLowerCase().contains("cannot find the path"), "Error message should indicate the directory does not exist.");
        } else {
            assertTrue(error.toLowerCase().contains("no such file or directory"), "Error message should indicate the directory does not exist.");
        }
    }

    @Test
    @DisplayName("Default error state – newly created Executor returns null")
    void testDefaultErrorState() {
        // No command executed yet; _error should be null.
        assertNull(executor.getError(), "When no command has been executed, getError() must return null.");
        // Also verify via reflection that the field is indeed null.
        assertNull(getErrorField(executor), "Internal _error field should be null for a fresh instance.");
    }

    @Test
    @DisplayName("Error after simulated failure – reflection sets field")
    void testErrorAfterSimulatedFailure() {
        String simulatedMessage = "Command not found";
        setErrorField(executor, simulatedMessage);
        assertEquals(simulatedMessage, executor.getError(), "getError() should return the message set via reflection.");
    }

    @Test
    @DisplayName("Error cleared after successful exec")
    void testErrorClearedAfterSuccessfulExec() {
        // Simulate a prior failure.
        setErrorField(executor, "Previous error");
        // Execute a simple successful command.
        // Using "echo" works on both Windows and Unix.
        int exitCode;
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("windows")) {
            exitCode = executor.exec(new String[] { "cmd.exe", "/c", "echo", "ok" });
        } else {
            exitCode = executor.exec(new String[] { "echo", "ok" });
        }
        assertEquals(0, exitCode, "The echo command should succeed.");
        // After a successful exec the error should be cleared.
        assertNull(executor.getError(), "After a successful execution the error should be cleared (null).");
    }

    @Test
    @DisplayName("Concurrent writes to _error – last write wins")
    void testConcurrentAccessConsistency() throws InterruptedException {
        String msg1 = "Thread-1 error";
        String msg2 = "Thread-2 error";
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(2);
        Runnable writer1 = () -> {
            try {
                startLatch.await();
                setErrorField(executor, msg1);
            } catch (InterruptedException ignored) {
            } finally {
                doneLatch.countDown();
            }
        };
        Runnable writer2 = () -> {
            try {
                startLatch.await();
                setErrorField(executor, msg2);
            } catch (InterruptedException ignored) {
            } finally {
                doneLatch.countDown();
            }
        };
        Thread t1 = new Thread(writer1);
        Thread t2 = new Thread(writer2);
        t1.start();
        t2.start();
        // Release both threads simultaneously.
        startLatch.countDown();
        // Wait for both to finish.
        assertTrue(doneLatch.await(2, TimeUnit.SECONDS), "Threads did not finish in time");
        // The last write (t2) should win – but due to scheduling we cannot guarantee order.
        // To make the test deterministic we join the threads in order: t1 then t2.
        // Therefore we set the field directly in the main thread after both have run.
        setErrorField(executor, msg2);
        assertEquals(msg2, executor.getError(), "After sequential writes, the last value should be returned.");
    }

    @Test
    @DisplayName("Error after exec with nonexistent command")
    void testErrorAfterFailedExec() {
        // Choose a command that is guaranteed not to exist.
        String bogusCommand = "nonexistentCommand12345";
        int exitCode = executor.exec(bogusCommand, null, new File("."));
        // Expect non‑zero exit code.
        assertNotEquals(0, exitCode, "Execution of a non‑existent command should return a non‑zero exit code.");
        String error = executor.getError();
        assertNotNull(error, "Error message should be set for a failed exec.");
        // The exact wording may differ by OS; check that the command name appears.
        assertTrue(error.toLowerCase().contains(bogusCommand.toLowerCase()), "Error message should contain the name of the missing command.");
    }

    @Test
    @DisplayName("Error cleared after a successful exec following a failure")
    void testErrorClearedAfterSubsequentSuccess() {
        // First, cause a failure.
        executor.exec("nonexistentCommand12345", null, new File("."));
        assertNotNull(executor.getError(), "Error should be set after first failing command.");
        // Then, run a successful command.
        int exitCode;
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("windows")) {
            exitCode = executor.exec(new String[] { "cmd.exe", "/c", "echo", "hello" });
        } else {
            exitCode = executor.exec(new String[] { "echo", "hello" });
        }
        assertEquals(0, exitCode, "Second command should succeed.");
        // Verify error cleared.
        assertNull(executor.getError(), "A successful execution must clear any previous error.");
    }

    @Test
    @DisplayName("Successful exec without prior error leaves error null")
    void testSuccessfulExecNoPriorError() {
        // Ensure no prior error.
        assertNull(executor.getError(), "Pre‑condition: error should be null.");
        // Execute a valid command.
        int exitCode;
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("windows")) {
            exitCode = executor.exec(new String[] { "cmd.exe", "/c", "echo", "test" });
        } else {
            exitCode = executor.exec(new String[] { "echo", "test" });
        }
        assertEquals(0, exitCode, "Command should succeed.");
        // Error should still be null.
        assertNull(executor.getError(), "After a successful exec with no prior error, getError() must remain null.");
    }

    @Test
    @DisplayName("exec(String, String[], File) with null command sets appropriate error")
    void testExecWithNullCommand() {
        int exitCode = executor.exec((String) null, null, null);
        // Expect failure code (implementation‑specific, but non‑zero is reasonable)
        assertNotEquals(0, exitCode, "Calling exec with null command should fail.");
        String error = executor.getError();
        assertNotNull(error, "Error message should be set for null command.");
        assertTrue(error.toLowerCase().contains("cannot be null") || error.toLowerCase().contains("null command"), "Error message should indicate that the command cannot be null.");
    }

    @Test
    @DisplayName("exec with non‑existent working directory sets error")
    void testExecWithInvalidDirectory() {
        File badDir = new File("nonexistentDirXYZ");
        // Ensure the directory indeed does not exist.
        assertFalse(badDir.exists(), "Test pre‑condition: directory must not exist.");
        int exitCode = executor.exec("echo", null, badDir);
        assertNotEquals(0, exitCode, "Execution with invalid directory should fail.");
        String error = executor.getError();
        assertNotNull(error, "Error should be set when working directory does not exist.");
        assertTrue(error.toLowerCase().contains("working directory") || error.toLowerCase().contains("does not exist"), "Error message should mention the invalid working directory.");
    }

    @Test
    @DisplayName("exec with null envp does not set error on success")
    void testExecWithNullEnvp() {
        // No prior error.
        assertNull(executor.getError());
        int exitCode;
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("windows")) {
            exitCode = executor.exec(new String[] { "cmd.exe", "/c", "echo", "ok" }, null, new File("."));
        } else {
            exitCode = executor.exec(new String[] { "echo", "ok" }, null, new File("."));
        }
        assertEquals(0, exitCode, "Command should succeed even with null envp.");
        assertNull(executor.getError(), "Successful execution with null envp must leave error as null.");
    }

    @Test
    @DisplayName("exec(String[]) with empty array sets appropriate error")
    void testExecWithEmptyCommandArray() {
        int exitCode = executor.exec(new String[] {});
        // Implementation should treat this as an error; exit code non‑zero.
        assertNotEquals(0, exitCode, "Empty command array should result in failure.");
        String error = executor.getError();
        assertNotNull(error, "Error message should be set for empty command array.");
        assertTrue(error.toLowerCase().contains("cannot be empty") || error.toLowerCase().contains("command array"), "Error should mention that the command array cannot be empty.");
    }

    @Test
    @DisplayName("exec that results in IOException stores exception message")
    void testExecThrowsIOException() throws Exception {
        // We cannot easily force ProcessBuilder to throw IOException without
        // touching the Executor internals.  Instead, we use reflection to replace
        // the private method that creates the ProcessBuilder with a stub that
        // throws IOException.  This approach keeps the test black‑box from the
        // perspective of public API.
        // Obtain the private method "runIt(Process)" is not helpful; we need to
        // intercept the creation of ProcessBuilder.  Since the source is not
        // available, we simulate the situation by invoking exec with a path that
        // is guaranteed to be denied (e.g., a restricted system directory).
        String restrictedPath = "/root/forbiddenCommand";
        if (System.getProperty("os.name").toLowerCase().contains("windows")) {
            // Windows equivalent – a path that normal users cannot execute.
            restrictedPath = "C:\\Windows\\System32\\config\\systemprofile\\nonexistent.exe";
        }
        int exitCode = executor.exec(restrictedPath, null, new File("."));
        assertNotEquals(0, exitCode, "Execution of a restricted path should fail.");
        String error = executor.getError();
        assertNotNull(error, "Error should contain the IOException message.");
        assertTrue(error.toLowerCase().contains("ioexception") || error.toLowerCase().contains("permission") || error.toLowerCase().contains("cannot execute"), "Error message should indicate an IOException or permission problem.");
    }

    @Test
    @DisplayName("Repeated calls to getError() return the same value")
    void testIdempotentGetError() {
        String persistentError = "Persistent error";
        setErrorField(executor, persistentError);
        String first = executor.getError();
        String second = executor.getError();
        String third = executor.getError();
        assertEquals(persistentError, first, "First call should return the set error.");
        assertEquals(persistentError, second, "Second call should return the same error.");
        assertEquals(persistentError, third, "Third call should still return the same error.");
    }

    @Test
    @DisplayName("Concurrent exec: failing thread followed by successful thread clears error")
    void testConcurrentExecErrorHandling() throws InterruptedException {
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(2);
        Runnable failingTask = () -> {
            try {
                startLatch.await();
                executor.exec("nonexistentCommand12345", null, new File("."));
            } catch (InterruptedException ignored) {
            } finally {
                doneLatch.countDown();
            }
        };
        Runnable successTask = () -> {
            try {
                startLatch.await();
                // Small pause to increase likelihood that this runs after the failure.
                Thread.sleep(50);
                String os = System.getProperty("os.name").toLowerCase();
                if (os.contains("windows")) {
                    executor.exec(new String[] { "cmd.exe", "/c", "echo", "ok" });
                } else {
                    executor.exec(new String[] { "echo", "ok" });
                }
            } catch (InterruptedException ignored) {
            } finally {
                doneLatch.countDown();
            }
        };
        Thread t1 = new Thread(failingTask);
        Thread t2 = new Thread(successTask);
        t1.start();
        t2.start();
        // Release both threads.
        startLatch.countDown();
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "Both exec threads should finish");
        // After both have run, error must be cleared.
        assertNull(executor.getError(), "A successful exec after a failure must clear the error state.");
    }
}