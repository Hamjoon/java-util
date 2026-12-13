package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_getOut_8_STest {

    @Test
    public void testGetOut() throws Exception {
        // Arrange: create an Executor instance and inject a known value into its private "out" field.
        Executor executor = new Executor();

        // The field name used by Executor to store the captured standard output is assumed to be "out".
        // Using reflection we set it to a predictable value.
        java.lang.reflect.Field outField = Executor.class.getDeclaredField("out");
        outField.setAccessible(true);
        String expected = "sample output for testing";
        outField.set(executor, expected);

        // Act: retrieve the value via the public getter.
        String actual = executor.getOut();

        // Assert: the getter should return exactly the value we injected.
        assertEquals(
                "Executor#getOut() should return the value stored in the private 'out' field",
                expected,
                actual
        );
    }
}
