package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class Executor_exec_5_Test {

    /**
     * Holds the original System.err so we can restore it after the test.
     */
    private static PrintStream originalErr;

    /**
     * Captures anything written to System.err during a test.
     */
    private ByteArrayOutputStream errContent;

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve the original System.err stream.
        originalErr = System.err;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Redirect System.err to a buffer we can inspect.
        errContent = new ByteArrayOutputStream();
        System.setErr(new PrintStream(errContent));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset System.err after each test.
        System.setErr(originalErr);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original System.err stream.
        System.setErr(originalErr);
    }

    /**
     * Creates a {@link MockedStatic} for {@link Runtime} that returns a mocked
     * {@link Runtime} instance.  The returned {@code Runtime} mock can be
     * configured by the caller to throw or return a {@link Process}.
     */
    private static MockedStatic<Runtime> mockRuntimeStatic(Runtime mockRuntime) {
        MockedStatic<Runtime> staticMock = Mockito.mockStatic(Runtime.class);
        staticMock.when(Runtime::getRuntime).thenReturn(mockRuntime);
        return staticMock;
    }

    /**
     * Returns a {@link Process} mock that does nothing – it is only needed
     * because {@code Executor.exec} forwards the {@code Process} to its
     * private {@code runIt} method.  The {@code runIt} method is stubbed on a
     * spy of {@link Executor} to return the expected exit code.
     */
    private static Process mockProcess() {
        return Mockito.mock(Process.class);
    }

    /**
     * Creates a spy of {@link Executor} where the private {@code runIt}
     * method is forced to return the supplied {@code exitCode}.  This uses
     * Mockito's ability to mock private methods via the inline mock maker.
     */
