package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class Executor_getOut_8_SBTest {

    @Test
    public void testGetOut() throws Exception {
        // Arrange: create an Executor instance and inject a known value into its private _out field
        Executor executor = new Executor();
        Field outField = Executor.class.getDeclaredField("_out");
        outField.setAccessible(true);
        String expected = "Hello World";
        outField.set(executor, expected);

        // Act: retrieve the value via the public getter
        String actual = executor.getOut();

        // Assert: the getter should return the injected value
        assertEquals(expected, actual);
    }
}
