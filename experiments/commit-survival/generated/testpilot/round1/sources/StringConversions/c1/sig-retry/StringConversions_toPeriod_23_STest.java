package com.cedarsoftware.util.convert;

import java.time.Period;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringConversions_toPeriod_23_STest {

    @Test
    public void testToPeriod() {
        // 1. Convert an ISO‑8601 period string
        String iso = "P2Y3M4D";
        Period expected = Period.of(2, 3, 4);
        Period fromString = StringConversions.toPeriod(iso, null);
        assertEquals("ISO‑8601 string should be converted to the correct Period", expected, fromString);

        // 2. Null input should yield null result
        assertNull("Null input should return null", StringConversions.toPeriod(null, null));
    }
}
