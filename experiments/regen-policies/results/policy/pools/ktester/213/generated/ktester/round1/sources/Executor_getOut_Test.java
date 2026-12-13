package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

class Executor_getOut_Test {

    private static final String THIS_IS_HANDY = "This is handy";

    private static final String ECHO_THIS_IS_HANDY = "echo " + THIS_IS_HANDY;

    private Executor executor;

    @BeforeEach
    void setupBeforeEach() {
        // fresh instance for each test
        executor = new Executor();
    }

    @Test
    @DisplayName("getOut() returns null before any command is executed")
    void getOutBeforeExecReturnsNull() {
        assertNull(executor.getOut(), "Before any exec() call the captured output should be null.");
    }

    @Test
    @DisplayName("getOut() returns the expected output after exec()")
    void getOutAfterExecReturnsCapturedOutput() {
        // Determine the platform and execute an appropriate command.
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("windows")) {
            // Windows needs to invoke cmd.exe with the /c switch.
            executor.exec(new String[] { "cmd.exe", "/c", ECHO_THIS_IS_HANDY });
        } else {
            // Unix‑like platforms can use a simple echo command.
            executor.exec(ECHO_THIS_IS_HANDY);
        }
        // The command prints the string followed by a newline; trim removes it.
        assertEquals(THIS_IS_HANDY, executor.getOut().trim(), "The captured stdout should match the echoed string.");
    }

    @Test
    @DisplayName("getOut() returns the value set via reflection on the private _out field")
    void getOutReflectivelySetReturnsValue() throws Exception {
        // Arrange: set the private field `_out` to a known value using reflection.
        String expected = "Sample output text";
        Field outField = Executor.class.getDeclaredField("_out");
        outField.setAccessible(true);
        outField.set(executor, expected);
        // Act & Assert: the getter must return exactly the value we injected.
        assertEquals(expected, executor.getOut(), "getOut() should expose the value stored in the private _out field.");
    }
}
