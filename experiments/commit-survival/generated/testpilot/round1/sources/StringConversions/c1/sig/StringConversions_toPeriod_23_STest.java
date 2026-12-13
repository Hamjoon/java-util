package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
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

        // 2. Pass a Period instance directly – should be returned unchanged
        Period original = Period.of(5, 6, 7);
        Period fromPeriod = StringConversions.toPeriod(original, null);
        assertSame("Passing a Period should return the same instance", original, fromPeriod);

        // 3. Null input should yield null result
        assertNull("Null input should return null", StringConversions.toPeriod(null, null));
    }
}
