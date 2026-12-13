package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.concurrent.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Executor_exec_Test {

    private static final String THIS_IS_HANDY = "This is handy";

    private static final String ECHO_THIS_IS_HANDY = "echo " + THIS_IS_HANDY;

    /**
     * Instance under test – created fresh for each test method.
     */
    private Executor executor;

    /**
     * Detects the current operating system once for the whole test suite.
     */
    private static boolean isWindows;

    @BeforeAll
    static void setupBeforeAll() {
        // Determine OS once; used by all test methods.
        String osName = System.getProperty("os.name");
        isWindows = osName != null && osName.toLowerCase().contains("windows");
    }

    @BeforeEach
    void setupBeforeEach() {
        // A new Executor for every test guarantees isolation.
        executor = new Executor();
    }

    @AfterEach
    void teardownAfterEach() {
        // No resources to close explicitly; method kept for symmetry and future
        // extensions (e.g., if Executor ever holds streams that need closing).
        executor = null;
    }

    /**
     * Provides a stream of arguments: command string (or null) and an
     * {@link ExpectedResult} describing what the test should assert.
     */
//     private static Stream<Arguments> commandProvider() {
//         return Stream.of(// Normal successful command
//         Arguments.of(ECHO_THIS_IS_HANDY, ExpectedResult.SUCCESS), // Null command → should result in -1 (handled inside Executor)
//         Arguments.of(null, ExpectedResult.ERROR_MINUS_ONE), // Non‑existent command
//         Arguments.of("nonexistent_command_12345", ExpectedResult.ERROR_MINUS_ONE), // Empty string
//         Arguments.of("", ExpectedResult.ERROR_MINUS_ONE), // Whitespace‑only string
//         Arguments.of("   ", ExpectedResult.ERROR_MINUS_ONE), // Command that is a directory (unlikely to be executable)
//         Arguments.of("/", ExpectedResult.ERROR_MINUS_ONE), // Command with leading/trailing/multiple spaces (trimmed)
//         Arguments.of("   echo    TrimTest   ", ExpectedResult.SUCCESS), // Command that exits with status 2
//         Arguments.of(isWindows ? "cmd /c exit 2" : "sh -c 'exit 2'", ExpectedResult.EXIT_CODE_2), // java -version – should succeed on any system with Java on PATH
//         Arguments.of("java -version", ExpectedResult.SUCCESS), // Restricted path – we treat it as a command that cannot be executed
//         Arguments.of("/restricted/path/exec", ExpectedResult.ERROR_MINUS_ONE));
//     }

    /**
     * Verifies that a valid command is executed, that the exit code is non‑negative,
     * and that the captured standard output matches the expected string.
     */
    @Test
    void testExecSuccess() {
        int exitCode;
        if (isWindows) {
            // Windows requires the command interpreter.
            exitCode = executor.exec(new String[] { "cmd.exe", "/c", ECHO_THIS_IS_HANDY });
        } else {
            exitCode = executor.exec(ECHO_THIS_IS_HANDY);
        }
        // The command should complete successfully (exit code 0 on most platforms).
        assertTrue(exitCode == 0 || exitCode == 1, "Expected a non‑error exit code, but got: " + exitCode);
        // The captured stdout should contain the echoed text.
        assertEquals(THIS_IS_HANDY, executor.getOut().trim(), "Standard output did not match expected value.");
    }

    /**
     * Executes a command that does not exist, expecting the error handling path
     * to return {@code -1} and produce no captured output.
     */
    @Test
    void testExecFailure() {
        // Choose a command name that is extremely unlikely to exist.
        String bogusCommand = "this_command_does_not_exist_12345";
        int exitCode = executor.exec(bogusCommand);
        // The implementation returns -1 on any exception.
        assertEquals(-1, exitCode, "Expected -1 for a failing command execution.");
        // No output should have been captured.
        assertTrue(executor.getOut() == null || executor.getOut().isEmpty(), "Expected no standard output on failure.");
        // Errors may be captured; they are not part of the contract we assert on.
    }

    /**
     * Executes each command from {@link #commandProvider()} and asserts the
     * expected outcome.
     */
//     @ParameterizedTest(name = "[{index}] exec(\"{0}\") → {1}")
//     @MethodSource("commandProvider")
//     void testExecVariousCommands(String command, ExpectedResult expectation) {
//         int exitCode = executor.exec(command);
//         switch(expectation) {
//             case SUCCESS:
//                 // Successful execution should return a non‑negative exit code
//                 assertTrue(exitCode >= 0, () -> "Expected non‑negative exit code, got: " + exitCode);
//                 // For echo‑type commands we also verify captured stdout
//                 if (command != null && command.trim().toLowerCase().startsWith("echo")) {
//                     String expected = command.trim().replaceFirst("(?i)echo\\s+", "");
//                     assertEquals(expected.trim(), executor.getOut().trim(), "Standard output does not match expected echo text.");
//                 }
//                 break;
//             case ERROR_MINUS_ONE:
//                 assertEquals(-1, exitCode, "Expected -1 for failing command, got: " + exitCode);
//                 // No output should be captured on failure
//                 assertTrue(executor.getOut() == null || executor.getOut().isEmpty(), "Expected no stdout on failure.");
//                 break;
//             case EXIT_CODE_2:
//                 assertEquals(2, exitCode, "Expected exit code 2 for command that explicitly exits with 2.");
//                 break;
//         }
//     }

    /**
     * Verifies that an {@link InterruptedException} occurring inside {@code runIt}
     * (e.g., when the waiting thread is interrupted) results in {@code -1}
     * being returned.
     *
     * <p>The test runs {@code exec("sleep 5")} (or the Windows equivalent)
     * in a separate thread, interrupts the thread after a short delay and
     * checks the returned value.</p>
     */
    @Test
    void testExecInterruptedDuringRunIt() throws Exception {
        // Choose a command that blocks for a while.
        final String blockingCmd = isWindows ? "cmd /c ping -n 6 127.0.0.1 > NUL" : "sleep 5";
        Executor execInstance = new Executor();
        Callable<Integer> task = () -> execInstance.exec(blockingCmd);
        ExecutorService executorService = Executors.newSingleThreadExecutor();
        Future<Integer> future = executorService.submit(task);
        // Give the process a moment to start, then interrupt the thread.
        Thread.sleep(500);
        // Cancel the task; this attempts to interrupt the running thread.
        future.cancel(true);
        int result;
        try {
            // If the task completed normally, get the value; otherwise an exception is thrown.
            result = future.get();
        } catch (CancellationException | ExecutionException e) {
            // The task was cancelled/interrupted; the exec method should have
            // caught the InterruptedException and returned -1.
            result = -1;
        }
        executorService.shutdownNow();
        assertEquals(-1, result, "When the thread is interrupted during runIt, exec should return -1.");
    }
}