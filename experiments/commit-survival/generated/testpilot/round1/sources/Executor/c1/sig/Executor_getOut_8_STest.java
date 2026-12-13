package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_getOut_8_STest {

    @Test
    public void testGetOut() {
        // Choose a command that works on both Windows and Unix‑like systems.
        String os = System.getProperty("os.name").toLowerCase();
        String command = os.contains("win") ? "cmd /c echo hello" : "echo hello";

        // Create the executor – the constructor does not start the process.
        Executor executor = new Executor(command);

        // Before execution the output buffer should be empty (null or empty string).
        String before = executor.getOut();
        assertTrue("Output should be null or empty before exec", before == null || before.isEmpty());

        // Run the command.
        executor.exec();

        // After execution we expect the captured stdout to contain "hello".
        String after = executor.getOut();
        assertNotNull("Output should not be null after exec", after);
        // Trim to remove the platform‑specific line terminator.
        assertEquals("hello", after.trim());
    }
}
