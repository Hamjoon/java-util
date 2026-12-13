package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;

public class Convention_throwIfNull_1_STest {

    @Test
    public void testThrowIfNull() {
        // When the value is non‑null, the method should simply return without throwing.
        Convention.throwIfNull(new Object(), "non‑null value should not cause an exception");

        // When the value is null, the method must throw an IllegalArgumentException with the supplied message.
        try {
            Convention.throwIfNull(null, "value is null");
            fail("Expected IllegalArgumentException to be thrown when value is null");
        } catch (IllegalArgumentException e) {
            assertEquals("value is null", e.getMessage());
        }
    }
}
