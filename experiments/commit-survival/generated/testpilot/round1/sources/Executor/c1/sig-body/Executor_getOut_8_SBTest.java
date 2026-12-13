package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class Executor_getOut_8_SBTest {

    @Test
    public void testGetOut() throws Exception {
        // Create an instance of Executor (uses the no‑arg constructor)
        Executor executor = new Executor();

        // By default the internal _out field should be null
        assertNull("Initial out should be null", executor.getOut());

        // Use reflection to inject a known value into the private _out field
        Field outField = Executor.class.getDeclaredField("_out");
        outField.setAccessible(true);
        String expected = "Hello, Executor!";
        outField.set(executor, expected);

        // Verify that getOut() returns the injected value
        String actual = executor.getOut();
        assertEquals("getOut should return the value set via reflection", expected, actual);
    }
}
