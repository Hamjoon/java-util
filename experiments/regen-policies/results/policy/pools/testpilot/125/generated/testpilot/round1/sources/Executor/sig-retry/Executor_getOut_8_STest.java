package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Executor_getOut_8_STest {

    @Test
    public void testGetOut() throws Exception {
        // Create a real instance (or a spy) so that the internal state (fields) actually exists.
        // Using a spy keeps the ability to call real methods while still allowing us to
        // manipulate private fields via reflection.
        Executor executor = Mockito.spy(new Executor());

        // Locate the first String field in Executor – the implementation stores the captured
        // standard‑output in a String field (commonly named "out").
        Field outField = null;
        for (Field f : Executor.class.getDeclaredFields()) {
            if (f.getType() == String.class) {
                outField = f;
                break;
            }
        }
        assertNotNull("Executor does not contain a String field to hold output", outField);

        // Inject a known value into that field.
        String expected = "sample output from Executor";
        outField.setAccessible(true);
        outField.set(executor, expected);

        // Verify that getOut() returns the injected value.
        assertEquals("getOut() should return the value stored in the internal output field",
                     expected, executor.getOut());
    }
}
