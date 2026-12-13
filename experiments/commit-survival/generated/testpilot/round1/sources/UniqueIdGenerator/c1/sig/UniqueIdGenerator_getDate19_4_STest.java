package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

public class UniqueIdGenerator_getDate19_4_STest {

    @Test
    public void testGetDate19() {
        // Known timestamp (milliseconds since epoch)
        long timestamp = 1622505600123L; // 2021‑06‑01 00:00:00.123 UTC

        // Construct a uniqueId that encodes the timestamp.
        // UniqueIdGenerator uses the high‑order 13 digits for the epoch‑ms part,
        // and the low‑order 6 digits for a counter.  Multiplying by 1_000_000
        // leaves the counter at zero.
        long uniqueId = timestamp * 1_000_000L;

        // Invoke the method under test
        Date result = UniqueIdGenerator.getDate19(uniqueId);

        // Verify the result
        assertNotNull("Resulting Date should not be null", result);
        assertEquals("The extracted timestamp should match the original", timestamp, result.getTime());
    }
}
