package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_getError_7_SDTest {

    @Test
    public void testGetError() {
        // Arrange: create a fresh Executor instance
        Executor executor = new Executor();

        // Act & Assert: before any command is executed, getError() should return null
        assertNull("Expected getError() to return null when no command has been executed",
                executor.getError());
    }
}
