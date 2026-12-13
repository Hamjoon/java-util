package com.cedarsoftware.util.convert;

import java.time.Instant;
import org.junit.Test;
import static org.junit.Assert.*;

public class InstantConversions_toDouble_5_SBTest {

    @Test
    public void testToDouble() {
        // ----- happy path: valid Instant -----
        // Instant representing 12 345.678 seconds since the epoch
        Instant instant = Instant.ofEpochSecond(12_345L, 678_000_000);
        double expected = 12_345.678;
        double actual = InstantConversions.toDouble(instant, null);
        assertEquals("Conversion of Instant to double should match expected seconds", 
                     expected, actual, 1e-9);

        // ----- error path: non‑Instant argument -----
        try {
            InstantConversions.toDouble("not an instant", null);
            fail("Expected ClassCastException when passing a non‑Instant object");
        } catch (ClassCastException ignored) {
            // expected exception
        }
    }
}
