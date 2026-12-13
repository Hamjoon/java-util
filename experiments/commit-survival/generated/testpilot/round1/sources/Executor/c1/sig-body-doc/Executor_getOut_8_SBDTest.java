package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class Executor_getOut_8_SBDTest {

    @Test
    public void testGetOut() throws Exception {
        // Arrange: create an Executor instance and inject a known value into its private _out field
        Executor executor = new Executor();

        // Use reflection to set the private field "_out" to a test string
        Field outField = Executor.class.getDeclaredField("_out");
        outField.setAccessible(true);
        String expected = "Test output from Executor";
        outField.set(executor, expected);

        // Act: retrieve the output via the public getter
        String actual = executor.getOut();

        // Assert: the getter should return the exact string we injected
        assertEquals("Executor#getOut() should return the injected output string", expected, actual);
    }
}
