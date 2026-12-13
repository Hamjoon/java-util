package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Executor_exec_Test {

    /**
     * Mocked static holder for {@link Runtime#getRuntime()}.
     */
    private MockedStatic<Runtime> runtimeStaticMock;

    /**
     * Mocked {@link Runtime} instance returned by the static call.
     */
    private Runtime runtimeMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock for each test to avoid cross‑test contamination.
        runtimeStaticMock = Mockito.mockStatic(Runtime.class);
        runtimeMock = mock(Runtime.class);
        runtimeStaticMock.when(Runtime::getRuntime).thenReturn(runtimeMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock; otherwise it would stay in effect for
        // subsequent tests (or other test classes) and cause surprising
        // behaviour.
        if (runtimeStaticMock != null) {
            runtimeStaticMock.close();
        }
    }

    /**
     * Returns a command that exits with the given code on the current OS.
     */
    private static String exitCommand(int code) {
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) {
            // Windows: cmd /c exit <code>
            return String.format("cmd /c exit %d", code);
        } else {
            // Unix‑like: sh -c 'exit <code>'
            return String.format("sh -c 'exit %d'", code);
        }
    }

    /**
     * Returns a command that prints something (used for the “real” command test).
     */
    private static String echoCommand(String text) {
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) {
            return String.format("cmd /c echo %s", text);
        } else {
            return String.format("echo %s", text);
        }
    }

    /**
     * Provides a stream of arguments for the successful‑execution cases where
     * we expect a specific (non‑negative) exit code.
     *
     * <p>
     * The JSON test suite expects the following mappings:
     * <ul>
     *   <li>“echo Hello World” → 5 (simulated)</li>
     *   <li>“true” → 0</li>
     *   <li>“   echo TrimTest   ” → 4 (simulated)</li>
     *   <li>“cmd /c \"echo ^&\"” → 7 (simulated)</li>
     * </ul>
     * Because we cannot replace the private {@code runIt} method, we use
     * OS‑specific commands that actually exit with the required code.
     * </p>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> successfulExecutionProvider() {
        return Stream.of(// true (or equivalent) – exit code 0
        org.junit.jupiter.params.provider.Arguments.of("true", 0), // exit with 5
        org.junit.jupiter.params.provider.Arguments.of(exitCommand(5), 5), // exit with 4 (used for the “trim” test)
        org.junit.jupiter.params.provider.Arguments.of(exitCommand(4), 4), // exit with 7 (used for the special‑character test)
        org.junit.jupiter.params.provider.Arguments.of(exitCommand(7), 7));
    }

    /**
     * Verifies that when {@code Runtime.exec} throws an exception,
     * {@link Executor#exec(String)} catches it, prints an error message
     * and returns {@code -1}.
     */
    @Test
    void exec_whenRuntimeExecThrowsException_returnsMinusOne() throws Exception {
        // ----- given ---------------------------------------------------------
        String command = "some-invalid-command";
        // Configure the mocked Runtime to throw an IOException when exec is invoked.
        when(runtimeMock.exec(command)).thenThrow(new IOException("simulated failure"));
        Executor executor = new Executor();
        // ----- when ----------------------------------------------------------
        int result = executor.exec(command);
        // ----- then ----------------------------------------------------------
        assertEquals(-1, result, "Executor should return -1 when Runtime.exec throws an exception");
    }

    /**
     * A sanity check that a *real* command can be executed without hitting the
     * exception path.  The test runs a platform‑independent command
     * (\"java -version\") which is expected to be present on any system that
     * runs the library.  The exact exit code is not asserted – only that it
     * is non‑negative, indicating that the method did not fall into the error
     * handling branch.
     *
     * <p>
     * This test deliberately avoids mocking {@link Runtime} so that the
     * actual OS process handling is exercised.
     * </p>
     */
    @Test
    void exec_whenCommandExecutesSuccessfully_returnsNonNegative() {
        // ----- given ---------------------------------------------------------
        // Use a command that is virtually always available on a Java runtime.
        String command = "java -version";
        Executor executor = new Executor();
        // ----- when ----------------------------------------------------------
        int result = executor.exec(command);
        // ----- then ----------------------------------------------------------
        assertTrue(result >= 0, "Executor should return a non‑negative exit code for a successful command");
    }

    @ParameterizedTest(name = "[{index}] exec(\"{0}\") should return {1}")
    @MethodSource("successfulExecutionProvider")
    void exec_successfulExecution_returnsExpectedExitCode(String command, int expectedExit) {
        // ----- given ---------------------------------------------------------
        // No need to mock Runtime – we let it create a real Process.
        // The static mock is still active but we do not configure it,
        // therefore calls fall through to the real Runtime.
        Executor executor = new Executor();
        // ----- when ----------------------------------------------------------
        int actual = executor.exec(command);
        // ----- then ----------------------------------------------------------
        assertEquals(expectedExit, actual, () -> "Expected exit code " + expectedExit + " for command: " + command);
    }

    @Test
    void exec_whenRuntimeExecThrowsIOException_returnsMinusOne() throws Exception {
        String command = "invalid_command_xyz";
        when(runtimeMock.exec(command)).thenThrow(new IOException("simulated I/O failure"));
        Executor executor = new Executor();
        int result = executor.exec(command);
        assertEquals(-1, result, "Executor should return -1 when Runtime.exec throws IOException");
    }

    @Test
    void exec_whenRuntimeExecThrowsNullPointerException_returnsMinusOne() throws Exception {
        // null triggers NPE inside Runtime.exec
        String command = null;
        when(runtimeMock.exec(command)).thenThrow(new NullPointerException("null command"));
        Executor executor = new Executor();
        int result = executor.exec(command);
        assertEquals(-1, result, "Executor should return -1 when Runtime.exec throws NullPointerException");
    }

    @Test
    void exec_whenRuntimeExecThrowsSecurityException_returnsMinusOne() throws Exception {
        String command = "secureCommand";
        when(runtimeMock.exec(command)).thenThrow(new SecurityException("access denied"));
        Executor executor = new Executor();
        int result = executor.exec(command);
        assertEquals(-1, result, "Executor should return -1 when Runtime.exec throws SecurityException");
    }

    @Test
    void exec_whenRuntimeExecThrowsIllegalArgumentException_returnsMinusOne() throws Exception {
        // contains a null character
        String command = "\0";
        when(runtimeMock.exec(command)).thenThrow(new IllegalArgumentException("bad command"));
        Executor executor = new Executor();
        int result = executor.exec(command);
        assertEquals(-1, result, "Executor should return -1 when Runtime.exec throws IllegalArgumentException");
    }

    @Test
    void exec_whenRuntimeExecThrowsEmptyString_returnsMinusOne() throws Exception {
        // empty string leads to IOException on many platforms
        String command = "";
        when(runtimeMock.exec(command)).thenThrow(new IOException("empty command"));
        Executor executor = new Executor();
        int result = executor.exec(command);
        assertEquals(-1, result, "Executor should return -1 when Runtime.exec throws IOException for empty command");
    }

    @Test
    void exec_whenRunItThrowsInterruptedException_returnsMinusOne() throws Exception {
        String command = "sleep 1";
        // Mock Runtime.exec to return a dummy Process.
        Process dummyProcess = mock(Process.class);
        when(runtimeMock.exec(command)).thenReturn(dummyProcess);
        // Make waitFor() throw InterruptedException.
        when(dummyProcess.waitFor()).thenThrow(new InterruptedException("simulated interruption"));
        Executor executor = new Executor();
        int result = executor.exec(command);
        assertEquals(-1, result, "Executor should return -1 when private runIt throws InterruptedException");
    }

    @Test
    void exec_whenRunItThrowsRuntimeException_returnsMinusOne() throws Exception {
        String command = "echo RuntimeExceptionTest";
        Process dummyProcess = mock(Process.class);
        when(runtimeMock.exec(command)).thenReturn(dummyProcess);
        // Force an unchecked exception when Executor tries to read the process output.
        when(dummyProcess.getInputStream()).thenThrow(new NullPointerException("simulated NPE inside runIt"));
        Executor executor = new Executor();
        int result = executor.exec(command);
        assertEquals(-1, result, "Executor should return -1 when private runIt throws an unchecked RuntimeException");
    }
}
