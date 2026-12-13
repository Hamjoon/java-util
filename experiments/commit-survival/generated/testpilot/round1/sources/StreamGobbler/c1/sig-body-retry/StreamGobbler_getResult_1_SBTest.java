package com.cedarsoftware.util;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@link StreamGobbler#getResult()} method.
 */
public class StreamGobbler_getResult_1_SBTest {

    @Test
    public void testGetResult() throws Exception {
        // StreamGobbler does not have a public no‑arg constructor.
        // Use the constructor that accepts an InputStream (the most common one).
        // An empty ByteArrayInputStream is sufficient for the test – we will overwrite the
        // internal result field via reflection anyway.
        ByteArrayInputStream empty = new ByteArrayInputStream(new byte[0]);
        StreamGobbler gobbler = new StreamGobbler(empty);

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