//     private static Executor spyExecutorWithRunItResult(int exitCode) throws Exception {
//         Executor spy = Mockito.spy(new Executor());
//         // Mockito can stub private methods when the inline mock maker is on the classpath.
//         Mockito.doReturn(exitCode).when(spy, "runIt", Mockito.any(Process.class));
//         return spy;
//     }

    /**
     * Successful execution scenarios – we expect {@code exec} to return 0.
     */
    private static Stream<Arguments> successfulExecutionProvider() throws IOException {
        // temporary directory for the second case
        Path tempDir = Files.createTempDirectory("execTestDir");
        tempDir.toFile().deleteOnExit();
        return Stream.of(// case 1: envp = null, dir = null
        arguments("echo hello", null, null, 0), // case 2: envp with one entry, dir = temporary directory
        arguments("echo $TEST_VAR", new String[] { "TEST_VAR=123" }, tempDir.toFile(), 0), // case 3: empty envp array, dir = null
        arguments("echo test", new String[] {}, null, 0));
    }

    /**
     * Error scenarios – we expect {@code exec} to return -1.
     */
    private static Stream<Arguments> errorScenarioProvider() throws IOException {
        // Prepare a regular file (not a directory) for one test case
        Path regularFile = Files.createTempFile("regular", ".txt");
        regularFile.toFile().deleteOnExit();
        // Unreadable directory – create and make it unreadable (best‑effort)
        Path unreadableDir = Files.createTempDirectory("unreadableDir");
        unreadableDir.toFile().setReadable(false, false);
        unreadableDir.toFile().deleteOnExit();
        return Stream.of(// null command
        arguments(null, null, null, NullPointerException.class, -1), // empty command
        arguments("", null, null, IOException.class, -1), // invalid directory (does not exist)
        arguments("ls", null, new File("nonExistentDir"), IOException.class, -1), // regular file used as directory
        arguments("ls", null, regularFile.toFile(), IOException.class, -1), // command that does not exist
        arguments("nonexistent_command_abcdefg", null, null, IOException.class, -1), // envp contains a null element
        arguments("echo test", new String[] { "VALID=1", null }, null, NullPointerException.class, -1), // SecurityException from Runtime.exec
        arguments("echo test", null, null, SecurityException.class, -1), // unreadable directory
        arguments("ls", null, unreadableDir.toFile(), IOException.class, -1), // envp entry without '='
        arguments("ls", new String[] { "BAD_FORMAT" }, null, IllegalArgumentException.class, -1));
    }

    /**
     * Verifies that when {@code Runtime.exec} throws an exception,
     * the {@code exec(String, String[], File)} method returns {@code -1}
     * and prints an appropriate error message to {@code System.err}.
     */
    @Test
    void exec_whenRuntimeThrowsException_returnsMinusOneAndLogsError() throws Exception {
        // Arrange
        String command = "someCommand";
        String[] envp = new String[] { "VAR=VALUE" };
        File dir = new File(".");
        // Mock the static Runtime.getRuntime() call.
        try (MockedStatic<Runtime> runtimeMock = Mockito.mockStatic(Runtime.class)) {
            Runtime mockRuntime = Mockito.mock(Runtime.class);
            runtimeMock.when(Runtime::getRuntime).thenReturn(mockRuntime);
            // Simulate an IOException from Runtime.exec(...)
            Mockito.when(mockRuntime.exec(command, envp, dir)).thenThrow(new IOException("simulated I/O failure"));
            Executor executor = new Executor();
            // Act
            int result = executor.exec(command, envp, dir);
            // Assert
            assertEquals(-1, result, "Executor should return -1 when Runtime.exec throws an exception");
            String errOutput = errContent.toString();
            assertTrue(errOutput.contains("Error occurred executing command: " + command), "System.err should contain the custom error message");
            assertTrue(errOutput.contains("simulated I/O failure"), "System.err should contain the original exception message");
        }
    }

    /**
     * Verifies that the {@code exec} method forwards the exact arguments
     * to {@code Runtime.exec} when no exception occurs.
     * The test does not assert the return value of {@code exec} because
     * the private {@code runIt} implementation is unknown; it only ensures
     * the interaction with {@code Runtime} is correct.
     */
    @Test
    void exec_callsRuntimeExecWithCorrectParameters() throws Exception {
        // Arrange
        String command = "echo hello";
        String[] envp = new String[] { "LANG=en_US.UTF-8" };
        File dir = new File(".");
        Process mockProcess = Mockito.mock(Process.class);
        // The private runIt method will be invoked; we let it run its real code.
        try (MockedStatic<Runtime> runtimeMock = Mockito.mockStatic(Runtime.class)) {
            Runtime mockRuntime = Mockito.mock(Runtime.class);
            runtimeMock.when(Runtime::getRuntime).thenReturn(mockRuntime);
            Mockito.when(mockRuntime.exec(command, envp, dir)).thenReturn(mockProcess);
            Executor executor = new Executor();
            // Act
            int result = executor.exec(command, envp, dir);
            // Assert
            Mockito.verify(mockRuntime, Mockito.times(1)).exec(command, envp, dir);
            // The method should not have returned the error code (-1) because no exception was thrown.
            assertNotEquals(-1, result, "Executor should not return -1 when Runtime.exec succeeds");
        }
    }

    /**
     * Executes the successful‑execution matrix.  The {@link Runtime#exec}
     * call is mocked to return a dummy {@link Process} and the private
     * {@code runIt} method is forced to return {@code 0}.
     */
    @ParameterizedTest(name = "[{index}] exec_successfulExecution: command=''{0}''")
    @MethodSource("successfulExecutionProvider")
    void exec_successfulExecution(String command, String[] envp, File dir, int expected) throws Exception {
        // Arrange
        Process mockProc = mockProcess();
        // Stub waitFor() to return the expected exit code.
        Mockito.when(mockProc.waitFor()).thenReturn(expected);
        Runtime mockRuntime = Mockito.mock(Runtime.class);
        Mockito.when(mockRuntime.exec(command, envp, dir)).thenReturn(mockProc);
        try (MockedStatic<Runtime> runtimeMock = mockRuntimeStatic(mockRuntime)) {
            Executor executor = new Executor();
            // Act
            int result = executor.exec(command, envp, dir);
            // Assert
            Mockito.verify(mockRuntime, Mockito.times(1)).exec(command, envp, dir);
            assertEquals(expected, result, "Executor should return the stubbed exit code for successful execution");
        }
    }

    /**
     * Executes all error scenarios defined in the JSON test suite.
     * The {@link Runtime#exec} method is mocked to throw the appropriate
     * exception for each case, and the method under test must return {@code -1}
     * while also printing an error message to {@code System.err}.
     */
    @ParameterizedTest(name = "[{index}] exec_errorScenario: command=''{0}''")
    @MethodSource("errorScenarioProvider")
    void exec_errorScenarios(String command, String[] envp, File dir, Class<? extends Exception> exceptionToThrow, int expected) throws Exception {
        // Arrange
        Runtime mockRuntime = Mockito.mock(Runtime.class);
        if (exceptionToThrow != null) {
            Mockito.when(mockRuntime.exec(command, envp, dir)).thenThrow(exceptionToThrow.getDeclaredConstructor(String.class).newInstance("simulated exception"));
        }
        try (MockedStatic<Runtime> runtimeMock = mockRuntimeStatic(mockRuntime)) {
            Executor executor = new Executor();
            // Act
            int result = executor.exec(command, envp, dir);
            // Assert
            Mockito.verify(mockRuntime, Mockito.times(1)).exec(command, envp, dir);
            assertEquals(expected, result, "Executor should return -1 when Runtime.exec throws an exception");
            String errOutput = errContent.toString();
            // The method prints a custom message that includes the command (or "null")
            assertTrue(errOutput.contains("Error occurred executing command: " + command), "System.err should contain the custom error prefix");
            assertTrue(errOutput.contains("simulated exception"), "System.err should contain the original exception message");
        }
    }
}