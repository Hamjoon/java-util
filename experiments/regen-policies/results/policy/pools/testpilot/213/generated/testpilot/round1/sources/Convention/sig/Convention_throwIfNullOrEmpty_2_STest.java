package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;

public class Convention_throwIfNullOrEmpty_2_STest {

    @Test
    public void testThrowIfNullOrEmpty() {
        // No exception should be thrown for a non‑null, non‑empty string
        Convention.throwIfNullOrEmpty("valid", "should not fail");

        // Null value should cause IllegalArgumentException with the supplied message
        IllegalArgumentException nullEx = assertThrows(
                IllegalArgumentException.class,
                () -> Convention.throwIfNullOrEmpty(null, "null value not allowed"));
        assertEquals("null value not allowed", nullEx.getMessage());

        // Empty string should also cause IllegalArgumentException with the supplied message
        IllegalArgumentException emptyEx = assertThrows(
                IllegalArgumentException.class,
                () -> Convention.throwIfNullOrEmpty("", "empty value not allowed"));
        assertEquals("empty value not allowed", emptyEx.getMessage());
    }
}
