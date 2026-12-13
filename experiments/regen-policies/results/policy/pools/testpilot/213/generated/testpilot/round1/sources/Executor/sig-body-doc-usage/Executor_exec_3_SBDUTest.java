package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_3_SBDUTest {

    @Test
    public void testExec() {
        // Arrange: create an Executor instance and a command that is guaranteed not to exist.
        Executor exec = new Executor();
        String impossibleCommand = "definitely_not_a_real_command_9876543210";

        // Act: invoke exec with the impossible command and a null environment.
        int exitCode = exec.exec(impossibleCommand, null);

        // Assert: the method should catch the exception and return -1 as documented.
        assertEquals("Executor should return -1 for a command that cannot be started", -1, exitCode);
    }
}
