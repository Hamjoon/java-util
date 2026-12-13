package com.cedarsoftware.util;

import com.cedarsoftware.util.StreamGobbler;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@link StreamGobbler#getResult()} method.
 */
public class StreamGobbler_getResult_1_SBTest {

    @Test
    public void testGetResult() throws Exception {
        // Create an instance of StreamGobbler using the no‑arg constructor.
        // If the class does not expose a public no‑arg constructor, reflection will still allow us to instantiate it.
        StreamGobbler gobbler = StreamGobbler.class.getDeclaredConstructor().newInstance();

        // Use reflection to set the private field that backs getResult().
        Field resultField = StreamGobbler.class.getDeclaredField("_result");
        resultField.setAccessible(true);
        String expected = "expected result string";
        resultField.set(gobbler, expected);

        // Verify that getResult() returns the value we injected.
        assertEquals("getResult() should return the value stored in the private _result field",
                     expected, gobbler.getResult());
    }
}
