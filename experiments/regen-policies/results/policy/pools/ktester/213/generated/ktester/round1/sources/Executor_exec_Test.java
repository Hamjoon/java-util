package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import java.io.File;
import java.io.IOException;
import static org.mockito.ArgumentMatchers.anyString;

@ExtendWith(MockitoExtension.class)
class Executor_exec_Test {

    private static final String THIS_IS_HANDY = "This is handy";

    private static final String ECHO_THIS_IS_HANDY = "echo " + THIS_IS_HANDY;

    private Executor executor;

    @BeforeEach
    void setupBeforeEach() {
        // fresh instance for each test
        executor = new Executor();
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void testExecSuccess() {
        // Arrange – build a command that is guaranteed to exist on the platform.
        String command;
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("windows")) {
            command = "cmd.exe /c " + ECHO_THIS_IS_HANDY;
        } else {
            command = ECHO_THIS_IS_HANDY;
        }
        // Act
        int exitCode = executor.exec(command);
        // Assert
        assertEquals(0, exitCode, "The command should finish with exit code 0");
        assertNotNull(executor.getOut(), "Standard output should not be null");
        assertEquals(THIS_IS_HANDY, executor.getOut().trim(), "The captured output must match the echoed string");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void testExecFailure() {
        // Arrange – a command that is very unlikely to exist.
        String command = "this_command_does_not_exist_12345";
        // Act
        int exitCode = executor.exec(command);
        // Assert
        assertEquals(-1, exitCode, "When execution fails the method should return -1");
        assertNotNull(executor.getError(), "Error output should be populated on failure");
        // The exact error message is platform dependent, so we only check that it contains
        // something indicative of a failure.
        assertTrue(executor.getError().toLowerCase().contains("error") || executor.getError().toLowerCase().contains("not found"), "Error message should indicate a problem executing the command");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    @DisplayName("Null command handling – returns -1")
    void testExecNullCommand() {
        // Act
        // cast to resolve overload ambiguity
        int exitCode = executor.exec((String) null);
        // Assert
        assertEquals(-1, exitCode, "Null command should result in -1");
        assertNotNull(executor.getError(), "Error message should be set for null command");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    @DisplayName("Empty command handling – returns -1")
    void testExecEmptyCommand() {
        // Act
        int exitCode = executor.exec("");
        // Assert
        assertEquals(-1, exitCode, "Empty command should result in -1");
        assertNotNull(executor.getError(), "Error message should be set for empty command");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    @DisplayName("Non‑existent command – returns -1")
    void testExecNonExistentCommand() {
        // Arrange – a command that is not present on any OS.
        String command = "nonexistentcommand123";
        // Act
        int exitCode = executor.exec(command);
        // Assert
        assertEquals(-1, exitCode, "Non‑existent command should return -1");
        assertNotNull(executor.getError(), "Error output should be populated");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    @DisplayName("InterruptedException from runIt – returns -1")
    void testExecInterruptedException() {
        // Mock a Process whose waitFor() throws InterruptedException
        Process mockedProcess = Mockito.mock(Process.class);
        try {
            Mockito.doThrow(new InterruptedException("interrupted")).when(mockedProcess).waitFor();
        } catch (InterruptedException ignored) {
            // This block will never be executed; the exception is only declared.
        }
        // Mock Runtime.exec to return the mocked Process
        try (MockedStatic<Runtime> runtimeMock = Mockito.mockStatic(Runtime.class)) {
            Runtime runtime = Runtime.getRuntime();
            runtimeMock.when(() -> runtime.exec(anyString())).thenReturn(mockedProcess);
            // Act
            // command value is irrelevant – mocked
            int exitCode = executor.exec("sleep 1");
            // Assert
            assertEquals(-1, exitCode, "When runIt throws InterruptedException exec should return -1");
            assertNotNull(executor.getError(), "Error message should be set when interrupted");
        }
    }

    /* ---------------------------------------------------------------------- */
    @Test
    @DisplayName("Command with spaces and embedded quotes – successful execution")
    void testExecCommandWithQuotes() {
        String os = System.getProperty("os.name").toLowerCase();
        String command;
        String expected = "complex test";
        if (os.contains("windows")) {
            // Windows cmd quoting
            command = "cmd.exe /c \"echo " + expected + "\"";
        } else {
            // Unix‑like shell quoting
            command = "/bin/sh -c \"echo '" + expected + "'\"";
        }
        int exitCode = executor.exec(command);
        assertEquals(0, exitCode, "Command with quotes should finish with exit code 0");
        assertNotNull(executor.getOut(), "Standard output should not be null");
        assertEquals(expected, executor.getOut().trim(), "Captured output must match the quoted string");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    @DisplayName("SecurityException from Runtime.exec – returns -1")
    void testExecSecurityException() {
        // Mock Runtime.exec to throw SecurityException
        try (MockedStatic<Runtime> runtimeMock = Mockito.mockStatic(Runtime.class)) {
            Runtime runtime = Runtime.getRuntime();
            runtimeMock.when(() -> runtime.exec(anyString())).thenThrow(new SecurityException("execution denied"));
            // Act
            int exitCode = executor.exec("ls");
            // Assert
            assertEquals(-1, exitCode, "SecurityException should cause exec to return -1");
            assertNotNull(executor.getError(), "Error message should be populated for SecurityException");
        }
    }
}
