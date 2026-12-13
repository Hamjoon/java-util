package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@link Executor#getOut()} method.
 */
public class Executor_getOut_8_SBTest {

    @Test
    public void testGetOut() throws Exception {
        // Create an instance of Executor using the no‑arg constructor (may be private)
        Executor executor = Executor.class.getDeclaredConstructor().newInstance();

        // Use reflection to set the private field "_out" to a known value
        Field outField = Executor.class.getDeclaredField("_out");
        outField.setAccessible(true);
        String expected = "sample output";
        outField.set(executor, expected);

        // Verify that getOut() returns the value we injected
        String actual = executor.getOut();
        assertEquals("Executor#getOut() should return the value stored in _out", expected, actual);
    }
}
