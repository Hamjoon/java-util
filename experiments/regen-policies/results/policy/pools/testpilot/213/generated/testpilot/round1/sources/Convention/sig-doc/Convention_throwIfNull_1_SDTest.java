package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;

public class Convention_throwIfNull_1_SDTest {

    @Test
    public void testThrowIfNull() {
        // When the value is non‑null, no exception should be thrown.
        Convention.throwIfNull(new Object(), "should not throw");

        // When the value is null, an IllegalArgumentException with the supplied
        // message must be thrown.
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> Convention.throwIfNull(null, "myMessage")
        );
        assertEquals("myMessage", ex.getMessage());
    }
}
