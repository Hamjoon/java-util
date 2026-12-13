package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import java.time.Period;
import static org.junit.Assert.*;

public class MapConversions_toPeriod_35_STest {

    @Test
    public void testToPeriod() {
        // 1. Convert an ISO‑8601 period string
        Period fromString = MapConversions.toPeriod("P1Y2M3D", null);
        assertEquals("String conversion failed", Period.of(1, 2, 3), fromString);

        // 2. Pass an already‑created Period – should be returned unchanged
        Period original = Period.of(5, 6, 7);
        Period fromPeriod = MapConversions.toPeriod(original, null);
        assertSame("Existing Period should be returned as‑is", original, fromPeriod);

        // 3. Null input should yield null output
        assertNull("Null input must produce null", MapConversions.toPeriod(null, null));
    }
}
